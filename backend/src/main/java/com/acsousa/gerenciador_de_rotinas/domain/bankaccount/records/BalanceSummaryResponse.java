package com.acsousa.gerenciador_de_rotinas.domain.bankaccount.records;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Sumário consolidado de saldos e contas para o fluxo de caixa")
public record BalanceSummaryResponse(
    @Schema(description = "Saldo total consolidado somando todas as contas ativas", example = "58920.00")
    BigDecimal totalBalance,

    @Schema(description = "Saldo da conta selecionada ou nulo se nenhuma conta foi selecionada", example = "15430.50", nullable = true)
    BigDecimal selectedAccountBalance,

    @Schema(description = "Lista resumida de contas ativas com seus respectivos saldos atuais")
    List<AccountBalanceSummaryItem> accounts
) {
}

