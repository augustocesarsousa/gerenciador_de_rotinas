package com.acsousa.gerenciador_de_rotinas.domain.entrytype.services;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.usecases.*;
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
@DisplayName("Testes Unitários - EntryTypeService (Facade)")
class EntryTypeServiceTest {

    @Mock
    private CreateEntryTypeUseCase createUseCase;
    @Mock
    private UpdateEntryTypeUseCase updateUseCase;
    @Mock
    private DeleteEntryTypeUseCase deleteUseCase;
    @Mock
    private ToggleEntryTypeStatusUseCase toggleStatusUseCase;
    @Mock
    private FindEntryTypeByIdUseCase findByIdUseCase;
    @Mock
    private FindAllEntryTypesUseCase findAllUseCase;

    @InjectMocks
    private EntryTypeService service;

    private EntryTypeResponseRecord dummyResponse(Long id) {
        return new EntryTypeResponseRecord(id, "Doação", EntityStatus.ACTIVE, Instant.now(), Instant.now(), 1L);
    }

    @Test
    @DisplayName("Deve delegar criação para CreateEntryTypeUseCase")
    void shouldDelegateToCreateUseCase() {
        EntryTypeCreateRecord record = new EntryTypeCreateRecord("Doação", 1L);
        when(createUseCase.execute(record)).thenReturn(dummyResponse(1L));

        EntryTypeResponseRecord response = service.create(record);

        assertThat(response).isNotNull();
        verify(createUseCase).execute(record);
    }

    @Test
    @DisplayName("Deve delegar atualização para UpdateEntryTypeUseCase")
    void shouldDelegateToUpdateUseCase() {
        EntryTypeUpdateRecord record = new EntryTypeUpdateRecord("Mensalidade", EntityStatus.ACTIVE, 1L);
        when(updateUseCase.execute(1L, record)).thenReturn(dummyResponse(1L));

        EntryTypeResponseRecord response = service.update(1L, record);

        assertThat(response).isNotNull();
        verify(updateUseCase).execute(1L, record);
    }

    @Test
    @DisplayName("Deve delegar exclusão para DeleteEntryTypeUseCase")
    void shouldDelegateToDeleteUseCase() {
        service.delete(1L);
        verify(deleteUseCase).execute(1L);
    }

    @Test
    @DisplayName("Deve delegar toggle de status para ToggleEntryTypeStatusUseCase")
    void shouldDelegateToToggleStatusUseCase() {
        when(toggleStatusUseCase.execute(1L, 99L)).thenReturn(dummyResponse(1L));

        EntryTypeResponseRecord response = service.toggleStatus(1L, 99L);

        assertThat(response).isNotNull();
        verify(toggleStatusUseCase).execute(1L, 99L);
    }

    @Test
    @DisplayName("Deve delegar busca por ID para FindEntryTypeByIdUseCase")
    void shouldDelegateToFindByIdUseCase() {
        when(findByIdUseCase.execute(1L)).thenReturn(dummyResponse(1L));

        EntryTypeResponseRecord response = service.findById(1L);

        assertThat(response).isNotNull();
        verify(findByIdUseCase).execute(1L);
    }

    @Test
    @DisplayName("Deve delegar busca paginada para FindAllEntryTypesUseCase")
    void shouldDelegateToFindAllUseCase() {
        Pageable pageable = PageRequest.of(0, 10);
        when(findAllUseCase.execute(pageable)).thenReturn(new PageImpl<>(List.of(dummyResponse(1L))));

        Page<EntryTypeResponseRecord> response = service.findAll(pageable);

        assertThat(response).isNotEmpty();
        verify(findAllUseCase).execute(pageable);
    }

    @Test
    @DisplayName("Deve delegar busca de ativos para FindAllEntryTypesUseCase.executeActive")
    void shouldDelegateToFindAllActiveUseCase() {
        when(findAllUseCase.executeActive()).thenReturn(List.of(dummyResponse(1L)));

        List<EntryTypeResponseRecord> response = service.findAllActive();

        assertThat(response).hasSize(1);
        verify(findAllUseCase).executeActive();
    }
}
