import React, { useEffect, useRef } from 'react';
import { View, StyleSheet, Animated, Dimensions } from 'react-native';
import { Image } from 'expo-image';
import { Colors } from '@/constants/Colors';
import { useColorScheme } from '@/hooks/useColorScheme';

interface MascotProps {
  size?: number;
  animated?: boolean;
  style?: any;
}

const { width: screenWidth } = Dimensions.get('window');

export default function Mascot({ size = 120, animated = true, style }: MascotProps) {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];
  
  const bounceAnim = useRef(new Animated.Value(0)).current;
  const rotateAnim = useRef(new Animated.Value(0)).current;
  const scaleAnim = useRef(new Animated.Value(1)).current;

  useEffect(() => {
    if (animated) {
      // Bounce animation
      const bounceSequence = Animated.sequence([
        Animated.timing(bounceAnim, {
          toValue: 1,
          duration: 1000,
          useNativeDriver: true,
        }),
        Animated.timing(bounceAnim, {
          toValue: 0,
          duration: 1000,
          useNativeDriver: true,
        }),
      ]);

      // Rotate animation
      const rotateSequence = Animated.sequence([
        Animated.timing(rotateAnim, {
          toValue: 1,
          duration: 2000,
          useNativeDriver: true,
        }),
        Animated.timing(rotateAnim, {
          toValue: 0,
          duration: 2000,
          useNativeDriver: true,
        }),
      ]);

      // Scale animation
      const scaleSequence = Animated.sequence([
        Animated.timing(scaleAnim, {
          toValue: 1.1,
          duration: 1500,
          useNativeDriver: true,
        }),
        Animated.timing(scaleAnim, {
          toValue: 1,
          duration: 1500,
          useNativeDriver: true,
        }),
      ]);

      // Run animations in parallel
      Animated.parallel([
        Animated.loop(bounceSequence),
        Animated.loop(rotateSequence),
        Animated.loop(scaleSequence),
      ]).start();
    }
  }, [animated]);

  const bounceInterpolate = bounceAnim.interpolate({
    inputRange: [0, 1],
    outputRange: [0, -10],
  });

  const rotateInterpolate = rotateAnim.interpolate({
    inputRange: [0, 1],
    outputRange: ['0deg', '5deg'],
  });

  return (
    <Animated.View
      style={[
        styles.container,
        {
          transform: [
            { translateY: bounceInterpolate },
            { rotate: rotateInterpolate },
            { scale: scaleAnim },
          ],
        },
        style,
      ]}
    >
      <View style={[styles.mascotContainer, { width: size, height: size }]}>
        <Image
          source={require('@/assets/images/mascot.png')}
          style={[styles.mascotImage, { width: size, height: size }]}
          contentFit="contain"
        />
        
        {/* Glow effect */}
        <View
          style={[
            styles.glow,
            {
              width: size * 1.2,
              height: size * 1.2,
              backgroundColor: colors.primary + '20',
            },
          ]}
        />
        
        {/* Floating particles */}
        {[...Array(6)].map((_, index) => (
          <Animated.View
            key={index}
            style={[
              styles.particle,
              {
                backgroundColor: colors.secondary,
                left: (index * 20) % (size * 0.8),
                top: (index * 15) % (size * 0.8),
                opacity: scaleAnim.interpolate({
                  inputRange: [1, 1.1],
                  outputRange: [0.3, 0.8],
                }),
              },
            ]}
          />
        ))}
      </View>
    </Animated.View>
  );
}

const styles = StyleSheet.create({
  container: {
    alignItems: 'center',
    justifyContent: 'center',
  },
  mascotContainer: {
    position: 'relative',
    alignItems: 'center',
    justifyContent: 'center',
  },
  mascotImage: {
    zIndex: 2,
  },
  glow: {
    position: 'absolute',
    borderRadius: 999,
    zIndex: 1,
  },
  particle: {
    position: 'absolute',
    width: 4,
    height: 4,
    borderRadius: 2,
    zIndex: 0,
  },
});
