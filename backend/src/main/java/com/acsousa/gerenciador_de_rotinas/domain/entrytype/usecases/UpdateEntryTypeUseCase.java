package com.acsousa.gerenciador_de_rotinas.domain.entrytype.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.repositories.EntryTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateEntryTypeUseCase {
    private final EntryTypeRepository entryTypeRepository;

    @Transactional
    public EntryTypeResponseRecord execute(Long id, EntryTypeUpdateRecord updateRecord) {
        log.info("Iniciando atualização do tipo de lançamento ID: {}", id);

        EntryTypeModel entity = entryTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de lançamento não encontrado com o ID: " + id));

        if (entryTypeRepository.existsByDescriptionIgnoreCaseAndIdNot(updateRecord.description().trim(), id)) {
            throw new AttributeAlreadyExistsException("Já existe outro tipo de lançamento cadastrado com esta descrição.");
        }

        updateRecord.updateEntity(entity);
        EntryTypeModel updated = entryTypeRepository.save(entity);
        log.info("Tipo de lançamento ID {} atualizado com sucesso.", id);
        return EntryTypeResponseRecord.fromEntity(updated);
    }
}
