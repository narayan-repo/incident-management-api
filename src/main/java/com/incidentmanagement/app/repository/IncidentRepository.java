package com.incidentmanagement.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.incidentmanagement.app.model.Incident;
import com.incidentmanagement.app.model.Severity;
import com.incidentmanagement.app.model.Status;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByStatus(Status status);

    List<Incident> findBySeverity(Severity severity);

    List<Incident> findByApplicationNameContainingIgnoreCase(String application);

}