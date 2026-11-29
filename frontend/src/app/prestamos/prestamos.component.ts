import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Estudiante, Libro, Prestamo } from '../core/modelos';
import { mensajeDeError } from '../core/mensaje-error';
import { LibroService } from '../libros/libro.service';
import { PrestamoService } from './prestamo.service';

/** Pantalla 2 - Registrar prestamo (RN-03) y devolverlo (RN-04). Incluye el alta de estudiantes (RN-02). */
@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './prestamos.component.html',
})
export class PrestamosComponent implements OnInit {
  private readonly prestamoService = inject(PrestamoService);
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  prestamos: Prestamo[] = [];
  libros: Libro[] = [];
  estudiantes: Estudiante[] = [];
  mensaje = '';
  error = '';

  readonly formPrestamo = this.fb.group({
    estudianteId: this.fb.control<number | null>(null, Validators.required),
    libroId: this.fb.control<number | null>(null, Validators.required),
  });

  readonly formEstudiante = this.fb.nonNullable.group({
    dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
    nombre: ['', [Validators.required, Validators.pattern(/\S/)]],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.prestamoService.listar().subscribe({ next: (p) => (this.prestamos = p), error: (e) => this.fallo(e) });
    this.libroService.listar().subscribe({ next: (l) => (this.libros = l), error: (e) => this.fallo(e) });
    this.prestamoService.listarEstudiantes().subscribe({ next: (e) => (this.estudiantes = e), error: (e) => this.fallo(e) });
  }

  registrarEstudiante(): void {
    this.limpiar();
    if (this.formEstudiante.invalid) {
      this.formEstudiante.markAllAsTouched();
      this.error = 'DNI de 8 dígitos y nombre son obligatorios';
      return;
    }
    const { dni, nombre } = this.formEstudiante.getRawValue();
    this.prestamoService.registrarEstudiante(dni, nombre).subscribe({
      next: (e) => {
        this.mensaje = `Estudiante ${e.nombre} registrado con estado ${e.estado}`;
        this.formEstudiante.reset();
        this.cargar();
      },
      error: (e) => this.fallo(e),
    });
  }

  registrarPrestamo(): void {
    this.limpiar();
    const { estudianteId, libroId } = this.formPrestamo.getRawValue();
    if (estudianteId == null || libroId == null) {
      this.error = 'Seleccione un estudiante y un libro';
      return;
    }
    this.prestamoService.registrar(Number(estudianteId), Number(libroId)).subscribe({
      next: (p) => {
        this.mensaje = `Préstamo registrado: "${p.libroTitulo}" (quedan ${p.ejemplaresDisponibles} ejemplares)`;
        this.cargar();
      },
      error: (e) => this.fallo(e),
    });
  }

  devolver(prestamo: Prestamo): void {
    this.limpiar();
    this.prestamoService.devolver(prestamo.id).subscribe({
      next: (p) => {
        this.mensaje = `Libro "${p.libroTitulo}" devuelto`;
        this.cargar();
      },
      error: (e) => this.fallo(e),
    });
  }

  private limpiar(): void {
    this.mensaje = '';
    this.error = '';
  }

  private fallo(err: unknown): void {
    this.error = mensajeDeError(err);
  }
}
