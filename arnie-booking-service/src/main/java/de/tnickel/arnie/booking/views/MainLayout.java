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
            "    background: linear-gradient(135deg, #f5f7fa 0%, #e4e7eb 50%, #d2d6dc 100%) !important;" +
            "    border: 1px solid #b7bdc6 !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255,255,255,0.8), 0 4px 10px rgba(0,0,0,0.08) !important;" +
            "    text-shadow: 0 1px 0 rgba(255,255,255,0.5);" +
            "    position: relative;" +
            "    overflow: hidden;" +
            "  }" +
            "  .metallic-card::after {" +
            "    content: '';" +
            "    position: absolute;" +
            "    top: 0; left: -150px; width: 40%; height: 100%;" +
            "    background: linear-gradient(to right, rgba(255,255,255,0) 0%, rgba(255,255,255,0.3) 50%, rgba(255,255,255,0) 100%);" +
            "    transform: skewX(-25deg);" +
            "    transition: 0.75s;" +
            "  }" +
            "  .metallic-card:hover::after {" +
            "    left: 130%;" +
            "  }" +
            "  [theme~='dark'] .metallic-card {" +
            "    background: linear-gradient(135deg, #373e47 0%, #22272e 50%, #1c2128 100%) !important;" +
            "    border: 1px solid #444c56 !important;" +
            "    box-shadow: inset 0 1px 0 rgba(255,255,255,0.1), 0 4px 12px rgba(0,0,0,0.4) !important;" +
            "    text-shadow: 0 -1px 0 rgba(0,0,0,0.6);" +
            "  }" +
            "  [theme~='dark'] .metallic-card::after {" +
            "    background: linear-gradient(to right, rgba(255,255,255,0) 0%, rgba(255,255,255,0.1) 50%, rgba(255,255,255,0) 100%);" +
            "  }" +
            "  .metallic-button {" +
            "    background: linear-gradient(to bottom, #ffffff 0%, #e1e4e8 100%) !important;" +
            "    border: 1px solid #b3b9c1 !important;" +
            "    color: #24292e !important;" +
            "    box-shadow: 0 1px 3px rgba(0,0,0,0.1) !important;" +
            "  }" +
            "  [theme~='dark'] .metallic-button {" +
            "    background: linear-gradient(to bottom, #373e47 0%, #22272e 100%) !important;" +
            "    border: 1px solid #444c56 !important;" +
            "    color: #adbac7 !important;" +
            "    box-shadow: 0 1px 3px rgba(0,0,0,0.4) !important;" +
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
