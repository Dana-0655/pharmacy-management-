package com.pharmacy.views.category;

import com.pharmacy.entity.Category;
import com.pharmacy.service.CategoryService;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "categories", layout = MainLayout.class)
@PageTitle("Categories | PharmaCare")
@AnonymousAllowed
public class CategoryView extends VerticalLayout {

    private final CategoryService categoryService;
    private final Grid<Category> grid =
        new Grid<>(Category.class, false);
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
        title.getStyle()
            .set("color", "var(--pharmacy-green-dark)")
            .set("margin", "0");
        Paragraph sub = new Paragraph(
            "Manage medicine category types");
        sub.getStyle()
            .set("color", "var(--pharmacy-text-muted)")
            .set("margin", "0");
        header.add(title, sub);
        return header;
    }

    private HorizontalLayout createToolbar() {
        searchField.setPlaceholder("Search category...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("280px");
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            if (e.getValue().isBlank()) refreshGrid();
            else grid.setItems(
                categoryService.searchCategory(e.getValue()));
        });

        Button addBtn = new Button("+ Add Category");
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openForm(new Category()));

        HorizontalLayout toolbar =
            new HorizontalLayout(searchField, addBtn);
        toolbar.addClassName("page-toolbar");
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);
        return toolbar;
    }

    private Grid<Category> createGrid() {
        grid.addClassName("page-grid");
        grid.setSizeFull();
        grid.addColumn(Category::getId)
            .setHeader("ID").setWidth("80px").setFlexGrow(0);
        grid.addColumn(Category::getName)
            .setHeader("Category Name")
            .setSortable(true).setFlexGrow(2);
        grid.addColumn(Category::getDescription)
            .setHeader("Description").setFlexGrow(3);
        grid.addComponentColumn(category -> {
            Button edit = new Button("Edit");
            edit.addThemeVariants(
                ButtonVariant.LUMO_SMALL,
                ButtonVariant.LUMO_PRIMARY);
            Button delete = new Button("Delete");
            delete.addThemeVariants(
                ButtonVariant.LUMO_SMALL,
                ButtonVariant.LUMO_ERROR);
            edit.addClickListener(e -> openForm(category));
            delete.addClickListener(e -> {
                categoryService.deleteCategory(category.getId());
                refreshGrid();
                notify("Category deleted!");
            });
            return new HorizontalLayout(edit, delete);
        }).setHeader("Actions").setWidth("160px").setFlexGrow(0);
        return grid;
    }

    private void openForm(Category category) {
        Dialog dialog = new Dialog();
        dialog.setWidth("440px");
        dialog.setCloseOnOutsideClick(false);

        Div header = new Div();
        header.addClassName("dialog-header");
        header.add(new H3(category.getId() == null
            ? "Add Category" : "Edit Category"));

        TextField name = new TextField("Category Name");
        name.setRequired(true);
        name.setWidthFull();

        TextArea description = new TextArea("Description");
        description.setWidthFull();

        if (category.getId() != null) {
            name.setValue(category.getName() != null
                ? category.getName() : "");
            description.setValue(category.getDescription() != null
                ? category.getDescription() : "");
        }

        FormLayout form = new FormLayout(name, description);
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1));

        Button save = new Button("Save");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            if (name.isEmpty()) {
                Notification.show("Name required!");
                return;
            }
            category.setName(name.getValue());
            category.setDescription(description.getValue());
            categoryService.saveCategory(category);
            refreshGrid();
            notify("Category saved!");
            dialog.close();
        });

        Button cancel = new Button("Cancel",
            e -> dialog.close());
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout buttons =
            new HorizontalLayout(cancel, save);
        buttons.setJustifyContentMode(JustifyContentMode.END);
        buttons.setWidthFull();

        dialog.add(new VerticalLayout(header, form, buttons));
        dialog.open();
    }

    private void refreshGrid() {
        grid.setItems(categoryService.getAllCategories());
    }

    private void notify(String msg) {
        Notification n = Notification.show(msg, 3000,
            Notification.Position.BOTTOM_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }
}