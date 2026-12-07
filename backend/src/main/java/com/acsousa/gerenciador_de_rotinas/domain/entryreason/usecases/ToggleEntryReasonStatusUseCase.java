package com.acsousa.gerenciador_de_rotinas.domain.entryreason.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories.EntryReasonRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ToggleEntryReasonStatusUseCase {
    private final EntryReasonRepository entryReasonRepository;
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional
    public EntryReasonResponseRecord execute(Long id, Long userIdEdit) {
        log.info("Alternando status do motivo de lançamento ID: {}", id);

        EntryReasonModel entity = entryReasonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Motivo de lançamento não encontrado com o ID: " + id));

        if (entity.getStatus() == EntityStatus.ACTIVE) {
            if (financialEntryRepository.existsByEntryReasonId(id)) {
                throw new BusinessValidationException("Não é possível desativar o motivo de lançamento pois existem lançamentos financeiros vinculados a ele.");
            }
            entity.setStatus(EntityStatus.INACTIVE);
        } else {
            entity.setStatus(EntityStatus.ACTIVE);
        }

        if (userIdEdit != null) {
            entity.setUserIdEdit(userIdEdit);
        }

        EntryReasonModel updated = entryReasonRepository.save(entity);
        log.info("Status do motivo de lançamento ID {} alterado para: {}", id, updated.getStatus());
        return EntryReasonResponseRecord.fromEntity(updated);
    }
}
