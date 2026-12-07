package com.acsousa.gerenciador_de_rotinas.domain.bankaccount.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.models.BankAccountModel;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.records.AccountBalanceSummaryItem;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.records.BalanceSummaryResponse;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.repositories.BankAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class GetBalanceSummaryUseCase {
    private final BankAccountRepository bankAccountRepository;

    @Transactional(readOnly = true)
    public BalanceSummaryResponse execute(Long bankAccountId) {
        log.debug("Recuperando sumário de saldos para bankAccountId: {}", bankAccountId);
        BigDecimal totalBalance = bankAccountRepository.sumCurrentBalanceByStatus(EntityStatus.ACTIVE);
        List<AccountBalanceSummaryItem> accounts = bankAccountRepository.findSummaryByStatus(EntityStatus.ACTIVE);

        if (bankAccountId == null) {
            return new BalanceSummaryResponse(totalBalance, null, accounts);
        }

        BankAccountModel account = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("Conta bancária não encontrada com o ID: " + bankAccountId));

        if (account.getStatus() != EntityStatus.ACTIVE) {
            log.warn("Conta bancária com ID {} não está ativa. Status: {}", bankAccountId, account.getStatus());
            throw new BusinessValidationException("A conta bancária informada não está ativa.");
        }

        return new BalanceSummaryResponse(totalBalance, account.getCurrentBalance(), accounts);
    }
}

