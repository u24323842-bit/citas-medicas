import { Injectable } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterStateSnapshot, TitleStrategy } from '@angular/router';

const NOMBRE_SITIO = 'Clínica Vitalis';

/** Título de la pestaña del navegador: "Pantalla · Clínica Vitalis", a partir del `title` de cada ruta. */
@Injectable({ providedIn: 'root' })
export class TituloVitalis extends TitleStrategy {

  constructor(private readonly titulo: Title) {
    super();
  }

  override updateTitle(estado: RouterStateSnapshot): void {
    const pantalla = this.buildTitle(estado);
    this.titulo.setTitle(pantalla ? `${pantalla} · ${NOMBRE_SITIO}` : `${NOMBRE_SITIO} · Citas médicas`);
  }
}
