package com.pharmacy.views.dashboard;

import com.pharmacy.service.CustomerService;
import com.pharmacy.service.MedicineService;
import com.pharmacy.service.SaleService;
import com.pharmacy.service.SupplierService;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "dashboard", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@PageTitle("Dashboard | PharmaCare")
@AnonymousAllowed
public class DashboardView extends VerticalLayout {

    public DashboardView(MedicineService medicineService,
                         SaleService saleService,
                         SupplierService supplierService,
                         CustomerService customerService) {
        addClassName("view-container");
        setSizeFull();
        setPadding(false);
        setSpacing(true);

        VerticalLayout header = new VerticalLayout();
        header.addClassName("page-header");
        header.setPadding(false);
        header.setSpacing(false);

        H2 pageTitle = new H2("Dashboard");
        pageTitle.getStyle()
            .set("margin", "0")
            .set("color", "var(--pharmacy-green-dark)");

        Paragraph pageSubtitle = new Paragraph(
            "Welcome back! Here is your pharmacy overview.");
        pageSubtitle.getStyle()
            .set("margin", "0")
            .set("color", "var(--pharmacy-text-muted)");

        header.add(pageTitle, pageSubtitle);

        int totalMeds      = medicineService.getAllMedicines().size();
        int lowStock       = medicineService.getLowStockMedicines().size();
        int expiring       = medicineService.getExpiringMedicines().size();
        double revenue     = saleService.getTotalRevenue();
        long todaySales    = saleService.getTodaySalesCount();
        int totalSuppliers = supplierService.getAllSuppliers().size();
        int totalCustomers = customerService.getAllCustomers().size();

        HorizontalLayout row1 = new HorizontalLayout(
            createCard("Total Medicines",
                String.valueOf(totalMeds), "card-green"),
            createCard("Low Stock",
                String.valueOf(lowStock), "card-amber"),
            createCard("Expiring Soon",
                String.valueOf(expiring), "card-red"),
            createCard("Total Revenue",
                "Rs. " + String.format("%.2f", revenue),
                "card-blue")
        );
        row1.setWidthFull();
        row1.setSpacing(true);

        HorizontalLayout row2 = new HorizontalLayout(
            createCard("Today Sales",
                String.valueOf(todaySales), "card-green"),
            createCard("Suppliers",
                String.valueOf(totalSuppliers), "card-blue"),
            createCard("Customers",
                String.valueOf(totalCustomers), "card-green")
        );
        row2.setWidthFull();
        row2.setSpacing(true);

        add(header, row1, row2);
    }

    private VerticalLayout createCard(
            String title, String value, String colorClass) {
        VerticalLayout card = new VerticalLayout();
        card.addClassNames("dashboard-card", colorClass);
        card.setPadding(true);
        card.setSpacing(false);
        card.add(new H3(title), new Paragraph(value));
        return card;
    }
}