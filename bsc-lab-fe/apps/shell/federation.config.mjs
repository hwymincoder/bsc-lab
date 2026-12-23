import {
  fromPackageJson,
  shareAngularLocales,
  withNativeFederation,
} from '@angular-architects/native-federation/config';

export default withNativeFederation({
  name: 'shell',

  // Shell và remote dùng chung một bản Angular. Thư viện trong libs đi kèm ứng dụng dùng nó.
  shared: {
    ...fromPackageJson()
      .patch(['@angular/*'], { includeSecondaries: { keepAll: true } })
      .get(),
    ...shareAngularLocales(['vi']),
  },
  sharedMappings: [],
  skip: ['rxjs/ajax', 'rxjs/fetch', 'rxjs/testing', 'rxjs/webSocket'],

  features: {
    denseChunking: true,
    denseExternals: true,
    strictImports: false,
  },
});
