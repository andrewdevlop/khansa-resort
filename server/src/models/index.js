'use strict';

const { Sequelize, DataTypes } = require('sequelize');
const cfg = require('../../config/config.js').development;

const sequelize = new Sequelize(cfg.database, cfg.username, cfg.password, {
  host: cfg.host,
  port: cfg.port,
  dialect: 'postgres',
  logging: false,
});

const base = { underscored: true, timestamps: true };
const S = DataTypes.STRING;
const T = DataTypes.TEXT;
const I = DataTypes.INTEGER;
const B = DataTypes.BOOLEAN;
const J = DataTypes.JSONB;

const User = sequelize.define('User', {
  username: { type: S, unique: true, allowNull: false },
  password_hash: { type: S, allowNull: false },
}, { ...base, tableName: 'users' });

const AppConfig = sequelize.define('AppConfig', {
  logo_text: S, guest_name: S, background_url: S,
  background_morning: S, background_afternoon: S, background_evening: S, background_night: S,
  welcome_title: S, welcome_subtitle: S, welcome_video_url: S,
  setting_pin: S, rolling_interval_sec: I, launcher_duration_sec: I,
}, { ...base, tableName: 'app_config' });

const HotelProfile = sequelize.define('HotelProfile', {
  name: S, tagline: S, description: T, logo_url: S, phone: S, email: S, address: S,
  check_in_time: S, check_out_time: S, reception_hours: S,
  highlights: { type: J, defaultValue: [] }, gallery: { type: J, defaultValue: [] },
}, { ...base, tableName: 'hotel_profile' });

const WifiInfo = sequelize.define('WifiInfo', {
  ssid: S, password: S, qr_code_url: S,
}, { ...base, tableName: 'wifi_info' });

const MenuItem = sequelize.define('MenuItem', {
  slug: S, label: S, icon: S, route: S, sort_order: I, enabled: { type: B, defaultValue: true },
}, { ...base, tableName: 'menu_items' });

const TvChannel = sequelize.define('TvChannel', {
  channel_name: S, channel_number: I, logo_url: S, stream_url: S, input_source_id: S, sort_order: I,
}, { ...base, tableName: 'tv_channels' });

const App = sequelize.define('App', {
  slug: S, name: S, icon_url: S, package_name: S, launch_type: S, deep_link_url: S, sort_order: I,
}, { ...base, tableName: 'apps' });

const BannerAd = sequelize.define('BannerAd', {
  type: S, url: S, title: S, duration_sec: I, sort_order: I,
}, { ...base, tableName: 'banner_ads' });

const TickerNews = sequelize.define('TickerNews', {
  text: T, sort_order: I,
}, { ...base, tableName: 'ticker_news' });

const ContentItem = sequelize.define('ContentItem', {
  type: S, name: S, image_url: S, description: T,
  open_hours: S, date: S, distance: S, valid_until: S, location: S, category: S,
  tags: { type: J, defaultValue: [] }, sort_order: I,
}, { ...base, tableName: 'content_items' });

module.exports = {
  sequelize, Sequelize,
  User, AppConfig, HotelProfile, WifiInfo, MenuItem, TvChannel, App, BannerAd, TickerNews, ContentItem,
};
