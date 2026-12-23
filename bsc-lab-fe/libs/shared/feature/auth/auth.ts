import {
  EnvironmentProviders,
  inject,
  Injectable,
  InjectionToken,
  makeEnvironmentProviders,
  provideAppInitializer,
} from '@angular/core';
import Keycloak, { KeycloakServerConfig } from 'keycloak-js';

const KEYCLOAK = new InjectionToken<Keycloak>('Keycloak');

/** Đăng nhập Keycloak (OIDC, PKCE). Chỉ shell gọi; remote nhận token qua HttpClient của shell. */
@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly keycloak = inject(KEYCLOAK);

  get displayName(): string {
    return this.keycloak.idTokenParsed?.['name'] ?? '';
  }

  async login(): Promise<void> {
    await this.keycloak.init({
      onLoad: 'login-required',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
  }

  /** Token còn hạn ít nhất 30 giây. Hết phiên thì đăng nhập lại và quay về đúng màn hình. */
  async token(): Promise<string> {
    try {
      await this.keycloak.updateToken(30);
    } catch {
      await this.keycloak.login();
    }
    return this.keycloak.token ?? '';
  }

  logout(): Promise<void> {
    return this.keycloak.logout({ redirectUri: location.origin });
  }
}

/** Bắt đăng nhập xong mới mở ứng dụng. */
export function provideAuth(config: KeycloakServerConfig): EnvironmentProviders {
  return makeEnvironmentProviders([
    { provide: KEYCLOAK, useFactory: () => new Keycloak(config) },
    provideAppInitializer(() => inject(Auth).login()),
  ]);
}
