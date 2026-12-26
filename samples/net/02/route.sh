#!/usr/bin/env bash
. "$(dirname "$0")/../lib.sh"
pc 'ip addr show eth0 | grep "inet "'
pc 'ip route'
pc 'ip route get 172.28.10.20 | head -1'
pc 'ip route get 192.0.2.1 | head -1'
