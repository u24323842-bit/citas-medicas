import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { Especialidad, Medico, Paciente } from '../models/catalogo';
import { CatalogoService } from '../services/catalogo.service';
import { CitaService } from '../services/cita.service';
import { PacienteService } from '../services/paciente.service';
import { mensajeDeError } from '../services/errores';

/**
 * Portal del paciente: consulta la disponibilidad real de cada medico
 * y reserva la cita sin pasar por recepcion.
 */
@Component({
  selector: 'app-reserva',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reserva.component.html'
})
export class ReservaComponent implements OnInit {

  paciente: Paciente | null = null;
  especialidades: Especialidad[] = [];
  medicos: Medico[] = [];
  especialidadId = 0;
  medicoId = 0;
  fecha = '';
  motivo = '';
  fechaMinima = new Date().toISOString().substring(0, 10);
  horariosLibres: string[] = [];
  buscado = false;
  mensaje = '';
  error = '';
  cargando = false;

  constructor(private catalogo: CatalogoService,
              private citaService: CitaService,
              private pacienteService: PacienteService,
              private router: Router) {}

  ngOnInit(): void {
    this.paciente = this.pacienteService.actual();
    if (!this.paciente) {
      this.router.navigate(['/paciente']);
      return;
    }
    this.catalogo.especialidades().subscribe({
      next: (lista) => this.especialidades = lista,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  cambiarEspecialidad(): void {
    this.medicos = [];
    this.medicoId = 0;
    this.horariosLibres = [];
    this.buscado = false;
    if (this.especialidadId) {
      this.catalogo.medicos(this.especialidadId).subscribe({
        next: (lista) => this.medicos = lista,
        error: (e) => this.error = mensajeDeError(e)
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
    if (!this.paciente?.id) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.cargando = true;
    this.citaService.reservar({
      pacienteId: this.paciente.id,
      medicoId: this.medicoId,
      fechaHora: horario,
      motivo: this.motivo || undefined
    }).subscribe({
      next: (cita) => {
        this.cargando = false;
        this.mensaje = `Cita reservada con ${cita.medicoNombre} (${cita.especialidad}) ` +
          `el ${this.formatear(cita.fechaHora)}. Codigo de cita: ${cita.id}.`;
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
