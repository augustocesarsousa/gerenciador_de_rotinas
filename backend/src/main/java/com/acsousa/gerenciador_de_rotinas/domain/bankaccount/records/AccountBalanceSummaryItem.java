package com.acsousa.gerenciador_de_rotinas.domain.bankaccount.records;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Item de sumário contendo dados resumidos e saldo da conta bancária")
public record AccountBalanceSummaryItem(
    @Schema(description = "Identificador único da conta bancária", example = "1")
    Long id,

    @Schema(description = "Descrição ou nome da conta bancária", example = "Conta Principal - Bradesco")
    String description,

    @Schema(description = "Saldo atual da conta bancária", example = "15430.50")
    BigDecimal currentBalance
) {
}

