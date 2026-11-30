export type Rol = 'PACIENTE' | 'RECEPCIONISTA' | 'MEDICO' | 'ADMIN';

/** Sesion devuelta por POST /api/auth/login y /api/auth/registro. */
export interface Sesion {
  token: string;
  usuario: string;
  nombre: string;
  rol: Rol;
  pacienteId?: number | null;
  dni?: string | null;
  medicoId?: number | null;
}

export interface Credenciales {
  usuario: string;
  clave: string;
}

/** Datos con los que el paciente crea su cuenta (POST /api/auth/registro). */
export interface RegistroPaciente {
  dni: string;
  nombres: string;
  apellidos: string;
  telefono?: string;
  correo: string;
  clave: string;
}

export const NOMBRE_ROL: Record<Rol, string> = {
  PACIENTE: 'Paciente',
  RECEPCIONISTA: 'Recepción',
  MEDICO: 'Médico',
  ADMIN: 'Administrador'
};
