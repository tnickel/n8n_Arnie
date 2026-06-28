package de.tnickel.arnie.booking.views;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.theme.lumo.Lumo;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class MainLayout extends AppLayout {

    private H1 viewTitle;
    private boolean isDarkTheme = false;

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addHeaderContent();
        addDrawerContent();

        // Inject metallic CSS rules dynamically
        UI.getCurrent().getPage().executeJs(
            "const style = document.createElement('style');" +
            "style.innerHTML = `" +
            "  .metallic-card {" +
            "    background: linear-gradient(135deg, #f5f7fa 0%, #c9ccd1 35%, #e3e6ea 60%, #babbc0 100%) !important;" +
            "    border: 1px solid #a3aab3 !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255,255,255,0.9), inset 0 -1px 0 rgba(0,0,0,0.1), 0 6px 12px rgba(0,0,0,0.06) !important;" +
            "    text-shadow: 0 1px 0 rgba(255,255,255,0.8);" +
            "    border-radius: 12px !important;" +
            "    position: relative;" +
            "    overflow: hidden;" +
            "    transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);" +
            "  }" +
            "  .metallic-card::after {" +
            "    content: '';" +
            "    position: absolute;" +
            "    top: 0; left: -150px; width: 45%; height: 100%;" +
            "    background: linear-gradient(to right, rgba(255,255,255,0) 0%, rgba(255,255,255,0.4) 50%, rgba(255,255,255,0) 100%);" +
            "    transform: skewX(-25deg);" +
            "    transition: 0.75s;" +
            "  }" +
            "  .metallic-card:hover::after {" +
            "    left: 130%;" +
            "  }" +
            "  .metallic-card:hover {" +
            "    transform: translateY(-2px);" +
            "    box-shadow: inset 0 1px 0 rgba(255,255,255,0.9), inset 0 -1px 0 rgba(0,0,0,0.1), 0 12px 24px rgba(0,0,0,0.12) !important;" +
            "  }" +
            "  [theme~='dark'] .metallic-card {" +
            "    background: linear-gradient(135deg, #373e47 0%, #1e2227 35%, #2c323a 60%, #191c21 100%) !important;" +
            "    border: 1px solid #4a535e !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255,255,255,0.15), inset 0 -1px 0 rgba(0,0,0,0.4), 0 8px 20px rgba(0,0,0,0.45) !important;" +
            "    text-shadow: 0 -1px 0 rgba(0,0,0,0.7);" +
            "  }" +
            "  [theme~='dark'] .metallic-card::after {" +
            "    background: linear-gradient(to right, rgba(255,255,255,0) 0%, rgba(255,255,255,0.12) 50%, rgba(255,255,255,0) 100%);" +
            "  }" +
            "  .time-sidebar-cell {" +
            "    background: linear-gradient(135deg, #2b3038 0%, #1b1e22 100%) !important;" +
            "    border: 1px solid #141619 !important;" +
            "    color: #eaecef !important;" +
            "    font-weight: bold !important;" +
            "    border-radius: 6px !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255,255,255,0.1), 0 2px 4px rgba(0,0,0,0.15) !important;" +
            "    text-shadow: 0 -1px 0 rgba(0,0,0,0.5);" +
            "  }" +
            "  .calendar-cell-free {" +
            "    background-color: rgba(46, 204, 113, 0.04) !important;" +
            "    border: 1px dashed #b3e6c4 !important;" +
            "    color: #27ae60 !important;" +
            "    border-radius: 8px !important;" +
            "    transition: all 0.2s ease;" +
            "  }" +
            "  .calendar-cell-free:hover {" +
            "    background-color: rgba(46, 204, 113, 0.08) !important;" +
            "    border-color: #2ecc71 !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-free {" +
            "    background-color: rgba(46, 204, 113, 0.03) !important;" +
            "    border: 1px dashed #2d5a3d !important;" +
            "    color: #2ecc71 !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-free:hover {" +
            "    background-color: rgba(46, 204, 113, 0.06) !important;" +
            "    border-color: #2ecc71 !important;" +
            "  }" +
            "  .calendar-cell-booked {" +
            "    background: linear-gradient(135deg, #e8f0fe 0%, #d2e3fc 100%) !important;" +
            "    border: 1px solid #8ab4f8 !important;" +
            "    color: #174ea6 !important;" +
            "    border-radius: 8px !important;" +
            "    box-shadow: 0 4px 6px rgba(23,78,166,0.08), inset 0 1px 0 rgba(255,255,255,0.9) !important;" +
            "    transition: all 0.2s ease;" +
            "  }" +
            "  .calendar-cell-booked:hover {" +
            "    transform: translateY(-1px);" +
            "    box-shadow: 0 6px 12px rgba(23,78,166,0.15), inset 0 1px 0 rgba(255,255,255,0.9) !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-booked {" +
            "    background: linear-gradient(135deg, #1b3a57 0%, #102a43 100%) !important;" +
            "    border: 1px solid #243b53 !important;" +
            "    color: #d9e2ec !important;" +
            "    box-shadow: 0 4px 6px rgba(0,0,0,0.3), inset 0 1px 0 rgba(255,255,255,0.08) !important;" +
            "  }" +
            "  [theme~='dark'] .calendar-cell-booked:hover {" +
            "    border-color: #486581 !important;" +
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

        // Theme Toggle Button
        Button themeToggleBtn = new Button(new Icon(VaadinIcon.ADJUST));
        themeToggleBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        themeToggleBtn.setTooltipText("Farbschema wechseln");
        themeToggleBtn.addClickListener(e -> {
            isDarkTheme = !isDarkTheme;
            var js = "document.documentElement.setAttribute('theme', '" 
                    + (isDarkTheme ? Lumo.DARK : Lumo.LIGHT) + "')";
            UI.getCurrent().getPage().executeJs(js);
            themeToggleBtn.setIcon(new Icon(isDarkTheme ? VaadinIcon.SUN_O : VaadinIcon.ADJUST));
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
        Span appName = new Span("Arnie Admin");
        appName.addClassNames(
                LumoUtility.FontSize.XLARGE,
                LumoUtility.FontWeight.BOLD,
                LumoUtility.TextColor.PRIMARY,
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

        HorizontalLayout drawerHeader = new HorizontalLayout(appName);
        drawerHeader.setAlignItems(FlexComponent.Alignment.CENTER);
        
        addToDrawer(drawerHeader, scroller);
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
