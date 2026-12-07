package com.acsousa.gerenciador_de_rotinas.domain.entryreason.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories.EntryReasonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class FindEntryReasonByIdUseCase {
    private final EntryReasonRepository entryReasonRepository;

    @Transactional(readOnly = true)
    public EntryReasonResponseRecord execute(Long id) {
        log.info("Buscando motivo de lançamento por ID: {}", id);

        EntryReasonModel entity = entryReasonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Motivo de lançamento não encontrado com o ID: " + id));

        return EntryReasonResponseRecord.fromEntity(entity);
    }
}
