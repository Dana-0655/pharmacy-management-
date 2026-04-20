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
import jakarta.annotation.security.RolesAllowed;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Route(value = "reports", layout = MainLayout.class)
@PageTitle("Reports | PharmaCare")
@RolesAllowed({"ADMIN", "PHARMACIST"})
public class ReportView extends VerticalLayout {

    private final SaleService saleService;
    private final MedicineService medicineService;

    private final Grid<Sale> salesGrid = new Grid<>(Sale.class, false);
    private final Paragraph revenueLabel = new Paragraph();
    private final Paragraph totalSalesLabel = new Paragraph();

    public ReportView(SaleService saleService,
                      MedicineService medicineService) {
        this.saleService = saleService;
        this.medicineService = medicineService;

        addClassName("view-container");
        setSizeFull();
        setPadding(false);

        add(
            createHeader(),
            createSummaryCards(),
            createDateFilter(),
            createSalesGrid()
        );

        loadAllSales();
    }

    // ─── Header ───────────────────────────────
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

    // ─── Summary Cards ────────────────────────
    private HorizontalLayout createSummaryCards() {
        // Safely get all values
        double totalRevenue = 0.0;
        int totalSales = 0;
        int lowStock = 0;
        int expiring = 0;

        try {
            totalRevenue = saleService.getTotalRevenue();
            totalSales   = saleService.getAllSales().size();
            lowStock     = medicineService.getLowStockMedicines().size();
            expiring     = medicineService.getExpiringMedicines().size();
        } catch (Exception e) {
            // handle gracefully
        }

        HorizontalLayout cards = new HorizontalLayout(
            summaryCard("Total Revenue",
                "₹ " + String.format("%.2f", totalRevenue),
                "card-green"),
            summaryCard("Total Sales",
                String.valueOf(totalSales),
                "card-blue"),
            summaryCard("Low Stock Items",
                String.valueOf(lowStock),
                "card-amber"),
            summaryCard("Expiring Soon",
                String.valueOf(expiring),
                "card-red")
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

        H3 t = new H3(title);
        Paragraph v = new Paragraph(value);
        card.add(t, v);
        return card;
    }

    // ─── Date Filter ──────────────────────────
    private HorizontalLayout createDateFilter() {
        DatePicker from = new DatePicker("From Date");
        from.setWidthFull();

        DatePicker to = new DatePicker("To Date");
        to.setWidthFull();

        Button filterBtn = new Button("Filter");
        filterBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        filterBtn.addClickListener(e -> {
            if (from.isEmpty() || to.isEmpty()) {
                Notification n = Notification.show(
                    "Please select both dates!",
                    3000,
                    Notification.Position.MIDDLE);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            if (from.getValue().isAfter(to.getValue())) {
                Notification n = Notification.show(
                    "From date cannot be after To date!",
                    3000,
                    Notification.Position.MIDDLE);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            try {
                LocalDateTime start = from.getValue()
                    .atStartOfDay();
                LocalDateTime end = to.getValue()
                    .plusDays(1).atStartOfDay();

                List<Sale> filtered = saleService
                    .getSalesByDateRange(start, end);
                salesGrid.setItems(filtered);

                double total = filtered.stream()
                    .mapToDouble(s -> s.getTotalAmount() != null
                        ? s.getTotalAmount() : 0.0)
                    .sum();

                revenueLabel.setText(
                    "Filtered Revenue: ₹ "
                    + String.format("%.2f", total)
                    + "  |  Sales: " + filtered.size());

            } catch (Exception ex) {
                Notification.show(
                    "Error loading report: " + ex.getMessage(),
                    3000,
                    Notification.Position.BOTTOM_END);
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
        layout.setFlexGrow(1, revenueLabel);
        return layout;
    }

    // ─── Sales Grid ───────────────────────────
    private Grid<Sale> createSalesGrid() {
        salesGrid.addClassName("page-grid");
        salesGrid.setSizeFull();

        salesGrid.addColumn(Sale::getId)
            .setHeader("Sale ID")
            .setWidth("90px")
            .setFlexGrow(0)
            .setSortable(true);

        salesGrid.addColumn(s -> {
            try {
                return s.getCustomer() != null
                    ? s.getCustomer().getName()
                    : "Walk-in Customer";
            } catch (Exception e) {
                return "Walk-in Customer";
            }
        }).setHeader("Customer").setFlexGrow(2);

        salesGrid.addColumn(s -> {
            try {
                return s.getSaleDate() != null
                    ? s.getSaleDate().toLocalDate().toString()
                    : "-";
            } catch (Exception e) {
                return "-";
            }
        }).setHeader("Date").setSortable(true).setFlexGrow(1);

        salesGrid.addColumn(s -> {
            try {
                return s.getSaleDate() != null
                    ? s.getSaleDate().toLocalTime()
                        .toString().substring(0, 5)
                    : "-";
            } catch (Exception e) {
                return "-";
            }
        }).setHeader("Time").setFlexGrow(1);

        salesGrid.addColumn(s ->
            "₹ " + String.format("%.2f",
                s.getTotalAmount() != null
                    ? s.getTotalAmount() : 0.0))
            .setHeader("Total Amount")
            .setSortable(true)
            .setFlexGrow(1);

        salesGrid.addColumn(Sale::getPaymentMode)
            .setHeader("Payment Mode")
            .setFlexGrow(1);

        salesGrid.addColumn(s -> {
            try {
                return s.getSaleItems() != null
                    ? s.getSaleItems().size() + " items"
                    : "0 items";
            } catch (Exception e) {
                return "0 items";
            }
        }).setHeader("Items").setFlexGrow(1);

        return salesGrid;
    }

    // ─── Load All Sales ───────────────────────
    private void loadAllSales() {
        try {
            List<Sale> all = saleService.getAllSales();
            salesGrid.setItems(all);

            double total = saleService.getTotalRevenue();
            int count = all.size();

            revenueLabel.setText(
                "Total Revenue: ₹ "
                + String.format("%.2f", total)
                + "  |  Total Sales: " + count);

        } catch (Exception e) {
            revenueLabel.setText("Error loading data");
            Notification.show(
                "Error loading sales: " + e.getMessage(),
                3000,
                Notification.Position.BOTTOM_END);
        }
    }
}
