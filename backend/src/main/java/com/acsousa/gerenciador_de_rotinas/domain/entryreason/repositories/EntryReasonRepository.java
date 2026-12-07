package com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntryReasonRepository extends JpaRepository<EntryReasonModel, Long> {
    boolean existsByDescriptionIgnoreCase(String description);

    boolean existsByDescriptionIgnoreCaseAndIdNot(String description, Long id);

    List<EntryReasonModel> findByStatusOrderByDescriptionAsc(EntityStatus status);
}
