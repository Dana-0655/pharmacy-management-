package com.pharmacy.views.suppliers;

import com.pharmacy.entity.Supplier;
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
import jakarta.annotation.security.RolesAllowed;

@Route(value = "suppliers", layout = MainLayout.class)
@PageTitle("Suppliers | PharmaCare")
@RolesAllowed({ "ADMIN", "PHARMACIST" })
public class SupplierView extends VerticalLayout {

    private final SupplierService supplierService;
    private final Grid<Supplier> grid = new Grid<>(Supplier.class, false);
    private final TextField searchField = new TextField();

    public SupplierView(SupplierService supplierService) {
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
        H2 title = new H2("Suppliers");
        title.getStyle().set("color", "var(--pharmacy-green-dark)").set("margin", "0");
        Paragraph sub = new Paragraph("Manage medicine suppliers");
        sub.getStyle().set("color", "var(--pharmacy-text-muted)").set("margin", "0");
        header.add(title, sub);
        return header;
    }

    private HorizontalLayout createToolbar() {
        searchField.setPlaceholder("Search supplier...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("280px");
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            if (e.getValue().isBlank())
                refreshGrid();
            else
                grid.setItems(supplierService.searchSupplier(e.getValue()));
        });

        Button addBtn = new Button("+ Add Supplier");
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openForm(new Supplier()));

        HorizontalLayout toolbar = new HorizontalLayout(searchField, addBtn);
        toolbar.addClassName("page-toolbar");
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        return toolbar;
    }

    private Grid<Supplier> createGrid() {
        grid.addClassName("page-grid");
        grid.setSizeFull();
        grid.addColumn(Supplier::getName).setHeader("Name").setSortable(true).setFlexGrow(2);
        grid.addColumn(Supplier::getContactNumber).setHeader("Contact");
        grid.addColumn(Supplier::getEmail).setHeader("Email");
        grid.addColumn(Supplier::getAddress).setHeader("Address").setFlexGrow(2);
        grid.addComponentColumn(s -> {
            Button edit = new Button("Edit");
            edit.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            Button delete = new Button("Delete");
            delete.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            edit.addClickListener(e -> openForm(s));
            delete.addClickListener(e -> {
                supplierService.deleteSupplier(s.getId());
                refreshGrid();
                notify("Supplier deleted!");
            });
            return new HorizontalLayout(edit, delete);
        }).setHeader("Actions").setWidth("160px").setFlexGrow(0);
        return grid;
    }

    private void refreshGrid() {
        grid.setItems(supplierService.getAllSuppliers());
    }

    private void openForm(Supplier supplier) {
        SupplierForm form = new SupplierForm(supplier, supplierService, () -> {
            refreshGrid();
            notify("Supplier saved!");
        });
        form.open();
    }

    private void notify(String msg) {
        Notification n = Notification.show(msg, 3000, Notification.Position.BOTTOM_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }
}
