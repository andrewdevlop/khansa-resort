'use strict';

const express = require('express');
const bcrypt = require('bcryptjs');
const router = express.Router();
const m = require('../models');
const { signToken, requireAuth } = require('../middleware/auth');

router.post('/login', async (req, res) => {
  const { username, password } = req.body || {};
  if (!username || !password) return res.status(400).json({ message: 'Username & password wajib diisi' });
  const user = await m.User.findOne({ where: { username } });
  if (!user || !bcrypt.compareSync(password, user.password_hash)) {
    return res.status(401).json({ message: 'Username atau password salah' });
  }
  res.json({ token: signToken(user), user: { id: user.id, username: user.username } });
});

router.get('/me', requireAuth, (req, res) => res.json({ user: req.user }));

module.exports = router;
