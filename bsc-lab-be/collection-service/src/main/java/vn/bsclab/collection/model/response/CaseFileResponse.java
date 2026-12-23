package vn.bsclab.collection.model.response;

import java.math.BigDecimal;
import java.time.Instant;
import vn.bsclab.collection.enums.CustomerType;
import vn.bsclab.collection.enums.DebtType;
import vn.bsclab.collection.enums.Priority;
import vn.bsclab.collection.enums.RecoveryStage;

public record CaseFileResponse(
        String caseId,
        String customerName,
        CustomerType customerType,
        String cif,
        DebtType debtType,
        int loanCount,
        RecoveryStage recoveryStage,
        Priority priority,
        String phone,
        String officerName,
        String unitCode,
        BigDecimal totalOutstanding,
        BigDecimal overduePrincipal,
        int maxDpd,
        Instant lastContactAt,
        long rowVersion) {
}
