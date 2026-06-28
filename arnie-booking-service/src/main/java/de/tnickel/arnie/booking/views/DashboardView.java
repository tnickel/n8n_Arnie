package de.tnickel.arnie.booking.views;

import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import de.tnickel.arnie.booking.model.Appointment;
import de.tnickel.arnie.booking.repository.AppointmentRepository;
import de.tnickel.arnie.booking.service.GoogleCalendarService;
import de.tnickel.arnie.booking.service.TelegramBotService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@PageTitle("Dashboard | Arnie Booking Admin")
@Route(value = "", layout = MainLayout.class)
@Uses(Icon.class)
public class DashboardView extends VerticalLayout {

    private final AppointmentRepository appointmentRepository;
    private final GoogleCalendarService googleCalendarService;
    private final TelegramBotService telegramBotService;

    public DashboardView(AppointmentRepository appointmentRepository, 
                         GoogleCalendarService googleCalendarService,
                         Optional<TelegramBotService> telegramBotServiceOpt) {
        this.appointmentRepository = appointmentRepository;
        this.googleCalendarService = googleCalendarService;
        this.telegramBotService = telegramBotServiceOpt.orElse(null);

        setSizeFull();
        setPadding(true);
        addClassName("app-view");

        // Header Section
        H2 header = new H2("Willkommen zurück im Arnie Admin Portal");
        header.addClassNames(
                LumoUtility.Margin.Top.NONE,
                LumoUtility.Margin.Bottom.MEDIUM,
                LumoUtility.FontSize.XXLARGE,
                LumoUtility.FontWeight.BOLD
        );
        header.addClassName("metal-text");
        add(header);

        // Stats Cards Grid
        HorizontalLayout cardLayout = new HorizontalLayout();
        cardLayout.setWidthFull();
        cardLayout.setSpacing(true);
        cardLayout.addClassNames(
                LumoUtility.Margin.Bottom.LARGE,
                LumoUtility.FlexWrap.WRAP
        );

        long totalBookings = appointmentRepository.count();
        long todayBookings = appointmentRepository.findByDate(LocalDate.now()).stream()
                .filter(a -> "CONFIRMED".equals(a.getStatus()))
                .count();

        boolean isMock = googleCalendarService.isMockMode();

        cardLayout.add(
                createStatCard("Gesamte Buchungen", String.valueOf(totalBookings), VaadinIcon.CALENDAR_BRIEFCASE, "primary-text"),
                createStatCard("Termine heute", String.valueOf(todayBookings), VaadinIcon.USER_CHECK, "success-text"),
                createStatusCard("Google Calendar Status", isMock ? "Simuliert (Mock Mode)" : "Verbunden (Live API)", !isMock)
        );

        add(cardLayout);

        // Connection status indicators (Statuslampen)
        HorizontalLayout connectionLayout = new HorizontalLayout();
        connectionLayout.setWidthFull();
        connectionLayout.setSpacing(true);
        connectionLayout.addClassNames(
                LumoUtility.Margin.Bottom.LARGE,
                LumoUtility.FlexWrap.WRAP
        );

        // Test Telegram Connection
        boolean isTelegramConnected = false;
        String telegramStatus = "Deaktiviert (Kein Token)";
        if (telegramBotService != null) {
            isTelegramConnected = telegramBotService.testConnection();
            telegramStatus = isTelegramConnected ? "Verbunden" : "Verbindungsfehler";
        }

        // Test Google Connection
        boolean isGoogleConnected = false;
        String googleStatus = "Deaktiviert";
        String googleState = "DISCONNECTED";
        if (googleCalendarService.isMockMode()) {
            googleState = "MOCK";
            googleStatus = "Simuliert (Mock Mode)";
        } else {
            isGoogleConnected = googleCalendarService.testConnection();
            if (isGoogleConnected) {
                googleState = "CONNECTED";
                googleStatus = "Verbunden (Live API)";
            } else {
                googleState = "DISCONNECTED";
                googleStatus = "Verbindungsfehler";
            }
        }

        connectionLayout.add(
                createConnectionIndicator("Telegram Bot", telegramBotService == null ? "DISABLED" : (isTelegramConnected ? "CONNECTED" : "DISCONNECTED"), telegramStatus),
                createConnectionIndicator("Google Kalender", googleState, googleStatus)
        );

        add(connectionLayout);

        // Today's Appointments Section
        H3 sectionTitle = new H3("Heute anstehende Termine");
        sectionTitle.addClassNames(
                LumoUtility.Margin.Top.MEDIUM,
                LumoUtility.Margin.Bottom.SMALL,
                LumoUtility.FontSize.XLARGE
        );
        add(sectionTitle);

        Grid<Appointment> todayGrid = new Grid<>(Appointment.class, false);
        todayGrid.addColumn(Appointment::getCustomerName).setHeader("Kunde").setAutoWidth(true);
        todayGrid.addColumn(a -> a.getTime().toString() + " Uhr").setHeader("Uhrzeit").setAutoWidth(true);
        todayGrid.addColumn(a -> a.getTelegramChatId()).setHeader("Telegram Chat ID").setAutoWidth(true);
        todayGrid.addColumn(Appointment::getStatus).setHeader("Status").setAutoWidth(true);

        List<Appointment> todayAppointments = appointmentRepository.findByDate(LocalDate.now()).stream()
                .filter(a -> "CONFIRMED".equals(a.getStatus()))
                .toList();

        todayGrid.setItems(todayAppointments);
        todayGrid.addClassNames(LumoUtility.Border.ALL, LumoUtility.BorderColor.CONTRAST_10);
        todayGrid.setHeight("250px");

        if (todayAppointments.isEmpty()) {
            Div emptyMessage = new Div(new Span("Keine Termine für heute geplant."));
            emptyMessage.addClassNames(
                    LumoUtility.Padding.LARGE,
                    LumoUtility.Background.CONTRAST_5,
                    LumoUtility.BorderRadius.MEDIUM,
                    LumoUtility.TextColor.SECONDARY,
                    LumoUtility.TextAlignment.CENTER
            );
            emptyMessage.setWidthFull();
            add(emptyMessage);
        } else {
            add(todayGrid);
        }
    }

