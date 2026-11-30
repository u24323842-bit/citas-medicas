import { Routes } from '@angular/router';

import { InicioComponent } from './inicio/inicio.component';
import { LoginComponent } from './login/login.component';
import { RegistroComponent } from './registro/registro.component';
import { ReservaComponent } from './reserva/reserva.component';
import { MisCitasComponent } from './mis-citas/mis-citas.component';
import { RecepcionComponent } from './recepcion/recepcion.component';
import { VentanillaComponent } from './recepcion/ventanilla.component';
import { NotificacionesComponent } from './notificaciones/notificaciones.component';
import { ReportesComponent } from './reportes/reportes.component';
import { ComprobanteComponent } from './comprobante/comprobante.component';
import { EspecialidadesComponent } from './admin/especialidades.component';
import { MedicosComponent } from './admin/medicos.component';
import { HorariosComponent } from './admin/horarios.component';
import { UsuariosComponent } from './admin/usuarios.component';
import { autenticado, conRol } from './services/guardas';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: InicioComponent },
  { path: 'login', component: LoginComponent },
  { path: 'registro', component: RegistroComponent },
  { path: 'reserva', component: ReservaComponent, canActivate: [conRol('PACIENTE')] },
  { path: 'mis-citas', component: MisCitasComponent, canActivate: [conRol('PACIENTE')] },
  { path: 'citas/:id', component: ComprobanteComponent, canActivate: [autenticado] },
  { path: 'recepcion', component: RecepcionComponent, canActivate: [conRol('RECEPCIONISTA', 'ADMIN', 'MEDICO')] },
  { path: 'recepcion/ventanilla', component: VentanillaComponent, canActivate: [conRol('RECEPCIONISTA', 'ADMIN')] },
  { path: 'notificaciones', component: NotificacionesComponent, canActivate: [conRol('RECEPCIONISTA', 'ADMIN')] },
  { path: 'reportes', component: ReportesComponent, canActivate: [conRol('RECEPCIONISTA', 'ADMIN')] },
  { path: 'admin/especialidades', component: EspecialidadesComponent, canActivate: [conRol('ADMIN')] },
  { path: 'admin/medicos', component: MedicosComponent, canActivate: [conRol('ADMIN')] },
  { path: 'admin/medicos/:id/horarios', component: HorariosComponent, canActivate: [conRol('ADMIN')] },
  { path: 'admin/usuarios', component: UsuariosComponent, canActivate: [conRol('ADMIN')] },
  { path: '**', redirectTo: '' }
];
