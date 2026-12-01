import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Especialidad, Medico } from '../models/catalogo';
import { Sesion } from '../models/sesion';
import { DIAS, HorarioAtencion, nombreDia, resumenHorario } from '../models/admin';
import { CatalogoService } from '../services/catalogo.service';
import { CitaService } from '../services/cita.service';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';
import { IconoComponent } from '../compartido/icono.component';

/**
 * Portal del paciente: reserva en cuatro pasos (especialidad, médico, fecha y
 * turno) con la disponibilidad real de cada médico, y confirma antes de
 * registrar la cita. Requiere sesión de paciente.
 */
@Component({
  selector: 'app-reserva',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, IconoComponent],
  templateUrl: './reserva.component.html'
})
export class ReservaComponent implements OnInit {

  sesion: Sesion | null = null;
  especialidades: Especialidad[] = [];
  medicos: Medico[] = [];
  especialidadId = 0;
  medicoId = 0;
  fecha = '';
  motivo = '';
  horarioMedico = '';
  bloques: HorarioAtencion[] = [];
  fechaMinima = new Date().toISOString().substring(0, 10);
  horariosLibres: string[] = [];
  buscado = false;
  turnoElegido: string | null = null;
  ultimaCitaId: number | null = null;
  mensaje = '';
  error = '';
  cargando = false;

  constructor(private catalogo: CatalogoService,
              private citaService: CitaService,
              private sesionService: SesionService) {}

  ngOnInit(): void {
    this.sesion = this.sesionService.actual();
    this.catalogo.especialidades().subscribe({
      next: (lista) => this.especialidades = lista,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  /** Paso en curso del asistente: 1 especialidad, 2 médico, 3 fecha, 4 turno. */
  get paso(): number {
    if (!this.especialidadId) {
      return 1;
    }
    if (!this.medicoId) {
      return 2;
    }
    if (!this.buscado) {
      return 3;
    }
    return 4;
  }

  get medicoElegido(): Medico | undefined {
    return this.medicos.find((m) => m.id === this.medicoId);
  }

  get especialidadElegida(): Especialidad | undefined {
    return this.especialidades.find((e) => e.id === this.especialidadId);
  }

  get turnosManana(): string[] {
    return this.horariosLibres.filter((h) => this.hora(h) < '13:00');
  }

  get turnosTarde(): string[] {
    return this.horariosLibres.filter((h) => this.hora(h) >= '13:00');
  }

  cambiarEspecialidad(): void {
    this.medicos = [];
    this.medicoId = 0;
    this.reiniciarTurnos();
    this.horarioMedico = '';
    this.bloques = [];
    if (this.especialidadId) {
      this.catalogo.medicos(this.especialidadId).subscribe({
        next: (lista) => this.medicos = lista,
        error: (e) => this.error = mensajeDeError(e)
      });
    }
  }

  /** Carga los días y horas en que atiende el médico elegido. */
  cambiarMedico(): void {
    this.reiniciarTurnos();
    this.horarioMedico = '';
    this.bloques = [];
    if (this.medicoId) {
      this.catalogo.horarios(this.medicoId).subscribe({
        next: (bloques) => {
          this.bloques = bloques;
          this.horarioMedico = resumenHorario(bloques);
        },
        error: () => this.horarioMedico = ''
      });
    }
  }

  buscarDisponibilidad(): void {
    this.mensaje = '';
    this.error = '';
    this.turnoElegido = null;
    if (!this.medicoId || !this.fecha) {
      this.error = 'Seleccione especialidad, médico y fecha.';
      return;
    }
    const dia = DIAS[(new Date(this.fecha + 'T00:00:00').getDay() + 6) % 7].valor;
    if (this.bloques.length && !this.bloques.some((b) => b.diaSemana === dia)) {
      this.error = `El médico no atiende los días ${nombreDia(dia).toLowerCase()}. Atiende: ${this.horarioMedico}.`;
      this.horariosLibres = [];
      this.buscado = false;
      return;
    }
    this.cargarHorarios();
  }

  /** Recarga los turnos libres sin borrar el mensaje en pantalla. */
  private cargarHorarios(): void {
    this.cargando = true;
    this.citaService.disponibilidad(this.medicoId, this.fecha).subscribe({
      next: (horarios) => {
        this.cargando = false;
        this.horariosLibres = horarios;
        this.buscado = true;
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  elegirTurno(horario: string): void {
    this.turnoElegido = horario;
    this.mensaje = '';
    this.error = '';
  }

  confirmar(): void {
    if (!this.sesion?.pacienteId || !this.turnoElegido) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.ultimaCitaId = null;
    this.cargando = true;
    this.citaService.reservar({
      pacienteId: this.sesion.pacienteId,
      medicoId: this.medicoId,
      fechaHora: this.turnoElegido,
      motivo: this.motivo || undefined
    }).subscribe({
      next: (cita) => {
        this.cargando = false;
        this.mensaje = `Cita reservada con ${cita.medicoNombre} (${cita.especialidad}) ` +
          `el ${this.formatear(cita.fechaHora)}. Código de cita: ${cita.id}.`;
        this.ultimaCitaId = cita.id;
        this.turnoElegido = null;
        this.cargarHorarios();
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
        this.turnoElegido = null;
        this.cargarHorarios();
      }
    });
  }

  hora(iso: string): string {
    return iso.substring(11, 16);
  }

  fechaLarga(iso: string): string {
    const f = iso.substring(0, 10);
    const dia = DIAS[(new Date(f + 'T00:00:00').getDay() + 6) % 7].nombre;
    const [a, m, d] = f.split('-');
    return `${dia} ${d}/${m}/${a}`;
  }

  private reiniciarTurnos(): void {
    this.horariosLibres = [];
    this.buscado = false;
    this.turnoElegido = null;
  }

  private formatear(iso: string): string {
    const [f, h] = iso.split('T');
    const [a, m, d] = f.split('-');
    return `${d}/${m}/${a} a las ${h.substring(0, 5)}`;
  }
}
