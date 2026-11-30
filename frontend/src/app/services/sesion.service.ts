import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { environment } from '../../environments/environment';
import { Credenciales, RegistroPaciente, Rol, Sesion } from '../models/sesion';

const CLAVE_SESION = 'vitalis.sesion';

/**
 * Inicio de sesion, registro de pacientes y sesion vigente (CU-01).
 * La sesion (token JWT y datos del usuario) se guarda en el navegador y el
 * interceptor la envia en cada peticion a la API.
 */
@Injectable({ providedIn: 'root' })
export class SesionService {

  private readonly api = `${environment.apiUrl}/auth`;

  constructor(private http: HttpClient) {}

  login(credenciales: Credenciales): Observable<Sesion> {
    return this.http.post<Sesion>(`${this.api}/login`, credenciales)
      .pipe(tap((sesion) => this.guardar(sesion)));
  }

  registrar(datos: RegistroPaciente): Observable<Sesion> {
    return this.http.post<Sesion>(`${this.api}/registro`, datos)
      .pipe(tap((sesion) => this.guardar(sesion)));
  }

  salir(): void {
    try {
      localStorage.removeItem(CLAVE_SESION);
    } catch {
      /* nada que limpiar */
    }
  }

  /** Sesion iniciada en este navegador, o null. */
  actual(): Sesion | null {
    try {
      const guardada = localStorage.getItem(CLAVE_SESION);
      return guardada ? JSON.parse(guardada) as Sesion : null;
    } catch {
      return null;
    }
  }

  token(): string | null {
    return this.actual()?.token ?? null;
  }

  tiene(...roles: Rol[]): boolean {
    const sesion = this.actual();
    return !!sesion && roles.includes(sesion.rol);
  }

  /** Pantalla inicial segun el rol del usuario. */
  inicioPorRol(): string {
    switch (this.actual()?.rol) {
      case 'PACIENTE':
        return '/reserva';
      case 'RECEPCIONISTA':
      case 'ADMIN':
      case 'MEDICO':
        return '/recepcion';
      default:
        return '/login';
    }
  }

  private guardar(sesion: Sesion): void {
    try {
      localStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
    } catch {
      /* almacenamiento no disponible: la sesion dura lo que dure la pagina */
    }
  }
}
