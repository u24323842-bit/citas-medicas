import { Component, Input } from '@angular/core';

import { IconoComponent } from './icono.component';

/**
 * Estado vacío de una lista: icono, título y, proyectado, el texto o la acción sugerida.
 * Uso: <app-vacio icono="calendario" titulo="Sin citas">Reserve su primera cita.</app-vacio>
 */
@Component({
  selector: 'app-vacio',
  standalone: true,
  imports: [IconoComponent],
  template: `
    <div class="vacio">
      <span class="vacio-icono"><app-icono [nombre]="icono"></app-icono></span>
      <h3>{{ titulo }}</h3>
      <p><ng-content></ng-content></p>
    </div>
  `
})
export class VacioComponent {
  @Input() icono = 'bandeja';
  @Input() titulo = 'No hay datos';
}
