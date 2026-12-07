package com.acsousa.gerenciador_de_rotinas.domain.financialentry;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.domain.bank.models.BankModel;
import com.acsousa.gerenciador_de_rotinas.domain.bank.repositories.BankRepository;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.enums.BankAccountType;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.models.BankAccountModel;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.repositories.BankAccountRepository;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories.EntryReasonRepository;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.repositories.EntryTypeRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.FinancialEntryStatus;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.OperationType;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.repositories.PaymentMethodRepository;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.services.PaymentMethodService;
import com.acsousa.gerenciador_de_rotinas.domain.person.models.PersonModel;
import com.acsousa.gerenciador_de_rotinas.domain.person.models.PersonType;
import com.acsousa.gerenciador_de_rotinas.domain.person.repositories.PersonRepository;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import com.acsousa.gerenciador_de_rotinas.domain.project.repositories.ProjectRepository;
import com.acsousa.gerenciador_de_rotinas.domain.project.services.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@SpringBootTest
@DisplayName("Testes de Integração - Integridade Referencial das Entidades de Apoio")
class SupportEntitiesReferentialIntegrityIT {

    @Autowired
    private PaymentMethodService paymentMethodService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private FinancialEntryRepository financialEntryRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private BankRepository bankRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private EntryTypeRepository entryTypeRepository;

    @Autowired
    private EntryReasonRepository entryReasonRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private Long paymentMethodId;
    private Long projectId;

    @BeforeEach
    void setUp() {
        transactionTemplate.execute(status -> {
            BankModel bank = bankRepository.findAll().stream().findFirst().orElseGet(() -> {
                BankModel b = new BankModel(null, "997", "99777777", "Banco Ref Integrity", "BRI", EntityStatus.ACTIVE, Instant.now(), Instant.now(), 1L);
                return bankRepository.save(b);
            });

            BankAccountModel account = new BankAccountModel();
            account.setBank(bank);
            account.setAccountType(BankAccountType.CHECKING);
            account.setDescription("Conta Integridade");
            account.setAgencyNumber("4444");
            account.setAgencyDigit("0");
            account.setAccountNumber("55555");
            account.setAccountDigit("6");
            account.setInitialBalance(new BigDecimal("1000.00"));
            account.setInitialBalanceDate(LocalDate.now());
            account.setCurrentBalance(new BigDecimal("1000.00"));
            account.setStatus(EntityStatus.ACTIVE);
            account.setUserIdEdit(1L);
            account = bankAccountRepository.save(account);

            PersonModel person = personRepository.findAll().stream().findFirst().orElseGet(() -> {
                PersonModel p = new PersonModel();
                p.setName("Pessoa Ref");
                p.setType(PersonType.PHYSICAL);
                p.setStatus(EntityStatus.ACTIVE);
                p.setUserIdEdit(1L);
                return personRepository.save(p);
            });

            PaymentMethodModel pm = new PaymentMethodModel();
            pm.setDescription("Boleto Integridade " + System.currentTimeMillis());
            pm.setStatus(EntityStatus.ACTIVE);
            pm.setUserIdEdit(1L);
            pm = paymentMethodRepository.save(pm);
            paymentMethodId = pm.getId();

            EntryTypeModel et = new EntryTypeModel();
            et.setDescription("Tipo Integridade " + System.currentTimeMillis());
            et.setStatus(EntityStatus.ACTIVE);
            et.setUserIdEdit(1L);
            et = entryTypeRepository.save(et);

            EntryReasonModel er = new EntryReasonModel();
            er.setDescription("Motivo Integridade " + System.currentTimeMillis());
            er.setStatus(EntityStatus.ACTIVE);
            er.setUserIdEdit(1L);
            er = entryReasonRepository.save(er);

            ProjectModel prj = new ProjectModel();
            prj.setDescription("Projeto Integridade " + System.currentTimeMillis());
            prj.setStatus(EntityStatus.ACTIVE);
            prj.setUserIdEdit(1L);
            prj = projectRepository.save(prj);
            projectId = prj.getId();

            FinancialEntryModel entry = new FinancialEntryModel();
            entry.setOperationType(OperationType.CREDIT);
            entry.setBankAccount(account);
            entry.setPerson(person);
            entry.setPaymentMethod(pm);
            entry.setEntryType(et);
            entry.setEntryReason(er);
            entry.setProject(prj);
            entry.setAmount(new BigDecimal("350.00"));
            entry.setPaymentDate(LocalDate.now());
            entry.setCompetenceDate(LocalDate.now());
            entry.setStatus(FinancialEntryStatus.CONFIRMED);
            entry.setUserIdEdit(1L);
            financialEntryRepository.save(entry);

            return null;
        });
    }

    @Test
    @DisplayName("Deve bloquear exclusão de PaymentMethod via Service quando houver lançamentos vinculados (BusinessValidationException)")
    void shouldBlockPaymentMethodDeletionViaServiceWhenEntriesLinked() {
        assertThatThrownBy(() -> paymentMethodService.delete(paymentMethodId))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("lançamentos financeiros vinculados");
    }

    @Test
    @DisplayName("Deve rejeitar exclusão de PaymentMethod via Repository por violação de Foreign Key no banco (DataIntegrityViolationException)")
    void shouldRejectPaymentMethodDeletionViaRepositoryDueToDatabaseForeignKeyConstraint() {
        assertThatThrownBy(() -> {
            transactionTemplate.execute(status -> {
                paymentMethodRepository.deleteById(paymentMethodId);
                paymentMethodRepository.flush();
                return null;
            });
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Deve bloquear exclusão de Project via Service quando houver lançamentos vinculados (BusinessValidationException)")
    void shouldBlockProjectDeletionViaServiceWhenEntriesLinked() {
        assertThatThrownBy(() -> projectService.delete(projectId))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("lançamentos financeiros vinculados");
    }

    @Test
    @DisplayName("Deve rejeitar exclusão de Project via Repository por violação de integridade referencial no banco")
    void shouldRejectProjectDeletionViaRepositoryDueToDatabaseForeignKeyConstraint() {
        assertThatThrownBy(() -> {
            transactionTemplate.execute(status -> {
                projectRepository.deleteById(projectId);
                projectRepository.flush();
                return null;
            });
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}
