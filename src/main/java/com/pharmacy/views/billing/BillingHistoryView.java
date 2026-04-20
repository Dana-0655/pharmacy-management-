package com.pharmacy.views.billing;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route("billing-history")
@PageTitle("Billing History")
public class BillingHistoryView extends VerticalLayout {
    public BillingHistoryView() {
        add(new com.vaadin.flow.component.html.H2("Billing History"));
    }
}

