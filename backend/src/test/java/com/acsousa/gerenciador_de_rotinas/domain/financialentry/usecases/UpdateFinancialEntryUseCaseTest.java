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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - UpdateFinancialEntryUseCase")
class UpdateFinancialEntryUseCaseTest {

    @Mock
    private FinancialEntryRepository financialEntryRepository;
    @Mock
    private BankAccountRepository bankAccountRepository;
    @Mock
    private PersonRepository personRepository;
    @Mock
    private PaymentMethodRepository paymentMethodRepository;
    @Mock
    private EntryTypeRepository entryTypeRepository;
    @Mock
    private EntryReasonRepository entryReasonRepository;
    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private UpdateFinancialEntryUseCase useCase;

    private BankAccountModel account1;
    private BankAccountModel account2;
    private PersonModel person;
    private PaymentMethodModel paymentMethod;
    private EntryTypeModel entryType;
    private EntryReasonModel entryReason;
    private ProjectModel project;
    private FinancialEntryModel existingEntry;

    @BeforeEach
    void setUp() {
        account1 = new BankAccountModel();
        account1.setId(1L);
        account1.setDescription("Conta Bradesco");
        account1.setCurrentBalance(new BigDecimal("1000.00"));
        account1.setStatus(EntityStatus.ACTIVE);

        account2 = new BankAccountModel();
        account2.setId(2L);
        account2.setDescription("Conta Itaú");
        account2.setCurrentBalance(new BigDecimal("500.00"));
        account2.setStatus(EntityStatus.ACTIVE);

        person = new PersonModel();
        person.setId(1L);
        person.setName("Maria Santos");
        person.setStatus(EntityStatus.ACTIVE);

        paymentMethod = new PaymentMethodModel();
        paymentMethod.setId(1L);
        paymentMethod.setDescription("Boleto");
        paymentMethod.setStatus(EntityStatus.ACTIVE);

        entryType = new EntryTypeModel();
        entryType.setId(1L);
        entryType.setDescription("Despesa Operacional");
        entryType.setStatus(EntityStatus.ACTIVE);

        entryReason = new EntryReasonModel();
        entryReason.setId(1L);
        entryReason.setDescription("Material de Limpeza");
        entryReason.setStatus(EntityStatus.ACTIVE);

        project = new ProjectModel();
        project.setId(1L);
        project.setDescription("Projeto Acolher");
        project.setStatus(EntityStatus.ACTIVE);

        existingEntry = new FinancialEntryModel();
        existingEntry.setId(100L);
        existingEntry.setOperationType(OperationType.CREDIT);
        existingEntry.setBankAccount(account1);
        existingEntry.setPerson(person);
        existingEntry.setPaymentMethod(paymentMethod);
        existingEntry.setEntryType(entryType);
        existingEntry.setEntryReason(entryReason);
        existingEntry.setProject(project);
        existingEntry.setAmount(new BigDecimal("200.00"));
        existingEntry.setPaymentDate(LocalDate.of(2026, 3, 1));
        existingEntry.setCompetenceDate(LocalDate.of(2026, 3, 1));
        existingEntry.setStatus(FinancialEntryStatus.CONFIRMED);
    }

    @Test
    @DisplayName("Deve recalcular saldo na mesma conta bancária ao editar valor e operação")
    void shouldUpdateEntryAndRebalanceSameAccountWhenValidData() {
        // given: era CREDIT de 200.00 na account1 (saldo 1000.00). Novo é DEBIT de 150.00 na mesma conta.
        // Reversão de crédito: 1000 - 200 = 800. Aplicação de débito: 800 - 150 = 650.00.
        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.DEBIT,
                1L,
                1L,
                1L,
                1L,
                1L,
                1L,
                new BigDecimal("150.00"),
                LocalDate.of(2026, 3, 5),
                LocalDate.of(2026, 3, 5),
                "NF-888",
                "Ajuste para débito",
                1L
        );

