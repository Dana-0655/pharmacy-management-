package com.pharmacy.views.dashboard;

import com.pharmacy.service.*;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.router.*;
import com.pharmacy.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "dashboard", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@PageTitle("Dashboard | PharmaCare")
@RolesAllowed({ "ADMIN", "PHARMACIST", "CASHIER" })
public class DashboardView extends VerticalLayout {

    public DashboardView(MedicineService medicineService,
            SaleService saleService,
            SupplierService supplierService,
            CustomerService customerService) {
        addClassName("view-container");
        setSizeFull();
        setSpacing(true);
        setPadding(false);

        // Header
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

        // Stat cards row
        int totalMeds = medicineService.getAllMedicines().size();
        int lowStock = medicineService.getLowStockMedicines().size();
        int expiring = medicineService.getExpiringMedicines().size();
        double revenue = saleService.getTotalRevenue();
        long todaySales = saleService.getTodaySalesCount();
        int totalSuppliers = supplierService.getAllSuppliers().size();
        int totalCustomers = customerService.getAllCustomers().size();

        HorizontalLayout row1 = new HorizontalLayout(
                createCard("Total Medicines",
                        String.valueOf(totalMeds), "vaadin:pills", "card-green"),
                createCard("Low Stock",
                        String.valueOf(lowStock), "vaadin:warning", "card-amber"),
                createCard("Expiring Soon",
                        String.valueOf(expiring), "vaadin:clock", "card-red"),
                createCard("Total Revenue",
                        "₹ " + String.format("%.2f", revenue),
                        "vaadin:money", "card-blue"));
        row1.setWidthFull();
        row1.setSpacing(true);

        HorizontalLayout row2 = new HorizontalLayout(
                createCard("Today's Sales",
                        String.valueOf(todaySales), "vaadin:cart", "card-green"),
                createCard("Suppliers",
                        String.valueOf(totalSuppliers), "vaadin:truck", "card-blue"),
                createCard("Customers",
                        String.valueOf(totalCustomers), "vaadin:users", "card-green"));
        row2.setWidthFull();
        row2.setSpacing(true);

        add(header, row1, row2);
    }

    private VerticalLayout createCard(String title,
            String value, String icon, String colorClass) {
        VerticalLayout card = new VerticalLayout();
        card.addClassNames("dashboard-card", colorClass);
        card.setPadding(true);
        card.setSpacing(false);

        H3 cardTitle = new H3(title);
        Paragraph cardValue = new Paragraph(value);

        card.add(cardTitle, cardValue);
        return card;
    }
}
