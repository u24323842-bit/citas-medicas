import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { Paciente } from '../models/catalogo';
import { PacienteService } from '../services/paciente.service';
import { mensajeDeError } from '../services/errores';

/**
 * Identificacion del paciente por DNI. Si no esta registrado,
 * muestra el formulario de registro.
 */
@Component({
  selector: 'app-paciente',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './paciente.component.html'
})
export class PacienteComponent {

  dni = '';
  mostrarRegistro = false;
  nuevo: Paciente = { dni: '', nombres: '', apellidos: '', telefono: '', correo: '' };
  mensaje = '';
  error = '';
  cargando = false;

  constructor(private pacienteService: PacienteService, private router: Router) {}

  buscar(): void {
    this.error = '';
    this.mensaje = '';
    if (!/^\d{8}$/.test(this.dni)) {
      this.error = 'Ingrese un DNI de 8 digitos.';
      return;
    }
    this.cargando = true;
    this.pacienteService.buscarPorDni(this.dni).subscribe({
      next: (paciente) => {
        this.cargando = false;
        this.pacienteService.identificar(paciente);
        this.router.navigate(['/reserva']);
      },
      error: (e) => {
        this.cargando = false;
        if (e.status === 404) {
          this.mostrarRegistro = true;
          this.nuevo = { dni: this.dni, nombres: '', apellidos: '', telefono: '', correo: '' };
          this.mensaje = 'El DNI no esta registrado. Complete sus datos para crear su cuenta.';
        } else {
          this.error = mensajeDeError(e);
        }
      }
    });
  }

  registrar(): void {
    this.error = '';
    this.cargando = true;
    const datos: Paciente = { ...this.nuevo, telefono: this.nuevo.telefono || undefined };
    this.pacienteService.registrar(datos).subscribe({
      next: (paciente) => {
        this.cargando = false;
        this.pacienteService.identificar(paciente);
        this.router.navigate(['/reserva']);
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }
}
