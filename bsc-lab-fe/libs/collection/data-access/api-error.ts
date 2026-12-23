import { HttpErrorResponse } from '@angular/common/http';

export interface ApiError {
  status: number;
  message: string;
  errors: { field: string; message: string }[];
}

/**
 * Đổi lỗi HTTP thành thông báo cho người dùng. Chỉ dùng lời nhắn đúng mẫu ErrorResponse của backend;
 * lỗi của Kong (service chưa chạy, sai đường dẫn) là tiếng Anh nên thay bằng câu chung.
 */
export function toApiError(error: unknown): ApiError {
  const response = error instanceof HttpErrorResponse ? error : undefined;
  const body = response?.error as Partial<ApiError> | null | undefined;
  const fromBackend = Array.isArray(body?.errors);
  return {
    status: response?.status ?? 0,
    message:
      (fromBackend && body?.message) || 'Không kết nối được máy chủ. Hãy thử lại sau ít phút.',
    errors: (fromBackend && body?.errors) || [],
  };
}
