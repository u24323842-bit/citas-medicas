import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, TitleStrategy } from '@angular/router';
import { LOCALE_ID } from '@angular/core';
import { registerLocaleData } from '@angular/common';
import localeEs from '@angular/common/locales/es';

import { AppComponent } from './app/app.component';
import { routes } from './app/app.routes';
import { autenticacionInterceptor } from './app/services/autenticacion.interceptor';
import { TituloVitalis } from './app/services/titulo.strategy';

registerLocaleData(localeEs);

bootstrapApplication(AppComponent, {
  providers: [
    provideHttpClient(withInterceptors([autenticacionInterceptor])),
    provideRouter(routes),
    { provide: TitleStrategy, useClass: TituloVitalis },
    { provide: LOCALE_ID, useValue: 'es' }
  ]
}).catch((err) => console.error(err));
