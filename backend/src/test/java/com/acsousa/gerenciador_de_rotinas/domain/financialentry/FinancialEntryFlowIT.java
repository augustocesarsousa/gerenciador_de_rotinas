package com.acsousa.gerenciador_de_rotinas.domain.financialentry;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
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
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.services.FinancialEntryService;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.repositories.PaymentMethodRepository;
import com.acsousa.gerenciador_de_rotinas.domain.person.models.PersonModel;
import com.acsousa.gerenciador_de_rotinas.domain.person.models.PersonType;
import com.acsousa.gerenciador_de_rotinas.domain.person.repositories.PersonRepository;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import com.acsousa.gerenciador_de_rotinas.domain.project.repositories.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
@DisplayName("Testes de Integração - Fluxo Completo de Lançamentos Financeiros e Auditoria")
class FinancialEntryFlowIT {

    @Autowired
    private FinancialEntryService financialEntryService;

    @Autowired
    private FinancialEntryRepository financialEntryRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private BankRepository bankRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @Autowired
    private EntryTypeRepository entryTypeRepository;

    @Autowired
    private EntryReasonRepository entryReasonRepository;

    @Autowired
    private ProjectRepository projectRepository;

    private BankAccountModel account;
    private PersonModel person;
    private PaymentMethodModel paymentMethod;
    private EntryTypeModel entryType;
    private EntryReasonModel entryReason;
    private ProjectModel project;

    @BeforeEach
    void setUp() {
        BankModel bank = bankRepository.findAll().stream().findFirst().orElseGet(() -> {
            BankModel b = new BankModel(null, "999", "99999999", "Banco Teste", "BT", EntityStatus.ACTIVE, Instant.now(), Instant.now(), 1L);
            return bankRepository.save(b);
        });

        account = new BankAccountModel();
        account.setBank(bank);
        account.setAccountType(BankAccountType.CHECKING);
        account.setDescription("Conta Fluxo IT");
        account.setAgencyNumber("1010");
        account.setAgencyDigit("1");
        account.setAccountNumber("202020");
        account.setAccountDigit("2");
        account.setInitialBalance(new BigDecimal("1000.00"));
        account.setInitialBalanceDate(LocalDate.now());
        account.setCurrentBalance(new BigDecimal("1000.00"));
        account.setStatus(EntityStatus.ACTIVE);
        account.setUserIdEdit(1L);
        account = bankAccountRepository.save(account);

        person = personRepository.findAll().stream().findFirst().orElseGet(() -> {
            PersonModel p = new PersonModel();
            p.setName("Pessoa IT");
            p.setType(PersonType.PHYSICAL);
            p.setStatus(EntityStatus.ACTIVE);
            p.setUserIdEdit(1L);
            return personRepository.save(p);
        });

        PaymentMethodModel pm = new PaymentMethodModel();
        pm.setDescription("Pix IT " + System.currentTimeMillis());
        pm.setStatus(EntityStatus.ACTIVE);
        pm.setUserIdEdit(1L);
        paymentMethod = paymentMethodRepository.save(pm);

        EntryTypeModel et = new EntryTypeModel();
        et.setDescription("Tipo IT " + System.currentTimeMillis());
        et.setStatus(EntityStatus.ACTIVE);
        et.setUserIdEdit(1L);
        entryType = entryTypeRepository.save(et);

        EntryReasonModel er = new EntryReasonModel();
        er.setDescription("Motivo IT " + System.currentTimeMillis());
        er.setStatus(EntityStatus.ACTIVE);
        er.setUserIdEdit(1L);
        entryReason = entryReasonRepository.save(er);

        ProjectModel prj = new ProjectModel();
        prj.setDescription("Projeto IT " + System.currentTimeMillis());
        prj.setStatus(EntityStatus.ACTIVE);
        prj.setUserIdEdit(1L);
        project = projectRepository.save(prj);
    }

