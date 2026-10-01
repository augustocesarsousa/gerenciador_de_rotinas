package com.acsousa.gerenciador_de_rotinas.domain.entryreason.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.repositories.EntryReasonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FindAllEntryReasonsUseCase {
    private final EntryReasonRepository entryReasonRepository;

    @Transactional(readOnly = true)
    public Page<EntryReasonResponseRecord> execute(Pageable pageable) {
        log.info("Listando motivos de lançamento paginados: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return entryReasonRepository.findAll(pageable)
                .map(EntryReasonResponseRecord::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<EntryReasonResponseRecord> executeActive() {
        log.info("Listando todos os motivos de lançamento ativos ordenados por descrição");
        return entryReasonRepository.findByStatusOrderByDescriptionAsc(EntityStatus.ACTIVE)
                .stream()
                .map(EntryReasonResponseRecord::fromEntity)
                .toList();
    }
}
