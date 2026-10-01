package com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.models.BankAccountModel;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.repositories.BankAccountRepository;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories.EntryReasonRepository;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.repositories.EntryTypeRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.FinancialEntryStatus;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.OperationType;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.repositories.PaymentMethodRepository;
import com.acsousa.gerenciador_de_rotinas.domain.person.models.PersonModel;
import com.acsousa.gerenciador_de_rotinas.domain.person.repositories.PersonRepository;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import com.acsousa.gerenciador_de_rotinas.domain.project.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateFinancialEntryUseCase {
    private final FinancialEntryRepository financialEntryRepository;
    private final BankAccountRepository bankAccountRepository;
    private final PersonRepository personRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final EntryTypeRepository entryTypeRepository;
    private final EntryReasonRepository entryReasonRepository;
    private final ProjectRepository projectRepository;

    @Transactional
    public FinancialEntryResponseRecord execute(Long id, FinancialEntryUpdateRecord updateRecord) {
        log.info("Iniciando atualização do lançamento financeiro ID: {}", id);

        FinancialEntryModel entity = financialEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lançamento financeiro não encontrado com o ID: " + id));

        if (entity.getStatus() == FinancialEntryStatus.CANCELLED) {
            throw new BusinessValidationException("Lançamentos cancelados não podem ser editados.");
        }

        if (updateRecord.amount() == null || updateRecord.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("O valor do lançamento deve ser estritamente maior que zero.");
        }

        PersonModel person = personRepository.findById(updateRecord.personId())
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada com o ID: " + updateRecord.personId()));
        if (person.getStatus() == EntityStatus.INACTIVE) {
            throw new BusinessValidationException("Não é possível vincular uma pessoa inativa ao lançamento.");
        }

        PaymentMethodModel paymentMethod = paymentMethodRepository.findById(updateRecord.paymentMethodId())
                .orElseThrow(() -> new ResourceNotFoundException("Forma de pagamento não encontrada com o ID: " + updateRecord.paymentMethodId()));
        if (paymentMethod.getStatus() == EntityStatus.INACTIVE) {
            throw new BusinessValidationException("A forma de pagamento informada está inativa.");
        }

        EntryTypeModel entryType = entryTypeRepository.findById(updateRecord.entryTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de lançamento não encontrado com o ID: " + updateRecord.entryTypeId()));
        if (entryType.getStatus() == EntityStatus.INACTIVE) {
            throw new BusinessValidationException("O tipo de lançamento informado está inativo.");
        }

        EntryReasonModel entryReason = entryReasonRepository.findById(updateRecord.entryReasonId())
                .orElseThrow(() -> new ResourceNotFoundException("Motivo de lançamento não encontrado com o ID: " + updateRecord.entryReasonId()));
        if (entryReason.getStatus() == EntityStatus.INACTIVE) {
            throw new BusinessValidationException("O motivo de lançamento informado está inativo.");
        }

        ProjectModel project = null;
        if (updateRecord.projectId() != null) {
            project = projectRepository.findById(updateRecord.projectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Projeto ou convênio não encontrado com o ID: " + updateRecord.projectId()));
            if (project.getStatus() == EntityStatus.INACTIVE) {
                throw new BusinessValidationException("O projeto informado está inativo.");
            }
        }

        BankAccountModel oldBankAccount = entity.getBankAccount();
        OperationType oldOperation = entity.getOperationType();
        BigDecimal oldAmount = entity.getAmount();

        BankAccountModel newBankAccount;

        if (oldBankAccount.getId().equals(updateRecord.bankAccountId())) {
            newBankAccount = oldBankAccount;

            BigDecimal balance = newBankAccount.getCurrentBalance() != null
                    ? newBankAccount.getCurrentBalance()
                    : BigDecimal.ZERO;

            // Reverte efeito antigo
            if (oldOperation == OperationType.CREDIT) {
                balance = balance.subtract(oldAmount);
            } else {
                balance = balance.add(oldAmount);
            }

            // Aplica novo efeito
            if (updateRecord.operationType() == OperationType.CREDIT) {
                balance = balance.add(updateRecord.amount());
            } else {
                balance = balance.subtract(updateRecord.amount());
            }

            newBankAccount.setCurrentBalance(balance);
            bankAccountRepository.save(newBankAccount);
        } else {
            newBankAccount = bankAccountRepository.findById(updateRecord.bankAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Conta bancária não encontrada com o ID: " + updateRecord.bankAccountId()));
            if (newBankAccount.getStatus() == EntityStatus.INACTIVE) {
                throw new BusinessValidationException("Não é possível realizar lançamentos em uma conta bancária inativa.");
            }

            // Reverte efeito na conta antiga
            BigDecimal oldBalance = oldBankAccount.getCurrentBalance() != null
                    ? oldBankAccount.getCurrentBalance()
                    : BigDecimal.ZERO;
            if (oldOperation == OperationType.CREDIT) {
                oldBalance = oldBalance.subtract(oldAmount);
            } else {
                oldBalance = oldBalance.add(oldAmount);
            }
            oldBankAccount.setCurrentBalance(oldBalance);
            bankAccountRepository.save(oldBankAccount);

            // Aplica novo efeito na nova conta
            BigDecimal newBalance = newBankAccount.getCurrentBalance() != null
                    ? newBankAccount.getCurrentBalance()
                    : BigDecimal.ZERO;
            if (updateRecord.operationType() == OperationType.CREDIT) {
                newBalance = newBalance.add(updateRecord.amount());
            } else {
                newBalance = newBalance.subtract(updateRecord.amount());
            }
            newBankAccount.setCurrentBalance(newBalance);
            bankAccountRepository.save(newBankAccount);
        }

        updateRecord.updateEntity(
                entity,
                newBankAccount,
                person,
                paymentMethod,
                entryType,
                entryReason,
                project
        );

        FinancialEntryModel updated = financialEntryRepository.save(entity);
        log.info("Lançamento financeiro ID {} atualizado com sucesso.", updated.getId());

        return FinancialEntryResponseRecord.fromEntity(updated);
    }
}
