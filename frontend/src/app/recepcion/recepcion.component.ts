import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Cita, EstadoCita } from '../models/cita';
import { Medico } from '../models/catalogo';
import { Sesion } from '../models/sesion';
import { CitaService } from '../services/cita.service';
import { AdminService } from '../services/admin.service';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';
import { ReprogramarComponent } from '../compartido/reprogramar.component';

/**
 * Agenda del dia (CU-05). Recepcion y administracion ven toda la clinica,
 * filtran por medico y estado, confirman la llegada, marcan la atencion,
 * reprograman y cancelan sin restriccion de anticipacion. El medico ve
 * solo su propia agenda.
 */
@Component({
  selector: 'app-recepcion',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, ReprogramarComponent],
  templateUrl: './recepcion.component.html'
})
export class RecepcionComponent implements OnInit {

  sesion: Sesion | null = null;
  fecha = new Date().toISOString().substring(0, 10);
  medicoId = 0;
  estado: EstadoCita | '' = '';
  medicos: Medico[] = [];
  citas: Cita[] = [];
  mensaje = '';
  error = '';
  reprogramando: Cita | null = null;

  constructor(private citaService: CitaService,
              private adminService: AdminService,
              private sesionService: SesionService) {}

  ngOnInit(): void {
    this.sesion = this.sesionService.actual();
    if (this.esMedico && this.sesion?.medicoId) {
      this.medicoId = this.sesion.medicoId;
    } else {
      this.adminService.medicos().subscribe({
        next: (lista) => this.medicos = lista,
        error: (e) => this.error = mensajeDeError(e)
      });
    }
    this.cargar();
  }

  get esMedico(): boolean {
    return this.sesion?.rol === 'MEDICO';
  }

  cargar(): void {
    this.error = '';
    this.citaService.agendaDelDia(this.fecha, this.medicoId || undefined, this.estado || undefined).subscribe({
      next: (citas) => this.citas = citas,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  cambiarEstado(cita: Cita, valor: EstadoCita): void {
    this.mensaje = '';
    this.error = '';
    this.citaService.cambiarEstado(cita.id, valor).subscribe({
      next: () => {
        this.mensaje = `Cita ${cita.id} marcada como ${valor.toLowerCase()}.`;
        this.cargar();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  cancelar(cita: Cita): void {
    if (!confirm(`¿Cancelar la cita ${cita.id} de ${cita.pacienteNombre} (${this.hora(cita.fechaHora)})?`)) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.citaService.cancelar(cita.id).subscribe({
      next: () => {
        this.mensaje = `Cita ${cita.id} cancelada; el turno quedo libre.`;
        this.cargar();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  iniciarReprogramacion(cita: Cita): void {
    this.mensaje = '';
    this.error = '';
    this.reprogramando = cita;
  }

  reprogramada(cita: Cita): void {
    this.reprogramando = null;
    this.mensaje = `Cita ${cita.id} reprogramada para el ${cita.fechaHora.substring(8, 10)}/${cita.fechaHora.substring(5, 7)}/${cita.fechaHora.substring(0, 4)} ${this.hora(cita.fechaHora)}.`;
    this.cargar();
  }

  activa(cita: Cita): boolean {
    return cita.estado === 'RESERVADA' || cita.estado === 'CONFIRMADA';
  }

  hora(iso: string): string {
    return iso.substring(11, 16);
  }

  get resumen(): string {
    const activas = this.citas.filter((c) => c.estado !== 'CANCELADA').length;
    return `${activas} cita(s) programada(s), ${this.citas.length - activas} cancelada(s)`;
  }
}
