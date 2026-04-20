package com.pharmacy.views.customers;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route("customers")
@PageTitle("Customers")
public class CustomerView extends VerticalLayout {
    public CustomerView() {
        add(new com.vaadin.flow.component.html.H2("Customer Management"));
    }
}

