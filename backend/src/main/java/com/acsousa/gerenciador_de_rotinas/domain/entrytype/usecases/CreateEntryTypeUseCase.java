package com.acsousa.gerenciador_de_rotinas.domain.entrytype.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.AttributeAlreadyExistsException;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.repositories.EntryTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateEntryTypeUseCase {
    private final EntryTypeRepository entryTypeRepository;

    @Transactional
    public EntryTypeResponseRecord execute(EntryTypeCreateRecord createRecord) {
        log.info("Iniciando criação de tipo de lançamento: {}", createRecord.description());

        if (entryTypeRepository.existsByDescriptionIgnoreCase(createRecord.description().trim())) {
            throw new AttributeAlreadyExistsException("Já existe um tipo de lançamento cadastrado com esta descrição.");
        }

        EntryTypeModel entity = createRecord.toEntity();
        EntryTypeModel saved = entryTypeRepository.save(entity);
        log.info("Tipo de lançamento criado com sucesso. ID: {}", saved.getId());
        return EntryTypeResponseRecord.fromEntity(saved);
    }
}
