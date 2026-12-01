import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-landing-page',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './landing-page.component.html',
  styleUrl: './landing-page.component.css'
})
export class LandingPageComponent {
  nombreContacto = '';
  correoContacto = '';
  mensajeContacto = '';
  enviado = false;

  readonly servicios = [
    {
      titulo: 'Servicio Estándar',
      tiempo: '48 a 72 horas',
      detalle: 'Ideal para envíos nacionales regulares con seguimiento digital y confirmación de entrega.'
    },
    {
      titulo: 'Servicio Express',
      tiempo: '24 horas',
      detalle: 'Despacho prioritario interprovincial y urbano con trazabilidad continua.'
    },
    {
      titulo: 'Servicio Prioritario',
      tiempo: 'Atención preferencial',
      detalle: 'Cobertura especializada para documentos y paquetes críticos con control de estado.'
    },
    {
      titulo: 'Entrega Mismo Día',
      tiempo: 'Dentro del día',
      detalle: 'Reparto inmediato en rutas urbanas con validación directa de destinatario.'
    }
  ];

  enviarConsulta(): void {
    if (!this.nombreContacto.trim() || !this.correoContacto.trim() || !this.mensajeContacto.trim()) {
      return;
    }
    this.enviado = true;
    this.nombreContacto = '';
    this.correoContacto = '';
    this.mensajeContacto = '';
  }
}
