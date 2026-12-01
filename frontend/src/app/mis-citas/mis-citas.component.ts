import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Cita } from '../models/cita';
import { Sesion } from '../models/sesion';
import { CitaService } from '../services/cita.service';
import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';
import { DialogoService } from '../compartido/dialogo.service';
import { AvisosService } from '../compartido/avisos.service';
import { IconoComponent } from '../compartido/icono.component';
import { VacioComponent } from '../compartido/vacio.component';
import { ReprogramarComponent } from '../compartido/reprogramar.component';
import { PaginadorComponent, paginar } from '../compartido/paginador.component';

/** Horas mínimas de anticipación para cancelar o reprogramar (misma regla que la API, CU-04). */
const ANTICIPACION_HORAS = 4;

/**
 * Módulo "Mis citas": el paciente consulta, reprograma y cancela sus citas
 * sin necesidad de llamar a recepción, y abre el comprobante de cada una.
 */
@Component({
  selector: 'app-mis-citas',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, ReprogramarComponent, PaginadorComponent, IconoComponent, VacioComponent],
  templateUrl: './mis-citas.component.html'
})
export class MisCitasComponent implements OnInit {

  sesion: Sesion | null = null;
  citas: Cita[] = [];
  vista: 'proximas' | 'todas' = 'proximas';
  pagina = 1;
  porPagina = 10;
  mensaje = '';
  error = '';
  reprogramando: Cita | null = null;

  constructor(private citaService: CitaService, private sesionService: SesionService,
              private dialogo: DialogoService, private avisos: AvisosService) {}

  ngOnInit(): void {
    this.sesion = this.sesionService.actual();
    this.cargar();
  }

  cargar(): void {
    if (!this.sesion?.dni) {
      return;
    }
    this.citaService.delPaciente(this.sesion.dni).subscribe({
      next: (citas) => {
        this.citas = citas;
        // si no hay citas próximas, mostrar el historial directamente
        if (this.vista === 'proximas' && !citas.some((c) => this.esVigente(c))) {
          this.vista = 'todas';
        }
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  get proximas(): number {
    return this.citas.filter((c) => this.esVigente(c)).length;
  }

  get filtradas(): Cita[] {
    const lista = this.vista === 'proximas' ? this.citas.filter((c) => this.esVigente(c)) : this.citas;
    return this.vista === 'proximas' ? [...lista].sort((a, b) => a.fechaHora.localeCompare(b.fechaHora)) : lista;
  }

  get visibles(): Cita[] {
    return paginar(this.filtradas, this.pagina, this.porPagina);
  }

  cambiarVista(vista: 'proximas' | 'todas'): void {
    this.vista = vista;
    this.pagina = 1;
  }

  /** Reservada o confirmada y con la anticipación mínima. */
  puedeModificar(cita: Cita): boolean {
    if (cita.estado !== 'RESERVADA' && cita.estado !== 'CONFIRMADA') {
      return false;
    }
    const limite = new Date();
    limite.setHours(limite.getHours() + ANTICIPACION_HORAS);
    return new Date(cita.fechaHora) >= limite;
  }

  esVigente(cita: Cita): boolean {
    return (cita.estado === 'RESERVADA' || cita.estado === 'CONFIRMADA') && new Date(cita.fechaHora) >= new Date();
  }

  async cancelar(cita: Cita): Promise<void> {
    const seguro = await this.dialogo.confirmar({
      titulo: 'Cancelar cita',
      mensaje: `Se cancelará su cita del ${this.fecha(cita.fechaHora)} con ${cita.medicoNombre} (${cita.especialidad}) y el turno quedará libre.`,
      aceptar: 'Cancelar la cita',
      cancelar: 'Mantener la cita',
      peligro: true
    });
    if (!seguro) {
      return;
    }
    this.mensaje = '';
    this.error = '';
    this.citaService.cancelar(cita.id).subscribe({
      next: () => {
        this.avisos.exito('La cita fue cancelada y el turno quedó libre.');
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
    this.avisos.exito(`Cita ${cita.id} reprogramada para el ${this.fecha(cita.fechaHora)} con ${cita.medicoNombre}.`);
    this.cargar();
  }

  fecha(iso: string): string {
    const [f, h] = iso.split('T');
    const [a, m, d] = f.split('-');
    return `${d}/${m}/${a} ${h.substring(0, 5)}`;
  }
}
