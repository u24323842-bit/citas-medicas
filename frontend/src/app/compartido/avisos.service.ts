import { Injectable } from '@angular/core';

export type TipoAviso = 'exito' | 'error' | 'info';

export interface Aviso {
  id: number;
  tipo: TipoAviso;
  texto: string;
}

/**
 * Avisos flotantes que confirman el resultado de una acción (cita cancelada,
 * cuenta creada, horario guardado) y se cierran solos. Los errores de
 * validación de un formulario se siguen mostrando junto al formulario.
 */
@Injectable({ providedIn: 'root' })
export class AvisosService {

  lista: Aviso[] = [];
  private contador = 0;

  exito(texto: string): void {
    this.agregar('exito', texto, 5000);
  }

  info(texto: string): void {
    this.agregar('info', texto, 6000);
  }

  error(texto: string): void {
    this.agregar('error', texto, 9000);
  }

  cerrar(id: number): void {
    this.lista = this.lista.filter((a) => a.id !== id);
  }

  private agregar(tipo: TipoAviso, texto: string, duracionMs: number): void {
    const id = ++this.contador;
    this.lista = [...this.lista, { id, tipo, texto }];
    setTimeout(() => this.cerrar(id), duracionMs);
  }
}
