package com.pharmacy.views.reports;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@Route("reports")
@PageTitle("Reports")
public class ReportView extends VerticalLayout {
    public ReportView() {
        add(new com.vaadin.flow.component.html.H2("Reports"));
    }
}

