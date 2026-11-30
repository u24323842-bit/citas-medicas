import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

export interface FilaReporte {
  nombre: string;
  detalle: string;
  total: number;
  atendidas: number;
  canceladas: number;
}

export interface FilaDia {
  fecha: string;
  total: number;
  canceladas: number;
}

/** Reporte de un periodo (GET /api/reportes). */
export interface Reporte {
  desde: string;
  hasta: string;
  totalCitas: number;
  reservadas: number;
  confirmadas: number;
  atendidas: number;
  canceladas: number;
  tasaCancelacion: number;
  tasaAtencion: number;
  pacientesNuevos: number;
  porEspecialidad: FilaReporte[];
  porMedico: FilaReporte[];
  porDia: FilaDia[];
}

@Injectable({ providedIn: 'root' })
export class ReporteService {

  private readonly api = `${environment.apiUrl}/reportes`;

  constructor(private http: HttpClient) {}

  generar(desde: string, hasta: string): Observable<Reporte> {
    return this.http.get<Reporte>(this.api, { params: { desde, hasta } });
  }

  /** Detalle de las citas del periodo en CSV, como archivo descargable. */
  csv(desde: string, hasta: string): Observable<Blob> {
    return this.http.get(`${this.api}/citas.csv`, { params: { desde, hasta }, responseType: 'blob' });
  }
}
