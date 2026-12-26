#!/usr/bin/env bash
cd "$(dirname "$0")"
echo '$ node lint.mjs ../api/excel.yaml'; node lint.mjs ../api/excel.yaml
echo; echo '$ node lint.mjs ../api/order.yaml'; node lint.mjs ../api/order.yaml
