package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.controllers;

import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records.PaymentMethodUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.services.PaymentMethodService;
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
@RequestMapping({ "/payment-methods" })
@RequiredArgsConstructor
@Tag(name = "Formas de Pagamento", description = "Endpoints para gerenciamento cadastral de formas de pagamento")
public class PaymentMethodController {
    private final PaymentMethodService paymentMethodService;

    @Operation(summary = "Criar forma de pagamento", description = "Cadastra uma nova forma de pagamento com validação de duplicidade")
    @ApiResponse(responseCode = "201", description = "Forma de pagamento cadastrada com sucesso")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada ou descrição duplicada")
    @PostMapping
    public ResponseEntity<PaymentMethodResponseRecord> create(
            @Valid @RequestBody PaymentMethodCreateRecord createRecord) {
        PaymentMethodResponseRecord created = paymentMethodService.create(createRecord);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Atualizar forma de pagamento", description = "Edita as informações de uma forma de pagamento existente")
    @ApiResponse(responseCode = "200", description = "Forma de pagamento atualizada com sucesso")
    @ApiResponse(responseCode = "404", description = "Forma de pagamento não encontrada")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada ou descrição duplicada")
    @PutMapping("/{id}")
    public ResponseEntity<PaymentMethodResponseRecord> update(
            @PathVariable(value = "id") Long id,
            @Valid @RequestBody PaymentMethodUpdateRecord updateRecord) {
        return ResponseEntity.ok(paymentMethodService.update(id, updateRecord));
    }

    @Operation(summary = "Buscar forma de pagamento por ID", description = "Retorna os detalhes de uma forma de pagamento específica")
    @ApiResponse(responseCode = "200", description = "Dados da forma de pagamento recuperados com sucesso")
    @ApiResponse(responseCode = "404", description = "Forma de pagamento não encontrada")
    @GetMapping("/{id}")
    public ResponseEntity<PaymentMethodResponseRecord> findById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(paymentMethodService.findById(id));
    }

    @Operation(summary = "Listar formas de pagamento paginado", description = "Retorna uma lista paginada de formas de pagamento")
    @ApiResponse(responseCode = "200", description = "Página de formas de pagamento recuperada com sucesso")
    @GetMapping
    public ResponseEntity<Page<PaymentMethodResponseRecord>> findAll(
            @PageableDefault(page = 0, size = 10, sort = "description", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(paymentMethodService.findAll(pageable));
    }

    @Operation(summary = "Listar formas de pagamento ativas", description = "Retorna uma lista simples não-paginada de formas de pagamento ativas para seletores")
    @ApiResponse(responseCode = "200", description = "Lista de formas de pagamento ativas recuperada com sucesso")
    @GetMapping("/active")
    public ResponseEntity<List<PaymentMethodResponseRecord>> findAllActive() {
        return ResponseEntity.ok(paymentMethodService.findAllActive());
    }

    @Operation(summary = "Alternar status da forma de pagamento", description = "Alterna o status entre ACTIVE e INACTIVE com validação de vínculo financeiro")
    @ApiResponse(responseCode = "200", description = "Status alterado com sucesso")
    @ApiResponse(responseCode = "404", description = "Forma de pagamento não encontrada")
    @ApiResponse(responseCode = "422", description = "Não é possível alterar o status pois há lançamentos vinculados")
    @PatchMapping("/{id}/status")
    public ResponseEntity<PaymentMethodResponseRecord> toggleStatus(
            @PathVariable(value = "id") Long id,
            @RequestParam(value = "userIdEdit", required = false) Long userIdEdit) {
        return ResponseEntity.ok(paymentMethodService.toggleStatus(id, userIdEdit));
    }

    @Operation(summary = "Excluir forma de pagamento", description = "Remove uma forma de pagamento com validação de integridade referencial")
    @ApiResponse(responseCode = "204", description = "Forma de pagamento removida com sucesso")
    @ApiResponse(responseCode = "404", description = "Forma de pagamento não encontrada")
    @ApiResponse(responseCode = "422", description = "Não é possível excluir pois há lançamentos vinculados")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long id) {
        paymentMethodService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
