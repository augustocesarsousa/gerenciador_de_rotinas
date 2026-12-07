package com.acsousa.gerenciador_de_rotinas.domain.bankaccount.repositories;

import com.acsousa.gerenciador_de_rotinas.common.enums.EntityStatus;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.models.BankAccountModel;
import com.acsousa.gerenciador_de_rotinas.domain.bankaccount.records.AccountBalanceSummaryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccountModel, Long>, JpaSpecificationExecutor<BankAccountModel> {
    boolean existsByBankIdAndAgencyNumberAndAccountNumberAndStatus(
        Long bankId, String agencyNumber, String accountNumber, EntityStatus status
    );

    boolean existsByBankIdAndAgencyNumberAndAccountNumberAndStatusAndIdNot(
        Long bankId, String agencyNumber, String accountNumber, EntityStatus status, Long id
    );

    boolean existsByBankId(Long bankId);

    @Query("SELECT COALESCE(SUM(b.currentBalance), 0) FROM BankAccountModel b WHERE b.status = :status")
    BigDecimal sumCurrentBalanceByStatus(@Param("status") EntityStatus status);

    @Query("""
        SELECT new com.acsousa.gerenciador_de_rotinas.domain.bankaccount.records.AccountBalanceSummaryItem(
            b.id, b.description, b.currentBalance
        )
        FROM BankAccountModel b
        WHERE b.status = :status
        ORDER BY b.description ASC
    """)
    List<AccountBalanceSummaryItem> findSummaryByStatus(@Param("status") EntityStatus status);
}
