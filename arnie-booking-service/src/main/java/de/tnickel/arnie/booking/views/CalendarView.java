package de.tnickel.arnie.booking.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import de.tnickel.arnie.booking.model.Appointment;
import de.tnickel.arnie.booking.repository.AppointmentRepository;
import de.tnickel.arnie.booking.service.GoogleCalendarService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@PageTitle("Terminkalender | Arnie Booking Admin")
@Route(value = "calendar", layout = MainLayout.class)
@Uses(Icon.class)
public class CalendarView extends VerticalLayout {

    private final AppointmentRepository appointmentRepository;
    private final GoogleCalendarService googleCalendarService;

    private Grid<Appointment> grid;
    private TextField searchField;
    private DatePicker dateFilter;

    private static final DateTimeFormatter GERMAN_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public CalendarView(AppointmentRepository appointmentRepository, GoogleCalendarService googleCalendarService) {
        this.appointmentRepository = appointmentRepository;
        this.googleCalendarService = googleCalendarService;

        setSizeFull();
        setPadding(true);
        addClassName(LumoUtility.Background.BASE);

        // Filter Layout
        HorizontalLayout filterLayout = new HorizontalLayout();
        filterLayout.setWidthFull();
        filterLayout.setSpacing(true);
        filterLayout.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);

        searchField = new TextField();
        searchField.setPlaceholder("Nach Namen filtern...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.setValueChangeTimeout(300);
        searchField.addValueChangeListener(e -> refreshGrid());
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));

        dateFilter = new DatePicker("Datum filtern");
        dateFilter.setClearButtonVisible(true);
        dateFilter.addValueChangeListener(e -> refreshGrid());
        // align search field vertically with datepicker
        searchField.setLabel("Namenssuche");

        filterLayout.add(searchField, dateFilter);
        filterLayout.setAlignItems(Alignment.END);
        add(filterLayout);

        // Grid Configuration
        grid = new Grid<>(Appointment.class, false);
        grid.setSizeFull();
        grid.addClassNames(LumoUtility.Border.ALL, LumoUtility.BorderColor.CONTRAST_10);

        grid.addColumn(Appointment::getCustomerName)
                .setHeader("Kunde")
                .setSortable(true)
                .setAutoWidth(true);

        grid.addColumn(a -> a.getDate().format(GERMAN_DATE_FORMAT))
                .setHeader("Datum")
                .setSortable(true)
                .setComparator(Comparator.comparing(Appointment::getDate))
                .setAutoWidth(true);

        grid.addColumn(a -> a.getTime().toString() + " Uhr")
                .setHeader("Uhrzeit")
                .setSortable(true)
                .setComparator(Comparator.comparing(Appointment::getTime))
                .setAutoWidth(true);

        grid.addColumn(Appointment::getTelegramChatId)
                .setHeader("Telegram Chat ID")
                .setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(this::createStatusBadge))
                .setHeader("Status")
                .setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(this::createActionButtons))
                .setHeader("Aktionen")
                .setAutoWidth(true);

        add(grid);
        refreshGrid();
    }

    private Span createStatusBadge(Appointment appointment) {
        String status = appointment.getStatus();
        Span badge = new Span(status);
        
        switch (status) {
            case "CONFIRMED":
                badge.getElement().getThemeList().add("badge success");
                badge.setText("Bestätigt");
                break;
            case "CANCELLED":
                badge.getElement().getThemeList().add("badge error");
                badge.setText("Storniert");
                break;
            default:
                badge.getElement().getThemeList().add("badge contrast");
                break;
        }
        return badge;
    }

    private HorizontalLayout createActionButtons(Appointment appointment) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);

        if ("CONFIRMED".equals(appointment.getStatus())) {
            Button cancelButton = new Button("Stornieren", new Icon(VaadinIcon.CLOSE));
            cancelButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            cancelButton.addClickListener(e -> openCancelConfirmationDialog(appointment));
            actions.add(cancelButton);
        } else {
            Button deleteButton = new Button("Aus DB löschen", new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> openDeleteConfirmationDialog(appointment));
            actions.add(deleteButton);
        }

        return actions;
    }

    private void openCancelConfirmationDialog(Appointment appointment) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Termin stornieren?");
        dialog.setText(String.format("Möchtest du den Termin für %s am %s um %s Uhr wirklich stornieren? " +
                "Dies löscht auch den Eintrag im Google Calendar.",
                appointment.getCustomerName(),
                appointment.getDate().format(GERMAN_DATE_FORMAT),
                appointment.getTime().toString()));

        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Ja, stornieren");
        dialog.setConfirmButtonTheme("error");

        dialog.addConfirmListener(e -> {
            try {
                // Delete from Google Calendar
                if (appointment.getGoogleEventId() != null) {
                    googleCalendarService.deleteEvent(
                            appointment.getGoogleEventId(), 
                            appointment.getDate(), 
                            appointment.getTime()
                    );
                }
                
                // Update status in local DB
                appointment.setStatus("CANCELLED");
                appointmentRepository.save(appointment);
                
                Notification notification = Notification.show("Termin erfolgreich storniert.");
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                refreshGrid();
            } catch (Exception ex) {
                Notification notification = Notification.show("Fehler beim Stornieren des Termins: " + ex.getMessage());
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        dialog.open();
    }

    private void openDeleteConfirmationDialog(Appointment appointment) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Eintrag unwiderruflich löschen?");
        dialog.setText("Möchtest du diesen stornierten Termindatensatz komplett aus der lokalen Datenbank löschen?");

        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Ja, löschen");
        dialog.setConfirmButtonTheme("error primary");

        dialog.addConfirmListener(e -> {
            appointmentRepository.delete(appointment);
            Notification notification = Notification.show("Eintrag aus Datenbank gelöscht.");
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        });

        dialog.open();
    }

    private void refreshGrid() {
        String filterText = searchField.getValue();
        LocalDate filterDate = dateFilter.getValue();

        List<Appointment> appointments = appointmentRepository.findAll().stream()
                .filter(a -> filterText == null || filterText.isEmpty() || 
                        a.getCustomerName().toLowerCase().contains(filterText.toLowerCase()))
                .filter(a -> filterDate == null || a.getDate().equals(filterDate))
                .sorted(Comparator.comparing(Appointment::getDate)
                        .thenComparing(Appointment::getTime))
                .toList();

        grid.setItems(appointments);
    }
}
