package com.acsousa.gerenciador_de_rotinas.domain.project.services;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.usecases.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - ProjectService (Facade)")
class ProjectServiceTest {

    @Mock
    private CreateProjectUseCase createUseCase;
    @Mock
    private UpdateProjectUseCase updateUseCase;
    @Mock
    private DeleteProjectUseCase deleteUseCase;
    @Mock
    private ToggleProjectStatusUseCase toggleStatusUseCase;
    @Mock
    private FindProjectByIdUseCase findByIdUseCase;
    @Mock
    private FindAllProjectsUseCase findAllUseCase;

    @InjectMocks
    private ProjectService service;

    private ProjectResponseRecord dummyResponse(Long id) {
        return new ProjectResponseRecord(id, "Edital FNAS 2026", EntityStatus.ACTIVE, Instant.now(), Instant.now(), 1L);
    }

    @Test
    @DisplayName("Deve delegar criação para CreateProjectUseCase")
    void shouldDelegateToCreateUseCase() {
        ProjectCreateRecord record = new ProjectCreateRecord("Edital FNAS 2026", 1L);
        when(createUseCase.execute(record)).thenReturn(dummyResponse(1L));

        ProjectResponseRecord response = service.create(record);

        assertThat(response).isNotNull();
        verify(createUseCase).execute(record);
    }

    @Test
    @DisplayName("Deve delegar atualização para UpdateProjectUseCase")
    void shouldDelegateToUpdateUseCase() {
        ProjectUpdateRecord record = new ProjectUpdateRecord("Edital Novo", EntityStatus.ACTIVE, 1L);
        when(updateUseCase.execute(1L, record)).thenReturn(dummyResponse(1L));

        ProjectResponseRecord response = service.update(1L, record);

        assertThat(response).isNotNull();
        verify(updateUseCase).execute(1L, record);
    }

    @Test
    @DisplayName("Deve delegar exclusão para DeleteProjectUseCase")
    void shouldDelegateToDeleteUseCase() {
        service.delete(1L);
        verify(deleteUseCase).execute(1L);
    }

    @Test
    @DisplayName("Deve delegar toggle de status para ToggleProjectStatusUseCase")
    void shouldDelegateToToggleStatusUseCase() {
        when(toggleStatusUseCase.execute(1L, 99L)).thenReturn(dummyResponse(1L));

        ProjectResponseRecord response = service.toggleStatus(1L, 99L);

        assertThat(response).isNotNull();
        verify(toggleStatusUseCase).execute(1L, 99L);
    }

    @Test
    @DisplayName("Deve delegar busca por ID para FindProjectByIdUseCase")
    void shouldDelegateToFindByIdUseCase() {
        when(findByIdUseCase.execute(1L)).thenReturn(dummyResponse(1L));

        ProjectResponseRecord response = service.findById(1L);

        assertThat(response).isNotNull();
        verify(findByIdUseCase).execute(1L);
    }

    @Test
    @DisplayName("Deve delegar busca paginada para FindAllProjectsUseCase")
    void shouldDelegateToFindAllUseCase() {
        Pageable pageable = PageRequest.of(0, 10);
        when(findAllUseCase.execute(pageable)).thenReturn(new PageImpl<>(List.of(dummyResponse(1L))));

        Page<ProjectResponseRecord> response = service.findAll(pageable);

        assertThat(response).isNotEmpty();
        verify(findAllUseCase).execute(pageable);
    }

    @Test
    @DisplayName("Deve delegar busca de ativos para FindAllProjectsUseCase.executeActive")
    void shouldDelegateToFindAllActiveUseCase() {
        when(findAllUseCase.executeActive()).thenReturn(List.of(dummyResponse(1L)));

        List<ProjectResponseRecord> response = service.findAllActive();

        assertThat(response).hasSize(1);
        verify(findAllUseCase).executeActive();
    }
}
