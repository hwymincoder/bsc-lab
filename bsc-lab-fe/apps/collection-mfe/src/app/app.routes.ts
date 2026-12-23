import { Routes } from '@angular/router';

/** Các màn hình thu hồi nợ, lộ ra cho shell dưới tên './routes'. */
export const routes: Routes = [
  {
    path: '',
    title: 'Danh sách hồ sơ nợ',
    loadComponent: () => import('@bsc-lab/collection/feature-case-list').then((m) => m.CaseList),
  },
  {
    path: ':caseId/contacts/new',
    title: 'Ghi nhận liên hệ',
    loadComponent: () =>
      import('@bsc-lab/collection/feature-contact-form').then((m) => m.ContactForm),
  },
];
