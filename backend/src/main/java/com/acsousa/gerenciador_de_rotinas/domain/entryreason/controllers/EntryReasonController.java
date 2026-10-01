package com.acsousa.gerenciador_de_rotinas.domain.entryreason.controllers;

import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.records.EntryReasonUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.services.EntryReasonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping({"/api/v1/entry-reasons", "/entry-reasons"})
@RequiredArgsConstructor
@Tag(name = "Motivos de Lançamento", description = "Endpoints para gerenciamento cadastral de motivos de lançamentos")
public class EntryReasonController {
    private final EntryReasonService entryReasonService;

    @Operation(summary = "Criar motivo de lançamento", description = "Cadastra um novo motivo de lançamento com validação de duplicidade")
    @ApiResponse(responseCode = "201", description = "Motivo de lançamento cadastrado com sucesso")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada ou descrição duplicada")
    @PostMapping
    public ResponseEntity<EntryReasonResponseRecord> create(@Valid @RequestBody EntryReasonCreateRecord createRecord) {
        EntryReasonResponseRecord created = entryReasonService.create(createRecord);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Atualizar motivo de lançamento", description = "Edita as informações de um motivo de lançamento existente")
    @ApiResponse(responseCode = "200", description = "Motivo de lançamento atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Motivo de lançamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada ou descrição duplicada")
    @PutMapping("/{id}")
    public ResponseEntity<EntryReasonResponseRecord> update(
            @PathVariable(value = "id") Long id,
            @Valid @RequestBody EntryReasonUpdateRecord updateRecord) {
        return ResponseEntity.ok(entryReasonService.update(id, updateRecord));
    }

    @Operation(summary = "Buscar motivo de lançamento por ID", description = "Retorna os detalhes de um motivo de lançamento específico")
    @ApiResponse(responseCode = "200", description = "Dados do motivo de lançamento recuperados com sucesso")
    @ApiResponse(responseCode = "404", description = "Motivo de lançamento não encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<EntryReasonResponseRecord> findById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(entryReasonService.findById(id));
    }

    @Operation(summary = "Listar motivos de lançamento paginado", description = "Retorna uma lista paginada de motivos de lançamentos")
    @ApiResponse(responseCode = "200", description = "Página de motivos de lançamento recuperada com sucesso")
    @GetMapping
    public ResponseEntity<Page<EntryReasonResponseRecord>> findAll(
            @PageableDefault(page = 0, size = 10, sort = "description", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(entryReasonService.findAll(pageable));
    }

    @Operation(summary = "Listar motivos de lançamento ativos", description = "Retorna uma lista simples não-paginada de motivos de lançamento ativos para seletores")
    @ApiResponse(responseCode = "200", description = "Lista de motivos de lançamento ativos recuperada com sucesso")
    @GetMapping("/active")
    public ResponseEntity<List<EntryReasonResponseRecord>> findAllActive() {
        return ResponseEntity.ok(entryReasonService.findAllActive());
    }

    @Operation(summary = "Alternar status do motivo de lançamento", description = "Alterna o status entre ACTIVE e INACTIVE com validação de vínculo financeiro")
    @ApiResponse(responseCode = "200", description = "Status alterado com sucesso")
    @ApiResponse(responseCode = "404", description = "Motivo de lançamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Não é possível alterar o status pois há lançamentos vinculados")
    @PatchMapping("/{id}/status")
    public ResponseEntity<EntryReasonResponseRecord> toggleStatus(
            @PathVariable(value = "id") Long id,
            @RequestParam(value = "userIdEdit", required = false) Long userIdEdit) {
        return ResponseEntity.ok(entryReasonService.toggleStatus(id, userIdEdit));
    }

    @Operation(summary = "Excluir motivo de lançamento", description = "Remove um motivo de lançamento com validação de integridade referencial")
    @ApiResponse(responseCode = "204", description = "Motivo de lançamento removido com sucesso")
    @ApiResponse(responseCode = "404", description = "Motivo de lançamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Não é possível excluir pois há lançamentos vinculados")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long id) {
        entryReasonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
