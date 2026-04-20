package com.pharmacy.views.inventory;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route("medicine")
@PageTitle("Medicine")
public class MedicineView extends VerticalLayout {
    public MedicineView() {
        add(new com.vaadin.flow.component.html.H2("Medicine Inventory"));
    }
}

