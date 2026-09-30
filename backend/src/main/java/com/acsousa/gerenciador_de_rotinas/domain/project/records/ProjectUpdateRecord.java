package com.acsousa.gerenciador_de_rotinas.domain.project.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para atualização de um projeto ou convênio")
public record ProjectUpdateRecord(
    @Schema(description = "Descrição do projeto ou convênio", example = "Edital FNAS 2026")
    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 100, message = "Descrição deve ter no máximo 100 caracteres")
    String description,

    @Schema(description = "Status do projeto ou convênio", example = "ACTIVE")
    @NotNull(message = "Status é obrigatório")
    EntityStatus status,

    @Schema(description = "ID do usuário responsável pela alteração", example = "1")
    @NotNull(message = "ID do usuário é obrigatório")
    Long userIdEdit
) {
    public void updateEntity(ProjectModel entity) {
        entity.setDescription(this.description != null ? this.description.trim() : null);
        entity.setStatus(this.status);
        entity.setUserIdEdit(this.userIdEdit);
    }
}
