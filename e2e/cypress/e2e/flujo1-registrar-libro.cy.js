describe('Flujo 1 - Registrar un libro y verlo en la lista', () => {
  it('registra un libro valido y aparece en el catalogo como DISPONIBLE', () => {
    const isbn = `CY-${Date.now()}`;
    cy.visit('/libros');

    cy.get('[data-cy=isbn]').type(isbn);
    cy.get('[data-cy=titulo]').type('Pruebas de Software');
    cy.get('[data-cy=autor]').type('Myers');
    cy.get('[data-cy=ejemplares]').clear().type('3');
    cy.get('[data-cy=registrar-libro]').click();

    cy.get('[data-cy=mensaje]').should('contain', 'Pruebas de Software');
    cy.contains('[data-cy=fila-libro]', isbn)
      .should('contain', 'Myers')
      .and('contain', 'DISPONIBLE');
    cy.screenshot('flujo1-libro-registrado');
  });

  it('muestra los errores de validacion de RN-01 y no registra', () => {
    cy.visit('/libros');
    cy.get('[data-cy=ejemplares]').clear().type('-1');
    cy.get('[data-cy=registrar-libro]').click();

    cy.get('[data-cy=error-isbn]').should('be.visible');
    cy.get('[data-cy=error-titulo]').should('be.visible');
    cy.get('[data-cy=error-autor]').should('be.visible');
    cy.get('[data-cy=error-ejemplares]').should('be.visible');
    cy.get('[data-cy=mensaje]').should('not.exist');
    cy.screenshot('flujo1-validaciones');
  });

  it('muestra el mensaje del backend si el ISBN ya existe', () => {
    const isbn = `CY-DUP-${Date.now()}`;
    cy.crearLibroApi({ isbn, titulo: 'Original', autor: 'Autor', ejemplaresDisponibles: 1 });
    cy.visit('/libros');

    cy.get('[data-cy=isbn]').type(isbn);
    cy.get('[data-cy=titulo]').type('Copia');
    cy.get('[data-cy=autor]').type('Autor');
    cy.get('[data-cy=registrar-libro]').click();

    cy.get('[data-cy=error]').should('contain', 'Ya existe un libro con el ISBN');
  });
});
