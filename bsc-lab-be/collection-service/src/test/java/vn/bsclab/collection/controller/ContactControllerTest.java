package vn.bsclab.collection.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static vn.bsclab.collection.support.TestData.OFFICER_A;
import static vn.bsclab.collection.support.TestData.caseOfOfficerA;
import static vn.bsclab.collection.support.TestData.token;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import vn.bsclab.collection.config.SecurityConfig;
import vn.bsclab.collection.model.mapper.ContactMapperImpl;
import vn.bsclab.collection.repository.ContactRepository;
import vn.bsclab.collection.security.CurrentUser;
import vn.bsclab.collection.service.CaseFileService;
import vn.bsclab.collection.service.impl.ContactServiceImpl;
import vn.bsclab.collection.validator.ContactValidator;

@WebMvcTest(ContactController.class)
@Import({SecurityConfig.class, ContactServiceImpl.class, ContactValidator.class, ContactMapperImpl.class})
class ContactControllerTest {

    @Autowired
    private MockMvcTester mvc;
    @MockitoBean
    private CaseFileService caseFileService;
    @MockitoBean
    private ContactRepository contactRepository;
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void signInAsOfficerA() {
        given(jwtDecoder.decode("token")).willReturn(token("canbo.a", CurrentUser.OFFICER_ROLE, "CN001"));
        given(caseFileService.getInScope("RC-1", OFFICER_A)).willReturn(caseOfOfficerA().build());
        given(contactRepository.save(any())).will(returnsFirstArg());
    }

    @Test
    @DisplayName("Ghi nhận hợp lệ thì trả 201 với trạng thái chờ kiểm soát")
    void createsAContact() {
        MvcTestResult result = post("""
                {"contactType": "CALL", "result": "CONTACTED", "phone": "0500000001",
                 "content": "Khách hàng hẹn trả trước ngày 30.", "caseRowVersion": 3}
                """);

        assertThat(result).hasStatus(HttpStatus.CREATED)
                .bodyJson().extractingPath("$.reviewStatus").isEqualTo("PENDING_REVIEW");
    }

    @Test
    @DisplayName("Nội dung quá ngắn thì trả 400 kèm tên trường, không lưu")
    void returnsFieldErrors() {
        MvcTestResult result = post("""
                {"contactType": "CALL", "result": "CONTACTED", "content": "Ngắn quá", "caseRowVersion": 3}
                """);

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.errors[*].field").asArray().containsExactly("content");
        verifyNoInteractions(contactRepository);
    }

    @Test
    @DisplayName("Mã loại hình không có trong danh mục thì trả 400")
    void rejectsUnknownCodes() {
        assertThat(post("{\"contactType\": \"SMS\"}")).hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.message").isEqualTo("Dữ liệu gửi lên không đúng định dạng.");
    }

    private MvcTestResult post(String body) {
        return mvc.post().uri("/api/v1/cases/RC-1/contacts")
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .exchange();
    }
}
