#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

if [ -f .env ]; then
  echo ".env already exists, not overwriting it." >&2
  exit 1
fi

umask 077
cat > .env <<EOF
MYSQL_ROOT_PASSWORD=$(openssl rand -hex 18)
DB_PASSWORD=$(openssl rand -hex 18)
JWT_SECRET=$(openssl rand -hex 32)
APP_TIMEZONE=${APP_TIMEZONE:-UTC}
EOF

echo "Created .env with random secrets."