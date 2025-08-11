/**
 * Below are the colors that are used in the app. The colors are defined in the light and dark mode.
 * There are many other ways to style your app. For example, [Nativewind](https://www.nativewind.dev/), [Tamagui](https://tamagui.dev/), [unistyles](https://reactnativeunistyles.vercel.app), etc.
 */

// Updated colors to match web interface
const primaryColor = '#06B6D4'; // Web primary color
const secondaryColor = '#3B82F6'; // Web secondary color
const accentColor = '#FF6B35'; // Web accent color
const successColor = '#10B981'; // Web success color
const warningColor = '#FFB800'; // Web warning color
const dangerColor = '#FF4B4B'; // Web danger color

export const Colors = {
  light: {
    text: '#1E293B', // Web dark color
    background: '#F1F5F9', // Web light color
    tint: primaryColor,
    tabIconDefault: '#64748B', // Web gray color
    tabIconSelected: primaryColor,
    primary: primaryColor,
    secondary: secondaryColor,
    accent: accentColor,
    purple: '#764BA2',
    pink: '#F093FB',
    cyan: '#4ECDC4',
    success: successColor,
    warning: warningColor,
    error: dangerColor,
    info: secondaryColor,
    card: '#FFFFFF',
    border: '#E2E8F0',
    shadow: 'rgba(0, 0, 0, 0.1)',
    // Gradient colors matching web
    gradientPrimary: [primaryColor, secondaryColor],
    gradientSecondary: [secondaryColor, primaryColor],
    gradientAccent: [accentColor, warningColor],
    gradientHero: [primaryColor, secondaryColor, '#4F46E5'],
    gradientModern: [primaryColor, secondaryColor, '#4F46E5', accentColor, warningColor],
  },
  dark: {
    text: '#F1F5F9', // Web light color
    background: '#0F172A', // Web dark color
    tint: primaryColor,
    tabIconDefault: '#64748B', // Web gray color
    tabIconSelected: primaryColor,
    primary: primaryColor,
    secondary: secondaryColor,
    accent: accentColor,
    purple: '#764BA2',
    pink: '#F093FB',
    cyan: '#4ECDC4',
    success: successColor,
    warning: warningColor,
    error: dangerColor,
    info: secondaryColor,
    card: '#1E293B', // Web dark color
    border: '#334155',
    shadow: 'rgba(0, 0, 0, 0.3)',
    // Gradient colors matching web
    gradientPrimary: [primaryColor, secondaryColor],
    gradientSecondary: [secondaryColor, primaryColor],
    gradientAccent: [accentColor, warningColor],
    gradientHero: [primaryColor, secondaryColor, '#4F46E5'],
    gradientModern: [primaryColor, secondaryColor, '#4F46E5', accentColor, warningColor],
  },
};
