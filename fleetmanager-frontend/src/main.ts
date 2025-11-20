import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { provideHttpClient, HTTP_INTERCEPTORS, withInterceptorsFromDi } from '@angular/common/http';

import { App } from './app/app';
import { routes } from './app/app.routes';
import { JwtInterceptor } from './app/auth/jwt.interceptor';

bootstrapApplication(App, {
  providers: [
    // Registrazione dell'interceptor come classe
    {
      provide: HTTP_INTERCEPTORS,
      useClass: JwtInterceptor,
      multi: true
    },

    // Router
    provideRouter(routes),

    // HttpClient che usa gli interceptor registrati in DI
    provideHttpClient(withInterceptorsFromDi())
  ]
}).catch(err => console.error(err));
