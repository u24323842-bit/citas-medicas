import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Cita, EstadoCita, NuevaCita } from '../models/cita';

/**
 * Consume los servicios REST de citas publicados por el backend.
 */
@Injectable({ providedIn: 'root' })
export class CitaService {

  private readonly api = `${environment.apiUrl}/citas`;

  constructor(private http: HttpClient) {}

  /** Citas del paciente identificado por su DNI. */
  delPaciente(dni: string): Observable<Cita[]> {
    return this.http.get<Cita[]>(this.api, { params: { dni } });
  }

  /** Agenda del dia (fecha AAAA-MM-DD), con filtros opcionales por medico y estado. */
  agendaDelDia(fecha: string, medicoId?: number, estado?: EstadoCita): Observable<Cita[]> {
    return this.agenda(fecha, undefined, medicoId, estado);
  }

  /** Agenda de un dia o de un rango de fechas (inclusive), con filtros opcionales por medico y estado. */
  agenda(fecha: string, hasta?: string, medicoId?: number, estado?: EstadoCita): Observable<Cita[]> {
    const params: Record<string, string | number> = { fecha };
    if (hasta) {
      params['hasta'] = hasta;
    }
    if (medicoId) {
      params['medicoId'] = medicoId;
    }
    if (estado) {
      params['estado'] = estado;
    }
    return this.http.get<Cita[]>(this.api, { params });
  }

  /** Horarios libres (ISO) de un medico en una fecha AAAA-MM-DD. */
  disponibilidad(medicoId: number, fecha: string): Observable<string[]> {
    return this.http.get<string[]>(`${this.api}/disponibilidad`, {
      params: { medicoId, fecha }
    });
  }

  /** Una cita por su codigo (comprobante). */
  obtener(id: number): Observable<Cita> {
    return this.http.get<Cita>(`${this.api}/${id}`);
  }

  reservar(cita: NuevaCita): Observable<Cita> {
    return this.http.post<Cita>(this.api, cita);
  }

  reprogramar(id: number, fechaHora: string): Observable<Cita> {
    return this.http.put<Cita>(`${this.api}/${id}`, null, { params: { fechaHora } });
  }

  cambiarEstado(id: number, valor: EstadoCita): Observable<Cita> {
    return this.http.put<Cita>(`${this.api}/${id}/estado`, null, { params: { valor } });
  }

  cancelar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${id}`);
  }
}
