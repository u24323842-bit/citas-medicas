import { Routes } from '@angular/router';

import { InicioComponent } from './inicio/inicio.component';
import { LoginComponent } from './login/login.component';
import { RegistroComponent } from './registro/registro.component';
import { ReservaComponent } from './reserva/reserva.component';
import { MisCitasComponent } from './mis-citas/mis-citas.component';
import { RecepcionComponent } from './recepcion/recepcion.component';
import { conRol } from './services/guardas';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: InicioComponent },
  { path: 'login', component: LoginComponent },
  { path: 'registro', component: RegistroComponent },
  { path: 'reserva', component: ReservaComponent, canActivate: [conRol('PACIENTE')] },
  { path: 'mis-citas', component: MisCitasComponent, canActivate: [conRol('PACIENTE')] },
  { path: 'recepcion', component: RecepcionComponent, canActivate: [conRol('RECEPCIONISTA', 'ADMIN', 'MEDICO')] },
  { path: '**', redirectTo: '' }
];
