package com.acsousa.gerenciador_de_rotinas.domain.financialentry.specifications;

import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.DateFilterType;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.models.FinancialEntryModel;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryFilterRecord;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class FinancialEntrySpecification {

    public static Specification<FinancialEntryModel> fromFilter(FinancialEntryFilterRecord filter) {
        return (root, query, cb) -> {
            if (query != null && Long.class != query.getResultType() && long.class != query.getResultType()) {
                root.fetch("bankAccount", JoinType.LEFT);
                root.fetch("person", JoinType.LEFT);
                root.fetch("paymentMethod", JoinType.LEFT);
                root.fetch("entryType", JoinType.LEFT);
                root.fetch("entryReason", JoinType.LEFT);
                root.fetch("project", JoinType.LEFT);
                query.distinct(true);
            }

            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            String dateField = (filter.dateType() == DateFilterType.COMPETENCE) ? "competencyDate" : "paymentDate";
            if (filter.startDate() != null && filter.endDate() != null) {
                predicates.add(cb.between(root.get(dateField), filter.startDate(), filter.endDate()));
            } else if (filter.startDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get(dateField), filter.startDate()));
            } else if (filter.endDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get(dateField), filter.endDate()));
            }

            if (filter.bankAccountId() != null) {
                predicates.add(cb.equal(root.get("bankAccount").get("id"), filter.bankAccountId()));
            }

            if (filter.personId() != null) {
                predicates.add(cb.equal(root.get("person").get("id"), filter.personId()));
            }

            if (filter.paymentMethodId() != null) {
                predicates.add(cb.equal(root.get("paymentMethod").get("id"), filter.paymentMethodId()));
            }

            if (filter.entryTypeId() != null) {
                predicates.add(cb.equal(root.get("entryType").get("id"), filter.entryTypeId()));
            }

            if (filter.entryReasonId() != null) {
                predicates.add(cb.equal(root.get("entryReason").get("id"), filter.entryReasonId()));
            }

            if (filter.projectId() != null) {
                predicates.add(cb.equal(root.get("project").get("id"), filter.projectId()));
            }

            if (filter.operationType() != null) {
                predicates.add(cb.equal(root.get("operationType"), filter.operationType()));
            }

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }

            if (StringUtils.hasText(filter.documentNumber())) {
                predicates.add(cb.like(cb.lower(root.get("documentNumber")), "%" + filter.documentNumber().trim().toLowerCase() + "%"));
            }

            if (StringUtils.hasText(filter.description())) {
                predicates.add(cb.like(cb.lower(root.get("description")), "%" + filter.description().trim().toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
