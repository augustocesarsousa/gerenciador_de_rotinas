package com.acsousa.gerenciador_de_rotinas.domain.financialentry.records;

import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.FinancialEntryStatus;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.OperationType;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Representação detalhada dos dados de um lançamento financeiro")
public record FinancialEntryResponseRecord(
    @Schema(description = "Identificador único do lançamento", example = "1")
    Long id,

    @Schema(description = "Tipo de operação (CREDIT ou DEBIT)", example = "CREDIT")
    OperationType operationType,

    @Schema(description = "Descrição do tipo de operação", example = "Crédito")
    String operationTypeDescription,

    @Schema(description = "ID da conta bancária vinculada", example = "1")
    Long bankAccountId,

    @Schema(description = "Descrição/identificação da conta bancária", example = "Conta Principal - Bradesco")
    String bankAccountDescription,

    @Schema(description = "ID da pessoa favorecida/pagadora", example = "1")
    Long personId,

    @Schema(description = "Nome da pessoa favorecida/pagadora", example = "João da Silva")
    String personName,

    @Schema(description = "ID da forma de pagamento", example = "1")
    Long paymentMethodId,

    @Schema(description = "Descrição da forma de pagamento", example = "Pix")
    String paymentMethodDescription,

    @Schema(description = "ID do tipo de lançamento", example = "1")
    Long entryTypeId,

    @Schema(description = "Descrição do tipo de lançamento", example = "Doação")
    String entryTypeDescription,

    @Schema(description = "ID do motivo de lançamento", example = "1")
    Long entryReasonId,

    @Schema(description = "Descrição do motivo de lançamento", example = "Doação Pessoa Física")
    String entryReasonDescription,

    @Schema(description = "ID do projeto vinculado (se houver)", example = "1")
    Long projectId,

    @Schema(description = "Descrição do projeto vinculado", example = "Edital FNAS 2026")
    String projectDescription,

    @Schema(description = "Valor do lançamento", example = "150.00")
    BigDecimal amount,

    @Schema(description = "Data de efetivação bancária", example = "2026-02-15")
    LocalDate paymentDate,

    @Schema(description = "Data do fato gerador (competência)", example = "2026-02-01")
    LocalDate competenceDate,

    @Schema(description = "Número do documento comprobatório", example = "NF-12345")
    String documentNumber,

    @Schema(description = "Descrição detalhada do lançamento", example = "Doação referente à campanha beneficente")
    String description,

    @Schema(description = "Status do lançamento (CONFIRMED / CANCELLED)", example = "CONFIRMED")
    FinancialEntryStatus status,

    @Schema(description = "Descrição do status do lançamento", example = "Confirmado")
    String statusDescription,

    @Schema(description = "Data e hora de criação do cadastro", example = "2026-01-01T00:00:00Z")
    Instant createdAt,

    @Schema(description = "Data e hora da última atualização do cadastro", example = "2026-01-01T00:00:00Z")
    Instant updatedAt,

    @Schema(description = "ID do usuário da última edição", example = "1")
    Long userIdEdit
) {
    public static FinancialEntryResponseRecord fromEntity(FinancialEntryModel entity) {
        if (entity == null) {
            return null;
        }
        return new FinancialEntryResponseRecord(
            entity.getId(),
            entity.getOperationType(),
            entity.getOperationType() != null ? entity.getOperationType().getDescription() : null,
            entity.getBankAccount() != null ? entity.getBankAccount().getId() : null,
            entity.getBankAccount() != null ? entity.getBankAccount().getDescription() : null,
            entity.getPerson() != null ? entity.getPerson().getId() : null,
            entity.getPerson() != null ? entity.getPerson().getName() : null,
            entity.getPaymentMethod() != null ? entity.getPaymentMethod().getId() : null,
            entity.getPaymentMethod() != null ? entity.getPaymentMethod().getDescription() : null,
            entity.getEntryType() != null ? entity.getEntryType().getId() : null,
            entity.getEntryType() != null ? entity.getEntryType().getDescription() : null,
            entity.getEntryReason() != null ? entity.getEntryReason().getId() : null,
            entity.getEntryReason() != null ? entity.getEntryReason().getDescription() : null,
            entity.getProject() != null ? entity.getProject().getId() : null,
            entity.getProject() != null ? entity.getProject().getDescription() : null,
            entity.getAmount(),
            entity.getPaymentDate(),
            entity.getCompetenceDate(),
            entity.getDocumentNumber(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getStatus() != null ? entity.getStatus().getDescription() : null,
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getUserIdEdit()
        );
    }
}
