import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { LibrosComponent } from './libros.component';
import { LibroService } from './libro.service';
import { Libro } from '../core/modelos';

describe('LibrosComponent (Pantalla 1 - TestBed)', () => {
  let fixture: ComponentFixture<LibrosComponent>;
  let component: LibrosComponent;
  let servicio: jasmine.SpyObj<LibroService>;
  const libros: Libro[] = [
    { id: 1, isbn: '978-1', titulo: 'Clean Code', autor: 'Martin', ejemplaresDisponibles: 2, estado: 'DISPONIBLE' },
    { id: 2, isbn: '978-2', titulo: 'DDD', autor: 'Evans', ejemplaresDisponibles: 0, estado: 'NO_DISPONIBLE' },
  ];

  const el = (sel: string): HTMLElement | null => fixture.nativeElement.querySelector(sel);
  const escribir = (sel: string, valor: string) => {
    const input = el(sel) as HTMLInputElement;
    input.value = valor;
    input.dispatchEvent(new Event('input'));
    input.dispatchEvent(new Event('blur'));
  };

  beforeEach(async () => {
    servicio = jasmine.createSpyObj<LibroService>('LibroService', ['listar', 'registrar']);
    servicio.listar.and.returnValue(of(libros));
    await TestBed.configureTestingModule({
      imports: [LibrosComponent],
      providers: [{ provide: LibroService, useValue: servicio }],
    }).compileComponents();
    fixture = TestBed.createComponent(LibrosComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('muestra la lista de libros con su estado', () => {
    const filas = fixture.nativeElement.querySelectorAll('[data-cy="fila-libro"]');
    expect(filas.length).toBe(2);
    expect(filas[0].textContent).toContain('Clean Code');
    expect(filas[1].textContent).toContain('NO_DISPONIBLE');
  });

  it('muestra error y no envia si el ISBN esta vacio (RN-01)', () => {
    escribir('[data-cy="isbn"]', '');
    escribir('[data-cy="titulo"]', 'Refactoring');
    escribir('[data-cy="autor"]', 'Fowler');
    (el('[data-cy="registrar-libro"]') as HTMLButtonElement).click();
    fixture.detectChanges();

    expect(el('[data-cy="error-isbn"]')).not.toBeNull();
    expect(servicio.registrar).not.toHaveBeenCalled();
  });

  it('un ISBN con solo espacios tambien es invalido', () => {
    component.form.controls.isbn.setValue('   ');
    expect(component.form.controls.isbn.valid).toBeFalse();
  });

  it('rechaza ejemplares negativos y acepta 0 (borde)', () => {
    const ejemplares = component.form.controls.ejemplaresDisponibles;
    ejemplares.setValue(-1);
    ejemplares.markAsTouched();
    fixture.detectChanges();
    expect(ejemplares.valid).toBeFalse();
    expect(el('[data-cy="error-ejemplares"]')).not.toBeNull();

    ejemplares.setValue(0);
    expect(ejemplares.valid).toBeTrue();
  });

  it('registra un libro valido, muestra mensaje y recarga la lista', () => {
    servicio.registrar.and.returnValue(of({ ...libros[0], id: 3, titulo: 'Refactoring' }));
    component.form.setValue({ isbn: '978-3', titulo: 'Refactoring', autor: 'Fowler', ejemplaresDisponibles: 4 });

    component.registrar();
    fixture.detectChanges();

    expect(servicio.registrar).toHaveBeenCalledWith({ isbn: '978-3', titulo: 'Refactoring', autor: 'Fowler', ejemplaresDisponibles: 4 });
    expect(el('[data-cy="mensaje"]')?.textContent).toContain('Refactoring');
    expect(servicio.listar).toHaveBeenCalledTimes(2);
  });

  it('muestra el mensaje del backend si el ISBN esta duplicado (409)', () => {
    servicio.registrar.and.returnValue(
      throwError(() => new HttpErrorResponse({ status: 409, error: { status: 409, mensaje: 'Ya existe un libro con el ISBN 978-1' } })),
    );
    component.form.setValue({ isbn: '978-1', titulo: 'X', autor: 'Y', ejemplaresDisponibles: 1 });

    component.registrar();
    fixture.detectChanges();

    expect(el('[data-cy="error"]')?.textContent).toContain('Ya existe un libro');
  });
});
