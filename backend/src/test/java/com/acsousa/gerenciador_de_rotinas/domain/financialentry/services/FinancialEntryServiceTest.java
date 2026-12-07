package com.acsousa.gerenciador_de_rotinas.domain.financialentry.services;

import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.FinancialEntryStatus;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.OperationType;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryFilterRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.CancelFinancialEntryUseCase;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.CreateFinancialEntryUseCase;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.FindAllFinancialEntriesUseCase;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.FindFinancialEntryByIdUseCase;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.UpdateFinancialEntryUseCase;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - FinancialEntryService (Facade)")
class FinancialEntryServiceTest {

    @Mock
    private CreateFinancialEntryUseCase createFinancialEntryUseCase;
    @Mock
    private UpdateFinancialEntryUseCase updateFinancialEntryUseCase;
    @Mock
    private CancelFinancialEntryUseCase cancelFinancialEntryUseCase;
    @Mock
    private FindFinancialEntryByIdUseCase findFinancialEntryByIdUseCase;
    @Mock
    private FindAllFinancialEntriesUseCase findAllFinancialEntriesUseCase;

    @InjectMocks
    private FinancialEntryService service;

    private FinancialEntryResponseRecord createDummyResponse(Long id) {
        FinancialEntryModel model = new FinancialEntryModel();
        model.setId(id);
        model.setOperationType(OperationType.CREDIT);
        model.setAmount(new BigDecimal("150.00"));
        model.setPaymentDate(LocalDate.of(2026, 3, 1));
        model.setCompetenceDate(LocalDate.of(2026, 3, 1));
        model.setStatus(FinancialEntryStatus.CONFIRMED);
        model.setUserIdEdit(1L);
        return FinancialEntryResponseRecord.fromEntity(model);
    }

    @Test
    @DisplayName("Deve delegar chamada de criação para CreateFinancialEntryUseCase")
    void shouldDelegateToCreateUseCase() {
        // given
        FinancialEntryCreateRecord createRecord = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("150.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );
        FinancialEntryResponseRecord expectedResponse = createDummyResponse(10L);
        when(createFinancialEntryUseCase.execute(createRecord)).thenReturn(expectedResponse);

        // when
        FinancialEntryResponseRecord response = service.create(createRecord);

        // then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(10L);
        verify(createFinancialEntryUseCase).execute(createRecord);
    }

    @Test
    @DisplayName("Deve delegar chamada de atualização para UpdateFinancialEntryUseCase")
    void shouldDelegateToUpdateUseCase() {
        // given
        Long id = 10L;
        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.DEBIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("200.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );
        FinancialEntryResponseRecord expectedResponse = createDummyResponse(id);
        when(updateFinancialEntryUseCase.execute(id, updateRecord)).thenReturn(expectedResponse);

        // when
        FinancialEntryResponseRecord response = service.update(id, updateRecord);

        // then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(id);
        verify(updateFinancialEntryUseCase).execute(id, updateRecord);
    }

    @Test
    @DisplayName("Deve delegar cancelamento sem userIdEdit para CancelFinancialEntryUseCase com null")
    void shouldDelegateToCancelUseCaseWithoutUserIdEdit() {
        // given
        Long id = 10L;
        FinancialEntryResponseRecord expectedResponse = createDummyResponse(id);
        when(cancelFinancialEntryUseCase.execute(id, null)).thenReturn(expectedResponse);

        // when
        FinancialEntryResponseRecord response = service.cancel(id);

        // then
        assertThat(response).isNotNull();
        verify(cancelFinancialEntryUseCase).execute(id, null);
    }

    @Test
    @DisplayName("Deve delegar cancelamento com userIdEdit para CancelFinancialEntryUseCase")
    void shouldDelegateToCancelUseCaseWithUserIdEdit() {
        // given
        Long id = 10L;
        Long userId = 99L;
        FinancialEntryResponseRecord expectedResponse = createDummyResponse(id);
        when(cancelFinancialEntryUseCase.execute(id, userId)).thenReturn(expectedResponse);

        // when
        FinancialEntryResponseRecord response = service.cancel(id, userId);

        // then
        assertThat(response).isNotNull();
        verify(cancelFinancialEntryUseCase).execute(id, userId);
    }

    @Test
    @DisplayName("Deve delegar busca por ID para FindFinancialEntryByIdUseCase")
    void shouldDelegateToFindByIdUseCase() {
        // given
        Long id = 10L;
        FinancialEntryResponseRecord expectedResponse = createDummyResponse(id);
        when(findFinancialEntryByIdUseCase.execute(id)).thenReturn(expectedResponse);

        // when
        FinancialEntryResponseRecord response = service.findById(id);

        // then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(id);
        verify(findFinancialEntryByIdUseCase).execute(id);
    }

    @Test
    @DisplayName("Deve delegar busca paginada com filtro para FindAllFinancialEntriesUseCase")
    void shouldDelegateToFindAllUseCase() {
        // given
        FinancialEntryFilterRecord filter = new FinancialEntryFilterRecord(
                null, null, null, null, null, null, null, null, null, null, null, null, null
        );
        Pageable pageable = PageRequest.of(0, 10);
        Page<FinancialEntryResponseRecord> expectedPage = new PageImpl<>(List.of(createDummyResponse(1L)));
        when(findAllFinancialEntriesUseCase.execute(filter, pageable)).thenReturn(expectedPage);

        // when
        Page<FinancialEntryResponseRecord> response = service.findAll(filter, pageable);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        verify(findAllFinancialEntriesUseCase).execute(filter, pageable);
    }
}
