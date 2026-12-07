package com.acsousa.gerenciador_de_rotinas.domain.entrytype.records;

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

@DisplayName("Testes Unitários de Bean Validation - EntryType Records")
class EntryTypeRecordValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Deve validar EntryTypeCreateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenCreateRecordIsValid() {
        EntryTypeCreateRecord record = new EntryTypeCreateRecord("Doação", 1L);
        Set<ConstraintViolation<EntryTypeCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve falhar quando description for em branco no CreateRecord")
    void shouldFailValidationWhenDescriptionIsBlank() {
        EntryTypeCreateRecord record = new EntryTypeCreateRecord("", 1L);
        Set<ConstraintViolation<EntryTypeCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description"));
    }

    @Test
    @DisplayName("Deve falhar quando description ultrapassar 100 caracteres")
    void shouldFailValidationWhenDescriptionExceeds100Chars() {
        EntryTypeCreateRecord record = new EntryTypeCreateRecord("T".repeat(101), 1L);
        Set<ConstraintViolation<EntryTypeCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description") &&
                v.getMessage().contains("100"));
    }

    @Test
    @DisplayName("Deve validar EntryTypeUpdateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenUpdateRecordIsValid() {
        EntryTypeUpdateRecord record = new EntryTypeUpdateRecord("Mensalidade", EntityStatus.ACTIVE, 1L);
        Set<ConstraintViolation<EntryTypeUpdateRecord>> violations = validator.validate(record);
        assertThat(violations).isEmpty();
    }
}
