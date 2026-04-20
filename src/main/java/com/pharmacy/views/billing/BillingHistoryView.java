package com.pharmacy.views.billing;

import com.pharmacy.entity.Sale;
import com.pharmacy.service.SaleService;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.component.grid.dataview.GridDataView;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.text.NumberFormat;
import java.util.Locale;

@Route(value = "billing/history", layout = MainLayout.class)
@RouteAlias(value = "sales", layout = MainLayout.class)
@PageTitle("Billing History | PharmaCare")
@AnonymousAllowed
public class BillingHistoryView extends VerticalLayout {

    private final SaleService saleService;
    private final Grid<Sale> grid = new Grid<>(Sale.class, false);
    private final TextField filterText = new TextField();
    private GridListDataView<Sale> gridDataView;

    public BillingHistoryView(SaleService saleService) {
        this.saleService = saleService;

        addClassName("billing-history-view");
        setSizeFull();
        setPadding(false);

        filterText.setPlaceholder("Filter sales by customer/date...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> filterGrid());

        H2 title = new H2("Billing History");
        Paragraph sub = new Paragraph("View all sales transactions and generate reports");
        sub.addClassName("sub-title");

        Button refresh = new Button("Refresh", VaadinIcon.REFRESH.create());
        refresh.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refresh.addClickListener(e -> refreshGrid());

        var header = new HorizontalLayout(title, filterText, refresh);
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);

        grid.addClassName("sales-grid");
        grid.setSizeFull();
        grid.addColumn(Sale::getId).setHeader("ID").setWidth("60px").setFlexGrow(0);
        grid.addColumn(sale -> {
            var cust = sale.getCustomer();
            return cust != null ? cust.getName() : "Walk-in";
        }).setHeader("Customer").setSortable(true);
        grid.addColumn(Sale::getSaleDate).setHeader("Date").setSortable(true);
        grid.addColumn(sale -> "₹ " + NumberFormat.getCurrencyInstance(Locale.US).format(sale.getTotalAmount())).setHeader("Total");
        grid.addColumn(Sale::getPaymentMode).setHeader("Payment").setSortable(true);
        grid.addColumn(sale -> String.valueOf(sale.getSaleItems().size())).setHeader("Items");

        refreshGrid();

        add(header, grid);
    }

    private void refreshGrid() {
        gridDataView = grid.setItems(saleService.getAllSales());
        filterGrid();
        Notification.show("Sales list refreshed (" + saleService.getAllSales().size() + " found)");
    }

    private void filterGrid() {
        String filter = filterText.getValue().trim().toLowerCase();
        gridDataView.setFilter(sale -> {
            if (sale.getCustomer() != null && sale.getCustomer().getName().toLowerCase().contains(filter)) return true;
            if (sale.getSaleDate().toString().contains(filter)) return true;
            return false;
        });
    }
}
