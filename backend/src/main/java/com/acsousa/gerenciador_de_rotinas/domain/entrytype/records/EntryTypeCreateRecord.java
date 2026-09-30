package com.acsousa.gerenciador_de_rotinas.domain.entrytype.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro de um novo tipo de lançamento")
public record EntryTypeCreateRecord(
    @Schema(description = "Descrição do tipo de lançamento", example = "Doação")
    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 100, message = "Descrição deve ter no máximo 100 caracteres")
    String description,

    @Schema(description = "ID do usuário responsável pelo cadastro", example = "1")
    @NotNull(message = "ID do usuário é obrigatório")
    Long userIdEdit
) {
    public EntryTypeModel toEntity() {
        EntryTypeModel entity = new EntryTypeModel();
        entity.setDescription(this.description != null ? this.description.trim() : null);
        entity.setStatus(EntityStatus.ACTIVE);
        entity.setUserIdEdit(this.userIdEdit);
        return entity;
    }
}
