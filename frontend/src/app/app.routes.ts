import { Routes } from '@angular/router';

import { InicioComponent } from './inicio/inicio.component';
import { PanelComponent } from './panel/panel.component';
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
  { path: 'panel', component: PanelComponent, title: 'Inicio', canActivate: [autenticado] },
  { path: 'login', component: LoginComponent, title: 'Iniciar sesión' },
  { path: 'registro', component: RegistroComponent, title: 'Crear cuenta' },
  { path: 'reserva', component: ReservaComponent, title: 'Reservar cita', canActivate: [conRol('PACIENTE')] },
  { path: 'mis-citas', component: MisCitasComponent, title: 'Mis citas', canActivate: [conRol('PACIENTE')] },
  { path: 'citas/:id', component: ComprobanteComponent, title: 'Comprobante', canActivate: [autenticado] },
  { path: 'recepcion', component: RecepcionComponent, title: 'Agenda', canActivate: [conRol('RECEPCIONISTA', 'ADMIN', 'MEDICO')] },
  { path: 'recepcion/ventanilla', component: VentanillaComponent, title: 'Ventanilla', canActivate: [conRol('RECEPCIONISTA', 'ADMIN')] },
  { path: 'notificaciones', component: NotificacionesComponent, title: 'Notificaciones', canActivate: [conRol('RECEPCIONISTA', 'ADMIN')] },
  { path: 'reportes', component: ReportesComponent, title: 'Reportes', canActivate: [conRol('RECEPCIONISTA', 'ADMIN')] },
  { path: 'admin/especialidades', component: EspecialidadesComponent, title: 'Especialidades', canActivate: [conRol('ADMIN')] },
  { path: 'admin/medicos', component: MedicosComponent, title: 'Médicos', canActivate: [conRol('ADMIN')] },
  { path: 'admin/medicos/:id/horarios', component: HorariosComponent, title: 'Horario de atención', canActivate: [conRol('ADMIN')] },
  { path: 'admin/usuarios', component: UsuariosComponent, title: 'Cuentas de acceso', canActivate: [conRol('ADMIN')] },
  { path: '**', redirectTo: '' }
];
