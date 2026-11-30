import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';

import { Paciente } from './models/catalogo';
import { PacienteService } from './services/paciente.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="cabecera">
      <div class="contenedor barra">
        <h1>Clinica Vitalis</h1>
        <nav>
          <a routerLink="/reserva" routerLinkActive="activo">Reservar cita</a>
          <a routerLink="/mis-citas" routerLinkActive="activo">Mis citas</a>
          <a routerLink="/recepcion" routerLinkActive="activo">Recepcion</a>
        </nav>
        <div class="sesion">
          <ng-container *ngIf="paciente; else identificar">
            <span>{{ paciente.nombres }} {{ paciente.apellidos }}</span>
            <button type="button" (click)="salir()">Salir</button>
          </ng-container>
          <ng-template #identificar>
            <a routerLink="/paciente">Identificarse</a>
          </ng-template>
        </div>
      </div>
    </header>
    <main class="contenedor">
      <router-outlet></router-outlet>
    </main>
    <footer class="contenedor pie">Sistema Web de Gestion de Citas Medicas - version 1.1.0</footer>
  `
})
export class AppComponent {

  constructor(private pacienteService: PacienteService, private router: Router) {}

  get paciente(): Paciente | null {
    return this.pacienteService.actual();
  }

  salir(): void {
    this.pacienteService.salir();
    this.router.navigate(['/paciente']);
  }
}
