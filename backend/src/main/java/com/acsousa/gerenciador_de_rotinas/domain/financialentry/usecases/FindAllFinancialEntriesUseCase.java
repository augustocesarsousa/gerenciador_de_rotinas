package com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases;

import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryFilterRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.specifications.FinancialEntrySpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class FindAllFinancialEntriesUseCase {
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional(readOnly = true)
    public Page<FinancialEntryResponseRecord> execute(FinancialEntryFilterRecord filter, Pageable pageable) {
        Specification<FinancialEntryModel> spec = FinancialEntrySpecification.fromFilter(filter);
        Page<FinancialEntryModel> page = financialEntryRepository.findAll(spec, pageable);
        return page.map(FinancialEntryResponseRecord::fromEntity);
    }
}
