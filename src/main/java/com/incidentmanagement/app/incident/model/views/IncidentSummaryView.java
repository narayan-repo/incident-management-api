package com.incidentmanagement.app.incident.model.views;

import com.incidentmanagement.app.incident.model.Severity;
import com.incidentmanagement.app.incident.model.Status;

public interface IncidentSummaryView {
    Long getId();
    String getTitle();
    Status getStatus();
    Severity getSeverity();
    String getApplicationName();
}