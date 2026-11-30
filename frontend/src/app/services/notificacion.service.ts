import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

export type TipoNotificacion = 'CONFIRMACION' | 'REPROGRAMACION' | 'CANCELACION' | 'RECORDATORIO';
export type EstadoNotificacion = 'PENDIENTE' | 'ENVIADA' | 'FALLIDA' | 'REGISTRADA';

/** Correo registrado por el sistema para una cita (GET /api/notificaciones). */
export interface Notificacion {
  id: number;
  citaId: number;
  pacienteNombre: string;
  tipo: TipoNotificacion;
  destinatario: string;
  asunto: string;
  cuerpo: string;
  estado: EstadoNotificacion;
  creadaEn: string;
  enviadaEn?: string | null;
  error?: string | null;
}

@Injectable({ providedIn: 'root' })
export class NotificacionService {

  private readonly api = `${environment.apiUrl}/notificaciones`;

  constructor(private http: HttpClient) {}

  listar(desde?: string, hasta?: string): Observable<Notificacion[]> {
    const params: Record<string, string> = {};
    if (desde && hasta) {
      params['desde'] = desde;
      params['hasta'] = hasta;
    }
    return this.http.get<Notificacion[]>(this.api, { params });
  }

  deLaCita(citaId: number): Observable<Notificacion[]> {
    return this.http.get<Notificacion[]>(`${this.api}/cita/${citaId}`);
  }

  estado(): Observable<{ servidorDeCorreo: boolean }> {
    return this.http.get<{ servidorDeCorreo: boolean }>(`${this.api}/estado`);
  }

  ejecutarRecordatorios(): Observable<{ emitidos: number }> {
    return this.http.post<{ emitidos: number }>(`${this.api}/recordatorios`, null);
  }
}
