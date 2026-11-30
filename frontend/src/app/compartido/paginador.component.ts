import { Component, EventEmitter, Input, OnChanges, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

/** Tamaños de página ofrecidos; 0 significa "todos". */
const TAMANOS = [10, 20, 50, 0];

/**
 * Paginador reutilizable para las tablas largas: indica el rango visible,
 * permite cambiar de página y elegir cuántas filas mostrar.
 * Uso: <app-paginador [total]="n" [(pagina)]="p" [(porPagina)]="t"></app-paginador>
 * y en la tabla *ngFor="let x of paginar(lista, p, t)".
 */
@Component({
  selector: 'app-paginador',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="paginador" *ngIf="total > 0">
      <span class="rango">Mostrando {{ desde }}–{{ hasta }} de {{ total }}</span>
      <label>
        Por página
        <select [ngModel]="porPagina" (ngModelChange)="cambiarTamano($event)" name="porPagina">
          <option *ngFor="let t of tamanos" [ngValue]="t">{{ t === 0 ? 'Todos' : t }}</option>
        </select>
      </label>
      <div class="botones" *ngIf="paginas > 1">
        <button type="button" (click)="ir(pagina - 1)" [disabled]="pagina <= 1" aria-label="Página anterior">&lsaquo;</button>
        <span>Página {{ pagina }} de {{ paginas }}</span>
        <button type="button" (click)="ir(pagina + 1)" [disabled]="pagina >= paginas" aria-label="Página siguiente">&rsaquo;</button>
      </div>
    </div>
  `
})
export class PaginadorComponent implements OnChanges {

  @Input() total = 0;
  @Input() pagina = 1;
  @Input() porPagina = 20;
  @Output() paginaChange = new EventEmitter<number>();
  @Output() porPaginaChange = new EventEmitter<number>();

  readonly tamanos = TAMANOS;

  get paginas(): number {
    return this.porPagina === 0 ? 1 : Math.max(1, Math.ceil(this.total / this.porPagina));
  }

  get desde(): number {
    return this.porPagina === 0 ? 1 : (this.pagina - 1) * this.porPagina + 1;
  }

  get hasta(): number {
    return this.porPagina === 0 ? this.total : Math.min(this.total, this.pagina * this.porPagina);
  }

  ngOnChanges(): void {
    if (this.pagina > this.paginas) {
      this.ir(this.paginas);
    }
  }

  ir(pagina: number): void {
    const destino = Math.min(Math.max(1, pagina), this.paginas);
    if (destino !== this.pagina) {
      this.pagina = destino;
      this.paginaChange.emit(destino);
    }
  }

  cambiarTamano(tamano: number): void {
    this.porPagina = tamano;
    this.porPaginaChange.emit(tamano);
    this.ir(1);
  }
}

/** Devuelve la porción de la lista que corresponde a la página (porPagina 0 = todas). */
export function paginar<T>(lista: T[], pagina: number, porPagina: number): T[] {
  if (porPagina === 0) {
    return lista;
  }
  const inicio = (pagina - 1) * porPagina;
  return lista.slice(inicio, inicio + porPagina);
}

/** Verdadero si alguno de los textos contiene la búsqueda (sin distinguir mayúsculas ni tildes). */
export function coincide(busqueda: string, ...textos: (string | number | null | undefined)[]): boolean {
  const q = normalizar(busqueda.trim());
  if (!q) {
    return true;
  }
  return textos.some((t) => normalizar(String(t ?? '')).includes(q));
}

function normalizar(texto: string): string {
  return texto.toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '');
}
