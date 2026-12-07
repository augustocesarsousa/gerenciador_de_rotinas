package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.repositories.PaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreatePaymentMethodUseCase {
    private final PaymentMethodRepository paymentMethodRepository;

    @Transactional
    public PaymentMethodResponseRecord execute(PaymentMethodCreateRecord createRecord) {
        log.info("Iniciando criação de forma de pagamento: {}", createRecord.description());

        if (paymentMethodRepository.existsByDescriptionIgnoreCase(createRecord.description().trim())) {
            throw new AttributeAlreadyExistsException("Já existe uma forma de pagamento cadastrada com esta descrição.");
        }

        PaymentMethodModel entity = createRecord.toEntity();
        PaymentMethodModel saved = paymentMethodRepository.save(entity);
        log.info("Forma de pagamento criada com sucesso. ID: {}", saved.getId());
        return PaymentMethodResponseRecord.fromEntity(saved);
    }
}
