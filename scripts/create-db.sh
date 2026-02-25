#!/usr/bin/env bash
# Create hackathon_db if it does not exist (e.g. after a full DB reset).
set -e
export PGPASSWORD="${POSTGRES_PASSWORD:-password}"
HOST="${POSTGRES_HOST:-db}"
USER="${POSTGRES_USER:-user}"
EXISTS=$(psql -h "$HOST" -U "$USER" -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname = 'hackathon_db'")
if [ "$EXISTS" != "1" ]; then
  psql -h "$HOST" -U "$USER" -d postgres -c "CREATE DATABASE hackathon_db;"
  echo "Created database hackathon_db."
else
  echo "Database hackathon_db already exists."
fi
