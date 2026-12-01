import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { FilaReporte, Reporte, ReporteService } from '../services/reporte.service';
import { mensajeDeError } from '../services/errores';
import { IconoComponent } from '../compartido/icono.component';

/**
 * Modulo de reportes para recepcion y administracion: citas por estado,
 * especialidad, medico y dia en un periodo, tasa de cancelacion, pacientes
 * nuevos y exportacion del detalle a CSV.
 */
@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [CommonModule, FormsModule, IconoComponent],
  templateUrl: './reportes.component.html'
})
export class ReportesComponent implements OnInit {

  desde = '';
  hasta = '';
  reporte: Reporte | null = null;
  error = '';
  cargando = false;

  constructor(private reportes: ReporteService) {}

  ngOnInit(): void {
    // por defecto: del primer dia del mes actual a 60 dias adelante (la agenda mira al futuro)
    const hoy = new Date();
    this.desde = this.iso(new Date(hoy.getFullYear(), hoy.getMonth(), 1));
    const fin = new Date(hoy);
    fin.setDate(fin.getDate() + 60);
    this.hasta = this.iso(fin);
    this.generar();
  }

  generar(): void {
    this.error = '';
    if (!this.desde || !this.hasta) {
      this.error = 'Indique el período.';
      return;
    }
    this.cargando = true;
    this.reportes.generar(this.desde, this.hasta).subscribe({
      next: (r) => {
        this.cargando = false;
        this.reporte = r;
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  descargarCsv(): void {
    this.error = '';
    this.reportes.csv(this.desde, this.hasta).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const enlace = document.createElement('a');
        enlace.href = url;
        enlace.download = `citas_${this.desde}_${this.hasta}.csv`;
        enlace.click();
        URL.revokeObjectURL(url);
      },
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  /** Ancho de la barra (0-100) relativo a la fila con mas citas. */
  ancho(fila: FilaReporte, filas: FilaReporte[]): number {
    const max = Math.max(...filas.map((f) => f.total), 1);
    return Math.round(fila.total * 100 / max);
  }

  anchoDia(total: number): number {
    const max = Math.max(...(this.reporte?.porDia.map((d) => d.total) ?? [1]), 1);
    return Math.round(total * 100 / max);
  }

  fecha(iso: string): string {
    const [a, m, d] = iso.split('-');
    return `${d}/${m}/${a}`;
  }

  private iso(d: Date): string {
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const dia = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${m}-${dia}`;
  }
}
