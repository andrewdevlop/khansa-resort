'use strict';

const express = require('express');
const router = express.Router();
const m = require('../models');
const { publicMappers: P } = require('../entities');

const ok = (res, data) => res.json(data);
const wrap = (fn) => (req, res) => fn(req, res).catch((e) => res.status(500).json({ message: e.message }));

async function singleton(model) {
  const row = await model.findOne({ order: [['id', 'ASC']] });
  return row ? row.get({ plain: true }) : null;
}
async function listContent(type) {
  const rows = await m.ContentItem.findAll({ where: { type }, order: [['sort_order', 'ASC'], ['id', 'ASC']] });
  return rows.map((r) => P.content(r.get({ plain: true })));
}

// ---- Endpoints match APK ApiEndpoints paths exactly ----
router.get('/app-config', wrap(async (req, res) => {
  const r = await singleton(m.AppConfig);
  ok(res, r ? P.appConfig(r) : {});
}));

router.get('/hotel-profile', wrap(async (req, res) => {
  const r = await singleton(m.HotelProfile);
  ok(res, r ? P.hotelProfile(r) : {});
}));

router.get('/wifi-info', wrap(async (req, res) => {
  const r = await singleton(m.WifiInfo);
  ok(res, r ? P.wifi(r) : {});
}));

router.get('/menu-config', wrap(async (req, res) => {
  const rows = await m.MenuItem.findAll({ where: { enabled: true }, order: [['sort_order', 'ASC']] });
  ok(res, rows.map((r) => P.menuItem(r.get({ plain: true }))));
}));

router.get('/tv-channels', wrap(async (req, res) => {
  const rows = await m.TvChannel.findAll({ order: [['sort_order', 'ASC'], ['id', 'ASC']] });
  ok(res, rows.map((r) => P.tvChannel(r.get({ plain: true }))));
}));

router.get('/apps', wrap(async (req, res) => {
  const rows = await m.App.findAll({ order: [['sort_order', 'ASC'], ['id', 'ASC']] });
  ok(res, rows.map((r) => P.app(r.get({ plain: true }))));
}));

router.get('/banner-ads', wrap(async (req, res) => {
  const rows = await m.BannerAd.findAll({ order: [['sort_order', 'ASC'], ['id', 'ASC']] });
  ok(res, rows.map((r) => P.banner(r.get({ plain: true }))));
}));

router.get('/ticker-news', wrap(async (req, res) => {
  const rows = await m.TickerNews.findAll({ order: [['sort_order', 'ASC'], ['id', 'ASC']] });
  ok(res, rows.map((r) => r.text));
}));

router.get('/restaurants', wrap(async (req, res) => ok(res, await listContent('restaurant'))));
router.get('/facilities', wrap(async (req, res) => ok(res, await listContent('facility'))));
router.get('/nearby-places', wrap(async (req, res) => ok(res, await listContent('nearby'))));
router.get('/promos', wrap(async (req, res) => ok(res, await listContent('promo'))));
router.get('/events', wrap(async (req, res) => ok(res, await listContent('event'))));
router.get('/room-types', wrap(async (req, res) => ok(res, await listContent('room_type'))));

module.exports = router;
