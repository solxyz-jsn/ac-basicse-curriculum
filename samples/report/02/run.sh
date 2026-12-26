#!/usr/bin/env bash
cd "$(dirname "$0")"; . ../lib.sh
run report.Invoice
run report.Preview target/out/invoice.pdf target/out/invoice.png
