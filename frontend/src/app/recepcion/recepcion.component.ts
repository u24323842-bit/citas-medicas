import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Cita, EstadoCita } from '../models/cita';
import { CitaService } from '../services/cita.service';
import { mensajeDeError } from '../services/errores';

/**
 * Panel de recepcion: agenda del dia de toda la clinica. El personal
 * confirma la llegada del paciente y marca la cita como atendida.
 */
@Component({
  selector: 'app-recepcion',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './recepcion.component.html'
})
export class RecepcionComponent implements OnInit {

  fecha = new Date().toISOString().substring(0, 10);
  citas: Cita[] = [];
  mensaje = '';
  error = '';

  constructor(private citaService: CitaService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.error = '';
    this.citaService.agendaDelDia(this.fecha).subscribe({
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

  hora(iso: string): string {
    return iso.substring(11, 16);
  }

  get resumen(): string {
    const activas = this.citas.filter((c) => c.estado !== 'CANCELADA').length;
    return `${activas} cita(s) programada(s), ${this.citas.length - activas} cancelada(s)`;
  }
}
