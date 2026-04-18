package com.pharmacy.views.login;

import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Login | PharmaCare")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm loginForm = new LoginForm();

    public LoginView() {
        addClassName("login-view");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        // Logo
        Span logo = new Span();
        logo.getElement().setProperty("innerHTML",
                "<svg width='64' height='64' viewBox='0 0 64 64'>" +
                        "<rect width='64' height='64' rx='16' fill='white' fill-opacity='0.2'/>" +
                        "<rect x='27' y='10' width='10' height='44' rx='5' fill='white'/>" +
                        "<rect x='10' y='27' width='44' height='10' rx='5' fill='white'/>" +
                        "</svg>");

        H1 title = new H1("PharmaCare");
        title.addClassName("login-title");

        Paragraph subtitle = new Paragraph("Pharmacy Management System");
        subtitle.addClassName("login-subtitle");

        loginForm.setAction("login");
        loginForm.getStyle()
                .set("border-radius", "18px")
                .set("overflow", "hidden");

        add(logo, title, subtitle, loginForm);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation()
                .getQueryParameters()
                .getParameters()
                .containsKey("error")) {
            loginForm.setError(true);
        }
    }
}
