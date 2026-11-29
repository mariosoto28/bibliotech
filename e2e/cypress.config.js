const { defineConfig } = require('cypress');

module.exports = defineConfig({
  e2e: {
    // Frontend levantado (ng serve = 4200, docker compose = 80). Se cambia con CYPRESS_BASE_URL.
    baseUrl: process.env.CYPRESS_BASE_URL || 'http://localhost:4200',
    specPattern: 'cypress/e2e/**/*.cy.js',
    supportFile: 'cypress/support/e2e.js',
    video: false,
    screenshotOnRunFailure: true,
    viewportWidth: 1280,
    viewportHeight: 800,
  },
});
