import { Component } from '@angular/core';

import { IconoComponent } from './icono.component';

/**
 * Portada de las pantallas públicas (inicio de sesión y registro): a la izquierda
 * la marca y lo que ofrece el portal, a la derecha el formulario proyectado.
 */
@Component({
  selector: 'app-portada',
  standalone: true,
  imports: [IconoComponent],
  template: `
    <div class="portada">
      <aside class="portada-marca">
        <span class="marca-icono grande"><app-icono nombre="cruz"></app-icono></span>
        <h1>Clínica Vitalis</h1>
        <p class="lema">Reserve, reprograme y consulte sus citas médicas en línea, sin llamar ni hacer cola.</p>
        <ul class="beneficios">
          <li><app-icono nombre="calendario-mas"></app-icono> <span><strong>Reserva en línea</strong> en 12 especialidades, eligiendo médico y turno.</span></li>
          <li><app-icono nombre="correo"></app-icono> <span><strong>Confirmación y recordatorio</strong> por correo 24 horas antes.</span></li>
          <li><app-icono nombre="documento"></app-icono> <span><strong>Comprobante digital</strong> con el código de su cita.</span></li>
        </ul>
      </aside>
      <ng-content></ng-content>
    </div>
  `
})
export class PortadaComponent {}
