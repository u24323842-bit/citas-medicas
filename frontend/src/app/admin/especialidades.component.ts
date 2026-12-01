import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Especialidad } from '../models/catalogo';
import { EspecialidadRequest } from '../models/admin';
import { AdminService } from '../services/admin.service';
import { CatalogoService } from '../services/catalogo.service';
import { mensajeDeError } from '../services/errores';
import { DialogoService } from '../compartido/dialogo.service';
import { AvisosService } from '../compartido/avisos.service';
import { IconoComponent } from '../compartido/icono.component';
import { VacioComponent } from '../compartido/vacio.component';

/** Administracion: catalogo de especialidades (CU-08). */
@Component({
  selector: 'app-admin-especialidades',
  standalone: true,
  imports: [CommonModule, FormsModule, IconoComponent, VacioComponent],
  templateUrl: './especialidades.component.html'
})
export class EspecialidadesComponent implements OnInit {

  lista: Especialidad[] = [];
  editandoId: number | null = null;
  form: EspecialidadRequest = { nombre: '', descripcion: '' };
  mensaje = '';
  error = '';
  cargando = false;

  constructor(private catalogo: CatalogoService, private admin: AdminService,
              private dialogo: DialogoService, private avisos: AvisosService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.catalogo.especialidades().subscribe({
      next: (lista) => this.lista = lista,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  nuevo(): void {
    this.editandoId = null;
    this.form = { nombre: '', descripcion: '' };
    this.mensaje = '';
    this.error = '';
  }

  editar(e: Especialidad): void {
    this.editandoId = e.id;
    this.form = { nombre: e.nombre, descripcion: e.descripcion ?? '' };
    this.mensaje = '';
    this.error = '';
  }

  guardar(): void {
    this.mensaje = '';
    this.error = '';
    if (!this.form.nombre.trim()) {
      this.error = 'El nombre es obligatorio.';
      return;
    }
    this.cargando = true;
    const peticion = this.editandoId
      ? this.admin.editarEspecialidad(this.editandoId, this.form)
      : this.admin.crearEspecialidad(this.form);
    peticion.subscribe({
      next: (e) => {
        this.cargando = false;
        const texto = this.editandoId ? `Especialidad "${e.nombre}" actualizada.` : `Especialidad "${e.nombre}" creada.`;
        this.nuevo();
        this.avisos.exito(texto);
        this.cargar();
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  async eliminar(e: Especialidad): Promise<void> {
    const seguro = await this.dialogo.confirmar({
      titulo: 'Eliminar especialidad',
      mensaje: `Se eliminará la especialidad "${e.nombre}" del catálogo. Esta acción no se puede deshacer.`,
      aceptar: 'Eliminar',
      peligro: true
    });
    if (!seguro) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.admin.eliminarEspecialidad(e.id).subscribe({
      next: () => {
        this.avisos.exito(`Especialidad "${e.nombre}" eliminada.`);
        this.cargar();
      },
      error: (err) => this.error = mensajeDeError(err)
    });
  }
}
