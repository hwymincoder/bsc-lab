import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Auth } from './auth';
import { authInterceptor } from './auth-interceptor';

describe('authInterceptor', () => {
  let http: HttpClient;
  let server: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: Auth, useValue: { token: async () => 'token-thu' } },
      ],
    });
    http = TestBed.inject(HttpClient);
    server = TestBed.inject(HttpTestingController);
  });

  it('gắn token cho API của hệ thống', async () => {
    http.get('/api/v1/cases').subscribe();
    const call = await vi.waitFor(() => server.expectOne('/api/v1/cases'));

    expect(call.request.headers.get('Authorization')).toBe('Bearer token-thu');
  });

  it('không gửi token ra địa chỉ khác', () => {
    http.get('https://example.com/data').subscribe();

    const call = server.expectOne('https://example.com/data');
    expect(call.request.headers.has('Authorization')).toBe(false);
  });
});
