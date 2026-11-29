export type EstadoLibro = 'DISPONIBLE' | 'NO_DISPONIBLE';

export interface Libro {
  id: number;
  isbn: string;
  titulo: string;
  autor: string;
  ejemplaresDisponibles: number;
  estado: EstadoLibro;
}

export interface LibroNuevo {
  isbn: string;
  titulo: string;
  autor: string;
  ejemplaresDisponibles: number;
}

export interface Estudiante {
  id: number;
  dni: string;
  nombre: string;
  estado: 'ACTIVO' | 'INACTIVO';
}

export interface Prestamo {
  id: number;
  fechaPrestamo: string;
  estado: 'ACTIVO' | 'DEVUELTO';
  estudianteId: number;
  estudianteNombre: string;
  libroId: number;
  libroTitulo: string;
  ejemplaresDisponibles: number;
}

export interface ErrorApi {
  status: number;
  mensaje: string;
}
