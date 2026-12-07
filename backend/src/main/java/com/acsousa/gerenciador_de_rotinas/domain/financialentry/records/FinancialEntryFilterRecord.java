package com.acsousa.gerenciador_de_rotinas.domain.financialentry.records;

import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.DateFilterType;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.FinancialEntryStatus;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.OperationType;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Schema(description = "Filtro para consulta avançada de lançamentos financeiros")
public record FinancialEntryFilterRecord(
    @Schema(description = "Data inicial para o período", example = "2025-01-01")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate startDate,

    @Schema(description = "Data final para o período", example = "2025-01-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate endDate,

    @Schema(description = "Critério de data (PAYMENT para data de pagamento, COMPETENCE para competência)", example = "PAYMENT")
    DateFilterType dateType,

    @Schema(description = "Identificador da conta bancária", example = "1")
    Long bankAccountId,

    @Schema(description = "Identificador da pessoa (cliente/fornecedor)", example = "1")
    Long personId,

    @Schema(description = "Identificador da forma de pagamento", example = "1")
    Long paymentMethodId,

    @Schema(description = "Identificador do tipo de lançamento", example = "1")
    Long entryTypeId,

    @Schema(description = "Identificador do motivo do lançamento", example = "1")
    Long entryReasonId,

    @Schema(description = "Identificador do projeto vinculado", example = "1")
    Long projectId,

    @Schema(description = "Tipo de operação financeira (CREDIT ou DEBIT)", example = "DEBIT")
    OperationType operationType,

    @Schema(description = "Status do lançamento financeiro (CONFIRMED ou CANCELLED)", example = "CONFIRMED")
    FinancialEntryStatus status,

    @Schema(description = "Número do documento / comprovante", example = "NF-10293")
    String documentNumber,

    @Schema(description = "Texto contido na descrição", example = "Material de escritório")
    String description
) {
}
