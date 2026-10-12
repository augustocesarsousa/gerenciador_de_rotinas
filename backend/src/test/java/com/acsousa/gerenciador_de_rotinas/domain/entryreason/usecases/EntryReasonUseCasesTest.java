package com.acsousa.gerenciador_de_rotinas.domain.entryreason.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories.EntryReasonRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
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
@DisplayName("Testes Unitários de Regras de Negócio - EntryReason UseCases")
class EntryReasonUseCasesTest {

    @Mock
    private EntryReasonRepository entryReasonRepository;
    @Mock
    private FinancialEntryRepository financialEntryRepository;

    private CreateEntryReasonUseCase createUseCase;
    private UpdateEntryReasonUseCase updateUseCase;
    private DeleteEntryReasonUseCase deleteUseCase;
    private ToggleEntryReasonStatusUseCase toggleStatusUseCase;

    private EntryReasonModel entity;

    @BeforeEach
    void setUp() {
        createUseCase = new CreateEntryReasonUseCase(entryReasonRepository);
        updateUseCase = new UpdateEntryReasonUseCase(entryReasonRepository);
        deleteUseCase = new DeleteEntryReasonUseCase(entryReasonRepository, financialEntryRepository);
        toggleStatusUseCase = new ToggleEntryReasonStatusUseCase(entryReasonRepository, financialEntryRepository);

        entity = new EntryReasonModel();
        entity.setId(1L);
        entity.setDescription("Energia Elétrica");
        entity.setStatus(EntityStatus.ACTIVE);
        entity.setUserIdEdit(1L);
    }

    @Nested
    @DisplayName("Cenários de Unicidade de Descrição")
    class UniquenessTests {

        @Test
        @DisplayName("Deve falhar ao tentar cadastrar motivo com descrição duplicada")
        void shouldThrowAttributeAlreadyExistsExceptionWhenDescriptionExists() {
            EntryReasonCreateRecord record = new EntryReasonCreateRecord("Energia Elétrica", 1L);
            when(entryReasonRepository.existsByDescriptionIgnoreCase("Energia Elétrica")).thenReturn(true);

            assertThatThrownBy(() -> createUseCase.execute(record))
                    .isInstanceOf(AttributeAlreadyExistsException.class)
                    .hasMessageContaining("Já existe um motivo de lançamento");

            verify(entryReasonRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve criar com sucesso quando descrição for única")
        void shouldCreateSuccessfullyWhenDescriptionIsUnique() {
            EntryReasonCreateRecord record = new EntryReasonCreateRecord("Água e Esgoto", 1L);
            when(entryReasonRepository.existsByDescriptionIgnoreCase("Água e Esgoto")).thenReturn(false);
            when(entryReasonRepository.save(any(EntryReasonModel.class))).thenAnswer(inv -> {
                EntryReasonModel m = inv.getArgument(0);
                m.setId(10L);
                return m;
            });

            EntryReasonResponseRecord response = createUseCase.execute(record);

            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(10L);
            verify(entryReasonRepository).save(any(EntryReasonModel.class));
        }

        @Test
        @DisplayName("Deve falhar ao atualizar para descrição já utilizada por outro ID")
        void shouldThrowAttributeAlreadyExistsExceptionWhenUpdatingToDuplicate() {
            EntryReasonUpdateRecord updateRecord = new EntryReasonUpdateRecord("Internet Fibra", EntityStatus.ACTIVE, 1L);
            when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(entryReasonRepository.existsByDescriptionIgnoreCaseAndIdNot("Internet Fibra", 1L)).thenReturn(true);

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
            when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByEntryReasonId(1L)).thenReturn(true);

            assertThatThrownBy(() -> deleteUseCase.execute(1L))
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("lançamentos financeiros vinculados");

            verify(entryReasonRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Deve excluir fisicamente com sucesso quando não houver lançamentos vinculados")
        void shouldDeleteSuccessfullyWhenNoLinkedEntries() {
            when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByEntryReasonId(1L)).thenReturn(false);

            deleteUseCase.execute(1L);

            verify(entryReasonRepository).delete(entity);
        }

        @Test
        @DisplayName("Deve lançar ResourceNotFoundException ao tentar excluir ID inexistente")
        void shouldThrowResourceNotFoundExceptionWhenIdNotFound() {
            when(entryReasonRepository.findById(999L)).thenReturn(Optional.empty());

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
            when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByEntryReasonId(1L)).thenReturn(false);
            when(entryReasonRepository.save(entity)).thenReturn(entity);

            EntryReasonResponseRecord response = toggleStatusUseCase.execute(1L, 99L);

            assertThat(response).isNotNull();
            assertThat(entity.getStatus()).isEqualTo(EntityStatus.INACTIVE);
            verify(entryReasonRepository).save(entity);
        }

        @Test
        @DisplayName("Deve falhar ao inativar registro ACTIVE com lançamentos vinculados")
        void shouldThrowBusinessValidationExceptionWhenDeactivatingWithLinkedEntries() {
            when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByEntryReasonId(1L)).thenReturn(true);

            assertThatThrownBy(() -> toggleStatusUseCase.execute(1L, 99L))
                    .isInstanceOf(BusinessValidationException.class);

            verify(entryReasonRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve reativar registro INACTIVE para ACTIVE")
        void shouldReactivateWhenCurrentlyInactive() {
            entity.setStatus(EntityStatus.INACTIVE);
            when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(entryReasonRepository.save(entity)).thenReturn(entity);

            EntryReasonResponseRecord response = toggleStatusUseCase.execute(1L, 99L);

            assertThat(response).isNotNull();
            assertThat(entity.getStatus()).isEqualTo(EntityStatus.ACTIVE);
            verify(entryReasonRepository).save(entity);
        }
    }
}
