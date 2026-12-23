package vn.bsclab.collection.support;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.security.oauth2.jwt.Jwt;
import vn.bsclab.collection.entity.CaseFile;
import vn.bsclab.collection.enums.ContactResult;
import vn.bsclab.collection.enums.ContactType;
import vn.bsclab.collection.enums.CustomerType;
import vn.bsclab.collection.enums.DebtType;
import vn.bsclab.collection.enums.Priority;
import vn.bsclab.collection.enums.RecoveryStage;
import vn.bsclab.collection.model.request.ContactCreateRequest;
import vn.bsclab.collection.security.CurrentUser;

/** Dữ liệu dùng chung cho unit test. */
public final class TestData {

    public static final Instant NOW = Instant.parse("2026-12-22T02:00:00Z");
    public static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    public static final String CONTENT = "Khách hàng hẹn trả trước ngày 30 hằng tháng.";

    public static final CurrentUser OFFICER_A = new CurrentUser("canbo.a", Set.of("CN001"), false);
    public static final CurrentUser OFFICER_B = new CurrentUser("canbo.b", Set.of("CN002"), false);
    public static final CurrentUser LEAD_A = new CurrentUser("lanhdao.a", Set.of("CN001"), true);

    private TestData() {
    }

    /** Hồ sơ của canbo.a ở CN001, phiên bản 3. */
    public static CaseFile.CaseFileBuilder caseOfOfficerA() {
        return CaseFile.builder()
                .caseId("RC-1")
                .customerName("Nguyễn Văn A")
                .customerType(CustomerType.INDIVIDUAL)
                .cif("90000001")
                .debtType(DebtType.ON_BALANCE)
                .loanCount(1)
                .recoveryStage(RecoveryStage.NEGOTIATION)
                .priority(Priority.HIGH)
                .phone("0500000001")
                .officerUsername("canbo.a")
                .officerName("Cán bộ A")
                .unitCode("CN001")
                .totalOutstanding(new BigDecimal("1250000000"))
                .overduePrincipal(new BigDecimal("320000000"))
                .maxDpd(95)
                .rowVersion(3);
    }

    public static ContactCreateRequest validContact() {
        return new ContactCreateRequest(ContactType.CALL, ContactResult.CONTACTED, "0500000001", CONTENT, null, 3L);
    }

    public static Jwt token(String username, String role, String unit) {
        return Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .claim("preferred_username", username)
                .claim("units", List.of(unit))
                .claim("realm_access", Map.of("roles", List.of(role)))
                .build();
    }
}
