#!/bin/sh
set -e

cd /var/www/html

# The source folder is mounted over the image, so make sure dependencies exist.
if [ ! -f vendor/autoload.php ]; then
    composer install --no-interaction --prefer-dist
fi

# Filament assets are not committed; publish them on first start.
if [ ! -d public/js/filament ]; then
    php artisan filament:assets
fi

if [ ! -f .env ]; then
    cp .env.example .env
fi

if ! grep -q '^APP_KEY=base64:' .env; then
    php artisan key:generate --force
fi

# Wait for Postgres before handing over (migrations are run by hand).
php -r '
$host = getenv("DB_HOST") ?: "postgres";
$port = getenv("DB_PORT") ?: 5432;
for ($i = 0; $i < 30; $i++) {
    if (@fsockopen($host, (int) $port)) { exit(0); }
    sleep(1);
}
fwrite(STDERR, "Postgres did not come up on {$host}:{$port}\n");
exit(1);
'

exec "$@"
