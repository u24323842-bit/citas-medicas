import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

import { SesionService } from '../services/sesion.service';

/** Ruta raiz: envia a cada usuario a su pantalla inicial segun el rol, o al login. */
@Component({
  selector: 'app-inicio',
  standalone: true,
  template: ''
})
export class InicioComponent implements OnInit {

  constructor(private sesion: SesionService, private router: Router) {}

  ngOnInit(): void {
    this.router.navigate([this.sesion.inicioPorRol()], { replaceUrl: true });
  }
}
