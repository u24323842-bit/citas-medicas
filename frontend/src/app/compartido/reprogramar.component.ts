import { Component, EventEmitter, Input, OnChanges, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Cita } from '../models/cita';
import { CitaService } from '../services/cita.service';
import { mensajeDeError } from '../services/errores';
import { IconoComponent } from './icono.component';

/**
 * Panel para mover una cita a otro turno libre del mismo medico.
 * Lo usan el paciente (Mis citas) y recepcion (agenda del dia).
 */
@Component({
  selector: 'app-reprogramar',
  standalone: true,
  imports: [CommonModule, FormsModule, IconoComponent],
  template: `
    <div class="reprogramar" *ngIf="cita as r">
      <h3>Reprogramar la cita {{ r.id }} con {{ r.medicoNombre }} ({{ r.especialidad }})</h3>
      <p class="ayuda">Paciente: {{ r.pacienteNombre }}. Actualmente: {{ fecha(r.fechaHora) }}. Elija el nuevo día y luego el turno.</p>
      <form class="fila" (ngSubmit)="buscarTurnos()">
        <label>
          Nuevo día
          <input type="date" [(ngModel)]="nuevaFecha" name="nuevaFecha" [min]="fechaMinima" (change)="buscarTurnos()">
        </label>
        <button type="submit" [disabled]="cargando"><app-icono nombre="buscar"></app-icono> Ver turnos</button>
        <button type="button" (click)="cerrar.emit()"><app-icono nombre="cerrar"></app-icono> Cancelar</button>
      </form>
      <p class="error" *ngIf="error">{{ error }}</p>
      <ng-container *ngIf="buscado">
        <p class="aviso" *ngIf="horariosLibres.length === 0">No hay turnos libres ese día. Pruebe otra fecha.</p>
        <ul class="horarios">
          <li *ngFor="let h of horariosLibres">
            <button type="button" (click)="confirmar(h)" [disabled]="cargando">{{ hora(h) }}</button>
          </li>
        </ul>
      </ng-container>
    </div>
  `
})
export class ReprogramarComponent implements OnChanges {

  @Input() cita: Cita | null = null;
  @Output() reprogramada = new EventEmitter<Cita>();
  @Output() cerrar = new EventEmitter<void>();

  nuevaFecha = '';
  fechaMinima = new Date().toISOString().substring(0, 10);
  horariosLibres: string[] = [];
  buscado = false;
  cargando = false;
  error = '';

  constructor(private citaService: CitaService) {}

  ngOnChanges(): void {
    this.horariosLibres = [];
    this.buscado = false;
    this.error = '';
    if (this.cita) {
      this.nuevaFecha = this.cita.fechaHora.substring(0, 10);
      this.buscarTurnos();
    }
  }

  buscarTurnos(): void {
    if (!this.cita || !this.nuevaFecha) {
      return;
    }
    this.cargando = true;
    this.error = '';
    this.citaService.disponibilidad(this.cita.medicoId, this.nuevaFecha).subscribe({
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

  confirmar(horario: string): void {
    if (!this.cita) {
      return;
    }
    this.cargando = true;
    this.error = '';
    this.citaService.reprogramar(this.cita.id, horario).subscribe({
      next: (actualizada) => {
        this.cargando = false;
        this.reprogramada.emit(actualizada);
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
