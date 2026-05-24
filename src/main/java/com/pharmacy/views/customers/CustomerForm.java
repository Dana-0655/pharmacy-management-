package com.pharmacy.views.customers;

import com.pharmacy.entity.Customer;
import com.pharmacy.service.CustomerService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;

public class CustomerForm extends Dialog {

    public CustomerForm(Customer customer,
                        CustomerService customerService,
                        Runnable onSave) {
        setWidth("480px");
        setCloseOnOutsideClick(false);

        Div header = new Div();
        header.addClassName("dialog-header");
        header.add(new H3(customer.getId() == null
            ? "Add Customer" : "Edit Customer"));

        TextField name = new TextField("Full Name");
        name.setRequired(true);
        name.setWidthFull();

        TextField contact = new TextField("Contact Number");
        contact.setWidthFull();

        EmailField email = new EmailField("Email");
        email.setWidthFull();

        TextArea address = new TextArea("Address");
        address.setWidthFull();

        if (customer.getId() != null) {
            name.setValue(customer.getName() != null
                ? customer.getName() : "");
            contact.setValue(customer.getContactNumber() != null
                ? customer.getContactNumber() : "");
            email.setValue(customer.getEmail() != null
                ? customer.getEmail() : "");
            address.setValue(customer.getAddress() != null
                ? customer.getAddress() : "");
        }

        FormLayout form = new FormLayout(
            name, contact, email, address);
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("300px", 2));
        form.setColspan(address, 2);

        Button save = new Button("Save");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            if (name.isEmpty()) {
                Notification.show("Name required!");
                return;
            }
            customer.setName(name.getValue());
            customer.setContactNumber(contact.getValue());
            customer.setEmail(email.getValue());
            customer.setAddress(address.getValue());
            customerService.saveCustomer(customer);
            onSave.run();
            close();
        });

        Button cancel = new Button("Cancel", e -> close());
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout buttons =
            new HorizontalLayout(cancel, save);
        buttons.setJustifyContentMode(JustifyContentMode.END);
        buttons.setWidthFull();

        add(new VerticalLayout(header, form, buttons));
    }
}