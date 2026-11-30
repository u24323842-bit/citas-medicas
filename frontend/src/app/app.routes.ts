import { Routes } from '@angular/router';

import { PacienteComponent } from './paciente/paciente.component';
import { ReservaComponent } from './reserva/reserva.component';
import { MisCitasComponent } from './mis-citas/mis-citas.component';
import { RecepcionComponent } from './recepcion/recepcion.component';

export const routes: Routes = [
  { path: '', redirectTo: 'reserva', pathMatch: 'full' },
  { path: 'paciente', component: PacienteComponent },
  { path: 'reserva', component: ReservaComponent },
  { path: 'mis-citas', component: MisCitasComponent },
  { path: 'recepcion', component: RecepcionComponent },
  { path: '**', redirectTo: 'reserva' }
];
