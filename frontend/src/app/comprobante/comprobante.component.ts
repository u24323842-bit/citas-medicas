import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { Cita } from '../models/cita';
import { CitaService } from '../services/cita.service';
import { SesionService } from '../services/sesion.service';
import { Notificacion, NotificacionService } from '../services/notificacion.service';
import { mensajeDeError } from '../services/errores';
import { IconoComponent } from '../compartido/icono.component';

/**
 * Comprobante digital de la cita (CU-03): reemplaza el comprobante impreso
 * en ventanilla del sistema heredado. Se puede imprimir o guardar en PDF
 * desde el navegador.
 */
@Component({
  selector: 'app-comprobante',
  standalone: true,
  imports: [CommonModule, RouterLink, IconoComponent],
  templateUrl: './comprobante.component.html'
})
export class ComprobanteComponent implements OnInit {

  cita: Cita | null = null;
  notificaciones: Notificacion[] = [];
  error = '';
  emitido = new Date();

  constructor(private ruta: ActivatedRoute,
              private citaService: CitaService,
              private sesion: SesionService,
              private notificacionService: NotificacionService) {}

  ngOnInit(): void {
    const id = Number(this.ruta.snapshot.paramMap.get('id'));
    this.citaService.obtener(id).subscribe({
      next: (cita) => this.cita = cita,
      error: (e) => this.error = mensajeDeError(e)
    });
    this.notificacionService.deLaCita(id).subscribe({
      next: (lista) => this.notificaciones = lista,
      error: () => this.notificaciones = []
    });
  }

  fechaHora(iso: string): string {
    return `${this.fecha(iso)} ${this.hora(iso)}`;
  }

  /** Código de seis dígitos, como en el comprobante impreso del sistema anterior. */
  get codigo(): string {
    return String(this.cita?.id ?? '').padStart(6, '0');
  }

  get volverA(): string {
    return this.sesion.tiene('PACIENTE') ? '/mis-citas' : '/recepcion';
  }

  fecha(iso: string): string {
    const [f, h] = iso.split('T');
    const [a, m, d] = f.split('-');
    return `${d}/${m}/${a}`;
  }

  hora(iso: string): string {
    return iso.substring(11, 16);
  }

  imprimir(): void {
    window.print();
  }
}
