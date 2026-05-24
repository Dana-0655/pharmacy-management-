package com.pharmacy.views.suppliers;

import com.pharmacy.entity.Supplier;
import com.pharmacy.service.SupplierService;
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

public class SupplierForm extends Dialog {

    public SupplierForm(Supplier supplier,
                        SupplierService supplierService,
                        Runnable onSave) {
        setWidth("480px");
        setCloseOnOutsideClick(false);

        Div header = new Div();
        header.addClassName("dialog-header");
        header.add(new H3(supplier.getId() == null
            ? "Add Supplier" : "Edit Supplier"));

        TextField name = new TextField("Name");
        name.setRequired(true);
        name.setWidthFull();

        TextField contact = new TextField("Contact Number");
        contact.setWidthFull();

        EmailField email = new EmailField("Email");
        email.setWidthFull();

        TextArea address = new TextArea("Address");
        address.setWidthFull();

        if (supplier.getId() != null) {
            name.setValue(supplier.getName() != null
                ? supplier.getName() : "");
            contact.setValue(supplier.getContactNumber() != null
                ? supplier.getContactNumber() : "");
            email.setValue(supplier.getEmail() != null
                ? supplier.getEmail() : "");
            address.setValue(supplier.getAddress() != null
                ? supplier.getAddress() : "");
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
            supplier.setName(name.getValue());
            supplier.setContactNumber(contact.getValue());
            supplier.setEmail(email.getValue());
            supplier.setAddress(address.getValue());
            supplierService.saveSupplier(supplier);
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