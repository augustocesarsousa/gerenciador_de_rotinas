package com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums;

import com.acsousa.gerenciador_de_rotinas.common.enums.DescribableEnum;
import lombok.Getter;

@Getter
public enum FinancialEntryStatus implements DescribableEnum {
    CONFIRMED("Confirmado"),
    CANCELLED("Cancelado");

    private final String description;

    FinancialEntryStatus(String description) {
        this.description = description;
    }

    @Override
    public String getDescription() {
        return this.description;
    }
}
