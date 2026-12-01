import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges, inject } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import {
  ESTADOS_ENVIO,
  Envio,
  TIPOS_DOCUMENTO,
  TIPOS_SERVICIO,
  TipoDocumento,
  UBICACIONES_PERU
} from '../../models/envio.model';

@Component({
  selector: 'app-envio-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './envio-form.component.html',
  styleUrl: './envio-form.component.css'
})
export class EnvioFormComponent implements OnChanges {
  private readonly fb = inject(FormBuilder);

  @Input() envioSeleccionado: Envio | null = null;
  @Input() modoEdicion = false;
  @Input() guardando = false;

  @Output() guardar = new EventEmitter<Envio>();
  @Output() cancelarEdicion = new EventEmitter<void>();

  mostrarDatosAdicionales = false;
  readonly tiposServicio = TIPOS_SERVICIO;
  readonly estadosEnvio = ESTADOS_ENVIO;
  readonly tiposDocumento = TIPOS_DOCUMENTO;
  readonly departamentos = Object.keys(UBICACIONES_PERU);

  readonly formulario = this.fb.group(
    {
      codigoSeguimiento: [
        '',
        [Validators.required, Validators.minLength(4), Validators.maxLength(30), Validators.pattern(/^[A-Za-z0-9-]+$/)]
      ],
      nombreRemitente: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      nombreDestinatario: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      tipoDocumento: ['DNI' as TipoDocumento, [Validators.required]],
      documentoDestinatario: ['', [Validators.required, Validators.pattern(/^[0-9A-Za-z]{8,20}$/)]],
      telefonoContacto: ['', [Validators.required, Validators.pattern(/^[0-9+\-\s]{7,20}$/)]],
      pesoKg: [null as number | null, [Validators.required, Validators.min(0.01), Validators.max(1000)]],
      tipoServicio: ['Express', [Validators.required]],
      departamento: ['Lima', [Validators.required, Validators.maxLength(80)]],
      provincia: ['Cañete', [Validators.required, Validators.maxLength(80)]],
      distrito: ['San Vicente de Cañete', [Validators.required, Validators.maxLength(80)]],
      direccionEntrega: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(200)]],
      referencia: ['', [Validators.maxLength(250)]],
      estadoEnvio: ['pendiente', [Validators.required]]
    },
    { validators: [this.validarDocumentoSegunTipo] }
  );

  ngOnChanges(changes: SimpleChanges): void {
    if ((changes['envioSeleccionado'] || changes['modoEdicion']) && this.modoEdicion && this.envioSeleccionado) {
      const doc = this.envioSeleccionado.documentoDestinatario ?? '';
      const tipoDoc: TipoDocumento = doc.length === 11 && /^\d+$/.test(doc)
        ? 'RUC'
        : (doc.length === 8 && /^\d+$/.test(doc) ? 'DNI' : 'CE');

      this.formulario.patchValue({
        codigoSeguimiento: this.envioSeleccionado.codigoSeguimiento,
        nombreRemitente: this.envioSeleccionado.nombreRemitente,
        nombreDestinatario: this.envioSeleccionado.nombreDestinatario,
        tipoDocumento: tipoDoc,
        documentoDestinatario: doc,
        telefonoContacto: this.envioSeleccionado.telefonoContacto,
        pesoKg: this.envioSeleccionado.pesoKg,
        tipoServicio: this.envioSeleccionado.tipoServicio,
        departamento: this.envioSeleccionado.departamento,
        provincia: this.envioSeleccionado.provincia,
        distrito: this.envioSeleccionado.distrito,
        direccionEntrega: this.envioSeleccionado.direccionEntrega,
        referencia: this.envioSeleccionado.referencia ?? '',
        estadoEnvio: this.envioSeleccionado.estadoEnvio
      });
    } else if (changes['modoEdicion'] && !this.modoEdicion && !this.envioSeleccionado) {
      this.limpiar();
    }
  }

  get provinciasDisponibles(): string[] {
    const dep = this.formulario.get('departamento')?.value ?? '';
    const provincias = Object.keys(UBICACIONES_PERU[dep] ?? {});
    const actual = this.formulario.get('provincia')?.value ?? '';
    if (actual && !provincias.includes(actual)) {
      return [actual, ...provincias];
    }
    return provincias;
  }

  get distritosDisponibles(): string[] {
    const dep = this.formulario.get('departamento')?.value ?? '';
    const prov = this.formulario.get('provincia')?.value ?? '';
    const distritos = UBICACIONES_PERU[dep]?.[prov] ?? [];
    const actual = this.formulario.get('distrito')?.value ?? '';
    if (actual && !distritos.includes(actual)) {
      return [actual, ...distritos];
    }
    return distritos;
  }

  get fechaRegistroTexto(): string {
    if (this.modoEdicion && this.envioSeleccionado?.fechaRegistro) {
      return new Date(this.envioSeleccionado.fechaRegistro).toLocaleString('es-PE');
    }
    return 'Generada automáticamente al registrar';
  }

  alCambiarDepartamento(): void {
    const dep = this.formulario.get('departamento')?.value ?? '';
    const provincias = Object.keys(UBICACIONES_PERU[dep] ?? {});
    const nuevaProvincia = provincias[0] ?? '';
    const distritos = UBICACIONES_PERU[dep]?.[nuevaProvincia] ?? [];
    this.formulario.patchValue({
      provincia: nuevaProvincia,
      distrito: distritos[0] ?? ''
    });
  }

  alCambiarProvincia(): void {
    const dep = this.formulario.get('departamento')?.value ?? '';
    const prov = this.formulario.get('provincia')?.value ?? '';
    const distritos = UBICACIONES_PERU[dep]?.[prov] ?? [];
    this.formulario.patchValue({
      distrito: distritos[0] ?? ''
    });
  }

  enviarFormulario(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      this.mostrarDatosAdicionales = true;
      return;
    }

    const raw = this.formulario.getRawValue();
    const payload: Envio = {
      codigoSeguimiento: String(raw.codigoSeguimiento ?? '').trim().toUpperCase(),
      nombreRemitente: String(raw.nombreRemitente ?? '').trim(),
      nombreDestinatario: String(raw.nombreDestinatario ?? '').trim(),
      documentoDestinatario: String(raw.documentoDestinatario ?? '').trim(),
      telefonoContacto: String(raw.telefonoContacto ?? '').trim(),
      pesoKg: Number(raw.pesoKg),
      tipoServicio: raw.tipoServicio as Envio['tipoServicio'],
      departamento: String(raw.departamento ?? '').trim(),
      provincia: String(raw.provincia ?? '').trim(),
      distrito: String(raw.distrito ?? '').trim(),
      direccionEntrega: String(raw.direccionEntrega ?? '').trim(),
      referencia: raw.referencia?.trim() ? raw.referencia.trim() : null,
      estadoEnvio: (raw.estadoEnvio ?? 'pendiente') as Envio['estadoEnvio']
    };

    this.guardar.emit(payload);
  }

  limpiar(): void {
    this.mostrarDatosAdicionales = false;
    this.formulario.reset({
      codigoSeguimiento: '',
      nombreRemitente: '',
      nombreDestinatario: '',
      tipoDocumento: 'DNI',
      documentoDestinatario: '',
      telefonoContacto: '',
      pesoKg: null,
      tipoServicio: 'Express',
      departamento: 'Lima',
      provincia: 'Cañete',
      distrito: 'San Vicente de Cañete',
      direccionEntrega: '',
      referencia: '',
      estadoEnvio: 'pendiente'
    });
    this.formulario.markAsPristine();
    this.formulario.markAsUntouched();
  }

  cancelar(): void {
    this.limpiar();
    this.cancelarEdicion.emit();
  }

  alternarDatosAdicionales(): void {
    this.mostrarDatosAdicionales = !this.mostrarDatosAdicionales;
  }

  campoInvalido(nombre: string): boolean {
    const ctrl = this.formulario.get(nombre);
    if (nombre === 'documentoDestinatario' && this.formulario.errors?.['documentoFormato']) {
      return Boolean(ctrl && (ctrl.touched || ctrl.dirty));
    }
    return Boolean(ctrl && ctrl.invalid && (ctrl.touched || ctrl.dirty));
  }

  mensajeError(nombre: string): string {
    const ctrl = this.formulario.get(nombre);
    if (!ctrl) {
      return '';
    }
    if (nombre === 'documentoDestinatario' && this.formulario.errors?.['documentoFormato']) {
      return this.formulario.errors['documentoFormato'];
    }
    if (!ctrl.errors) {
      return '';
    }
    if (ctrl.errors['required']) {
      return 'Campo obligatorio';
    }
    if (ctrl.errors['minlength']) {
      return `Mínimo ${ctrl.errors['minlength'].requiredLength} caracteres`;
    }
    if (ctrl.errors['maxlength']) {
      return `Máximo ${ctrl.errors['maxlength'].requiredLength} caracteres`;
    }
    if (ctrl.errors['min']) {
      return 'El peso debe ser mayor a 0.01 kg';
    }
    if (ctrl.errors['max']) {
      return 'El peso no debe superar 1000 kg';
    }
    if (ctrl.errors['pattern']) {
      switch (nombre) {
        case 'codigoSeguimiento':
          return 'Solo letras, números y guiones (ej. VAL-2026-0100)';
        case 'telefonoContacto':
          return 'Ingrese un teléfono válido (7 a 20 dígitos)';
        default:
          return 'Formato inválido';
      }
    }
    return 'Valor inválido';
  }

  private validarDocumentoSegunTipo(group: AbstractControl): ValidationErrors | null {
    const tipo = group.get('tipoDocumento')?.value as TipoDocumento;
    const doc = String(group.get('documentoDestinatario')?.value ?? '').trim();
    if (!doc) {
      return null;
    }
    if (tipo === 'DNI' && !/^\d{8}$/.test(doc)) {
      return { documentoFormato: 'El DNI debe tener exactamente 8 dígitos numéricos' };
    }
    if (tipo === 'RUC' && !/^\d{11}$/.test(doc)) {
      return { documentoFormato: 'El RUC debe tener exactamente 11 dígitos numéricos' };
    }
    if (tipo === 'CE' && !/^[0-9A-Za-z]{8,20}$/.test(doc)) {
      return { documentoFormato: 'El Carnet de Extranjería debe tener 8 a 20 caracteres' };
    }
    return null;
  }
}
