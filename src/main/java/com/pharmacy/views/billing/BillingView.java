package com.pharmacy.views.billing;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route("billing")
@PageTitle("Billing")
public class BillingView extends VerticalLayout {
    public BillingView() {
        add(new com.vaadin.flow.component.html.H2("Billing"));
    }
}

