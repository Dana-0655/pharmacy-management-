package com.pharmacy.views.billing;

import com.pharmacy.entity.*;
import com.pharmacy.service.*;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.*;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Route(value = "billing", layout = MainLayout.class)
@PageTitle("Billing | PharmaCare")
@AnonymousAllowed
public class BillingView extends VerticalLayout {

    private final SaleService saleService;
    private final MedicineService medicineService;
    private final CustomerService customerService;
    private final BillingHistoryTab historyTab;

    private final List<SaleItem> cartItems = new ArrayList<>();
    private final Grid<SaleItem> cartGrid = new Grid<>(SaleItem.class, false);
    private final Paragraph totalLabel = new Paragraph("Total: ₹ 0.00");
    private ComboBox<Customer> customerBox;
    private ComboBox<Medicine> medicineBox;
    private NumberField qtyField;
    private ComboBox<String> paymentMode;

    public BillingView(SaleService saleService, MedicineService medicineService, CustomerService customerService) {
        this.saleService = saleService;
        this.medicineService = medicineService;
        this.customerService = customerService;
        this.historyTab = new BillingHistoryTab(saleService);

        addClassName("view-container");
        setSizeFull();
        setPadding(false);

        add(createTabs());
    }

    private Tabs createTabs() {
        Tabs tabs = new Tabs();
        Tab newSaleTab = new Tab();
        newSaleTab.add(createNewSaleTab());
        newSaleTab.getElement().setText("New Sale");
        tabs.add(newSaleTab);
        Tab historyTabTab = new Tab();
        historyTabTab.add(historyTab.getContent());
        historyTabTab.getElement().setText("History");
        tabs.add(historyTabTab);
        tabs.setSelectedTab(tabs.getTabAt(0));
        tabs.setWidthFull();
        return tabs;
    }

    private VerticalLayout createNewSaleTab() {
        VerticalLayout tab = new VerticalLayout();
        tab.setPadding(true);
        tab.setSpacing(true);

        H2 title = new H2("New Billing");
        Paragraph sub = new Paragraph("Create new sale and generate invoice");
        sub.getStyle().set("color", "var(--pharmacy-text-muted)");

        customerBox = new ComboBox<>("Customer");
        customerBox.setItems(customerService.getAllCustomers());
        customerBox.setItemLabelGenerator(Customer::getName);
        customerBox.setWidth("220px");

        medicineBox = new ComboBox<>("Medicine");
        medicineBox.setItems(medicineService.getAllMedicines());
        medicineBox.setItemLabelGenerator(Medicine::getName);
        medicineBox.setWidth("220px");

        qtyField = new NumberField("Qty");
        qtyField.setMin(1);
        qtyField.setValue(1.0);
        qtyField.setWidth("80px");

        paymentMode = new ComboBox<>("Payment");
        paymentMode.setItems("CASH", "CARD", "UPI");
        paymentMode.setValue("CASH");
        paymentMode.setWidth("120px");

        Button addToCart = new Button("Add to Cart");
        addToCart.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addToCart.addClickListener(e -> addToCart());

        HorizontalLayout panel = new HorizontalLayout(customerBox, medicineBox, qtyField, paymentMode, addToCart);
        panel.setAlignItems(FlexComponent.Alignment.END);

        cartGrid.setHeight("300px");
        cartGrid.addColumn(i -> i.getMedicine().getName()).setHeader("Medicine").setFlexGrow(2);
        cartGrid.addColumn(SaleItem::getQuantity).setHeader("Qty");
        cartGrid.addColumn(i -> "₹" + i.getUnitPrice()).setHeader("Price");
        cartGrid.addColumn(i -> "₹" + i.getSubtotal()).setHeader("Subtotal");
        cartGrid.addComponentColumn(item -> {
            Button remove = new Button(VaadinIcon.CLOSE.create());
            remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            remove.addClickListener(e -> {
                cartItems.remove(item);
                refreshCart();
            });
            return remove;
        }).setHeader("Remove");

        totalLabel.getStyle().set("font-size", "1.5rem").set("font-weight", "700").set("color", "var(--pharmacy-green-dark)");

        Button checkout = new Button("Complete Sale");
        checkout.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        checkout.addClickListener(e -> checkout());

        Button clearCart = new Button("Clear Cart");
        clearCart.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clearCart.addClickListener(e -> {
            cartItems.clear();
            refreshCart();
        });

        HorizontalLayout cartFooter = new HorizontalLayout(totalLabel, clearCart, checkout);
        cartFooter.setJustifyContentMode(JustifyContentMode.BETWEEN);
        cartFooter.setAlignItems(Alignment.CENTER);
        cartFooter.setWidthFull();

        tab.add(title, sub, panel, new H3("Shopping Cart"), cartGrid, cartFooter);
        return tab;
    }

