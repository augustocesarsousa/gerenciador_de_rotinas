package com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - CreateFinancialEntryUseCase")
class CreateFinancialEntryUseCaseTest {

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
    private CreateFinancialEntryUseCase useCase;

    private BankAccountModel bankAccount;
    private PersonModel person;
    private PaymentMethodModel paymentMethod;
    private EntryTypeModel entryType;
    private EntryReasonModel entryReason;
    private ProjectModel project;

    @BeforeEach
    void setUp() {
        bankAccount = new BankAccountModel();
        bankAccount.setId(1L);
        bankAccount.setDescription("Conta Corrente Principal");
        bankAccount.setAccountType(BankAccountType.CHECKING);
        bankAccount.setInitialBalance(new BigDecimal("1000.00"));
        bankAccount.setCurrentBalance(new BigDecimal("1000.00"));
        bankAccount.setStatus(EntityStatus.ACTIVE);

        person = new PersonModel();
        person.setId(1L);
        person.setName("João da Silva");
        person.setType(PersonType.PHYSICAL);
        person.setStatus(EntityStatus.ACTIVE);

        paymentMethod = new PaymentMethodModel();
        paymentMethod.setId(1L);
        paymentMethod.setDescription("Pix");
        paymentMethod.setStatus(EntityStatus.ACTIVE);

        entryType = new EntryTypeModel();
        entryType.setId(1L);
        entryType.setDescription("Doação");
        entryType.setStatus(EntityStatus.ACTIVE);

        entryReason = new EntryReasonModel();
        entryReason.setId(1L);
        entryReason.setDescription("Doação Campanha");
        entryReason.setStatus(EntityStatus.ACTIVE);

        project = new ProjectModel();
        project.setId(1L);
        project.setDescription("Projeto Social");
        project.setStatus(EntityStatus.ACTIVE);
    }

    @Test
    @DisplayName("Deve criar lançamento de CRÉDITO e somar ao saldo da conta com sucesso")
    void shouldCreateCreditEntryAndUpdateCurrentBalanceWhenValidData() {
        // given
        FinancialEntryCreateRecord createRecord = new FinancialEntryCreateRecord(
                OperationType.CREDIT,
                1L,
                1L,
                1L,
                1L,
                1L,
                1L,
                new BigDecimal("250.00"),
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 1),
                "NF-123",
                "Doação recebida via Pix",
                1L
        );

        when(bankAccountRepository.findById(1L)).thenReturn(Optional.of(bankAccount));
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(paymentMethod));
        when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entryType));
        when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entryReason));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        when(financialEntryRepository.save(any(FinancialEntryModel.class))).thenAnswer(invocation -> {
            FinancialEntryModel model = invocation.getArgument(0);
            model.setId(10L);
            model.setCreatedAt(Instant.now());
            model.setUpdatedAt(Instant.now());
            return model;
        });

        // when
        FinancialEntryResponseRecord response = useCase.execute(createRecord);

        // then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.operationType()).isEqualTo(OperationType.CREDIT);
        assertThat(response.status()).isEqualTo(FinancialEntryStatus.CONFIRMED);
        assertThat(bankAccount.getCurrentBalance()).isEqualByComparingTo("1250.00");
        verify(bankAccountRepository).save(bankAccount);
        verify(financialEntryRepository).save(any(FinancialEntryModel.class));
    }

    @Test
    @DisplayName("Deve criar lançamento de DÉBITO e subtrair do saldo da conta com sucesso")
    void shouldCreateDebitEntryAndUpdateCurrentBalanceWhenValidData() {
        // given
        FinancialEntryCreateRecord createRecord = new FinancialEntryCreateRecord(
                OperationType.DEBIT,
                1L,
                1L,
                1L,
                1L,
                1L,
                null,
                new BigDecimal("400.00"),
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 1),
                "BOL-999",
                "Pagamento de despesa",
                1L
        );

        when(bankAccountRepository.findById(1L)).thenReturn(Optional.of(bankAccount));
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        when(paymentMethodRepository.findById(1L)).thenReturn(Optional.of(paymentMethod));
        when(entryTypeRepository.findById(1L)).thenReturn(Optional.of(entryType));
        when(entryReasonRepository.findById(1L)).thenReturn(Optional.of(entryReason));

        when(financialEntryRepository.save(any(FinancialEntryModel.class))).thenAnswer(invocation -> {
            FinancialEntryModel model = invocation.getArgument(0);
            model.setId(20L);
            model.setCreatedAt(Instant.now());
            model.setUpdatedAt(Instant.now());
            return model;
        });

        // when
        FinancialEntryResponseRecord response = useCase.execute(createRecord);

        // then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(20L);
        assertThat(response.operationType()).isEqualTo(OperationType.DEBIT);
        assertThat(bankAccount.getCurrentBalance()).isEqualByComparingTo("600.00");
        verify(bankAccountRepository).save(bankAccount);
        verify(financialEntryRepository).save(any(FinancialEntryModel.class));
    }

    @Test
    @DisplayName("Deve lançar BusinessValidationException quando valor for zero ou negativo")
    void shouldThrowBusinessValidationExceptionWhenAmountIsZeroOrNegative() {
        FinancialEntryCreateRecord createRecordZero = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                BigDecimal.ZERO, LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        assertThatThrownBy(() -> useCase.execute(createRecordZero))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("estritamente maior que zero");

        verifyNoInteractions(bankAccountRepository);
    }

    @Test
    @DisplayName("Deve lançar BusinessValidationException quando conta bancária estiver inativa")
    void shouldThrowBusinessValidationExceptionWhenBankAccountIsInactive() {
        bankAccount.setStatus(EntityStatus.INACTIVE);
        when(bankAccountRepository.findById(1L)).thenReturn(Optional.of(bankAccount));

        FinancialEntryCreateRecord createRecord = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("100.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        assertThatThrownBy(() -> useCase.execute(createRecord))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("conta bancária inativa");

        verify(financialEntryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar BusinessValidationException quando pessoa estiver inativa")
    void shouldThrowBusinessValidationExceptionWhenPersonIsInactive() {
        person.setStatus(EntityStatus.INACTIVE);
        when(bankAccountRepository.findById(1L)).thenReturn(Optional.of(bankAccount));
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));

        FinancialEntryCreateRecord createRecord = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("100.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        assertThatThrownBy(() -> useCase.execute(createRecord))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessageContaining("pessoa inativa");

        verify(financialEntryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando conta bancária não for encontrada")
    void shouldThrowResourceNotFoundExceptionWhenBankAccountNotFound() {
        when(bankAccountRepository.findById(999L)).thenReturn(Optional.empty());

        FinancialEntryCreateRecord createRecord = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 999L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("100.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        assertThatThrownBy(() -> useCase.execute(createRecord))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Conta bancária não encontrada");
    }
}
