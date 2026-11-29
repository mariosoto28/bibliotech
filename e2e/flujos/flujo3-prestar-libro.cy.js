describe('Flujo 3 - Prestar un libro y ver bajar sus ejemplares', () => {
  let libro;
  let estudiante;

  beforeEach(() => {
    const sufijo = Date.now();
    cy.crearLibroApi({ isbn: `CY-P-${sufijo}`, titulo: `Libro E2E ${sufijo}`, autor: 'Cypress', ejemplaresDisponibles: 1 })
      .then((l) => (libro = l));
    cy.crearEstudianteApi({ dni: String(Math.floor(10000000 + Math.random() * 89999999)), nombre: `Lector ${sufijo}` })
      .then((e) => (estudiante = e));
  });

  it('presta el libro, baja a 0 ejemplares, se rechaza otro prestamo y al devolver se restituye', () => {
    cy.visit('/prestamos');
    cy.get('[data-cy=select-estudiante]').select(`${estudiante.dni} - ${estudiante.nombre} (ACTIVO)`);
    cy.get('[data-cy=select-libro]').select(`${libro.titulo} (1 disp.)`);
    cy.get('[data-cy=registrar-prestamo]').click();

    cy.get('[data-cy=mensaje]').should('contain', 'quedan 0 ejemplares');
    cy.contains('[data-cy=fila-prestamo]', libro.titulo).should('contain', 'ACTIVO');
    cy.get('[data-cy=select-libro]').should('contain', `${libro.titulo} (0 disp.)`);
    cy.screenshot('flujo3-prestamo-registrado');

    // El catalogo refleja la baja del ejemplar y el estado calculado
    cy.get('[data-cy=nav-libros]').click();
    cy.contains('[data-cy=fila-libro]', libro.isbn).within(() => {
      cy.get('[data-cy=ejemplares-libro]').should('have.text', '0');
      cy.contains('NO_DISPONIBLE');
    });

    // RN-03: sin ejemplares se rechaza
    cy.get('[data-cy=nav-prestamos]').click();
    cy.get('[data-cy=select-estudiante]').select(`${estudiante.dni} - ${estudiante.nombre} (ACTIVO)`);
    cy.get('[data-cy=select-libro]').select(`${libro.titulo} (0 disp.)`);
    cy.get('[data-cy=registrar-prestamo]').click();
    cy.get('[data-cy=error]').should('contain', 'no tiene ejemplares disponibles');

    // RN-04: devolver restituye el ejemplar
    cy.contains('[data-cy=fila-prestamo]', libro.titulo).find('[data-cy=devolver]').click();
    cy.get('[data-cy=mensaje]').should('contain', 'devuelto');
    cy.contains('[data-cy=fila-prestamo]', libro.titulo).should('contain', 'DEVUELTO');
    cy.get('[data-cy=nav-libros]').click();
    cy.contains('[data-cy=fila-libro]', libro.isbn).find('[data-cy=ejemplares-libro]').should('have.text', '1');
    cy.screenshot('flujo3-devolucion');
  });
});
