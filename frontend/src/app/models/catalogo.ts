export interface Especialidad {
  id: number;
  nombre: string;
  descripcion?: string;
}

export interface Medico {
  id: number;
  dni: string;
  nombres: string;
  apellidos: string;
  colegiatura: string;
  especialidad: Especialidad;
}

export interface Paciente {
  id?: number;
  dni: string;
  nombres: string;
  apellidos: string;
  telefono?: string;
  correo: string;
}
