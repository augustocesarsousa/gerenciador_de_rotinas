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
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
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
public class CreateFinancialEntryUseCase {
    private final FinancialEntryRepository financialEntryRepository;
    private final BankAccountRepository bankAccountRepository;
    private final PersonRepository personRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final EntryTypeRepository entryTypeRepository;
    private final EntryReasonRepository entryReasonRepository;
    private final ProjectRepository projectRepository;

    @Transactional
    public FinancialEntryResponseRecord execute(FinancialEntryCreateRecord createRecord) {
        log.info("Iniciando criação de lançamento financeiro: operação={}, valor={}",
                createRecord.operationType(), createRecord.amount());

        if (createRecord.amount() == null || createRecord.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("O valor do lançamento deve ser estritamente maior que zero.");
        }

        BankAccountModel bankAccount = bankAccountRepository.findById(createRecord.bankAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Conta bancária não encontrada com o ID: " + createRecord.bankAccountId()));
        if (bankAccount.getStatus() == EntityStatus.INACTIVE) {
            throw new BusinessValidationException("Não é possível realizar lançamentos em uma conta bancária inativa.");
        }

        PersonModel person = personRepository.findById(createRecord.personId())
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada com o ID: " + createRecord.personId()));
        if (person.getStatus() == EntityStatus.INACTIVE) {
            throw new BusinessValidationException("Não é possível vincular uma pessoa inativa ao lançamento.");
        }

        PaymentMethodModel paymentMethod = paymentMethodRepository.findById(createRecord.paymentMethodId())
                .orElseThrow(() -> new ResourceNotFoundException("Forma de pagamento não encontrada com o ID: " + createRecord.paymentMethodId()));
        if (paymentMethod.getStatus() == EntityStatus.INACTIVE) {
            throw new BusinessValidationException("A forma de pagamento informada está inativa.");
        }

        EntryTypeModel entryType = entryTypeRepository.findById(createRecord.entryTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de lançamento não encontrado com o ID: " + createRecord.entryTypeId()));
        if (entryType.getStatus() == EntityStatus.INACTIVE) {
            throw new BusinessValidationException("O tipo de lançamento informado está inativo.");
        }

        EntryReasonModel entryReason = entryReasonRepository.findById(createRecord.entryReasonId())
                .orElseThrow(() -> new ResourceNotFoundException("Motivo de lançamento não encontrado com o ID: " + createRecord.entryReasonId()));
        if (entryReason.getStatus() == EntityStatus.INACTIVE) {
            throw new BusinessValidationException("O motivo de lançamento informado está inativo.");
        }

        ProjectModel project = null;
        if (createRecord.projectId() != null) {
            project = projectRepository.findById(createRecord.projectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Projeto ou convênio não encontrado com o ID: " + createRecord.projectId()));
            if (project.getStatus() == EntityStatus.INACTIVE) {
                throw new BusinessValidationException("O projeto informado está inativo.");
            }
        }

        BigDecimal currentBalance = bankAccount.getCurrentBalance() != null
                ? bankAccount.getCurrentBalance()
                : BigDecimal.ZERO;

        if (createRecord.operationType() == OperationType.CREDIT) {
            bankAccount.setCurrentBalance(currentBalance.add(createRecord.amount()));
        } else {
            bankAccount.setCurrentBalance(currentBalance.subtract(createRecord.amount()));
        }
        bankAccountRepository.save(bankAccount);

        FinancialEntryModel entity = createRecord.toEntity(
                bankAccount,
                person,
                paymentMethod,
                entryType,
                entryReason,
                project
        );
        entity.setStatus(FinancialEntryStatus.CONFIRMED);

        FinancialEntryModel saved = financialEntryRepository.save(entity);
        log.info("Lançamento financeiro criado com sucesso. ID: {}, Novo saldo da conta: {}",
                saved.getId(), bankAccount.getCurrentBalance());

        return FinancialEntryResponseRecord.fromEntity(saved);
    }
}
