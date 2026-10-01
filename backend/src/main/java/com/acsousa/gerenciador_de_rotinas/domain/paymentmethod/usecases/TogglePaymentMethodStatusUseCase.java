package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.repositories.PaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class TogglePaymentMethodStatusUseCase {
    private final PaymentMethodRepository paymentMethodRepository;
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional
    public PaymentMethodResponseRecord execute(Long id, Long userIdEdit) {
        log.info("Alternando status da forma de pagamento ID: {}", id);

        PaymentMethodModel entity = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Forma de pagamento não encontrada com o ID: " + id));

        if (entity.getStatus() == EntityStatus.ACTIVE) {
            if (financialEntryRepository.existsByPaymentMethodId(id)) {
                throw new BusinessValidationException("Não é possível desativar a forma de pagamento pois existem lançamentos financeiros vinculados a ela.");
            }
            entity.setStatus(EntityStatus.INACTIVE);
        } else {
            entity.setStatus(EntityStatus.ACTIVE);
        }

        if (userIdEdit != null) {
            entity.setUserIdEdit(userIdEdit);
        }

        PaymentMethodModel updated = paymentMethodRepository.save(entity);
        log.info("Status da forma de pagamento ID {} alterado para: {}", id, updated.getStatus());
        return PaymentMethodResponseRecord.fromEntity(updated);
    }
}
