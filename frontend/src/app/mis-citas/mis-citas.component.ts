import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Cita } from '../models/cita';
import { Sesion } from '../models/sesion';
import { CitaService } from '../services/cita.service';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';

/** Horas minimas de anticipacion para cancelar o reprogramar (misma regla que la API, CU-04). */
const ANTICIPACION_HORAS = 4;

/**
 * Modulo "Mis citas": el paciente consulta, reprograma y cancela sus citas
 * sin necesidad de llamar a recepcion, y abre el comprobante de cada una.
 */
@Component({
  selector: 'app-mis-citas',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './mis-citas.component.html'
})
export class MisCitasComponent implements OnInit {

  sesion: Sesion | null = null;
  citas: Cita[] = [];
  mensaje = '';
  error = '';

  /** Cita que se esta reprogramando y los turnos libres del nuevo dia elegido. */
  reprogramando: Cita | null = null;
  nuevaFecha = '';
  fechaMinima = new Date().toISOString().substring(0, 10);
  horariosLibres: string[] = [];
  buscado = false;
  cargando = false;

  constructor(private citaService: CitaService, private sesionService: SesionService) {}

  ngOnInit(): void {
    this.sesion = this.sesionService.actual();
    this.cargar();
  }

  cargar(): void {
    if (!this.sesion?.dni) {
      return;
    }
    this.citaService.delPaciente(this.sesion.dni).subscribe({
      next: (citas) => this.citas = citas,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  /** Reservada o confirmada y con la anticipacion minima. */
  puedeModificar(cita: Cita): boolean {
    if (cita.estado !== 'RESERVADA' && cita.estado !== 'CONFIRMADA') {
      return false;
    }
    const limite = new Date();
    limite.setHours(limite.getHours() + ANTICIPACION_HORAS);
    return new Date(cita.fechaHora) >= limite;
  }

  esVigente(cita: Cita): boolean {
    return (cita.estado === 'RESERVADA' || cita.estado === 'CONFIRMADA') && new Date(cita.fechaHora) >= new Date();
  }

  cancelar(cita: Cita): void {
    if (!confirm(`¿Cancelar la cita del ${this.fecha(cita.fechaHora)} con ${cita.medicoNombre}?`)) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.citaService.cancelar(cita.id).subscribe({
      next: () => {
        this.mensaje = 'La cita fue cancelada y el turno quedo libre.';
        this.cargar();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  iniciarReprogramacion(cita: Cita): void {
    this.reprogramando = cita;
    this.nuevaFecha = cita.fechaHora.substring(0, 10);
    this.horariosLibres = [];
    this.buscado = false;
    this.mensaje = '';
    this.error = '';
    this.buscarTurnos();
  }

  cerrarReprogramacion(): void {
    this.reprogramando = null;
    this.horariosLibres = [];
    this.buscado = false;
  }

  buscarTurnos(): void {
    if (!this.reprogramando || !this.nuevaFecha) {
      return;
    }
    this.cargando = true;
    this.error = '';
    this.citaService.disponibilidad(this.reprogramando.medicoId, this.nuevaFecha).subscribe({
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

  confirmarReprogramacion(horario: string): void {
    if (!this.reprogramando) {
      return;
    }
    const cita = this.reprogramando;
    this.cargando = true;
    this.error = '';
    this.citaService.reprogramar(cita.id, horario).subscribe({
      next: (actualizada) => {
        this.cargando = false;
        this.mensaje = `Cita ${actualizada.id} reprogramada para el ${this.fecha(actualizada.fechaHora)} con ${actualizada.medicoNombre}.`;
        this.cerrarReprogramacion();
        this.cargar();
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  hora(iso: string): string {
    return iso.substring(11, 16);
  }

  fecha(iso: string): string {
    const [f, h] = iso.split('T');
    const [a, m, d] = f.split('-');
    return `${d}/${m}/${a} ${h.substring(0, 5)}`;
  }
}
