package com.acsousa.gerenciador_de_rotinas.domain.financialentry.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class FindFinancialEntryByIdUseCase {
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional(readOnly = true)
    public FinancialEntryResponseRecord execute(Long id) {
        log.info("Buscando lançamento financeiro por ID: {}", id);

        FinancialEntryModel entity = financialEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lançamento financeiro não encontrado com o ID: " + id));

        return FinancialEntryResponseRecord.fromEntity(entity);
    }
}
