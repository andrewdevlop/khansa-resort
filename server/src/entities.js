'use strict';

const m = require('./models');

/**
 * Admin CRUD resources (list-type). `fixed` scopes a shared table (content_items) by type.
 * `search` = columns matched by the dashboard search box. `order` = default sort.
 */
const resources = {
  menu: { model: m.MenuItem, order: [['sort_order', 'ASC']], search: ['label', 'slug'] },
  tvChannels: { model: m.TvChannel, order: [['sort_order', 'ASC']], search: ['channel_name'] },
  apps: { model: m.App, order: [['sort_order', 'ASC']], search: ['name', 'package_name'] },
  banners: { model: m.BannerAd, order: [['sort_order', 'ASC']], search: ['title'] },
  ticker: { model: m.TickerNews, order: [['sort_order', 'ASC']], search: ['text'] },
  restaurants: { model: m.ContentItem, order: [['sort_order', 'ASC']], search: ['name', 'category'], fixed: { type: 'restaurant' } },
  facilities: { model: m.ContentItem, order: [['sort_order', 'ASC']], search: ['name', 'category'], fixed: { type: 'facility' } },
  nearby: { model: m.ContentItem, order: [['sort_order', 'ASC']], search: ['name', 'category'], fixed: { type: 'nearby' } },
  promos: { model: m.ContentItem, order: [['sort_order', 'ASC']], search: ['name'], fixed: { type: 'promo' } },
  events: { model: m.ContentItem, order: [['sort_order', 'ASC']], search: ['name'], fixed: { type: 'event' } },
  roomTypes: { model: m.ContentItem, order: [['sort_order', 'ASC']], search: ['name'], fixed: { type: 'room_type' } },
};

/** Singleton settings (single-row config). */
const singletons = {
  appConfig: m.AppConfig,
  hotelProfile: m.HotelProfile,
  wifi: m.WifiInfo,
};

// ---- Public API mappers: DB row -> exact JSON shape the Android app expects ----
const str = (v) => (v == null ? null : String(v));

const publicMappers = {
  appConfig: (r) => ({
    logoText: r.logo_text, guestName: r.guest_name || '', backgroundUrl: r.background_url || '',
    backgroundMorning: r.background_morning, backgroundAfternoon: r.background_afternoon,
    backgroundEvening: r.background_evening, backgroundNight: r.background_night,
    welcomeTitle: r.welcome_title, welcomeSubtitle: r.welcome_subtitle, welcomeVideoUrl: r.welcome_video_url,
    settingPin: r.setting_pin || '1234', rollingIntervalSec: r.rolling_interval_sec || 6,
  }),
  hotelProfile: (r) => ({
    name: r.name, tagline: r.tagline || '', description: r.description || '', logoUrl: r.logo_url || '',
    phone: r.phone || '', email: r.email || '', address: r.address || '',
    checkInTime: r.check_in_time || '', checkOutTime: r.check_out_time || '', receptionHours: r.reception_hours || '',
    highlights: r.highlights || [], gallery: r.gallery || [],
  }),
  wifi: (r) => ({ ssid: r.ssid, password: r.password, qrCodeUrl: r.qr_code_url }),
  menuItem: (r) => ({ id: r.slug, label: r.label, icon: r.icon || '', route: r.route || r.slug, order: r.sort_order || 0, enabled: r.enabled !== false }),
  tvChannel: (r) => ({ id: str(r.id), channelName: r.channel_name, channelNumber: r.channel_number || 0, logoUrl: r.logo_url || '', streamUrl: r.stream_url, inputSourceId: r.input_source_id }),
  app: (r) => ({ id: r.slug || str(r.id), name: r.name, iconUrl: r.icon_url || '', packageName: r.package_name || '', launchType: r.launch_type || 'native_app', deepLinkUrl: r.deep_link_url }),
  banner: (r) => ({ id: str(r.id), type: r.type || 'image', url: r.url, title: r.title, durationSec: r.duration_sec || 6 }),
  content: (r) => ({
    id: str(r.id), name: r.name, imageUrl: r.image_url || '', description: r.description || '',
    openHours: r.open_hours, date: r.date, distance: r.distance, validUntil: r.valid_until,
    location: r.location, category: r.category, tags: r.tags || [],
  }),
};

module.exports = { resources, singletons, publicMappers };
