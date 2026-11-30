import { Rol } from './sesion';

export type DiaSemana = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY';

export const DIAS: { valor: DiaSemana; nombre: string; corto: string }[] = [
  { valor: 'MONDAY', nombre: 'Lunes', corto: 'Lun' },
  { valor: 'TUESDAY', nombre: 'Martes', corto: 'Mar' },
  { valor: 'WEDNESDAY', nombre: 'Miércoles', corto: 'Mié' },
  { valor: 'THURSDAY', nombre: 'Jueves', corto: 'Jue' },
  { valor: 'FRIDAY', nombre: 'Viernes', corto: 'Vie' },
  { valor: 'SATURDAY', nombre: 'Sábado', corto: 'Sáb' },
  { valor: 'SUNDAY', nombre: 'Domingo', corto: 'Dom' }
];

export function nombreDia(dia: DiaSemana, corto = false): string {
  const d = DIAS.find((x) => x.valor === dia);
  return d ? (corto ? d.corto : d.nombre) : dia;
}

/** Bloque de atencion de un medico (GET/PUT /api/medicos/{id}/horarios). Horas en HH:mm. */
export interface HorarioAtencion {
  id?: number;
  diaSemana: DiaSemana;
  horaInicio: string;
  horaFin: string;
}

/** Bloque de atención con el id de su médico (GET /api/medicos/horarios). */
export interface HorarioResumen extends HorarioAtencion {
  medicoId: number;
}

export interface EspecialidadRequest {
  nombre: string;
  descripcion?: string;
}

export interface MedicoRequest {
  dni: string;
  nombres: string;
  apellidos: string;
  colegiatura: string;
  especialidadId: number;
  clave?: string;
}

export interface Usuario {
  id: number;
  usuario: string;
  nombre: string;
  rol: Rol;
  activo: boolean;
  pacienteId?: number | null;
  medicoId?: number | null;
}

export interface UsuarioRequest {
  usuario: string;
  nombre: string;
  rol?: Rol;
  clave?: string;
  activo?: boolean;
}

/** Resume los bloques de un medico: "Lun-Vie 08:00-14:00; Sab 08:00-13:00". */
export function resumenHorario(bloques: HorarioAtencion[]): string {
  if (!bloques.length) {
    return 'Sin horario de atención definido';
  }
  const porRango = new Map<string, DiaSemana[]>();
  for (const b of bloques) {
    const clave = `${b.horaInicio.substring(0, 5)}-${b.horaFin.substring(0, 5)}`;
    porRango.set(clave, [...(porRango.get(clave) ?? []), b.diaSemana]);
  }
  const partes: { orden: number; texto: string }[] = [];
  for (const [rango, dias] of porRango) {
    const indices = dias.map((d) => DIAS.findIndex((x) => x.valor === d)).sort((a, b) => a - b);
    const consecutivos = indices.every((v, i) => i === 0 || v === indices[i - 1] + 1);
    const texto = consecutivos && indices.length > 2
      ? `${DIAS[indices[0]].corto}-${DIAS[indices[indices.length - 1]].corto}`
      : indices.map((i) => DIAS[i].corto).join(', ');
    partes.push({ orden: indices[0] * 10000 + Number(rango.substring(0, 2)) * 60 + Number(rango.substring(3, 5)), texto: `${texto} ${rango}` });
  }
  return partes.sort((a, b) => a.orden - b.orden).map((p) => p.texto).join('; ');
}
