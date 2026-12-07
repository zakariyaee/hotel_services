import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withInMemoryScrolling, withViewTransitions } from '@angular/router';
import { provideHttpClient, withFetch, withInterceptors } from '@angular/common/http';

import { routes } from './app.routes';
import { jwtInterceptor } from './core/interceptors/jwt.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withInMemoryScrolling({ scrollPositionRestoration: 'enabled' }), withViewTransitions({
      skipInitialTransition: true,
      onViewTransitionCreated: ({ transition, from, to }) => {
        const paths = [from.firstChild?.routeConfig?.path, to.firstChild?.routeConfig?.path];
        if (!paths.includes('') || !paths.includes('login') || matchMedia('(prefers-reduced-motion: reduce)').matches) {
          transition.skipTransition();
        } else {
          document.documentElement.dataset['passage'] = paths[1] === 'login' ? 'entrer' : 'revenir';
          void transition.finished.finally(() => delete document.documentElement.dataset['passage']);
        }
      },
    })),
    provideHttpClient(withFetch(), withInterceptors([jwtInterceptor])),
  ],
};
