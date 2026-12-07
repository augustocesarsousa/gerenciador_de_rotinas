package com.acsousa.gerenciador_de_rotinas.domain.project.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateProjectUseCase {
    private final ProjectRepository projectRepository;

    @Transactional
    public ProjectResponseRecord execute(ProjectCreateRecord createRecord) {
        log.info("Iniciando criação de projeto/convênio: {}", createRecord.description());

        if (projectRepository.existsByDescriptionIgnoreCase(createRecord.description().trim())) {
            throw new AttributeAlreadyExistsException("Já existe um projeto ou convênio cadastrado com esta descrição.");
        }

        ProjectModel entity = createRecord.toEntity();
        ProjectModel saved = projectRepository.save(entity);
        log.info("Projeto criado com sucesso. ID: {}", saved.getId());
        return ProjectResponseRecord.fromEntity(saved);
    }
}
