package com.pharmacy.views.inventory;

import com.pharmacy.entity.*;
import com.pharmacy.service.*;
import com.vaadin.flow.component.button.*;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.*;

public class MedicineForm extends Dialog {

    public MedicineForm(Medicine medicine,
            MedicineService medicineService,
            CategoryService categoryService,
            SupplierService supplierService,
            Runnable onSave) {
        setWidth("520px");
        setCloseOnOutsideClick(false);

        // Header
        Div header = new Div();
        header.addClassName("dialog-header");
        H3 title = new H3(medicine.getId() == null
                ? "Add New Medicine"
                : "Edit Medicine");
        header.add(title);

        // Fields
        TextField name = new TextField("Medicine Name");
        name.setRequired(true);
        name.setWidthFull();

        TextField manufacturer = new TextField("Manufacturer");
        manufacturer.setWidthFull();

        NumberField price = new NumberField("Price (₹)");
        price.setMin(0);
        price.setWidthFull();

        NumberField quantity = new NumberField("Stock Quantity");
        quantity.setMin(0);
        quantity.setWidthFull();

        NumberField reorderLevel = new NumberField("Reorder Level");
        reorderLevel.setMin(0);
        reorderLevel.setWidthFull();

        DatePicker expiryDate = new DatePicker("Expiry Date");
        expiryDate.setWidthFull();

        ComboBox<Category> category = new ComboBox<>("Category");
        category.setItems(categoryService.getAllCategories());
        category.setItemLabelGenerator(Category::getName);
        category.setWidthFull();

        ComboBox<Supplier> supplier = new ComboBox<>("Supplier");
        supplier.setItems(supplierService.getAllSuppliers());
        supplier.setItemLabelGenerator(Supplier::getName);
        supplier.setWidthFull();

        // Pre-fill
        if (medicine.getId() != null) {
            name.setValue(medicine.getName() != null ? medicine.getName() : "");
            manufacturer.setValue(medicine.getManufacturer() != null
                    ? medicine.getManufacturer()
                    : "");
            if (medicine.getPrice() != null)
                price.setValue(medicine.getPrice());
            if (medicine.getQuantity() != null)
                quantity.setValue(medicine.getQuantity().doubleValue());
            if (medicine.getReorderLevel() != null)
                reorderLevel.setValue(medicine.getReorderLevel().doubleValue());
            if (medicine.getExpiryDate() != null)
                expiryDate.setValue(medicine.getExpiryDate());
            if (medicine.getCategory() != null)
                category.setValue(medicine.getCategory());
            if (medicine.getSupplier() != null)
                supplier.setValue(medicine.getSupplier());
        }

        FormLayout form = new FormLayout(
                name, manufacturer, price, quantity,
                reorderLevel, expiryDate, category, supplier);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("300px", 2));

        // Buttons
        Button save = new Button("Save");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            if (name.isEmpty()) {
                Notification.show("Medicine name is required!");
                return;
            }
            medicine.setName(name.getValue());
            medicine.setManufacturer(manufacturer.getValue());
            medicine.setPrice(price.getValue());
            medicine.setQuantity(quantity.getValue() != null
                    ? quantity.getValue().intValue()
                    : 0);
            medicine.setReorderLevel(reorderLevel.getValue() != null
                    ? reorderLevel.getValue().intValue()
                    : 10);
            medicine.setExpiryDate(expiryDate.getValue());
            medicine.setCategory(category.getValue());
            medicine.setSupplier(supplier.getValue());
            medicineService.saveMedicine(medicine);
            onSave.run();
            close();
        });

        Button cancel = new Button("Cancel", e -> close());
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout buttons = new HorizontalLayout(cancel, save);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        buttons.setWidthFull();
        buttons.getStyle().set("padding-top", "1rem");

        VerticalLayout content = new VerticalLayout(header, form, buttons);
        content.setPadding(true);
        content.setSpacing(true);
        add(content);
    }
}
