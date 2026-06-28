package de.tnickel.arnie.booking.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import de.tnickel.arnie.booking.model.Appointment;
import de.tnickel.arnie.booking.repository.AppointmentRepository;
import de.tnickel.arnie.booking.service.GoogleCalendarService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@PageTitle("Terminkalender | Arnie Booking Admin")
@Route(value = "calendar", layout = MainLayout.class)
@Uses(Icon.class)
public class CalendarView extends VerticalLayout {

    private final AppointmentRepository appointmentRepository;
    private final GoogleCalendarService googleCalendarService;

    // Navigation and state
    private LocalDate currentTargetDate = LocalDate.now();
    private ActiveView currentView = ActiveView.WEEK;

    // View Components
    private Div viewContainer;
    private Span dateRangeLabel;
    private DatePicker dateNavigatorPicker;
    
    // List View Components
    private Grid<Appointment> listGrid;
    private TextField searchField;
    private DatePicker dateFilter;

    // Buttons
    private Button dayViewBtn;
    private Button weekViewBtn;
    private Button monthViewBtn;
    private Button listViewBtn;

    // Layout for Statistics
    private HorizontalLayout statsLayout;

    private static final DateTimeFormatter GERMAN_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private enum ActiveView {
        DAY, WEEK, MONTH, LIST
    }

    private static final List<LocalTime> WORK_SLOTS = Arrays.asList(
            LocalTime.of(9, 0),
            LocalTime.of(10, 0),
            LocalTime.of(11, 0),
            LocalTime.of(12, 0),
            LocalTime.of(13, 0),
            LocalTime.of(14, 0),
            LocalTime.of(15, 0),
            LocalTime.of(16, 0)
    );

    public CalendarView(AppointmentRepository appointmentRepository, GoogleCalendarService googleCalendarService) {
        this.appointmentRepository = appointmentRepository;
        this.googleCalendarService = googleCalendarService;

        setSizeFull();
        setPadding(true);
        addClassName(LumoUtility.Background.BASE);

        // Header controls (View switching and Date Navigation)
        HorizontalLayout controlHeader = createControlHeader();
        add(controlHeader);

        // Statistics layout
        statsLayout = new HorizontalLayout();
        statsLayout.setWidthFull();
        statsLayout.setSpacing(true);
        statsLayout.addClassNames(LumoUtility.Margin.Bottom.MEDIUM, LumoUtility.FlexWrap.WRAP);
        add(statsLayout);

        // Main View Container
        viewContainer = new Div();
        viewContainer.setSizeFull();
        add(viewContainer);

        // Initialize sub-components for List view
        initListViewComponents();

        // Render initially
        updateView();
    }

    private HorizontalLayout createControlHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setSpacing(true);
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.addClassNames(LumoUtility.Margin.Bottom.MEDIUM, LumoUtility.FlexWrap.WRAP);

        // Part 1: View switcher button group
        HorizontalLayout switcherLayout = new HorizontalLayout();
        switcherLayout.setSpacing(false);
        switcherLayout.addClassName("button-group");

        dayViewBtn = new Button("Tag");
        dayViewBtn.addClickListener(e -> switchView(ActiveView.DAY));
        
        weekViewBtn = new Button("Woche");
        weekViewBtn.addClickListener(e -> switchView(ActiveView.WEEK));
        
        monthViewBtn = new Button("Monat");
        monthViewBtn.addClickListener(e -> switchView(ActiveView.MONTH));
        
        listViewBtn = new Button("Termin-Liste");
        listViewBtn.addClickListener(e -> switchView(ActiveView.LIST));

        switcherLayout.add(dayViewBtn, weekViewBtn, monthViewBtn, listViewBtn);

        // Part 2: Navigation controls
        HorizontalLayout navigationLayout = new HorizontalLayout();
        navigationLayout.setSpacing(true);
        navigationLayout.setAlignItems(Alignment.CENTER);

        Button prevBtn = new Button(new Icon(VaadinIcon.ANGLE_LEFT));
        prevBtn.addClickListener(e -> navigateDate(-1));

        Button todayBtn = new Button("Heute");
        todayBtn.addClickListener(e -> {
            currentTargetDate = LocalDate.now();
            updateView();
        });

        Button nextBtn = new Button(new Icon(VaadinIcon.ANGLE_RIGHT));
        nextBtn.addClickListener(e -> navigateDate(1));

