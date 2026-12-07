package com.acsousa.gerenciador_de_rotinas.domain.entrytype.repositories;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntryTypeRepository extends JpaRepository<EntryTypeModel, Long> {
    boolean existsByDescriptionIgnoreCase(String description);

    boolean existsByDescriptionIgnoreCaseAndIdNot(String description, Long id);

    List<EntryTypeModel> findByStatusOrderByDescriptionAsc(EntityStatus status);
}
