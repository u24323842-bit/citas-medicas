import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Paciente } from '../models/catalogo';

const CLAVE_SESION = 'vitalis.paciente';

/**
 * Registro y consulta de pacientes. El paciente identificado se guarda en
 * el navegador para que el portal sepa quien reserva.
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

  /** Paciente identificado en este navegador, o null. */
  actual(): Paciente | null {
    try {
      const guardado = localStorage.getItem(CLAVE_SESION);
      return guardado ? JSON.parse(guardado) as Paciente : null;
    } catch {
      return null;
    }
  }

  identificar(paciente: Paciente): void {
    try {
      localStorage.setItem(CLAVE_SESION, JSON.stringify(paciente));
    } catch {
      /* almacenamiento no disponible: la sesion dura lo que dure la pagina */
    }
  }

  salir(): void {
    try {
      localStorage.removeItem(CLAVE_SESION);
    } catch {
      /* nada que limpiar */
    }
  }
}
