package com.incidentmanagement.app.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.incidentmanagement.app.model.Incident;
import com.incidentmanagement.app.model.IncidentComment;

import java.util.Optional;

@Repository
public interface IncidentCommentRepository
        extends JpaRepository<IncidentComment, Long>, JpaSpecificationExecutor<IncidentComment> {

    Optional<IncidentComment> findByIdAndIncidentId(Long commentId, Long incidentId);

    Page<IncidentComment> findAllByIncident(Incident incident, Pageable pageable);
}
