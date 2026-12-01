import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { Medico } from '../models/catalogo';
import { DIAS, DiaSemana, HorarioAtencion, resumenHorario } from '../models/admin';
import { AdminService } from '../services/admin.service';
import { mensajeDeError } from '../services/errores';
import { AvisosService } from '../compartido/avisos.service';
import { IconoComponent } from '../compartido/icono.component';

/**
 * Administracion: bloques de atencion de un medico (dia de la semana y
 * rango de horas). La disponibilidad del portal solo ofrece turnos dentro
 * de estos bloques.
 */
@Component({
  selector: 'app-admin-horarios',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, IconoComponent],
  templateUrl: './horarios.component.html'
})
export class HorariosComponent implements OnInit {

  readonly dias = DIAS;
  medico: Medico | null = null;
  bloques: HorarioAtencion[] = [];
  nuevo: HorarioAtencion = { diaSemana: 'MONDAY', horaInicio: '08:00', horaFin: '14:00' };
  mensaje = '';
  error = '';
  cargando = false;

  constructor(private ruta: ActivatedRoute, private admin: AdminService, private avisos: AvisosService) {}

  ngOnInit(): void {
    const id = Number(this.ruta.snapshot.paramMap.get('id'));
    this.admin.medico(id).subscribe({
      next: (m) => this.medico = m,
      error: (e) => this.error = mensajeDeError(e)
    });
    this.admin.horarios(id).subscribe({
      next: (lista) => this.bloques = lista.map((b) => ({ ...b, horaInicio: b.horaInicio.substring(0, 5), horaFin: b.horaFin.substring(0, 5) })),
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  bloquesDe(dia: DiaSemana): HorarioAtencion[] {
    return this.bloques.filter((b) => b.diaSemana === dia);
  }

  agregar(): void {
    this.error = '';
    this.mensaje = '';
    if (this.nuevo.horaInicio >= this.nuevo.horaFin) {
      this.error = 'La hora de inicio debe ser menor que la de fin.';
      return;
    }
    const solapa = this.bloquesDe(this.nuevo.diaSemana)
      .some((b) => this.nuevo.horaInicio < b.horaFin && b.horaInicio < this.nuevo.horaFin);
    if (solapa) {
      this.error = 'Ese bloque se superpone con otro del mismo día.';
      return;
    }
    this.bloques = [...this.bloques, { ...this.nuevo }];
  }

  /** Copia los bloques de un dia a todos los dias de lunes a viernes. */
  copiarALaSemana(dia: DiaSemana): void {
    const base = this.bloquesDe(dia).map((b) => ({ horaInicio: b.horaInicio, horaFin: b.horaFin }));
    const laborables: DiaSemana[] = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'];
    this.bloques = [
      ...this.bloques.filter((b) => !laborables.includes(b.diaSemana)),
      ...laborables.flatMap((d) => base.map((b) => ({ diaSemana: d, ...b })))
    ];
  }

  quitar(bloque: HorarioAtencion): void {
    this.bloques = this.bloques.filter((b) => b !== bloque);
  }

  guardar(): void {
    if (!this.medico) {
      return;
    }
    this.error = '';
    this.mensaje = '';
    this.cargando = true;
    const envio = this.bloques.map(({ diaSemana, horaInicio, horaFin }) => ({ diaSemana, horaInicio, horaFin }));
    this.admin.definirHorarios(this.medico.id, envio).subscribe({
      next: (lista) => {
        this.cargando = false;
        this.bloques = lista.map((b) => ({ ...b, horaInicio: b.horaInicio.substring(0, 5), horaFin: b.horaFin.substring(0, 5) }));
        this.avisos.exito(`Horario guardado: ${resumenHorario(this.bloques)}.`);
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  get resumen(): string {
    return resumenHorario(this.bloques);
  }
}
