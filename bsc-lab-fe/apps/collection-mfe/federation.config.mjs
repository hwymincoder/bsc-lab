import {
  fromPackageJson,
  withNativeFederation,
} from '@angular-architects/native-federation/config';

export default withNativeFederation({
  name: 'collection-mfe',

  exposes: {
    './routes': './apps/collection-mfe/src/app/app.routes.ts',
  },

  // Shell và remote dùng chung một bản Angular. Thư viện trong libs đi kèm ứng dụng dùng nó.
  shared: fromPackageJson().patch(['@angular/*'], { includeSecondaries: { keepAll: true } }),
  sharedMappings: [],
  skip: ['rxjs/ajax', 'rxjs/fetch', 'rxjs/testing', 'rxjs/webSocket'],

  features: {
    denseChunking: true,
    denseExternals: true,
    strictImports: false,
  },
});
