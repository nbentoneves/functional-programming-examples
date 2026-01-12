# LocalStack Pro Integration Guide

This guide explains how to integrate LocalStack Pro with your Docker Compose setup.

## Setup Steps

### 1. Get Your LocalStack Pro Auth Token

1. Sign in to your LocalStack account at https://app.localstack.cloud
2. Navigate to **Account > Auth Token**
3. Copy your auth token

### 2. Configure Environment Variables

#### Option A: Using .env file (Recommended for development)

1. Copy the example file:
```bash
cp .env.example .env
```

2. Edit `.env` and add your token:
```bash
LOCALSTACK_AUTH_TOKEN=your-actual-token-here
LOCALSTACK_PERSISTENCE=1
```

3. Start LocalStack:
```bash
docker-compose up -d
```

#### Option B: Export environment variable (Temporary)

```bash
export LOCALSTACK_AUTH_TOKEN=your-actual-token-here
docker-compose up -d
```

#### Option C: Add to shell profile (Permanent)

Add to `~/.zshrc` or `~/.bashrc`:
```bash
export LOCALSTACK_AUTH_TOKEN=your-actual-token-here
```

Then reload:
```bash
source ~/.zshrc
```

### 3. Verify LocalStack Pro is Running

```bash
# Check health
curl http://localhost:4566/_localstack/health

# Check Pro status
docker logs localstack-rds | grep -i "pro"

# Verify RDS is available
docker exec localstack-rds awslocal rds describe-db-instances
```

## Docker Compose Configuration Explained

```yaml
services:
  localstack:
    image: localstack/localstack:latest
    environment:
      # Required: Your Pro auth token
      - LOCALSTACK_AUTH_TOKEN=${LOCALSTACK_AUTH_TOKEN:?LOCALSTACK_AUTH_TOKEN is required}
      
      # Optional: Enable data persistence across restarts
      - PERSISTENCE=${LOCALSTACK_PERSISTENCE:-0}
      
      # Services to enable (rds requires Pro)
      - SERVICES=rds
      
      # Enable debug logging
      - DEBUG=1
      
      # Required for RDS to work properly
      - DOCKER_HOST=unix:///var/run/docker.sock
    
    ports:
      # LocalStack Gateway - main endpoint
      - "4566:4566"
      
      # RDS PostgreSQL port range
      - "4510-4559:4510-4559"
    
    volumes:
      # Persistent storage for LocalStack data
      - localstack_data:/var/lib/localstack
      
      # Required for RDS to spawn PostgreSQL containers
      - /var/run/docker.sock:/var/run/docker.sock
    
    # Automatic restart unless manually stopped
    restart: unless-stopped
```

## Features Enabled

### ✅ LocalStack Pro Features
- **RDS** - Relational Database Service (PostgreSQL, MySQL, etc.)
- Full AWS API compatibility
- Data persistence (optional)
- Advanced networking features

### ✅ Configuration Highlights
- **Auth Token Validation** - Fails fast if token is missing
- **Health Checks** - Automatic container health monitoring
- **Auto Restart** - Restarts unless manually stopped
- **Persistence** - Optional data persistence between restarts
- **Debug Mode** - Detailed logging for troubleshooting

## Using the Helper Script

The `start-local.sh` script automates the setup:

```bash
./start-local.sh
```

This script will:
1. ✅ Check if Docker is running
2. ✅ Check if LOCALSTACK_AUTH_TOKEN is set
3. ✅ Start LocalStack with docker-compose
4. ✅ Wait for LocalStack to be ready
5. ✅ Create RDS PostgreSQL instance
6. ✅ Display connection information

## Troubleshooting

### Error: "LOCALSTACK_AUTH_TOKEN is required"

**Solution:** Set your auth token before running docker-compose:
```bash
export LOCALSTACK_AUTH_TOKEN=your-token
# Or create .env file
```

### Error: "The API for service 'rds' is not included in your license"

**Causes:**
1. Auth token not set correctly
2. Invalid or expired token
3. Token doesn't have Pro access

**Solution:**
1. Verify token is correct
2. Check token at https://app.localstack.cloud
3. Ensure you have an active Pro subscription

### Container keeps restarting

**Check logs:**
```bash
docker logs localstack-rds
```

**Common issues:**
- Invalid auth token
- Port conflicts (4566, 4510-4559)
- Docker socket permission issues

### RDS Instance Not Creating

**Check RDS logs:**
```bash
docker exec localstack-rds awslocal rds describe-db-instances
```

**Manual creation:**
```bash
docker exec localstack-rds awslocal rds create-db-instance \
  --db-instance-identifier persondb-instance \
  --db-instance-class db.t3.micro \
  --engine postgres \
  --master-username postgres \
  --master-user-password postgres \
  --allocated-storage 20 \
  --db-name persondb
```

## Data Persistence

To enable persistence (data survives container restarts):

1. Set in `.env`:
```bash
LOCALSTACK_PERSISTENCE=1
```

2. Or export:
```bash
export LOCALSTACK_PERSISTENCE=1
docker-compose up -d
```

**Note:** RDS data is stored in the Docker volume `localstack_data`

## Commands Cheat Sheet

```bash
# Start LocalStack Pro
docker-compose up -d

# Stop LocalStack
docker-compose down

# Stop and remove data
docker-compose down -v

# View logs
docker-compose logs -f localstack

# Check health
curl http://localhost:4566/_localstack/health

# List RDS instances
docker exec localstack-rds awslocal rds describe-db-instances

# Connect to PostgreSQL
psql -h localhost -p 4510 -U postgres -d persondb

# Restart LocalStack
docker-compose restart

# Update LocalStack image
docker-compose pull
docker-compose up -d
```

## Security Best Practices

1. ✅ **Never commit `.env` file** - Already in .gitignore
2. ✅ **Never commit auth tokens** - Use environment variables
3. ✅ **Rotate tokens periodically** - Update in LocalStack dashboard
4. ✅ **Use different tokens** - Dev, staging, and production
5. ✅ **Limit token scope** - If available in LocalStack settings

## Additional Resources

- [LocalStack Pro Documentation](https://docs.localstack.cloud/getting-started/pro/)
- [LocalStack RDS Documentation](https://docs.localstack.cloud/user-guide/aws/rds/)
- [LocalStack Dashboard](https://app.localstack.cloud)
- [LocalStack GitHub](https://github.com/localstack/localstack)

## Support

If you encounter issues:
1. Check LocalStack logs: `docker logs localstack-rds`
2. Check LocalStack docs: https://docs.localstack.cloud
3. Contact LocalStack support: support@localstack.cloud
4. Community Slack: https://localstack.cloud/slack

---

**Your LocalStack Pro is now fully integrated!** 🚀

