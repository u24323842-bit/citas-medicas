import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Especialidad, Medico, Paciente } from '../models/catalogo';
import { Cita } from '../models/cita';
import { resumenHorario } from '../models/admin';
import { CatalogoService } from '../services/catalogo.service';
import { CitaService } from '../services/cita.service';
import { PacienteService } from '../services/paciente.service';
import { mensajeDeError } from '../services/errores';
import { AvisosService } from '../compartido/avisos.service';
import { IconoComponent } from '../compartido/icono.component';

/**
 * Ventanilla de recepcion: busca o registra al paciente por DNI y reserva
 * la cita a su nombre (el paciente que llama o se acerca a la clinica).
 */
@Component({
  selector: 'app-ventanilla',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, IconoComponent],
  templateUrl: './ventanilla.component.html'
})
export class VentanillaComponent implements OnInit {

  dni = '';
  paciente: Paciente | null = null;
  mostrarRegistro = false;
  nuevo: Paciente = { dni: '', nombres: '', apellidos: '', telefono: '', correo: '' };

  especialidades: Especialidad[] = [];
  medicos: Medico[] = [];
  especialidadId = 0;
  medicoId = 0;
  fecha = '';
  motivo = '';
  horarioMedico = '';
  fechaMinima = new Date().toISOString().substring(0, 10);
  horariosLibres: string[] = [];
  buscado = false;
  ultimaCita: Cita | null = null;

  mensaje = '';
  aviso = '';
  error = '';
  cargando = false;

  constructor(private pacienteService: PacienteService,
              private catalogo: CatalogoService,
              private citaService: CitaService,
              private avisos: AvisosService) {}

  ngOnInit(): void {
    this.catalogo.especialidades().subscribe({
      next: (lista) => this.especialidades = lista,
      error: (e) => this.error = mensajeDeError(e)
    });
  }

  buscarPaciente(): void {
    this.limpiarMensajes();
    this.paciente = null;
    this.mostrarRegistro = false;
    if (!/^\d{8}$/.test(this.dni)) {
      this.error = 'Ingrese un DNI de 8 dígitos.';
      return;
    }
    this.cargando = true;
    this.pacienteService.buscarPorDni(this.dni).subscribe({
      next: (p) => {
        this.cargando = false;
        this.paciente = p;
      },
      error: (e) => {
        this.cargando = false;
        if (e.status === 404) {
          this.mostrarRegistro = true;
          this.nuevo = { dni: this.dni, nombres: '', apellidos: '', telefono: '', correo: '' };
          this.aviso = 'El DNI no está registrado. Complete la ficha del paciente.';
        } else {
          this.error = mensajeDeError(e);
        }
      }
    });
  }

  registrarPaciente(): void {
    this.limpiarMensajes();
    this.cargando = true;
    const datos: Paciente = { ...this.nuevo, telefono: this.nuevo.telefono || undefined };
    this.pacienteService.registrar(datos).subscribe({
      next: (p) => {
        this.cargando = false;
        this.paciente = p;
        this.mostrarRegistro = false;
        this.avisos.exito(`Paciente ${p.nombres} ${p.apellidos} registrado. Ahora puede reservar su cita.`);
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  cambiarPaciente(): void {
    this.paciente = null;
    this.dni = '';
    this.horariosLibres = [];
    this.buscado = false;
    this.ultimaCita = null;
    this.limpiarMensajes();
  }

  cambiarEspecialidad(): void {
    this.medicos = [];
    this.medicoId = 0;
    this.horarioMedico = '';
    this.horariosLibres = [];
    this.buscado = false;
    if (this.especialidadId) {
      this.catalogo.medicos(this.especialidadId).subscribe({
        next: (lista) => this.medicos = lista,
        error: (e) => this.error = mensajeDeError(e)
      });
    }
  }

  cambiarMedico(): void {
    this.horarioMedico = '';
    this.horariosLibres = [];
    this.buscado = false;
    if (this.medicoId) {
      this.catalogo.horarios(this.medicoId).subscribe({
        next: (bloques) => this.horarioMedico = resumenHorario(bloques),
        error: () => this.horarioMedico = ''
      });
    }
  }

  buscarDisponibilidad(): void {
    this.limpiarMensajes();
    if (!this.medicoId || !this.fecha) {
      this.error = 'Seleccione especialidad, médico y fecha.';
      return;
    }
    this.cargarHorarios();
  }

  private cargarHorarios(): void {
    this.cargando = true;
    this.citaService.disponibilidad(this.medicoId, this.fecha).subscribe({
      next: (horarios) => {
        this.cargando = false;
        this.horariosLibres = horarios;
        this.buscado = true;
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
      }
    });
  }

  reservar(horario: string): void {
    if (!this.paciente?.id) {
      return;
    }
    this.limpiarMensajes();
    this.cargando = true;
    this.citaService.reservar({
      pacienteId: this.paciente.id,
      medicoId: this.medicoId,
      fechaHora: horario,
      motivo: this.motivo || undefined
    }).subscribe({
      next: (cita) => {
        this.cargando = false;
        this.ultimaCita = cita;
        this.mensaje = `Cita ${cita.id} reservada para ${cita.pacienteNombre} con ${cita.medicoNombre} el ${this.formatear(cita.fechaHora)}.`;
        this.cargarHorarios();
      },
      error: (e) => {
        this.cargando = false;
        this.error = mensajeDeError(e);
        this.cargarHorarios();
      }
    });
  }

  hora(iso: string): string {
    return iso.substring(11, 16);
  }

  private formatear(iso: string): string {
    const [f, h] = iso.split('T');
    const [a, m, d] = f.split('-');
    return `${d}/${m}/${a} a las ${h.substring(0, 5)}`;
  }

  private limpiarMensajes(): void {
    this.mensaje = '';
    this.aviso = '';
    this.error = '';
  }
}
