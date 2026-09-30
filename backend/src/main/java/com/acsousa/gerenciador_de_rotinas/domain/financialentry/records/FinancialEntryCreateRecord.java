package com.acsousa.gerenciador_de_rotinas.domain.financialentry.records;

import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.models.BankAccountModel;
import com.acsousa.gerenciador_de_rotinas.domain.entryreason.models.EntryReasonModel;
import com.acsousa.gerenciador_de_rotinas.domain.entrytype.models.EntryTypeModel;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.FinancialEntryStatus;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.OperationType;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import com.acsousa.gerenciador_de_rotinas.domain.paymentmethod.models.PaymentMethodModel;
import com.acsousa.gerenciador_de_rotinas.domain.person.models.PersonModel;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Dados para cadastro de um novo lançamento financeiro no fluxo de caixa")
public record FinancialEntryCreateRecord(
    @Schema(description = "Tipo de operação (CREDIT para entrada ou DEBIT para saída)", example = "CREDIT")
    @NotNull(message = "Tipo de operação é obrigatório")
    OperationType operationType,

    @Schema(description = "ID da conta bancária de movimentação", example = "1")
    @NotNull(message = "Conta bancária é obrigatória")
    Long bankAccountId,

    @Schema(description = "ID da pessoa favorecida/pagadora", example = "1")
    @NotNull(message = "Pessoa favorecida/pagadora é obrigatória")
    Long personId,

    @Schema(description = "ID da forma de pagamento", example = "1")
    @NotNull(message = "Forma de pagamento é obrigatória")
    Long paymentMethodId,

    @Schema(description = "ID do tipo de lançamento (categoria macro)", example = "1")
    @NotNull(message = "Tipo de lançamento é obrigatório")
    Long entryTypeId,

    @Schema(description = "ID do motivo de lançamento (subcategoria analítica)", example = "1")
    @NotNull(message = "Motivo de lançamento é obrigatório")
    Long entryReasonId,

    @Schema(description = "ID do projeto ou convênio vinculado (opcional)", example = "1")
    Long projectId,

    @Schema(description = "Valor monetário do lançamento (estritamente positivo)", example = "150.00")
    @NotNull(message = "Valor é obrigatório")
    @Positive(message = "Valor deve ser maior que zero")
    @DecimalMin(value = "0.01", message = "Valor mínimo permitido é 0.01")
    BigDecimal amount,

    @Schema(description = "Data de efetivação bancária (pagamento/recebimento)", example = "2026-02-15")
    @NotNull(message = "Data de efetivação bancária é obrigatória")
    LocalDate paymentDate,

    @Schema(description = "Data do fato gerador (competência)", example = "2026-02-01")
    @NotNull(message = "Data de competência é obrigatória")
    LocalDate competenceDate,

    @Schema(description = "Número do documento comprobatório (NF, recibo, comprovante)", example = "NF-12345")
    @Size(max = 60, message = "Número do documento deve ter no máximo 60 caracteres")
    String documentNumber,

    @Schema(description = "Descrição detalhada do lançamento", example = "Doação referente à campanha beneficente")
    @Size(max = 255, message = "Descrição deve ter no máximo 255 caracteres")
    String description,

    @Schema(description = "ID do usuário responsável pelo cadastro", example = "1")
    @NotNull(message = "ID do usuário é obrigatório")
    Long userIdEdit
) {
    public FinancialEntryModel toEntity(
            BankAccountModel bankAccount,
            PersonModel person,
            PaymentMethodModel paymentMethod,
            EntryTypeModel entryType,
            EntryReasonModel entryReason,
            ProjectModel project
    ) {
        FinancialEntryModel entity = new FinancialEntryModel();
        entity.setOperationType(this.operationType);
        entity.setBankAccount(bankAccount);
        entity.setPerson(person);
        entity.setPaymentMethod(paymentMethod);
        entity.setEntryType(entryType);
        entity.setEntryReason(entryReason);
        entity.setProject(project);
        entity.setAmount(this.amount);
        entity.setPaymentDate(this.paymentDate);
        entity.setCompetenceDate(this.competenceDate);
        entity.setDocumentNumber(this.documentNumber != null && !this.documentNumber.isBlank() ? this.documentNumber.trim() : null);
        entity.setDescription(this.description != null && !this.description.isBlank() ? this.description.trim() : null);
        entity.setStatus(FinancialEntryStatus.CONFIRMED);
        entity.setUserIdEdit(this.userIdEdit);
        return entity;
    }
}
