import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Usuario, UsuarioRequest } from '../models/admin';
import { NOMBRE_ROL, Rol } from '../models/sesion';
import { AdminService } from '../services/admin.service';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';

/**
 * Administracion: cuentas de acceso. Crea las del personal (recepcion y
 * administracion), activa o desactiva cualquiera y restablece contrasenas.
 */
@Component({
  selector: 'app-admin-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './usuarios.component.html'
})
export class UsuariosComponent implements OnInit {

  usuarios: Usuario[] = [];
  form: UsuarioRequest = { usuario: '', nombre: '', rol: 'RECEPCIONISTA', clave: '' };
  claveNueva: Record<number, string> = {};
  mensaje = '';
  error = '';
  cargando = false;
  mostrarForm = false;

  constructor(private admin: AdminService, private sesion: SesionService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.admin.usuarios().subscribe({
      next: (lista) => this.usuarios = lista,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  nombreRol(rol: Rol): string {
    return NOMBRE_ROL[rol];
  }

  esYo(u: Usuario): boolean {
    return this.sesion.actual()?.usuario === u.usuario;
  }

  crear(): void {
    this.mensaje = '';
    this.error = '';
    if (!this.form.usuario || !this.form.nombre || !this.form.clave) {
      this.error = 'Complete usuario, nombre y contraseña.';
      return;
    }
    this.cargando = true;
    this.admin.crearUsuario(this.form).subscribe({
      next: (u) => {
        this.cargando = false;
        this.mensaje = `Cuenta "${u.usuario}" creada (${this.nombreRol(u.rol)}).`;
        this.form = { usuario: '', nombre: '', rol: 'RECEPCIONISTA', clave: '' };
        this.mostrarForm = false;
        this.cargar();
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  cambiarEstado(u: Usuario): void {
    this.mensaje = '';
    this.error = '';
    this.admin.editarUsuario(u.id, { usuario: u.usuario, nombre: u.nombre, activo: !u.activo }).subscribe({
      next: (actualizado) => {
        this.mensaje = `Cuenta "${u.usuario}" ${actualizado.activo ? 'activada' : 'desactivada'}.`;
        this.cargar();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  restablecerClave(u: Usuario): void {
    const clave = (this.claveNueva[u.id] || '').trim();
    this.mensaje = '';
    this.error = '';
    if (clave.length < 6) {
      this.error = 'La nueva contraseña debe tener al menos 6 caracteres.';
      return;
    }
    this.admin.editarUsuario(u.id, { usuario: u.usuario, nombre: u.nombre, clave }).subscribe({
      next: () => {
        this.mensaje = `Contraseña de "${u.usuario}" restablecida.`;
        this.claveNueva[u.id] = '';
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }
}
