package com.acsousa.gerenciador_de_rotinas.domain.entrytype.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.repositories.EntryTypeRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeleteEntryTypeUseCase {
    private final EntryTypeRepository entryTypeRepository;
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional
    public void execute(Long id) {
        log.info("Iniciando exclusão do tipo de lançamento ID: {}", id);

        EntryTypeModel entity = entryTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de lançamento não encontrado com o ID: " + id));

        if (financialEntryRepository.existsByEntryTypeId(id)) {
            throw new BusinessValidationException("Não é possível excluir o tipo de lançamento pois existem lançamentos financeiros vinculados a ele.");
        }

        entryTypeRepository.delete(entity);
        log.info("Tipo de lançamento ID {} excluído com sucesso.", id);
    }
}
