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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class CancelFinancialEntryUseCase {
    private final FinancialEntryRepository financialEntryRepository;
    private final BankAccountRepository bankAccountRepository;

    @Transactional
    public FinancialEntryResponseRecord execute(Long id, Long userIdEdit) {
        log.info("Iniciando cancelamento do lançamento financeiro ID: {}", id);

        FinancialEntryModel entity = financialEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lançamento financeiro não encontrado com o ID: " + id));

        if (entity.getStatus() == FinancialEntryStatus.CANCELLED) {
            throw new BusinessValidationException("Este lançamento financeiro já se encontra cancelado.");
        }

        BankAccountModel bankAccount = entity.getBankAccount();
        BigDecimal balance = bankAccount.getCurrentBalance() != null
                ? bankAccount.getCurrentBalance()
                : BigDecimal.ZERO;

        if (entity.getOperationType() == OperationType.CREDIT) {
            balance = balance.subtract(entity.getAmount());
        } else {
            balance = balance.add(entity.getAmount());
        }

        bankAccount.setCurrentBalance(balance);
        bankAccountRepository.save(bankAccount);

        entity.setStatus(FinancialEntryStatus.CANCELLED);
        if (userIdEdit != null) {
            entity.setUserIdEdit(userIdEdit);
        }

        FinancialEntryModel cancelled = financialEntryRepository.save(entity);
        log.info("Lançamento financeiro ID {} cancelado com sucesso. Saldo recalculado da conta: {}",
                id, bankAccount.getCurrentBalance());

        return FinancialEntryResponseRecord.fromEntity(cancelled);
    }
}
