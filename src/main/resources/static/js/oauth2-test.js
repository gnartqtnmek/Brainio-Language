/**
 * OAuth2 Test Utility for Brainio
 * Cung cấp các function để test và debug OAuth2
 */

class OAuth2Tester {
    constructor() {
        this.baseUrl = window.location.origin;
        this.endpoints = {
            config: '/api/oauth2/config',
            health: '/api/oauth2/health',
            endpoints: '/api/oauth2/endpoints',
            userInfo: '/api/oauth2/user-info'
        };
    }

    /**
     * Test OAuth2 configuration
     */
    async testConfiguration() {
        try {
            console.log('🔍 Testing OAuth2 configuration...');
            const response = await fetch(this.endpoints.config);
            const config = await response.json();
            
            console.log('📋 OAuth2 Configuration:', config);
            this.displayConfiguration(config);
            
            return config;
        } catch (error) {
            console.error('❌ Error testing OAuth2 configuration:', error);
            this.showError('Không thể kiểm tra cấu hình OAuth2: ' + error.message);
            return null;
        }
    }

    /**
     * Test OAuth2 health
     */
    async testHealth() {
        try {
            console.log('🏥 Testing OAuth2 health...');
            const response = await fetch(this.endpoints.health);
            const health = await response.json();
            
            console.log('💚 OAuth2 Health:', health);
            this.displayHealth(health);
            
            return health;
        } catch (error) {
            console.error('❌ Error testing OAuth2 health:', error);
            this.showError('Không thể kiểm tra sức khỏe OAuth2: ' + error.message);
            return null;
        }
    }

