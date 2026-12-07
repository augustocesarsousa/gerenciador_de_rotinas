package com.acsousa.gerenciador_de_rotinas.domain.project.records;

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

@DisplayName("Testes Unitários de Bean Validation - Project Records")
class ProjectRecordValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Deve validar ProjectCreateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenCreateRecordIsValid() {
        ProjectCreateRecord record = new ProjectCreateRecord("Edital FNAS 2026", 1L);
        Set<ConstraintViolation<ProjectCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve falhar quando description for em branco no CreateRecord")
    void shouldFailValidationWhenDescriptionIsBlank() {
        ProjectCreateRecord record = new ProjectCreateRecord("   ", 1L);
        Set<ConstraintViolation<ProjectCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description"));
    }

    @Test
    @DisplayName("Deve falhar quando description ultrapassar 100 caracteres")
    void shouldFailValidationWhenDescriptionExceeds100Chars() {
        ProjectCreateRecord record = new ProjectCreateRecord("P".repeat(101), 1L);
        Set<ConstraintViolation<ProjectCreateRecord>> violations = validator.validate(record);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description") &&
                v.getMessage().contains("100"));
    }

    @Test
    @DisplayName("Deve validar ProjectUpdateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenUpdateRecordIsValid() {
        ProjectUpdateRecord record = new ProjectUpdateRecord("Edital Municipal 2026", EntityStatus.ACTIVE, 1L);
        Set<ConstraintViolation<ProjectUpdateRecord>> violations = validator.validate(record);
        assertThat(violations).isEmpty();
    }
}
