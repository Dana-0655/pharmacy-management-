package com.pharmacy.views.billing;

import com.pharmacy.entity.Customer;
import com.pharmacy.entity.Medicine;
import com.pharmacy.entity.Sale;
import com.pharmacy.entity.SaleItem;
import com.pharmacy.service.CustomerService;
import com.pharmacy.service.MedicineService;
import com.pharmacy.service.SaleService;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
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

    private final List<SaleItem> cartItems = new ArrayList<>();
    private final Grid<SaleItem> cartGrid =
        new Grid<>(SaleItem.class, false);
    private final Paragraph totalLabel =
        new Paragraph("Total: Rs. 0.00");

    private ComboBox<Customer> customerBox;
    private ComboBox<Medicine> medicineBox;
    private NumberField qtyField;
    private ComboBox<String> paymentMode;

    public BillingView(SaleService saleService,
                       MedicineService medicineService,
                       CustomerService customerService) {
        this.saleService = saleService;
        this.medicineService = medicineService;
        this.customerService = customerService;
        addClassName("view-container");
        setSizeFull();
        setPadding(false);
        add(createHeader(), createBillingPanel(), createCart());
    }

    private VerticalLayout createHeader() {
        VerticalLayout header = new VerticalLayout();
        header.addClassName("page-header");
        header.setPadding(false);
        header.setSpacing(false);
        H2 title = new H2("Billing & Sales");
        title.getStyle()
            .set("color", "var(--pharmacy-green-dark)")
            .set("margin", "0");
        Paragraph sub = new Paragraph(
            "Create new sale and generate invoice");
        sub.getStyle()
            .set("color", "var(--pharmacy-text-muted)")
            .set("margin", "0");
        header.add(title, sub);
        return header;
    }

    private HorizontalLayout createBillingPanel() {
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

        HorizontalLayout panel = new HorizontalLayout(
            customerBox, medicineBox,
            qtyField, paymentMode, addToCart);
        panel.addClassName("page-toolbar");
        panel.setAlignItems(Alignment.END);
        panel.setWidthFull();
        return panel;
    }

    private VerticalLayout createCart() {
        cartGrid.addClassName("page-grid");
        cartGrid.setHeight("300px");
        cartGrid.addColumn(i -> i.getMedicine().getName())
            .setHeader("Medicine").setFlexGrow(2);
        cartGrid.addColumn(SaleItem::getQuantity)
            .setHeader("Qty");
        cartGrid.addColumn(i -> "Rs. " + i.getUnitPrice())
            .setHeader("Unit Price");
        cartGrid.addColumn(i -> "Rs. " + i.getSubtotal())
            .setHeader("Subtotal");
        cartGrid.addComponentColumn(item -> {
            Button remove = new Button("Remove");
            remove.addThemeVariants(
                ButtonVariant.LUMO_SMALL,
                ButtonVariant.LUMO_ERROR);
            remove.addClickListener(e -> {
                cartItems.remove(item);
                refreshCart();
            });
            return remove;
        }).setHeader("Action");

        totalLabel.getStyle()
            .set("font-size", "1.5rem")
            .set("font-weight", "700")
            .set("color", "var(--pharmacy-green-dark)");

        Button checkout = new Button("Checkout & Save Sale");
        checkout.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        checkout.addClickListener(e -> checkout());

        Button clear = new Button("Clear Cart");
        clear.addThemeVariants(ButtonVariant.LUMO_ERROR);
        clear.addClickListener(e -> {
            cartItems.clear();
            refreshCart();
        });

        HorizontalLayout footer = new HorizontalLayout(
            totalLabel, clear, checkout);
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.BETWEEN);
        footer.setAlignItems(Alignment.CENTER);

        VerticalLayout cart = new VerticalLayout(
            new H3("Cart"), cartGrid, footer);
        cart.setPadding(true);
        cart.getStyle()
            .set("background", "rgba(255,255,255,0.95)")
            .set("border-radius", "var(--radius-lg)")
            .set("border", "1px solid var(--pharmacy-border)")
            .set("box-shadow",
                "0 4px 20px var(--pharmacy-shadow)");
        return cart;
    }

    private void addToCart() {
        if (medicineBox.isEmpty() || qtyField.isEmpty()) {
            Notification.show(
                "Select medicine and quantity!");
            return;
        }
        Medicine med = medicineBox.getValue();
        int qty = qtyField.getValue().intValue();

        if (med.getQuantity() < qty) {
            Notification n = Notification.show(
                "Insufficient stock! Available: "
                    + med.getQuantity(),
                3000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        SaleItem item = new SaleItem();
        item.setMedicine(med);
        item.setQuantity(qty);
        item.setUnitPrice(med.getPrice());
        item.setSubtotal(med.getPrice() * qty);
        cartItems.add(item);
        refreshCart();
        medicineBox.clear();
        qtyField.setValue(1.0);
    }

    private void refreshCart() {
        cartGrid.setItems(cartItems);
        double total = cartItems.stream()
            .mapToDouble(SaleItem::getSubtotal).sum();
        totalLabel.setText(
            "Total: Rs. " + String.format("%.2f", total));
    }

    private void checkout() {
        if (cartItems.isEmpty()) {
            Notification.show("Cart is empty!");
            return;
        }
        Sale sale = new Sale();
        sale.setCustomer(customerBox.getValue());
        sale.setSaleDate(LocalDateTime.now());
        sale.setPaymentMode(paymentMode.getValue());
        double total = cartItems.stream()
            .mapToDouble(SaleItem::getSubtotal).sum();
        sale.setTotalAmount(total);

        List<SaleItem> items = new ArrayList<>();
        for (SaleItem i : cartItems) {
            i.setSale(sale);
            items.add(i);
        }
        sale.setSaleItems(items);
        saleService.saveSale(sale);
        cartItems.clear();
        refreshCart();

        Notification n = Notification.show(
            "Sale saved! Total: Rs. "
                + String.format("%.2f", total),
            4000, Notification.Position.BOTTOM_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }
}