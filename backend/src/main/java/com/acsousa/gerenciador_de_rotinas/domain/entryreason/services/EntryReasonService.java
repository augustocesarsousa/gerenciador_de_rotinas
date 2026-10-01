package com.acsousa.gerenciador_de_rotinas.domain.entryreason.services;

import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.usecases.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntryReasonService {
    private final CreateEntryReasonUseCase createEntryReasonUseCase;
    private final UpdateEntryReasonUseCase updateEntryReasonUseCase;
    private final DeleteEntryReasonUseCase deleteEntryReasonUseCase;
    private final ToggleEntryReasonStatusUseCase toggleEntryReasonStatusUseCase;
    private final FindEntryReasonByIdUseCase findEntryReasonByIdUseCase;
    private final FindAllEntryReasonsUseCase findAllEntryReasonsUseCase;

    public EntryReasonResponseRecord create(EntryReasonCreateRecord createRecord) {
        return createEntryReasonUseCase.execute(createRecord);
    }

    public EntryReasonResponseRecord update(Long id, EntryReasonUpdateRecord updateRecord) {
        return updateEntryReasonUseCase.execute(id, updateRecord);
    }

    public void delete(Long id) {
        deleteEntryReasonUseCase.execute(id);
    }

    public EntryReasonResponseRecord toggleStatus(Long id, Long userIdEdit) {
        return toggleEntryReasonStatusUseCase.execute(id, userIdEdit);
    }

    public EntryReasonResponseRecord findById(Long id) {
        return findEntryReasonByIdUseCase.execute(id);
    }

    public Page<EntryReasonResponseRecord> findAll(Pageable pageable) {
        return findAllEntryReasonsUseCase.execute(pageable);
    }

    public List<EntryReasonResponseRecord> findAllActive() {
        return findAllEntryReasonsUseCase.executeActive();
    }
}
