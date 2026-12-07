package com.acsousa.gerenciador_de_rotinas.domain.bankaccount;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.bank.models.BankModel;
import com.acsousa.gerenciador_de_rotinas.domain.bank.repositories.BankRepository;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.enums.BankAccountType;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.models.BankAccountModel;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.repositories.BankAccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@SpringBootTest
@DisplayName("Testes de Integração - Controle de Concorrência Otimista (@Version)")
class BankAccountOptimisticLockingIT {

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private BankRepository bankRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    @DisplayName("Deve disparar ObjectOptimisticLockingFailureException ao simular atualizações concorrentes na mesma BankAccount")
    void shouldThrowObjectOptimisticLockingFailureExceptionWhenConcurrentUpdateOccurs() {
        // given: Conta persistida com version inicial (0)
        BankAccountModel savedAccount = transactionTemplate.execute(status -> {
            BankModel bank = bankRepository.findAll().stream().findFirst().orElseGet(() -> {
                BankModel b = new BankModel(null, "998", "99888888", "Banco Concorrência", "BC", EntityStatus.ACTIVE, Instant.now(), Instant.now(), 1L);
                return bankRepository.save(b);
            });

            BankAccountModel account = new BankAccountModel();
            account.setBank(bank);
            account.setAccountType(BankAccountType.CHECKING);
            account.setDescription("Conta Concorrência");
            account.setAgencyNumber("3333");
            account.setAgencyDigit("0");
            account.setAccountNumber("44444");
            account.setAccountDigit("5");
            account.setInitialBalance(new BigDecimal("1000.00"));
            account.setInitialBalanceDate(LocalDate.now());
            account.setCurrentBalance(new BigDecimal("1000.00"));
            account.setStatus(EntityStatus.ACTIVE);
            account.setUserIdEdit(1L);
            return bankAccountRepository.saveAndFlush(account);
        });

        Long accountId = savedAccount.getId();

        // given: Transação 1 lê a conta na versão inicial (version = 0)
        BankAccountModel accountForTx1 = transactionTemplate.execute(status ->
                bankAccountRepository.findById(accountId).orElseThrow()
        );
        assertThat(accountForTx1.getVersion()).isEqualTo(0L);

        // when: Transação 2 concorre, lê a conta, atualiza o saldo e confirma commit primeiro (version passa para 1)
        transactionTemplate.execute(status -> {
            BankAccountModel accountForTx2 = bankAccountRepository.findById(accountId).orElseThrow();
            accountForTx2.setCurrentBalance(new BigDecimal("1500.00"));
            return bankAccountRepository.saveAndFlush(accountForTx2);
        });

        // then: Transação 1 (que ainda tem version = 0 em memória) tenta salvar alteração e sofre conflito otimista
        assertThatThrownBy(() -> {
            transactionTemplate.execute(status -> {
                accountForTx1.setCurrentBalance(new BigDecimal("2000.00"));
                return bankAccountRepository.saveAndFlush(accountForTx1);
            });
        }).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }
}
