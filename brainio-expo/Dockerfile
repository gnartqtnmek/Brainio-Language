# Multi-stage build cho ứng dụng mobile
FROM node:18-alpine AS base

# Cài đặt dependencies cần thiết
RUN apk add --no-cache \
    git \
    python3 \
    make \
    g++ \
    && npm install -g @expo/cli

# Stage 1: Dependencies
FROM base AS deps
WORKDIR /app

# Copy package files
COPY package*.json ./
COPY yarn.lock* ./

# Cài đặt dependencies
RUN npm ci --only=production && npm cache clean --force

# Stage 2: Build
FROM base AS builder
WORKDIR /app

# Copy dependencies
COPY --from=deps /app/node_modules ./node_modules

# Copy source code
COPY . .

# Build ứng dụng
RUN npm run build:web

# Stage 3: Production
FROM nginx:alpine AS production

# Copy built files
COPY --from=builder /app/web-build /usr/share/nginx/html

# Copy nginx configuration
COPY nginx.conf /etc/nginx/nginx.conf

# Expose port
EXPOSE 80

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD curl -f http://localhost/ || exit 1

# Start nginx
CMD ["nginx", "-g", "daemon off;"]
