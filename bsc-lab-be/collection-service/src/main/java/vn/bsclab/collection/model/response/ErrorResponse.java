package vn.bsclab.collection.model.response;

import java.util.List;

/** Nội dung lỗi trả về cho giao diện. {@code errors} trống khi lỗi không gắn với trường nào. */
public record ErrorResponse(String message, List<FieldError> errors) {

    public record FieldError(String field, String message) {
    }
}
