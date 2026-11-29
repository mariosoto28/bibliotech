import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PrestamosComponent } from './prestamos.component';
import { Prestamo } from '../core/modelos';

/** Pantalla 2 probada con el servicio real y HttpTestingController (Sesion 5). */
describe('PrestamosComponent (Pantalla 2 - HttpTestingController)', () => {
  let fixture: ComponentFixture<PrestamosComponent>;
  let component: PrestamosComponent;
  let http: HttpTestingController;

  const prestamo: Prestamo = {
    id: 5, fechaPrestamo: '2026-11-29', estado: 'ACTIVO', estudianteId: 1, estudianteNombre: 'Mario',
    libroId: 10, libroTitulo: 'Clean Code', ejemplaresDisponibles: 1,
  };

  const responderCarga = (prestamos: Prestamo[] = [prestamo]) => {
    http.expectOne((r) => r.method === 'GET' && r.url === '/api/prestamos').flush(prestamos);
    http.expectOne((r) => r.method === 'GET' && r.url === '/api/libros').flush([
      { id: 10, isbn: '978-1', titulo: 'Clean Code', autor: 'Martin', ejemplaresDisponibles: 1, estado: 'DISPONIBLE' },
    ]);
    http.expectOne((r) => r.method === 'GET' && r.url === '/api/estudiantes').flush([
      { id: 1, dni: '70123456', nombre: 'Mario', estado: 'ACTIVO' },
    ]);
    fixture.detectChanges();
  };
  const texto = (sel: string) => (fixture.nativeElement.querySelector(sel) as HTMLElement | null)?.textContent ?? '';

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PrestamosComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    fixture = TestBed.createComponent(PrestamosComponent);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    responderCarga();
  });

  afterEach(() => http.verify());

  it('carga prestamos, libros y estudiantes al iniciar', () => {
    expect(component.prestamos.length).toBe(1);
    expect(fixture.nativeElement.querySelectorAll('[data-cy="fila-prestamo"]').length).toBe(1);
    expect(fixture.nativeElement.querySelector('[data-cy="devolver"]')).not.toBeNull();
  });

  it('registra un prestamo y muestra los ejemplares restantes (RN-03)', () => {
    component.formPrestamo.setValue({ estudianteId: 1, libroId: 10 });
    component.registrarPrestamo();

    const req = http.expectOne((r) => r.method === 'POST' && r.url === '/api/prestamos');
    expect(req.request.body).toEqual({ estudianteId: 1, libroId: 10 });
    req.flush({ ...prestamo, id: 6, ejemplaresDisponibles: 0 }, { status: 201, statusText: 'Created' });
    responderCarga();

    expect(texto('[data-cy="mensaje"]')).toContain('quedan 0 ejemplares');
  });

  it('muestra el rechazo del backend cuando no hay ejemplares (RN-03)', () => {
    component.formPrestamo.setValue({ estudianteId: 1, libroId: 10 });
    component.registrarPrestamo();

    http.expectOne('/api/prestamos').flush(
      { status: 400, mensaje: 'El libro no tiene ejemplares disponibles' },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(texto('[data-cy="error"]')).toContain('no tiene ejemplares');
  });

  it('pide seleccionar estudiante y libro antes de prestar', () => {
    component.registrarPrestamo();
    fixture.detectChanges();
    expect(texto('[data-cy="error"]')).toContain('Seleccione');
  });

  it('devuelve un prestamo ACTIVO (RN-04)', () => {
    component.devolver(prestamo);

    const req = http.expectOne('/api/prestamos/5/devolucion');
    expect(req.request.method).toBe('PUT');
    req.flush({ ...prestamo, estado: 'DEVUELTO' });
    responderCarga([{ ...prestamo, estado: 'DEVUELTO' }]);

    expect(texto('[data-cy="mensaje"]')).toContain('devuelto');
    expect(fixture.nativeElement.querySelector('[data-cy="devolver"]')).toBeNull();
  });

  it('muestra el 404 si el prestamo ya no existe (RN-04)', () => {
    component.devolver(prestamo);
    http.expectOne('/api/prestamos/5/devolucion').flush(
      { status: 404, mensaje: 'El prestamo no existe' },
      { status: 404, statusText: 'Not Found' },
    );
    fixture.detectChanges();
    expect(texto('[data-cy="error"]')).toContain('El prestamo no existe');
  });

  it('registra un estudiante valido (RN-02) y valida el DNI', () => {
    component.registrarEstudiante();
    expect(component.error).toContain('DNI de 8');

    component.formEstudiante.setValue({ dni: '70999999', nombre: 'Lucia' });
    component.registrarEstudiante();
    http.expectOne((r) => r.method === 'POST' && r.url === '/api/estudiantes')
      .flush({ id: 2, dni: '70999999', nombre: 'Lucia', estado: 'ACTIVO' });
    responderCarga();
    expect(texto('[data-cy="mensaje"]')).toContain('Lucia registrado con estado ACTIVO');
  });

  it('muestra mensaje de conexion si el servidor no responde', () => {
    component.devolver(prestamo);
    http.expectOne('/api/prestamos/5/devolucion').error(new ProgressEvent('error'), { status: 0 });
    fixture.detectChanges();
    expect(texto('[data-cy="error"]')).toContain('No se pudo conectar');
  });
});
