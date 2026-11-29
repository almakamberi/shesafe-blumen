#!/bin/sh
set -e
cd /var/www/html

# Render's generated secrets are plain base64; Laravel wants the "base64:" prefix.
case "$APP_KEY" in
    base64:*|"") ;;
    *) export APP_KEY="base64:$APP_KEY" ;;
esac
if [ -z "$APP_KEY" ]; then
    echo "APP_KEY is not set." >&2
    exit 1
fi

# Render tells the app its public address.
export APP_URL="${APP_URL:-$RENDER_EXTERNAL_URL}"

# Apache's main config listens on 80; this container listens only on $PORT.
sed -i 's/^Listen 80$//' /etc/apache2/ports.conf

php artisan config:cache
php artisan route:cache
php artisan view:cache
php artisan migrate --force

# Admin login from ADMIN_EMAIL / ADMIN_PASSWORD (updated on every deploy).
php artisan db:seed --class=AdminSeeder --force

# Optional synthetic demo data (BLUMEN_DEMO_DATA=true), only into an empty database.
if [ "$BLUMEN_DEMO_DATA" = "true" ]; then
    php artisan blumen:demo-if-empty
fi

chown -R www-data:www-data storage bootstrap/cache

# Scheduled jobs (expiring quiet alerts) run alongside the web server.
su -s /bin/sh www-data -c "php artisan schedule:work" &

exec apache2-foreground
