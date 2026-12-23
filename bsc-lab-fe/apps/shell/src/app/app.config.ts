import type { NativeFederationResult } from '@angular-architects/native-federation';
import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import localeVi from '@angular/common/locales/vi';
import { ApplicationConfig, LOCALE_ID, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { authInterceptor, provideAuth } from '@bsc-lab/shared/feature/auth';
import { routes } from './app.routes';

registerLocaleData(localeVi);

export const appConfig = (
  keycloak: Parameters<typeof provideAuth>[0],
  federation: NativeFederationResult,
): ApplicationConfig => ({
  providers: [
    { provide: LOCALE_ID, useValue: 'vi' },
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withInterceptors([authInterceptor])),
    provideAuth(keycloak),
    provideRouter(routes(federation), withComponentInputBinding()),
  ],
});
