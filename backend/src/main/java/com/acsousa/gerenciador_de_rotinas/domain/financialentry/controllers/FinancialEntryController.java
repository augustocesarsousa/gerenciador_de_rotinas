package com.acsousa.gerenciador_de_rotinas.domain.financialentry.controllers;

import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryFilterRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.services.FinancialEntryService;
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

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping({ "/financial-entries" })
@RequiredArgsConstructor
@Tag(name = "Lançamentos Financeiros", description = "Endpoints para gerenciamento do fluxo de caixa e lançamentos financeiros")
public class FinancialEntryController {
    private final FinancialEntryService financialEntryService;

    @Operation(summary = "Criar lançamento financeiro", description = "Cadastra um novo lançamento financeiro (crédito ou débito) e atualiza atomicamente o saldo bancário")
    @ApiResponse(responseCode = "201", description = "Lançamento financeiro cadastrado com sucesso")
    @ApiResponse(responseCode = "404", description = "Entidade de relacionamento (conta, pessoa, tipo, motivo, forma ou projeto) não encontrada")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada (ex: entidade inativa, valor negativo)")
    @PostMapping
    public ResponseEntity<FinancialEntryResponseRecord> create(
            @Valid @RequestBody FinancialEntryCreateRecord createRecord) {
        FinancialEntryResponseRecord created = financialEntryService.create(createRecord);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Atualizar lançamento financeiro", description = "Atualiza os dados de um lançamento financeiro, revertendo e reaplicando saldos bancários com suporte a troca de conta")
    @ApiResponse(responseCode = "200", description = "Lançamento financeiro atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Lançamento financeiro ou entidade de relacionamento não encontrada")
    @ApiResponse(responseCode = "422", description = "Tentativa de editar lançamento cancelado ou valor inválido")
    @PutMapping("/{id}")
    public ResponseEntity<FinancialEntryResponseRecord> update(
            @PathVariable(value = "id") Long id,
            @Valid @RequestBody FinancialEntryUpdateRecord updateRecord) {
        return ResponseEntity.ok(financialEntryService.update(id, updateRecord));
    }

    @Operation(summary = "Cancelar lançamento financeiro", description = "Cancela logicamente um lançamento financeiro e realiza o estorno integral do saldo na conta bancária")
    @ApiResponse(responseCode = "200", description = "Lançamento financeiro cancelado e estornado com sucesso")
    @ApiResponse(responseCode = "404", description = "Lançamento financeiro não encontrado")
    @ApiResponse(responseCode = "422", description = "Lançamento já se encontra cancelado")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<FinancialEntryResponseRecord> cancel(
            @PathVariable(value = "id") Long id,
            @RequestParam(value = "userIdEdit", required = false) Long userIdEdit) {
        return ResponseEntity.ok(financialEntryService.cancel(id, userIdEdit));
    }

    @Operation(summary = "Buscar lançamento financeiro por ID", description = "Retorna os detalhes completos de um lançamento financeiro")
    @ApiResponse(responseCode = "200", description = "Dados do lançamento recuperados com sucesso")
    @ApiResponse(responseCode = "404", description = "Lançamento financeiro não encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<FinancialEntryResponseRecord> findById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(financialEntryService.findById(id));
    }

    @Operation(summary = "Listar lançamentos financeiros paginado", description = "Retorna uma lista paginada de lançamentos financeiros aplicando múltiplos filtros combinados e evitando N+1")
    @ApiResponse(responseCode = "200", description = "Página de lançamentos financeiros recuperada com sucesso")
    @GetMapping
    public ResponseEntity<Page<FinancialEntryResponseRecord>> findAll(
            FinancialEntryFilterRecord filter,
            @PageableDefault(size = 20, sort = "paymentDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(financialEntryService.findAll(filter, pageable));
    }
}