        when(financialEntryRepository.findById(100L)).thenReturn(Optional.of(existingEntry));
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(paymentMethod));
        when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entryType));
        when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entryReason));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(financialEntryRepository.save(any(FinancialEntryModel.class))).thenReturn(existingEntry);

        // when
        FinancialEntryResponseRecord response = useCase.execute(100L, updateRecord);

        // then
        assertThat(response).isNotNull();
        assertThat(existingEntry.getOperationType()).isEqualTo(OperationType.DEBIT);
        assertThat(existingEntry.getAmount()).isEqualByComparingTo("150.00");
        assertThat(account1.getCurrentBalance()).isEqualByComparingTo("650.00");
        verify(bankAccountRepository).save(account1);
        verify(financialEntryRepository).save(existingEntry);
    }

    @Test
    @DisplayName("Deve recalcular saldo na alteração simples de valor mantendo a mesma operação DEBIT (Débito de 100 para 150 deduz mais 50)")
    void shouldDeductAdditionalAmountWhenDebitValueIncreases() {
        // given: conta com saldo 1000.00. Lançamento anterior era DEBIT de 100.00.
        existingEntry.setOperationType(OperationType.DEBIT);
        existingEntry.setAmount(new BigDecimal("100.00"));
        // Saldo inicial é 1000.00. Se reverter débito de 100: saldo vai para 1100. Se aplicar débito de 150: saldo final = 950.00 (-50 líquido).
        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.DEBIT,
                1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("150.00"),
                LocalDate.of(2026, 3, 5), LocalDate.of(2026, 3, 5),
                null, "Aumento de débito", 1L
        );

        when(financialEntryRepository.findById(100L)).thenReturn(Optional.of(existingEntry));
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(paymentMethod));
        when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entryType));
        when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entryReason));
        when(financialEntryRepository.save(any(FinancialEntryModel.class))).thenReturn(existingEntry);

        // when
        FinancialEntryResponseRecord response = useCase.execute(100L, updateRecord);

        // then
        assertThat(response).isNotNull();
        assertThat(account1.getCurrentBalance()).isEqualByComparingTo("950.00");
        verify(bankAccountRepository).save(account1);
    }

    @Test
    @DisplayName("Deve recalcular saldo na inversão de operação DEBIT de 100 para CREDIT de 100 (variação líquida de +200)")
    void shouldInvertOperationFromDebitToCreditAndAddNet200ToBalance() {
        // given: conta com saldo 1000.00. Lançamento anterior era DEBIT de 100.00.
        existingEntry.setOperationType(OperationType.DEBIT);
        existingEntry.setAmount(new BigDecimal("100.00"));
        // Reversão de débito: 1000 + 100 = 1100. Aplicação de crédito de 100: 1100 + 100 = 1200.00 (+200 líquido).
        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.CREDIT,
                1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("100.00"),
                LocalDate.of(2026, 3, 5), LocalDate.of(2026, 3, 5),
                null, "Inversão débito para crédito", 1L
        );

        when(financialEntryRepository.findById(100L)).thenReturn(Optional.of(existingEntry));
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(paymentMethod));
        when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entryType));
        when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entryReason));
        when(financialEntryRepository.save(any(FinancialEntryModel.class))).thenReturn(existingEntry);

        // when
        FinancialEntryResponseRecord response = useCase.execute(100L, updateRecord);

        // then
        assertThat(response).isNotNull();
        assertThat(account1.getCurrentBalance()).isEqualByComparingTo("1200.00");
        verify(bankAccountRepository).save(account1);
    }

    @Test
    @DisplayName("Deve reverter saldo na conta antiga e aplicar na nova conta ao transferir lançamento")
    void shouldUpdateEntryAndRebalanceDifferentAccountsWhenAccountChanged() {
        // given: era CREDIT de 200 na account1 (saldo 1000).
        // Mudança para account2 (saldo 500) com CREDIT de 300.
        // account1: 1000 - 200 = 800.00.
        // account2: 500 + 300 = 800.00.
        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.CREDIT,
                2L,
                1L,
                1L,
                1L,
                1L,
                null,
                new BigDecimal("300.00"),
                LocalDate.of(2026, 3, 5),
                LocalDate.of(2026, 3, 5),
                null,
                "Transferência de conta",
                1L
        );

        when(financialEntryRepository.findById(100L)).thenReturn(Optional.of(existingEntry));
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(paymentMethod));
        when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entryType));
        when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entryReason));
        when(bankAccountRepository.findById(2L)).thenReturn(Optional.of(account2));
        when(financialEntryRepository.save(any(FinancialEntryModel.class))).thenReturn(existingEntry);

        // when
        FinancialEntryResponseRecord response = useCase.execute(100L, updateRecord);

        // then
        assertThat(response).isNotNull();
        assertThat(account1.getCurrentBalance()).isEqualByComparingTo("800.00");
        assertThat(account2.getCurrentBalance()).isEqualByComparingTo("800.00");
        verify(bankAccountRepository).save(account1);
        verify(bankAccountRepository).save(account2);
    }

    @Test
    @DisplayName("Deve lançar BusinessValidationException ao tentar editar lançamento cancelado")
    void shouldThrowBusinessValidationExceptionWhenEntryIsCancelled() {
        existingEntry.setStatus(FinancialEntryStatus.CANCELLED);
        when(financialEntryRepository.findById(100L)).thenReturn(Optional.of(existingEntry));

        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("100.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        assertThatThrownBy(() -> useCase.execute(100L, updateRecord))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("Lançamentos cancelados não podem ser editados");

        verify(financialEntryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando o lançamento não for encontrado")
    void shouldThrowResourceNotFoundExceptionWhenEntryNotFound() {
        when(financialEntryRepository.findById(999L)).thenReturn(Optional.empty());

        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("100.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        assertThatThrownBy(() -> useCase.execute(999L, updateRecord))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Lançamento financeiro não encontrado");
    }
}
