const os = require('os');
const fs = require('fs');
const path = require('path');

function findLocalIP() {
  const interfaces = os.networkInterfaces();
  const addresses = [];
  
  for (const name of Object.keys(interfaces)) {
    for (const interface of interfaces[name]) {
      // Skip internal and non-IPv4 addresses
      if (interface.family === 'IPv4' && !interface.internal) {
        addresses.push(interface.address);
      }
    }
  }
  
  return addresses;
}

function updateAPIConfig(ip) {
  const configPath = path.join(__dirname, '..', 'config', 'api.ts');
  let content = fs.readFileSync(configPath, 'utf8');
  
  // Update BASE_URL
  content = content.replace(
    /BASE_URL:\s*'http:\/\/[^']+'/g,
    `BASE_URL: 'http://${ip}:8080/api'`
  );
  
  // Update development environment
  content = content.replace(
    /development:\s*{[^}]*BASE_URL:\s*'http:\/\/[^']+'/g,
    `development: {\n    BASE_URL: 'http://${ip}:8080/api'`
  );
  
  fs.writeFileSync(configPath, content);
  console.log(`✅ API config updated with IP: ${ip}`);
}

function main() {
  console.log('🔍 Finding local IP address...');
  
  const ips = findLocalIP();
  
  if (ips.length === 0) {
    console.log('❌ No local IP addresses found');
    return;
  }
  
  console.log('📱 Found IP addresses:');
  ips.forEach((ip, index) => {
    console.log(`  ${index + 1}. ${ip}`);
  });
  
  // Use the first non-localhost IP
  const selectedIP = ips.find(ip => ip !== '127.0.0.1') || ips[0];
  
  console.log(`\n🎯 Using IP: ${selectedIP}`);
  updateAPIConfig(selectedIP);
  
  console.log('\n📋 Next steps:');
  console.log('1. Make sure your Spring Boot backend is running on port 8080');
  console.log('2. Run: npm start');
  console.log('3. Use Expo Go app to scan QR code');
}

if (require.main === module) {
  main();
}

module.exports = { findLocalIP, updateAPIConfig };
