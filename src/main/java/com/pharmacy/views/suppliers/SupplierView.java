package com.pharmacy.views.suppliers;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route("suppliers")
@PageTitle("Suppliers")
public class SupplierView extends VerticalLayout {
    public SupplierView() {
        add(new com.vaadin.flow.component.html.H2("Supplier Management"));
    }
}

