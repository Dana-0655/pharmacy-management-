package com.pharmacy.views.reports;

import com.pharmacy.entity.Sale;
import com.pharmacy.service.MedicineService;
import com.pharmacy.service.SaleService;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.time.LocalDateTime;
import java.util.List;

@Route(value = "reports", layout = MainLayout.class)
@PageTitle("Reports | PharmaCare")
@AnonymousAllowed
public class ReportView extends VerticalLayout {

    private final SaleService saleService;
    private final MedicineService medicineService;
    private final Grid<Sale> salesGrid =
        new Grid<>(Sale.class, false);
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
        title.getStyle()
            .set("color", "var(--pharmacy-green-dark)")
            .set("margin", "0");
        Paragraph sub = new Paragraph(
            "View sales reports and stock analytics");
        sub.getStyle()
            .set("color", "var(--pharmacy-text-muted)")
            .set("margin", "0");
        header.add(title, sub);
        return header;
    }

    private HorizontalLayout createSummaryCards() {
        double totalRevenue = 0.0;
        int totalSales = 0;
        int lowStock = 0;
        int expiring = 0;
        try {
            totalRevenue = saleService.getTotalRevenue();
            totalSales   = saleService.getAllSales().size();
            lowStock = medicineService
                .getLowStockMedicines().size();
            expiring = medicineService
                .getExpiringMedicines().size();
        } catch (Exception e) {
            // handle gracefully
        }

        HorizontalLayout cards = new HorizontalLayout(
            summaryCard("Total Revenue",
                "Rs. " + String.format("%.2f", totalRevenue),
                "card-green"),
            summaryCard("Total Sales",
                String.valueOf(totalSales), "card-blue"),
            summaryCard("Low Stock",
                String.valueOf(lowStock), "card-amber"),
            summaryCard("Expiring Soon",
                String.valueOf(expiring), "card-red")
        );
        cards.setWidthFull();
        cards.setSpacing(true);
        return cards;
    }

    private VerticalLayout summaryCard(
            String title, String value, String colorClass) {
        VerticalLayout card = new VerticalLayout();
        card.addClassNames("dashboard-card", colorClass);
        card.setPadding(true);
        card.setSpacing(false);
        card.add(new H3(title), new Paragraph(value));
        return card;
    }

    private HorizontalLayout createDateFilter() {
        DatePicker from = new DatePicker("From Date");
        DatePicker to = new DatePicker("To Date");

        Button filterBtn = new Button("Filter");
        filterBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        filterBtn.addClickListener(e -> {
            if (from.isEmpty() || to.isEmpty()) {
                Notification.show("Select both dates!");
                return;
            }
            try {
                List<Sale> filtered = saleService
                    .getSalesByDateRange(
                        from.getValue().atStartOfDay(),
                        to.getValue().plusDays(1)
                            .atStartOfDay());
                salesGrid.setItems(filtered);
                double total = filtered.stream()
                    .mapToDouble(s ->
                        s.getTotalAmount() != null
                            ? s.getTotalAmount() : 0.0)
                    .sum();
                revenueLabel.setText(
                    "Filtered Revenue: Rs. "
                    + String.format("%.2f", total)
                    + " | Sales: " + filtered.size());
            } catch (Exception ex) {
                Notification.show(
                    "Error: " + ex.getMessage());
            }
        });

        Button resetBtn = new Button("Reset");
        resetBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        resetBtn.addClickListener(e -> {
            from.clear();
            to.clear();
            loadAllSales();
        });

        revenueLabel.getStyle()
            .set("font-weight", "700")
            .set("color", "var(--pharmacy-green-dark)")
            .set("font-size", "1rem")
            .set("margin", "0");

        HorizontalLayout layout = new HorizontalLayout(
            from, to, filterBtn, resetBtn, revenueLabel);
        layout.addClassName("page-toolbar");
        layout.setAlignItems(Alignment.END);
        layout.setWidthFull();
        return layout;
    }

    private Grid<Sale> createSalesGrid() {
        salesGrid.addClassName("page-grid");
        salesGrid.setSizeFull();
        salesGrid.addColumn(Sale::getId)
            .setHeader("Sale ID")
            .setWidth("90px").setFlexGrow(0);
        salesGrid.addColumn(s -> {
            try {
                return s.getCustomer() != null
                    ? s.getCustomer().getName()
                    : "Walk-in";
            } catch (Exception e) {
                return "Walk-in";
            }
        }).setHeader("Customer").setFlexGrow(2);
        salesGrid.addColumn(s -> {
            try {
                return s.getSaleDate() != null
                    ? s.getSaleDate().toLocalDate().toString()
                    : "-";
            } catch (Exception e) { return "-"; }
        }).setHeader("Date").setSortable(true);
        salesGrid.addColumn(s ->
            "Rs. " + String.format("%.2f",
                s.getTotalAmount() != null
                    ? s.getTotalAmount() : 0.0))
            .setHeader("Amount").setSortable(true);
        salesGrid.addColumn(Sale::getPaymentMode)
            .setHeader("Payment");
        return salesGrid;
    }

    private void loadAllSales() {
        try {
            List<Sale> all = saleService.getAllSales();
            salesGrid.setItems(all);
            double total = saleService.getTotalRevenue();
            revenueLabel.setText(
                "Total Revenue: Rs. "
                + String.format("%.2f", total)
                + " | Sales: " + all.size());
        } catch (Exception e) {
            revenueLabel.setText("Error loading data");
        }
    }
}