'use strict';

require('dotenv').config();
const app = require('./app');
const { sequelize } = require('./models');

const PORT = process.env.PORT || 4000;

(async () => {
  try {
    await sequelize.authenticate();
    console.log('✓ Database connected');
  } catch (e) {
    console.error('✗ Database connection failed:', e.message);
  }
  app.listen(PORT, () => {
    console.log(`✓ HotelTV admin API on http://localhost:${PORT}`);
    console.log(`  Public API (APK):  http://localhost:${PORT}/api/menu-config`);
    console.log(`  Admin API:         http://localhost:${PORT}/api/admin/...`);
  });
})();
