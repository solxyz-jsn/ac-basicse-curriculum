#!/usr/bin/env bash
cd "$(dirname "$0")"
. ../db-lab/compare.sh
compare_all 0*/*.sql 0*/*.steps exercise/answer/*.sql
