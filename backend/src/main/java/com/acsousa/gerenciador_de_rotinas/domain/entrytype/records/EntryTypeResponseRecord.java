package com.acsousa.gerenciador_de_rotinas.domain.entrytype.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Representação detalhada de um tipo de lançamento")
public record EntryTypeResponseRecord(
    @Schema(description = "Identificador único do tipo de lançamento", example = "1")
    Long id,

    @Schema(description = "Descrição do tipo de lançamento", example = "Doação")
    String description,

    @Schema(description = "Status do tipo de lançamento", example = "ACTIVE")
    EntityStatus status,

    @Schema(description = "Data e hora de criação do cadastro", example = "2026-01-01T00:00:00Z")
    Instant createdAt,

    @Schema(description = "Data e hora da última atualização do cadastro", example = "2026-01-01T00:00:00Z")
    Instant updatedAt,

    @Schema(description = "ID do usuário da última edição", example = "1")
    Long userIdEdit
) {
    public static EntryTypeResponseRecord fromEntity(EntryTypeModel entity) {
        if (entity == null) {
            return null;
        }
        return new EntryTypeResponseRecord(
            entity.getId(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getUserIdEdit()
        );
    }
}
