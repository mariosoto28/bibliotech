import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Libro } from '../core/modelos';
import { mensajeDeError } from '../core/mensaje-error';
import { LibroService } from './libro.service';

/** Pantalla 1 - Catalogo de libros (RN-01). */
@Component({
  selector: 'app-libros',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './libros.component.html',
})
export class LibrosComponent implements OnInit {
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  libros: Libro[] = [];
  mensaje = '';
  error = '';

  readonly form = this.fb.nonNullable.group({
    isbn: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(20)]],
    titulo: ['', [Validators.required, Validators.pattern(/\S/)]],
    autor: ['', [Validators.required, Validators.pattern(/\S/)]],
    ejemplaresDisponibles: [1, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe({
      next: (libros) => (this.libros = libros),
      error: (err) => (this.error = mensajeDeError(err)),
    });
  }

  invalido(campo: 'isbn' | 'titulo' | 'autor' | 'ejemplaresDisponibles'): boolean {
    const control = this.form.controls[campo];
    return control.invalid && (control.touched || control.dirty);
  }

  registrar(): void {
    this.mensaje = '';
    this.error = '';
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.libroService.registrar(this.form.getRawValue()).subscribe({
      next: (libro) => {
        this.mensaje = `Libro "${libro.titulo}" registrado`;
        this.form.reset();
        this.cargar();
      },
      error: (err) => (this.error = mensajeDeError(err)),
    });
  }
}
