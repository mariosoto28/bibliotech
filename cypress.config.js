const { defineConfig } = require('cypress');

// Configuracion en la raiz para que `npx cypress run` funcione desde la carpeta del proyecto.
// Las pruebas viven en e2e/ (estructura del proyecto).
module.exports = defineConfig({
  e2e: {
    // Frontend levantado: ng serve = 4200, docker compose = 80. Se cambia con CYPRESS_BASE_URL.
    baseUrl: process.env.CYPRESS_BASE_URL || 'http://localhost:4200',
    specPattern: 'e2e/flujos/**/*.cy.js',
    supportFile: 'e2e/support/e2e.js',
    fixturesFolder: false,
    screenshotsFolder: 'e2e/screenshots',
    // H-02: la primera peticion tras arrancar el backend (JVM en frio) superaba los 4 s por defecto
    defaultCommandTimeout: 10000,
    video: false,
    screenshotOnRunFailure: true,
    viewportWidth: 1280,
    viewportHeight: 800,
  },
});
