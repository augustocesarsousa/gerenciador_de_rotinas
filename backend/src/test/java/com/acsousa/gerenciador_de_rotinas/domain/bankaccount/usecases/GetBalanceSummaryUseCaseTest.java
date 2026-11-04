package com.acsousa.gerenciador_de_rotinas.domain.bankaccount.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.bank.models.BankModel;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.models.BankAccountModel;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.records.AccountBalanceSummaryItem;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.records.BalanceSummaryResponse;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.repositories.BankAccountRepository;
import com.acsousa.gerenciador_de_rotinas.factories.BankAccountFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - GetBalanceSummaryUseCase")
class GetBalanceSummaryUseCaseTest {

    @Mock
    private BankAccountRepository bankAccountRepository;

    @InjectMocks
    private GetBalanceSummaryUseCase getBalanceSummaryUseCase;

    private BankAccountModel activeAccount;
    private List<AccountBalanceSummaryItem> summaryItems;

    @BeforeEach
    void setUp() {
        BankModel bank = new BankModel();
        bank.setId(1L);
        bank.setShortName("Bradesco");
        bank.setCode("237");
        activeAccount = BankAccountFactory.createBankAccountModel(bank);

        summaryItems = List.of(
                new AccountBalanceSummaryItem(1L, "Conta Principal - Bradesco", new BigDecimal("1500.00")),
                new AccountBalanceSummaryItem(2L, "Caixa Cantina", new BigDecimal("200.00"))
        );
    }

    @Test
    @DisplayName("Deve retornar totalBalance e selectedAccountBalance nulo quando bankAccountId for nulo")
    void shouldReturnTotalBalanceAndNullSelectedAccountWhenBankAccountIdIsNull() {
        // given
        when(bankAccountRepository.sumCurrentBalanceByStatus(EntityStatus.ACTIVE))
                .thenReturn(new BigDecimal("1700.00"));
        when(bankAccountRepository.findSummaryByStatus(EntityStatus.ACTIVE))
                .thenReturn(summaryItems);

        // when
        BalanceSummaryResponse response = getBalanceSummaryUseCase.execute(null);

        // then
        assertThat(response).isNotNull();
        assertThat(response.totalBalance()).isEqualByComparingTo("1700.00");
        assertThat(response.selectedAccountBalance()).isNull();
        assertThat(response.accounts()).hasSize(2);
        verify(bankAccountRepository, times(1)).sumCurrentBalanceByStatus(EntityStatus.ACTIVE);
        verify(bankAccountRepository, times(1)).findSummaryByStatus(EntityStatus.ACTIVE);
        verify(bankAccountRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("Deve retornar totalBalance e selectedAccountBalance quando bankAccountId for informado e estiver ativa")
    void shouldReturnTotalBalanceAndSelectedAccountBalanceWhenBankAccountIdIsActive() {
        // given
        when(bankAccountRepository.sumCurrentBalanceByStatus(EntityStatus.ACTIVE))
                .thenReturn(new BigDecimal("1700.00"));
        when(bankAccountRepository.findSummaryByStatus(EntityStatus.ACTIVE))
                .thenReturn(summaryItems);
        when(bankAccountRepository.findById(1L)).thenReturn(Optional.of(activeAccount));

        // when
        BalanceSummaryResponse response = getBalanceSummaryUseCase.execute(1L);

        // then
        assertThat(response).isNotNull();
        assertThat(response.totalBalance()).isEqualByComparingTo("1700.00");
        assertThat(response.selectedAccountBalance()).isEqualByComparingTo("1500.00");
        assertThat(response.accounts()).hasSize(2);
        verify(bankAccountRepository, times(1)).sumCurrentBalanceByStatus(EntityStatus.ACTIVE);
        verify(bankAccountRepository, times(1)).findSummaryByStatus(EntityStatus.ACTIVE);
        verify(bankAccountRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando bankAccountId não for encontrado")
    void shouldThrowResourceNotFoundExceptionWhenBankAccountIdDoesNotExist() {
        // given
        when(bankAccountRepository.sumCurrentBalanceByStatus(EntityStatus.ACTIVE))
                .thenReturn(new BigDecimal("1700.00"));
        when(bankAccountRepository.findSummaryByStatus(EntityStatus.ACTIVE))
                .thenReturn(summaryItems);
        when(bankAccountRepository.findById(999L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> getBalanceSummaryUseCase.execute(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");

        verify(bankAccountRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Deve lançar BusinessValidationException quando conta bancária estiver com status inativo")
    void shouldThrowBusinessValidationExceptionWhenBankAccountIsInactive() {
        // given
        activeAccount.setStatus(EntityStatus.INACTIVE);
        when(bankAccountRepository.sumCurrentBalanceByStatus(EntityStatus.ACTIVE))
                .thenReturn(new BigDecimal("1700.00"));
        when(bankAccountRepository.findSummaryByStatus(EntityStatus.ACTIVE))
                .thenReturn(summaryItems);
        when(bankAccountRepository.findById(1L)).thenReturn(Optional.of(activeAccount));

        // when & then
        assertThatThrownBy(() -> getBalanceSummaryUseCase.execute(1L))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("não está ativa");

        verify(bankAccountRepository, times(1)).findById(1L);
    }
}

