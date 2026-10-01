package com.acsousa.gerenciador_de_rotinas.domain.entrytype.usecases;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.repositories.EntryTypeRepository;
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
public class FindAllEntryTypesUseCase {
    private final EntryTypeRepository entryTypeRepository;

    @Transactional(readOnly = true)
    public Page<EntryTypeResponseRecord> execute(Pageable pageable) {
        log.info("Listando tipos de lançamento paginados: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return entryTypeRepository.findAll(pageable)
                .map(EntryTypeResponseRecord::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<EntryTypeResponseRecord> executeActive() {
        log.info("Listando todos os tipos de lançamento ativos ordenados por descrição");
        return entryTypeRepository.findByStatusOrderByDescriptionAsc(EntityStatus.ACTIVE)
                .stream()
                .map(EntryTypeResponseRecord::fromEntity)
                .toList();
    }
}
