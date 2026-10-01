package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.repositories.PaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FindAllPaymentMethodsUseCase {
    private final PaymentMethodRepository paymentMethodRepository;

    @Transactional(readOnly = true)
    public Page<PaymentMethodResponseRecord> execute(Pageable pageable) {
        log.info("Listando formas de pagamento paginadas: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return paymentMethodRepository.findAll(pageable)
                .map(PaymentMethodResponseRecord::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<PaymentMethodResponseRecord> executeActive() {
        log.info("Listando todas as formas de pagamento ativas ordenadas por descrição");
        return paymentMethodRepository.findByStatusOrderByDescriptionAsc(EntityStatus.ACTIVE)
                .stream()
                .map(PaymentMethodResponseRecord::fromEntity)
                .toList();
    }
}
