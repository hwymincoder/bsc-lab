package vn.bsclab.collection.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vn.bsclab.collection.enums.CustomerType;
import vn.bsclab.collection.enums.DebtType;
import vn.bsclab.collection.enums.Priority;
import vn.bsclab.collection.enums.RecoveryStage;

/** Hồ sơ nợ của một khách hàng. */
@Entity
@Table(name = "case_file")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CaseFile {

    @Id
    private String caseId;

    private String customerName;

    @Enumerated(EnumType.STRING)
    private CustomerType customerType;

    private String cif;

    @Enumerated(EnumType.STRING)
    private DebtType debtType;

    private int loanCount;

    @Enumerated(EnumType.STRING)
    private RecoveryStage recoveryStage;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    private String phone;

    /** Tài khoản của cán bộ phụ trách chính; null nghĩa là chưa giao. */
    private String officerUsername;

    private String officerName;

    private String unitCode;

    private BigDecimal totalOutstanding;

    private BigDecimal overduePrincipal;

    private int maxDpd;

    private Instant lastContactAt;

    @Version
    private long rowVersion;

    public boolean isClosed() {
        return recoveryStage == RecoveryStage.CLOSED;
    }

    public void markContacted(Instant at) {
        this.lastContactAt = at;
    }
}
