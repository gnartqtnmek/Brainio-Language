import { ThemedText } from '@/components/ThemedText';
import { ThemedView } from '@/components/ThemedView';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { Colors } from '@/constants/Colors';
import { useAuth } from '@/contexts/AuthContext';
import { useColorScheme } from '@/hooks/useColorScheme';
import { router } from 'expo-router';
import React, { useState } from 'react';
import { Alert, ScrollView, StyleSheet, TextInput, TouchableOpacity, View, Image, LinearGradient } from 'react-native';

export default function LoginScreen() {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];
  const { login, register, isLoading } = useAuth();
  
  const [isLoginMode, setIsLoginMode] = useState(true);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [username, setUsername] = useState('');

  const handleSubmit = async () => {
    if (!email || !password) {
      Alert.alert('Lỗi', 'Vui lòng nhập đầy đủ thông tin');
      return;
    }

    if (!isLoginMode && !username) {
      Alert.alert('Lỗi', 'Vui lòng nhập tên người dùng');
      return;
    }

    try {
      let success = false;
      
      if (isLoginMode) {
        success = await login(email, password);
      } else {
        success = await register(username, email, password);
      }

      if (success) {
        router.replace('/(tabs)');
      } else {
        Alert.alert('Lỗi', isLoginMode ? 'Đăng nhập thất bại' : 'Đăng ký thất bại');
      }
    } catch (error) {
      Alert.alert('Lỗi', 'Đã xảy ra lỗi, vui lòng thử lại');
    }
  };

  return (
    <View style={[styles.container, { backgroundColor: colors.background }]}>
      {/* Background gradient */}
      <View style={styles.backgroundGradient}>
        <View style={styles.gradientOverlay} />
      </View>
      
      <ScrollView style={styles.scrollContainer} contentContainerStyle={styles.scrollContent}>
        <ThemedView style={styles.header}>
          {/* Mascot */}
          <View style={styles.mascotContainer}>
            <Image 
              source={require('@/assets/images/mascot.png')} 
              style={styles.mascot}
              resizeMode="contain"
            />
          </View>
          
          <ThemedText type="title" style={[styles.title, { color: colors.text }]}>
            Brainio
          </ThemedText>
          <ThemedText type="default" style={[styles.subtitle, { color: colors.tabIconDefault }]}>
            Học ngoại ngữ thông minh
          </ThemedText>
        </ThemedView>

        <ThemedView style={[styles.formContainer, { backgroundColor: colors.card }]}>
          <ThemedText type="subtitle" style={[styles.formTitle, { color: colors.text }]}>
            {isLoginMode ? 'Đăng nhập' : 'Đăng ký'}
          </ThemedText>

          {!isLoginMode && (
            <View style={styles.inputContainer}>
              <ThemedText type="default" style={[styles.label, { color: colors.text }]}>
                Tên người dùng
              </ThemedText>
              <TextInput
                style={[styles.input, { 
                  borderColor: colors.border,
                  backgroundColor: colors.background,
                  color: colors.text
                }]}
                value={username}
                onChangeText={setUsername}
                placeholder="Nhập tên người dùng"
                placeholderTextColor={colors.tabIconDefault}
              />
            </View>
          )}

          <View style={styles.inputContainer}>
            <ThemedText type="default" style={[styles.label, { color: colors.text }]}>
              Email
            </ThemedText>
            <TextInput
              style={[styles.input, { 
                borderColor: colors.border,
                backgroundColor: colors.background,
                color: colors.text
              }]}
              value={email}
              onChangeText={setEmail}
              placeholder="Nhập email"
              placeholderTextColor={colors.tabIconDefault}
              keyboardType="email-address"
              autoCapitalize="none"
            />
          </View>

          <View style={styles.inputContainer}>
            <ThemedText type="default" style={[styles.label, { color: colors.text }]}>
              Mật khẩu
            </ThemedText>
            <TextInput
              style={[styles.input, { 
                borderColor: colors.border,
                backgroundColor: colors.background,
                color: colors.text
              }]}
              value={password}
              onChangeText={setPassword}
              placeholder="Nhập mật khẩu"
              placeholderTextColor={colors.tabIconDefault}
              secureTextEntry
            />
          </View>

          <TouchableOpacity
            style={[
              styles.submitButton, 
              { backgroundColor: colors.primary },
              isLoading && styles.disabledButton
            ]}
            onPress={handleSubmit}
            disabled={isLoading}
          >
            <ThemedText type="defaultSemiBold" style={styles.submitButtonText}>
              {isLoading ? 'Đang xử lý...' : (isLoginMode ? 'Đăng nhập' : 'Đăng ký')}
            </ThemedText>
          </TouchableOpacity>

          <TouchableOpacity
            style={styles.switchModeButton}
            onPress={() => setIsLoginMode(!isLoginMode)}
          >
            <ThemedText type="default" style={[styles.switchModeText, { color: colors.primary }]}>
              {isLoginMode ? 'Chưa có tài khoản? Đăng ký ngay' : 'Đã có tài khoản? Đăng nhập'}
            </ThemedText>
          </TouchableOpacity>
        </ThemedView>

        <ThemedView style={styles.footer}>
          <ThemedText type="default" style={[styles.footerText, { color: colors.tabIconDefault }]}>
            Bằng cách tiếp tục, bạn đồng ý với Điều khoản sử dụng và Chính sách bảo mật
          </ThemedText>
        </ThemedView>
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
  },
  backgroundGradient: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: '#667EEA',
  },
  gradientOverlay: {
    flex: 1,
    backgroundColor: 'rgba(102, 126, 234, 0.8)',
  },
  scrollContainer: {
    flex: 1,
  },
  scrollContent: {
    padding: 16,
    minHeight: '100%',
  },
  header: {
    alignItems: 'center',
    marginTop: 60,
    marginBottom: 40,
  },
  mascotContainer: {
    width: 120,
    height: 120,
    marginBottom: 20,
    borderRadius: 60,
    backgroundColor: 'rgba(255, 255, 255, 0.1)',
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 8,
    elevation: 8,
  },
  mascot: {
    width: 100,
    height: 100,
  },
  title: {
    marginTop: 16,
    marginBottom: 8,
    fontSize: 32,
    fontWeight: 'bold',
  },
  subtitle: {
    textAlign: 'center',
    fontSize: 16,
  },
  formContainer: {
    gap: 20,
    padding: 24,
    borderRadius: 24,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 10 },
    shadowOpacity: 0.15,
    shadowRadius: 20,
    elevation: 10,
  },
  formTitle: {
    textAlign: 'center',
    marginBottom: 20,
    fontSize: 20,
    fontWeight: '600',
  },
  inputContainer: {
    gap: 8,
  },
  label: {
    fontWeight: '600',
    fontSize: 16,
  },
  input: {
    borderWidth: 2,
    borderRadius: 12,
    padding: 16,
    fontSize: 16,
    borderColor: '#E0E0E0',
  },
  submitButton: {
    padding: 16,
    borderRadius: 12,
    alignItems: 'center',
    marginTop: 20,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.2,
    shadowRadius: 8,
    elevation: 6,
  },
  disabledButton: {
    backgroundColor: '#E0E0E0',
  },
  submitButtonText: {
    color: 'white',
    fontSize: 16,
    fontWeight: '600',
  },
  switchModeButton: {
    alignItems: 'center',
    padding: 16,
  },
  switchModeText: {
    fontSize: 16,
    fontWeight: '500',
  },
  footer: {
    marginTop: 40,
    paddingHorizontal: 20,
  },
  footerText: {
    textAlign: 'center',
    fontSize: 12,
    lineHeight: 16,
  },
}); 