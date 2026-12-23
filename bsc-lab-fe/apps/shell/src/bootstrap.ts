import type { NativeFederationResult } from '@angular-architects/native-federation';
import { bootstrapApplication } from '@angular/platform-browser';
import { App } from './app/app';
import { appConfig } from './app/app.config';

/** Địa chỉ Keycloak đọc từ config.json lúc chạy, nên đổi môi trường không phải build lại. */
export async function bootstrap(federation: NativeFederationResult): Promise<void> {
  const { keycloak } = await (await fetch('config.json')).json();
  await bootstrapApplication(App, appConfig(keycloak, federation));
}
