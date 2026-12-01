import { AfterViewChecked, Component, ElementRef, HostListener, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';

import { DialogoService } from './dialogo.service';
import { IconoComponent } from './icono.component';

/** Dibuja el cuadro de confirmación pendiente del DialogoService. Va una sola vez, en la raíz. */
@Component({
  selector: 'app-dialogo',
  standalone: true,
  imports: [CommonModule, IconoComponent],
  template: `
    <div class="dialogo-fondo" *ngIf="dialogo.pendiente as p" (click)="dialogo.responder(false)">
      <div class="dialogo" role="dialog" aria-modal="true" aria-labelledby="dialogo-titulo" (click)="$event.stopPropagation()">
        <div class="dialogo-icono" [class.peligro]="p.peligro">
          <app-icono [nombre]="p.peligro ? 'alerta' : 'info'"></app-icono>
        </div>
        <h3 id="dialogo-titulo">{{ p.titulo }}</h3>
        <p>{{ p.mensaje }}</p>
        <div class="dialogo-acciones">
          <button type="button" #botonCancelar (click)="dialogo.responder(false)">{{ p.cancelar || 'Volver' }}</button>
          <button type="button" class="primario" [class.peligro]="p.peligro" (click)="dialogo.responder(true)">{{ p.aceptar || 'Confirmar' }}</button>
        </div>
      </div>
    </div>
  `
})
export class DialogoComponent implements AfterViewChecked {

  @ViewChild('botonCancelar') botonCancelar?: ElementRef<HTMLButtonElement>;
  private enfocado = false;

  constructor(public dialogo: DialogoService) {}

  ngAfterViewChecked(): void {
    if (this.dialogo.pendiente && !this.enfocado && this.botonCancelar) {
      this.botonCancelar.nativeElement.focus();
      this.enfocado = true;
    }
    if (!this.dialogo.pendiente) {
      this.enfocado = false;
    }
  }

  @HostListener('document:keydown.escape')
  cerrarConEscape(): void {
    if (this.dialogo.pendiente) {
      this.dialogo.responder(false);
    }
  }
}
