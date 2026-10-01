package com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tipo de data utilizado para filtrar lançamentos financeiros")
public enum DateFilterType {
    @Schema(description = "Data de Pagamento / Liquidação")
    PAYMENT,

    @Schema(description = "Data de Competência")
    COMPETENCE
}
