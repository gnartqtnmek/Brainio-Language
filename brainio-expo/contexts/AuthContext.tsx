import { ApiResponse, apiService, User } from '@/services/api';
import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { createContext, ReactNode, useContext, useEffect, useState } from 'react';

interface AuthContextType {
  user: User | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  login: (username: string, password: string) => Promise<boolean>;
  loginWithOAuth2: (provider: string) => Promise<boolean>;
  register: (username: string, email: string, password: string) => Promise<boolean>;
  logout: () => Promise<void>;
  updateUser: (data: Partial<User>) => Promise<boolean>;
  oauth2Providers: Record<string, string> | null;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

interface AuthProviderProps {
  children: ReactNode;
}

export function AuthProvider({ children }: AuthProviderProps) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [oauth2Providers, setOauth2Providers] = useState<Record<string, string> | null>(null);

  // Check if user is already logged in on app start
  useEffect(() => {
    checkAuthStatus();
    loadOAuth2Providers();
  }, []);

  const loadOAuth2Providers = async () => {
    try {
      const response = await apiService.getOAuth2Providers();
      if (response.success && response.data) {
        setOauth2Providers(response.data.providers);
      }
    } catch (error) {
      console.error('Failed to load OAuth2 providers:', error);
    }
  };

  const checkAuthStatus = async () => {
    try {
      const token = await AsyncStorage.getItem('authToken');
      if (token) {
        apiService.setToken(token);
        const response = await apiService.getUserProfile();
        if (response.success && response.data) {
          setUser(response.data);
        } else {
          // Token is invalid, clear it
          await AsyncStorage.removeItem('authToken');
          apiService.clearToken();
        }
      }
    } catch (error) {
      console.error('Auth check failed:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const login = async (username: string, password: string): Promise<boolean> => {
    try {
      setIsLoading(true);
      const response: ApiResponse<{ token: string; user: User }> = await apiService.login(username, password);
      
      if (response.success && response.data) {
        const { token, user } = response.data;
        
        // Save token to storage
        await AsyncStorage.setItem('authToken', token);
        
        // Set token in API service
        apiService.setToken(token);
        
        // Update user state
        setUser(user);
        
        return true;
      } else {
        console.error('Login failed:', response.error);
        return false;
      }
    } catch (error) {
      console.error('Login error:', error);
      return false;
    } finally {
      setIsLoading(false);
    }
  };

  const loginWithOAuth2 = async (provider: string): Promise<boolean> => {
    try {
      // For mobile, we'll need to handle OAuth2 differently
      // This is a placeholder for now - in a real implementation,
      // you'd use expo-auth-session or similar library
      console.log(`OAuth2 login with ${provider} not yet implemented for mobile`);
      return false;
    } catch (error) {
      console.error('OAuth2 login error:', error);
      return false;
    }
  };

  const register = async (username: string, email: string, password: string): Promise<boolean> => {
    try {
      setIsLoading(true);
      const response: ApiResponse<{ token: string; user: User }> = await apiService.register(username, email, password);
      
      if (response.success && response.data) {
        const { token, user } = response.data;
        
        // Save token to storage
        await AsyncStorage.setItem('authToken', token);
        
        // Set token in API service
        apiService.setToken(token);
        
        // Update user state
        setUser(user);
        
        return true;
      } else {
        console.error('Registration failed:', response.error);
        return false;
      }
    } catch (error) {
      console.error('Registration error:', error);
      return false;
    } finally {
      setIsLoading(false);
    }
  };

  const logout = async (): Promise<void> => {
    try {
      // Call logout API
      await apiService.logout();
    } catch (error) {
      console.error('Logout API error:', error);
    } finally {
      // Clear local data regardless of API call success
      await AsyncStorage.removeItem('authToken');
      apiService.clearToken();
      setUser(null);
    }
  };

  const updateUser = async (data: Partial<User>): Promise<boolean> => {
    try {
      const response = await apiService.updateUserProfile(data);
      if (response.success && response.data) {
        setUser(response.data);
        return true;
      }
      return false;
    } catch (error) {
      console.error('Update user error:', error);
      return false;
    }
  };

  const value: AuthContextType = {
    user,
    isLoading,
    isAuthenticated: !!user,
    login,
    loginWithOAuth2,
    register,
    logout,
    updateUser,
    oauth2Providers,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
} 