package com.incidentmanagement.app.incident.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.incidentmanagement.app.incident.model.Incident;
import com.incidentmanagement.app.incident.model.IncidentComment;

import java.util.Optional;

public interface IncidentCommentRepository
        extends JpaRepository<IncidentComment, Long>, JpaSpecificationExecutor<IncidentComment> {

    Optional<IncidentComment> findByIdAndIncidentId(Long commentId, Long incidentId);

    Page<IncidentComment> findAllByIncident(Incident incident, Pageable pageable);
}
