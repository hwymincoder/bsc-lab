package vn.bsclab.collection.security;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Người đang đăng nhập, đọc từ token Keycloak.
 *
 * @param units    mã đơn vị, lấy từ nhóm Keycloak
 * @param unitLead lãnh đạo phòng xem được mọi hồ sơ của đơn vị (RSD tr.7)
 */
public record CurrentUser(String username, Set<String> units, boolean unitLead) {

    public static final String OFFICER_ROLE = "CAN_BO_THU_HOI_NO";
    public static final String LEAD_ROLE = "LANH_DAO_PHONG";

    public static CurrentUser from(Jwt jwt) {
        List<String> units = jwt.getClaimAsStringList("units");
        return new CurrentUser(
                jwt.getClaimAsString("preferred_username"),
                units == null ? Set.of() : Set.copyOf(units),
                rolesOf(jwt).contains(LEAD_ROLE));
    }

    /** Hồ sơ được giao cho mình, hoặc thuộc đơn vị mình quản lý. */
    public boolean canAccess(String officerUsername, String unitCode) {
        return username.equals(officerUsername) || (unitLead && units.contains(unitCode));
    }

    public static List<String> rolesOf(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        return realmAccess != null && realmAccess.get("roles") instanceof List<?> roles
                ? roles.stream().map(String::valueOf).toList()
                : List.of();
    }
}
