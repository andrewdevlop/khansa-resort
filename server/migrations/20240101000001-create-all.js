'use strict';

/** All tables for the Arta Hotel IPTV admin/content system. */
module.exports = {
  async up(queryInterface, Sequelize) {
    const { STRING, TEXT, INTEGER, BOOLEAN, JSONB, DATE } = Sequelize;
    const ts = () => ({
      created_at: { type: DATE, allowNull: false, defaultValue: Sequelize.fn('now') },
      updated_at: { type: DATE, allowNull: false, defaultValue: Sequelize.fn('now') },
    });
    const id = () => ({ id: { type: INTEGER, autoIncrement: true, primaryKey: true } });

    await queryInterface.createTable('users', {
      ...id(),
      username: { type: STRING, allowNull: false, unique: true },
      password_hash: { type: STRING, allowNull: false },
      ...ts(),
    });

    await queryInterface.createTable('app_config', {
      ...id(),
      logo_text: { type: STRING, defaultValue: 'HOTEL' },
      guest_name: { type: STRING, defaultValue: '' },
      background_url: { type: STRING, defaultValue: '' },
      background_morning: { type: STRING },
      background_afternoon: { type: STRING },
      background_evening: { type: STRING },
      background_night: { type: STRING },
      welcome_title: { type: STRING, defaultValue: 'Dear Guest' },
      welcome_subtitle: { type: STRING, defaultValue: 'Welcome' },
      welcome_video_url: { type: STRING },
      setting_pin: { type: STRING, defaultValue: '1234' },
      rolling_interval_sec: { type: INTEGER, defaultValue: 6 },
      launcher_duration_sec: { type: INTEGER, defaultValue: 3 },
      ...ts(),
    });

    await queryInterface.createTable('hotel_profile', {
      ...id(),
      name: { type: STRING, defaultValue: 'Hotel' },
      tagline: { type: STRING, defaultValue: '' },
      description: { type: TEXT, defaultValue: '' },
      logo_url: { type: STRING, defaultValue: '' },
      phone: { type: STRING, defaultValue: '' },
      email: { type: STRING, defaultValue: '' },
      address: { type: STRING, defaultValue: '' },
      check_in_time: { type: STRING, defaultValue: '' },
      check_out_time: { type: STRING, defaultValue: '' },
      reception_hours: { type: STRING, defaultValue: '' },
      highlights: { type: JSONB, defaultValue: [] },
      gallery: { type: JSONB, defaultValue: [] },
      ...ts(),
    });

    await queryInterface.createTable('wifi_info', {
      ...id(),
      ssid: { type: STRING, defaultValue: '' },
      password: { type: STRING, defaultValue: '' },
      qr_code_url: { type: STRING },
      ...ts(),
    });

    await queryInterface.createTable('menu_items', {
      ...id(),
      slug: { type: STRING, allowNull: false },
      label: { type: STRING, allowNull: false },
      icon: { type: STRING, defaultValue: '' },
      route: { type: STRING, defaultValue: '' },
      sort_order: { type: INTEGER, defaultValue: 0 },
      enabled: { type: BOOLEAN, defaultValue: true },
      ...ts(),
    });

    await queryInterface.createTable('tv_channels', {
      ...id(),
      channel_name: { type: STRING, allowNull: false },
      channel_number: { type: INTEGER, defaultValue: 0 },
      logo_url: { type: STRING, defaultValue: '' },
      stream_url: { type: STRING },
      input_source_id: { type: STRING },
      sort_order: { type: INTEGER, defaultValue: 0 },
      ...ts(),
    });

    await queryInterface.createTable('apps', {
      ...id(),
      slug: { type: STRING, defaultValue: '' },
      name: { type: STRING, allowNull: false },
      icon_url: { type: STRING, defaultValue: '' },
      package_name: { type: STRING, defaultValue: '' },
      launch_type: { type: STRING, defaultValue: 'native_app' },
      deep_link_url: { type: STRING },
      sort_order: { type: INTEGER, defaultValue: 0 },
      ...ts(),
    });

    await queryInterface.createTable('banner_ads', {
      ...id(),
      type: { type: STRING, defaultValue: 'image' },
      url: { type: STRING, allowNull: false },
      title: { type: STRING },
      duration_sec: { type: INTEGER, defaultValue: 6 },
      sort_order: { type: INTEGER, defaultValue: 0 },
      ...ts(),
    });

    await queryInterface.createTable('ticker_news', {
      ...id(),
      text: { type: TEXT, allowNull: false },
      sort_order: { type: INTEGER, defaultValue: 0 },
      ...ts(),
    });

    await queryInterface.createTable('content_items', {
      ...id(),
      type: { type: STRING, allowNull: false }, // restaurant|facility|nearby|promo|event|room_type
      name: { type: STRING, allowNull: false },
      image_url: { type: STRING, defaultValue: '' },
      description: { type: TEXT, defaultValue: '' },
      open_hours: { type: STRING },
      date: { type: STRING },
      distance: { type: STRING },
      valid_until: { type: STRING },
      location: { type: STRING },
      category: { type: STRING },
      tags: { type: JSONB, defaultValue: [] },
      sort_order: { type: INTEGER, defaultValue: 0 },
      ...ts(),
    });

    await queryInterface.addIndex('content_items', ['type']);
    await queryInterface.addIndex('menu_items', ['sort_order']);
  },

  async down(queryInterface) {
    for (const t of [
      'content_items', 'ticker_news', 'banner_ads', 'apps', 'tv_channels',
      'menu_items', 'wifi_info', 'hotel_profile', 'app_config', 'users',
    ]) {
      await queryInterface.dropTable(t);
    }
  },
};
