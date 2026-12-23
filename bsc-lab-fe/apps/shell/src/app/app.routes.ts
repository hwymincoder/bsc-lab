import type { NativeFederationResult } from '@angular-architects/native-federation';
import { Routes } from '@angular/router';
import { RemoteUnavailable } from './remote-unavailable/remote-unavailable';

/** Mỗi nhóm chức năng là một remote, nạp khi người dùng mở tới. */
export const routes = ({ loadRemoteModule }: NativeFederationResult): Routes => [
  { path: '', pathMatch: 'full', redirectTo: 'cases' },
  {
    path: 'cases',
    loadChildren: () =>
      loadRemoteModule<{ routes: Routes }>('collection-mfe', './routes')
        .then((remote) => remote.routes)
        .catch((error): Routes => {
          console.error(error);
          return [{ path: '**', component: RemoteUnavailable }];
        }),
  },
  { path: '**', redirectTo: 'cases' },
];
