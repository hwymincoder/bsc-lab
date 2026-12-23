import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
  TestRequest,
} from '@angular/common/http/testing';
import localeVi from '@angular/common/locales/vi';
import { LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { CaseFile } from '@bsc-lab/collection/shared-data';
import { CaseList } from './case-list';

registerLocaleData(localeVi);

const CASE_A: CaseFile = {
  caseId: 'RC-1',
  customerName: 'Nguyễn Văn A',
  customerType: 'INDIVIDUAL',
  cif: '90000001',
  debtType: 'ON_BALANCE',
  loanCount: 2,
  recoveryStage: 'NEGOTIATION',
  priority: 'HIGH',
  phone: '0500000001',
  officerName: 'Cán bộ A',
  unitCode: 'CN001',
  totalOutstanding: 1250000000,
  overduePrincipal: 320000000,
  maxDpd: 95,
  lastContactAt: null,
  rowVersion: 3,
};

describe('CaseList', () => {
  let harness: RouterTestingHarness;
  let server: HttpTestingController;

  async function open(url: string): Promise<TestRequest> {
    harness = await RouterTestingHarness.create(url);
    server = TestBed.inject(HttpTestingController);
    return server.expectOne((request) => request.url === '/api/v1/cases');
  }

  async function answer(call: TestRequest, items: CaseFile[]): Promise<HTMLElement> {
    call.flush({ items, page: 0, size: 10, totalItems: items.length });
    await harness.fixture.whenStable();
    return harness.routeNativeElement!;
  }

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        { provide: LOCALE_ID, useValue: 'vi' },
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: 'cases', component: CaseList }], withComponentInputBinding()),
      ],
    });
  });

  it('hiện nhãn tiếng Việt và số tiền, không hiện mã kỹ thuật', async () => {
    const page = await answer(await open('/cases'), [CASE_A]);

    expect(page.textContent).toContain('Thương lượng');
    expect(page.textContent).toContain('Nợ nội bảng');
    expect(page.textContent).toContain('1.250.000.000');
    expect(page.textContent).toContain('Chưa liên hệ');
    expect(page.textContent).not.toMatch(/NEGOTIATION|ON_BALANCE|HIGH/);
  });

  it('hồ sơ chưa có cán bộ thì hiện Chưa giao (AC-02-02)', async () => {
    const page = await answer(await open('/cases'), [{ ...CASE_A, officerName: null }]);

    expect(page.textContent).toContain('Chưa giao');
  });

  it('hồ sơ đã kết thúc không có nút Ghi nhận liên hệ (BR-04-02)', async () => {
    const page = await answer(await open('/cases'), [
      CASE_A,
      { ...CASE_A, caseId: 'RC-2', recoveryStage: 'CLOSED' },
    ]);

    const links = [...page.querySelectorAll('a')].map((link) => link.getAttribute('href'));
    expect(links).toEqual(['/cases/RC-1/contacts/new']);
  });

  it('tìm kiếm thì đưa từ khóa lên URL và quay về trang đầu', async () => {
    const page = await answer(await open('/cases?page=1'), [CASE_A]);

    page.querySelector<HTMLInputElement>('#keyword')!.value = ' mẫu ';
    page.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toContain('page=0'));
    TestBed.tick();

    const { params } = server.expectOne((request) => request.url === '/api/v1/cases').request;
    expect([params.get('keyword'), params.get('page'), params.get('size')]).toEqual([
      'mẫu',
      '0',
      '10',
    ]);
  });

  it('hiện lời báo của màn hình vừa lưu xong', async () => {
    harness = await RouterTestingHarness.create();
    server = TestBed.inject(HttpTestingController);
    await TestBed.inject(Router).navigateByUrl('/cases', { info: { notice: 'Đã ghi nhận.' } });
    TestBed.tick();
    const call = server.expectOne((request) => request.url === '/api/v1/cases');

    const page = await answer(call, [CASE_A]);
    expect(page.querySelector('.alert.success')?.textContent).toBe('Đã ghi nhận.');
  });

  it('không có kết quả thì hướng dẫn việc làm tiếp', async () => {
    const page = await answer(await open('/cases?keyword=zzz'), []);

    expect(page.textContent).toContain('Không có hồ sơ nào khớp với "zzz"');
    expect(page.querySelector('.empty button')?.textContent).toContain('Xem tất cả hồ sơ');
  });

  it('tải lỗi thì cho thử lại', async () => {
    const call = await open('/cases');
    call.flush(null, { status: 503, statusText: 'Service Unavailable' });
    await harness.fixture.whenStable();

    expect(harness.routeNativeElement!.querySelector('[role=alert]')?.textContent).toContain(
      'Không tải được danh sách hồ sơ',
    );
  });
});
