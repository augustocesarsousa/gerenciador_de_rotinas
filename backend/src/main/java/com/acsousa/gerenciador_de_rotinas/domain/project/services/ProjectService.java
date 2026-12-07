package com.acsousa.gerenciador_de_rotinas.domain.project.services;

import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.usecases.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final CreateProjectUseCase createProjectUseCase;
    private final UpdateProjectUseCase updateProjectUseCase;
    private final DeleteProjectUseCase deleteProjectUseCase;
    private final ToggleProjectStatusUseCase toggleProjectStatusUseCase;
    private final FindProjectByIdUseCase findProjectByIdUseCase;
    private final FindAllProjectsUseCase findAllProjectsUseCase;

    public ProjectResponseRecord create(ProjectCreateRecord createRecord) {
        return createProjectUseCase.execute(createRecord);
    }

    public ProjectResponseRecord update(Long id, ProjectUpdateRecord updateRecord) {
        return updateProjectUseCase.execute(id, updateRecord);
    }

    public void delete(Long id) {
        deleteProjectUseCase.execute(id);
    }

    public ProjectResponseRecord toggleStatus(Long id, Long userIdEdit) {
        return toggleProjectStatusUseCase.execute(id, userIdEdit);
    }

    public ProjectResponseRecord findById(Long id) {
        return findProjectByIdUseCase.execute(id);
    }

    public Page<ProjectResponseRecord> findAll(Pageable pageable) {
        return findAllProjectsUseCase.execute(pageable);
    }

    public List<ProjectResponseRecord> findAllActive() {
        return findAllProjectsUseCase.executeActive();
    }
}
