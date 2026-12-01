import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Especialidad, Medico } from '../models/catalogo';
import { MedicoRequest, resumenHorario } from '../models/admin';
import { AdminService } from '../services/admin.service';
import { CatalogoService } from '../services/catalogo.service';
import { mensajeDeError } from '../services/errores';
import { DialogoService } from '../compartido/dialogo.service';
import { AvisosService } from '../compartido/avisos.service';
import { IconoComponent } from '../compartido/icono.component';
import { VacioComponent } from '../compartido/vacio.component';

/** Médicos de una especialidad, para la tabla agrupada. */
interface GrupoEspecialidad {
  nombre: string;
  medicos: Medico[];
}

/** Administración: médicos de la clínica y su cuenta de acceso (CU-08). */
@Component({
  selector: 'app-admin-medicos',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, IconoComponent, VacioComponent],
  templateUrl: './medicos.component.html'
})
export class MedicosComponent implements OnInit {

  medicos: Medico[] = [];
  especialidades: Especialidad[] = [];
  horarios = new Map<number, string>();
  grupos: GrupoEspecialidad[] = [];
  totalFiltrado = 0;
  filtro = '';
  especialidadFiltro = 0;
  editandoId: number | null = null;
  form: MedicoRequest = this.vacio();
  mensaje = '';
  error = '';
  cargando = false;
  mostrarForm = false;

  constructor(private catalogo: CatalogoService, private admin: AdminService,
              private dialogo: DialogoService, private avisos: AvisosService) {}

  ngOnInit(): void {
    this.catalogo.especialidades().subscribe({
      next: (lista) => this.especialidades = lista,
      error: (e) => this.error = mensajeDeError(e)
    });
    this.cargar();
  }

  cargar(): void {
    this.admin.medicos().subscribe({
      next: (lista) => {
        this.medicos = lista;
        this.recalcular();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
    this.admin.todosLosHorarios().subscribe({
      next: (bloques) => {
        const porMedico = new Map<number, typeof bloques>();
        for (const b of bloques) {
          porMedico.set(b.medicoId, [...(porMedico.get(b.medicoId) ?? []), b]);
        }
        this.horarios = new Map([...porMedico].map(([id, lista]) => [id, resumenHorario(lista)]));
      },
      error: () => this.horarios = new Map()
    });
  }

  /** Aplica buscador y filtro y agrupa por especialidad; solo se recalcula cuando cambian datos o filtros. */
  recalcular(): void {
    const texto = this.filtro.trim().toLowerCase();
    const filtrados = this.medicos.filter((m) =>
      (!this.especialidadFiltro || m.especialidad.id === this.especialidadFiltro) &&
      (!texto || `${m.nombres} ${m.apellidos} ${m.apellidos} ${m.nombres} ${m.dni} ${m.colegiatura}`.toLowerCase().includes(texto))
    );
    const porEspecialidad = new Map<string, Medico[]>();
    for (const m of filtrados) {
      porEspecialidad.set(m.especialidad.nombre, [...(porEspecialidad.get(m.especialidad.nombre) ?? []), m]);
    }
    this.grupos = [...porEspecialidad.entries()]
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([nombre, medicos]) => ({ nombre, medicos: medicos.sort((a, b) => a.apellidos.localeCompare(b.apellidos)) }));
    this.totalFiltrado = filtrados.length;
  }

  get resumen(): string {
    const especialidadesConMedicos = new Set(this.medicos.map((m) => m.especialidad.id)).size;
    return `${this.medicos.length} médicos en ${especialidadesConMedicos} especialidades`;
  }

  horarioDe(m: Medico): string {
    return this.horarios.get(m.id) ?? 'Sin horario definido';
  }

  sinHorario(m: Medico): boolean {
    return !this.horarios.has(m.id);
  }

  limpiarFiltros(): void {
    this.filtro = '';
    this.especialidadFiltro = 0;
    this.recalcular();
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
      this.error = 'El DNI debe tener 8 dígitos.';
      return;
    }
    if (!this.form.colegiatura.trim()) {
      this.error = 'Indique la colegiatura (por ejemplo CMP 012345).';
      return;
    }
    if (!this.form.especialidadId) {
      this.error = 'Seleccione la especialidad.';
      return;
    }
    if (this.form.clave && this.form.clave.length < 6) {
      this.error = 'La contraseña debe tener al menos 6 caracteres.';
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
        this.avisos.exito(this.editandoId
          ? `Datos de ${m.nombres} ${m.apellidos} actualizados.`
          : `Médico ${m.nombres} ${m.apellidos} registrado. Su usuario es el DNI ${m.dni}` +
            (datos.clave ? '.' : ' con la contraseña inicial "medico123".') + ' Defina ahora su horario de atención.');
        this.cerrar();
        this.cargar();
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  async eliminar(m: Medico): Promise<void> {
    const seguro = await this.dialogo.confirmar({
      titulo: 'Eliminar médico',
      mensaje: `Se eliminará a ${m.nombres} ${m.apellidos} (${m.especialidad.nombre}) junto con su cuenta de acceso y su horario de atención.`,
      aceptar: 'Eliminar',
      peligro: true
    });
    if (!seguro) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.admin.eliminarMedico(m.id).subscribe({
      next: () => {
        this.avisos.exito(`Médico ${m.nombres} ${m.apellidos} eliminado.`);
        this.cargar();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  private vacio(): MedicoRequest {
    return { dni: '', nombres: '', apellidos: '', colegiatura: '', especialidadId: 0, clave: '' };
  }
}
