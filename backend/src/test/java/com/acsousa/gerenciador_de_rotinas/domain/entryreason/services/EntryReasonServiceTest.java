package com.acsousa.gerenciador_de_rotinas.domain.entryreason.services;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.usecases.*;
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
@DisplayName("Testes Unitários - EntryReasonService (Facade)")
class EntryReasonServiceTest {

    @Mock
    private CreateEntryReasonUseCase createUseCase;
    @Mock
    private UpdateEntryReasonUseCase updateUseCase;
    @Mock
    private DeleteEntryReasonUseCase deleteUseCase;
    @Mock
    private ToggleEntryReasonStatusUseCase toggleStatusUseCase;
    @Mock
    private FindEntryReasonByIdUseCase findByIdUseCase;
    @Mock
    private FindAllEntryReasonsUseCase findAllUseCase;

    @InjectMocks
    private EntryReasonService service;

    private EntryReasonResponseRecord dummyResponse(Long id) {
        return new EntryReasonResponseRecord(id, "Energia Elétrica", EntityStatus.ACTIVE, Instant.now(), Instant.now(), 1L);
    }

    @Test
    @DisplayName("Deve delegar criação para CreateEntryReasonUseCase")
    void shouldDelegateToCreateUseCase() {
        EntryReasonCreateRecord record = new EntryReasonCreateRecord("Energia Elétrica", 1L);
        when(createUseCase.execute(record)).thenReturn(dummyResponse(1L));

        EntryReasonResponseRecord response = service.create(record);

        assertThat(response).isNotNull();
        verify(createUseCase).execute(record);
    }

    @Test
    @DisplayName("Deve delegar atualização para UpdateEntryReasonUseCase")
    void shouldDelegateToUpdateUseCase() {
        EntryReasonUpdateRecord record = new EntryReasonUpdateRecord("Água e Esgoto", EntityStatus.ACTIVE, 1L);
        when(updateUseCase.execute(1L, record)).thenReturn(dummyResponse(1L));

        EntryReasonResponseRecord response = service.update(1L, record);

        assertThat(response).isNotNull();
        verify(updateUseCase).execute(1L, record);
    }

    @Test
    @DisplayName("Deve delegar exclusão para DeleteEntryReasonUseCase")
    void shouldDelegateToDeleteUseCase() {
        service.delete(1L);
        verify(deleteUseCase).execute(1L);
    }

    @Test
    @DisplayName("Deve delegar toggle de status para ToggleEntryReasonStatusUseCase")
    void shouldDelegateToToggleStatusUseCase() {
        when(toggleStatusUseCase.execute(1L, 99L)).thenReturn(dummyResponse(1L));

        EntryReasonResponseRecord response = service.toggleStatus(1L, 99L);

        assertThat(response).isNotNull();
        verify(toggleStatusUseCase).execute(1L, 99L);
    }

    @Test
    @DisplayName("Deve delegar busca por ID para FindEntryReasonByIdUseCase")
    void shouldDelegateToFindByIdUseCase() {
        when(findByIdUseCase.execute(1L)).thenReturn(dummyResponse(1L));

        EntryReasonResponseRecord response = service.findById(1L);

        assertThat(response).isNotNull();
        verify(findByIdUseCase).execute(1L);
    }

    @Test
    @DisplayName("Deve delegar busca paginada para FindAllEntryReasonsUseCase")
    void shouldDelegateToFindAllUseCase() {
        Pageable pageable = PageRequest.of(0, 10);
        when(findAllUseCase.execute(pageable)).thenReturn(new PageImpl<>(List.of(dummyResponse(1L))));

        Page<EntryReasonResponseRecord> response = service.findAll(pageable);

        assertThat(response).isNotEmpty();
        verify(findAllUseCase).execute(pageable);
    }

    @Test
    @DisplayName("Deve delegar busca de ativos para FindAllEntryReasonsUseCase.executeActive")
    void shouldDelegateToFindAllActiveUseCase() {
        when(findAllUseCase.executeActive()).thenReturn(List.of(dummyResponse(1L)));

        List<EntryReasonResponseRecord> response = service.findAllActive();

        assertThat(response).hasSize(1);
        verify(findAllUseCase).executeActive();
    }
}
