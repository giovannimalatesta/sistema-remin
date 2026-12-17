export type Rol = 'GERENTE' | 'EMPLEADO';
export type TipoDocumento = 'DNI' | 'LC' | 'PASAPORTE';
export type EstadoEmpleado = 'ACTIVO' | 'INACTIVO';

export type TipoPropiedad = 'CASA' | 'DEPARTAMENTO';
export type Moneda = 'ARS' | 'USD';
export type Operacion = 'VENTA' | 'ALQUILER';
export type EstadoPropiedad = 'ACTIVA' | 'ARCHIVADA' | 'VENDIDA';
export type OrdenCatalogo = 'RECIENTES' | 'PRECIO_DESC' | 'PRECIO_ASC';

export interface ErrorResponse {
  mensaje: string;
  erroresPorCampo: Record<string, string>;
}

export interface MensajeDto {
  mensaje: string;
}

export interface PaginaDto<T> {
  contenido: T[];
  pagina: number;
  tamanio: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface UsuarioDto {
  id: number;
  nombre: string;
  apellido: string;
  username: string;
  email: string;
  rol: Rol;
  fotoPerfil: string | null;
}

export interface LoginResponse {
  token: string;
  usuario: UsuarioDto;
}

export interface EmpleadoResumenDto {
  id: number;
  nombre: string;
  apellido: string;
  email: string;
  username: string;
  rol: Rol;
  estado: EstadoEmpleado;
  fotoPerfil: string | null;
}

export interface EmpleadoDetalleDto {
  id: number;
  nombre: string;
  apellido: string;
  tipoDocumento: TipoDocumento;
  documento: string;
  telefono: string | null;
  email: string;
  username: string;
  rol: Rol;
  estado: EstadoEmpleado;
  fechaIngreso: string;
  descripcionPersonal: string | null;
  fotoPerfil: string | null;
}

export interface EmpleadoRespuesta {
  mensaje: string;
  empleado: EmpleadoDetalleDto;
  correoSimulado?: string | null;
}

export interface ModificacionEmpleadoDto {
  id: number;
  fecha: string;
  hora: string;
  gerente: string;
  detalle: string;
}

export interface ImagenDto {
  id: number;
  ruta: string;
  esPrincipal: boolean;
}

export interface CreadorDto {
  id: number;
  nombreCompleto: string;
}

export interface PropiedadCardDto {
  id: number;
  tipo: TipoPropiedad;
  direccion: string;
  cantHabitaciones: number;
  cantCocheras: number;
  moneda: Moneda;
  precio: number;
  operacion: Operacion;
  estado: EstadoPropiedad;
  destacada: boolean;
  fotoPrincipal: string | null;
  fechaPublicacion: string;
}

export interface PropiedadDetalleDto extends PropiedadCardDto {
  descripcion: string;
  imagenes: ImagenDto[];
  creador: CreadorDto;
}

export interface PropiedadRespuesta {
  mensaje: string;
  propiedad: PropiedadDetalleDto;
}

export interface HistorialPropiedadDto {
  id: number;
  fecha: string;
  hora: string;
  username: string;
  nombreCompleto: string;
  detalle: string;
}
