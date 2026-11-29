// Datos unicos por ejecucion para que los flujos no dependan de datos manuales
Cypress.Commands.add('isbnUnico', () => `CY-${Date.now()}`);
Cypress.Commands.add('dniUnico', () => String(Math.floor(10000000 + Math.random() * 89999999)));

// Crea datos de apoyo por API (el flujo 3 no depende de los flujos 1 y 2)
Cypress.Commands.add('crearLibroApi', (libro) =>
  cy.request('POST', '/api/libros', libro).its('body'));
Cypress.Commands.add('crearEstudianteApi', (estudiante) =>
  cy.request('POST', '/api/estudiantes', estudiante).its('body'));
