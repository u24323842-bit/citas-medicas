import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

import { Cita } from '../models/cita';
import { Paciente } from '../models/catalogo';
import { CitaService } from '../services/cita.service';
import { PacienteService } from '../services/paciente.service';
import { mensajeDeError } from '../services/errores';

/**
 * Modulo "Mis citas": el paciente consulta y cancela sus citas
 * sin necesidad de llamar a recepcion.
 */
@Component({
  selector: 'app-mis-citas',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './mis-citas.component.html'
})
export class MisCitasComponent implements OnInit {

  paciente: Paciente | null = null;
  citas: Cita[] = [];
  mensaje = '';
  error = '';

  constructor(private citaService: CitaService,
              private pacienteService: PacienteService,
              private router: Router) {}

  ngOnInit(): void {
    this.paciente = this.pacienteService.actual();
    if (!this.paciente) {
      this.router.navigate(['/paciente']);
      return;
    }
    this.cargar();
  }

  cargar(): void {
    if (!this.paciente) {
      return;
    }
    this.citaService.delPaciente(this.paciente.dni).subscribe({
      next: (citas) => this.citas = citas,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  puedeCancelar(cita: Cita): boolean {
    return cita.estado === 'RESERVADA' || cita.estado === 'CONFIRMADA';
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

  fecha(iso: string): string {
    const [f, h] = iso.split('T');
    const [a, m, d] = f.split('-');
    return `${d}/${m}/${a} ${h.substring(0, 5)}`;
  }
}
