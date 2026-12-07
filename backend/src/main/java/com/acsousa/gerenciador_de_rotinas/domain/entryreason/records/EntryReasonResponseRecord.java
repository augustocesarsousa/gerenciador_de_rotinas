package com.acsousa.gerenciador_de_rotinas.domain.entryreason.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Representação detalhada de um motivo de lançamento")
public record EntryReasonResponseRecord(
    @Schema(description = "Identificador único do motivo de lançamento", example = "1")
    Long id,

    @Schema(description = "Descrição do motivo de lançamento", example = "Energia Elétrica")
    String description,

    @Schema(description = "Status do motivo de lançamento", example = "ACTIVE")
    EntityStatus status,

    @Schema(description = "Data e hora de criação do cadastro", example = "2026-01-01T00:00:00Z")
    Instant createdAt,

    @Schema(description = "Data e hora da última atualização do cadastro", example = "2026-01-01T00:00:00Z")
    Instant updatedAt,

    @Schema(description = "ID do usuário da última edição", example = "1")
    Long userIdEdit
) {
    public static EntryReasonResponseRecord fromEntity(EntryReasonModel entity) {
        if (entity == null) {
            return null;
        }
        return new EntryReasonResponseRecord(
            entity.getId(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getUserIdEdit()
        );
    }
}
