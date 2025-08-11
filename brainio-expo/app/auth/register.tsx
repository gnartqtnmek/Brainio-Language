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

export default function RegisterScreen() {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];
  const { register, oauth2Providers } = useAuth();
  
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);

  const handleRegister = async () => {
    if (!username.trim() || !email.trim() || !password.trim() || !confirmPassword.trim()) {
      Alert.alert('Lỗi', 'Vui lòng nhập đầy đủ thông tin đăng ký');
      return;
    }

    if (password !== confirmPassword) {
      Alert.alert('Lỗi', 'Mật khẩu xác nhận không khớp');
      return;
    }

    if (password.length < 6) {
      Alert.alert('Lỗi', 'Mật khẩu phải có ít nhất 6 ký tự');
      return;
    }

    setIsLoading(true);
    try {
      const success = await register(username, email, password);
      if (success) {
        Alert.alert(
          'Đăng ký thành công!', 
          'Vui lòng kiểm tra email và click vào link xác nhận để hoàn tất quá trình đăng ký.',
          [
            {
              text: 'OK',
              onPress: () => router.replace('/auth/login')
            }
          ]
        );
      }
    } catch (error) {
      Alert.alert('Đăng ký thất bại', 'Có lỗi xảy ra trong quá trình đăng ký');
    } finally {
      setIsLoading(false);
    }
  };

  const handleGoogleSignup = async () => {
    try {
      if (oauth2Providers?.google) {
        const oauth2Url = `http://localhost:8080/oauth2/authorization/google`;
        const supported = await Linking.canOpenURL(oauth2Url);
        if (supported) {
          await Linking.openURL(oauth2Url);
        } else {
          Alert.alert('Thông báo', 'Không thể mở trình duyệt để đăng ký Google');
        }
      } else {
        Alert.alert('Thông báo', 'Đăng ký Google chưa được cấu hình');
      }
    } catch (error) {
      Alert.alert('Lỗi', 'Không thể đăng ký bằng Google');
    }
  };

  const handleFacebookSignup = async () => {
    try {
      if (oauth2Providers?.facebook) {
        const oauth2Url = `http://localhost:8080/oauth2/authorization/facebook`;
        const supported = await Linking.canOpenURL(oauth2Url);
        if (supported) {
          await Linking.openURL(oauth2Url);
        } else {
          Alert.alert('Thông báo', 'Không thể mở trình duyệt để đăng ký Facebook');
        }
      } else {
        Alert.alert('Thông báo', 'Đăng ký Facebook chưa được cấu hình');
      }
    } catch (error) {
      Alert.alert('Lỗi', 'Không thể đăng ký bằng Facebook');
    }
  };

  const handleLogin = () => {
    router.replace('/auth/login');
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
            Tạo tài khoản mới
          </ThemedText>
        </View>

        {/* Form đăng ký */}
        <ThemedView style={[styles.registerCard, { backgroundColor: colors.card }]}>
          <ThemedText type="subtitle" style={styles.formTitle}>
            Đăng ký tài khoản
          </ThemedText>

          {/* First Name & Last Name */}
          <View style={styles.nameContainer}>
            <View style={[styles.inputContainer, styles.halfInput]}>
              <IconSymbol name="person.fill" size={20} color={colors.text} style={styles.inputIcon} />
              <TextInput
                style={[styles.input, { color: colors.text, borderColor: colors.border }]}
                placeholder="Họ"
                placeholderTextColor={colors.text + '80'}
                value={firstName}
                onChangeText={setFirstName}
                autoCapitalize="words"
              />
            </View>
            <View style={[styles.inputContainer, styles.halfInput]}>
              <IconSymbol name="person.fill" size={20} color={colors.text} style={styles.inputIcon} />
              <TextInput
                style={[styles.input, { color: colors.text, borderColor: colors.border }]}
                placeholder="Tên"
                placeholderTextColor={colors.text + '80'}
                value={lastName}
                onChangeText={setLastName}
                autoCapitalize="words"
              />
            </View>
          </View>

          {/* Username input */}
          <View style={styles.inputContainer}>
            <IconSymbol name="person.circle.fill" size={20} color={colors.text} style={styles.inputIcon} />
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

          {/* Email input */}
          <View style={styles.inputContainer}>
            <IconSymbol name="envelope.fill" size={20} color={colors.text} style={styles.inputIcon} />
            <TextInput
              style={[styles.input, { color: colors.text, borderColor: colors.border }]}
              placeholder="Email"
              placeholderTextColor={colors.text + '80'}
              value={email}
              onChangeText={setEmail}
              autoCapitalize="none"
              autoCorrect={false}
              keyboardType="email-address"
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

          {/* Confirm Password input */}
          <View style={styles.inputContainer}>
            <IconSymbol name="lock.shield.fill" size={20} color={colors.text} style={styles.inputIcon} />
            <TextInput
              style={[styles.input, { color: colors.text, borderColor: colors.border }]}
              placeholder="Xác nhận mật khẩu"
              placeholderTextColor={colors.text + '80'}
              value={confirmPassword}
              onChangeText={setConfirmPassword}
              secureTextEntry={!showConfirmPassword}
              autoCapitalize="none"
            />
            <TouchableOpacity
              style={styles.eyeButton}
              onPress={() => setShowConfirmPassword(!showConfirmPassword)}
            >
              <IconSymbol
                name={showConfirmPassword ? 'eye.slash.fill' : 'eye.fill'}
                size={20}
                color={colors.text + '80'}
              />
            </TouchableOpacity>
          </View>

          {/* Register button */}
          <TouchableOpacity
            style={[styles.registerButton, { backgroundColor: colors.tint }]}
            onPress={handleRegister}
            disabled={isLoading}
          >
            {isLoading ? (
              <IconSymbol name="arrow.clockwise" size={20} color="white" />
            ) : (
              <IconSymbol name="person.badge.plus" size={20} color="white" />
            )}
            <ThemedText type="defaultSemiBold" style={styles.registerButtonText}>
              {isLoading ? 'Đang đăng ký...' : 'Đăng ký'}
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
            {/* Google signup */}
            <TouchableOpacity
              style={[
                styles.oauthButton, 
                styles.googleButton,
                !oauth2Providers?.google && styles.oauthButtonDisabled
              ]}
              onPress={handleGoogleSignup}
              disabled={!oauth2Providers?.google}
            >
              <IconSymbol name="globe" size={20} color="#DB4437" />
              <ThemedText type="default" style={styles.oauthButtonText}>
                Google
              </ThemedText>
            </TouchableOpacity>

            {/* Facebook signup */}
            <TouchableOpacity
              style={[
                styles.oauthButton, 
                styles.facebookButton,
                !oauth2Providers?.facebook && styles.oauthButtonDisabled
              ]}
              onPress={handleFacebookSignup}
              disabled={!oauth2Providers?.facebook}
            >
              <IconSymbol name="person.2.fill" size={20} color="#4267B2" />
              <ThemedText type="default" style={styles.oauthButtonText}>
                Facebook
              </ThemedText>
            </TouchableOpacity>
          </View>

          {/* OAuth2 info message */}
          {oauth2Providers && (
            <View style={styles.oauthInfoContainer}>
              <ThemedText type="default" style={[styles.oauthInfoText, { color: colors.text + '80' }]}>
                <IconSymbol name="info.circle" size={16} color={colors.text + '80'} />
                {' '}OAuth2 sẽ tự động tạo tài khoản mới nếu email chưa tồn tại
              </ThemedText>
            </View>
          )}

          {/* Login link */}
          <View style={styles.loginContainer}>
            <ThemedText type="default" style={[styles.loginText, { color: colors.text + '80' }]}>
              Đã có tài khoản?{' '}
            </ThemedText>
            <TouchableOpacity onPress={handleLogin}>
              <ThemedText type="default" style={[styles.loginLink, { color: colors.tint }]}>
                Đăng nhập ngay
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
  registerCard: {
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
  nameContainer: {
    flexDirection: 'row',
    gap: 12,
    marginBottom: 16,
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
  halfInput: {
    flex: 1,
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
  registerButton: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 16,
    borderRadius: 12,
    marginBottom: 24,
    gap: 8,
  },
  registerButtonText: {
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
  oauthInfoContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 24,
  },
  oauthInfoText: {
    fontSize: 14,
    textAlign: 'center',
  },
  loginContainer: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
  },
  loginText: {
    fontSize: 14,
  },
  loginLink: {
    fontSize: 14,
    fontWeight: '600',
    textDecorationLine: 'underline',
  },
});
