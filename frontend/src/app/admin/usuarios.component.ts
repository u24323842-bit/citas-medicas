import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Usuario, UsuarioRequest } from '../models/admin';
import { NOMBRE_ROL, Rol } from '../models/sesion';
import { AdminService } from '../services/admin.service';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';
import { PaginadorComponent, coincide, paginar } from '../compartido/paginador.component';

type Pestana = 'PERSONAL' | 'MEDICO' | 'PACIENTE';

/**
 * Administración: cuentas de acceso. Crea las del personal (recepción y
 * administración), activa o desactiva cualquiera y restablece contraseñas.
 * Las cuentas se agrupan en pestañas por tipo, con buscador y paginación.
 */
@Component({
  selector: 'app-admin-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule, PaginadorComponent],
  templateUrl: './usuarios.component.html'
})
export class UsuariosComponent implements OnInit {

  usuarios: Usuario[] = [];
  pestana: Pestana = 'PERSONAL';
  filtro = '';
  estadoFiltro: 'TODAS' | 'ACTIVA' | 'INACTIVA' = 'TODAS';
  pagina = 1;
  porPagina = 20;

  form: UsuarioRequest = { usuario: '', nombre: '', rol: 'RECEPCIONISTA', clave: '' };
  mostrarForm = false;

  /** Cuenta cuya contraseña se está restableciendo (formulario en línea). */
  restableciendo: Usuario | null = null;
  claveNueva = '';
  claveRepetida = '';

  mensaje = '';
  error = '';
  cargando = false;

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

  readonly pestanas: { valor: Pestana; texto: string }[] = [
    { valor: 'PERSONAL', texto: 'Personal' },
    { valor: 'MEDICO', texto: 'Médicos' },
    { valor: 'PACIENTE', texto: 'Pacientes' }
  ];

  cuentasDe(pestana: Pestana): Usuario[] {
    return this.usuarios.filter((u) => pestana === 'PERSONAL'
      ? u.rol === 'RECEPCIONISTA' || u.rol === 'ADMIN'
      : u.rol === pestana);
  }

  cambiarPestana(p: Pestana): void {
    this.pestana = p;
    this.pagina = 1;
    this.restableciendo = null;
  }

  /** Cuentas de la pestaña que pasan el buscador y el filtro de estado. */
  get filtradas(): Usuario[] {
    return this.cuentasDe(this.pestana)
      .filter((u) => this.estadoFiltro === 'TODAS' || (this.estadoFiltro === 'ACTIVA') === u.activo)
      .filter((u) => coincide(this.filtro, u.usuario, u.nombre));
  }

  get visibles(): Usuario[] {
    return paginar(this.filtradas, this.pagina, this.porPagina);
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
        this.cambiarPestana('PERSONAL');
        this.cargar();
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  cambiarEstado(u: Usuario): void {
    const accion = u.activo ? 'desactivar' : 'activar';
    if (!confirm(`¿${accion.charAt(0).toUpperCase() + accion.slice(1)} la cuenta "${u.usuario}" (${u.nombre})?`)) {
      return;
    }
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

  abrirRestablecer(u: Usuario): void {
    this.restableciendo = this.restableciendo?.id === u.id ? null : u;
    this.claveNueva = '';
    this.claveRepetida = '';
    this.error = '';
  }

  restablecerClave(): void {
    const u = this.restableciendo;
    if (!u) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    if (this.claveNueva.length < 6) {
      this.error = 'La nueva contraseña debe tener al menos 6 caracteres.';
      return;
    }
    if (this.claveNueva !== this.claveRepetida) {
      this.error = 'Las contraseñas no coinciden.';
      return;
    }
    this.admin.editarUsuario(u.id, { usuario: u.usuario, nombre: u.nombre, clave: this.claveNueva }).subscribe({
      next: () => {
        this.mensaje = `Contraseña de "${u.usuario}" restablecida.`;
        this.restableciendo = null;
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }
}