    /**
     * Test OAuth2 endpoints
     */
    async testEndpoints() {
        try {
            console.log('🔗 Testing OAuth2 endpoints...');
            const response = await fetch(this.endpoints.endpoints);
            const endpoints = await response.json();
            
            console.log('🔗 OAuth2 Endpoints:', endpoints);
            this.displayEndpoints(endpoints);
            
            return endpoints;
        } catch (error) {
            console.error('❌ Error testing OAuth2 endpoints:', error);
            this.showError('Không thể kiểm tra endpoints OAuth2: ' + error.message);
            return null);
        }
    }

    /**
     * Test current user info (after OAuth2 login)
     */
    async testUserInfo() {
        try {
            console.log('👤 Testing current user info...');
            const response = await fetch(this.endpoints.userInfo);
            const userInfo = await response.json();
            
            console.log('👤 User Info:', userInfo);
            this.displayUserInfo(userInfo);
            
            return userInfo;
        } catch (error) {
            console.error('❌ Error testing user info:', error);
            this.showError('Không thể lấy thông tin user: ' + error.message);
            return null;
        }
    }

    /**
     * Run all tests
     */
    async runAllTests() {
        console.log('🚀 Starting OAuth2 tests...');
        
        const results = {
            config: await this.testConfiguration(),
            health: await this.testHealth(),
            endpoints: await this.testEndpoints(),
            userInfo: await this.testUserInfo()
        };
        
        console.log('📊 All test results:', results);
        this.generateTestReport(results);
        
        return results;
    }

    /**
     * Display configuration results
     */
    displayConfiguration(config) {
        const container = document.getElementById('oauth2-config-results');
        if (!container) return;

        let html = '<div class="card mb-3">';
        html += '<div class="card-header"><h5>📋 OAuth2 Configuration</h5></div>';
        html += '<div class="card-body">';

        if (config.status === 'SUCCESS') {
            html += '<div class="alert alert-success">✅ Configuration loaded successfully</div>';
            
            if (config.google && config.google !== 'NOT_REGISTERED') {
                html += '<h6>🔍 Google OAuth2</h6>';
                html += '<ul class="list-unstyled">';
                html += `<li><strong>Client ID:</strong> ${config.google.clientId}</li>`;
                html += `<li><strong>Client Secret:</strong> ${config.google.clientSecret}</li>`;
                html += `<li><strong>Redirect URI:</strong> ${config.google.redirectUri}</li>`;
                html += `<li><strong>Scope:</strong> ${config.google.scope}</li>`;
                html += '</ul>';
            }

            if (config.facebook && config.facebook !== 'NOT_REGISTERED') {
                html += '<h6>📘 Facebook OAuth2</h6>';
                html += '<ul class="list-unstyled">';
                html += `<li><strong>Client ID:</strong> ${config.facebook.clientId}</li>`;
                html += `<li><strong>Client Secret:</strong> ${config.facebook.clientSecret}</li>`;
                html += `<li><strong>Redirect URI:</strong> ${config.facebook.redirectUri}</li>`;
                html += `<li><strong>Scope:</strong> ${config.facebook.scope}</li>`;
                html += '</ul>';
            }
        } else {
            html += `<div class="alert alert-danger">❌ ${config.message}</div>`;
        }

        html += '</div></div>';
        container.innerHTML = html;
    }

    /**
     * Display health results
     */
    displayHealth(health) {
        const container = document.getElementById('oauth2-health-results');
        if (!container) return;

        let html = '<div class="card mb-3">';
        html += '<div class="card-header"><h5>💚 OAuth2 Health</h5></div>';
        html += '<div class="card-body">';

        html += `<div class="alert alert-${health.overall_status === 'READY' ? 'success' : 'warning'}">`;
        html += `<strong>Status:</strong> ${health.overall_status}</div>`;

        html += '<div class="row">';
        html += '<div class="col-md-6">';
        html += `<h6>🔍 Google: <span class="badge bg-${health.google === 'CONFIGURED' ? 'success' : 'danger'}">${health.google}</span></h6>`;
        html += '</div>';
        html += '<div class="col-md-6">';
        html += `<h6>📘 Facebook: <span class="badge bg-${health.facebook === 'CONFIGURED' ? 'success' : 'danger'}">${health.facebook}</span></h6>`;
        html += '</div>';
        html += '</div>';

        if (health.recommendations) {
            html += '<h6>💡 Recommendations:</h6>';
            html += '<ul>';
            Object.entries(health.recommendations).forEach(([key, value]) => {
                html += `<li>${value}</li>`;
            });
            html += '</ul>';
        }

        html += '</div></div>';
        container.innerHTML = html;
    }

    /**
     * Display endpoints results
     */
    displayEndpoints(endpoints) {
        const container = document.getElementById('oauth2-endpoints-results');
        if (!container) return;

        let html = '<div class="card mb-3">';
        html += '<div class="card-header"><h5>🔗 OAuth2 Endpoints</h5></div>';
        html += '<div class="card-body">';

        html += '<div class="row">';
        html += '<div class="col-md-6">';
        html += '<h6>🔍 Google</h6>';
        html += `<p><strong>Authorization:</strong> <code>${endpoints.google_authorization}</code></p>`;
        html += `<p><strong>Callback:</strong> <code>${endpoints.google_callback}</code></p>`;
        html += '</div>';
        html += '<div class="col-md-6">';
        html += '<h6>📘 Facebook</h6>';
        html += `<p><strong>Authorization:</strong> <code>${endpoints.facebook_authorization}</code></p>`;
        html += `<p><strong>Callback:</strong> <code>${endpoints.facebook_callback}</code></p>`;
        html += '</div>';
        html += '</div>';

        html += '<h6>🧪 Test Endpoints</h6>';
        html += `<p><strong>Config:</strong> <code>${endpoints.test_config}</code></p>`;
        html += `<p><strong>Health:</strong> <code>${endpoints.test_health}</code></p>`;

        html += '</div></div>';
        container.innerHTML = html;
    }

    /**
     * Display user info results
     */
    displayUserInfo(userInfo) {
        const container = document.getElementById('oauth2-userinfo-results');
        if (!container) return;

        let html = '<div class="card mb-3">';
        html += '<div class="card-header"><h5>👤 Current User Info</h5></div>';
        html += '<div class="card-body">';

        if (userInfo.status === 'SUCCESS') {
            html += '<div class="alert alert-success">✅ OAuth2 user info retrieved</div>';
            html += `<p><strong>Provider:</strong> ${userInfo.provider}</p>`;
            
            if (userInfo.database_user) {
                html += '<h6>📊 Database User</h6>';
                html += '<ul class="list-unstyled">';
                html += `<li><strong>ID:</strong> ${userInfo.database_user.id}</li>`;
                html += `<li><strong>Username:</strong> ${userInfo.database_user.username}</li>`;
                html += `<li><strong>Email:</strong> ${userInfo.database_user.email}</li>`;
                html += `<li><strong>Role:</strong> ${userInfo.database_user.role}</li>`;
                html += `<li><strong>Provider:</strong> ${userInfo.database_user.provider}</li>`;
                html += '</ul>';
            }
        } else {
            html += `<div class="alert alert-info">ℹ️ ${userInfo.message}</div>`;
            if (userInfo.authentication_type) {
                html += `<p><strong>Authentication Type:</strong> ${userInfo.authentication_type}</p>`;
            }
        }

        html += '</div></div>';
        container.innerHTML = html;
    }

    /**
     * Generate test report
     */
    generateTestReport(results) {
        const container = document.getElementById('oauth2-test-report');
        if (!container) return;

        let html = '<div class="card">';
        html += '<div class="card-header"><h5>📊 OAuth2 Test Report</h5></div>';
        html += '<div class="card-body">';

        const allTests = Object.values(results).filter(result => result !== null);
        const successCount = allTests.filter(result => result.status === 'SUCCESS').length;
        const totalCount = allTests.length;

        html += `<div class="alert alert-${successCount === totalCount ? 'success' : 'warning'}">`;
        html += `<strong>Test Results:</strong> ${successCount}/${totalCount} tests passed</div>`;

        html += '<h6>📋 Test Summary:</h6>';
        html += '<ul>';
        Object.entries(results).forEach(([testName, result]) => {
            const status = result ? (result.status === 'SUCCESS' ? '✅' : '⚠️') : '❌';
            html += `<li>${status} ${testName}: ${result ? result.status : 'FAILED'}</li>`;
        });
        html += '</ul>';

        html += '</div></div>';
        container.innerHTML = html;
    }

    /**
     * Show error message
     */
    showError(message) {
        console.error('❌ Error:', message);
        // Có thể hiển thị toast notification hoặc alert
        if (typeof alert !== 'undefined') {
            alert('OAuth2 Test Error: ' + message);
        }
    }

    /**
     * Test OAuth2 login flow
     */
    testOAuth2Login(provider) {
        console.log(`🔐 Testing ${provider} OAuth2 login...`);
        const url = `${this.baseUrl}/oauth2/authorization/${provider}`;
        console.log(`Redirecting to: ${url}`);
        
        // Mở popup hoặc redirect
        if (confirm(`Bạn có muốn test đăng nhập ${provider} không?`)) {
            window.open(url, '_blank', 'width=500,height=600');
        }
    }
}

// Export for use in other files
if (typeof module !== 'undefined' && module.exports) {
    module.exports = OAuth2Tester;
} else {
    // Browser environment
    window.OAuth2Tester = OAuth2Tester;
}

// Auto-initialize if DOM is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', () => {
        if (window.oauth2Tester) {
            console.log('🚀 OAuth2Tester initialized');
        }
    });
} else {
    console.log('🚀 OAuth2Tester ready');
}
