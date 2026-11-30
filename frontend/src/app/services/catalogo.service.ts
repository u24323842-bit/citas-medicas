import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Especialidad, Medico } from '../models/catalogo';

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
}
