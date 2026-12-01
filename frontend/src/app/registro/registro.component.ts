import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { RegistroPaciente } from '../models/sesion';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';
import { PortadaComponent } from '../compartido/portada.component';
import { IconoComponent } from '../compartido/icono.component';

/**
 * Registro de un paciente nuevo desde el portal (CU-01). Al terminar,
 * la sesion queda iniciada y pasa directo a reservar.
 */
@Component({
  selector: 'app-registro',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, PortadaComponent, IconoComponent],
  templateUrl: './registro.component.html'
})
export class RegistroComponent {

  datos: RegistroPaciente = { dni: '', nombres: '', apellidos: '', telefono: '', correo: '', clave: '' };
  confirmacion = '';
  error = '';
  cargando = false;

  constructor(private sesion: SesionService, private router: Router) {}

  registrar(): void {
    this.error = '';
    if (!/^\d{8}$/.test(this.datos.dni)) {
      this.error = 'El DNI debe tener 8 dígitos.';
      return;
    }
    if (this.datos.telefono && !/^\d{9}$/.test(this.datos.telefono)) {
      this.error = 'El teléfono debe tener 9 dígitos.';
      return;
    }
    if (this.datos.clave.length < 6) {
      this.error = 'La contraseña debe tener al menos 6 caracteres.';
      return;
    }
    if (this.datos.clave !== this.confirmacion) {
      this.error = 'Las contraseñas no coinciden.';
      return;
    }
    this.cargando = true;
    const envio: RegistroPaciente = { ...this.datos, telefono: this.datos.telefono || undefined };
    this.sesion.registrar(envio).subscribe({
      next: () => {
        this.cargando = false;
        this.router.navigate(['/reserva']);
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }
}
