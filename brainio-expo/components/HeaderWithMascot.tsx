import React from 'react';
import { View, StyleSheet, TouchableOpacity } from 'react-native';
import { ThemedText } from '@/components/ThemedText';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { Colors } from '@/constants/Colors';
import { useColorScheme } from '@/hooks/useColorScheme';
import Mascot from '@/components/Mascot';

interface HeaderWithMascotProps {
  title: string;
  subtitle?: string;
  showMascot?: boolean;
  mascotSize?: number;
  onBackPress?: () => void;
  rightAction?: {
    icon: string;
    onPress: () => void;
  };
  style?: any;
}

export default function HeaderWithMascot({
  title,
  subtitle,
  showMascot = true,
  mascotSize = 80,
  onBackPress,
  rightAction,
  style,
}: HeaderWithMascotProps) {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];

  return (
    <View style={[styles.container, style]}>
      {/* Top bar with back button and right action */}
      <View style={styles.topBar}>
        {onBackPress && (
          <TouchableOpacity style={styles.backButton} onPress={onBackPress}>
            <IconSymbol name="chevron.left" size={24} color={colors.text} />
          </TouchableOpacity>
        )}
        
        <View style={styles.topBarCenter} />
        
        {rightAction && (
          <TouchableOpacity style={styles.rightButton} onPress={rightAction.onPress}>
            <IconSymbol name={rightAction.icon} size={24} color={colors.text} />
          </TouchableOpacity>
        )}
      </View>

      {/* Main header content */}
      <View style={styles.headerContent}>
        <View style={styles.textSection}>
          <ThemedText type="title" style={styles.title}>
            {title}
          </ThemedText>
          {subtitle && (
            <ThemedText type="default" style={styles.subtitle}>
              {subtitle}
            </ThemedText>
          )}
        </View>
        
        {showMascot && (
          <View style={styles.mascotSection}>
            <Mascot size={mascotSize} animated={true} />
          </View>
        )}
      </View>

      {/* Decorative elements */}
      <View style={styles.decorativeElements}>
        <View style={[styles.decorativeCircle, { backgroundColor: colors.primary + '20' }]} />
        <View style={[styles.decorativeCircle, { backgroundColor: colors.secondary + '20' }]} />
        <View style={[styles.decorativeCircle, { backgroundColor: colors.accent + '20' }]} />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    paddingHorizontal: 20,
    paddingTop: 20,
    paddingBottom: 16,
    backgroundColor: 'transparent',
  },
  topBar: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginBottom: 16,
  },
  backButton: {
    width: 40,
    height: 40,
    borderRadius: 20,
    backgroundColor: 'rgba(255, 255, 255, 0.9)',
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  topBarCenter: {
    flex: 1,
  },
  rightButton: {
    width: 40,
    height: 40,
    borderRadius: 20,
    backgroundColor: 'rgba(255, 255, 255, 0.9)',
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  headerContent: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  textSection: {
    flex: 1,
    gap: 8,
  },
  title: {
    color: '#2D3748',
    fontSize: 28,
    fontWeight: 'bold',
  },
  subtitle: {
    color: '#718096',
    fontSize: 16,
    lineHeight: 22,
  },
  mascotSection: {
    alignItems: 'center',
    justifyContent: 'center',
  },
  decorativeElements: {
    position: 'absolute',
    top: 0,
    right: 0,
    zIndex: -1,
  },
  decorativeCircle: {
    position: 'absolute',
    width: 60,
    height: 60,
    borderRadius: 30,
    opacity: 0.3,
  },
});
