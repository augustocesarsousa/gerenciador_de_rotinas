package com.acsousa.gerenciador_de_rotinas.domain.entrytype.services;

import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.usecases.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntryTypeService {
    private final CreateEntryTypeUseCase createEntryTypeUseCase;
    private final UpdateEntryTypeUseCase updateEntryTypeUseCase;
    private final DeleteEntryTypeUseCase deleteEntryTypeUseCase;
    private final ToggleEntryTypeStatusUseCase toggleEntryTypeStatusUseCase;
    private final FindEntryTypeByIdUseCase findEntryTypeByIdUseCase;
    private final FindAllEntryTypesUseCase findAllEntryTypesUseCase;

    public EntryTypeResponseRecord create(EntryTypeCreateRecord createRecord) {
        return createEntryTypeUseCase.execute(createRecord);
    }

    public EntryTypeResponseRecord update(Long id, EntryTypeUpdateRecord updateRecord) {
        return updateEntryTypeUseCase.execute(id, updateRecord);
    }

    public void delete(Long id) {
        deleteEntryTypeUseCase.execute(id);
    }

    public EntryTypeResponseRecord toggleStatus(Long id, Long userIdEdit) {
        return toggleEntryTypeStatusUseCase.execute(id, userIdEdit);
    }

    public EntryTypeResponseRecord findById(Long id) {
        return findEntryTypeByIdUseCase.execute(id);
    }

    public Page<EntryTypeResponseRecord> findAll(Pageable pageable) {
        return findAllEntryTypesUseCase.execute(pageable);
    }

    public List<EntryTypeResponseRecord> findAllActive() {
        return findAllEntryTypesUseCase.executeActive();
    }
}
