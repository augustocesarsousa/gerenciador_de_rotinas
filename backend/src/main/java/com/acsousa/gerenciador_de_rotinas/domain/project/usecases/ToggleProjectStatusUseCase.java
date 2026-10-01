package com.acsousa.gerenciador_de_rotinas.domain.project.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ToggleProjectStatusUseCase {
    private final ProjectRepository projectRepository;
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional
    public ProjectResponseRecord execute(Long id, Long userIdEdit) {
        log.info("Alternando status do projeto ID: {}", id);

        ProjectModel entity = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto ou convênio não encontrado com o ID: " + id));

        if (entity.getStatus() == EntityStatus.ACTIVE) {
            if (financialEntryRepository.existsByProjectId(id)) {
                throw new BusinessValidationException("Não é possível desativar o projeto pois existem lançamentos financeiros vinculados a ele.");
            }
            entity.setStatus(EntityStatus.INACTIVE);
        } else {
            entity.setStatus(EntityStatus.ACTIVE);
        }

        if (userIdEdit != null) {
            entity.setUserIdEdit(userIdEdit);
        }

        ProjectModel updated = projectRepository.save(entity);
        log.info("Status do projeto ID {} alterado para: {}", id, updated.getStatus());
        return ProjectResponseRecord.fromEntity(updated);
    }
}
