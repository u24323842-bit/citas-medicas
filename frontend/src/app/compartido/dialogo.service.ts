import { Injectable } from '@angular/core';

/** Texto y botones de un cuadro de confirmación. */
export interface OpcionesDialogo {
  titulo: string;
  mensaje: string;
  /** Texto del botón que confirma (por defecto "Confirmar"). */
  aceptar?: string;
  /** Texto del botón que cancela (por defecto "Volver"). */
  cancelar?: string;
  /** Acción destructiva: el botón de confirmar se muestra en rojo. */
  peligro?: boolean;
}

interface DialogoPendiente extends OpcionesDialogo {
  resolver: (respuesta: boolean) => void;
}

/**
 * Cuadros de confirmación propios del portal, en lugar del confirm() del navegador.
 * El componente <app-dialogo> (en la raíz) dibuja el cuadro pendiente.
 * Uso: if (!(await this.dialogo.confirmar({ titulo, mensaje, peligro: true }))) { return; }
 */
@Injectable({ providedIn: 'root' })
export class DialogoService {

  pendiente: DialogoPendiente | null = null;

  confirmar(opciones: OpcionesDialogo): Promise<boolean> {
    return new Promise((resolver) => {
      this.pendiente = { ...opciones, resolver };
    });
  }

  responder(respuesta: boolean): void {
    const pendiente = this.pendiente;
    this.pendiente = null;
    pendiente?.resolver(respuesta);
  }
}
