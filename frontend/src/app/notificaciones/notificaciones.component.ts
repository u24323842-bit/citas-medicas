import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Notificacion, NotificacionService } from '../services/notificacion.service';
import { mensajeDeError } from '../services/errores';
import { AvisosService } from '../compartido/avisos.service';
import { IconoComponent } from '../compartido/icono.component';
import { VacioComponent } from '../compartido/vacio.component';
import { PaginadorComponent, coincide, paginar } from '../compartido/paginador.component';

const NOMBRE_TIPO: Record<string, string> = {
  CONFIRMACION: 'Confirmación',
  REPROGRAMACION: 'Reprogramación',
  CANCELACION: 'Cancelación',
  RECORDATORIO: 'Recordatorio 24 h'
};

/**
 * Registro de correos emitidos por el sistema (CU-07), para recepción y
 * administración: qué se envió, a quién, cuándo y con qué resultado.
 */
@Component({
  selector: 'app-notificaciones',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, PaginadorComponent, IconoComponent, VacioComponent],
  templateUrl: './notificaciones.component.html'
})
export class NotificacionesComponent implements OnInit {

  desde = '';
  hasta = '';
  filtro = '';
  tipoFiltro = '';
  pagina = 1;
  porPagina = 20;
  lista: Notificacion[] = [];
  abierta: Notificacion | null = null;
  servidorDeCorreo: boolean | null = null;
  mensaje = '';
  error = '';

  readonly tipos = Object.entries(NOMBRE_TIPO).map(([valor, texto]) => ({ valor, texto }));

  constructor(private notificaciones: NotificacionService, private avisos: AvisosService) {}

  ngOnInit(): void {
    this.notificaciones.estado().subscribe({
      next: (e) => this.servidorDeCorreo = e.servidorDeCorreo,
      error: () => this.servidorDeCorreo = null
    });
    this.cargar();
  }

  cargar(): void {
    this.error = '';
    this.notificaciones.listar(this.desde || undefined, this.hasta || undefined).subscribe({
      next: (lista) => {
        this.lista = lista;
        this.pagina = 1;
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  get filtradas(): Notificacion[] {
    return this.lista
      .filter((n) => !this.tipoFiltro || n.tipo === this.tipoFiltro)
      .filter((n) => coincide(this.filtro, n.pacienteNombre, n.destinatario, n.asunto, n.citaId));
  }

  get visibles(): Notificacion[] {
    return paginar(this.filtradas, this.pagina, this.porPagina);
  }

  ejecutarRecordatorios(): void {
    this.mensaje = '';
    this.error = '';
    this.notificaciones.ejecutarRecordatorios().subscribe({
      next: (r) => {
        this.avisos.exito(r.emitidos === 0
          ? 'No hay citas en las próximas 24 horas sin recordatorio.'
          : `Se emitieron ${r.emitidos} recordatorio(s).`);
        this.cargar();
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  nombreTipo(tipo: string): string {
    return NOMBRE_TIPO[tipo] ?? tipo;
  }

  fecha(iso: string): string {
    const [f, h] = iso.split('T');
    const [a, m, d] = f.split('-');
    return `${d}/${m}/${a} ${h.substring(0, 5)}`;
  }

  estadoVisual(estado: string): string {
    switch (estado) {
      case 'ENVIADA':
        return 'ATENDIDA';
      case 'FALLIDA':
        return 'CANCELADA';
      case 'REGISTRADA':
        return 'CONFIRMADA';
      default:
        return 'RESERVADA';
    }
  }
}
