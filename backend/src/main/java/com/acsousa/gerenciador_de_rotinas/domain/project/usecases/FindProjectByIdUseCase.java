package com.acsousa.gerenciador_de_rotinas.domain.project.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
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
public class FindProjectByIdUseCase {
    private final ProjectRepository projectRepository;

    @Transactional(readOnly = true)
    public ProjectResponseRecord execute(Long id) {
        log.info("Buscando projeto por ID: {}", id);

        ProjectModel entity = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto ou convênio não encontrado com o ID: " + id));

        return ProjectResponseRecord.fromEntity(entity);
    }
}
