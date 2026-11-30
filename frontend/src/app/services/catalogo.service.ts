import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Especialidad, Medico } from '../models/catalogo';
import { HorarioAtencion } from '../models/admin';

/** Catalogo de especialidades y medicos publicado por el backend. */
@Injectable({ providedIn: 'root' })
export class CatalogoService {

  private readonly api = environment.apiUrl;

  constructor(private http: HttpClient) {}

  especialidades(): Observable<Especialidad[]> {
    return this.http.get<Especialidad[]>(`${this.api}/especialidades`);
  }

  medicos(especialidadId: number): Observable<Medico[]> {
    return this.http.get<Medico[]>(`${this.api}/medicos`, { params: { especialidadId } });
  }

  /** Bloques de atencion del medico (dia de la semana y rango de horas). */
  horarios(medicoId: number): Observable<HorarioAtencion[]> {
    return this.http.get<HorarioAtencion[]>(`${this.api}/medicos/${medicoId}/horarios`);
  }
}
