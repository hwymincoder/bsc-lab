import { HttpErrorResponse } from '@angular/common/http';
import { toApiError } from './api-error';

const GENERIC = 'Không kết nối được máy chủ. Hãy thử lại sau ít phút.';

describe('toApiError', () => {
  it('giữ lời nhắn và lỗi theo trường của backend', () => {
    const errors = [{ field: 'content', message: 'Nội dung phải từ 20 đến 4.000 ký tự.' }];
    const error = new HttpErrorResponse({
      status: 400,
      error: { message: 'Dữ liệu chưa hợp lệ.', errors },
    });

    expect(toApiError(error)).toEqual({ status: 400, message: 'Dữ liệu chưa hợp lệ.', errors });
  });

  it('lỗi do Kong trả về thì hiện câu chung bằng tiếng Việt', () => {
    const error = new HttpErrorResponse({
      status: 502,
      error: { message: 'An invalid response was received from the upstream server' },
    });

    expect(toApiError(error)).toEqual({ status: 502, message: GENERIC, errors: [] });
  });

  it('mất mạng thì hiện câu chung', () => {
    expect(toApiError(new HttpErrorResponse({ status: 0 })).message).toBe(GENERIC);
  });
});
