import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import localeVi from '@angular/common/locales/vi';
import { Component, LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { CaseFile } from '@bsc-lab/collection/shared-data';
import { ContactForm } from './contact-form';

registerLocaleData(localeVi);

const CASE_URL = '/api/v1/cases/RC-1';
const CONTENT = 'Khách hàng hẹn trả trước ngày 30.';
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

@Component({ template: 'danh sách' })
class ListStub {}

describe('ContactForm', () => {
  let harness: RouterTestingHarness;
  let server: HttpTestingController;

  const page = () => harness.routeNativeElement!;
  const field = (id: string) => page().querySelector<HTMLInputElement>(`#${id}`)!;
  const errorOf = (id: string) => page().querySelector(`#${id}-error`)!.textContent!.trim();
  const settle = () => harness.fixture.whenStable();

  async function openForm(caseFile = CASE_A): Promise<void> {
    harness = await RouterTestingHarness.create('/cases/RC-1/contacts/new');
    server = TestBed.inject(HttpTestingController);
    server.expectOne(CASE_URL).flush(caseFile);
    await settle();
  }

  async function fill(values: Record<string, string>): Promise<void> {
    for (const [id, value] of Object.entries(values)) {
      field(id).value = value;
      field(id).dispatchEvent(new Event(field(id).tagName === 'SELECT' ? 'change' : 'input'));
      await settle();
    }
  }

  async function submit(): Promise<void> {
    page()
      .querySelector('form')!
      .dispatchEvent(new Event('submit', { cancelable: true }));
    harness.detectChanges();
  }

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        { provide: LOCALE_ID, useValue: 'vi' },
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter(
          [
            { path: 'cases', component: ListStub },
            { path: 'cases/:caseId/contacts/new', component: ContactForm },
          ],
          withComponentInputBinding(),
        ),
      ],
    });
  });

  it('chỉ hiện kết quả dùng được cho loại hình đã chọn (BR-16-01)', async () => {
    await openForm();
    const options = () =>
      [...field('result').querySelectorAll('option')].slice(1).map((o) => o.textContent!.trim());

    await fill({ contactType: 'CALL', result: 'NO_ANSWER' });
    expect(options()).toEqual(['Đã liên hệ', 'Không trả lời', 'Thảo luận cam kết', 'Cần theo dõi']);

    await fill({ contactType: 'LETTER' });
    expect(options()).toEqual(['Đã liên hệ', 'Đã nhận / nộp hồ sơ', 'Cần theo dõi']);
    expect(field('result').value).toBe('');
  });

  it('thiếu trường bắt buộc thì báo lỗi dưới từng trường và không gửi', async () => {
    await openForm();
    await submit();

    expect(errorOf('contactType')).toBe('Hãy chọn loại hình tác nghiệp.');
    expect(errorOf('result')).toBe('Hãy chọn kết quả.');
    expect(errorOf('content')).toBe('Nội dung phải từ 20 đến 4.000 ký tự.');
    server.expectNone(`${CASE_URL}/contacts`);
  });

  it('kết quả Cần theo dõi thì bắt buộc nhập lịch (AC-16-02)', async () => {
    await openForm();
    await fill({ contactType: 'CALL', result: 'FOLLOW_UP', content: CONTENT });
    await submit();

    expect(errorOf('followUpAt')).toBe('Kết quả Cần theo dõi phải có lịch theo dõi tiếp.');
    server.expectNone(`${CASE_URL}/contacts`);
  });

  it('lịch theo dõi hiện theo ngày/tháng/năm dù trình duyệt dùng kiểu khác', async () => {
    await openForm();
    await fill({ followUpAt: '2099-01-05T09:30' });

    expect(page().querySelector('#followUpAt-hint')!.textContent).toBe('Đã chọn 05/01/2099 09:30');
  });

  it('gửi dữ liệu kèm phiên bản hồ sơ rồi quay về danh sách', async () => {
    await openForm();
    await fill({ contactType: 'CALL', result: 'CONTACTED', content: `  ${CONTENT}  ` });
    await submit();

    const call = server.expectOne(`${CASE_URL}/contacts`);
    expect(call.request.body).toEqual({
      contactType: 'CALL',
      result: 'CONTACTED',
      phone: '0500000001',
      content: CONTENT,
      followUpAt: null,
      caseRowVersion: 3,
    });
    call.flush({}, { status: 201, statusText: 'Created' });
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/cases'));
  });

  it('xung đột phiên bản thì giữ nội dung đã nhập và lấy phiên bản mới (AC-16-04)', async () => {
    await openForm();
    await fill({ contactType: 'CALL', result: 'CONTACTED', content: CONTENT });
    await submit();
    server.expectOne(`${CASE_URL}/contacts`).flush(
      { message: 'Hồ sơ vừa được người khác cập nhật.', errors: [] },
      {
        status: 409,
        statusText: 'Conflict',
      },
    );
    const reload = await vi.waitFor(() => {
      const alert = page().querySelector('[role=alert]')!;
      expect(alert.textContent).toContain('người khác cập nhật');
      return alert.querySelector('button')!;
    });

    reload.click();
    TestBed.tick();
    server.expectOne(CASE_URL).flush({ ...CASE_A, rowVersion: 4 });
    await settle();
    expect(field('content').value).toBe(CONTENT);

    await submit();
    expect(server.expectOne(`${CASE_URL}/contacts`).request.body.caseRowVersion).toBe(4);
  });

  it('lỗi máy chủ trả theo trường thì hiện ngay dưới trường đó', async () => {
    await openForm();
    await fill({ contactType: 'CALL', result: 'CONTACTED', content: CONTENT });
    await submit();
    server
      .expectOne(`${CASE_URL}/contacts`)
      .flush(
        { message: 'Dữ liệu chưa hợp lệ.', errors: [{ field: 'phone', message: 'Số chưa đúng.' }] },
        { status: 400, statusText: 'Bad Request' },
      );

    await vi.waitFor(() => expect(errorOf('phone')).toBe('Số chưa đúng.'));
  });

  it('đưa con trỏ tới trường sai đầu tiên, kể cả lỗi do máy chủ trả về', async () => {
    await openForm();
    await submit();
    expect(document.activeElement).toBe(field('contactType'));

    await fill({ contactType: 'CALL', result: 'CONTACTED', content: CONTENT });
    await submit();
    server
      .expectOne(`${CASE_URL}/contacts`)
      .flush(
        { message: 'Dữ liệu chưa hợp lệ.', errors: [{ field: 'phone', message: 'Số chưa đúng.' }] },
        { status: 400, statusText: 'Bad Request' },
      );

    await vi.waitFor(() => expect(document.activeElement).toBe(field('phone')));
  });

  it('chuyển thẳng sang form của hồ sơ khác thì bỏ dữ liệu và lỗi của hồ sơ trước', async () => {
    await openForm();
    await fill({ contactType: 'CALL', result: 'CONTACTED', content: CONTENT });
    await submit();
    server
      .expectOne(`${CASE_URL}/contacts`)
      .flush(null, { status: 503, statusText: 'Service Unavailable' });
    await vi.waitFor(() => expect(page().querySelector('[role=alert]')).not.toBeNull());

    await harness.navigateByUrl('/cases/RC-2/contacts/new');
    server.expectOne('/api/v1/cases/RC-2').flush({ ...CASE_A, caseId: 'RC-2', phone: null });
    await settle();

    for (const id of ['contactType', 'result', 'phone', 'content']) {
      expect(field(id).value).toBe('');
    }
    expect(page().querySelector('[role=alert]')).toBeNull();
  });

  it('hồ sơ đã kết thúc thì không hiện form (BR-04-02)', async () => {
    await openForm({ ...CASE_A, recoveryStage: 'CLOSED' });

    expect(page().querySelector('form')).toBeNull();
    expect(page().textContent).toContain('Hồ sơ đã kết thúc');
  });
});
