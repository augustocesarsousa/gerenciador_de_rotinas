package com.acsousa.gerenciador_de_rotinas.domain.financialentry.records;

import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.OperationType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Testes Unitários de Bean Validation - FinancialEntry Records")
class FinancialEntryRecordValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private FinancialEntryCreateRecord createValidCreateRecord() {
        return new FinancialEntryCreateRecord(
                OperationType.CREDIT,
                1L,
                1L,
                1L,
                1L,
                1L,
                10L,
                new BigDecimal("150.00"),
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 1),
                "NF-12345",
                "Doação recebida para campanha",
                1L
        );
    }

    private FinancialEntryUpdateRecord createValidUpdateRecord() {
        return new FinancialEntryUpdateRecord(
                OperationType.DEBIT,
                1L,
                1L,
                1L,
                1L,
                1L,
                10L,
                new BigDecimal("250.00"),
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 1),
                "NF-67890",
                "Pagamento de fornecedor de serviços",
                1L
        );
    }

    @Test
    @DisplayName("Deve validar com sucesso quando todos os campos obrigatórios e opcionais estiverem corretos")
    void shouldValidateSuccessfullyWhenAllFieldsAreValid() {
        // given
        FinancialEntryCreateRecord record = createValidCreateRecord();

        // when
        Set<ConstraintViolation<FinancialEntryCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve validar com sucesso quando campos opcionais forem nulos ou omitidos")
    void shouldValidateSuccessfullyWhenOptionalFieldsAreNull() {
        // given: projectId, documentNumber e description nulos
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                OperationType.CREDIT,
                1L,
                1L,
                1L,
                1L,
                1L,
                null,
                new BigDecimal("50.00"),
                LocalDate.now(),
                LocalDate.now(),
                null,
                null,
                1L
        );

        // when
        Set<ConstraintViolation<FinancialEntryCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve falhar na validação quando amount for nulo")
    void shouldFailValidationWhenAmountIsNull() {
        // given
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                null, LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        // when
        Set<ConstraintViolation<FinancialEntryCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("amount") &&
                v.getMessage().contains("obrigatório"));
    }

    @Test
    @DisplayName("Deve falhar na validação quando amount for zero (0.00)")
    void shouldFailValidationWhenAmountIsZero() {
        // given
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("0.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        // when
        Set<ConstraintViolation<FinancialEntryCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("amount"));
    }

    @Test
    @DisplayName("Deve falhar na validação quando amount for negativo (-10.00)")
    void shouldFailValidationWhenAmountIsNegative() {
        // given
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("-10.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        // when
        Set<ConstraintViolation<FinancialEntryCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("amount"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.01", "0.02", "100.00", "999999.99"})
    @DisplayName("Deve validar com sucesso quando amount for maior ou igual a 0.01")
    void shouldValidateSuccessfullyWhenAmountIsGreaterOrEqualToOneCent(String amountStr) {
        // given
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal(amountStr), LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        // when
        Set<ConstraintViolation<FinancialEntryCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve falhar quando campos obrigatórios do FinancialEntryCreateRecord forem nulos")
    void shouldFailValidationWhenRequiredFieldsAreNullInCreateRecord() {
        // given: todos os campos obrigatórios nulos
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                null, null, null, null, null, null, null,
                null, null, null, null, null, null
        );

        // when
        Set<ConstraintViolation<FinancialEntryCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).hasSize(10);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder(
                        "operationType",
                        "bankAccountId",
                        "personId",
                        "paymentMethodId",
                        "entryTypeId",
                        "entryReasonId",
                        "amount",
                        "paymentDate",
                        "competenceDate",
                        "userIdEdit"
                );
    }

    @Test
    @DisplayName("Deve falhar quando descrição ultrapassar 255 caracteres")
    void shouldFailValidationWhenDescriptionExceeds255Chars() {
        // given
        String longDescription = "A".repeat(256);
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("100.00"), LocalDate.now(), LocalDate.now(),
                "NF-1", longDescription, 1L
        );

        // when
        Set<ConstraintViolation<FinancialEntryCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description") &&
                v.getMessage().contains("255"));
    }

    @Test
    @DisplayName("Deve falhar quando documentNumber ultrapassar 60 caracteres")
    void shouldFailValidationWhenDocumentNumberExceeds60Chars() {
        // given
        String longDocNumber = "D".repeat(61);
        FinancialEntryCreateRecord record = new FinancialEntryCreateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("100.00"), LocalDate.now(), LocalDate.now(),
                longDocNumber, "Descrição normal", 1L
        );

        // when
        Set<ConstraintViolation<FinancialEntryCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("documentNumber") &&
                v.getMessage().contains("60"));
    }

    @Test
    @DisplayName("Deve validar FinancialEntryUpdateRecord com sucesso para dados válidos")
    void shouldValidateSuccessfullyWhenUpdateRecordIsValid() {
        // given
        FinancialEntryUpdateRecord updateRecord = createValidUpdateRecord();

        // when
        Set<ConstraintViolation<FinancialEntryUpdateRecord>> violations = validator.validate(updateRecord);

        // then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve falhar FinancialEntryUpdateRecord quando amount for negativo ou nulo")
    void shouldFailValidationWhenUpdateRecordHasInvalidAmount() {
        // given
        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.CREDIT, 1L, 1L, 1L, 1L, 1L, null,
                new BigDecimal("-5.00"), LocalDate.now(), LocalDate.now(), null, null, 1L
        );

        // when
        Set<ConstraintViolation<FinancialEntryUpdateRecord>> violations = validator.validate(updateRecord);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("amount"));
    }
}
