package com.pharmacy.views;

import com.pharmacy.views.billing.BillingView;
import com.pharmacy.views.category.CategoryView;
import com.pharmacy.views.customers.CustomerView;
import com.pharmacy.views.dashboard.DashboardView;
import com.pharmacy.views.inventory.MedicineView;
import com.pharmacy.views.reports.ReportView;
import com.pharmacy.views.suppliers.SupplierView;
import com.pharmacy.views.users.UserView;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.server.auth.AnonymousAllowed;


@CssImport("./css/pharmacy-theme.css")
@AnonymousAllowed
public class MainLayout extends AppLayout {

    public MainLayout() {
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        // Pharmacy cross logo
        Span logo = new Span();
        logo.getElement().setProperty("innerHTML",
            "<svg width='48' height='48' viewBox='0 0 36 36'>" +
            "<rect width='36' height='36' rx='10' fill='white' fill-opacity='0.9'/>" +
            "<rect x='15' y='6' width='6' height='24' rx='3' fill='white'/>" +
            "<rect x='6' y='15' width='24' height='6' rx='3' fill='white'/>" +
            "</svg>"
        );

        H1 title = new H1("PharmaCare");
        title.getStyle()
            .set("margin", "0")
            .set("font-size", "1.8rem")
            .set("color", "white")
            .set("font-weight", "800")
            .set("text-shadow", "0 2px 4px rgba(0,0,0,0.3)");

        HorizontalLayout brand = new HorizontalLayout(logo, title);
        brand.setAlignItems(FlexComponent.Alignment.CENTER);
        brand.setSpacing(true);

        DrawerToggle toggle = new DrawerToggle();
        toggle.getStyle().set("color", "white");

        HorizontalLayout header = new HorizontalLayout(toggle, brand);
        header.setDefaultVerticalComponentAlignment(
            FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.getStyle()
            .set("padding", "0.75rem 1rem")
            .set("background", "linear-gradient(135deg, var(--color-primary) 0%, var(--color-secondary) 100%) !important");

        addToNavbar(header);
    }

    private void createDrawer() {
        // Menu label
        Span navLabel = new Span("MENU");
        navLabel.getStyle()
            .set("font-size", "0.7rem")
            .set("font-weight", "600")
            .set("letter-spacing", "1.5px")
            .set("color", "var(--pharmacy-text-muted)")
            .set("padding", "1rem 1rem 0.5rem 1rem")
            .set("display", "block");

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem(
            "Dashboard",   DashboardView.class,  VaadinIcon.DASHBOARD.create()));
        nav.addItem(new SideNavItem(
            "Medicines",   MedicineView.class,   VaadinIcon.PILL.create()));
        nav.addItem(new SideNavItem(
            "Categories",  CategoryView.class,   VaadinIcon.TICKET.create()));
        nav.addItem(new SideNavItem(
            "Suppliers",   SupplierView.class,   VaadinIcon.TRUCK.create()));
        nav.addItem(new SideNavItem(
            "Customers",   CustomerView.class,   VaadinIcon.USERS.create()));
        nav.addItem(new SideNavItem(
"Billing",     BillingView.class,    VaadinIcon.INVOICE.create()
        ));

        nav.addItem(new SideNavItem(
            "Reports",     ReportView.class,     VaadinIcon.CHART.create()));
        nav.addItem(new SideNavItem(
            "Users",       UserView.class,       VaadinIcon.USER_CHECK.create()));

        VerticalLayout drawerContent = new VerticalLayout(navLabel, nav);
        drawerContent.setPadding(false);
        drawerContent.setSpacing(false);

        addToDrawer(drawerContent);
    }
}