        dateNavigatorPicker = new DatePicker();
        dateNavigatorPicker.setPlaceholder("Datum springen...");
        dateNavigatorPicker.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                currentTargetDate = e.getValue();
                updateView();
            }
        });

        navigationLayout.add(prevBtn, todayBtn, nextBtn, dateNavigatorPicker);

        // Part 3: Label for current selection
        dateRangeLabel = new Span();
        dateRangeLabel.addClassNames(
                LumoUtility.FontSize.XLARGE,
                LumoUtility.FontWeight.BOLD,
                LumoUtility.TextColor.PRIMARY
        );

        header.add(switcherLayout, navigationLayout, dateRangeLabel);
        return header;
    }

    private void initListViewComponents() {
        searchField = new TextField("Namenssuche");
        searchField.setPlaceholder("Nach Namen filtern...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.setValueChangeTimeout(300);
        searchField.addValueChangeListener(e -> refreshListView());
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));

        dateFilter = new DatePicker("Datum filtern");
        dateFilter.setClearButtonVisible(true);
        dateFilter.addValueChangeListener(e -> refreshListView());

        listGrid = new Grid<>(Appointment.class, false);
        listGrid.setSizeFull();
        listGrid.addClassNames(LumoUtility.Border.ALL, LumoUtility.BorderColor.CONTRAST_10);

        listGrid.addColumn(Appointment::getCustomerName)
                .setHeader("Kunde")
                .setSortable(true)
                .setAutoWidth(true);

        listGrid.addColumn(a -> a.getDate().format(GERMAN_DATE_FORMAT))
                .setHeader("Datum")
                .setSortable(true)
                .setComparator(Comparator.comparing(Appointment::getDate))
                .setAutoWidth(true);

        listGrid.addColumn(a -> a.getTime().toString() + " Uhr")
                .setHeader("Uhrzeit")
                .setSortable(true)
                .setComparator(Comparator.comparing(Appointment::getTime))
                .setAutoWidth(true);

        listGrid.addColumn(Appointment::getTelegramChatId)
                .setHeader("Telegram Chat ID")
                .setAutoWidth(true);

        listGrid.addColumn(new ComponentRenderer<>(this::createStatusBadge))
                .setHeader("Status")
                .setAutoWidth(true);

        listGrid.addColumn(new ComponentRenderer<>(this::createActionButtons))
                .setHeader("Aktionen")
                .setAutoWidth(true);
    }

    private void switchView(ActiveView view) {
        this.currentView = view;
        updateView();
    }

    private void navigateDate(int direction) {
        switch (currentView) {
            case DAY:
                currentTargetDate = currentTargetDate.plusDays(direction);
                break;
            case WEEK:
                currentTargetDate = currentTargetDate.plusWeeks(direction);
                break;
            case MONTH:
                currentTargetDate = currentTargetDate.plusMonths(direction);
                break;
            case LIST:
                currentTargetDate = currentTargetDate.plusDays(direction);
                break;
        }
        updateView();
    }

    private void updateView() {
        updateSwitcherButtons();

        viewContainer.removeAll();
        statsLayout.removeAll();

        List<Appointment> allAppointments = appointmentRepository.findAll();
        List<Appointment> confirmed = allAppointments.stream()
                .filter(a -> "CONFIRMED".equals(a.getStatus()))
                .toList();

        switch (currentView) {
            case DAY:
                renderDayStats(allAppointments, confirmed);
                renderDayView(confirmed);
                break;
            case WEEK:
                renderWeekStats(allAppointments, confirmed);
                renderWeekView(confirmed);
                break;
            case MONTH:
                renderMonthStats(allAppointments, confirmed);
                renderMonthView(confirmed);
                break;
            case LIST:
                renderListView();
                break;
        }
    }

    private void updateSwitcherButtons() {
        dayViewBtn.removeClassName(LumoUtility.Background.PRIMARY);
        dayViewBtn.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
        weekViewBtn.removeClassName(LumoUtility.Background.PRIMARY);
        weekViewBtn.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
        monthViewBtn.removeClassName(LumoUtility.Background.PRIMARY);
        monthViewBtn.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
        listViewBtn.removeClassName(LumoUtility.Background.PRIMARY);
        listViewBtn.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);

        switch (currentView) {
            case DAY:
                dayViewBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                break;
            case WEEK:
                weekViewBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                break;
            case MONTH:
                monthViewBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                break;
            case LIST:
                listViewBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                break;
        }
    }

    // --- DAY VIEW ---
    private void renderDayView(List<Appointment> confirmed) {
        dateRangeLabel.setText("Tag: " + currentTargetDate.format(GERMAN_DATE_FORMAT));

        VerticalLayout dayLayout = new VerticalLayout();
        dayLayout.setWidthFull();
        dayLayout.setSpacing(true);
        dayLayout.setPadding(false);

        for (LocalTime slot : WORK_SLOTS) {
            HorizontalLayout row = new HorizontalLayout();
            row.setWidthFull();
            row.setAlignItems(Alignment.CENTER);
            row.setSpacing(true);
            row.addClassNames(
                    LumoUtility.Padding.MEDIUM,
                    LumoUtility.Border.ALL,
                    LumoUtility.BorderColor.CONTRAST_10,
                    LumoUtility.BorderRadius.MEDIUM,
                    LumoUtility.BoxShadow.SMALL
            );

            Span timeSpan = new Span(slot.toString() + " Uhr");
            timeSpan.addClassNames(
                    LumoUtility.FontWeight.BOLD,
                    LumoUtility.FontSize.MEDIUM,
                    LumoUtility.TextColor.PRIMARY
            );
            timeSpan.setMinWidth("110px");

            Optional<Appointment> booking = confirmed.stream()
                    .filter(a -> a.getDate().equals(currentTargetDate) && a.getTime().equals(slot))
                    .findFirst();

            Div cellContent = new Div();
            cellContent.setWidthFull();

            if (booking.isPresent()) {
                Appointment app = booking.get();
                row.getElement().getStyle().set("background-color", "var(--lumo-primary-color-10pct)");
                row.addClassName(LumoUtility.BorderColor.PRIMARY);

                Span info = new Span("Kunde: " + app.getCustomerName() + " (Chat ID: " + app.getTelegramChatId() + ")");
                info.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.MEDIUM);

                Button moveBtn = new Button("Verschieben", new Icon(VaadinIcon.DATE_INPUT));
                moveBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
                moveBtn.addClickListener(e -> openRescheduleDialog(app));

                Button cancelBtn = new Button("Stornieren", new Icon(VaadinIcon.CLOSE));
                cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
                cancelBtn.addClickListener(e -> openCancelConfirmationDialog(app));

                HorizontalLayout rowContent = new HorizontalLayout(info, new HorizontalLayout(moveBtn, cancelBtn));
                rowContent.setWidthFull();
                rowContent.setJustifyContentMode(JustifyContentMode.BETWEEN);
                rowContent.setAlignItems(Alignment.CENTER);
                cellContent.add(rowContent);
            } else {
                row.getElement().getStyle().set("background-color", "var(--lumo-success-color-10pct)");
                row.addClassName(LumoUtility.BorderColor.SUCCESS);

                Span free = new Span("Frei und verfügbar");
                free.addClassNames(LumoUtility.TextColor.SUCCESS, LumoUtility.FontWeight.MEDIUM);
                cellContent.add(free);
            }

            row.add(timeSpan, cellContent);
            dayLayout.add(row);
        }

        viewContainer.add(dayLayout);
    }

    private void renderDayStats(List<Appointment> all, List<Appointment> confirmed) {
        long count = confirmed.stream()
                .filter(a -> a.getDate().equals(currentTargetDate))
                .count();

        long cancels = all.stream()
                .filter(a -> a.getDate().equals(currentTargetDate) && "CANCELLED".equals(a.getStatus()))
                .count();

        double occupancy = (count * 100.0) / WORK_SLOTS.size();
        statsLayout.add(
                createStatIndicatorCard("Tagesauslastung", String.format("%.0f%%", occupancy), count + " / " + WORK_SLOTS.size() + " belegt", occupancy / 100.0),
                createStatCard("Stornierungen heute", String.valueOf(cancels), VaadinIcon.CLOSE_CIRCLE, cancels > 0 ? "error-text" : "success-text"),
                createStatHourCard(confirmed)
        );
    }

    // --- WEEK VIEW ---
    private void renderWeekView(List<Appointment> confirmed) {
        LocalDate startOfWeek = currentTargetDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = startOfWeek.plusDays(4);
        dateRangeLabel.setText("Woche: " + startOfWeek.format(DateTimeFormatter.ofPattern("dd.MM.")) + " - " + endOfWeek.format(GERMAN_DATE_FORMAT));

        Div weekGrid = new Div();
        weekGrid.setWidthFull();
        weekGrid.getElement().getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "120px repeat(5, 1fr)")
                .set("gap", "12px")
                .set("margin-top", "10px");

        // Weekday headers
        weekGrid.add(new Div());
        for (int i = 0; i < 5; i++) {
            LocalDate day = startOfWeek.plusDays(i);
            String label = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.GERMAN) + " (" + day.format(DateTimeFormatter.ofPattern("dd.MM.")) + ")";
            Div dayHeader = new Div(new Span(label));
            dayHeader.addClassNames(
                    LumoUtility.FontWeight.BOLD,
                    LumoUtility.TextAlignment.CENTER,
                    LumoUtility.Padding.SMALL,
                    LumoUtility.Background.CONTRAST_5,
                    LumoUtility.BorderRadius.MEDIUM
            );
            weekGrid.add(dayHeader);
        }

        // Rows for each hour slot
        for (LocalTime slot : WORK_SLOTS) {
            Div timeCell = new Div(new Span(slot.toString() + " - " + slot.plusHours(1).toString()));
            timeCell.addClassNames(
                    LumoUtility.FontSize.SMALL,
                    LumoUtility.TextColor.SECONDARY,
                    LumoUtility.FontWeight.MEDIUM,
                    LumoUtility.TextAlignment.CENTER,
                    LumoUtility.Padding.Vertical.MEDIUM
            );
            weekGrid.add(timeCell);

            for (int i = 0; i < 5; i++) {
                LocalDate day = startOfWeek.plusDays(i);
                Optional<Appointment> booking = confirmed.stream()
                        .filter(a -> a.getDate().equals(day) && a.getTime().equals(slot))
                        .findFirst();

                Div cell = new Div();
                cell.addClassNames(
                        LumoUtility.Padding.SMALL,
                        LumoUtility.BorderRadius.MEDIUM,
                        LumoUtility.Border.ALL,
                        LumoUtility.BorderColor.CONTRAST_10,
                        LumoUtility.TextAlignment.CENTER
                );
                cell.getElement().getStyle().set("min-height", "60px");

                if (booking.isPresent()) {
                    Appointment app = booking.get();
                    Span name = new Span(app.getCustomerName());
                    name.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.SMALL);

                    Button moveBtn = new Button(new Icon(VaadinIcon.DATE_INPUT));
                    moveBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
                    moveBtn.getElement().setAttribute("title", "Verschieben");
                    moveBtn.addClickListener(e -> openRescheduleDialog(app));

                    Button cancelBtn = new Button(new Icon(VaadinIcon.CLOSE));
                    cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
                    cancelBtn.getElement().setAttribute("title", "Stornieren");
                    cancelBtn.addClickListener(e -> openCancelConfirmationDialog(app));

                    HorizontalLayout cellLayout = new HorizontalLayout(name, new HorizontalLayout(moveBtn, cancelBtn));
                    cellLayout.setWidthFull();
                    cellLayout.setJustifyContentMode(JustifyContentMode.BETWEEN);
                    cellLayout.setAlignItems(Alignment.CENTER);

                    cell.add(cellLayout);
                    cell.getElement().getStyle().set("background-color", "var(--lumo-primary-color-10pct)");
                    cell.addClassName(LumoUtility.BorderColor.PRIMARY);
                } else {
                    Span freeSpan = new Span("Frei");
                    freeSpan.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
                    cell.add(freeSpan);
                    cell.getElement().getStyle().set("background-color", "var(--lumo-contrast-5pct)");
                }
                weekGrid.add(cell);
            }
        }

        viewContainer.add(weekGrid);
    }

    private void renderWeekStats(List<Appointment> all, List<Appointment> confirmed) {
        LocalDate startOfWeek = currentTargetDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = startOfWeek.plusDays(4);

        long count = confirmed.stream()
                .filter(a -> !a.getDate().isBefore(startOfWeek) && !a.getDate().isAfter(endOfWeek))
                .count();

        long totalBookingsInPeriod = all.stream()
                .filter(a -> !a.getDate().isBefore(startOfWeek) && !a.getDate().isAfter(endOfWeek))
                .count();

        long cancelledCount = all.stream()
                .filter(a -> !a.getDate().isBefore(startOfWeek) && !a.getDate().isAfter(endOfWeek) && "CANCELLED".equals(a.getStatus()))
                .count();

        int totalSlots = WORK_SLOTS.size() * 5; 
        double occupancy = (count * 100.0) / totalSlots;
        
        double cancelRate = totalBookingsInPeriod > 0 ? (cancelledCount * 100.0) / totalBookingsInPeriod : 0;
        double avgPerDay = count / 5.0;

        statsLayout.add(
                createStatIndicatorCard("Wochenauslastung (Mo-Fr)", String.format("%.0f%%", occupancy), count + " / " + totalSlots + " belegt", occupancy / 100.0),
                createStatCard("Storno-Quote Woche", String.format("%.0f%%", cancelRate), VaadinIcon.CLOSE_CIRCLE, cancelledCount > 0 ? "error-text" : "success-text"),
                createStatCard("Schnitt pro Tag", String.format("%.1f Termine", avgPerDay), VaadinIcon.CHART_GRID, "primary-text"),
                createStatHourCard(confirmed)
        );
    }

    // --- MONTH VIEW ---
    private void renderMonthView(List<Appointment> confirmed) {
        dateRangeLabel.setText("Monat: " + currentTargetDate.getMonth().getDisplayName(TextStyle.FULL, Locale.GERMAN) + " " + currentTargetDate.getYear());

        Div monthGrid = new Div();
        monthGrid.setWidthFull();
        monthGrid.getElement().getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(7, 1fr)")
                .set("gap", "10px")
                .set("margin-top", "10px");

        // Weekday headers (Mon-Sun)
        String[] weekdays = {"Mon", "Die", "Mit", "Don", "Fre", "Sam", "Son"};
        for (String dayName : weekdays) {
            Div dayHeader = new Div(new Span(dayName));
            dayHeader.addClassNames(
                    LumoUtility.FontWeight.BOLD,
                    LumoUtility.TextAlignment.CENTER,
                    LumoUtility.Padding.SMALL,
                    LumoUtility.Background.CONTRAST_5,
                    LumoUtility.BorderRadius.MEDIUM
            );
            monthGrid.add(dayHeader);
        }

        LocalDate firstOfMonth = currentTargetDate.withDayOfMonth(1);
        int lengthOfMonth = firstOfMonth.lengthOfMonth();
        int startDayOfWeek = firstOfMonth.getDayOfWeek().getValue(); // Monday is 1

        // Padding before 1st of month
        for (int i = 1; i < startDayOfWeek; i++) {
            monthGrid.add(new Div());
        }

        for (int d = 1; d <= lengthOfMonth; d++) {
            LocalDate cellDate = firstOfMonth.withDayOfMonth(d);
            List<Appointment> dayBookings = confirmed.stream()
                    .filter(a -> a.getDate().equals(cellDate))
                    .toList();

            Div cell = new Div();
            cell.addClassNames(
                    LumoUtility.Padding.SMALL,
                    LumoUtility.BorderRadius.MEDIUM,
                    LumoUtility.Border.ALL,
                    LumoUtility.BorderColor.CONTRAST_10,
                    LumoUtility.Background.BASE
            );
            cell.getElement().getStyle()
                    .set("min-height", "85px")
                    .set("cursor", "pointer");

            if (cellDate.equals(LocalDate.now())) {
                cell.addClassName(LumoUtility.BorderColor.PRIMARY);
                cell.getElement().getStyle().set("border-width", "2px");
            }

            // Click navigates to DAY view
            cell.addClickListener(e -> {
                this.currentTargetDate = cellDate;
                this.currentView = ActiveView.DAY;
                updateView();
            });

            Span dayNum = new Span(String.valueOf(d));
            dayNum.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.SMALL);
            cell.add(dayNum);

            if (!dayBookings.isEmpty()) {
                Div badgeWrapper = new Div();
                badgeWrapper.addClassNames(LumoUtility.Margin.Top.SMALL);
                
                Span badge = new Span(dayBookings.size() + (dayBookings.size() == 1 ? " Termin" : " Termine"));
                badge.getElement().getThemeList().add("badge primary small");
                badgeWrapper.add(badge);
                cell.add(badgeWrapper);
                
                cell.getElement().getStyle().set("background-color", "var(--lumo-primary-color-10pct)");
            } else {
                if (cellDate.getDayOfWeek() != DayOfWeek.SATURDAY && cellDate.getDayOfWeek() != DayOfWeek.SUNDAY) {
                    cell.getElement().getStyle().set("background-color", "var(--lumo-success-color-5pct)");
                }
            }

            monthGrid.add(cell);
        }

        viewContainer.add(monthGrid);
    }

    private void renderMonthStats(List<Appointment> all, List<Appointment> confirmed) {
        LocalDate firstDay = currentTargetDate.withDayOfMonth(1);
        LocalDate lastDay = firstDay.plusDays(firstDay.lengthOfMonth() - 1);

        long count = confirmed.stream()
                .filter(a -> !a.getDate().isBefore(firstDay) && !a.getDate().isAfter(lastDay))
                .count();

        long totalBookingsInPeriod = all.stream()
                .filter(a -> !a.getDate().isBefore(firstDay) && !a.getDate().isAfter(lastDay))
                .count();

        long cancelledCount = all.stream()
                .filter(a -> !a.getDate().isBefore(firstDay) && !a.getDate().isAfter(lastDay) && "CANCELLED".equals(a.getStatus()))
                .count();

        int totalBusinessDays = 0;
        for (int d = 1; d <= firstDay.lengthOfMonth(); d++) {
            LocalDate date = firstDay.withDayOfMonth(d);
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                totalBusinessDays++;
            }
        }

        int totalSlots = totalBusinessDays * WORK_SLOTS.size();
        double occupancy = totalSlots > 0 ? (count * 100.0) / totalSlots : 0;
        double cancelRate = totalBookingsInPeriod > 0 ? (cancelledCount * 100.0) / totalBookingsInPeriod : 0;
        double avgPerDay = totalBusinessDays > 0 ? (double) count / totalBusinessDays : 0;

        statsLayout.add(
                createStatIndicatorCard("Monatsauslastung (Mo-Fr)", String.format("%.0f%%", occupancy), count + " / " + totalSlots + " belegt", occupancy / 100.0),
                createStatCard("Storno-Quote Monat", String.format("%.0f%%", cancelRate), VaadinIcon.CLOSE_CIRCLE, cancelledCount > 0 ? "error-text" : "success-text"),
                createStatCard("Schnitt pro Arbeitstag", String.format("%.1f Termine", avgPerDay), VaadinIcon.CHART_GRID, "primary-text"),
                createStatHourCard(confirmed)
        );
    }

    // --- LIST VIEW ---
    private void renderListView() {
        dateRangeLabel.setText("Terminübersicht");

        HorizontalLayout filterLayout = new HorizontalLayout();
        filterLayout.setWidthFull();
        filterLayout.setSpacing(true);
        filterLayout.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        filterLayout.setAlignItems(Alignment.END);
        filterLayout.add(searchField, dateFilter);

        VerticalLayout listLayout = new VerticalLayout(filterLayout, listGrid);
        listLayout.setSizeFull();
        listLayout.setPadding(false);

        viewContainer.add(listLayout);
        refreshListView();
    }

    private void refreshListView() {
        String filterText = searchField.getValue();
        LocalDate filterDate = dateFilter.getValue();

        List<Appointment> appointments = appointmentRepository.findAll().stream()
                .filter(a -> filterText == null || filterText.isEmpty() ||
                        a.getCustomerName().toLowerCase().contains(filterText.toLowerCase()))
                .filter(a -> filterDate == null || a.getDate().equals(filterDate))
                .sorted(Comparator.comparing(Appointment::getDate)
                        .thenComparing(Appointment::getTime))
                .toList();

        listGrid.setItems(appointments);
    }

    // --- DIALOG FOR RESCHEDULING ---
    private void openRescheduleDialog(Appointment appointment) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Termin verschieben für " + appointment.getCustomerName());
        dialog.setMinWidth("400px");
        dialog.setMaxWidth("500px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);

        DatePicker newDatePicker = new DatePicker("Neues Datum auswählen");
        newDatePicker.setValue(appointment.getDate());
        newDatePicker.setWidthFull();

        Div slotsContainer = new Div();
        slotsContainer.setWidthFull();
        slotsContainer.addClassNames(
                LumoUtility.Margin.Top.SMALL,
                LumoUtility.Border.ALL,
                LumoUtility.BorderColor.CONTRAST_10,
                LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.Padding.SMALL
        );
        slotsContainer.getElement().getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(3, 1fr)")
                .set("gap", "8px");

        Span noSlotsMsg = new Span("Keine freien Zeiten an diesem Tag.");
        noSlotsMsg.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
        noSlotsMsg.setVisible(false);

        final Map<String, LocalTime> selection = new HashMap<>();
        Button confirmBtn = new Button("Verschieben bestätigen", new Icon(VaadinIcon.CHECK));
        confirmBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        confirmBtn.setEnabled(false);

        Runnable refreshSlots = () -> {
            slotsContainer.removeAll();
            LocalDate selectedDate = newDatePicker.getValue();
            if (selectedDate == null) {
                return;
            }
            List<LocalTime> freeSlots = new ArrayList<>(googleCalendarService.getFreeSlots(selectedDate));
            
            // Allow the current slot if the date hasn't changed
            if (selectedDate.equals(appointment.getDate()) && !freeSlots.contains(appointment.getTime())) {
                freeSlots.add(appointment.getTime());
                freeSlots.sort(Comparator.naturalOrder());
            }

            if (freeSlots.isEmpty()) {
                noSlotsMsg.setVisible(true);
                slotsContainer.add(noSlotsMsg);
            } else {
                noSlotsMsg.setVisible(false);
                for (LocalTime t : freeSlots) {
                    Button timeBtn = new Button(t.toString());
                    timeBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
                    timeBtn.setWidthFull();

                    timeBtn.addClickListener(evt -> {
                        slotsContainer.getChildren().forEach(child -> {
                            if (child instanceof Button) {
                                ((Button) child).removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
                            }
                        });
                        timeBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                        selection.put("time", t);
                        confirmBtn.setEnabled(true);
                    });

                    if (selectedDate.equals(appointment.getDate()) && t.equals(appointment.getTime())) {
                        timeBtn.setText(t.toString() + " (Aktuell)");
                        timeBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
                    }
                    slotsContainer.add(timeBtn);
                }
            }
        };

        newDatePicker.addValueChangeListener(e -> refreshSlots.run());
        refreshSlots.run();

        content.add(newDatePicker, new Span("Freie Uhrzeiten:"), slotsContainer);

        confirmBtn.addClickListener(e -> {
            LocalDate newDate = newDatePicker.getValue();
            LocalTime newTime = selection.get("time");
            if (newDate == null || newTime == null) {
                return;
            }

            // Validation check
            List<LocalTime> freeNow = googleCalendarService.getFreeSlots(newDate);
            boolean isOriginalSlot = newDate.equals(appointment.getDate()) && newTime.equals(appointment.getTime());
            if (!isOriginalSlot && !freeNow.contains(newTime)) {
                Notification.show("Dieser Slot ist leider zwischenzeitlich belegt worden!", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                refreshSlots.run();
                confirmBtn.setEnabled(false);
                return;
            }

            try {
                // Delete old event
                if (appointment.getGoogleEventId() != null) {
                    googleCalendarService.deleteEvent(appointment.getGoogleEventId(), appointment.getDate(), appointment.getTime());
                }

                // Book new event
                String newGoogleEventId = googleCalendarService.bookEvent(appointment.getCustomerName(), newDate, newTime);

                // Update DB
                appointment.setDate(newDate);
                appointment.setTime(newTime);
                appointment.setGoogleEventId(newGoogleEventId);
                appointmentRepository.save(appointment);

                Notification.show("Termin verschoben auf " + newDate.format(GERMAN_DATE_FORMAT) + " um " + newTime + " Uhr.")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

                dialog.close();
                updateView();
            } catch (Exception ex) {
                Notification.show("Fehler beim Verschieben: " + ex.getMessage(), 5000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        Button cancelBtn = new Button("Abbrechen", e -> dialog.close());

        dialog.add(content);
        dialog.getFooter().add(cancelBtn, confirmBtn);
        dialog.open();
    }

    // --- HELPER RENDERING METHODS ---
    private Div createStatIndicatorCard(String title, String mainVal, String subVal, double progress) {
        Div card = new Div();
        card.addClassNames("metallic-card"); // Metallic Styling!
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.Border.ALL,
                LumoUtility.BorderColor.CONTRAST_10,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.Padding.LARGE,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Flex.GROW
        );
        card.setMinWidth("240px");

        VerticalLayout cardLayout = new VerticalLayout();
        cardLayout.setPadding(false);
        cardLayout.setSpacing(true);

        Span titleSpan = new Span(title);
        titleSpan.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY, LumoUtility.FontWeight.MEDIUM);

        Span valueSpan = new Span(mainVal);
        valueSpan.addClassNames(LumoUtility.FontSize.XXXLARGE, LumoUtility.FontWeight.BOLD, LumoUtility.TextColor.PRIMARY);

        ProgressBar progressBar = new ProgressBar(0, 1, progress);
        if (progress > 0.8) {
            progressBar.getElement().setAttribute("theme", "error");
        } else if (progress > 0.5) {
            progressBar.getElement().setAttribute("theme", "contrast");
        } else {
            progressBar.getElement().setAttribute("theme", "success");
        }

        Span subSpan = new Span(subVal);
        subSpan.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);

        cardLayout.add(titleSpan, valueSpan, progressBar, subSpan);
        card.add(cardLayout);
        return card;
    }

    private Div createStatCard(String title, String value, VaadinIcon icon, String themeColorClass) {
        Div card = new Div();
        card.addClassNames("metallic-card"); // Metallic Styling!
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.Border.ALL,
                LumoUtility.BorderColor.CONTRAST_10,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.Padding.LARGE,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Flex.GROW
        );
        card.setMinWidth("240px");

        HorizontalLayout layout = new HorizontalLayout();
        layout.setAlignItems(Alignment.CENTER);
        layout.setSpacing(true);

        Icon cardIcon = new Icon(icon);
        cardIcon.setSize("40px");
        if (themeColorClass.contains("error")) {
            cardIcon.setColor("var(--lumo-error-color)");
        } else if (themeColorClass.contains("success")) {
            cardIcon.setColor("var(--lumo-success-color)");
        } else {
            cardIcon.addClassName(LumoUtility.TextColor.PRIMARY);
        }

        VerticalLayout textLayout = new VerticalLayout();
        textLayout.setSpacing(false);
        textLayout.setPadding(false);

        Span titleSpan = new Span(title);
        titleSpan.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY, LumoUtility.FontWeight.MEDIUM);

        Span valueSpan = new Span(value);
        valueSpan.addClassNames(LumoUtility.FontSize.XXXLARGE, LumoUtility.FontWeight.BOLD);
        if (themeColorClass.contains("error")) {
            valueSpan.getElement().getStyle().set("color", "var(--lumo-error-text-color)");
        } else if (themeColorClass.contains("success")) {
            valueSpan.getElement().getStyle().set("color", "var(--lumo-success-text-color)");
        }

        textLayout.add(titleSpan, valueSpan);
        layout.add(cardIcon, textLayout);
        card.add(layout);

        return card;
    }

    private Div createStatHourCard(List<Appointment> confirmed) {
        Div card = new Div();
        card.addClassNames("metallic-card"); // Metallic Styling!
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.Border.ALL,
                LumoUtility.BorderColor.CONTRAST_10,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.Padding.LARGE,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Flex.GROW
        );
        card.setMinWidth("240px");

        Map<LocalTime, Integer> hourCounts = new HashMap<>();
        for (Appointment app : confirmed) {
            hourCounts.put(app.getTime(), hourCounts.getOrDefault(app.getTime(), 0) + 1);
        }
        Optional<Map.Entry<LocalTime, Integer>> maxEntry = hourCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue());
        String peakHour = maxEntry.map(e -> e.getKey().toString() + " Uhr (" + e.getValue() + " Buch.)")
                .orElse("Keine Buchungen");

        VerticalLayout cardLayout = new VerticalLayout();
        cardLayout.setPadding(false);
        cardLayout.setSpacing(true);

        Span titleSpan = new Span("Beliebteste Uhrzeit");
        titleSpan.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY, LumoUtility.FontWeight.MEDIUM);

        Span valueSpan = new Span(peakHour);
        valueSpan.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.FontWeight.BOLD);

        Icon cardIcon = new Icon(VaadinIcon.TIME_FORWARD);
        cardIcon.setColor("var(--lumo-primary-color)");
        cardIcon.setSize("24px");

        HorizontalLayout body = new HorizontalLayout(cardIcon, valueSpan);
        body.setAlignItems(Alignment.CENTER);

        cardLayout.add(titleSpan, body);
        card.add(cardLayout);
        return card;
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
            Button moveBtn = new Button("Verschieben", new Icon(VaadinIcon.DATE_INPUT));
            moveBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
            moveBtn.addClickListener(e -> openRescheduleDialog(appointment));

            Button cancelButton = new Button("Stornieren", new Icon(VaadinIcon.CLOSE));
            cancelButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            cancelButton.addClickListener(e -> openCancelConfirmationDialog(appointment));
            actions.add(moveBtn, cancelButton);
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
                if (appointment.getGoogleEventId() != null) {
                    googleCalendarService.deleteEvent(
                            appointment.getGoogleEventId(),
                            appointment.getDate(),
                            appointment.getTime()
                    );
                }

                appointment.setStatus("CANCELLED");
                appointmentRepository.save(appointment);

                Notification notification = Notification.show("Termin erfolgreich storniert.");
                notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                updateView();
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
            updateView();
        });

        dialog.open();
    }
}
