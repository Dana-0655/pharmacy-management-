package com.pharmacy.views;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.tabs.Tab;

public class MainLayout extends AppLayout {

    public MainLayout() {
        DrawerToggle toggle = new DrawerToggle();
        H1 title = new H1("Pharmacy Management");
        title.addClassNames("text-l-h2");

        HorizontalLayout header = new HorizontalLayout(toggle, title);
        header.setWidthFull();
        header.addClassNames("py-0", "px-m");

        Tabs tabs = new Tabs();
tabs.add(new Tab(new RouterLink("dashboard", com.pharmacy.views.dashboard.DashboardView.class)));
tabs.add(new Tab(new RouterLink("medicine", com.pharmacy.views.inventory.MedicineView.class)));
tabs.add(new Tab(new RouterLink("category", com.pharmacy.views.category.CategoryView.class)));
tabs.add(new Tab(new RouterLink("billing", com.pharmacy.views.billing.BillingView.class)));
tabs.add(new Tab(new com.vaadin.flow.component.html.Span("Customers")));
tabs.add(new Tab(new RouterLink("suppliers", com.pharmacy.views.suppliers.SupplierView.class)));
tabs.add(new Tab(new RouterLink("users", com.pharmacy.views.users.UserView.class)));

        addToDrawer(tabs);
        addToNavbar(header);
    }
}

