package com.acsousa.gerenciador_de_rotinas.domain.entrytype.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.repositories.EntryTypeRepository;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ToggleEntryTypeStatusUseCase {
    private final EntryTypeRepository entryTypeRepository;
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional
    public EntryTypeResponseRecord execute(Long id, Long userIdEdit) {
        log.info("Alternando status do tipo de lançamento ID: {}", id);

        EntryTypeModel entity = entryTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de lançamento não encontrado com o ID: " + id));

        if (entity.getStatus() == EntityStatus.ACTIVE) {
            if (financialEntryRepository.existsByEntryTypeId(id)) {
                throw new BusinessValidationException("Não é possível desativar o tipo de lançamento pois existem lançamentos financeiros vinculados a ele.");
            }
            entity.setStatus(EntityStatus.INACTIVE);
        } else {
            entity.setStatus(EntityStatus.ACTIVE);
        }

        if (userIdEdit != null) {
            entity.setUserIdEdit(userIdEdit);
        }

        EntryTypeModel updated = entryTypeRepository.save(entity);
        log.info("Status do tipo de lançamento ID {} alterado para: {}", id, updated.getStatus());
        return EntryTypeResponseRecord.fromEntity(updated);
    }
}
