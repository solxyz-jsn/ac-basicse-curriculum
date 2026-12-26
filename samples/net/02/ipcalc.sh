#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
pc 'ipcalc -n -b -m 192.168.10.130/24'
pc 'ipcalc -n -b -m 192.168.10.130/26'
