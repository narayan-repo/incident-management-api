package com.incidentmanagement.app.model.views;

import com.incidentmanagement.app.model.Severity;
import com.incidentmanagement.app.model.Status;

public interface IncidentSummaryView {
    Long getId();
    String getTitle();
    Status getStatus();
    Severity getSeverity();
    String getApplicationName();
}