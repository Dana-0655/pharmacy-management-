package com.pharmacy.views.inventory;

import com.pharmacy.entity.Medicine;
import com.pharmacy.service.CategoryService;
import com.pharmacy.service.MedicineService;
import com.pharmacy.service.SupplierService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.pharmacy.entity.Category;
import com.pharmacy.entity.Supplier;
import com.vaadin.flow.component.dependency.CssImport;

public class MedicineForm extends FormLayout {

    private final Medicine medicine;
    private final MedicineService medicineService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;
    private final Runnable onSave;
    private final Binder<Medicine> binder = new Binder<>(Medicine.class);

    TextField name = new TextField("Medicine Name");
    TextField manufacturer = new TextField("Manufacturer");
    ComboBox<Category> category = new ComboBox<>("Category");
    ComboBox<Supplier> supplier = new ComboBox<>("Supplier");
    BigDecimalField price = new BigDecimalField("Price (Rs.)");
    TextField batchNo = new TextField("Batch No");
    TextField quantity = new TextField("Quantity");
    DatePicker expiryDate = new DatePicker("Expiry Date");

    Button save = new Button("Save");
    Button cancel = new Button("Cancel");
    Button close = new Button("Close");

    public MedicineForm(Medicine medicine, MedicineService medicineService, 
                       CategoryService categoryService, SupplierService supplierService, Runnable onSave) {
        this.medicine = medicine;
        this.medicineService = medicineService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;
        this.onSave = onSave;

        addClassName("medicine-form");
        setResponsiveSteps(new ResponsiveStep("0", 1), new ResponsiveStep("20em", 2));
        category.setItems(categoryService.getAllCategories());
        category.setItemLabelGenerator(Category::getName);
        supplier.setItems(supplierService.getAllSuppliers());
        supplier.setItemLabelGenerator(Supplier::getName);

        price.setPrefixComponent(new Span("₹"));
        quantity.setPrefixComponent(new Span("Qty"));

        binder.bindInstanceFields(this);
        binder.readBean(medicine);

        configureButtons();
        add(createTitle(), name, manufacturer, category, supplier, 
            price, batchNo, new HorizontalLayout(quantity, expiryDate), 
            createButtonsLayout());

        close.addClickListener(e -> close());
        cancel.addClickListener(e -> clearForm());
    }

    private H3 createTitle() {
        H3 title = new H3(medicine.getId() == null ? "New Medicine" : "Edit Medicine");
        title.addClassName("form-title");
        return title;
    }

    private HorizontalLayout createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        save.addClickListener(e -> saveMedicine());
        HorizontalLayout buttons = new HorizontalLayout(save, cancel, close);
        buttons.addClassName("form-buttons");
        return buttons;
    }

    private void configureButtons() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
    }

    private void saveMedicine() {
        try {
            if (binder.writeBeanIfValid(medicine)) {
                medicineService.saveMedicine(medicine);
                onSave.run();
                Notification.show("Medicine saved successfully!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                close();
            } else {
                Notification.show("Please fill all required fields correctly.", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } catch (Exception e) {
            Notification.show("Error saving medicine: " + e.getMessage(), 5000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void clearForm() {
        binder.readBean(new Medicine());
    }

    public void open() {
        // Dialog or notification logic here
        setVisible(true);
    }

    public void close() {
        setVisible(false);
    }
}

