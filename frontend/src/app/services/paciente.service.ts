import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Paciente } from '../models/catalogo';

/**
 * Consulta y registro de pacientes para el personal de recepcion.
 * El paciente crea su propia cuenta con SesionService.registrar().
 */
@Injectable({ providedIn: 'root' })
export class PacienteService {

  private readonly api = `${environment.apiUrl}/pacientes`;

  constructor(private http: HttpClient) {}

  buscarPorDni(dni: string): Observable<Paciente> {
    return this.http.get<Paciente>(`${this.api}/${dni}`);
  }

  registrar(paciente: Paciente): Observable<Paciente> {
    return this.http.post<Paciente>(this.api, paciente);
  }
}
