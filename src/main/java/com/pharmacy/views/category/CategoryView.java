package com.pharmacy.views.category;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route("category")
@PageTitle("Category")
public class CategoryView extends VerticalLayout {
    public CategoryView() {
        add(new com.vaadin.flow.component.html.H2("Category Management"));
    }
}

