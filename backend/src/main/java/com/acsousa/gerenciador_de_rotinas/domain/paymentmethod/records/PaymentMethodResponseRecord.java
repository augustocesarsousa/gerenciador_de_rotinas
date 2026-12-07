package com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Representação detalhada de uma forma de pagamento")
public record PaymentMethodResponseRecord(
    @Schema(description = "Identificador único da forma de pagamento", example = "1")
    Long id,

    @Schema(description = "Descrição da forma de pagamento", example = "Pix")
    String description,

    @Schema(description = "Status da forma de pagamento", example = "ACTIVE")
    EntityStatus status,

    @Schema(description = "Data e hora de criação do cadastro", example = "2026-01-01T00:00:00Z")
    Instant createdAt,

    @Schema(description = "Data e hora da última atualização do cadastro", example = "2026-01-01T00:00:00Z")
    Instant updatedAt,

    @Schema(description = "ID do usuário da última edição", example = "1")
    Long userIdEdit
) {
    public static PaymentMethodResponseRecord fromEntity(PaymentMethodModel entity) {
        if (entity == null) {
            return null;
        }
        return new PaymentMethodResponseRecord(
            entity.getId(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getUserIdEdit()
        );
    }
}
