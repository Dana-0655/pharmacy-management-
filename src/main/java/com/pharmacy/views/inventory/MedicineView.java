package com.pharmacy.views.inventory;

import com.pharmacy.entity.Medicine;
import com.pharmacy.service.MedicineService;
import com.pharmacy.service.CategoryService;
import com.pharmacy.service.SupplierService;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.*;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "medicines", layout = MainLayout.class)
@PageTitle("Medicines | PharmaCare")
@AnonymousAllowed
public class MedicineView extends VerticalLayout {

    private final MedicineService medicineService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;
    private final Grid<Medicine> grid = new Grid<>(Medicine.class, false);
    private final TextField searchField = new TextField();

    public MedicineView(MedicineService medicineService,
            CategoryService categoryService,
            SupplierService supplierService) {
        this.medicineService = medicineService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;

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

        H2 title = new H2("Medicine Inventory");
        title.getStyle().set("color", "var(--pharmacy-green-dark)").set("margin", "0");

        Paragraph sub = new Paragraph("Manage all medicines and stock levels");
        sub.getStyle().set("color", "var(--pharmacy-text-muted)").set("margin", "0");

        header.add(title, sub);
        return header;
    }

    private HorizontalLayout createToolbar() {
        searchField.setPlaceholder("Search medicine...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("280px");
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            if (e.getValue().isBlank())
                refreshGrid();
            else
                grid.setItems(
                        medicineService.searchMedicine(e.getValue()));
        });

        Button addBtn = new Button("+ Add Medicine");
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openForm(new Medicine()));

        HorizontalLayout toolbar = new HorizontalLayout(searchField, addBtn);
        toolbar.addClassName("page-toolbar");
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        return toolbar;
    }

    private Grid<Medicine> createGrid() {
        grid.addClassName("page-grid");
        grid.setSizeFull();

        grid.addColumn(Medicine::getName)
                .setHeader("Name").setSortable(true).setFlexGrow(2);
        grid.addColumn(m -> m.getCategory() != null ? m.getCategory().getName() : "-")
                .setHeader("Category").setSortable(true);
        grid.addColumn(Medicine::getManufacturer)
                .setHeader("Manufacturer").setSortable(true);
        grid.addColumn(m -> "₹ " + m.getPrice())
                .setHeader("Price").setSortable(true);
        grid.addColumn(Medicine::getQuantity)
                .setHeader("Stock").setSortable(true);
        grid.addColumn(Medicine::getExpiryDate)
                .setHeader("Expiry Date").setSortable(true);
        grid.addComponentColumn(m -> {
            Span badge;
            if (m.getQuantity() <= 10) {
                badge = new Span("Low Stock");
                badge.getStyle()
                    .set("background", "var(--lumo-error-color-10%)")
                    .set("color", "var(--lumo-error-color)")
                    .set("padding", "0.25rem 0.75rem")
                    .set("border-radius", "1rem")
                    .set("font-size", "0.75rem")
                    .set("font-weight", "500");
            } else {
                badge = new Span("In Stock");
                badge.getStyle()
                    .set("background", "var(--lumo-success-color-10%)")
                    .set("color", "var(--lumo-success-color)")
                    .set("padding", "0.25rem 0.75rem")
                    .set("border-radius", "1rem")
                    .set("font-size", "0.75rem")
                    .set("font-weight", "500");
            }
            return badge;
        }).setHeader("Status");
        grid.addComponentColumn(m -> {
            Button edit = new Button("Edit");
            edit.addThemeVariants(
                    ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            Button delete = new Button("Delete");
            delete.addThemeVariants(
                    ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            edit.addClickListener(e -> openForm(m));
            delete.addClickListener(e -> deleteMedicine(m));
            return new HorizontalLayout(edit, delete);
        }).setHeader("Actions").setWidth("160px").setFlexGrow(0);

        return grid;
    }

    private void refreshGrid() {
        grid.setItems(medicineService.getAllMedicines());
    }

    private void openForm(Medicine medicine) {
        MedicineForm form = new MedicineForm(
                medicine, medicineService, categoryService,
                supplierService, () -> {
                    refreshGrid();
                    notify("Medicine saved successfully!", true);
                });
        form.open();
    }

    private void deleteMedicine(Medicine medicine) {
        medicineService.deleteMedicine(medicine.getId());
        refreshGrid();
        notify("Medicine deleted!", true);
    }

    private void notify(String msg, boolean success) {
        Notification n = Notification.show(msg, 3000,
                Notification.Position.BOTTOM_END);
        n.addThemeVariants(success
                ? NotificationVariant.LUMO_SUCCESS
                : NotificationVariant.LUMO_ERROR);
    }
}

