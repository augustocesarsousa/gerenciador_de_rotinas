package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.services;

import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.usecases.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {
    private final CreatePaymentMethodUseCase createPaymentMethodUseCase;
    private final UpdatePaymentMethodUseCase updatePaymentMethodUseCase;
    private final DeletePaymentMethodUseCase deletePaymentMethodUseCase;
    private final TogglePaymentMethodStatusUseCase togglePaymentMethodStatusUseCase;
    private final FindPaymentMethodByIdUseCase findPaymentMethodByIdUseCase;
    private final FindAllPaymentMethodsUseCase findAllPaymentMethodsUseCase;

    public PaymentMethodResponseRecord create(PaymentMethodCreateRecord createRecord) {
        return createPaymentMethodUseCase.execute(createRecord);
    }

    public PaymentMethodResponseRecord update(Long id, PaymentMethodUpdateRecord updateRecord) {
        return updatePaymentMethodUseCase.execute(id, updateRecord);
    }

    public void delete(Long id) {
        deletePaymentMethodUseCase.execute(id);
    }

    public PaymentMethodResponseRecord toggleStatus(Long id, Long userIdEdit) {
        return togglePaymentMethodStatusUseCase.execute(id, userIdEdit);
    }

    public PaymentMethodResponseRecord findById(Long id) {
        return findPaymentMethodByIdUseCase.execute(id);
    }

    public Page<PaymentMethodResponseRecord> findAll(Pageable pageable) {
        return findAllPaymentMethodsUseCase.execute(pageable);
    }

    public List<PaymentMethodResponseRecord> findAllActive() {
        return findAllPaymentMethodsUseCase.executeActive();
    }
}
