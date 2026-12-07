package com.acsousa.gerenciador_de_rotinas.domain.entrytype.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.repositories.EntryTypeRepository;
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
@DisplayName("Testes Unitários de Regras de Negócio - EntryType UseCases")
class EntryTypeUseCasesTest {

    @Mock
    private EntryTypeRepository entryTypeRepository;
    @Mock
    private FinancialEntryRepository financialEntryRepository;

    private CreateEntryTypeUseCase createUseCase;
    private UpdateEntryTypeUseCase updateUseCase;
    private DeleteEntryTypeUseCase deleteUseCase;
    private ToggleEntryTypeStatusUseCase toggleStatusUseCase;

    private EntryTypeModel entity;

    @BeforeEach
    void setUp() {
        createUseCase = new CreateEntryTypeUseCase(entryTypeRepository);
        updateUseCase = new UpdateEntryTypeUseCase(entryTypeRepository);
        deleteUseCase = new DeleteEntryTypeUseCase(entryTypeRepository, financialEntryRepository);
        toggleStatusUseCase = new ToggleEntryTypeStatusUseCase(entryTypeRepository, financialEntryRepository);

        entity = new EntryTypeModel();
        entity.setId(1L);
        entity.setDescription("Doação");
        entity.setStatus(EntityStatus.ACTIVE);
        entity.setUserIdEdit(1L);
    }

    @Nested
    @DisplayName("Cenários de Unicidade de Descrição")
    class UniquenessTests {

        @Test
        @DisplayName("Deve falhar ao tentar cadastrar tipo com descrição duplicada")
        void shouldThrowAttributeAlreadyExistsExceptionWhenDescriptionExists() {
            EntryTypeCreateRecord record = new EntryTypeCreateRecord("Doação", 1L);
            when(entryTypeRepository.existsByDescriptionIgnoreCase("Doação")).thenReturn(true);

            assertThatThrownBy(() -> createUseCase.execute(record))
                    .isInstanceOf(AttributeAlreadyExistsException.class)
                    .hasMessageContaining("Já existe um tipo de lançamento");

            verify(entryTypeRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve criar com sucesso quando descrição for única")
        void shouldCreateSuccessfullyWhenDescriptionIsUnique() {
            EntryTypeCreateRecord record = new EntryTypeCreateRecord("Mensalidade", 1L);
            when(entryTypeRepository.existsByDescriptionIgnoreCase("Mensalidade")).thenReturn(false);
            when(entryTypeRepository.save(any(EntryTypeModel.class))).thenAnswer(inv -> {
                EntryTypeModel m = inv.getArgument(0);
                m.setId(10L);
                return m;
            });

            EntryTypeResponseRecord response = createUseCase.execute(record);

            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(10L);
            verify(entryTypeRepository).save(any(EntryTypeModel.class));
        }

        @Test
        @DisplayName("Deve falhar ao atualizar para descrição já utilizada por outro ID")
        void shouldThrowAttributeAlreadyExistsExceptionWhenUpdatingToDuplicate() {
            EntryTypeUpdateRecord updateRecord = new EntryTypeUpdateRecord("Doação Duplicada", EntityStatus.ACTIVE, 1L);
            when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(entryTypeRepository.existsByDescriptionIgnoreCaseAndIdNot("Doação Duplicada", 1L)).thenReturn(true);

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
            when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByEntryTypeId(1L)).thenReturn(true);

            assertThatThrownBy(() -> deleteUseCase.execute(1L))
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("lançamentos financeiros vinculados");

            verify(entryTypeRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Deve excluir fisicamente com sucesso quando não houver lançamentos vinculados")
        void shouldDeleteSuccessfullyWhenNoLinkedEntries() {
            when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByEntryTypeId(1L)).thenReturn(false);

            deleteUseCase.execute(1L);

            verify(entryTypeRepository).delete(entity);
        }

        @Test
        @DisplayName("Deve lançar ResourceNotFoundException ao tentar excluir ID inexistente")
        void shouldThrowResourceNotFoundExceptionWhenIdNotFound() {
            when(entryTypeRepository.findById(999L)).thenReturn(Optional.empty());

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
            when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByEntryTypeId(1L)).thenReturn(false);
            when(entryTypeRepository.save(entity)).thenReturn(entity);

            EntryTypeResponseRecord response = toggleStatusUseCase.execute(1L, 99L);

            assertThat(response).isNotNull();
            assertThat(entity.getStatus()).isEqualTo(EntityStatus.INACTIVE);
            verify(entryTypeRepository).save(entity);
        }

        @Test
        @DisplayName("Deve falhar ao inativar registro ACTIVE com lançamentos vinculados")
        void shouldThrowBusinessValidationExceptionWhenDeactivatingWithLinkedEntries() {
            when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByEntryTypeId(1L)).thenReturn(true);

            assertThatThrownBy(() -> toggleStatusUseCase.execute(1L, 99L))
                    .isInstanceOf(BusinessValidationException.class);

            verify(entryTypeRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve reativar registro INACTIVE para ACTIVE")
        void shouldReactivateWhenCurrentlyInactive() {
            entity.setStatus(EntityStatus.INACTIVE);
            when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(entryTypeRepository.save(entity)).thenReturn(entity);

            EntryTypeResponseRecord response = toggleStatusUseCase.execute(1L, 99L);

            assertThat(response).isNotNull();
            assertThat(entity.getStatus()).isEqualTo(EntityStatus.ACTIVE);
            verify(entryTypeRepository).save(entity);
        }
    }
}
