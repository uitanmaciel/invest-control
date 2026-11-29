#!/bin/sh
# Runs the project SQL in dependency order. Strips the UTF-8 BOM that psql rejects.
set -eu

run() {
    echo "==> $1"
    sed '1s/^\xEF\xBB\xBF//' "$1" | psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"
}

cd /database
run schema.sql
# views come before the functions, which return their rows
run views.sql
for f in functions/*.sql procedures/*.sql procedures/business/*.sql; do run "$f"; done
run seed.sql
