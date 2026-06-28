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
            "    background: url('/images/bright_silver_metal_bg.png') !important;" +
            "    background-size: cover !important;" +
            "    background-attachment: fixed !important;" +
            "    background-position: center !important;" +
            "    margin: 0;" +
            "  }" +
            "  [theme~='dark'] body {" +
            "    background: linear-gradient(rgba(20, 24, 33, 0.45), rgba(20, 24, 33, 0.45)), url('/images/bright_silver_metal_bg.png') !important;" +
            "  }" +
            "  vaadin-app-layout {" +
            "    background: transparent !important;" +
            "  }" +
            "  .app-view {" +
            "    background: rgba(235, 238, 242, 0.45) url('/images/bright_silver_metal_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    border: 3px solid #d0d5dd !important;" +
            "    border-radius: 20px !important;" +
            "    box-shadow: inset 0 2px 10px rgba(0,0,0,0.06), 0 8px 30px rgba(0,0,0,0.08) !important;" +
            "    margin: 16px !important;" +
            "    padding: 24px !important;" +
            "  }" +
            "  [theme~='dark'] .app-view {" +
            "    background: rgba(30, 35, 45, 0.55) url('/images/bright_silver_metal_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    border: 3px solid #3f4756 !important;" +
            "    box-shadow: inset 0 2px 15px rgba(0,0,0,0.4), 0 8px 35px rgba(0,0,0,0.3) !important;" +
            "  }" +
            "  vaadin-vertical-layout, vaadin-split-layout, vaadin-scroller {" +
            "    background: transparent !important;" +
            "  }" +
            "  vaadin-app-layout [slot='navbar'] {" +
            "    background: rgba(255, 255, 255, 0.65) !important;" +
            "    backdrop-filter: blur(20px) !important;" +
            "    -webkit-backdrop-filter: blur(20px) !important;" +
            "    border-bottom: 2px solid #b8c0cc !important;" +
            "  }" +
            "  [theme~='dark'] vaadin-app-layout [slot='navbar'] {" +
            "    background: rgba(18, 22, 28, 0.75) !important;" +
            "    border-bottom: 2px solid #3d4655 !important;" +
            "  }" +
            "  vaadin-app-layout [slot='drawer'] {" +
            "    background: url('/images/brushed_aluminum_card_bg.png') !important;" +
            "    background-size: cover !important;" +
            "    border-right: 2px solid #b8c0cc !important;" +
            "    box-shadow: 2px 0 10px rgba(0,0,0,0.1) !important;" +
            "  }" +
            "  [theme~='dark'] vaadin-app-layout [slot='drawer'] {" +
            "    background: linear-gradient(rgba(20, 24, 33, 0.5), rgba(20, 24, 33, 0.5)), url('/images/brushed_aluminum_card_bg.png') !important;" +
            "    border-right: 2px solid #3d4655 !important;" +
            "  }" +
            "  vaadin-side-nav-item[active]::part(link) {" +
            "    background: rgba(162, 255, 0, 0.15) !important;" +
            "    border-left: 4px solid #a2ff00 !important;" +
            "    color: #1f2328 !important;" +
            "    font-weight: bold !important;" +
            "  }" +
            "  [theme~='dark'] vaadin-side-nav-item[active]::part(link) {" +
            "    background: rgba(162, 255, 0, 0.1) !important;" +
            "    color: #ffffff !important;" +
            "  }" +
            "  vaadin-side-nav-item[active] vaadin-icon {" +
            "    background: #a2ff00 !important;" +
            "    color: #000000 !important;" +
            "    border-radius: 8px !important;" +
            "    padding: 4px !important;" +
            "  }" +
            "  vaadin-side-nav-item vaadin-icon {" +
            "    padding: 4px !important;" +
            "    border-radius: 8px !important;" +
            "    transition: all 0.2s ease;" +
            "  }" +
            "  .metallic-card {" +
            "    background: rgba(255, 255, 255, 0.85) url('/images/brushed_aluminum_card_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 2px solid #b8c0cc !important;" +
            "    box-shadow: 0 8px 24px rgba(0,0,0,0.08), inset 0 1px 0 #ffffff !important;" +
            "    border-radius: 16px !important;" +
            "    position: relative;" +
            "    overflow: hidden;" +
            "    transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);" +
            "  }" +
            "  .metallic-card::after {" +
            "    content: '';" +
            "    position: absolute;" +
            "    top: 0; left: -150px; width: 45%; height: 100%;" +
            "    background: linear-gradient(to right, rgba(255,255,255,0) 0%, rgba(255,255,255,0.2) 50%, rgba(255,255,255,0) 100%);" +
            "    transform: skewX(-25deg);" +
            "    transition: 0.75s;" +
            "  }" +
            "  .metallic-card:hover::after {" +
            "    left: 130%;" +
            "  }" +
            "  .metallic-card:hover {" +
            "    transform: translateY(-3px);" +
            "    box-shadow: 0 12px 30px rgba(0,0,0,0.12), inset 0 1px 0 #ffffff !important;" +
            "  }" +
            "  [theme~='dark'] .metallic-card {" +
            "    background: rgba(30, 35, 45, 0.8) url('/images/brushed_aluminum_card_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 2px solid #3d4655 !important;" +
            "    box-shadow: 0 8px 32px rgba(0,0,0,0.35), inset 0 1px 0 rgba(255,255,255,0.06) !important;" +
            "  }" +
            "  .metal-text {" +
            "    background: linear-gradient(to right, #1f2328, #4a515a, #1f2328);" +
            "    -webkit-background-clip: text;" +
            "    -webkit-text-fill-color: transparent;" +
            "    font-weight: 800 !important;" +
            "    text-shadow: 0 1px 1px rgba(255,255,255,0.5);" +
            "  }" +
            "  [theme~='dark'] .metal-text {" +
            "    background: linear-gradient(to right, #ffffff, #c9d1d9, #ffffff);" +
            "    -webkit-background-clip: text;" +
            "    -webkit-text-fill-color: transparent;" +
            "    text-shadow: 0 0 8px rgba(255,255,255,0.1);" +
            "  }" +
            "  .metal-chip {" +
            "    background: rgba(255,255,255,0.85) url('/images/brushed_aluminum_card_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 2px solid #b8c0cc !important;" +
            "    box-shadow: 0 4px 10px rgba(0,0,0,0.05), inset 0 1px 0 #ffffff !important;" +
            "  }" +
            "  [theme~='dark'] .metal-chip {" +
            "    background: rgba(30, 35, 45, 0.85) url('/images/brushed_aluminum_card_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    background-size: cover !important;" +
            "    border: 2px solid #3d4655 !important;" +
            "    box-shadow: 0 4px 10px rgba(0,0,0,0.3) !important;" +
            "  }" +
            "  vaadin-grid {" +
            "    background: rgba(255, 255, 255, 0.75) !important;" +
            "    backdrop-filter: blur(10px) !important;" +
            "    -webkit-backdrop-filter: blur(10px) !important;" +
            "    border-radius: 14px !important;" +
            "    border: 2px solid #b8c0cc !important;" +
            "    box-shadow: 0 8px 24px rgba(0,0,0,0.05) !important;" +
            "  }" +
            "  [theme~='dark'] vaadin-grid {" +
            "    background: rgba(22, 26, 33, 0.85) !important;" +
            "    border: 2px solid #3d4655 !important;" +
            "    box-shadow: 0 8px 24px rgba(0,0,0,0.25) !important;" +
            "  }" +
            "  .time-sidebar-cell {" +
            "    background: linear-gradient(135deg, #eaeaea 0%, #d5d5d5 100%) !important;" +
            "    border: 2px solid #b0b5bc !important;" +
            "    color: #1f2328 !important;" +
            "    font-weight: bold !important;" +
            "    border-radius: 8px !important;" +
            "    box-shadow: inset 0 1px 0 #ffffff, 0 3px 6px rgba(0,0,0,0.1) !important;" +
            "    text-shadow: 0 1px 0 rgba(255,255,255,0.8);" +
            "  }" +
            "  [theme~='dark'] .time-sidebar-cell {" +
            "    background: linear-gradient(135deg, #2e3440 0%, #1e222b 100%) !important;" +
            "    border: 2px solid #4c566a !important;" +
            "    color: #eaecef !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255,255,255,0.08), 0 3px 6px rgba(0,0,0,0.3) !important;" +
            "    text-shadow: 0 -1px 0 rgba(0,0,0,0.5);" +
            "  }" +
            "  .calendar-cell-free {" +
            "    background: linear-gradient(135deg, #f3f5f8 0%, #e2e6ea 100%) !important;" +
            "    border: 2px solid #b8c0cc !important;" +
            "    color: #2c3e50 !important;" +
            "    border-radius: 12px !important;" +
            "    box-shadow: inset 0 1px 0 #ffffff, 2px 2px 5px rgba(0,0,0,0.08), -2px -2px 5px #ffffff !important;" +
            "    text-shadow: 0 1px 0 #ffffff;" +
            "    transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);" +
            "    font-weight: 700 !important;" +
            "  }" +
            "  .calendar-cell-free:hover {" +
            "    background: linear-gradient(135deg, #ffffff 0%, #edf1f4 100%) !important;" +
            "    box-shadow: inset 0 1px 0 #ffffff, 4px 4px 10px rgba(0,0,0,0.12), -4px -4px 10px #ffffff !important;" +
            "    transform: translateY(-1px);" +
            "    border-color: #a2ff00 !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-free {" +
            "    background: linear-gradient(135deg, #2a303b 0%, #1e2229 100%) !important;" +
            "    border: 2px solid #444f63 !important;" +
            "    color: #c9d1d9 !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.05), 3px 3px 6px rgba(0, 0, 0, 0.4), -3px -3px 6px rgba(255, 255, 255, 0.02) !important;" +
            "    text-shadow: 0 -1px 0 rgba(0,0,0,0.5);" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-free:hover {" +
            "    background: linear-gradient(135deg, #353c4a 0%, #252a33 100%) !important;" +
            "    border-color: #a2ff00 !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.1), 5px 5px 12px rgba(0, 0, 0, 0.5), -4px -4px 12px rgba(255, 255, 255, 0.04) !important;" +
            "    transform: translateY(-1px);" +
            "  }" +
            "  .calendar-cell-booked {" +
            "    background: linear-gradient(135deg, #1b211d 0%, #0d120e 100%) !important;" +
            "    border: 3px solid #a2ff00 !important;" +
            "    color: #a2ff00 !important;" +
            "    border-radius: 12px !important;" +
            "    box-shadow: 0 0 12px rgba(162, 255, 0, 0.4), inset 0 2px 5px rgba(0,0,0,0.5) !important;" +
            "    text-shadow: 0 0 4px rgba(162, 255, 0, 0.6);" +
            "    font-weight: bold !important;" +
            "    transition: all 0.2s ease;" +
            "  }" +
            "  .calendar-cell-booked:hover {" +
            "    box-shadow: 0 0 20px rgba(162, 255, 0, 0.6), inset 0 2px 5px rgba(0,0,0,0.5) !important;" +
            "    transform: translateY(-1px);" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-booked {" +
            "    background: linear-gradient(135deg, #1b211d 0%, #0d120e 100%) !important;" +
            "    border: 3px solid #a2ff00 !important;" +
            "    color: #a2ff00 !important;" +
            "    box-shadow: 0 0 12px rgba(162, 255, 0, 0.4), inset 0 2px 5px rgba(0,0,0,0.5) !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-booked:hover {" +
            "    border-color: #a2ff00 !important;" +
            "  }" +
            "  .week-grid-container {" +
            "    background: rgba(240, 242, 245, 0.7) url('/images/bright_silver_metal_bg.png') !important;" +
            "    background-blend-mode: overlay !important;" +
            "    border: 2px solid #b8c0cc !important;" +
            "    border-radius: 16px !important;" +
            "    padding: 20px !important;" +
            "    box-shadow: inset 0 2px 5px rgba(0,0,0,0.05), 0 4px 15px rgba(0,0,0,0.05) !important;" +
            "  }" +
            "  [theme~='dark'] .week-grid-container {" +
            "    background: rgba(22, 26, 33, 0.85) url('/images/bright_silver_metal_bg.png') !important;" +
            "    border: 2px solid #3d4655 !important;" +
            "    box-shadow: inset 0 2px 10px rgba(0,0,0,0.4), 0 4px 20px rgba(0,0,0,0.3) !important;" +
            "  }" +
            "  .calendar-header-cell {" +
            "    background: linear-gradient(135deg, #eaeaea 0%, #d8d8d8 100%) !important;" +
            "    border: 2px solid #b8c0cc !important;" +
            "    border-radius: 8px !important;" +
            "    box-shadow: inset 0 1px 0 #ffffff, 0 2px 4px rgba(0,0,0,0.05) !important;" +
            "    color: #2c3e50 !important;" +
            "    text-align: center !important;" +
            "    text-shadow: 0 1px 0 rgba(255,255,255,0.8);" +
            "    font-weight: 700 !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-header-cell {" +
            "    background: linear-gradient(135deg, #2e3440 0%, #20242c 100%) !important;" +
            "    border: 2px solid #3d4655 !important;" +
            "    color: #eaecef !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.08) !important;" +
            "    text-shadow: 0 -1px 0 rgba(0,0,0,0.5);" +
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
            "    background: linear-gradient(135deg, #a2ff00, #7fff00) !important;" +
            "    color: #000000 !important;" +
            "    padding: 10px !important;" +
            "    border-radius: 12px !important;" +
            "    box-shadow: 0 4px 10px rgba(162, 255, 0, 0.4) !important;" +
            "    display: flex;" +
            "    align-items: center;" +
            "    justify-content: center;" +
            "  }" +
            "  .arnie-wordmark {" +
            "    font-size: 1.5rem !important;" +
            "    font-weight: 900 !important;" +
            "    letter-spacing: -0.5px !important;" +
            "    color: #1f2328 !important;" +
            "    text-shadow: 0 1px 0 #ffffff;" +
            "  }" +
            "  [theme~='dark'] .arnie-wordmark {" +
            "    color: #ffffff !important;" +
            "    text-shadow: 0 -1px 0 rgba(0,0,0,0.5);" +
            "  }" +
            "  .arnie-tagline {" +
            "    font-size: 0.7rem !important;" +
            "    font-weight: bold !important;" +
            "    letter-spacing: 2px !important;" +
            "    color: #1b5e20 !important;" +
            "  }" +
            "  [theme~='dark'] .arnie-tagline {" +
            "    color: #a2ff00 !important;" +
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
