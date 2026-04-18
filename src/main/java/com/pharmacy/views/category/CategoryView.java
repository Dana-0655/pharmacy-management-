package com.pharmacy.views.category;

import com.pharmacy.entity.Category;
import com.pharmacy.service.CategoryService;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.*;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "categories", layout = MainLayout.class)
@PageTitle("Categories | PharmaCare")
@RolesAllowed({ "ADMIN", "PHARMACIST" })
public class CategoryView extends VerticalLayout {

    private final CategoryService categoryService;
    private final Grid<Category> grid = new Grid<>(Category.class, false);
    private final TextField searchField = new TextField();

    public CategoryView(CategoryService categoryService) {
        this.categoryService = categoryService;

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

        H2 title = new H2("Medicine Categories");
        title.getStyle().set("margin", "0");

        Paragraph sub = new Paragraph("Organize medicine inventory by categories");
        sub.getStyle().set("color", "var(--pharmacy-text-muted)").set("margin", "0");

        header.add(title, sub);
        return header;
    }

    private HorizontalLayout createToolbar() {
        searchField.setPlaceholder("Search category...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("300px");
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> refreshGrid());

        Button addBtn = new Button("+ Add Category");
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openForm(new Category()));

        HorizontalLayout toolbar = new HorizontalLayout(searchField, addBtn);
        toolbar.addClassName("page-toolbar");
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        return toolbar;
    }

    private Grid<Category> createGrid() {
        grid.addClassName("page-grid");
        grid.setSizeFull();

        grid.addColumn(Category::getName)
                .setHeader("Name").setSortable(true).setFlexGrow(1);
        grid.addColumn(Category::getDescription)
                .setHeader("Description").setFlexGrow(2);

        grid.addComponentColumn(cat -> {
            Button edit = new Button("Edit");
            edit.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            
            Button delete = new Button("Delete");
            delete.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            
            edit.addClickListener(e -> openForm(cat));
            delete.addClickListener(e -> deleteCategory(cat));
            
            return new HorizontalLayout(edit, delete);
        }).setHeader("Actions").setWidth("160px").setFlexGrow(0);

        return grid;
    }

    private void refreshGrid() {
        if (searchField.getValue().isBlank()) {
            grid.setItems(categoryService.getAllCategories());
        } else {
            grid.setItems(categoryService.searchCategory(searchField.getValue()));
        }
    }

    private void openForm(Category category) {
        CategoryFormDialog form = new CategoryFormDialog(category, categoryService, () -> {
            refreshGrid();
            Notification.show("Category saved successfully!");
        });
        form.open();
    }

    private void deleteCategory(Category category) {
        categoryService.deleteCategory(category.getId());
        refreshGrid();
        Notification.show("Category deleted!");
    }

    /**
     * Inner class for the Category Form Dialog
     */
    private static class CategoryFormDialog extends Dialog {
        public CategoryFormDialog(Category category, CategoryService service, Runnable onSave) {
            setHeaderTitle(category.getId() == null ? "New Category" : "Edit Category");
            
            TextField name = new TextField("Name");
            name.setRequired(true);
            name.setWidthFull();
            
            TextArea description = new TextArea("Description");
            description.setWidthFull();
            
            if (category.getId() != null) {
                name.setValue(category.getName() != null ? category.getName() : "");
                description.setValue(category.getDescription() != null ? category.getDescription() : "");
            }
            
            FormLayout form = new FormLayout(name, description);
            form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
            add(form);
            
            Button save = new Button("Save", e -> {
                if (name.isEmpty()) {
                    Notification.show("Name is required!");
                    return;
                }
                category.setName(name.getValue());
                category.setDescription(description.getValue());
                service.saveCategory(category);
                onSave.run();
                close();
            });
            save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            
            Button cancel = new Button("Cancel", e -> close());
            cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            
            getFooter().add(cancel, save);
        }
    }
}
