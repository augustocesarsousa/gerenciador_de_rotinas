package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.services;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.usecases.*;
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
@DisplayName("Testes Unitários - PaymentMethodService (Facade)")
class PaymentMethodServiceTest {

    @Mock
    private CreatePaymentMethodUseCase createUseCase;
    @Mock
    private UpdatePaymentMethodUseCase updateUseCase;
    @Mock
    private DeletePaymentMethodUseCase deleteUseCase;
    @Mock
    private TogglePaymentMethodStatusUseCase toggleStatusUseCase;
    @Mock
    private FindPaymentMethodByIdUseCase findByIdUseCase;
    @Mock
    private FindAllPaymentMethodsUseCase findAllUseCase;

    @InjectMocks
    private PaymentMethodService service;

    private PaymentMethodResponseRecord dummyResponse(Long id) {
        return new PaymentMethodResponseRecord(id, "Pix", EntityStatus.ACTIVE, Instant.now(), Instant.now(), 1L);
    }

    @Test
    @DisplayName("Deve delegar criação para CreatePaymentMethodUseCase")
    void shouldDelegateToCreateUseCase() {
        PaymentMethodCreateRecord createRecord = new PaymentMethodCreateRecord("Pix", 1L);
        when(createUseCase.execute(createRecord)).thenReturn(dummyResponse(1L));

        PaymentMethodResponseRecord response = service.create(createRecord);

        assertThat(response).isNotNull();
        verify(createUseCase).execute(createRecord);
    }

    @Test
    @DisplayName("Deve delegar atualização para UpdatePaymentMethodUseCase")
    void shouldDelegateToUpdateUseCase() {
        PaymentMethodUpdateRecord updateRecord = new PaymentMethodUpdateRecord("Cartão", EntityStatus.ACTIVE, 1L);
        when(updateUseCase.execute(1L, updateRecord)).thenReturn(dummyResponse(1L));

        PaymentMethodResponseRecord response = service.update(1L, updateRecord);

        assertThat(response).isNotNull();
        verify(updateUseCase).execute(1L, updateRecord);
    }

    @Test
    @DisplayName("Deve delegar exclusão para DeletePaymentMethodUseCase")
    void shouldDelegateToDeleteUseCase() {
        service.delete(1L);
        verify(deleteUseCase).execute(1L);
    }

    @Test
    @DisplayName("Deve delegar alteração de status para TogglePaymentMethodStatusUseCase")
    void shouldDelegateToToggleStatusUseCase() {
        when(toggleStatusUseCase.execute(1L, 99L)).thenReturn(dummyResponse(1L));

        PaymentMethodResponseRecord response = service.toggleStatus(1L, 99L);

        assertThat(response).isNotNull();
        verify(toggleStatusUseCase).execute(1L, 99L);
    }

    @Test
    @DisplayName("Deve delegar busca por ID para FindPaymentMethodByIdUseCase")
    void shouldDelegateToFindByIdUseCase() {
        when(findByIdUseCase.execute(1L)).thenReturn(dummyResponse(1L));

        PaymentMethodResponseRecord response = service.findById(1L);

        assertThat(response).isNotNull();
        verify(findByIdUseCase).execute(1L);
    }

    @Test
    @DisplayName("Deve delegar busca paginada para FindAllPaymentMethodsUseCase")
    void shouldDelegateToFindAllUseCase() {
        Pageable pageable = PageRequest.of(0, 10);
        when(findAllUseCase.execute(pageable)).thenReturn(new PageImpl<>(List.of(dummyResponse(1L))));

        Page<PaymentMethodResponseRecord> response = service.findAll(pageable);

        assertThat(response).isNotEmpty();
        verify(findAllUseCase).execute(pageable);
    }

    @Test
    @DisplayName("Deve delegar busca de ativos para FindAllPaymentMethodsUseCase.executeActive")
    void shouldDelegateToFindAllActiveUseCase() {
        when(findAllUseCase.executeActive()).thenReturn(List.of(dummyResponse(1L)));

        List<PaymentMethodResponseRecord> response = service.findAllActive();

        assertThat(response).hasSize(1);
        verify(findAllUseCase).executeActive();
    }
}
