import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Envio, FiltrosEnvio } from '../../models/envio.model';

@Component({
  selector: 'app-envio-tabla',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './envio-tabla.component.html',
  styleUrl: './envio-tabla.component.css'
})
export class EnvioTablaComponent {
  @Input() envios: Envio[] = [];
  @Input() envioSeleccionado: Envio | null = null;
  @Input() cargando = false;

  @Output() seleccionar = new EventEmitter<Envio>();
  @Output() editar = new EventEmitter<Envio>();
  @Output() eliminar = new EventEmitter<Envio>();
  @Output() restaurar = new EventEmitter<Envio>();
  @Output() filtrar = new EventEmitter<FiltrosEnvio>();
  @Output() exportarPdf = new EventEmitter<FiltrosEnvio>();
  @Output() exportarExcel = new EventEmitter<FiltrosEnvio>();

  filtroQ = '';
  incluirInactivos = false;

  get filtrosActuales(): FiltrosEnvio {
    return {
      q: this.filtroQ,
      incluirInactivos: this.incluirInactivos
    };
  }

  emitirFiltros(): void {
    this.filtrar.emit(this.filtrosActuales);
  }

  limpiarFiltros(): void {
    this.filtroQ = '';
    this.incluirInactivos = false;
    this.emitirFiltros();
  }

  claseEstadoEnvio(estado: string): string {
    switch (estado) {
      case 'entregado':
        return 'status-entregado';
      case 'en tránsito':
        return 'status-transito';
      case 'cancelado':
        return 'status-cancelado';
      default:
        return 'status-pendiente';
    }
  }
}
