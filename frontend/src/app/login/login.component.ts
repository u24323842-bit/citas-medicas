import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { SesionService } from '../services/sesion.service';
import { mensajeDeError } from '../services/errores';
import { PortadaComponent } from '../compartido/portada.component';
import { IconoComponent } from '../compartido/icono.component';

/**
 * Inicio de sesion (CU-01). Los pacientes y los medicos entran con su DNI;
 * recepcion y administracion con su nombre de usuario.
 */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, PortadaComponent, IconoComponent],
  templateUrl: './login.component.html'
})
export class LoginComponent implements OnInit {

  usuario = '';
  clave = '';
  error = '';
  aviso = '';
  cargando = false;

  constructor(private sesion: SesionService,
              private router: Router,
              private ruta: ActivatedRoute) {}

  ngOnInit(): void {
    if (this.sesion.actual()) {
      this.router.navigate([this.sesion.inicioPorRol()]);
      return;
    }
    if (this.ruta.snapshot.queryParamMap.has('expirada')) {
      this.aviso = 'Su sesión expiró. Vuelva a iniciar sesión.';
    }
  }

  entrar(): void {
    this.error = '';
    this.aviso = '';
    if (!this.usuario.trim() || !this.clave) {
      this.error = 'Ingrese su usuario y su contraseña.';
      return;
    }
    this.cargando = true;
    this.sesion.login({ usuario: this.usuario.trim(), clave: this.clave }).subscribe({
      next: () => {
        this.cargando = false;
        this.router.navigate([this.sesion.inicioPorRol()]);
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }
}
