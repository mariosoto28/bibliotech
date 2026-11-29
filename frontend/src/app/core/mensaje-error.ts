import { HttpErrorResponse } from '@angular/common/http';

/** Extrae el mensaje que devuelve el backend ({status, mensaje}) o uno generico. */
export function mensajeDeError(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.error && typeof err.error.mensaje === 'string') {
      return err.error.mensaje;
    }
    if (err.status === 0) {
      return 'No se pudo conectar con el servidor';
    }
  }
  return 'Ocurrio un error inesperado';
}
