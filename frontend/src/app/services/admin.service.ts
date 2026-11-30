import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Especialidad, Medico } from '../models/catalogo';
import { EspecialidadRequest, HorarioAtencion, HorarioResumen, MedicoRequest, Usuario, UsuarioRequest } from '../models/admin';

/** Mantenimiento del catalogo, horarios y cuentas (rol ADMIN, CU-08). */
@Injectable({ providedIn: 'root' })
export class AdminService {

  private readonly api = environment.apiUrl;

  constructor(private http: HttpClient) {}

  // Especialidades
  crearEspecialidad(datos: EspecialidadRequest): Observable<Especialidad> {
    return this.http.post<Especialidad>(`${this.api}/especialidades`, datos);
  }

  editarEspecialidad(id: number, datos: EspecialidadRequest): Observable<Especialidad> {
    return this.http.put<Especialidad>(`${this.api}/especialidades/${id}`, datos);
  }

  eliminarEspecialidad(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/especialidades/${id}`);
  }

  // Medicos
  medicos(): Observable<Medico[]> {
    return this.http.get<Medico[]>(`${this.api}/medicos`);
  }

  medico(id: number): Observable<Medico> {
    return this.http.get<Medico>(`${this.api}/medicos/${id}`);
  }

  crearMedico(datos: MedicoRequest): Observable<Medico> {
    return this.http.post<Medico>(`${this.api}/medicos`, datos);
  }

  editarMedico(id: number, datos: MedicoRequest): Observable<Medico> {
    return this.http.put<Medico>(`${this.api}/medicos/${id}`, datos);
  }

  eliminarMedico(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/medicos/${id}`);
  }

  /** Bloques de atención de todos los médicos (para el panel de médicos). */
  todosLosHorarios(): Observable<HorarioResumen[]> {
    return this.http.get<HorarioResumen[]>(`${this.api}/medicos/horarios`);
  }

  // Horarios de atencion
  horarios(medicoId: number): Observable<HorarioAtencion[]> {
    return this.http.get<HorarioAtencion[]>(`${this.api}/medicos/${medicoId}/horarios`);
  }

  definirHorarios(medicoId: number, bloques: HorarioAtencion[]): Observable<HorarioAtencion[]> {
    return this.http.put<HorarioAtencion[]>(`${this.api}/medicos/${medicoId}/horarios`, bloques);
  }

  // Cuentas
  usuarios(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(`${this.api}/usuarios`);
  }

  crearUsuario(datos: UsuarioRequest): Observable<Usuario> {
    return this.http.post<Usuario>(`${this.api}/usuarios`, datos);
  }

  editarUsuario(id: number, datos: UsuarioRequest): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.api}/usuarios/${id}`, datos);
  }
}
