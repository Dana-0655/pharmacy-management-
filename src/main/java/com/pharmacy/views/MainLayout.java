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
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@CssImport("./themes/pharmacy-theme/variables.css")
@CssImport("./themes/pharmacy-theme/components.css")
@AnonymousAllowed
public class MainLayout extends AppLayout {

    public MainLayout() {
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        Span logo = new Span();
        logo.getElement().setProperty("innerHTML",
            "<svg width='38' height='38' viewBox='0 0 38 38'>" +
            "<rect width='38' height='38' rx='10' fill='white'" +
            " fill-opacity='0.25'/>" +
            "<rect x='16' y='6' width='6' height='26'" +
            " rx='3' fill='white'/>" +
            "<rect x='6' y='16' width='26' height='6'" +
            " rx='3' fill='white'/>" +
            "</svg>"
        );

        H1 title = new H1("PharmaCare");
        title.getStyle()
            .set("margin", "0")
            .set("font-size", "1.5rem")
            .set("color", "#FFFFFF")
            .set("font-weight", "700")
            .set("letter-spacing", "1px")
            .set("text-shadow", "0 2px 8px rgba(0,0,0,0.2)");

        HorizontalLayout brand = new HorizontalLayout(logo, title);
        brand.setAlignItems(FlexComponent.Alignment.CENTER);
        brand.setSpacing(true);

        DrawerToggle toggle = new DrawerToggle();
        toggle.getStyle().set("color", "white");

        HorizontalLayout header = new HorizontalLayout(
            toggle, brand);
        header.setDefaultVerticalComponentAlignment(
            FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.getStyle().set("padding", "0 1rem");

        addToNavbar(header);
    }

    private void createDrawer() {
        Span navLabel = new Span("MENU");
        navLabel.getStyle()
            .set("font-size", "0.7rem")
            .set("font-weight", "600")
            .set("letter-spacing", "1.5px")
            .set("color", "var(--pharmacy-text-muted)")
            .set("padding", "1rem 1rem 0.5rem 1rem")
            .set("display", "block");

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Dashboard", DashboardView.class, new Icon("vaadin", "dashboard")));
        nav.addItem(new SideNavItem("Medicines", MedicineView.class, new Icon("vaadin", "pills")));
        nav.addItem(new SideNavItem("Categories", CategoryView.class, new Icon("vaadin", "tag")));
        nav.addItem(new SideNavItem("Suppliers", SupplierView.class, new Icon("vaadin", "truck")));
        nav.addItem(new SideNavItem("Customers", CustomerView.class, new Icon("vaadin", "users")));
        nav.addItem(new SideNavItem("Billing", BillingView.class, new Icon("vaadin", "invoice")));
        nav.addItem(new SideNavItem("Reports", ReportView.class, new Icon("vaadin", "chart")));
        nav.addItem(new SideNavItem("Users", UserView.class, new Icon("vaadin", "user-check")));

        VerticalLayout drawer = new VerticalLayout(navLabel, nav);
        drawer.setPadding(false);
        drawer.setSpacing(false);
        addToDrawer(drawer);
    }
}
