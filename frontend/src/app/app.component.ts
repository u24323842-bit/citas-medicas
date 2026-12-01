import { Component, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';

import { NOMBRE_ROL, Rol, Sesion } from './models/sesion';
import { SesionService } from './services/sesion.service';
import { IconoComponent } from './compartido/icono.component';
import { DialogoComponent } from './compartido/dialogo.component';
import { AvisosComponent } from './compartido/avisos.component';

interface Enlace {
  ruta: string;
  texto: string;
  icono: string;
  exacto?: boolean;
}

/** Grupo del menú: un enlace suelto (sin título) o un desplegable con varios. */
interface Grupo {
  titulo: string;
  icono?: string;
  enlaces: Enlace[];
}

const INICIO: Grupo = { titulo: '', enlaces: [{ ruta: '/panel', texto: 'Inicio', icono: 'inicio' }] };
const AGENDA: Grupo = { titulo: 'Agenda', icono: 'calendario', enlaces: [
  { ruta: '/recepcion', texto: 'Agenda del día', icono: 'calendario', exacto: true },
  { ruta: '/recepcion/ventanilla', texto: 'Ventanilla', icono: 'usuario-mas' }
] };
const GESTION: Grupo = { titulo: 'Gestión', icono: 'grafico', enlaces: [
  { ruta: '/notificaciones', texto: 'Notificaciones', icono: 'campana' },
  { ruta: '/reportes', texto: 'Reportes', icono: 'grafico' }
] };

const MENU: Record<Rol, Grupo[]> = {
  PACIENTE: [
    INICIO,
    { titulo: '', enlaces: [{ ruta: '/reserva', texto: 'Reservar cita', icono: 'calendario-mas' }] },
    { titulo: '', enlaces: [{ ruta: '/mis-citas', texto: 'Mis citas', icono: 'lista' }] }
  ],
  MEDICO: [
    INICIO,
    { titulo: '', enlaces: [{ ruta: '/recepcion', texto: 'Mi agenda', icono: 'calendario' }] }
  ],
  RECEPCIONISTA: [INICIO, AGENDA, GESTION],
  ADMIN: [
    INICIO,
    AGENDA,
    { titulo: 'Administración', icono: 'ajustes', enlaces: [
      { ruta: '/admin/especialidades', texto: 'Especialidades', icono: 'actividad' },
      { ruta: '/admin/medicos', texto: 'Médicos', icono: 'estetoscopio' },
      { ruta: '/admin/usuarios', texto: 'Cuentas', icono: 'usuarios' }
    ] },
    GESTION
  ]
};

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, IconoComponent, DialogoComponent, AvisosComponent],
  template: `
    <header class="cabecera">
      <div class="contenedor barra">
        <a class="marca" routerLink="/">
          <span class="marca-icono"><app-icono nombre="cruz"></app-icono></span>
          <span class="marca-texto">Clínica Vitalis <small>Citas médicas</small></span>
        </a>
        <button type="button" class="hamburguesa" *ngIf="sesion" (click)="menuAbierto = !menuAbierto"
                [attr.aria-expanded]="menuAbierto" aria-label="Abrir el menú">
          <app-icono [nombre]="menuAbierto ? 'cerrar' : 'menu'"></app-icono>
        </button>
        <nav *ngIf="sesion as s" [class.abierto]="menuAbierto">
          <ng-container *ngFor="let g of grupos; let i = index">
            <a *ngIf="!g.titulo" [routerLink]="g.enlaces[0].ruta" routerLinkActive="activo"
               [routerLinkActiveOptions]="{ exact: !!g.enlaces[0].exacto }" (click)="cerrarMenus()">
              <app-icono [nombre]="g.enlaces[0].icono"></app-icono> {{ g.enlaces[0].texto }}
            </a>
            <div class="grupo" *ngIf="g.titulo" [class.desplegado]="grupoAbierto === i">
              <button type="button" (click)="alternarGrupo(i, $event)" [class.activo]="grupoActivo(g)">
                <app-icono [nombre]="g.icono || 'inicio'"></app-icono> {{ g.titulo }} <app-icono nombre="chevron-abajo" class="chevron"></app-icono>
              </button>
              <div class="desplegable">
                <a *ngFor="let e of g.enlaces" [routerLink]="e.ruta" routerLinkActive="activo"
                   [routerLinkActiveOptions]="{ exact: !!e.exacto }" (click)="cerrarMenus()">
                  <app-icono [nombre]="e.icono"></app-icono> {{ e.texto }}
                </a>
              </div>
            </div>
          </ng-container>
          <div class="sesion-movil">
            <span class="avatar">{{ iniciales(s) }}</span>
            <span class="quien">{{ s.nombre }} <small class="rol">{{ nombreRol(s) }}</small></span>
            <button type="button" (click)="salir()"><app-icono nombre="salir"></app-icono> Salir</button>
          </div>
        </nav>
        <div class="sesion">
          <ng-container *ngIf="sesion as s; else entrar">
            <span class="avatar" [title]="s.usuario">{{ iniciales(s) }}</span>
            <span class="quien">{{ s.nombre }} <small class="rol">{{ nombreRol(s) }}</small></span>
            <button type="button" (click)="salir()" title="Cerrar sesión"><app-icono nombre="salir"></app-icono> Salir</button>
          </ng-container>
          <ng-template #entrar>
            <a routerLink="/login" class="boton"><app-icono nombre="entrar"></app-icono> Iniciar sesión</a>
          </ng-template>
        </div>
      </div>
    </header>
    <main class="contenedor">
      <router-outlet></router-outlet>
    </main>
    <footer class="contenedor pie">
      <span>Clínica Vitalis · Sistema Web de Gestión de Citas Médicas</span>
      <span>versión 1.3.0</span>
    </footer>
    <app-dialogo></app-dialogo>
    <app-avisos></app-avisos>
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

  /** Iniciales del nombre para el avatar (máximo dos letras). */
  iniciales(s: Sesion): string {
    return s.nombre.split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0].toUpperCase()).join('');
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
