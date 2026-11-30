import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Especialidad, Medico } from '../models/catalogo';
import { Sesion } from '../models/sesion';
import { resumenHorario } from '../models/admin';
import { CatalogoService } from '../services/catalogo.service';
import { CitaService } from '../services/cita.service';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';

/**
 * Portal del paciente: consulta la disponibilidad real de cada medico
 * y reserva la cita sin pasar por recepcion. Requiere sesion de paciente.
 */
@Component({
  selector: 'app-reserva',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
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
  ultimaCitaId: number | null = null;
  fechaMinima = new Date().toISOString().substring(0, 10);
  horariosLibres: string[] = [];
  buscado = false;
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

  cambiarEspecialidad(): void {
    this.medicos = [];
    this.medicoId = 0;
    this.horarioMedico = '';
    this.horariosLibres = [];
    this.buscado = false;
    if (this.especialidadId) {
      this.catalogo.medicos(this.especialidadId).subscribe({
        next: (lista) => this.medicos = lista,
        error: (e) => this.error = mensajeDeError(e)
      });
    }
  }

  /** Muestra los dias y horas en que atiende el medico elegido. */
  cambiarMedico(): void {
    this.horarioMedico = '';
    this.horariosLibres = [];
    this.buscado = false;
    if (this.medicoId) {
      this.catalogo.horarios(this.medicoId).subscribe({
        next: (bloques) => this.horarioMedico = resumenHorario(bloques),
        error: () => this.horarioMedico = ''
      });
    }
  }

  buscarDisponibilidad(): void {
    this.mensaje = '';
    this.error = '';
    if (!this.medicoId || !this.fecha) {
      this.error = 'Seleccione especialidad, medico y fecha.';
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

  reservar(horario: string): void {
    if (!this.sesion?.pacienteId) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.ultimaCitaId = null;
    this.cargando = true;
    this.citaService.reservar({
      pacienteId: this.sesion.pacienteId,
      medicoId: this.medicoId,
      fechaHora: horario,
      motivo: this.motivo || undefined
    }).subscribe({
      next: (cita) => {
        this.cargando = false;
        this.mensaje = `Cita reservada con ${cita.medicoNombre} (${cita.especialidad}) ` +
          `el ${this.formatear(cita.fechaHora)}. Codigo de cita: ${cita.id}.`;
        this.ultimaCitaId = cita.id;
        this.cargarHorarios();
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
        this.cargarHorarios();
      }
    });
  }

  hora(iso: string): string {
    return iso.substring(11, 16);
  }

  private formatear(iso: string): string {
    const [f, h] = iso.split('T');
    const [a, m, d] = f.split('-');
    return `${d}/${m}/${a} a las ${h.substring(0, 5)}`;
  }
}
