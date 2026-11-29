import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibroService } from './libro.service';
import { Libro } from '../core/modelos';

describe('LibroService (HttpTestingController)', () => {
  let service: LibroService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(LibroService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('GET /api/libros devuelve la lista de libros', () => {
    const libros: Libro[] = [
      { id: 1, isbn: '978-1', titulo: 'Clean Code', autor: 'Martin', ejemplaresDisponibles: 2, estado: 'DISPONIBLE' },
    ];
    let recibidos: Libro[] = [];

    service.listar().subscribe((l) => (recibidos = l));

    const req = http.expectOne('/api/libros');
    expect(req.request.method).toBe('GET');
    req.flush(libros);
    expect(recibidos).toEqual(libros);
  });

  it('POST /api/libros envia el libro en el cuerpo y recibe 201', () => {
    const nuevo = { isbn: '978-2', titulo: 'DDD', autor: 'Evans', ejemplaresDisponibles: 0 };
    let creado: Libro | undefined;

    service.registrar(nuevo).subscribe((l) => (creado = l));

    const req = http.expectOne('/api/libros');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(nuevo);
    req.flush({ id: 7, ...nuevo, estado: 'NO_DISPONIBLE' }, { status: 201, statusText: 'Created' });
    expect(creado?.id).toBe(7);
    expect(creado?.estado).toBe('NO_DISPONIBLE');
  });

  it('POST /api/libros propaga el error 400 del backend', () => {
    let mensaje = '';

    service.registrar({ isbn: '', titulo: 'X', autor: 'Y', ejemplaresDisponibles: 1 }).subscribe({
      error: (e) => (mensaje = e.error.mensaje),
    });

    http.expectOne('/api/libros').flush(
      { status: 400, mensaje: 'El ISBN es obligatorio' },
      { status: 400, statusText: 'Bad Request' },
    );
    expect(mensaje).toBe('El ISBN es obligatorio');
  });
});
