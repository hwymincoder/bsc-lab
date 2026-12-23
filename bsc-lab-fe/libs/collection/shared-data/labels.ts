import { CustomerType, DebtType, Priority, RecoveryStage } from './case-file';
import { ContactResult, ContactType } from './contact';

/** Nhãn tiếng Việt theo Phụ lục A của RSD. Màn hình không hiển thị mã kỹ thuật (RSD tr.58). */

export const RECOVERY_STAGE_LABELS: Record<RecoveryStage, string> = {
  NEGOTIATION: 'Thương lượng',
  PTP_MONITORING: 'Theo dõi PTP',
  VOLUNTARY_SALE: 'Bán tài sản tự nguyện',
  DEBT_SALE: 'Bán nợ',
  LEGAL_PREP: 'Chuẩn bị pháp lý',
  LITIGATION: 'Khởi kiện',
  ENFORCEMENT: 'Thi hành án',
  COLLATERAL_ENFORCEMENT: 'Xử lý tài sản bảo đảm',
  OFF_BALANCE_RECOVERY: 'Thu nợ ngoại bảng',
  CLOSED: 'Đã kết thúc',
};

export const PRIORITY_LABELS: Record<Priority, string> = {
  HIGH: 'Cao',
  MEDIUM: 'Trung bình',
  LOW: 'Thấp',
};

export const DEBT_TYPE_LABELS: Record<DebtType, string> = {
  ON_BALANCE: 'Nợ nội bảng',
  OFF_BALANCE: 'Nợ ngoại bảng',
};

export const CUSTOMER_TYPE_LABELS: Record<CustomerType, string> = {
  INDIVIDUAL: 'Cá nhân',
  ORGANIZATION: 'Doanh nghiệp',
};

export const CONTACT_TYPE_LABELS: Record<ContactType, string> = {
  CALL: 'Cuộc gọi',
  MEET: 'Gặp trực tiếp',
  FIELD_VISIT: 'Thực địa hiện trường',
  LEGAL_DOC: 'Hồ sơ / Pháp lý',
  COLLATERAL: 'Xử lý tài sản bảo đảm',
  LETTER: 'Văn bản / Thông báo',
  FOLLOW_UP: 'Theo dõi tiến độ',
};

export const CONTACT_RESULT_LABELS: Record<ContactResult, string> = {
  CONTACTED: 'Đã liên hệ',
  NO_ANSWER: 'Không trả lời',
  PTP_DISCUSSED: 'Thảo luận cam kết',
  DOC_RECEIVED: 'Đã nhận / nộp hồ sơ',
  MILESTONE: 'Đạt mốc tiến độ',
  FOLLOW_UP: 'Cần theo dõi',
};
