package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records;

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

@DisplayName("Testes Unitários de Bean Validation - PaymentMethod Records")
class PaymentMethodRecordValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Deve validar PaymentMethodCreateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenCreateRecordIsValid() {
        // given
        PaymentMethodCreateRecord record = new PaymentMethodCreateRecord("Pix", 1L);

        // when
        Set<ConstraintViolation<PaymentMethodCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve falhar quando description for nula ou em branco no CreateRecord")
    void shouldFailValidationWhenDescriptionIsBlankInCreateRecord() {
        // given
        PaymentMethodCreateRecord record = new PaymentMethodCreateRecord("   ", 1L);

        // when
        Set<ConstraintViolation<PaymentMethodCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description"));
    }

    @Test
    @DisplayName("Deve falhar quando description ultrapassar 100 caracteres no CreateRecord")
    void shouldFailValidationWhenDescriptionExceeds100CharsInCreateRecord() {
        // given
        PaymentMethodCreateRecord record = new PaymentMethodCreateRecord("A".repeat(101), 1L);

        // when
        Set<ConstraintViolation<PaymentMethodCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description") &&
                v.getMessage().contains("100"));
    }

    @Test
    @DisplayName("Deve falhar quando userIdEdit for nulo no CreateRecord")
    void shouldFailValidationWhenUserIdEditIsNullInCreateRecord() {
        // given
        PaymentMethodCreateRecord record = new PaymentMethodCreateRecord("Boleto", null);

        // when
        Set<ConstraintViolation<PaymentMethodCreateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("userIdEdit"));
    }

    @Test
    @DisplayName("Deve validar PaymentMethodUpdateRecord com sucesso quando dados válidos")
    void shouldValidateSuccessfullyWhenUpdateRecordIsValid() {
        // given
        PaymentMethodUpdateRecord record = new PaymentMethodUpdateRecord("Cartão de Crédito", EntityStatus.ACTIVE, 1L);

        // when
        Set<ConstraintViolation<PaymentMethodUpdateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve falhar quando status for nulo no UpdateRecord")
    void shouldFailValidationWhenStatusIsNullInUpdateRecord() {
        // given
        PaymentMethodUpdateRecord record = new PaymentMethodUpdateRecord("Cartão de Débito", null, 1L);

        // when
        Set<ConstraintViolation<PaymentMethodUpdateRecord>> violations = validator.validate(record);

        // then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("status"));
    }
}
