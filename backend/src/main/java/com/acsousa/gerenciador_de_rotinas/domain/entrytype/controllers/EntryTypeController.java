package com.acsousa.gerenciador_de_rotinas.domain.entrytype.controllers;

import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.records.EntryTypeUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.services.EntryTypeService;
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
@RequestMapping({"/api/v1/entry-types", "/entry-types"})
@RequiredArgsConstructor
@Tag(name = "Tipos de Lançamento", description = "Endpoints para gerenciamento cadastral de tipos de lançamentos")
public class EntryTypeController {
    private final EntryTypeService entryTypeService;

    @Operation(summary = "Criar tipo de lançamento", description = "Cadastra um novo tipo de lançamento com validação de duplicidade")
    @ApiResponse(responseCode = "201", description = "Tipo de lançamento cadastrado com sucesso")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada ou descrição duplicada")
    @PostMapping
    public ResponseEntity<EntryTypeResponseRecord> create(@Valid @RequestBody EntryTypeCreateRecord createRecord) {
        EntryTypeResponseRecord created = entryTypeService.create(createRecord);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Atualizar tipo de lançamento", description = "Edita as informações de um tipo de lançamento existente")
    @ApiResponse(responseCode = "200", description = "Tipo de lançamento atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Tipo de lançamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada ou descrição duplicada")
    @PutMapping("/{id}")
    public ResponseEntity<EntryTypeResponseRecord> update(
            @PathVariable(value = "id") Long id,
            @Valid @RequestBody EntryTypeUpdateRecord updateRecord) {
        return ResponseEntity.ok(entryTypeService.update(id, updateRecord));
    }

    @Operation(summary = "Buscar tipo de lançamento por ID", description = "Retorna os detalhes de um tipo de lançamento específico")
    @ApiResponse(responseCode = "200", description = "Dados do tipo de lançamento recuperados com sucesso")
    @ApiResponse(responseCode = "404", description = "Tipo de lançamento não encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<EntryTypeResponseRecord> findById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(entryTypeService.findById(id));
    }

    @Operation(summary = "Listar tipos de lançamento paginado", description = "Retorna uma lista paginada de tipos de lançamentos")
    @ApiResponse(responseCode = "200", description = "Página de tipos de lançamento recuperada com sucesso")
    @GetMapping
    public ResponseEntity<Page<EntryTypeResponseRecord>> findAll(
            @PageableDefault(page = 0, size = 10, sort = "description", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(entryTypeService.findAll(pageable));
    }

    @Operation(summary = "Listar tipos de lançamento ativos", description = "Retorna uma lista simples não-paginada de tipos de lançamentos ativos para seletores")
    @ApiResponse(responseCode = "200", description = "Lista de tipos de lançamento ativos recuperada com sucesso")
    @GetMapping("/active")
    public ResponseEntity<List<EntryTypeResponseRecord>> findAllActive() {
        return ResponseEntity.ok(entryTypeService.findAllActive());
    }

    @Operation(summary = "Alternar status do tipo de lançamento", description = "Alterna o status entre ACTIVE e INACTIVE com validação de vínculo financeiro")
    @ApiResponse(responseCode = "200", description = "Status alterado com sucesso")
    @ApiResponse(responseCode = "404", description = "Tipo de lançamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Não é possível alterar o status pois há lançamentos vinculados")
    @PatchMapping("/{id}/status")
    public ResponseEntity<EntryTypeResponseRecord> toggleStatus(
            @PathVariable(value = "id") Long id,
            @RequestParam(value = "userIdEdit", required = false) Long userIdEdit) {
        return ResponseEntity.ok(entryTypeService.toggleStatus(id, userIdEdit));
    }

    @Operation(summary = "Excluir tipo de lançamento", description = "Remove um tipo de lançamento com validação de integridade referencial")
    @ApiResponse(responseCode = "204", description = "Tipo de lançamento removido com sucesso")
    @ApiResponse(responseCode = "404", description = "Tipo de lançamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Não é possível excluir pois há lançamentos vinculados")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long id) {
        entryTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
