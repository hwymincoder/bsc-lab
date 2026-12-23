import { httpResource, HttpResourceRef } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { CaseFile, CaseFilePage } from '@bsc-lab/collection/shared-data';

export interface CaseFileQuery {
  keyword: string;
  page: number;
  size: number;
}

/** Mỗi hàm tự tải lại khi tham số đổi. Gọi lúc khởi tạo component. */
@Injectable({ providedIn: 'root' })
export class CaseFileApi {
  search(query: () => CaseFileQuery): HttpResourceRef<CaseFilePage | undefined> {
    return httpResource<CaseFilePage>(() => ({ url: '/api/v1/cases', params: { ...query() } }));
  }

  getById(caseId: () => string): HttpResourceRef<CaseFile | undefined> {
    return httpResource<CaseFile>(() => `/api/v1/cases/${encodeURIComponent(caseId())}`);
  }
}
