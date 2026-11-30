import { Component, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';

import { NOMBRE_ROL, Rol, Sesion } from './models/sesion';
import { SesionService } from './services/sesion.service';

interface Enlace {
  ruta: string;
  texto: string;
  exacto?: boolean;
}

/** Grupo del menú: un enlace suelto (sin título) o un desplegable con varios. */
interface Grupo {
  titulo: string;
  enlaces: Enlace[];
}

const MENU: Record<Rol, Grupo[]> = {
  PACIENTE: [
    { titulo: '', enlaces: [{ ruta: '/reserva', texto: 'Reservar cita' }] },
    { titulo: '', enlaces: [{ ruta: '/mis-citas', texto: 'Mis citas' }] }
  ],
  MEDICO: [
    { titulo: '', enlaces: [{ ruta: '/recepcion', texto: 'Mi agenda' }] }
  ],
  RECEPCIONISTA: [
    { titulo: 'Agenda', enlaces: [
      { ruta: '/recepcion', texto: 'Agenda del día', exacto: true },
      { ruta: '/recepcion/ventanilla', texto: 'Ventanilla' }
    ] },
    { titulo: 'Gestión', enlaces: [
      { ruta: '/notificaciones', texto: 'Notificaciones' },
      { ruta: '/reportes', texto: 'Reportes' }
    ] }
  ],
  ADMIN: [
    { titulo: 'Agenda', enlaces: [
      { ruta: '/recepcion', texto: 'Agenda del día', exacto: true },
      { ruta: '/recepcion/ventanilla', texto: 'Ventanilla' }
    ] },
    { titulo: 'Administración', enlaces: [
      { ruta: '/admin/especialidades', texto: 'Especialidades' },
      { ruta: '/admin/medicos', texto: 'Médicos' },
      { ruta: '/admin/usuarios', texto: 'Cuentas' }
    ] },
    { titulo: 'Gestión', enlaces: [
      { ruta: '/notificaciones', texto: 'Notificaciones' },
      { ruta: '/reportes', texto: 'Reportes' }
    ] }
  ]
};

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="cabecera">
      <div class="contenedor barra">
        <a class="marca" routerLink="/">Clínica Vitalis</a>
        <button type="button" class="hamburguesa" *ngIf="sesion" (click)="menuAbierto = !menuAbierto"
                [attr.aria-expanded]="menuAbierto" aria-label="Abrir el menú">&#9776;</button>
        <nav *ngIf="sesion as s" [class.abierto]="menuAbierto">
          <ng-container *ngFor="let g of grupos; let i = index">
            <a *ngIf="!g.titulo" [routerLink]="g.enlaces[0].ruta" routerLinkActive="activo"
               [routerLinkActiveOptions]="{ exact: !!g.enlaces[0].exacto }" (click)="cerrarMenus()">{{ g.enlaces[0].texto }}</a>
            <div class="grupo" *ngIf="g.titulo" [class.desplegado]="grupoAbierto === i">
              <button type="button" (click)="alternarGrupo(i, $event)" [class.activo]="grupoActivo(g)">{{ g.titulo }} &#9662;</button>
              <div class="desplegable">
                <a *ngFor="let e of g.enlaces" [routerLink]="e.ruta" routerLinkActive="activo"
                   [routerLinkActiveOptions]="{ exact: !!e.exacto }" (click)="cerrarMenus()">{{ e.texto }}</a>
              </div>
            </div>
          </ng-container>
          <div class="sesion-movil">
            <span>{{ s.nombre }} <small class="rol">{{ nombreRol(s) }}</small></span>
            <button type="button" (click)="salir()">Salir</button>
          </div>
        </nav>
        <div class="sesion">
          <ng-container *ngIf="sesion as s; else entrar">
            <span>{{ s.nombre }} <small class="rol">{{ nombreRol(s) }}</small></span>
            <button type="button" (click)="salir()">Salir</button>
          </ng-container>
          <ng-template #entrar>
            <a routerLink="/login">Iniciar sesión</a>
          </ng-template>
        </div>
      </div>
    </header>
    <main class="contenedor">
      <router-outlet></router-outlet>
    </main>
    <footer class="contenedor pie">Sistema Web de Gestión de Citas Médicas - versión 1.1.0</footer>
  `
})
export class AppComponent {

  menuAbierto = false;
  grupoAbierto: number | null = null;

  constructor(private sesionService: SesionService, private router: Router) {}

  get sesion(): Sesion | null {
    return this.sesionService.actual();
  }

  get grupos(): Grupo[] {
    const s = this.sesion;
    return s ? MENU[s.rol] : [];
  }

  nombreRol(s: Sesion): string {
    return NOMBRE_ROL[s.rol];
  }

  grupoActivo(g: Grupo): boolean {
    const url = this.router.url;
    return g.enlaces.some((e) => e.exacto ? url === e.ruta : url.startsWith(e.ruta));
  }

  alternarGrupo(i: number, evento: Event): void {
    evento.stopPropagation();
    this.grupoAbierto = this.grupoAbierto === i ? null : i;
  }

  cerrarMenus(): void {
    this.grupoAbierto = null;
    this.menuAbierto = false;
  }

  @HostListener('document:click')
  alHacerClicFuera(): void {
    this.grupoAbierto = null;
  }

  salir(): void {
    this.cerrarMenus();
    this.sesionService.salir();
    this.router.navigate(['/login']);
  }
}
