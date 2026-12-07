package com.acsousa.gerenciador_de_rotinas.domain.project.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro de um novo projeto ou convênio")
public record ProjectCreateRecord(
    @Schema(description = "Descrição do projeto ou convênio", example = "Edital FNAS 2026")
    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 100, message = "Descrição deve ter no máximo 100 caracteres")
    String description,

    @Schema(description = "ID do usuário responsável pelo cadastro", example = "1")
    @NotNull(message = "ID do usuário é obrigatório")
    Long userIdEdit
) {
    public ProjectModel toEntity() {
        ProjectModel entity = new ProjectModel();
        entity.setDescription(this.description != null ? this.description.trim() : null);
        entity.setStatus(EntityStatus.ACTIVE);
        entity.setUserIdEdit(this.userIdEdit);
        return entity;
    }
}
