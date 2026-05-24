package com.pharmacy.views.customers;

import com.pharmacy.entity.Customer;
import com.pharmacy.service.CustomerService;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "customers", layout = MainLayout.class)
@PageTitle("Customers | PharmaCare")
@AnonymousAllowed
public class CustomerView extends VerticalLayout {

    private final CustomerService customerService;
    private final Grid<Customer> grid =
        new Grid<>(Customer.class, false);
    private final TextField searchField = new TextField();

    public CustomerView(CustomerService customerService) {
        this.customerService = customerService;
        addClassName("view-container");
        setSizeFull();
        setPadding(false);
        add(createHeader(), createToolbar(), createGrid());
        refreshGrid();
    }

    private VerticalLayout createHeader() {
        VerticalLayout header = new VerticalLayout();
        header.addClassName("page-header");
        header.setPadding(false);
        header.setSpacing(false);
        H2 title = new H2("Customers");
        title.getStyle()
            .set("color", "var(--pharmacy-green-dark)")
            .set("margin", "0");
        Paragraph sub = new Paragraph(
            "Manage customer records");
        sub.getStyle()
            .set("color", "var(--pharmacy-text-muted)")
            .set("margin", "0");
        header.add(title, sub);
        return header;
    }

    private HorizontalLayout createToolbar() {
        searchField.setPlaceholder("Search customer...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("280px");
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            if (e.getValue().isBlank()) refreshGrid();
            else grid.setItems(
                customerService.searchCustomer(e.getValue()));
        });

        Button addBtn = new Button("+ Add Customer");
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openForm(new Customer()));

        HorizontalLayout toolbar =
            new HorizontalLayout(searchField, addBtn);
        toolbar.addClassName("page-toolbar");
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);
        return toolbar;
    }

    private Grid<Customer> createGrid() {
        grid.addClassName("page-grid");
        grid.setSizeFull();
        grid.addColumn(Customer::getName)
            .setHeader("Name").setSortable(true).setFlexGrow(2);
        grid.addColumn(Customer::getContactNumber)
            .setHeader("Contact");
        grid.addColumn(Customer::getEmail)
            .setHeader("Email").setFlexGrow(2);
        grid.addColumn(Customer::getAddress)
            .setHeader("Address").setFlexGrow(2);
        grid.addComponentColumn(c -> {
            Button edit = new Button("Edit");
            edit.addThemeVariants(
                ButtonVariant.LUMO_SMALL,
                ButtonVariant.LUMO_PRIMARY);
            Button delete = new Button("Delete");
            delete.addThemeVariants(
                ButtonVariant.LUMO_SMALL,
                ButtonVariant.LUMO_ERROR);
            edit.addClickListener(e -> openForm(c));
            delete.addClickListener(e -> {
                customerService.deleteCustomer(c.getId());
                refreshGrid();
                notify("Customer deleted!");
            });
            return new HorizontalLayout(edit, delete);
        }).setHeader("Actions").setWidth("160px").setFlexGrow(0);
        return grid;
    }

    private void refreshGrid() {
        grid.setItems(customerService.getAllCustomers());
    }

    private void openForm(Customer customer) {
        CustomerForm form = new CustomerForm(
            customer, customerService,
            () -> { refreshGrid(); notify("Customer saved!"); });
        form.open();
    }

    private void notify(String msg) {
        Notification n = Notification.show(msg, 3000,
            Notification.Position.BOTTOM_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }
}