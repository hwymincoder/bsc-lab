package vn.bsclab.collection.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static vn.bsclab.collection.support.TestData.CLOCK;
import static vn.bsclab.collection.support.TestData.CONTENT;
import static vn.bsclab.collection.support.TestData.NOW;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import vn.bsclab.collection.enums.ContactResult;
import vn.bsclab.collection.enums.ContactType;
import vn.bsclab.collection.exception.ApiException;
import vn.bsclab.collection.model.request.ContactCreateRequest;
import vn.bsclab.collection.model.response.ErrorResponse.FieldError;

class ContactValidatorTest {

    private final ContactValidator validator = new ContactValidator(CLOCK);

    @ParameterizedTest
    @ValueSource(ints = {20, 4000})
    @DisplayName("Nội dung từ 20 đến 4.000 ký tự thì hợp lệ")
    void acceptsContentWithinLimits(int length) {
        assertThatNoException().isThrownBy(() -> validator.validate(call("x".repeat(length))));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 19, 4001})
    @DisplayName("Nội dung ngoài khoảng 20 đến 4.000 ký tự thì báo lỗi")
    void rejectsContentOutsideLimits(int length) {
        assertThat(fieldsInError(call("x".repeat(length)))).containsExactly("content");
    }

    @Test
    @DisplayName("Khoảng trắng ở hai đầu không tính vào độ dài nội dung")
    void ignoresSurroundingSpaces() {
        assertThat(fieldsInError(call("gọi lại sau" + " ".repeat(30)))).containsExactly("content");
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({
            "CONTACTED,     CALL MEET FIELD_VISIT LEGAL_DOC COLLATERAL LETTER FOLLOW_UP",
            "NO_ANSWER,     CALL",
            "PTP_DISCUSSED, CALL MEET FIELD_VISIT",
            "DOC_RECEIVED,  LEGAL_DOC LETTER",
            "MILESTONE,     LEGAL_DOC COLLATERAL FOLLOW_UP",
            "FOLLOW_UP,     CALL MEET FIELD_VISIT LEGAL_DOC COLLATERAL LETTER FOLLOW_UP"})
    @DisplayName("BR-16-01: kết quả chỉ dùng cho loại hình trong Phụ lục A.3")
    void allowsResultsByContactType(ContactResult result, String allowedTypes) {
        Set<String> allowed = Set.of(allowedTypes.split(" "));
        for (ContactType type : ContactType.values()) {
            List<String> errors = fieldsInError(
                    new ContactCreateRequest(type, result, null, CONTENT, NOW.plusSeconds(60), 3L));
            assertThat(errors).as("%s với %s", result, type)
                    .isEqualTo(allowed.contains(type.name()) ? List.of() : List.of("result"));
        }
    }

    @Test
    @DisplayName("AC-16-02: kết quả Cần theo dõi mà không nhập lịch thì báo lỗi")
    void requiresFollowUpDateWhenResultIsFollowUp() {
        assertThat(fieldsInError(followUpAt(ContactResult.FOLLOW_UP, null))).containsExactly("followUpAt");
    }

    @Test
    @DisplayName("Lịch theo dõi tiếp phải sau thời điểm hiện tại")
    void requiresFollowUpDateInTheFuture() {
        assertThat(fieldsInError(followUpAt(ContactResult.CONTACTED, NOW))).containsExactly("followUpAt");
        assertThat(fieldsInError(followUpAt(ContactResult.CONTACTED, NOW.plusSeconds(1)))).isEmpty();
    }

    @Test
    @DisplayName("Thiếu trường bắt buộc thì báo lỗi ở từng trường")
    void reportsEveryMissingField() {
        assertThat(fieldsInError(new ContactCreateRequest(null, null, null, null, null, null)))
                .containsExactly("contactType", "result", "content", "caseRowVersion");
    }

    private static ContactCreateRequest call(String content) {
        return new ContactCreateRequest(ContactType.CALL, ContactResult.CONTACTED, null, content, null, 3L);
    }

    private static ContactCreateRequest followUpAt(ContactResult result, Instant followUpAt) {
        return new ContactCreateRequest(ContactType.CALL, result, null, CONTENT, followUpAt, 3L);
    }

    private List<String> fieldsInError(ContactCreateRequest request) {
        ApiException e = catchThrowableOfType(ApiException.class, () -> validator.validate(request));
        return e == null ? List.of() : e.getErrors().stream().map(FieldError::field).toList();
    }
}
