import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PrestamoService } from './prestamo.service';

describe('PrestamoService (HttpTestingController)', () => {
  let service: PrestamoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(PrestamoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('POST /api/prestamos envia estudianteId y libroId', () => {
    service.registrar(1, 10).subscribe();
    const req = http.expectOne('/api/prestamos');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ estudianteId: 1, libroId: 10 });
    req.flush({});
  });

  it('PUT /api/prestamos/{id}/devolucion', () => {
    service.devolver(5).subscribe();
    const req = http.expectOne('/api/prestamos/5/devolucion');
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });

  it('el 404 de devolucion llega con el mensaje del backend (RN-04)', () => {
    let mensaje = '';
    service.devolver(99).subscribe({ error: (e) => (mensaje = e.error.mensaje) });
    http.expectOne('/api/prestamos/99/devolucion').flush(
      { status: 404, mensaje: 'El prestamo no existe' },
      { status: 404, statusText: 'Not Found' },
    );
    expect(mensaje).toBe('El prestamo no existe');
  });

  it('GET y POST de estudiantes', () => {
    service.listarEstudiantes().subscribe();
    service.registrarEstudiante('70123456', 'Mario').subscribe();
    http.expectOne((r) => r.method === 'GET' && r.url === '/api/estudiantes').flush([]);
    const post = http.expectOne((r) => r.method === 'POST' && r.url === '/api/estudiantes');
    expect(post.request.body).toEqual({ dni: '70123456', nombre: 'Mario' });
    post.flush({});
  });

  it('GET /api/prestamos', () => {
    let total = -1;
    service.listar().subscribe((p) => (total = p.length));
    http.expectOne('/api/prestamos').flush([]);
    expect(total).toBe(0);
  });
});
