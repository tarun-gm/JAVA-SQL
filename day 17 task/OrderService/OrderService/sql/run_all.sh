#!/bin/bash
# Usage: ./sql/run_all.sh [mysql-admin-user]   (prompts for password)
U=${1:-root}
for f in 01_schema 02_seed 03_sp_place_order 04_vw_order_summary 05_app_user; do
  echo "Running $f.sql"; mysql -u "$U" -p < "$(dirname "$0")/$f.sql" || exit 1
done
