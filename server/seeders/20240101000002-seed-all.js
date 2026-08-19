'use strict';

const fs = require('fs');
const path = require('path');
const bcrypt = require('bcryptjs');
require('dotenv').config();

// Seed straight from the APK's bundled mock JSON so the dashboard starts in sync with the app.
const MOCK_DIR = path.resolve(__dirname, '..', '..', 'apk', 'app', 'src', 'main', 'assets', 'mock');
const readJson = (f) => JSON.parse(fs.readFileSync(path.join(MOCK_DIR, f), 'utf8'));
const now = () => new Date();
const j = (v) => JSON.stringify(v || []);

module.exports = {
  async up(queryInterface) {
    // ---- Admin user ----
    await queryInterface.bulkInsert('users', [{
      username: process.env.ADMIN_USERNAME || 'admin',
      password_hash: bcrypt.hashSync(process.env.ADMIN_PASSWORD || 'admin123', 10),
      created_at: now(), updated_at: now(),
    }]);

    // ---- App config (singleton) ----
    const ac = readJson('app_config.json');
    await queryInterface.bulkInsert('app_config', [{
      logo_text: ac.logoText, guest_name: ac.guestName || '',
      background_url: ac.backgroundUrl || '',
      background_morning: ac.backgroundMorning || null,
      background_afternoon: ac.backgroundAfternoon || null,
      background_evening: ac.backgroundEvening || null,
      background_night: ac.backgroundNight || null,
      welcome_title: ac.welcomeTitle, welcome_subtitle: ac.welcomeSubtitle,
      welcome_video_url: ac.welcomeVideoUrl || null,
      setting_pin: ac.settingPin || '1234',
      rolling_interval_sec: ac.rollingIntervalSec || 6,
      launcher_duration_sec: 3,
      created_at: now(), updated_at: now(),
    }]);

    // ---- Hotel profile (singleton) ----
    const hp = readJson('hotel_profile.json');
    await queryInterface.bulkInsert('hotel_profile', [{
      name: hp.name, tagline: hp.tagline || '', description: hp.description || '',
      logo_url: hp.logoUrl || '', phone: hp.phone || '', email: hp.email || '',
      address: hp.address || '', check_in_time: hp.checkInTime || '',
      check_out_time: hp.checkOutTime || '', reception_hours: hp.receptionHours || '',
      highlights: j(hp.highlights), gallery: j(hp.gallery),
      created_at: now(), updated_at: now(),
    }]);

    // ---- Wifi (singleton) ----
    const wf = readJson('wifi_info.json');
    await queryInterface.bulkInsert('wifi_info', [{
      ssid: wf.ssid, password: wf.password, qr_code_url: wf.qrCodeUrl || null,
      created_at: now(), updated_at: now(),
    }]);

    // ---- Menu items ----
    await queryInterface.bulkInsert('menu_items', readJson('menu_config.json').map((m, i) => ({
      slug: m.id, label: m.label, icon: m.icon || '', route: m.route || m.id,
      sort_order: m.order ?? i, enabled: m.enabled !== false,
      created_at: now(), updated_at: now(),
    })));

    // ---- TV channels ----
    await queryInterface.bulkInsert('tv_channels', readJson('tv_channels.json').map((c, i) => ({
      channel_name: c.channelName, channel_number: c.channelNumber || 0,
      logo_url: c.logoUrl || '', stream_url: c.streamUrl || null,
      input_source_id: c.inputSourceId || null, sort_order: i,
      created_at: now(), updated_at: now(),
    })));

    // ---- Apps ----
    await queryInterface.bulkInsert('apps', readJson('apps.json').map((a, i) => ({
      slug: a.id, name: a.name, icon_url: a.iconUrl || '', package_name: a.packageName || '',
      launch_type: a.launchType || 'native_app', deep_link_url: a.deepLinkUrl || null, sort_order: i,
      created_at: now(), updated_at: now(),
    })));

    // ---- Banner ads ----
    await queryInterface.bulkInsert('banner_ads', readJson('banner_ads.json').map((b, i) => ({
      type: b.type || 'image', url: b.url, title: b.title || null,
      duration_sec: b.durationSec || 6, sort_order: i,
      created_at: now(), updated_at: now(),
    })));

    // ---- Ticker news ----
    await queryInterface.bulkInsert('ticker_news', readJson('ticker_news.json').map((t, i) => ({
      text: t, sort_order: i, created_at: now(), updated_at: now(),
    })));

    // ---- Content items (restaurant/facility/nearby/promo/event/room_type) ----
    const contentFiles = [
      ['restaurants.json', 'restaurant'],
      ['facilities.json', 'facility'],
      ['nearby_places.json', 'nearby'],
      ['promos.json', 'promo'],
      ['events.json', 'event'],
      ['room_types.json', 'room_type'],
    ];
    const rows = [];
    for (const [file, type] of contentFiles) {
      readJson(file).forEach((it, i) => rows.push({
        type, name: it.name, image_url: it.imageUrl || '', description: it.description || '',
        open_hours: it.openHours || null, date: it.date || null, distance: it.distance || null,
        valid_until: it.validUntil || null, location: it.location || null,
        category: it.category || null, tags: j(it.tags), sort_order: i,
        created_at: now(), updated_at: now(),
      }));
    }
    await queryInterface.bulkInsert('content_items', rows);
  },

  async down(queryInterface) {
    for (const t of [
      'content_items', 'ticker_news', 'banner_ads', 'apps', 'tv_channels',
      'menu_items', 'wifi_info', 'hotel_profile', 'app_config', 'users',
    ]) {
      await queryInterface.bulkDelete(t, null, {});
    }
  },
};
