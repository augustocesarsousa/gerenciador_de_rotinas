package com.acsousa.gerenciador_de_rotinas.domain.project.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Representação detalhada de um projeto ou convênio")
public record ProjectResponseRecord(
    @Schema(description = "Identificador único do projeto ou convênio", example = "1")
    Long id,

    @Schema(description = "Descrição do projeto ou convênio", example = "Edital FNAS 2026")
    String description,

    @Schema(description = "Status do projeto ou convênio", example = "ACTIVE")
    EntityStatus status,

    @Schema(description = "Data e hora de criação do cadastro", example = "2026-01-01T00:00:00Z")
    Instant createdAt,

    @Schema(description = "Data e hora da última atualização do cadastro", example = "2026-01-01T00:00:00Z")
    Instant updatedAt,

    @Schema(description = "ID do usuário da última edição", example = "1")
    Long userIdEdit
) {
    public static ProjectResponseRecord fromEntity(ProjectModel entity) {
        if (entity == null) {
            return null;
        }
        return new ProjectResponseRecord(
            entity.getId(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getUserIdEdit()
        );
    }
}
