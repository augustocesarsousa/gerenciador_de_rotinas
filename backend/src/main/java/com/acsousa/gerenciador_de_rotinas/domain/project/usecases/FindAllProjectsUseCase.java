package com.acsousa.gerenciador_de_rotinas.domain.project.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FindAllProjectsUseCase {
    private final ProjectRepository projectRepository;

    @Transactional(readOnly = true)
    public Page<ProjectResponseRecord> execute(Pageable pageable) {
        log.info("Listando projetos paginados: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return projectRepository.findAll(pageable)
                .map(ProjectResponseRecord::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponseRecord> executeActive() {
        log.info("Listando todos os projetos ativos ordenados por descrição");
        return projectRepository.findByStatusOrderByDescriptionAsc(EntityStatus.ACTIVE)
                .stream()
                .map(ProjectResponseRecord::fromEntity)
                .toList();
    }
}
