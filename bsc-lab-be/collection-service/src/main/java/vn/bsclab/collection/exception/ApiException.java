package vn.bsclab.collection.exception;

import java.util.List;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import vn.bsclab.collection.model.response.ErrorResponse.FieldError;

/** Lỗi nghiệp vụ có mã HTTP rõ ràng, {@code GlobalExceptionHandler} đổi thành {@code ErrorResponse}. */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final transient List<FieldError> errors;

    private ApiException(HttpStatus status, String message, List<FieldError> errors) {
        super(message);
        this.status = status;
        this.errors = errors;
    }

    public static ApiException invalid(List<FieldError> errors) {
        return new ApiException(HttpStatus.BAD_REQUEST, "Dữ liệu chưa hợp lệ.", List.copyOf(errors));
    }

    public static ApiException forbidden(String message) {
        return new ApiException(HttpStatus.FORBIDDEN, message, List.of());
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message, List.of());
    }

    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message, List.of());
    }
}