    private Div createStatCard(String title, String value, VaadinIcon icon, String themeColorClass) {
        Div card = new Div();
        card.addClassName("metallic-card");
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.Border.ALL,
                LumoUtility.BorderColor.CONTRAST_10,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.Padding.LARGE,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Flex.GROW
        );
        card.setMinWidth("250px");

        HorizontalLayout layout = new HorizontalLayout();
        layout.setAlignItems(Alignment.CENTER);
        layout.setSpacing(true);

        Icon cardIcon = new Icon(icon);
        cardIcon.setSize("40px");
        cardIcon.addClassName(LumoUtility.TextColor.PRIMARY);

        VerticalLayout textLayout = new VerticalLayout();
        textLayout.setSpacing(false);
        textLayout.setPadding(false);

        Span titleSpan = new Span(title);
        titleSpan.addClassNames(
                LumoUtility.FontSize.SMALL,
                LumoUtility.TextColor.SECONDARY,
                LumoUtility.FontWeight.MEDIUM
        );

        Span valueSpan = new Span(value);
        valueSpan.addClassNames(
                LumoUtility.FontSize.XXXLARGE,
                LumoUtility.FontWeight.BOLD
        );

        textLayout.add(titleSpan, valueSpan);
        layout.add(cardIcon, textLayout);
        card.add(layout);

        return card;
    }

    private Div createStatusCard(String title, String statusText, boolean isSuccess) {
        Div card = new Div();
        card.addClassName("metallic-card");
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.Border.ALL,
                LumoUtility.BorderColor.CONTRAST_10,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.Padding.LARGE,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Flex.GROW
        );
        card.setMinWidth("250px");

        HorizontalLayout layout = new HorizontalLayout();
        layout.setAlignItems(Alignment.CENTER);
        layout.setSpacing(true);

        Icon statusIcon = new Icon(isSuccess ? VaadinIcon.CONNECT : VaadinIcon.WARNING);
        statusIcon.setSize("40px");
        statusIcon.setColor(isSuccess ? "var(--lumo-success-color)" : "var(--lumo-error-color)");

        VerticalLayout textLayout = new VerticalLayout();
        textLayout.setSpacing(false);
        textLayout.setPadding(false);

        Span titleSpan = new Span(title);
        titleSpan.addClassNames(
                LumoUtility.FontSize.SMALL,
                LumoUtility.TextColor.SECONDARY,
                LumoUtility.FontWeight.MEDIUM
        );

        Span valueSpan = new Span(statusText);
        valueSpan.addClassNames(
                LumoUtility.FontSize.MEDIUM,
                LumoUtility.FontWeight.BOLD
        );
        valueSpan.getElement().getStyle().set("color", isSuccess ? "var(--lumo-success-text-color)" : "var(--lumo-error-text-color)");

        textLayout.add(titleSpan, valueSpan);
        layout.add(statusIcon, textLayout);
        card.add(layout);

        return card;
    }

    private HorizontalLayout createConnectionIndicator(String labelText, String state, String statusDetail) {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setAlignItems(Alignment.CENTER);
        layout.setSpacing(true);
        layout.addClassNames(
                LumoUtility.Padding.MEDIUM,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.Flex.GROW
        );
        layout.addClassName("metal-chip");
        layout.setMinWidth("250px");

        Span led = new Span();
        led.setWidth("12px");
        led.setHeight("12px");
        
        String ledColor;
        switch (state) {
            case "CONNECTED":
                ledColor = "var(--lumo-success-color)";
                break;
            case "MOCK":
                ledColor = "var(--lumo-warning-color)";
                break;
            case "DISABLED":
                ledColor = "var(--lumo-contrast-30pct)";
                break;
            default: // DISCONNECTED
                ledColor = "var(--lumo-error-color)";
                break;
        }
        
        led.getElement().getStyle()
                .set("border-radius", "50%")
                .set("background-color", ledColor)
                .set("box-shadow", "0 0 10px " + ledColor)
                .set("display", "inline-block");

        Span label = new Span(labelText + ": ");
        label.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.SMALL);

        Span status = new Span(statusDetail);
        status.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);

        layout.add(led, label, status);
        return layout;
    }
}
