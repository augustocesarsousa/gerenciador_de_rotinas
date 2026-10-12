package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.repositories.PaymentMethodRepository;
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
@DisplayName("Testes Unitários de Regras de Negócio - PaymentMethod UseCases")
class PaymentMethodUseCasesTest {

    @Mock
    private PaymentMethodRepository paymentMethodRepository;
    @Mock
    private FinancialEntryRepository financialEntryRepository;

    private CreatePaymentMethodUseCase createUseCase;
    private UpdatePaymentMethodUseCase updateUseCase;
    private DeletePaymentMethodUseCase deleteUseCase;
    private TogglePaymentMethodStatusUseCase toggleStatusUseCase;

    private PaymentMethodModel entity;

    @BeforeEach
    void setUp() {
        createUseCase = new CreatePaymentMethodUseCase(paymentMethodRepository);
        updateUseCase = new UpdatePaymentMethodUseCase(paymentMethodRepository);
        deleteUseCase = new DeletePaymentMethodUseCase(paymentMethodRepository, financialEntryRepository);
        toggleStatusUseCase = new TogglePaymentMethodStatusUseCase(paymentMethodRepository, financialEntryRepository);

        entity = new PaymentMethodModel();
        entity.setId(1L);
        entity.setDescription("Pix");
        entity.setStatus(EntityStatus.ACTIVE);
        entity.setUserIdEdit(1L);
    }

    @Nested
    @DisplayName("Cenários de Unicidade de Descrição")
    class UniquenessTests {

        @Test
        @DisplayName("Deve falhar ao tentar cadastrar forma de pagamento com descrição duplicada")
        void shouldThrowAttributeAlreadyExistsExceptionWhenDescriptionAlreadyExistsOnCreate() {
            // given
            PaymentMethodCreateRecord record = new PaymentMethodCreateRecord("Pix", 1L);
            when(paymentMethodRepository.existsByDescriptionIgnoreCase("Pix")).thenReturn(true);

            // when / then
            assertThatThrownBy(() -> createUseCase.execute(record))
                    .isInstanceOf(AttributeAlreadyExistsException.class)
                    .hasMessageContaining("Já existe uma forma de pagamento");

            verify(paymentMethodRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve salvar com sucesso quando descrição for única")
        void shouldCreateSuccessfullyWhenDescriptionIsUnique() {
            // given
            PaymentMethodCreateRecord record = new PaymentMethodCreateRecord("Cartão", 1L);
            when(paymentMethodRepository.existsByDescriptionIgnoreCase("Cartão")).thenReturn(false);
            when(paymentMethodRepository.save(any(PaymentMethodModel.class))).thenAnswer(invocation -> {
                PaymentMethodModel m = invocation.getArgument(0);
                m.setId(10L);
                return m;
            });

            // when
            PaymentMethodResponseRecord response = createUseCase.execute(record);

            // then
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(10L);
            assertThat(response.description()).isEqualTo("Cartão");
            verify(paymentMethodRepository).save(any(PaymentMethodModel.class));
        }

        @Test
        @DisplayName("Deve falhar ao atualizar para descrição que já pertence a outro registro")
        void shouldThrowAttributeAlreadyExistsExceptionWhenUpdatingToExistingDescriptionOnAnotherId() {
            // given
            PaymentMethodUpdateRecord updateRecord = new PaymentMethodUpdateRecord("Boleto", EntityStatus.ACTIVE, 1L);
            when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(paymentMethodRepository.existsByDescriptionIgnoreCaseAndIdNot("Boleto", 1L)).thenReturn(true);

            // when / then
            assertThatThrownBy(() -> updateUseCase.execute(1L, updateRecord))
                    .isInstanceOf(AttributeAlreadyExistsException.class)
                    .hasMessageContaining("Já existe outra forma de pagamento");

            verify(paymentMethodRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Cenários de Bloqueio de Exclusão Física")
    class DeletionTests {

        @Test
        @DisplayName("Deve lançar BusinessValidationException ao tentar excluir registro com lançamentos vinculados")
        void shouldThrowBusinessValidationExceptionWhenLinkedFinancialEntriesExistOnDelete() {
            // given
            when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByPaymentMethodId(1L)).thenReturn(true);

            // when / then
            assertThatThrownBy(() -> deleteUseCase.execute(1L))
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("existem lançamentos financeiros vinculados");

            verify(paymentMethodRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Deve excluir fisicamente com sucesso quando não houver lançamentos vinculados")
        void shouldDeleteSuccessfullyWhenNoLinkedFinancialEntries() {
            // given
            when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByPaymentMethodId(1L)).thenReturn(false);

            // when
            deleteUseCase.execute(1L);

            // then
            verify(paymentMethodRepository).delete(entity);
        }

        @Test
        @DisplayName("Deve lançar ResourceNotFoundException ao tentar excluir ID inexistente")
        void shouldThrowResourceNotFoundExceptionWhenIdNotFoundOnDelete() {
            when(paymentMethodRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> deleteUseCase.execute(999L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Cenários de Inativação Lógica")
    class ToggleStatusTests {

        @Test
        @DisplayName("Deve inativar logicamente com sucesso registro ACTIVE sem lançamentos vinculados")
        void shouldDeactivateSuccessfullyWhenActiveAndNoLinkedEntries() {
            // given
            when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByPaymentMethodId(1L)).thenReturn(false);
            when(paymentMethodRepository.save(entity)).thenReturn(entity);

            // when
            PaymentMethodResponseRecord response = toggleStatusUseCase.execute(1L, 99L);

            // then
            assertThat(response).isNotNull();
            assertThat(entity.getStatus()).isEqualTo(EntityStatus.INACTIVE);
            assertThat(entity.getUserIdEdit()).isEqualTo(99L);
            verify(paymentMethodRepository).save(entity);
        }

        @Test
        @DisplayName("Deve falhar ao inativar registro ACTIVE com lançamentos vinculados")
        void shouldThrowBusinessValidationExceptionWhenDeactivatingWithLinkedEntries() {
            // given
            when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(financialEntryRepository.existsByPaymentMethodId(1L)).thenReturn(true);

            // when / then
            assertThatThrownBy(() -> toggleStatusUseCase.execute(1L, 99L))
                    .isInstanceOf(BusinessValidationException.class)
                    .hasMessageContaining("existem lançamentos financeiros vinculados");

            verify(paymentMethodRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve reativar para ACTIVE registro atualmente INACTIVE")
        void shouldReactivateSuccessfullyWhenCurrentlyInactive() {
            // given
            entity.setStatus(EntityStatus.INACTIVE);
            when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(paymentMethodRepository.save(entity)).thenReturn(entity);

            // when
            PaymentMethodResponseRecord response = toggleStatusUseCase.execute(1L, 99L);

            // then
            assertThat(response).isNotNull();
            assertThat(entity.getStatus()).isEqualTo(EntityStatus.ACTIVE);
            verify(paymentMethodRepository).save(entity);
            verify(financialEntryRepository, never()).existsByPaymentMethodId(any());
        }
    }
}
