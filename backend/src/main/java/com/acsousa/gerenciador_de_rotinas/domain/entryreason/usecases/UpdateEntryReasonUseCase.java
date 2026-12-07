package com.acsousa.gerenciador_de_rotinas.domain.entryreason.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories.EntryReasonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class UpdateEntryReasonUseCase {
    private final EntryReasonRepository entryReasonRepository;

    @Transactional
    public EntryReasonResponseRecord execute(Long id, EntryReasonUpdateRecord updateRecord) {
        log.info("Iniciando atualização do motivo de lançamento ID: {}", id);

        EntryReasonModel entity = entryReasonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Motivo de lançamento não encontrado com o ID: " + id));

        if (entryReasonRepository.existsByDescriptionIgnoreCaseAndIdNot(updateRecord.description().trim(), id)) {
            throw new AttributeAlreadyExistsException("Já existe outro motivo de lançamento cadastrado com esta descrição.");
        }

        updateRecord.updateEntity(entity);
        EntryReasonModel updated = entryReasonRepository.save(entity);
        log.info("Motivo de lançamento ID {} atualizado com sucesso.", id);
        return EntryReasonResponseRecord.fromEntity(updated);
    }
}
