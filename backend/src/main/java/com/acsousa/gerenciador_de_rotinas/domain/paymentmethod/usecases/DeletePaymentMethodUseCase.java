package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.repositories.PaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeletePaymentMethodUseCase {
    private final PaymentMethodRepository paymentMethodRepository;
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional
    public void execute(Long id) {
        log.info("Iniciando exclusão da forma de pagamento ID: {}", id);

        PaymentMethodModel entity = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Forma de pagamento não encontrada com o ID: " + id));

        if (financialEntryRepository.existsByPaymentMethodId(id)) {
            throw new BusinessValidationException("Não é possível excluir a forma de pagamento pois existem lançamentos financeiros vinculados a ela.");
        }

        paymentMethodRepository.delete(entity);
        log.info("Forma de pagamento ID {} excluída com sucesso.", id);
    }
}
