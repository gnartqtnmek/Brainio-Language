import React, { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  ScrollView,
  Alert,
  KeyboardAvoidingView,
  Platform,
  Image,
  Linking,
} from 'react-native';
import { router } from 'expo-router';
import { ThemedText } from '@/components/ThemedText';
import { ThemedView } from '@/components/ThemedView';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { Colors } from '@/constants/Colors';
import { useColorScheme } from '@/hooks/useColorScheme';
import { apiService } from '@/services/api';
import { useAuth } from '@/contexts/AuthContext';

export default function LoginScreen() {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];
  const { login, loginWithOAuth2, oauth2Providers } = useAuth();
  
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  const handleLogin = async () => {
    if (!username.trim() || !password.trim()) {
      Alert.alert('Lỗi', 'Vui lòng nhập đầy đủ thông tin đăng nhập');
      return;
    }

    setIsLoading(true);
    try {
      const success = await login(username, password);
      if (success) {
        router.replace('/(tabs)');
      }
    } catch (error) {
      Alert.alert('Đăng nhập thất bại', 'Tên đăng nhập hoặc mật khẩu không đúng');
    } finally {
      setIsLoading(false);
    }
  };

  const handleGoogleLogin = async () => {
    try {
      if (oauth2Providers?.google) {
        // For mobile, we'll redirect to web OAuth2 flow
        // In a production app, you'd use expo-auth-session
        const oauth2Url = `http://localhost:8080/oauth2/authorization/google`;
        const supported = await Linking.canOpenURL(oauth2Url);
        if (supported) {
          await Linking.openURL(oauth2Url);
        } else {
          Alert.alert('Thông báo', 'Không thể mở trình duyệt để đăng nhập Google');
        }
      } else {
        Alert.alert('Thông báo', 'Đăng nhập Google chưa được cấu hình');
      }
    } catch (error) {
      Alert.alert('Lỗi', 'Không thể đăng nhập bằng Google');
    }
  };

  const handleFacebookLogin = async () => {
    try {
      if (oauth2Providers?.facebook) {
        // For mobile, we'll redirect to web OAuth2 flow
        const oauth2Url = `http://localhost:8080/oauth2/authorization/facebook`;
        const supported = await Linking.canOpenURL(oauth2Url);
        if (supported) {
          await Linking.openURL(oauth2Url);
        } else {
          Alert.alert('Thông báo', 'Không thể mở trình duyệt để đăng nhập Facebook');
        }
      } else {
        Alert.alert('Thông báo', 'Đăng nhập Facebook chưa được cấu hình');
      }
    } catch (error) {
      Alert.alert('Lỗi', 'Không thể đăng nhập bằng Facebook');
    }
  };

  const handleRegister = () => {
    router.push('/auth/register');
  };

  const handleForgotPassword = () => {
    // TODO: Implement forgot password
    Alert.alert('Thông báo', 'Tính năng quên mật khẩu sẽ được cập nhật sớm');
  };

  return (
    <KeyboardAvoidingView
      style={styles.container}
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
    >
      <ScrollView
        contentContainerStyle={styles.scrollContainer}
        showsVerticalScrollIndicator={false}
      >
        {/* Header với mascot */}
        <View style={styles.header}>
          <Image
            source={require('@/assets/images/mascot.png')}
            style={styles.mascot}
            resizeMode="contain"
          />
          <ThemedText type="title" style={styles.title}>
            Brainio
          </ThemedText>
          <ThemedText type="default" style={styles.subtitle}>
            Học ngoại ngữ thông minh
          </ThemedText>
        </View>

        {/* Form đăng nhập */}
        <ThemedView style={[styles.loginCard, { backgroundColor: colors.card }]}>
          <ThemedText type="subtitle" style={styles.formTitle}>
            Đăng nhập
          </ThemedText>

          {/* Username input */}
          <View style={styles.inputContainer}>
            <IconSymbol name="person.fill" size={20} color={colors.text} style={styles.inputIcon} />
            <TextInput
              style={[styles.input, { color: colors.text, borderColor: colors.border }]}
              placeholder="Tên đăng nhập"
              placeholderTextColor={colors.text + '80'}
              value={username}
              onChangeText={setUsername}
              autoCapitalize="none"
              autoCorrect={false}
            />
          </View>

          {/* Password input */}
          <View style={styles.inputContainer}>
            <IconSymbol name="lock.fill" size={20} color={colors.text} style={styles.inputIcon} />
            <TextInput
              style={[styles.input, { color: colors.text, borderColor: colors.border }]}
              placeholder="Mật khẩu"
              placeholderTextColor={colors.text + '80'}
              value={password}
              onChangeText={setPassword}
              secureTextEntry={!showPassword}
              autoCapitalize="none"
            />
            <TouchableOpacity
              style={styles.eyeButton}
              onPress={() => setShowPassword(!showPassword)}
            >
              <IconSymbol
                name={showPassword ? 'eye.slash.fill' : 'eye.fill'}
                size={20}
                color={colors.text + '80'}
              />
            </TouchableOpacity>
          </View>

          {/* Forgot password */}
          <TouchableOpacity style={styles.forgotPassword} onPress={handleForgotPassword}>
            <ThemedText type="default" style={[styles.forgotPasswordText, { color: colors.tint }]}>
              Quên mật khẩu?
            </ThemedText>
          </TouchableOpacity>

          {/* Login button */}
          <TouchableOpacity
            style={[styles.loginButton, { backgroundColor: colors.tint }]}
            onPress={handleLogin}
            disabled={isLoading}
          >
            {isLoading ? (
              <IconSymbol name="arrow.clockwise" size={20} color="white" />
            ) : (
              <IconSymbol name="arrow.right" size={20} color="white" />
            )}
            <ThemedText type="defaultSemiBold" style={styles.loginButtonText}>
              {isLoading ? 'Đang đăng nhập...' : 'Đăng nhập'}
            </ThemedText>
          </TouchableOpacity>

          {/* Divider */}
          <View style={styles.divider}>
            <View style={[styles.dividerLine, { backgroundColor: colors.border }]} />
            <ThemedText type="default" style={[styles.dividerText, { color: colors.text + '80' }]}>
              hoặc
            </ThemedText>
            <View style={[styles.dividerLine, { backgroundColor: colors.border }]} />
          </View>

          {/* OAuth2 buttons */}
          <View style={styles.oauthContainer}>
            {/* Google login */}
            <TouchableOpacity
              style={[
                styles.oauthButton, 
                styles.googleButton,
                !oauth2Providers?.google && styles.oauthButtonDisabled
              ]}
              onPress={handleGoogleLogin}
              disabled={!oauth2Providers?.google}
            >
              <IconSymbol name="globe" size={20} color="#DB4437" />
              <ThemedText type="default" style={styles.oauthButtonText}>
                Google
              </ThemedText>
            </TouchableOpacity>

            {/* Facebook login */}
            <TouchableOpacity
              style={[
                styles.oauthButton, 
                styles.facebookButton,
                !oauth2Providers?.facebook && styles.oauthButtonDisabled
              ]}
              onPress={handleFacebookLogin}
              disabled={!oauth2Providers?.facebook}
            >
              <IconSymbol name="person.2.fill" size={20} color="#4267B2" />
              <ThemedText type="default" style={styles.oauthButtonText}>
                Facebook
              </ThemedText>
            </TouchableOpacity>
          </View>

          {/* OAuth2 status message */}
          {oauth2Providers && (
            <View style={styles.oauthStatusContainer}>
              <ThemedText type="default" style={[styles.oauthStatusText, { color: colors.text + '80' }]}>
                <IconSymbol name="info.circle" size={16} color={colors.text + '80'} />
                {' '}OAuth2 sẽ mở trình duyệt để đăng nhập
              </ThemedText>
            </View>
          )}

          {/* Register link */}
          <View style={styles.registerContainer}>
            <ThemedText type="default" style={[styles.registerText, { color: colors.text + '80' }]}>
              Chưa có tài khoản?{' '}
            </ThemedText>
            <TouchableOpacity onPress={handleRegister}>
              <ThemedText type="default" style={[styles.registerLink, { color: colors.tint }]}>
                Đăng ký ngay
              </ThemedText>
            </TouchableOpacity>
          </View>
        </ThemedView>
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#667EEA',
  },
  scrollContainer: {
    flexGrow: 1,
    justifyContent: 'center',
    padding: 20,
  },
  header: {
    alignItems: 'center',
    marginBottom: 40,
  },
  mascot: {
    width: 80,
    height: 80,
    marginBottom: 16,
  },
  title: {
    fontSize: 32,
    fontWeight: 'bold',
    color: 'white',
    marginBottom: 8,
  },
  subtitle: {
    fontSize: 16,
    color: 'white',
    opacity: 0.9,
  },
  loginCard: {
    borderRadius: 20,
    padding: 24,
    shadowColor: '#000',
    shadowOffset: {
      width: 0,
      height: 4,
    },
    shadowOpacity: 0.1,
    shadowRadius: 12,
    elevation: 8,
  },
  formTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    textAlign: 'center',
    marginBottom: 24,
  },
  inputContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    borderWidth: 1,
    borderRadius: 12,
    paddingHorizontal: 16,
    paddingVertical: 12,
    marginBottom: 16,
    position: 'relative',
  },
  inputIcon: {
    marginRight: 12,
  },
  input: {
    flex: 1,
    fontSize: 16,
    paddingVertical: 4,
  },
  eyeButton: {
    padding: 4,
  },
  forgotPassword: {
    alignSelf: 'flex-end',
    marginBottom: 24,
  },
  forgotPasswordText: {
    fontSize: 14,
    textDecorationLine: 'underline',
  },
  loginButton: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 16,
    borderRadius: 12,
    marginBottom: 24,
    gap: 8,
  },
  loginButtonText: {
    color: 'white',
    fontSize: 16,
    fontWeight: '600',
  },
  divider: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 24,
  },
  dividerLine: {
    flex: 1,
    height: 1,
  },
  dividerText: {
    marginHorizontal: 16,
    fontSize: 14,
  },
  oauthContainer: {
    flexDirection: 'row',
    gap: 12,
    marginBottom: 24,
  },
  oauthButton: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 14,
    borderRadius: 12,
    borderWidth: 1,
    gap: 8,
  },
  googleButton: {
    backgroundColor: 'white',
    borderColor: '#DB4437',
  },
  facebookButton: {
    backgroundColor: 'white',
    borderColor: '#4267B2',
  },
  oauthButtonDisabled: {
    opacity: 0.5,
    borderColor: '#ccc',
  },
  oauthButtonText: {
    fontSize: 14,
    fontWeight: '600',
  },
  oauthStatusContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 24,
  },
  oauthStatusText: {
    fontSize: 14,
  },
  registerContainer: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
  },
  registerText: {
    fontSize: 14,
  },
  registerLink: {
    fontSize: 14,
    fontWeight: '600',
    textDecorationLine: 'underline',
  },
});
