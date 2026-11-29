describe('Flujo 2 - Registrar un estudiante', () => {
  it('registra un estudiante que queda ACTIVO y disponible para prestar', () => {
    const dni = String(Math.floor(10000000 + Math.random() * 89999999));
    cy.visit('/prestamos');

    cy.get('[data-cy=dni]').type(dni);
    cy.get('[data-cy=nombre]').type('Mario Soto');
    cy.get('[data-cy=registrar-estudiante]').click();

    cy.get('[data-cy=mensaje]').should('contain', 'Mario Soto registrado con estado ACTIVO');
    cy.get('[data-cy=select-estudiante]').should('contain', `${dni} - Mario Soto (ACTIVO)`);
    cy.screenshot('flujo2-estudiante-registrado');
  });

  it('rechaza un DNI que no tiene 8 digitos', () => {
    cy.visit('/prestamos');
    cy.get('[data-cy=dni]').type('123');
    cy.get('[data-cy=nombre]').type('Sin DNI');
    cy.get('[data-cy=registrar-estudiante]').click();

    cy.get('[data-cy=error]').should('contain', 'DNI de 8');
  });
});
