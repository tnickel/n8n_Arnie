package de.tnickel.arnie.booking.views;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.theme.lumo.Lumo;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class MainLayout extends AppLayout {

    private H1 viewTitle;

    // The app boots in dark mode (see @Theme(variant = Lumo.DARK)).
    private boolean isDarkTheme = true;

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addHeaderContent();
        addDrawerContent();

        // Inject metallic CSS rules dynamically
        UI.getCurrent().getPage().executeJs(
            "const style = document.createElement('style');" +
            "style.innerHTML = `" +
            "  body {" +
            "    background: linear-gradient(rgba(240, 242, 245, 0.92), rgba(240, 242, 245, 0.92)), url('/images/tech_metal_bg.png') !important;" +
            "    background-size: cover !important;" +
            "    background-attachment: fixed !important;" +
            "    background-position: center !important;" +
            "    margin: 0;" +
            "  }" +
            "  [theme~='dark'] body {" +
            "    background: linear-gradient(rgba(13, 17, 23, 0.88), rgba(13, 17, 23, 0.88)), url('/images/tech_metal_bg.png') !important;" +
            "  }" +
            "  vaadin-app-layout {" +
            "    background: transparent !important;" +
            "  }" +
            "  .app-view, vaadin-vertical-layout, vaadin-split-layout, vaadin-scroller {" +
            "    background: transparent !important;" +
            "  }" +
            "  vaadin-app-layout [slot='navbar'] {" +
            "    background: rgba(255, 255, 255, 0.45) !important;" +
            "    backdrop-filter: blur(20px) !important;" +
            "    -webkit-backdrop-filter: blur(20px) !important;" +
            "    border-bottom: 1px solid rgba(255, 255, 255, 0.3) !important;" +
            "  }" +
            "  [theme~='dark'] vaadin-app-layout [slot='navbar'] {" +
            "    background: rgba(18, 22, 28, 0.55) !important;" +
            "    border-bottom: 1px solid rgba(255, 255, 255, 0.06) !important;" +
            "  }" +
            "  vaadin-app-layout [slot='drawer'] {" +
            "    background: rgba(240, 242, 245, 0.6) url('/images/silver_metal_card_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    backdrop-filter: blur(20px) !important;" +
            "    -webkit-backdrop-filter: blur(20px) !important;" +
            "    border-right: 1px solid rgba(255, 255, 255, 0.3) !important;" +
            "  }" +
            "  [theme~='dark'] vaadin-app-layout [slot='drawer'] {" +
            "    background: rgba(22, 27, 34, 0.7) url('/images/tech_metal_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border-right: 1px solid rgba(255, 255, 255, 0.05) !important;" +
            "  }" +
            "  .metallic-card {" +
            "    background: rgba(255, 255, 255, 0.75) url('/images/silver_metal_card_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 1px solid rgba(255, 255, 255, 0.45) !important;" +
            "    box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.1), inset 0 1px 0 rgba(255,255,255,0.9), inset 0 -1px 0 rgba(0,0,0,0.06) !important;" +
            "    text-shadow: 0 1px 0 rgba(255,255,255,0.6);" +
            "    border-radius: 16px !important;" +
            "    backdrop-filter: blur(12px) !important;" +
            "    -webkit-backdrop-filter: blur(12px) !important;" +
            "    position: relative;" +
            "    overflow: hidden;" +
            "    transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);" +
            "  }" +
            "  .metallic-card::after {" +
            "    content: '';" +
            "    position: absolute;" +
            "    top: 0; left: -150px; width: 45%; height: 100%;" +
            "    background: linear-gradient(to right, rgba(255,255,255,0) 0%, rgba(255,255,255,0.25) 50%, rgba(255,255,255,0) 100%);" +
            "    transform: skewX(-25deg);" +
            "    transition: 0.75s;" +
            "  }" +
            "  .metallic-card:hover::after {" +
            "    left: 130%;" +
            "  }" +
            "  .metallic-card:hover {" +
            "    transform: translateY(-3px);" +
            "    box-shadow: 0 12px 30px rgba(0,0,0,0.15), inset 0 1px 0 rgba(255,255,255,0.9) !important;" +
            "  }" +
            "  [theme~='dark'] .metallic-card {" +
            "    background: rgba(26, 29, 32, 0.78) url('/images/tech_metal_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 1px solid rgba(255, 255, 255, 0.08) !important;" +
            "    box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.35), inset 0 1px 0 rgba(255,255,255,0.08), inset 0 -1px 0 rgba(0,0,0,0.2) !important;" +
            "    text-shadow: 0 -1px 0 rgba(0,0,0,0.6);" +
            "  }" +
            "  .metal-text {" +
            "    background: linear-gradient(to right, #24292e, #4a515a, #24292e);" +
            "    -webkit-background-clip: text;" +
            "    -webkit-text-fill-color: transparent;" +
            "    font-weight: 800 !important;" +
            "    text-shadow: 0 1px 1px rgba(255,255,255,0.4);" +
            "  }" +
            "  [theme~='dark'] .metal-text {" +
            "    background: linear-gradient(to right, #ffffff, #9ca3af, #ffffff);" +
            "    -webkit-background-clip: text;" +
            "    -webkit-text-fill-color: transparent;" +
            "    text-shadow: 0 0 8px rgba(255,255,255,0.15);" +
            "  }" +
            "  .metal-chip {" +
            "    background: rgba(255,255,255,0.75) url('/images/silver_metal_card_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 1px solid rgba(255,255,255,0.55) !important;" +
            "    box-shadow: 0 4px 10px rgba(0,0,0,0.05), inset 0 1px 0 #fff !important;" +
            "    backdrop-filter: blur(10px) !important;" +
            "    -webkit-backdrop-filter: blur(10px) !important;" +
            "  }" +
            "  [theme~='dark'] .metal-chip {" +
            "    background: rgba(30,35,40,0.82) url('/images/tech_metal_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 1px solid rgba(255,255,255,0.09) !important;" +
            "    box-shadow: 0 4px 10px rgba(0,0,0,0.35), inset 0 1px 0 rgba(255,255,255,0.05) !important;" +
            "  }" +
            "  vaadin-grid {" +
            "    background: rgba(255, 255, 255, 0.45) !important;" +
            "    backdrop-filter: blur(10px) !important;" +
            "    -webkit-backdrop-filter: blur(10px) !important;" +
            "    border-radius: 14px !important;" +
            "    border: 1px solid rgba(255, 255, 255, 0.25) !important;" +
            "    box-shadow: 0 8px 24px rgba(0,0,0,0.06) !important;" +
            "  }" +
            "  [theme~='dark'] vaadin-grid {" +
            "    background: rgba(26, 29, 32, 0.45) !important;" +
            "    border: 1px solid rgba(255, 255, 255, 0.05) !important;" +
            "    box-shadow: 0 8px 24px rgba(0,0,0,0.25) !important;" +
            "  }" +
            "  .time-sidebar-cell {" +
            "    background: linear-gradient(135deg, #373e47 0%, #22272e 100%) !important;" +
            "    border: 1px solid #141619 !important;" +
            "    color: #eaecef !important;" +
            "    font-weight: bold !important;" +
            "    border-radius: 8px !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255,255,255,0.1), 0 3px 6px rgba(0,0,0,0.2) !important;" +
            "    text-shadow: 0 -1px 0 rgba(0,0,0,0.5);" +
            "  }" +
            "  .calendar-cell-free {" +
            "    background: rgba(255, 255, 255, 0.92) !important;" +
            "    border: 1px solid rgba(46, 204, 113, 0.45) !important;" +
            "    color: #27ae60 !important;" +
            "    border-radius: 10px !important;" +
            "    transition: all 0.2s ease;" +
            "  }" +
            "  .calendar-cell-free:hover {" +
            "    background: rgba(255, 255, 255, 0.98) !important;" +
            "    border-color: #2ecc71 !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-free {" +
            "    background: rgba(25, 30, 36, 0.91) !important;" +
            "    border: 1px dashed rgba(46, 204, 113, 0.45) !important;" +
            "    color: #2ecc71 !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-free:hover {" +
            "    background: rgba(35, 42, 51, 0.96) !important;" +
            "    border-style: solid !important;" +
            "    border-color: #2ecc71 !important;" +
            "  }" +
            "  .calendar-cell-booked {" +
            "    background: rgba(255, 255, 255, 0.95) url('/images/silver_metal_card_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 1px solid #8ab4f8 !important;" +
            "    color: #174ea6 !important;" +
            "    border-radius: 10px !important;" +
            "    box-shadow: 0 4px 10px rgba(23,78,166,0.1), inset 0 1px 0 rgba(255,255,255,0.9) !important;" +
            "    transition: all 0.2s ease;" +
            "  }" +
            "  .calendar-cell-booked:hover {" +
            "    transform: translateY(-2px);" +
            "    box-shadow: 0 8px 18px rgba(23,78,166,0.2), inset 0 1px 0 rgba(255,255,255,0.9) !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-booked {" +
            "    background: rgba(27, 58, 87, 0.96) url('/images/tech_metal_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 1px solid #4a6fa5 !important;" +
            "    color: #d9e2ec !important;" +
            "    box-shadow: 0 4px 10px rgba(0,0,0,0.35), inset 0 1px 0 rgba(255,255,255,0.08) !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-booked:hover {" +
            "    border-color: #8ab4f8 !important;" +
            "  }" +
            "  .week-grid-container {" +
            "    background: rgba(255, 255, 255, 0.75) !important;" +
            "    backdrop-filter: blur(15px) !important;" +
            "    -webkit-backdrop-filter: blur(15px) !important;" +
            "    border: 1px solid rgba(255, 255, 255, 0.35) !important;" +
            "    border-radius: 16px !important;" +
            "    padding: 16px !important;" +
            "    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05) !important;" +
            "  }" +
            "  [theme~='dark'] .week-grid-container {" +
            "    background: rgba(13, 17, 23, 0.91) !important;" +
            "    border: 1px solid rgba(255, 255, 255, 0.08) !important;" +
            "    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.45) !important;" +
            "  }" +
            "  .calendar-header-cell {" +
            "    background: rgba(255, 255, 255, 0.85) url('/images/silver_metal_card_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    border: 1px solid rgba(0,0,0,0.1) !important;" +
            "    border-radius: 8px !important;" +
            "    box-shadow: 0 2px 5px rgba(0,0,0,0.04) !important;" +
            "    color: #1f2328 !important;" +
            "    text-align: center !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-header-cell {" +
            "    background: rgba(30, 35, 43, 0.88) url('/images/tech_metal_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    border: 1px solid rgba(255, 255, 255, 0.07) !important;" +
            "    color: #eaecef !important;" +
            "  }" +
            "  .metallic-button {" +
            "    background: linear-gradient(to bottom, #ffffff 0%, #eaeaea 50%, #dcdcdc 100%) !important;" +
            "    border: 1px solid #a3aab3 !important;" +
            "    border-radius: 8px !important;" +
            "    box-shadow: 0 1px 3px rgba(0,0,0,0.1), inset 0 1px 0 #ffffff !important;" +
            "    color: #1f2328 !important;" +
            "    font-weight: 600 !important;" +
            "    transition: all 0.2s ease;" +
            "  }" +
            "  [theme~='dark'] .metallic-button {" +
            "    background: linear-gradient(to bottom, #444c56 0%, #2d333b 50%, #1c2128 100%) !important;" +
            "    border: 1px solid #57606a !important;" +
            "    color: #adbac7 !important;" +
            "  }" +
            "  .arnie-logo {" +
            "    background: linear-gradient(135deg, #007bff, #00c6ff);" +
            "    color: white !important;" +
            "    padding: 10px !important;" +
            "    border-radius: 12px !important;" +
            "    box-shadow: 0 4px 10px rgba(0, 198, 255, 0.4) !important;" +
            "    display: flex;" +
            "    align-items: center;" +
            "    justify-content: center;" +
            "  }" +
            "  .arnie-wordmark {" +
            "    font-size: 1.5rem !important;" +
            "    font-weight: 900 !important;" +
            "    letter-spacing: -0.5px !important;" +
            "    background: linear-gradient(135deg, #1f2328, #4a515a);" +
            "    -webkit-background-clip: text;" +
            "    -webkit-text-fill-color: transparent;" +
            "  }" +
            "  [theme~='dark'] .arnie-wordmark {" +
            "    background: linear-gradient(135deg, #ffffff, #8ab4f8);" +
            "    -webkit-background-clip: text;" +
            "    -webkit-text-fill-color: transparent;" +
            "  }" +
            "  .arnie-tagline {" +
            "    font-size: 0.7rem !important;" +
            "    font-weight: bold !important;" +
            "    letter-spacing: 2px !important;" +
            "    color: #007bff !important;" +
            "  }" +
            "`;" +
            "document.head.appendChild(style);"
        );
    }

    private void addHeaderContent() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu toggle");

        viewTitle = new H1();
        viewTitle.addClassNames(
                LumoUtility.FontSize.LARGE,
                LumoUtility.Margin.NONE,
                LumoUtility.Flex.GROW
        );

        // Theme toggle button — starts in dark, switches to light on click
        Button themeToggleBtn = new Button(new Icon(VaadinIcon.SUN_O));
        themeToggleBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        themeToggleBtn.setTooltipText("Farbschema wechseln");
        themeToggleBtn.addClickListener(e -> {
            isDarkTheme = !isDarkTheme;
            var js = "document.documentElement.setAttribute('theme', '"
                    + (isDarkTheme ? Lumo.DARK : Lumo.LIGHT) + "')";
            UI.getCurrent().getPage().executeJs(js);
            themeToggleBtn.setIcon(new Icon(isDarkTheme ? VaadinIcon.SUN_O : VaadinIcon.MOON_O));
        });

        HorizontalLayout headerLayout = new HorizontalLayout(toggle, viewTitle, themeToggleBtn);
        headerLayout.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        headerLayout.setWidthFull();
        headerLayout.addClassNames(
                LumoUtility.Padding.Horizontal.MEDIUM,
                LumoUtility.Padding.Vertical.SMALL
        );

        addToNavbar(true, headerLayout);
    }

    private void addDrawerContent() {
        // Metallic brand block: logo badge + wordmark + tagline
        Icon logoIcon = new Icon(VaadinIcon.CALENDAR);
        Div logo = new Div(logoIcon);
        logo.addClassName("arnie-logo");

        Span wordmark = new Span("Arnie");
        wordmark.addClassName("arnie-wordmark");

        Span tagline = new Span("BOOKING ADMIN");
        tagline.addClassName("arnie-tagline");

        VerticalLayout brandText = new VerticalLayout(wordmark, tagline);
        brandText.setPadding(false);
        brandText.setSpacing(false);

        HorizontalLayout brand = new HorizontalLayout(logo, brandText);
        brand.setAlignItems(FlexComponent.Alignment.CENTER);
        brand.setSpacing(true);
        brand.addClassNames(
                LumoUtility.Padding.Vertical.LARGE,
                LumoUtility.Padding.Horizontal.LARGE
        );

        SideNav nav = new SideNav();
        nav.addClassNames(LumoUtility.Padding.Horizontal.SMALL);

        SideNavItem dashboardLink = new SideNavItem("Dashboard", DashboardView.class, VaadinIcon.DASHBOARD.create());
        SideNavItem calendarLink = new SideNavItem("Terminkalender", CalendarView.class, VaadinIcon.CALENDAR.create());

        nav.addItem(dashboardLink, calendarLink);

        Scroller scroller = new Scroller(nav);
        scroller.setClassName(LumoUtility.Flex.GROW);

        addToDrawer(brand, scroller);
    }

    @Override
    protected void afterNavigation() {
        super.afterNavigation();
        viewTitle.setText(getCurrentPageTitle());
    }

    private String getCurrentPageTitle() {
        var getContent = getContent();
        if (getContent != null) {
            if (getContent instanceof DashboardView) {
                return "Dashboard";
            } else if (getContent instanceof CalendarView) {
                return "Terminkalender";
            }
        }
        return "Arnie Booking Admin";
    }
}