    @Test
    @DisplayName("Deve executar fluxo completo de lançamentos (Crédito e Débito) e persistir saldo real correto no banco")
    void shouldExecuteFullFlowCreditAndDebitUpdatingRealBalanceInDatabase() {
        // given: Saldo inicial da conta no banco é R$ 1000.00
        BigDecimal initialBalance = bankAccountRepository.findById(account.getId()).orElseThrow().getCurrentBalance();
        assertThat(initialBalance).isEqualByComparingTo("1000.00");

        // when 1: Lançamento de CRÉDITO de R$ 500.00
        FinancialEntryCreateRecord creditRecord = new FinancialEntryCreateRecord(
                OperationType.CREDIT,
                account.getId(),
                person.getId(),
                paymentMethod.getId(),
                entryType.getId(),
                entryReason.getId(),
                project.getId(),
                new BigDecimal("500.00"),
                LocalDate.now(),
                LocalDate.now(),
                "CR-001",
                "Entrada de recursos",
                1L
        );
        FinancialEntryResponseRecord creditResponse = financialEntryService.create(creditRecord);

        // then 1: Saldo no banco deve ser 1500.00
        assertThat(creditResponse).isNotNull();
        BankAccountModel accountAfterCredit = bankAccountRepository.findById(account.getId()).orElseThrow();
        assertThat(accountAfterCredit.getCurrentBalance()).isEqualByComparingTo("1500.00");

        // when 2: Lançamento de DÉBITO de R$ 300.00
        FinancialEntryCreateRecord debitRecord = new FinancialEntryCreateRecord(
                OperationType.DEBIT,
                account.getId(),
                person.getId(),
                paymentMethod.getId(),
                entryType.getId(),
                entryReason.getId(),
                project.getId(),
                new BigDecimal("300.00"),
                LocalDate.now(),
                LocalDate.now(),
                "DB-001",
                "Saída operacional",
                1L
        );
        FinancialEntryResponseRecord debitResponse = financialEntryService.create(debitRecord);

        // then 2: Saldo final no banco deve ser 1200.00
        assertThat(debitResponse).isNotNull();
        BankAccountModel accountAfterDebit = bankAccountRepository.findById(account.getId()).orElseThrow();
        assertThat(accountAfterDebit.getCurrentBalance()).isEqualByComparingTo("1200.00");
    }

    @Test
    @DisplayName("Deve validar o preenchimento automático de campos de auditoria (createdAt, updatedAt e userIdEdit)")
    void shouldPopulateAuditFieldsAutomaticallyUponPersistence() {
        // given
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                OperationType.CREDIT,
                account.getId(),
                person.getId(),
                paymentMethod.getId(),
                entryType.getId(),
                entryReason.getId(),
                project.getId(),
                new BigDecimal("100.00"),
                LocalDate.now(),
                LocalDate.now(),
                "DOC-AUDIT",
                "Auditoria test",
                77L
        );

        // when
        FinancialEntryResponseRecord response = financialEntryService.create(record);

        // then: consulta direta à entidade persistida para verificação JPA Auditing
        FinancialEntryModel persistedEntity = financialEntryRepository.findById(response.id()).orElseThrow();
        assertThat(persistedEntity.getCreatedAt()).isNotNull();
        assertThat(persistedEntity.getUpdatedAt()).isNotNull();
        assertThat(persistedEntity.getUserIdEdit()).isEqualTo(77L);
        assertThat(persistedEntity.getStatus()).isEqualTo(FinancialEntryStatus.CONFIRMED);
    }

    @Test
    @DisplayName("Deve cancelar lançamento e reverter o saldo da conta no banco de dados")
    void shouldCancelEntryAndRevertBalanceInDatabase() {
        // given: lançamento de crédito de 400.00 (saldo vai para 1400.00)
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                OperationType.CREDIT,
                account.getId(),
                person.getId(),
                paymentMethod.getId(),
                entryType.getId(),
                entryReason.getId(),
                null,
                new BigDecimal("400.00"),
                LocalDate.now(),
                LocalDate.now(),
                "CR-CANC",
                "Para cancelar",
                1L
        );
        FinancialEntryResponseRecord created = financialEntryService.create(record);
        assertThat(bankAccountRepository.findById(account.getId()).orElseThrow().getCurrentBalance())
                .isEqualByComparingTo("1400.00");

        // when: cancelamento
        FinancialEntryResponseRecord cancelled = financialEntryService.cancel(created.id(), 88L);

        // then: saldo deve voltar para 1000.00 e status CANCELLED
        assertThat(cancelled.status()).isEqualTo(FinancialEntryStatus.CANCELLED);
        BankAccountModel accountAfterCancel = bankAccountRepository.findById(account.getId()).orElseThrow();
        assertThat(accountAfterCancel.getCurrentBalance()).isEqualByComparingTo("1000.00");
    }
}
