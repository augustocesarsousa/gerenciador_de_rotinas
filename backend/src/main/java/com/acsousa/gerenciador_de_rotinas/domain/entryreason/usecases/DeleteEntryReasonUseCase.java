package com.acsousa.gerenciador_de_rotinas.domain.entryreason.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories.EntryReasonRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeleteEntryReasonUseCase {
    private final EntryReasonRepository entryReasonRepository;
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional
    public void execute(Long id) {
        log.info("Iniciando exclusão do motivo de lançamento ID: {}", id);

        EntryReasonModel entity = entryReasonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Motivo de lançamento não encontrado com o ID: " + id));

        if (financialEntryRepository.existsByEntryReasonId(id)) {
            throw new BusinessValidationException("Não é possível excluir o motivo de lançamento pois existem lançamentos financeiros vinculados a ele.");
        }

        entryReasonRepository.delete(entity);
        log.info("Motivo de lançamento ID {} excluído com sucesso.", id);
    }
}
