package com.pharmacy.views.reports;

import com.pharmacy.entity.Sale;
import com.pharmacy.service.*;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.*;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.RolesAllowed;
import java.time.LocalDateTime;
import java.util.List;

@Route(value = "reports", layout = MainLayout.class)
@PageTitle("Reports | PharmaCare")
@RolesAllowed({ "ADMIN", "PHARMACIST" })
public class ReportView extends VerticalLayout {

    private final SaleService saleService;
    private final MedicineService medicineService;
    private final Grid<Sale> salesGrid = new Grid<>(Sale.class, false);
    private final Paragraph revenueLabel = new Paragraph();

    public ReportView(SaleService saleService,
            MedicineService medicineService) {
        this.saleService = saleService;
        this.medicineService = medicineService;

        addClassName("view-container");
        setSizeFull();
        setPadding(false);

        add(createHeader(), createSummaryCards(),
                createDateFilter(), createSalesGrid());
        loadAllSales();
    }

    private VerticalLayout createHeader() {
        VerticalLayout header = new VerticalLayout();
        header.addClassName("page-header");
        header.setPadding(false);
        header.setSpacing(false);
        H2 title = new H2("Reports & Analytics");
        title.getStyle().set("color", "var(--pharmacy-green-dark)").set("margin", "0");
        Paragraph sub = new Paragraph("View sales reports and stock analytics");
        sub.getStyle().set("color", "var(--pharmacy-text-muted)").set("margin", "0");
        header.add(title, sub);
        return header;
    }

    private HorizontalLayout createSummaryCards() {
        double totalRevenue = saleService.getTotalRevenue();
        int totalSales = saleService.getAllSales().size();
        int lowStock = medicineService.getLowStockMedicines().size();
        int expiring = medicineService.getExpiringMedicines().size();

        HorizontalLayout cards = new HorizontalLayout(
                summaryCard("Total Revenue", "₹ " + String.format("%.2f", totalRevenue), "card-green"),
                summaryCard("Total Sales", String.valueOf(totalSales), "card-blue"),
                summaryCard("Low Stock Items", String.valueOf(lowStock), "card-amber"),
                summaryCard("Expiring (3 months)", String.valueOf(expiring), "card-red"));
        cards.setWidthFull();
        return cards;
    }

    private VerticalLayout summaryCard(String title, String value, String color) {
        VerticalLayout card = new VerticalLayout();
        card.addClassNames("dashboard-card", color);
        card.setPadding(true);
        card.setSpacing(false);
        H3 t = new H3(title);
        Paragraph v = new Paragraph(value);
        card.add(t, v);
        return card;
    }

    private HorizontalLayout createDateFilter() {
        DatePicker from = new DatePicker("From Date");
        DatePicker to = new DatePicker("To Date");

        Button filter = new Button("Filter");
        filter.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        filter.addClickListener(e -> {
            if (from.isEmpty() || to.isEmpty()) {
                Notification.show("Select both dates!");
                return;
            }
            List<Sale> filtered = saleService.getSalesByDateRange(
                    from.getValue().atStartOfDay(),
                    to.getValue().plusDays(1).atStartOfDay());
            salesGrid.setItems(filtered);
            double total = filtered.stream()
                    .mapToDouble(Sale::getTotalAmount).sum();
            revenueLabel.setText(
                    "Filtered Revenue: ₹ " + String.format("%.2f", total));
        });

        Button reset = new Button("Reset");
        reset.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        reset.addClickListener(e -> {
            loadAllSales();
            from.clear();
            to.clear();
        });

        revenueLabel.getStyle()
                .set("font-weight", "700")
                .set("color", "var(--pharmacy-green-dark)")
                .set("font-size", "1.1rem");

        HorizontalLayout layout = new HorizontalLayout(
                from, to, filter, reset, revenueLabel);
        layout.addClassName("page-toolbar");
        layout.setAlignItems(FlexComponent.Alignment.END);
        layout.setWidthFull();
        return layout;
    }

    private Grid<Sale> createSalesGrid() {
        salesGrid.addClassName("page-grid");
        salesGrid.setSizeFull();
        salesGrid.addColumn(Sale::getId).setHeader("Sale ID").setWidth("80px").setFlexGrow(0);
        salesGrid.addColumn(s -> s.getCustomer() != null
                ? s.getCustomer().getName()
                : "Walk-in")
                .setHeader("Customer").setFlexGrow(2);
        salesGrid.addColumn(s -> s.getSaleDate() != null
                ? s.getSaleDate().toLocalDate().toString()
                : "")
                .setHeader("Date").setSortable(true);
        salesGrid.addColumn(s -> "₹ " + String.format("%.2f", s.getTotalAmount()))
                .setHeader("Total Amount").setSortable(true);
        salesGrid.addColumn(Sale::getPaymentMode).setHeader("Payment");
        salesGrid.addColumn(s -> s.getSaleItems() != null
                ? s.getSaleItems().size()
                : 0)
                .setHeader("Items");
        return salesGrid;
    }

    private void loadAllSales() {
        List<Sale> all = saleService.getAllSales();
        salesGrid.setItems(all);
        double total = saleService.getTotalRevenue();
        revenueLabel.setText(
                "Total Revenue: ₹ " + String.format("%.2f", total));
    }
}
