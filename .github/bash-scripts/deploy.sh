#!/bin/bash
set -euo pipefail

# CONFIGURATION
APP_NAME="bitelo-api"
DB_NAME="bitelo-db"
REDIS_NAME="bitelo-redis"
NETWORK_NAME="bitelo-network"
IMAGE="ghcr.io/amir-hshahi/bitelo/bitelo-api:latest"
POSTGRES_IMAGE="postgres:16-alpine"
REDIS_IMAGE="redis:latest"
PORT=8080
DB_PORT=5432
REDIS_PORT=6379

# Validate required environment variables
required_vars=("GHCR_TOKEN" "DB_USER" "DB_PASSWORD" "DB_DATABASE" "REDIS_HOST" "REDIS_PASSWORD")
for var in "${required_vars[@]}"; do
  if [ -z "${!var:-}" ]; then
    echo "ERROR: $var is not set. Exiting."
    exit 1
  fi
done

# DEPLOYMENT
echo ">>> [$(date)] Logging in to GHCR..."
echo "${GHCR_TOKEN}" | docker login ghcr.io -u "Amir-HShahi" --password-stdin

echo ">>> [$(date)] Pulling latest image from GHCR..."
docker pull "${IMAGE}"

# Create Docker network if it doesn't exist
if ! docker network inspect "${NETWORK_NAME}" >/dev/null 2>&1; then
  echo ">>> [$(date)] Creating Docker network..."
  docker network create "${NETWORK_NAME}"
fi

# DATABASE SETUP
# Check if PostgreSQL container is running
if docker ps -q -f name="${DB_NAME}" 2>/dev/null | grep -q .; then
  echo ">>> [$(date)] PostgreSQL container is already running"
else
  # Check if PostgreSQL container exists but is stopped
  if docker ps -aq -f name="${DB_NAME}" 2>/dev/null | grep -q .; then
    echo ">>> [$(date)] Starting existing PostgreSQL container..."
    docker start "${DB_NAME}"
  else
    echo ">>> [$(date)] Creating new PostgreSQL container..."
    docker run -d \
      --name "${DB_NAME}" \
      --network "${NETWORK_NAME}" \
      -e POSTGRES_USER="${DB_USER}" \
      -e POSTGRES_PASSWORD="${DB_PASSWORD}" \
      -e POSTGRES_DB="${DB_DATABASE}" \
      -v bitelo-postgres-data:/var/lib/postgresql/data \
      -p ${DB_PORT}:5432 \
      --restart unless-stopped \
      "${POSTGRES_IMAGE}"

    echo ">>> [$(date)] Waiting for PostgreSQL to be ready..."
    for i in {1..30}; do
      if docker exec "${DB_NAME}" pg_isready -U "${DB_USER}" >/dev/null 2>&1; then
        echo ">>> [$(date)] PostgreSQL is ready!"
        break
      fi
      echo ">>> [$(date)] Waiting for PostgreSQL... ($i/30)"
      sleep 2
    done
  fi
fi

# REDIS SETUP
# Check if Redis container is running
if docker ps -q -f name="${REDIS_NAME}" 2>/dev/null | grep -q .; then
  echo ">>> [$(date)] Redis container is already running"
else
  # Check if port is already in use by another process/container
  if lsof -Pi :${REDIS_PORT} -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo ">>> [$(date)] WARNING: Port ${REDIS_PORT} is already in use!"
    echo ">>> [$(date)] Checking for existing Redis processes..."

    # Try to find and stop any conflicting Redis containers
    EXISTING_REDIS=$(docker ps -q --filter "publish=${REDIS_PORT}")
    if [ -n "${EXISTING_REDIS}" ]; then
      echo ">>> [$(date)] Found conflicting container, stopping it..."
      docker stop ${EXISTING_REDIS} || true
      docker rm ${EXISTING_REDIS} || true
    fi
  fi

  # Check if Redis container exists but is stopped
  if docker ps -aq -f name="${REDIS_NAME}" 2>/dev/null | grep -q .; then
    echo ">>> [$(date)] Found existing Redis container..."

    # Remove it and recreate to avoid port binding issues
    echo ">>> [$(date)] Removing existing Redis container..."
    docker rm -f "${REDIS_NAME}" 2>/dev/null || true
  fi

  echo ">>> [$(date)] Creating new Redis container..."
  if [ -n "${REDIS_PASSWORD}" ]; then
    docker run -d \
      --name "${REDIS_NAME}" \
      --network "${NETWORK_NAME}" \
      -v bitelo-redis-data:/data \
      -p ${REDIS_PORT}:6379 \
      --restart unless-stopped \
      "${REDIS_IMAGE}" \
      redis-server --requirepass "${REDIS_PASSWORD}"
  else
    docker run -d \
      --name "${REDIS_NAME}" \
      --network "${NETWORK_NAME}" \
      -v bitelo-redis-data:/data \
      -p ${REDIS_PORT}:6379 \
      --restart unless-stopped \
      "${REDIS_IMAGE}"
  fi

  echo ">>> [$(date)] Waiting for Redis to be ready..."
  for i in {1..30}; do
    if [ -n "${REDIS_PASSWORD}" ]; then
      if docker exec "${REDIS_NAME}" redis-cli -a "${REDIS_PASSWORD}" ping >/dev/null 2>&1; then
        echo ">>> [$(date)] Redis is ready!"
        break
      fi
    else
      if docker exec "${REDIS_NAME}" redis-cli ping >/dev/null 2>&1; then
        echo ">>> [$(date)] Redis is ready!"
        break
      fi
    fi
    echo ">>> [$(date)] Waiting for Redis... ($i/30)"
    sleep 2
  done
fi

# APPLICATION DEPLOYMENT
# Stop running app container (if any)
if docker ps -q -f name="${APP_NAME}" 2>/dev/null | grep -q .; then
  echo ">>> [$(date)] Stopping old application container..."
  docker stop "${APP_NAME}"
fi

# Remove old app container (if any)
if docker ps -aq -f name="${APP_NAME}" 2>/dev/null | grep -q .; then
  echo ">>> [$(date)] Removing old application container..."
  docker rm "${APP_NAME}"
fi

echo ">>> [$(date)] Starting new application container..."
docker run -d \
  --name "${APP_NAME}" \
  --network "${NETWORK_NAME}" \
  -p ${PORT}:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://${DB_NAME}:5432/${DB_DATABASE}" \
  -e SPRING_DATASOURCE_USERNAME="${DB_USER}" \
  -e SPRING_DATASOURCE_PASSWORD="${DB_PASSWORD}" \
  -e SPRING_DATA_REDIS_HOST="${REDIS_HOST}" \
  -e SPRING_DATA_REDIS_PASSWORD="${REDIS_PASSWORD}" \
  --restart unless-stopped \
  "${IMAGE}"

echo ">>> [$(date)] Deployment complete!"
echo ""
echo ">>> [$(date)] Container status:"
docker ps -f name="${DB_NAME}"
docker ps -f name="${REDIS_NAME}"
docker ps -f name="${APP_NAME}"
echo ""
echo ">>> [$(date)] Application should be available at: http://localhost:${PORT}"