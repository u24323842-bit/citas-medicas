import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Cita } from '../models/cita';
import { NOMBRE_ROL, Sesion } from '../models/sesion';
import { CitaService } from '../services/cita.service';
import { AdminService } from '../services/admin.service';
import { CatalogoService } from '../services/catalogo.service';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';
import { IconoComponent } from '../compartido/icono.component';
import { VacioComponent } from '../compartido/vacio.component';

/** Acceso directo del panel: tarjeta con icono, título y descripción. */
interface Acceso {
  ruta: string;
  icono: string;
  titulo: string;
  texto: string;
}

const ACCESOS: Record<string, Acceso[]> = {
  PACIENTE: [
    { ruta: '/reserva', icono: 'calendario-mas', titulo: 'Reservar cita', texto: 'Elija especialidad, médico, fecha y turno.' },
    { ruta: '/mis-citas', icono: 'lista', titulo: 'Mis citas', texto: 'Reprograme, cancele o imprima el comprobante.' }
  ],
  MEDICO: [
    { ruta: '/recepcion', icono: 'calendario', titulo: 'Mi agenda', texto: 'Sus citas del día o de la semana, con el motivo de consulta.' }
  ],
  RECEPCIONISTA: [
    { ruta: '/recepcion', icono: 'calendario', titulo: 'Agenda del día', texto: 'Confirme llegadas, marque atenciones, reprograme o cancele.' },
    { ruta: '/recepcion/ventanilla', icono: 'usuario-mas', titulo: 'Ventanilla', texto: 'Busque o registre al paciente y reserve a su nombre.' },
    { ruta: '/notificaciones', icono: 'campana', titulo: 'Notificaciones', texto: 'Correos emitidos y recordatorios de 24 horas.' },
    { ruta: '/reportes', icono: 'grafico', titulo: 'Reportes', texto: 'Citas por estado, especialidad, médico y día; exportación a CSV.' }
  ],
  ADMIN: [
    { ruta: '/recepcion', icono: 'calendario', titulo: 'Agenda del día', texto: 'Confirme llegadas, marque atenciones, reprograme o cancele.' },
    { ruta: '/recepcion/ventanilla', icono: 'usuario-mas', titulo: 'Ventanilla', texto: 'Busque o registre al paciente y reserve a su nombre.' },
    { ruta: '/admin/especialidades', icono: 'actividad', titulo: 'Especialidades', texto: 'Catálogo de especialidades que atiende la clínica.' },
    { ruta: '/admin/medicos', icono: 'estetoscopio', titulo: 'Médicos', texto: 'Alta, edición, baja y horario de atención de cada médico.' },
    { ruta: '/admin/usuarios', icono: 'usuarios', titulo: 'Cuentas', texto: 'Cuentas del personal, activación y contraseñas.' },
    { ruta: '/notificaciones', icono: 'campana', titulo: 'Notificaciones', texto: 'Correos emitidos y recordatorios de 24 horas.' },
    { ruta: '/reportes', icono: 'grafico', titulo: 'Reportes', texto: 'Citas por estado, especialidad, médico y día; exportación a CSV.' }
  ]
};

/**
 * Panel de inicio: lo primero que ve cada usuario al entrar, según su rol.
 * Paciente: su próxima cita y accesos. Médico: su día. Recepción y
 * administración: la agenda de hoy en cifras y accesos a cada módulo.
 */
@Component({
  selector: 'app-panel',
  standalone: true,
  imports: [CommonModule, RouterLink, IconoComponent, VacioComponent],
  templateUrl: './panel.component.html'
})
export class PanelComponent implements OnInit {

  sesion: Sesion | null = null;
  hoy = new Date();
  citasHoy: Cita[] = [];
  misCitas: Cita[] = [];
  totalEspecialidades = 0;
  totalMedicos = 0;
  cuentasActivas = 0;
  cargando = true;
  error = '';

  constructor(private sesionService: SesionService,
              private citaService: CitaService,
              private catalogo: CatalogoService,
              private admin: AdminService) {}

