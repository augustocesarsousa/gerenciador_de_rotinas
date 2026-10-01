package com.acsousa.gerenciador_de_rotinas.domain.entryreason.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories.EntryReasonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateEntryReasonUseCase {
    private final EntryReasonRepository entryReasonRepository;

    @Transactional
    public EntryReasonResponseRecord execute(EntryReasonCreateRecord createRecord) {
        log.info("Iniciando criação de motivo de lançamento: {}", createRecord.description());

        if (entryReasonRepository.existsByDescriptionIgnoreCase(createRecord.description().trim())) {
            throw new AttributeAlreadyExistsException("Já existe um motivo de lançamento cadastrado com esta descrição.");
        }

        EntryReasonModel entity = createRecord.toEntity();
        EntryReasonModel saved = entryReasonRepository.save(entity);
        log.info("Motivo de lançamento criado com sucesso. ID: {}", saved.getId());
        return EntryReasonResponseRecord.fromEntity(saved);
    }
}
