import { HttpErrorResponse } from '@angular/common/http';

/** Extrae el mensaje legible que devuelve la API ({ "mensaje": ... }). */
export function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'No se pudo conectar con el servidor. Intente nuevamente.';
    }
    const cuerpo = error.error as { mensaje?: string } | null;
    if (cuerpo && cuerpo.mensaje) {
      return cuerpo.mensaje;
    }
    return `Error ${error.status} al procesar la solicitud.`;
  }
  return 'Ocurrio un error inesperado.';
}
