package com.acsousa.gerenciador_de_rotinas.domain.bankaccount.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.enums.BankAccountType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Testes Unitários de Bean Validation - BankAccount Records")
class BankAccountRecordValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private BankAccountCreateRecord createValidCreateRecord() {
        return new BankAccountCreateRecord(
                1L,
                BankAccountType.CHECKING,
                "Conta Corrente Principal",
                "1234",
                "0",
                "123456",
                "7",
                "Convênio FNAS",
                new BigDecimal("1000.00"),
                LocalDate.of(2026, 1, 1),
                EntityStatus.ACTIVE,
                1L
        );
    }

    @Test
    @DisplayName("Deve validar BankAccountCreateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenCreateRecordIsValid() {
        BankAccountCreateRecord record = createValidCreateRecord();
        Set<ConstraintViolation<BankAccountCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve falhar quando accountType for nulo no CreateRecord")
    void shouldFailValidationWhenAccountTypeIsNull() {
        BankAccountCreateRecord record = new BankAccountCreateRecord(
                1L, null, "Conta", "1234", "0", "123456", "7", null,
                new BigDecimal("100.00"), LocalDate.now(), EntityStatus.ACTIVE, 1L
        );
        Set<ConstraintViolation<BankAccountCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("accountType"));
    }

    @Test
    @DisplayName("Deve falhar quando description ultrapassar 100 caracteres")
    void shouldFailValidationWhenDescriptionExceeds100Chars() {
        BankAccountCreateRecord record = new BankAccountCreateRecord(
                1L, BankAccountType.CHECKING, "C".repeat(101), "1234", "0", "123456", "7", null,
                new BigDecimal("100.00"), LocalDate.now(), EntityStatus.ACTIVE, 1L
        );
        Set<ConstraintViolation<BankAccountCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description") &&
                v.getMessage().contains("100"));
    }

    @Test
    @DisplayName("Deve falhar quando agencyNumber ultrapassar 5 caracteres")
    void shouldFailValidationWhenAgencyNumberExceeds5Chars() {
        BankAccountCreateRecord record = new BankAccountCreateRecord(
                1L, BankAccountType.CHECKING, "Conta", "123456", "0", "123456", "7", null,
                new BigDecimal("100.00"), LocalDate.now(), EntityStatus.ACTIVE, 1L
        );
        Set<ConstraintViolation<BankAccountCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("agencyNumber") &&
                v.getMessage().contains("5"));
    }

    @Test
    @DisplayName("Deve falhar quando accountNumber ultrapassar 12 caracteres")
    void shouldFailValidationWhenAccountNumberExceeds12Chars() {
        BankAccountCreateRecord record = new BankAccountCreateRecord(
                1L, BankAccountType.CHECKING, "Conta", "1234", "0", "1234567890123", "7", null,
                new BigDecimal("100.00"), LocalDate.now(), EntityStatus.ACTIVE, 1L
        );
        Set<ConstraintViolation<BankAccountCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("accountNumber") &&
                v.getMessage().contains("12"));
    }

    @Test
    @DisplayName("Deve validar BankAccountUpdateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenUpdateRecordIsValid() {
        BankAccountUpdateRecord record = new BankAccountUpdateRecord(
                1L,
                BankAccountType.CHECKING,
                "Conta Atualizada",
                "1234",
                "0",
                "123456",
                "7",
                null,
                new BigDecimal("2000.00"),
                LocalDate.now(),
                EntityStatus.ACTIVE,
                1L
        );
        Set<ConstraintViolation<BankAccountUpdateRecord>> violations = validator.validate(record);
        assertThat(violations).isEmpty();
    }
}
