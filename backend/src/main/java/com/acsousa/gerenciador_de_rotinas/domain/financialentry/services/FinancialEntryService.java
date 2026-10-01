package com.acsousa.gerenciador_de_rotinas.domain.financialentry.services;

import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryFilterRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.CancelFinancialEntryUseCase;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.CreateFinancialEntryUseCase;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.FindAllFinancialEntriesUseCase;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.FindFinancialEntryByIdUseCase;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases.UpdateFinancialEntryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinancialEntryService {
    private final CreateFinancialEntryUseCase createFinancialEntryUseCase;
    private final UpdateFinancialEntryUseCase updateFinancialEntryUseCase;
    private final CancelFinancialEntryUseCase cancelFinancialEntryUseCase;
    private final FindFinancialEntryByIdUseCase findFinancialEntryByIdUseCase;
    private final FindAllFinancialEntriesUseCase findAllFinancialEntriesUseCase;

    public FinancialEntryResponseRecord create(FinancialEntryCreateRecord createRecord) {
        return createFinancialEntryUseCase.execute(createRecord);
    }

    public FinancialEntryResponseRecord update(Long id, FinancialEntryUpdateRecord updateRecord) {
        return updateFinancialEntryUseCase.execute(id, updateRecord);
    }

    public FinancialEntryResponseRecord cancel(Long id) {
        return cancelFinancialEntryUseCase.execute(id, null);
    }

    public FinancialEntryResponseRecord cancel(Long id, Long userIdEdit) {
        return cancelFinancialEntryUseCase.execute(id, userIdEdit);
    }

    public FinancialEntryResponseRecord findById(Long id) {
        return findFinancialEntryByIdUseCase.execute(id);
    }

    public Page<FinancialEntryResponseRecord> findAll(FinancialEntryFilterRecord filter, Pageable pageable) {
        return findAllFinancialEntriesUseCase.execute(filter, pageable);
    }
}

