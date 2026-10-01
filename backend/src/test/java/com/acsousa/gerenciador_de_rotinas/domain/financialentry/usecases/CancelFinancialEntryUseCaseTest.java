package com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.models.BankAccountModel;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.repositories.BankAccountRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.FinancialEntryStatus;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.OperationType;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - CancelFinancialEntryUseCase")
class CancelFinancialEntryUseCaseTest {

    @Mock
    private FinancialEntryRepository financialEntryRepository;
    @Mock
    private BankAccountRepository bankAccountRepository;

    @InjectMocks
    private CancelFinancialEntryUseCase useCase;

    private BankAccountModel bankAccount;
    private FinancialEntryModel creditEntry;
    private FinancialEntryModel debitEntry;

    @BeforeEach
    void setUp() {
        bankAccount = new BankAccountModel();
        bankAccount.setId(1L);
        bankAccount.setDescription("Conta Bradesco");
        bankAccount.setCurrentBalance(new BigDecimal("1000.00"));

        creditEntry = new FinancialEntryModel();
        creditEntry.setId(1L);
        creditEntry.setOperationType(OperationType.CREDIT);
        creditEntry.setAmount(new BigDecimal("300.00"));
        creditEntry.setBankAccount(bankAccount);
        creditEntry.setStatus(FinancialEntryStatus.CONFIRMED);

        debitEntry = new FinancialEntryModel();
        debitEntry.setId(2L);
        debitEntry.setOperationType(OperationType.DEBIT);
        debitEntry.setAmount(new BigDecimal("150.00"));
        debitEntry.setBankAccount(bankAccount);
        debitEntry.setStatus(FinancialEntryStatus.CONFIRMED);
    }

    @Test
    @DisplayName("Deve cancelar lançamento de CRÉDITO e subtrair o valor do saldo da conta")
    void shouldCancelCreditEntryAndSubtractCurrentBalance() {
        // given: saldo atual 1000.00, estorno de crédito 300.00 -> novo saldo 700.00
        when(financialEntryRepository.findById(1L)).thenReturn(Optional.of(creditEntry));
        when(financialEntryRepository.save(any(FinancialEntryModel.class))).thenReturn(creditEntry);

        // when
        FinancialEntryResponseRecord response = useCase.execute(1L, 99L);

        // then
        assertThat(response).isNotNull();
        assertThat(creditEntry.getStatus()).isEqualTo(FinancialEntryStatus.CANCELLED);
        assertThat(creditEntry.getUserIdEdit()).isEqualTo(99L);
        assertThat(bankAccount.getCurrentBalance()).isEqualByComparingTo("700.00");
        verify(bankAccountRepository).save(bankAccount);
        verify(financialEntryRepository).save(creditEntry);
    }

    @Test
    @DisplayName("Deve cancelar lançamento de DÉBITO e somar o valor ao saldo da conta")
    void shouldCancelDebitEntryAndAddCurrentBalance() {
        // given: saldo atual 1000.00, estorno de débito 150.00 -> novo saldo 1150.00
        when(financialEntryRepository.findById(2L)).thenReturn(Optional.of(debitEntry));
        when(financialEntryRepository.save(any(FinancialEntryModel.class))).thenReturn(debitEntry);

        // when
        FinancialEntryResponseRecord response = useCase.execute(2L, 99L);

        // then
        assertThat(response).isNotNull();
        assertThat(debitEntry.getStatus()).isEqualTo(FinancialEntryStatus.CANCELLED);
        assertThat(bankAccount.getCurrentBalance()).isEqualByComparingTo("1150.00");
        verify(bankAccountRepository).save(bankAccount);
        verify(financialEntryRepository).save(debitEntry);
    }

    @Test
    @DisplayName("Deve lançar BusinessValidationException ao tentar cancelar lançamento já cancelado")
    void shouldThrowBusinessValidationExceptionWhenAlreadyCancelled() {
        creditEntry.setStatus(FinancialEntryStatus.CANCELLED);
        when(financialEntryRepository.findById(1L)).thenReturn(Optional.of(creditEntry));

        assertThatThrownBy(() -> useCase.execute(1L, 99L))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("já se encontra cancelado");

        verifyNoInteractions(bankAccountRepository);
        verify(financialEntryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando o lançamento não for encontrado")
    void shouldThrowResourceNotFoundExceptionWhenEntryNotFound() {
        when(financialEntryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(999L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Lançamento financeiro não encontrado");
    }
}
