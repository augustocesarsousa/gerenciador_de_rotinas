package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.repositories.PaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class UpdatePaymentMethodUseCase {
    private final PaymentMethodRepository paymentMethodRepository;

    @Transactional
    public PaymentMethodResponseRecord execute(Long id, PaymentMethodUpdateRecord updateRecord) {
        log.info("Iniciando atualização da forma de pagamento ID: {}", id);

        PaymentMethodModel entity = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Forma de pagamento não encontrada com o ID: " + id));

        if (paymentMethodRepository.existsByDescriptionIgnoreCaseAndIdNot(updateRecord.description().trim(), id)) {
            throw new AttributeAlreadyExistsException("Já existe outra forma de pagamento cadastrada com esta descrição.");
        }

        updateRecord.updateEntity(entity);
        PaymentMethodModel updated = paymentMethodRepository.save(entity);
        log.info("Forma de pagamento ID {} atualizada com sucesso.", id);
        return PaymentMethodResponseRecord.fromEntity(updated);
    }
}
