package vn.bsclab.collection.validator;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.bsclab.collection.enums.ContactResult;
import vn.bsclab.collection.exception.ApiException;
import vn.bsclab.collection.model.request.ContactCreateRequest;
import vn.bsclab.collection.model.response.ErrorResponse.FieldError;

/** Quy tắc nhập liệu của CW-16 (RSD tr.36). */
@Component
@RequiredArgsConstructor
public class ContactValidator {

    private static final int MIN_CONTENT = 20;
    private static final int MAX_CONTENT = 4000;

    private final Clock clock;

    public void validate(ContactCreateRequest request) {
        List<FieldError> errors = new ArrayList<>();

        if (request.contactType() == null) {
            errors.add(new FieldError("contactType", "Hãy chọn loại hình tác nghiệp."));
        }
        if (request.result() == null) {
            errors.add(new FieldError("result", "Hãy chọn kết quả."));
        } else if (request.contactType() != null && !request.result().appliesTo(request.contactType())) {
            errors.add(new FieldError("result", "Kết quả này không dùng cho loại hình đã chọn."));
        }

        int length = request.content() == null ? 0 : request.content().strip().length();
        if (length < MIN_CONTENT || length > MAX_CONTENT) {
            errors.add(new FieldError("content", "Nội dung phải từ 20 đến 4.000 ký tự."));
        }

        if (request.followUpAt() == null) {
            if (request.result() == ContactResult.FOLLOW_UP) {
                errors.add(new FieldError("followUpAt", "Kết quả Cần theo dõi phải có lịch theo dõi tiếp."));
            }
        } else if (!request.followUpAt().isAfter(clock.instant())) {
            errors.add(new FieldError("followUpAt", "Lịch theo dõi tiếp phải ở tương lai."));
        }

        if (request.caseRowVersion() == null) {
            errors.add(new FieldError("caseRowVersion", "Thiếu phiên bản hồ sơ."));
        }

        if (!errors.isEmpty()) {
            throw ApiException.invalid(errors);
        }
    }
}
