package com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories;

import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.FinancialEntryStatus;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FinancialEntryRepository extends JpaRepository<FinancialEntryModel, Long>, JpaSpecificationExecutor<FinancialEntryModel> {
    boolean existsByPaymentMethodId(Long paymentMethodId);

    boolean existsByEntryTypeId(Long entryTypeId);

    boolean existsByEntryReasonId(Long entryReasonId);

    boolean existsByProjectId(Long projectId);

    boolean existsByBankAccountId(Long bankAccountId);

    boolean existsByPersonId(Long personId);

    boolean existsByBankAccountIdAndStatus(Long bankAccountId, FinancialEntryStatus status);
}
