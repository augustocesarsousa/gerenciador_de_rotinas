package com.acsousa.gerenciador_de_rotinas.domain.entryreason.records;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro de um novo motivo de lançamento")
public record EntryReasonCreateRecord(
    @Schema(description = "Descrição do motivo de lançamento", example = "Energia Elétrica")
    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 100, message = "Descrição deve ter no máximo 100 caracteres")
    String description,

    @Schema(description = "ID do usuário responsável pelo cadastro", example = "1")
    @NotNull(message = "ID do usuário é obrigatório")
    Long userIdEdit
) {
    public EntryReasonModel toEntity() {
        EntryReasonModel entity = new EntryReasonModel();
        entity.setDescription(this.description != null ? this.description.trim() : null);
        entity.setStatus(EntityStatus.ACTIVE);
        entity.setUserIdEdit(this.userIdEdit);
        return entity;
    }
}
