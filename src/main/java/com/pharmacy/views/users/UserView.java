package com.pharmacy.views.users;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route("users")
@PageTitle("Users")
public class UserView extends VerticalLayout {
    public UserView() {
        add(new com.vaadin.flow.component.html.H2("User Management"));
    }
}

