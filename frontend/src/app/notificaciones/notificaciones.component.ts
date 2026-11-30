import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Notificacion, NotificacionService } from '../services/notificacion.service';
import { mensajeDeError } from '../services/errores';

const NOMBRE_TIPO: Record<string, string> = {
  CONFIRMACION: 'Confirmación',
  REPROGRAMACION: 'Reprogramación',
  CANCELACION: 'Cancelación',
  RECORDATORIO: 'Recordatorio 24 h'
};

/**
 * Registro de correos emitidos por el sistema (CU-07), para recepcion y
 * administracion: que se envio, a quien, cuando y con que resultado.
 */
@Component({
  selector: 'app-notificaciones',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './notificaciones.component.html'
})
export class NotificacionesComponent implements OnInit {

  desde = '';
  hasta = '';
  lista: Notificacion[] = [];
  abierta: Notificacion | null = null;
  servidorDeCorreo: boolean | null = null;
  mensaje = '';
  error = '';

  constructor(private notificaciones: NotificacionService) {}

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
      next: (lista) => this.lista = lista,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  ejecutarRecordatorios(): void {
    this.mensaje = '';
    this.error = '';
    this.notificaciones.ejecutarRecordatorios().subscribe({
      next: (r) => {
        this.mensaje = r.emitidos === 0
          ? 'No hay citas en las próximas 24 horas sin recordatorio.'
          : `Se emitieron ${r.emitidos} recordatorio(s).`;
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
