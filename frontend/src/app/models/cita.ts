export type EstadoCita = 'RESERVADA' | 'CONFIRMADA' | 'ATENDIDA' | 'CANCELADA';

/** Cita tal como la devuelve la API (GET /api/citas). */
export interface Cita {
  id: number;
  fechaHora: string;
  estado: EstadoCita;
  motivo?: string;
  pacienteId: number;
  pacienteDni: string;
  pacienteNombre: string;
  medicoId: number;
  medicoNombre: string;
  especialidad: string;
}

/** Datos que se envian para reservar (POST /api/citas). */
export interface NuevaCita {
  pacienteId: number;
  medicoId: number;
  fechaHora: string;
  motivo?: string;
}
