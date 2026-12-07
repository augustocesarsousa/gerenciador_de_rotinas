package com.acsousa.gerenciador_de_rotinas.domain.entryreason.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Testes Unitários de Bean Validation - EntryReason Records")
class EntryReasonRecordValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Deve validar EntryReasonCreateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenCreateRecordIsValid() {
        EntryReasonCreateRecord record = new EntryReasonCreateRecord("Energia Elétrica", 1L);
        Set<ConstraintViolation<EntryReasonCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve falhar quando description for em branco no CreateRecord")
    void shouldFailValidationWhenDescriptionIsBlank() {
        EntryReasonCreateRecord record = new EntryReasonCreateRecord("   ", 1L);
        Set<ConstraintViolation<EntryReasonCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description"));
    }

    @Test
    @DisplayName("Deve falhar quando description ultrapassar 100 caracteres")
    void shouldFailValidationWhenDescriptionExceeds100Chars() {
        EntryReasonCreateRecord record = new EntryReasonCreateRecord("M".repeat(101), 1L);
        Set<ConstraintViolation<EntryReasonCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description") &&
                v.getMessage().contains("100"));
    }

    @Test
    @DisplayName("Deve validar EntryReasonUpdateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenUpdateRecordIsValid() {
        EntryReasonUpdateRecord record = new EntryReasonUpdateRecord("Água e Esgoto", EntityStatus.ACTIVE, 1L);
        Set<ConstraintViolation<EntryReasonUpdateRecord>> violations = validator.validate(record);
        assertThat(violations).isEmpty();
    }
}