    private void addToCart() {
        if (medicineBox.isEmpty() || qtyField.isEmpty()) {
            Notification.show("Select medicine and quantity!", 3000, Notification.Position.MIDDLE);
            return;
        }
        Medicine med = medicineBox.getValue();
        int qty = (int) qtyField.getValue().doubleValue();

        if (med.getQuantity() < qty) {
            Notification.show("Low stock: " + med.getQuantity() + " available", 3000, Notification.Position.MIDDLE);
            return;
        }

        SaleItem item = new SaleItem();
        item.setMedicine(med);
        item.setQuantity(qty);
        item.setUnitPrice(med.getPrice());
        item.setSubtotal(qty * med.getPrice());
        cartItems.add(item);
        refreshCart();
        medicineBox.clear();
        qtyField.clear();
    }

    private void refreshCart() {
        cartGrid.setItems(cartItems);
        double total = cartItems.stream().mapToDouble(SaleItem::getSubtotal).sum();
        totalLabel.setText("Total: ₹" + String.format("%.2f", total));
    }

    private void checkout() {
        if (cartItems.isEmpty()) {
            Notification.show("Cart empty!", 2000, Notification.Position.MIDDLE);
            return;
        }
        Sale sale = new Sale();
        sale.setCustomer(customerBox.getValue());
        sale.setSaleItems(new ArrayList<>(cartItems));
        sale.setPaymentMode(paymentMode.getValue());
        sale.setSaleDate(LocalDateTime.now());
        sale.setTotalAmount(cartItems.stream().mapToDouble(SaleItem::getSubtotal).sum());

        saleService.saveSale(sale);
        cartItems.clear();
        refreshCart();
        Notification.show("✅ Sale completed! Total ₹" + sale.getTotalAmount(), 4000, Notification.Position.BOTTOM_START);
    }

    // Inner class for history tab content
    private static class BillingHistoryTab {
        private final SaleService saleService;
        private final Grid<Sale> grid = new Grid<>(Sale.class, false);
        private final TextField filterField = new TextField();

        public BillingHistoryTab(SaleService saleService) {
            this.saleService = saleService;
            createHistoryContent();
        }

        private VerticalLayout getContent() {
            return createHistoryContent();
        }

        private VerticalLayout createHistoryContent() {
            VerticalLayout content = new VerticalLayout();
            content.setPadding(false);
            content.setSpacing(false);

            H3 title = new H3("Sales History");
            filterField.setPlaceholder("Search sales...");
            filterField.setClearButtonVisible(true);
            filterField.setWidth("300px");

            HorizontalLayout header = new HorizontalLayout(title, filterField);
            header.setAlignItems(Alignment.CENTER);
            header.setWidthFull();

            grid.setHeight("400px");
            grid.addColumn(Sale::getId).setHeader("ID").setWidth("70px");
            grid.addColumn(sale -> sale.getCustomer() != null ? sale.getCustomer().getName() : "Walk-in").setHeader("Customer");
            grid.addColumn(Sale::getSaleDate).setHeader("Date/Time");
            grid.addColumn(sale -> "₹" + String.format("%.2f", sale.getTotalAmount())).setHeader("Total");
            grid.addColumn(Sale::getPaymentMode).setHeader("Payment");
            grid.addColumn(sale -> "" + sale.getSaleItems().size()).setHeader("# Items");

            grid.setItems(saleService.getAllSales());

            content.add(header, grid);
            return content;
        }
    }
}
