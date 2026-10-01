package com.acsousa.gerenciador_de_rotinas.domain.project.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateProjectUseCase {
    private final ProjectRepository projectRepository;

    @Transactional
    public ProjectResponseRecord execute(Long id, ProjectUpdateRecord updateRecord) {
        log.info("Iniciando atualização do projeto ID: {}", id);

        ProjectModel entity = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto ou convênio não encontrado com o ID: " + id));

        if (projectRepository.existsByDescriptionIgnoreCaseAndIdNot(updateRecord.description().trim(), id)) {
            throw new AttributeAlreadyExistsException("Já existe outro projeto ou convênio cadastrado com esta descrição.");
        }

        updateRecord.updateEntity(entity);
        ProjectModel updated = projectRepository.save(entity);
        log.info("Projeto ID {} atualizado com sucesso.", id);
        return ProjectResponseRecord.fromEntity(updated);
    }
}
