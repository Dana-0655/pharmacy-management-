package com.pharmacy.views.users;

import com.pharmacy.entity.User;
import com.pharmacy.service.UserService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;

public class UserForm extends Dialog {

    public UserForm(User user,
                    UserService userService,
                    Runnable onSave) {
        setWidth("480px");
        setCloseOnOutsideClick(false);

        Div header = new Div();
        header.addClassName("dialog-header");
        header.add(new H3(user.getId() == null
            ? "Add User" : "Edit User"));

        TextField username = new TextField("Username");
        username.setRequired(true);
        username.setWidthFull();

        EmailField email = new EmailField("Email");
        email.setWidthFull();

        PasswordField password = new PasswordField("Password");
        password.setWidthFull();
        password.setHelperText(user.getId() != null
            ? "Leave blank to keep current password" : "");

        ComboBox<String> role = new ComboBox<>("Role");
        role.setItems("ADMIN", "PHARMACIST", "CASHIER");
        role.setRequired(true);
        role.setWidthFull();

        ComboBox<String> status = new ComboBox<>("Status");
        status.setItems("Active", "Inactive");
        status.setWidthFull();

        if (user.getId() != null) {
            username.setValue(user.getUsername() != null
                ? user.getUsername() : "");
            email.setValue(user.getEmail() != null
                ? user.getEmail() : "");
            role.setValue(user.getRole() != null
                ? user.getRole() : "");
            status.setValue(
                user.isEnabled() ? "Active" : "Inactive");
        } else {
            status.setValue("Active");
        }

        FormLayout form = new FormLayout(
            username, email, password, role, status);
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("300px", 2));

        Button save = new Button("Save");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            if (username.isEmpty() || role.isEmpty()) {
                Notification.show(
                    "Username and Role are required!");
                return;
            }
            user.setUsername(username.getValue());
            user.setEmail(email.getValue());
            user.setRole(role.getValue());
            user.setEnabled(
                "Active".equals(status.getValue()));
            if (!password.isEmpty())
                user.setPassword(
                    userService.encodePassword(
                        password.getValue()));
            userService.saveUser(user);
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