  ngOnInit(): void {
    this.sesion = this.sesionService.actual();
    const s = this.sesion;
    if (!s) {
      return;
    }
    const fecha = this.iso(this.hoy);
    switch (s.rol) {
      case 'PACIENTE':
        if (s.dni) {
          this.citaService.delPaciente(s.dni).subscribe({
            next: (citas) => { this.misCitas = citas; this.cargando = false; },
            error: (e) => this.fallo(e)
          });
        }
        break;
      case 'MEDICO':
        this.citaService.agenda(fecha, undefined, s.medicoId ?? undefined).subscribe({
          next: (citas) => { this.citasHoy = citas; this.cargando = false; },
          error: (e) => this.fallo(e)
        });
        break;
      case 'RECEPCIONISTA':
        this.citaService.agenda(fecha).subscribe({
          next: (citas) => { this.citasHoy = citas; this.cargando = false; },
          error: (e) => this.fallo(e)
        });
        break;
      case 'ADMIN':
        forkJoin({
          citas: this.citaService.agenda(fecha),
          especialidades: this.catalogo.especialidades(),
          medicos: this.admin.medicos(),
          usuarios: this.admin.usuarios()
        }).subscribe({
          next: (r) => {
            this.citasHoy = r.citas;
            this.totalEspecialidades = r.especialidades.length;
            this.totalMedicos = r.medicos.length;
            this.cuentasActivas = r.usuarios.filter((u) => u.activo).length;
            this.cargando = false;
          },
          error: (e) => this.fallo(e)
        });
        break;
    }
  }

  get saludo(): string {
    const h = this.hoy.getHours();
    return h < 12 ? 'Buenos días' : h < 19 ? 'Buenas tardes' : 'Buenas noches';
  }

  get nombreRol(): string {
    return this.sesion ? NOMBRE_ROL[this.sesion.rol] : '';
  }

  get accesos(): Acceso[] {
    return this.sesion ? ACCESOS[this.sesion.rol] : [];
  }

  // Paciente
  get proximas(): Cita[] {
    const ahora = new Date();
    return this.misCitas
      .filter((c) => (c.estado === 'RESERVADA' || c.estado === 'CONFIRMADA') && new Date(c.fechaHora) >= ahora)
      .sort((a, b) => a.fechaHora.localeCompare(b.fechaHora));
  }

  get proximaCita(): Cita | null {
    return this.proximas[0] ?? null;
  }

  get atendidas(): number {
    return this.misCitas.filter((c) => c.estado === 'ATENDIDA').length;
  }

  // Agenda de hoy (médico, recepción, administración)
  cuantas(estado: Cita['estado']): number {
    return this.citasHoy.filter((c) => c.estado === estado).length;
  }

  get programadasHoy(): number {
    return this.citasHoy.filter((c) => c.estado !== 'CANCELADA').length;
  }

  /** Las siguientes citas de hoy aún no atendidas ni canceladas, por hora (máximo cinco). */
  get siguientes(): Cita[] {
    return this.citasHoy
      .filter((c) => c.estado === 'RESERVADA' || c.estado === 'CONFIRMADA')
      .sort((a, b) => a.fechaHora.localeCompare(b.fechaHora))
      .slice(0, 5);
  }

  /** Médicos distintos con citas hoy. */
  get medicosHoy(): number {
    return new Set(this.citasHoy.filter((c) => c.estado !== 'CANCELADA').map((c) => c.medicoId)).size;
  }

  hora(iso: string): string {
    return iso.substring(11, 16);
  }

  fechaLarga(iso: string): string {
    const d = new Date(iso);
    return d.toLocaleDateString('es-PE', { weekday: 'long', day: 'numeric', month: 'long' });
  }

  private fallo(e: unknown): void {
    this.cargando = false;
    this.error = mensajeDeError(e);
  }

  private iso(d: Date): string {
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const dia = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${m}-${dia}`;
  }
}
