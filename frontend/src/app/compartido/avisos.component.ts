import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

import { AvisosService } from './avisos.service';
import { IconoComponent } from './icono.component';

const ICONO_POR_TIPO = { exito: 'check-circulo', error: 'error-circulo', info: 'info' } as const;

/** Pila de avisos flotantes (abajo a la derecha). Va una sola vez, en la raíz. */
@Component({
  selector: 'app-avisos',
  standalone: true,
  imports: [CommonModule, IconoComponent],
  template: `
    <div class="avisos-flotantes" aria-live="polite">
      <div class="aviso-flotante" *ngFor="let a of avisos.lista" [attr.data-tipo]="a.tipo" role="status">
        <app-icono [nombre]="icono(a.tipo)"></app-icono>
        <span>{{ a.texto }}</span>
        <button type="button" class="cerrar" (click)="avisos.cerrar(a.id)" aria-label="Cerrar aviso">
          <app-icono nombre="cerrar"></app-icono>
        </button>
      </div>
    </div>
  `
})
export class AvisosComponent {

  constructor(public avisos: AvisosService) {}

  icono(tipo: keyof typeof ICONO_POR_TIPO): string {
    return ICONO_POR_TIPO[tipo];
  }
}
