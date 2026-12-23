import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ContactCreateRequest } from '@bsc-lab/collection/shared-data';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ContactApi {
  private readonly http = inject(HttpClient);

  create(caseId: string, request: ContactCreateRequest): Observable<unknown> {
    return this.http.post(`/api/v1/cases/${encodeURIComponent(caseId)}/contacts`, request);
  }
}
