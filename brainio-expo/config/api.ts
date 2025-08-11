// API Configuration
export const API_CONFIG = {
  // Thay đổi URL backend của bạn ở đây
  BASE_URL: 'http://localhost:8080/api', // Sử dụng localhost để tránh vấn đề CORS
  
  // Timeout cho requests (milliseconds)
  TIMEOUT: 10000,
  
  // Retry configuration
  MAX_RETRIES: 3,
  RETRY_DELAY: 1000,
  
  // Headers
  DEFAULT_HEADERS: {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
  },
  
  // Mobile-specific endpoints
  MOBILE_ENDPOINTS: {
    AUTH: '/auth',
    MOBILE: '/mobile',
  },
};

// Environment-specific configurations
export const ENV_CONFIG = {
  development: {
    BASE_URL: 'http://localhost:8080/api', // Sử dụng localhost để tránh vấn đề CORS
    LOG_LEVEL: 'debug',
  },
  staging: {
    BASE_URL: 'https://staging-api.brainio.com/api',
    LOG_LEVEL: 'info',
  },
  production: {
    BASE_URL: 'https://api.brainio.com/api',
    LOG_LEVEL: 'error',
  },
};

// Get current environment
export const getCurrentEnv = () => {
  // You can set this based on your build configuration
  return process.env.NODE_ENV || 'development';
};

// Get API configuration for current environment
export const getApiConfig = () => {
  const env = getCurrentEnv();
  return {
    ...API_CONFIG,
    ...ENV_CONFIG[env as keyof typeof ENV_CONFIG],
  };
}; 