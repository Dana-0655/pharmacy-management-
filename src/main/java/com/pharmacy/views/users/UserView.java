package com.pharmacy.views.users;

import com.pharmacy.entity.User;
import com.pharmacy.service.UserService;
import com.pharmacy.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "users", layout = MainLayout.class)
@PageTitle("Users | PharmaCare")
@AnonymousAllowed
public class UserView extends VerticalLayout {

    private final UserService userService;
    private final Grid<User> grid =
        new Grid<>(User.class, false);
    private final TextField searchField = new TextField();

    public UserView(UserService userService) {
        this.userService = userService;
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
        H2 title = new H2("User Management");
        title.getStyle()
            .set("color", "var(--pharmacy-green-dark)")
            .set("margin", "0");
        Paragraph sub = new Paragraph(
            "Manage system users and roles");
        sub.getStyle()
            .set("color", "var(--pharmacy-text-muted)")
            .set("margin", "0");
        header.add(title, sub);
        return header;
    }

    private HorizontalLayout createToolbar() {
        searchField.setPlaceholder("Search user...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("280px");
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e ->
            filterUsers(e.getValue()));

        Button addBtn = new Button("+ Add User");
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openForm(new User()));

        HorizontalLayout toolbar =
            new HorizontalLayout(searchField, addBtn);
        toolbar.addClassName("page-toolbar");
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);
        return toolbar;
    }

    private Grid<User> createGrid() {
        grid.addClassName("page-grid");
        grid.setSizeFull();
        grid.addColumn(User::getId)
            .setHeader("ID").setWidth("60px").setFlexGrow(0);
        grid.addColumn(User::getUsername)
            .setHeader("Username")
            .setSortable(true).setFlexGrow(2);
        grid.addColumn(User::getEmail)
            .setHeader("Email").setFlexGrow(2);
        grid.addColumn(User::getRole)
            .setHeader("Role").setSortable(true);
        grid.addComponentColumn(u -> {
            Span badge = new Span(
                u.isEnabled() ? "Active" : "Inactive");
            badge.addClassNames("badge", u.isEnabled() ? "badge-active" : "badge-inactive");
            return badge;
        }).setHeader("Status");
        grid.addComponentColumn(u -> {
            Button edit = new Button("Edit");
            edit.addThemeVariants(
                ButtonVariant.LUMO_SMALL,
                ButtonVariant.LUMO_PRIMARY);
            Button delete = new Button("Delete");
            delete.addThemeVariants(
                ButtonVariant.LUMO_SMALL,
                ButtonVariant.LUMO_ERROR);
            edit.addClickListener(e -> openForm(u));
            delete.addClickListener(e -> deleteUser(u));
            return new HorizontalLayout(edit, delete);
        }).setHeader("Actions").setWidth("160px").setFlexGrow(0);
        return grid;
    }

    private void filterUsers(String value) {
        if (value == null || value.isBlank()) {
            refreshGrid();
            return;
        }
        grid.setItems(userService.getAllUsers().stream()
            .filter(u ->
                u.getUsername().toLowerCase()
                    .contains(value.toLowerCase()) ||
                u.getRole().toLowerCase()
                    .contains(value.toLowerCase()))
            .toList());
    }

    private void refreshGrid() {
        grid.setItems(userService.getAllUsers());
    }

    private void openForm(User user) {
        UserForm form = new UserForm(user, userService, () -> {
            refreshGrid();
            notify("User saved!", true);
        });
        form.open();
    }

    private void deleteUser(User user) {
        userService.deleteUser(user.getId());
        refreshGrid();
        notify("User deleted!", true);
    }

    private void notify(String msg, boolean success) {
        Notification n = Notification.show(msg, 3000,
            Notification.Position.BOTTOM_END);
        n.addThemeVariants(success
            ? NotificationVariant.LUMO_SUCCESS
            : NotificationVariant.LUMO_ERROR);
    }
}