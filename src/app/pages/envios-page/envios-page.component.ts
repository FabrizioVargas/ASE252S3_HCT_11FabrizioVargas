import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { EnvioFormComponent } from '../../components/envio-form/envio-form.component';
import { EnvioTablaComponent } from '../../components/envio-tabla/envio-tabla.component';
import { Envio, FiltrosEnvio } from '../../models/envio.model';
import { EnvioService } from '../../services/envio.service';

@Component({
  selector: 'app-envios-page',
  standalone: true,
  imports: [CommonModule, EnvioFormComponent, EnvioTablaComponent],
  templateUrl: './envios-page.component.html',
  styleUrl: './envios-page.component.css'
})
export class EnviosPageComponent implements OnInit {
  private readonly envioService = inject(EnvioService);

  envios: Envio[] = [];
  envioSeleccionado: Envio | null = null;
  modoEdicion = false;
  cargando = false;
  guardando = false;
  filtrosActuales: FiltrosEnvio = { incluirInactivos: false };

  mensajeExito = '';
  mensajeError = '';

  ngOnInit(): void {
    this.cargarEnvios();
  }

  cargarEnvios(filtros: FiltrosEnvio = this.filtrosActuales): void {
    this.filtrosActuales = { ...filtros };
    this.cargando = true;
    this.envioService.listar(this.filtrosActuales).subscribe({
      next: (lista) => {
        this.envios = lista;
        this.cargando = false;
      },
      error: (err) => {
        this.cargando = false;
        this.mostrarError(this.extraerMensajeError(err, 'No se pudo cargar el listado de envíos'));
      }
    });
  }

  alSeleccionar(envio: Envio): void {
    this.envioSeleccionado = envio;
  }

  alIniciarEdicion(envio: Envio): void {
    this.envioSeleccionado = envio;
    this.modoEdicion = true;
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  alCancelarEdicion(): void {
    this.modoEdicion = false;
    this.envioSeleccionado = null;
  }

  alGuardar(payload: Envio): void {
    this.guardando = true;
    this.limpiarMensajes();

    if (this.modoEdicion && this.envioSeleccionado?.idEnvio) {
      const id = this.envioSeleccionado.idEnvio;
      this.envioService.actualizar(id, payload).subscribe({
        next: (actualizado) => {
          this.guardando = false;
          this.modoEdicion = false;
          this.envioSeleccionado = actualizado;
          this.mostrarExito(`Envío ${actualizado.codigoSeguimiento} actualizado correctamente.`);
          this.cargarEnvios();
        },
        error: (err) => {
          this.guardando = false;
          this.mostrarError(this.extraerMensajeError(err, 'No se pudo actualizar el envío'));
        }
      });
    } else {
      this.envioService.registrar(payload).subscribe({
        next: (creado) => {
          this.guardando = false;
          this.envioSeleccionado = creado;
          this.modoEdicion = false;
          this.mostrarExito(`Envío ${creado.codigoSeguimiento} registrado correctamente.`);
          this.cargarEnvios();
        },
        error: (err) => {
          this.guardando = false;
          this.mostrarError(this.extraerMensajeError(err, 'No se pudo registrar el envío'));
        }
      });
    }
  }

  alEliminar(envio: Envio): void {
    if (!envio.idEnvio) {
      return;
    }
    this.limpiarMensajes();
    this.envioService.eliminarLogico(envio.idEnvio).subscribe({
      next: (actualizado) => {
        this.envioSeleccionado = actualizado;
        if (this.modoEdicion) {
          this.modoEdicion = false;
        }
        this.mostrarExito(`Envío ${actualizado.codigoSeguimiento} eliminado lógicamente (inactivo).`);
        this.cargarEnvios();
      },
      error: (err) => {
        this.mostrarError(this.extraerMensajeError(err, 'Error al eliminar lógicamente'));
      }
    });
  }

  alRestaurar(envio: Envio): void {
    if (!envio.idEnvio) {
      return;
    }
    this.limpiarMensajes();
    this.envioService.restaurarLogico(envio.idEnvio).subscribe({
      next: (actualizado) => {
        this.envioSeleccionado = actualizado;
        this.mostrarExito(`Envío ${actualizado.codigoSeguimiento} restaurado correctamente.`);
        this.cargarEnvios();
      },
      error: (err) => {
        this.mostrarError(this.extraerMensajeError(err, 'Error al restaurar el registro'));
      }
    });
  }

  alExportarPdf(filtros: FiltrosEnvio): void {
    this.limpiarMensajes();
    this.envioService.exportarPdf(filtros).subscribe({
      next: (blob) => {
        this.descargarArchivo(blob, 'reporte_envios_valexpress.pdf');
        this.mostrarExito('Reporte PDF descargado correctamente.');
      },
      error: (err) => {
        this.mostrarError(this.extraerMensajeError(err, 'Error al generar el reporte PDF'));
      }
    });
  }

  alExportarExcel(filtros: FiltrosEnvio): void {
    this.limpiarMensajes();
    this.envioService.exportarExcel(filtros).subscribe({
      next: (blob) => {
        this.descargarArchivo(blob, 'reporte_envios_valexpress.xlsx');
        this.mostrarExito('Reporte Excel descargado correctamente.');
      },
      error: (err) => {
        this.mostrarError(this.extraerMensajeError(err, 'Error al generar el reporte Excel'));
      }
    });
  }

  private descargarArchivo(blob: Blob, nombreArchivo: string): void {
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = nombreArchivo;
    link.click();
    window.URL.revokeObjectURL(url);
  }

  private mostrarExito(mensaje: string): void {
    this.mensajeExito = mensaje;
    this.mensajeError = '';
  }

  private mostrarError(mensaje: string): void {
    this.mensajeError = mensaje;
    this.mensajeExito = '';
  }

  private limpiarMensajes(): void {
    this.mensajeExito = '';
    this.mensajeError = '';
  }

  private extraerMensajeError(err: unknown, fallback: string): string {
    if (err instanceof HttpErrorResponse) {
      if (err.error && typeof err.error === 'object' && 'message' in err.error && err.error.message) {
        return String(err.error.message);
      }
      if (typeof err.error === 'string' && err.error.trim()) {
        return err.error;
      }
    }
    return fallback;
  }
}
