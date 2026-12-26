#!/usr/bin/env bash
cd "$(dirname "$0")"
../../../node_modules/.bin/vite build "${1:-start}" --config vite.config.js --logLevel error || exit 1
node check.mjs
