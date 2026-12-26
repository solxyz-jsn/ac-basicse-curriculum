#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
pc "printf 'GET / HTTP/1.1\r\nHost: web\r\n\r\n' | nc web 80"
