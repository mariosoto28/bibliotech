import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Estudiante, Prestamo } from '../core/modelos';

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private readonly http = inject(HttpClient);
  private readonly api = environment.apiUrl;

  listar(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${this.api}/prestamos`);
  }

  registrar(estudianteId: number, libroId: number): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${this.api}/prestamos`, { estudianteId, libroId });
  }

  devolver(prestamoId: number): Observable<Prestamo> {
    return this.http.put<Prestamo>(`${this.api}/prestamos/${prestamoId}/devolucion`, {});
  }

  listarEstudiantes(): Observable<Estudiante[]> {
    return this.http.get<Estudiante[]>(`${this.api}/estudiantes`);
  }

  registrarEstudiante(dni: string, nombre: string): Observable<Estudiante> {
    return this.http.post<Estudiante>(`${this.api}/estudiantes`, { dni, nombre });
  }
}
