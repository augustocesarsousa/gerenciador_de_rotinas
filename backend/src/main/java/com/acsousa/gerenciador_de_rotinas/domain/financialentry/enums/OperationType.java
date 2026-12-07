package com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums;

import com.acsousa.gerenciador_de_rotinas.common.enums.DescribableEnum;
import lombok.Getter;

@Getter
public enum OperationType implements DescribableEnum {
    CREDIT("Crédito"),
    DEBIT("Débito");

    private final String description;

    OperationType(String description) {
        this.description = description;
    }

    @Override
    public String getDescription() {
        return this.description;
    }
}
