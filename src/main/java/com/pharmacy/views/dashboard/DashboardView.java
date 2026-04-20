package com.pharmacy.views.dashboard;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route("dashboard")
@PageTitle("Dashboard")
public class DashboardView extends VerticalLayout {
    public DashboardView() {
        add(new com.vaadin.flow.component.html.H2("Dashboard"));
    }
}

