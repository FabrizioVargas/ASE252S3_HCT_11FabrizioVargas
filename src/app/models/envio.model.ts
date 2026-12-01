export type TipoServicio =
  | 'Estándar'
  | 'Express'
  | 'Prioritario'
  | 'Mismo Día'
  | 'Económico'
  | 'Nocturno'
  | 'Programado'
  | 'Frágil'
  | 'Carga Pesada'
  | 'Corporativo';
export type EstadoEnvio = 'pendiente' | 'en tránsito' | 'entregado' | 'cancelado';
export type TipoDocumento = 'DNI' | 'CE' | 'RUC';

export interface Envio {
  idEnvio?: number;
  codigoSeguimiento: string;
  nombreRemitente: string;
  nombreDestinatario: string;
  documentoDestinatario: string;
  telefonoContacto: string;
  pesoKg: number;
  tipoServicio: TipoServicio;
  departamento: string;
  provincia: string;
  distrito: string;
  direccionEntrega: string;
  referencia?: string | null;
  estadoEnvio: EstadoEnvio;
  fechaRegistro?: string;
  fechaActualizacion?: string;
  usuarioRegistro?: string;
  estadoRegistro?: boolean;
}

export interface FiltrosEnvio {
  q?: string;
  departamento?: string;
  provincia?: string;
  distrito?: string;
  incluirInactivos?: boolean;
}

export interface ImportacionResultado {
  archivo: string;
  totalLeidos: number;
  insertados: number;
  omitidos: number;
  errores: string[];
  registros: Envio[];
}

export const TIPOS_SERVICIO: TipoServicio[] = [
  'Estándar',
  'Express',
  'Prioritario',
  'Mismo Día',
  'Económico',
  'Nocturno',
  'Programado',
  'Frágil',
  'Carga Pesada',
  'Corporativo'
];

export const ESTADOS_ENVIO: EstadoEnvio[] = [
  'pendiente',
  'en tránsito',
  'entregado',
  'cancelado'
];

export const TIPOS_DOCUMENTO: TipoDocumento[] = ['DNI', 'CE', 'RUC'];

export const UBICACIONES_PERU: Record<string, Record<string, string[]>> = {
  Lima: {
    Cañete: ['San Vicente de Cañete', 'Imperial', 'Mala', 'Chilca', 'Asia', 'Lunahuaná'],
    Lima: ['Miraflores', 'San Isidro', 'Santiago de Surco', 'San Borja', 'Lima', 'Barranco']
  },
  Arequipa: {
    Arequipa: ['Yanahuara', 'Cayma', 'Arequipa', 'Cerro Colorado']
  },
  Cusco: {
    Cusco: ['Wanchaq', 'Cusco', 'San Sebastián']
  },
  'La Libertad': {
    Trujillo: ['Víctor Larco Herrera', 'Trujillo', 'Huanchaco']
  },
  Piura: {
    Piura: ['Castilla', 'Piura', 'Veintiséis de Octubre']
  }
};
