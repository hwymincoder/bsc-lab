export type ContactType =
  'CALL' | 'MEET' | 'FIELD_VISIT' | 'LEGAL_DOC' | 'COLLATERAL' | 'LETTER' | 'FOLLOW_UP';

export type ContactResult =
  'CONTACTED' | 'NO_ANSWER' | 'PTP_DISCUSSED' | 'DOC_RECEIVED' | 'MILESTONE' | 'FOLLOW_UP';

/** Kết quả được chọn theo từng loại hình (BR-16-01, RSD Phụ lục A.3). */
export const CONTACT_RESULTS_BY_TYPE: Record<ContactType, readonly ContactResult[]> = {
  CALL: ['CONTACTED', 'NO_ANSWER', 'PTP_DISCUSSED', 'FOLLOW_UP'],
  MEET: ['CONTACTED', 'PTP_DISCUSSED', 'FOLLOW_UP'],
  FIELD_VISIT: ['CONTACTED', 'PTP_DISCUSSED', 'FOLLOW_UP'],
  LEGAL_DOC: ['CONTACTED', 'DOC_RECEIVED', 'MILESTONE', 'FOLLOW_UP'],
  COLLATERAL: ['CONTACTED', 'MILESTONE', 'FOLLOW_UP'],
  LETTER: ['CONTACTED', 'DOC_RECEIVED', 'FOLLOW_UP'],
  FOLLOW_UP: ['CONTACTED', 'MILESTONE', 'FOLLOW_UP'],
};

export interface ContactCreateRequest {
  contactType: ContactType;
  result: ContactResult;
  phone: string | null;
  content: string;
  followUpAt: string | null;
  /** Phiên bản hồ sơ lúc mở form, để máy chủ phát hiện người khác vừa sửa (BR-16-05). */
  caseRowVersion: number;
}
