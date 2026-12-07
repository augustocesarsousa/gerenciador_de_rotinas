package com.acsousa.gerenciador_de_rotinas.domain.project.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.repositories.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários de Regras de Negócio - Project UseCases")
class ProjectUseCasesTest {

    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private FinancialEntryRepository financialEntryRepository;

    private CreateProjectUseCase createUseCase;
    private UpdateProjectUseCase updateUseCase;
    private DeleteProjectUseCase deleteUseCase;
    private ToggleProjectStatusUseCase toggleStatusUseCase;

    private ProjectModel entity;

    @BeforeEach
    void setUp() {
        createUseCase = new CreateProjectUseCase(projectRepository);
        updateUseCase = new UpdateProjectUseCase(projectRepository);
        deleteUseCase = new DeleteProjectUseCase(projectRepository, financialEntryRepository);
        toggleStatusUseCase = new ToggleProjectStatusUseCase(projectRepository, financialEntryRepository);

        entity = new ProjectModel();
        entity.setId(1L);
        entity.setDescription("Edital FNAS 2026");
        entity.setStatus(EntityStatus.ACTIVE);
        entity.setUserIdEdit(1L);
    }

    @Nested
    @DisplayName("Cenários de Unicidade de Descrição")
    class UniquenessTests {

        @Test
        @DisplayName("Deve falhar ao tentar cadastrar projeto com descrição duplicada")
        void shouldThrowAttributeAlreadyExistsExceptionWhenDescriptionExists() {
            ProjectCreateRecord record = new ProjectCreateRecord("Edital FNAS 2026", 1L);
            when(projectRepository.existsByDescriptionIgnoreCase("Edital FNAS 2026")).thenReturn(true);

            assertThatThrownBy(() -> createUseCase.execute(record))
                    .isInstanceOf(AttributeAlreadyExistsException.class)
                    .hasMessageContaining("Já existe um projeto ou convênio");

            verify(projectRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve criar com sucesso quando descrição for única")
        void shouldCreateSuccessfullyWhenDescriptionIsUnique() {
            ProjectCreateRecord record = new ProjectCreateRecord("Edital Novo 2026", 1L);
            when(projectRepository.existsByDescriptionIgnoreCase("Edital Novo 2026")).thenReturn(false);
            when(projectRepository.save(any(ProjectModel.class))).thenAnswer(inv -> {
                ProjectModel m = inv.getArgument(0);
                m.setId(10L);
                return m;
            });

            ProjectResponseRecord response = createUseCase.execute(record);

            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(10L);
            verify(projectRepository).save(any(ProjectModel.class));
        }

        @Test
        @DisplayName("Deve falhar ao atualizar para descrição já utilizada por outro ID")
        void shouldThrowAttributeAlreadyExistsExceptionWhenUpdatingToDuplicate() {
            ProjectUpdateRecord updateRecord = new ProjectUpdateRecord("Edital Existente", EntityStatus.ACTIVE, 1L);
            when(projectRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(projectRepository.existsByDescriptionIgnoreCaseAndIdNot("Edital Existente", 1L)).thenReturn(true);

            assertThatThrownBy(() -> updateUseCase.execute(1L, updateRecord))
                    .isInstanceOf(AttributeAlreadyExistsException.class);
        }
    }

    @Nested
    @DisplayName("Cenários de Bloqueio de Exclusão Física")
    class DeletionTests {

        @Test
        @DisplayName("Deve lançar BusinessValidationException ao tentar excluir com lançamentos vinculados")
        void shouldThrowBusinessValidationExceptionWhenLinkedFinancialEntriesExist() {
            when(projectRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByProjectId(1L)).thenReturn(true);

            assertThatThrownBy(() -> deleteUseCase.execute(1L))
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("lançamentos financeiros vinculados");

            verify(projectRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Deve excluir fisicamente com sucesso quando não houver lançamentos vinculados")
        void shouldDeleteSuccessfullyWhenNoLinkedEntries() {
            when(projectRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByProjectId(1L)).thenReturn(false);

            deleteUseCase.execute(1L);

            verify(projectRepository).delete(entity);
        }

        @Test
        @DisplayName("Deve lançar ResourceNotFoundException ao tentar excluir ID inexistente")
        void shouldThrowResourceNotFoundExceptionWhenIdNotFound() {
            when(projectRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> deleteUseCase.execute(999L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Cenários de Inativação Lógica")
    class ToggleStatusTests {

        @Test
        @DisplayName("Deve inativar com sucesso registro ACTIVE sem lançamentos vinculados")
        void shouldDeactivateSuccessfullyWhenNoLinkedEntries() {
            when(projectRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByProjectId(1L)).thenReturn(false);
            when(projectRepository.save(entity)).thenReturn(entity);

            ProjectResponseRecord response = toggleStatusUseCase.execute(1L, 99L);

            assertThat(response).isNotNull();
            assertThat(entity.getStatus()).isEqualTo(EntityStatus.INACTIVE);
            verify(projectRepository).save(entity);
        }

        @Test
        @DisplayName("Deve falhar ao inativar registro ACTIVE com lançamentos vinculados")
        void shouldThrowBusinessValidationExceptionWhenDeactivatingWithLinkedEntries() {
            when(projectRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByProjectId(1L)).thenReturn(true);

            assertThatThrownBy(() -> toggleStatusUseCase.execute(1L, 99L))
                    .isInstanceOf(BusinessValidationException.class);

            verify(projectRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve reativar registro INACTIVE para ACTIVE")
        void shouldReactivateWhenCurrentlyInactive() {
            entity.setStatus(EntityStatus.INACTIVE);
            when(projectRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(projectRepository.save(entity)).thenReturn(entity);

            ProjectResponseRecord response = toggleStatusUseCase.execute(1L, 99L);

            assertThat(response).isNotNull();
            assertThat(entity.getStatus()).isEqualTo(EntityStatus.ACTIVE);
            verify(projectRepository).save(entity);
        }
    }
}
