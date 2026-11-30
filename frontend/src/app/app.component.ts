import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';

import { NOMBRE_ROL, Sesion } from './models/sesion';
import { SesionService } from './services/sesion.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="cabecera">
      <div class="contenedor barra">
        <h1>Clinica Vitalis</h1>
        <nav *ngIf="sesion as s">
          <ng-container *ngIf="s.rol === 'PACIENTE'">
            <a routerLink="/reserva" routerLinkActive="activo">Reservar cita</a>
            <a routerLink="/mis-citas" routerLinkActive="activo">Mis citas</a>
          </ng-container>
          <ng-container *ngIf="s.rol === 'MEDICO'">
            <a routerLink="/recepcion" routerLinkActive="activo">Mi agenda</a>
          </ng-container>
          <ng-container *ngIf="s.rol === 'RECEPCIONISTA' || s.rol === 'ADMIN'">
            <a routerLink="/recepcion" routerLinkActive="activo" [routerLinkActiveOptions]="{ exact: true }">Agenda del dia</a>
            <a routerLink="/recepcion/ventanilla" routerLinkActive="activo">Ventanilla</a>
            <a routerLink="/notificaciones" routerLinkActive="activo">Notificaciones</a>
            <a routerLink="/reportes" routerLinkActive="activo">Reportes</a>
          </ng-container>
          <ng-container *ngIf="s.rol === 'ADMIN'">
            <a routerLink="/admin/especialidades" routerLinkActive="activo">Especialidades</a>
            <a routerLink="/admin/medicos" routerLinkActive="activo">Medicos</a>
            <a routerLink="/admin/usuarios" routerLinkActive="activo">Cuentas</a>
          </ng-container>
        </nav>
        <div class="sesion">
          <ng-container *ngIf="sesion as s; else entrar">
            <span>{{ s.nombre }} <small class="rol">{{ nombreRol(s) }}</small></span>
            <button type="button" (click)="salir()">Salir</button>
          </ng-container>
          <ng-template #entrar>
            <a routerLink="/login">Iniciar sesion</a>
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

  constructor(private sesionService: SesionService, private router: Router) {}

  get sesion(): Sesion | null {
    return this.sesionService.actual();
  }

  nombreRol(s: Sesion): string {
    return NOMBRE_ROL[s.rol];
  }

  salir(): void {
    this.sesionService.salir();
    this.router.navigate(['/login']);
  }
}
