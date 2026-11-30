import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Especialidad, Medico } from '../models/catalogo';
import { MedicoRequest } from '../models/admin';
import { AdminService } from '../services/admin.service';
import { CatalogoService } from '../services/catalogo.service';
import { mensajeDeError } from '../services/errores';

/** Administracion: medicos de la clinica y su cuenta de acceso (CU-08). */
@Component({
  selector: 'app-admin-medicos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './medicos.component.html'
})
export class MedicosComponent implements OnInit {

  medicos: Medico[] = [];
  especialidades: Especialidad[] = [];
  editandoId: number | null = null;
  form: MedicoRequest = this.vacio();
  mensaje = '';
  error = '';
  cargando = false;
  mostrarForm = false;

  constructor(private catalogo: CatalogoService, private admin: AdminService) {}

  ngOnInit(): void {
    this.catalogo.especialidades().subscribe({
      next: (lista) => this.especialidades = lista,
      error: (e) => this.error = mensajeDeError(e)
    });
    this.cargar();
  }

  cargar(): void {
    this.admin.medicos().subscribe({
      next: (lista) => this.medicos = lista,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  nuevo(): void {
    this.editandoId = null;
    this.form = this.vacio();
    this.mostrarForm = true;
    this.mensaje = '';
    this.error = '';
  }

  editar(m: Medico): void {
    this.editandoId = m.id;
    this.form = {
      dni: m.dni, nombres: m.nombres, apellidos: m.apellidos,
      colegiatura: m.colegiatura, especialidadId: m.especialidad.id, clave: ''
    };
    this.mostrarForm = true;
    this.mensaje = '';
    this.error = '';
  }

  cerrar(): void {
    this.mostrarForm = false;
    this.editandoId = null;
  }

  guardar(): void {
    this.mensaje = '';
    this.error = '';
    if (!/^\d{8}$/.test(this.form.dni)) {
      this.error = 'El DNI debe tener 8 digitos.';
      return;
    }
    if (!this.form.especialidadId) {
      this.error = 'Seleccione la especialidad.';
      return;
    }
    if (this.form.clave && this.form.clave.length < 6) {
      this.error = 'La contrasena debe tener al menos 6 caracteres.';
      return;
    }
    const datos: MedicoRequest = { ...this.form, clave: this.form.clave || undefined };
    this.cargando = true;
    const peticion = this.editandoId
      ? this.admin.editarMedico(this.editandoId, datos)
      : this.admin.crearMedico(datos);
    peticion.subscribe({
      next: (m) => {
        this.cargando = false;
        this.mensaje = this.editandoId
          ? `Datos de ${m.nombres} ${m.apellidos} actualizados.`
          : `Medico ${m.nombres} ${m.apellidos} registrado. Su usuario es el DNI ${m.dni}` +
            (datos.clave ? '.' : ' con la contrasena inicial "medico123".') + ' Defina ahora su horario de atencion.';
        this.cerrar();
        this.cargar();
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  eliminar(m: Medico): void {
    if (!confirm(`¿Eliminar al medico ${m.nombres} ${m.apellidos} y su cuenta de acceso?`)) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.admin.eliminarMedico(m.id).subscribe({
      next: () => {
        this.mensaje = `Medico ${m.nombres} ${m.apellidos} eliminado.`;
        this.cargar();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  private vacio(): MedicoRequest {
    return { dni: '', nombres: '', apellidos: '', colegiatura: '', especialidadId: 0, clave: '' };
  }
}
