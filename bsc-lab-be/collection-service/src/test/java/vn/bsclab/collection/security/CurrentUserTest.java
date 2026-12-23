package vn.bsclab.collection.security;

import static org.assertj.core.api.Assertions.assertThat;
import static vn.bsclab.collection.support.TestData.LEAD_A;
import static vn.bsclab.collection.support.TestData.OFFICER_A;
import static vn.bsclab.collection.support.TestData.token;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class CurrentUserTest {

    @Test
    @DisplayName("Đọc tài khoản, đơn vị và vai trò từ token Keycloak")
    void readsTheKeycloakToken() {
        assertThat(CurrentUser.from(token("canbo.a", CurrentUser.OFFICER_ROLE, "CN001"))).isEqualTo(OFFICER_A);
        assertThat(CurrentUser.from(token("lanhdao.a", CurrentUser.LEAD_ROLE, "CN001"))).isEqualTo(LEAD_A);
    }

    @Test
    @DisplayName("Token thiếu đơn vị và vai trò thì không được coi là lãnh đạo")
    void givesNoExtraRightsWhenClaimsAreMissing() {
        CurrentUser user = CurrentUser.from(Jwt.withTokenValue("token").header("alg", "RS256")
                .claim("preferred_username", "canbo.x").build());

        assertThat(user.unitLead()).isFalse();
        assertThat(user.units()).isEmpty();
    }

    @Test
    @DisplayName("Cán bộ chỉ mở được hồ sơ giao cho mình")
    void limitsOfficersToTheirOwnCases() {
        assertThat(OFFICER_A.canAccess("canbo.a", "CN001")).isTrue();
        assertThat(OFFICER_A.canAccess("canbo.c", "CN001")).isFalse();
        assertThat(OFFICER_A.canAccess(null, "CN001")).isFalse();
    }

    @Test
    @DisplayName("Lãnh đạo phòng mở được mọi hồ sơ của đơn vị mình, không mở được đơn vị khác")
    void limitsLeadsToTheirUnit() {
        assertThat(LEAD_A.canAccess("canbo.c", "CN001")).isTrue();
        assertThat(LEAD_A.canAccess(null, "CN001")).isTrue();
        assertThat(LEAD_A.canAccess("canbo.b", "CN002")).isFalse();
    }
}
