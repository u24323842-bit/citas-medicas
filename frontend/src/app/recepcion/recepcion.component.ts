import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Cita, EstadoCita } from '../models/cita';
import { Medico } from '../models/catalogo';
import { Sesion } from '../models/sesion';
import { CitaService } from '../services/cita.service';
import { AdminService } from '../services/admin.service';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';
import { ReprogramarComponent } from '../compartido/reprogramar.component';
import { PaginadorComponent, coincide, paginar } from '../compartido/paginador.component';

const DIAS_CORTOS = ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb'];

/** Citas de un mismo día, para la vista semanal. */
interface GrupoDia {
  fecha: string;
  titulo: string;
  citas: Cita[];
}

/**
 * Agenda (CU-05). Recepción y administración ven toda la clínica, filtran
 * por médico, estado y texto, confirman la llegada, marcan la atención,
 * reprograman y cancelan sin restricción de anticipación. El médico ve solo
 * su propia agenda, del día o de la semana, y marca sus citas como atendidas.
 */
@Component({
  selector: 'app-recepcion',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, ReprogramarComponent, PaginadorComponent],
  templateUrl: './recepcion.component.html'
})
export class RecepcionComponent implements OnInit {

  sesion: Sesion | null = null;
  fecha = new Date().toISOString().substring(0, 10);
  vista: 'dia' | 'semana' = 'dia';
  medicoId = 0;
  estado: EstadoCita | '' = '';
  filtro = '';
  pagina = 1;
  porPagina = 20;
  medicos: Medico[] = [];
  citas: Cita[] = [];
  filtradas: Cita[] = [];
  grupos: GrupoDia[] = [];
  mensaje = '';
  error = '';
  reprogramando: Cita | null = null;

  constructor(private citaService: CitaService,
              private adminService: AdminService,
              private sesionService: SesionService) {}

  ngOnInit(): void {
    this.sesion = this.sesionService.actual();
    if (this.esMedico && this.sesion?.medicoId) {
      this.medicoId = this.sesion.medicoId;
    } else {
      this.adminService.medicos().subscribe({
        next: (lista) => this.medicos = lista,
        error: (e) => this.error = mensajeDeError(e)
      });
    }
    this.cargar();
  }

  get esMedico(): boolean {
    return this.sesion?.rol === 'MEDICO';
  }

  /** Lunes de la semana de la fecha elegida (la semana va de lunes a domingo). */
  get inicioSemana(): string {
    const d = new Date(this.fecha + 'T00:00:00');
    const retroceso = (d.getDay() + 6) % 7;
    d.setDate(d.getDate() - retroceso);
    return this.iso(d);
  }

  get finSemana(): string {
    const d = new Date(this.inicioSemana + 'T00:00:00');
    d.setDate(d.getDate() + 6);
    return this.iso(d);
  }

  cargar(): void {
    this.error = '';
    const desde = this.vista === 'semana' ? this.inicioSemana : this.fecha;
    const hasta = this.vista === 'semana' ? this.finSemana : undefined;
    this.citaService.agenda(desde, hasta, this.medicoId || undefined, this.estado || undefined).subscribe({
      next: (citas) => {
        this.citas = citas;
        this.pagina = 1;
        this.recalcular();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  cambiarVista(vista: 'dia' | 'semana'): void {
    this.vista = vista;
    this.cargar();
  }

  moverSemana(semanas: number): void {
    const d = new Date(this.fecha + 'T00:00:00');
    d.setDate(d.getDate() + 7 * semanas);
    this.fecha = this.iso(d);
    this.cargar();
  }

  /** Aplica el buscador y la paginación y agrupa por día; se llama solo cuando cambian datos o filtros,
   *  para que Angular no vuelva a dibujar las filas en cada ciclo (los botones perderían el clic). */
  recalcular(): void {
    this.filtradas = this.citas.filter((c) =>
      coincide(this.filtro, c.pacienteNombre, c.pacienteDni, c.medicoNombre, c.motivo, c.id));
    const porDia = new Map<string, Cita[]>();
    for (const c of paginar(this.filtradas, this.pagina, this.porPagina)) {
      const dia = c.fechaHora.substring(0, 10);
      porDia.set(dia, [...(porDia.get(dia) ?? []), c]);
    }
    this.grupos = [...porDia.entries()].map(([fecha, citas]) => ({ fecha, titulo: this.tituloDia(fecha), citas }));
  }

  cambiarFiltro(): void {
    this.pagina = 1;
    this.recalcular();
  }

  cambiarPagina(pagina: number): void {
    this.pagina = pagina;
    this.recalcular();
  }

  cambiarPorPagina(porPagina: number): void {
    this.porPagina = porPagina;
    this.pagina = 1;
    this.recalcular();
  }

  tituloDia(iso: string): string {
    const d = new Date(iso + 'T00:00:00');
    return `${DIAS_CORTOS[d.getDay()]} ${iso.substring(8, 10)}/${iso.substring(5, 7)}`;
  }

  cambiarEstado(cita: Cita, valor: EstadoCita): void {
    this.mensaje = '';
    this.error = '';
    this.citaService.cambiarEstado(cita.id, valor).subscribe({
      next: () => {
        this.mensaje = `Cita ${cita.id} marcada como ${valor.toLowerCase()}.`;
        this.cargar();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  cancelar(cita: Cita): void {
    if (!confirm(`¿Cancelar la cita ${cita.id} de ${cita.pacienteNombre} (${this.hora(cita.fechaHora)})?`)) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.citaService.cancelar(cita.id).subscribe({
      next: () => {
        this.mensaje = `Cita ${cita.id} cancelada; el turno quedó libre.`;
        this.cargar();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  iniciarReprogramacion(cita: Cita): void {
    this.mensaje = '';
    this.error = '';
    this.reprogramando = cita;
  }

  reprogramada(cita: Cita): void {
    this.reprogramando = null;
    this.mensaje = `Cita ${cita.id} reprogramada para el ${cita.fechaHora.substring(8, 10)}/${cita.fechaHora.substring(5, 7)}/${cita.fechaHora.substring(0, 4)} ${this.hora(cita.fechaHora)}.`;
    this.cargar();
  }

  activa(cita: Cita): boolean {
    return cita.estado === 'RESERVADA' || cita.estado === 'CONFIRMADA';
  }

  hora(iso: string): string {
    return iso.substring(11, 16);
  }

  get resumen(): string {
    const activas = this.citas.filter((c) => c.estado !== 'CANCELADA').length;
    return `${activas} cita(s) programada(s), ${this.citas.length - activas} cancelada(s)`;
  }

  private iso(d: Date): string {
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const dia = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${m}-${dia}`;
  }
}
