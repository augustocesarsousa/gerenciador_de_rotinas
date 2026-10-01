package com.acsousa.gerenciador_de_rotinas.domain.project.controllers;

import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.records.ProjectUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.project.services.ProjectService;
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
@RequestMapping({"/api/v1/projects", "/projects"})
@RequiredArgsConstructor
@Tag(name = "Projetos", description = "Endpoints para gerenciamento cadastral de projetos")
public class ProjectController {
    private final ProjectService projectService;

    @Operation(summary = "Criar projeto", description = "Cadastra um novo projeto com validação de duplicidade")
    @ApiResponse(responseCode = "201", description = "Projeto cadastrado com sucesso")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada ou descrição duplicada")
    @PostMapping
    public ResponseEntity<ProjectResponseRecord> create(@Valid @RequestBody ProjectCreateRecord createRecord) {
        ProjectResponseRecord created = projectService.create(createRecord);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Atualizar projeto", description = "Edita as informações de um projeto existente")
    @ApiResponse(responseCode = "200", description = "Projeto atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Projeto não encontrado")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada ou descrição duplicada")
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseRecord> update(
            @PathVariable(value = "id") Long id,
            @Valid @RequestBody ProjectUpdateRecord updateRecord) {
        return ResponseEntity.ok(projectService.update(id, updateRecord));
    }

    @Operation(summary = "Buscar projeto por ID", description = "Retorna os detalhes de um projeto específico")
    @ApiResponse(responseCode = "200", description = "Dados do projeto recuperados com sucesso")
    @ApiResponse(responseCode = "404", description = "Projeto não encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseRecord> findById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(projectService.findById(id));
    }

    @Operation(summary = "Listar projetos paginado", description = "Retorna uma lista paginada de projetos")
    @ApiResponse(responseCode = "200", description = "Página de projetos recuperada com sucesso")
    @GetMapping
    public ResponseEntity<Page<ProjectResponseRecord>> findAll(
            @PageableDefault(page = 0, size = 10, sort = "description", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(projectService.findAll(pageable));
    }

    @Operation(summary = "Listar projetos ativos", description = "Retorna uma lista simples não-paginada de projetos ativos para seletores")
    @ApiResponse(responseCode = "200", description = "Lista de projetos ativos recuperada com sucesso")
    @GetMapping("/active")
    public ResponseEntity<List<ProjectResponseRecord>> findAllActive() {
        return ResponseEntity.ok(projectService.findAllActive());
    }

    @Operation(summary = "Alternar status do projeto", description = "Alterna o status entre ACTIVE e INACTIVE com validação de vínculo financeiro")
    @ApiResponse(responseCode = "200", description = "Status alterado com sucesso")
    @ApiResponse(responseCode = "404", description = "Projeto não encontrado")
    @ApiResponse(responseCode = "422", description = "Não é possível alterar o status pois há lançamentos vinculados")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ProjectResponseRecord> toggleStatus(
            @PathVariable(value = "id") Long id,
            @RequestParam(value = "userIdEdit", required = false) Long userIdEdit) {
        return ResponseEntity.ok(projectService.toggleStatus(id, userIdEdit));
    }

    @Operation(summary = "Excluir projeto", description = "Remove um projeto com validação de integridade referencial")
    @ApiResponse(responseCode = "204", description = "Projeto removido com sucesso")
    @ApiResponse(responseCode = "404", description = "Projeto não encontrado")
    @ApiResponse(responseCode = "422", description = "Não é possível excluir pois há lançamentos vinculados")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
