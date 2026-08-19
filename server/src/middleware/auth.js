'use strict';

const jwt = require('jsonwebtoken');
const SECRET = process.env.SESSION_SECRET || 'dev-secret';

function signToken(user) {
  return jwt.sign({ id: user.id, username: user.username }, SECRET, { expiresIn: '7d' });
}

function requireAuth(req, res, next) {
  const h = req.headers.authorization || '';
  const token = h.startsWith('Bearer ') ? h.slice(7) : null;
  if (!token) return res.status(401).json({ message: 'Unauthorized' });
  try {
    req.user = jwt.verify(token, SECRET);
    next();
  } catch {
    return res.status(401).json({ message: 'Token invalid atau kedaluwarsa' });
  }
}

module.exports = { signToken, requireAuth };
