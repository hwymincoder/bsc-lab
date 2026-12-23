package vn.bsclab.collection.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static vn.bsclab.collection.support.TestData.OFFICER_A;
import static vn.bsclab.collection.support.TestData.token;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import vn.bsclab.collection.config.SecurityConfig;
import vn.bsclab.collection.exception.ApiException;
import vn.bsclab.collection.model.response.CaseFilePageResponse;
import vn.bsclab.collection.security.CurrentUser;
import vn.bsclab.collection.service.CaseFileService;

@WebMvcTest(CaseFileController.class)
@Import(SecurityConfig.class)
class CaseFileControllerTest {

    @Autowired
    private MockMvcTester mvc;
    @MockitoBean
    private CaseFileService caseFileService;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    @DisplayName("Chưa đăng nhập thì trả 401")
    void rejectsRequestsWithoutToken() {
        assertThat(mvc.get().uri("/api/v1/cases")).hasStatus(HttpStatus.UNAUTHORIZED);
        verifyNoInteractions(caseFileService);
    }

    @Test
    @DisplayName("Tài khoản không có vai trò thu hồi nợ thì trả 403")
    void rejectsUsersWithoutACollectionRole() {
        signIn("KHACH");

        assertThat(get("/api/v1/cases")).hasStatus(HttpStatus.FORBIDDEN);
        verifyNoInteractions(caseFileService);
    }

    @Test
    @DisplayName("Danh sách mặc định lấy trang đầu, 10 dòng, theo người đang đăng nhập")
    void listsCasesOfTheSignedInUser() {
        signIn(CurrentUser.OFFICER_ROLE);
        given(caseFileService.search("", 0, 10, OFFICER_A)).willReturn(new CaseFilePageResponse(List.of(), 0, 10, 0));

        assertThat(get("/api/v1/cases")).hasStatusOk()
                .bodyJson().isStrictlyEqualTo("{\"items\":[],\"page\":0,\"size\":10,\"totalItems\":0}");
    }

    @Test
    @DisplayName("Lỗi nghiệp vụ được trả theo đúng mã HTTP và mẫu ErrorResponse")
    void returnsBusinessErrors() {
        signIn(CurrentUser.OFFICER_ROLE);
        given(caseFileService.getById("RC-1", OFFICER_A)).willThrow(ApiException.forbidden("Không có quyền"));

        assertThat(get("/api/v1/cases/RC-1")).hasStatus(HttpStatus.FORBIDDEN)
                .bodyJson().isStrictlyEqualTo("{\"message\":\"Không có quyền\",\"errors\":[]}");
    }

    @Test
    @DisplayName("Tham số sai kiểu thì trả 400 theo mẫu ErrorResponse")
    void rejectsParametersOfTheWrongType() {
        signIn(CurrentUser.OFFICER_ROLE);

        assertThat(get("/api/v1/cases?page=abc")).hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.message").isEqualTo("Dữ liệu gửi lên không đúng định dạng.");
    }

    private void signIn(String role) {
        given(jwtDecoder.decode("token")).willReturn(token("canbo.a", role, "CN001"));
    }

    private MvcTestResult get(String uri) {
        return mvc.get().uri(uri).header("Authorization", "Bearer token").exchange();
    }
}
