#!/bin/bash
# EC2 Bootstrap Script – runs once on first boot
# Installs Docker, creates RDS databases, pulls images, starts all containers

set -e
exec > /var/log/userdata.log 2>&1

echo "=== Starting EC2 bootstrap ==="

# 1. Update system
apt-get update -y
apt-get upgrade -y

# 2. Install Docker
curl -fsSL https://get.docker.com | sh
usermod -aG docker ubuntu
systemctl enable docker
systemctl start docker

# 3. Install Docker Compose plugin
apt-get install -y docker-compose-plugin

# 4. Install postgresql-client (to init RDS databases)
apt-get install -y postgresql-client

# 5. Create extra databases on RDS (assetdb, rightsdb, orderdb)
export PGPASSWORD="${db_password}"
psql -h "${db_host}" -U "${db_username}" -d authdb -c "CREATE DATABASE assetdb;" || true
psql -h "${db_host}" -U "${db_username}" -d authdb -c "CREATE DATABASE rightsdb;" || true
psql -h "${db_host}" -U "${db_username}" -d authdb -c "CREATE DATABASE orderdb;" || true
echo "=== Databases created ==="

# 6. Write .env file for Docker Compose
cat > /home/ubuntu/.env <<EOF
DOCKER_USERNAME=${docker_username}
DB_HOST=${db_host}
DB_USERNAME=${db_username}
DB_PASSWORD=${db_password}
EC2_PUBLIC_IP=$(curl -s http://169.254.169.254/latest/meta-data/public-ipv4)
JWT_SECRET=${jwt_secret}
HMAC_SECRET=${hmac_secret}
EOF

# 7. Pull docker-compose.yml from GitHub
mkdir -p /home/ubuntu/app
cd /home/ubuntu/app

# Clone repository
git clone https://github.com/SaiMokshithM/SOA-EndSem-Hackathon.git .
cp /home/ubuntu/.env .env

# 8. Pull images and start containers
docker compose pull
docker compose up -d

echo "=== Bootstrap complete! Containers starting... ==="
