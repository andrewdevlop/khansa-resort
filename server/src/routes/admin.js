'use strict';

const express = require('express');
const path = require('path');
const fs = require('fs');
const multer = require('multer');
const router = express.Router();
const { Op } = require('sequelize');
const m = require('../models');
const { resources, singletons } = require('../entities');
const { requireAuth } = require('../middleware/auth');

router.use(requireAuth);

// ---- helpers ----
const RESERVED = new Set(['id', 'created_at', 'updated_at', 'createdAt', 'updatedAt']);
function pick(model, body) {
  const attrs = Object.keys(model.rawAttributes);
  const out = {};
  for (const k of attrs) {
    if (RESERVED.has(k)) continue;
    if (Object.prototype.hasOwnProperty.call(body, k)) out[k] = body[k];
  }
  return out;
}
const getResource = (name) => resources[name];

// ---- Dashboard counts ----
router.get('/dashboard', async (req, res) => {
  const [menu, tv, apps, banners, ticker, content] = await Promise.all([
    m.MenuItem.count(), m.TvChannel.count(), m.App.count(),
    m.BannerAd.count(), m.TickerNews.count(), m.ContentItem.count(),
  ]);
  const byType = {};
  for (const t of ['restaurant', 'facility', 'nearby', 'promo', 'event', 'room_type']) {
    byType[t] = await m.ContentItem.count({ where: { type: t } });
  }
  res.json({ menu, tvChannels: tv, apps, banners, ticker, content, byType });
});

// ---- Generic list CRUD ----
router.get('/resources/:name', async (req, res) => {
  const r = getResource(req.params.name);
  if (!r) return res.status(404).json({ message: 'Resource tidak ditemukan' });
  const page = Math.max(1, parseInt(req.query.page) || 1);
  const pageSize = Math.min(100, Math.max(1, parseInt(req.query.pageSize) || 10));
  const where = { ...(r.fixed || {}) };
  if (req.query.search && r.search?.length) {
    where[Op.or] = r.search.map((c) => ({ [c]: { [Op.iLike]: `%${req.query.search}%` } }));
  }
  const { count, rows } = await r.model.findAndCountAll({
    where, order: r.order || [['id', 'ASC']],
    limit: pageSize, offset: (page - 1) * pageSize,
  });
  res.json({
    data: rows.map((x) => x.get({ plain: true })),
    meta: { page, pageSize, total: count, totalPages: Math.max(1, Math.ceil(count / pageSize)) },
  });
});

router.post('/resources/:name', async (req, res) => {
  const r = getResource(req.params.name);
  if (!r) return res.status(404).json({ message: 'Resource tidak ditemukan' });
  const body = { ...pick(r.model, req.body), ...(r.fixed || {}) };
  if (body.sort_order == null && r.model.rawAttributes.sort_order) {
    const max = await r.model.max('sort_order', { where: r.fixed || {} });
    body.sort_order = (Number.isFinite(max) ? max : 0) + 1;
  }
  const row = await r.model.create(body);
  res.status(201).json(row.get({ plain: true }));
});

router.put('/resources/:name/:id', async (req, res) => {
  const r = getResource(req.params.name);
  if (!r) return res.status(404).json({ message: 'Resource tidak ditemukan' });
  const row = await r.model.findOne({ where: { id: req.params.id, ...(r.fixed || {}) } });
  if (!row) return res.status(404).json({ message: 'Data tidak ditemukan' });
  await row.update(pick(r.model, req.body));
  res.json(row.get({ plain: true }));
});

router.delete('/resources/:name/:id', async (req, res) => {
  const r = getResource(req.params.name);
  if (!r) return res.status(404).json({ message: 'Resource tidak ditemukan' });
  const n = await r.model.destroy({ where: { id: req.params.id, ...(r.fixed || {}) } });
  res.json({ message: n ? 'Dihapus' : 'Tidak ada yang dihapus' });
});

// ---- Singletons ----
async function getOrCreateSingleton(model) {
  let row = await model.findOne({ order: [['id', 'ASC']] });
  if (!row) row = await model.create({});
  return row;
}
router.get('/singletons/:name', async (req, res) => {
  const model = singletons[req.params.name];
  if (!model) return res.status(404).json({ message: 'Setting tidak ditemukan' });
  const row = await getOrCreateSingleton(model);
  res.json(row.get({ plain: true }));
});
router.put('/singletons/:name', async (req, res) => {
  const model = singletons[req.params.name];
  if (!model) return res.status(404).json({ message: 'Setting tidak ditemukan' });
  const row = await getOrCreateSingleton(model);
  await row.update(pick(model, req.body));
  res.json(row.get({ plain: true }));
});

// ---- Image / media upload ----
const UPLOAD_DIR = path.resolve(__dirname, '..', '..', 'uploads');
fs.mkdirSync(UPLOAD_DIR, { recursive: true });
const storage = multer.diskStorage({
  destination: (req, file, cb) => cb(null, UPLOAD_DIR),
  filename: (req, file, cb) => {
    const safe = file.originalname.replace(/[^a-zA-Z0-9._-]/g, '_');
    cb(null, `${Date.now()}-${Math.round(Math.random() * 1e6)}-${safe}`);
  },
});
const upload = multer({ storage, limits: { fileSize: 25 * 1024 * 1024 } });

router.post('/upload', upload.single('file'), (req, res) => {
  if (!req.file) return res.status(400).json({ message: 'File tidak ada' });
  const base = process.env.PUBLIC_BASE_URL || `${req.protocol}://${req.get('host')}`;
  res.json({ url: `${base}/uploads/${req.file.filename}`, filename: req.file.filename });
});

module.exports = router;
