import AsyncStorage from '@react-native-async-storage/async-storage';
import { apiService } from './api';

export interface LearningPattern {
  userId: string;
  lessonId: string;
  timeSpent: number;
  accuracy: number;
  attempts: number;
  completedAt: string;
  difficulty: 'easy' | 'medium' | 'hard';
  preferredTime: string; // HH:mm format
  preferredDuration: number; // minutes
}

export interface AdaptiveRecommendation {
  lessonId: string;
  reason: string;
  priority: 'high' | 'medium' | 'low';
  estimatedTime: number;
  difficulty: 'easy' | 'medium' | 'hard';
}

export interface UserLearningProfile {
  userId: string;
  learningStyle: 'visual' | 'auditory' | 'kinesthetic' | 'mixed';
  preferredDifficulty: 'easy' | 'medium' | 'hard';
  optimalSessionLength: number; // minutes
  bestLearningTime: string; // HH:mm format
  weakAreas: string[];
  strongAreas: string[];
  lastUpdated: string;
}

class AdaptiveLearningService {
  private readonly STORAGE_KEYS = {
    LEARNING_PATTERNS: 'learning_patterns',
    USER_PROFILE: 'user_learning_profile',
    RECOMMENDATIONS: 'adaptive_recommendations',
  };

  // Lưu pattern học tập
  async saveLearningPattern(pattern: LearningPattern): Promise<void> {
    try {
      const patterns = await this.getLearningPatterns();
      patterns.push(pattern);
      
      // Giữ lại 100 patterns gần nhất
      if (patterns.length > 100) {
        patterns.splice(0, patterns.length - 100);
      }
      
      await AsyncStorage.setItem(
        this.STORAGE_KEYS.LEARNING_PATTERNS,
        JSON.stringify(patterns)
      );
    } catch (error) {
      console.error('Error saving learning pattern:', error);
    }
  }

  // Lấy patterns học tập
  async getLearningPatterns(): Promise<LearningPattern[]> {
    try {
      const data = await AsyncStorage.getItem(this.STORAGE_KEYS.LEARNING_PATTERNS);
      return data ? JSON.parse(data) : [];
    } catch (error) {
      console.error('Error getting learning patterns:', error);
      return [];
    }
  }

  // Lấy patterns cho user cụ thể
  async getUserLearningPatterns(userId: string): Promise<LearningPattern[]> {
    const patterns = await this.getLearningPatterns();
    return patterns.filter(p => p.userId === userId);
  }

  // Cập nhật user learning profile
  async updateUserProfile(profile: UserLearningProfile): Promise<void> {
    try {
      profile.lastUpdated = new Date().toISOString();
      await AsyncStorage.setItem(
        this.STORAGE_KEYS.USER_PROFILE,
        JSON.stringify(profile)
      );
    } catch (error) {
      console.error('Error updating user profile:', error);
    }
  }

  // Lấy user learning profile
  async getUserProfile(userId: string): Promise<UserLearningProfile | null> {
    try {
      const data = await AsyncStorage.getItem(this.STORAGE_KEYS.USER_PROFILE);
      if (data) {
        const profile = JSON.parse(data);
        return profile.userId === userId ? profile : null;
      }
      return null;
    } catch (error) {
      console.error('Error getting user profile:', error);
      return null;
    }
  }

  // Phân tích learning patterns để tạo profile
  async analyzeLearningPatterns(userId: string): Promise<UserLearningProfile> {
    const patterns = await this.getUserLearningPatterns(userId);
    
    if (patterns.length === 0) {
      // Profile mặc định cho user mới
      return {
        userId,
        learningStyle: 'mixed',
        preferredDifficulty: 'medium',
        optimalSessionLength: 30,
        bestLearningTime: '09:00',
        weakAreas: [],
        strongAreas: [],
        lastUpdated: new Date().toISOString(),
      };
    }

    // Phân tích thời gian học tập
    const timeAnalysis = this.analyzeLearningTime(patterns);
    
    // Phân tích độ khó ưa thích
    const difficultyAnalysis = this.analyzeDifficultyPreference(patterns);
    
    // Phân tích độ dài session tối ưu
    const sessionLengthAnalysis = this.analyzeSessionLength(patterns);
    
    // Phân tích learning style
    const learningStyleAnalysis = this.analyzeLearningStyle(patterns);

    return {
      userId,
      learningStyle: learningStyleAnalysis,
      preferredDifficulty: difficultyAnalysis,
      optimalSessionLength: sessionLengthAnalysis,
      bestLearningTime: timeAnalysis,
      weakAreas: this.identifyWeakAreas(patterns),
      strongAreas: this.identifyStrongAreas(patterns),
      lastUpdated: new Date().toISOString(),
    };
  }

  // Phân tích thời gian học tập tối ưu
  private analyzeLearningTime(patterns: LearningPattern[]): string {
    const timeGroups: { [key: string]: number } = {};
    
    patterns.forEach(pattern => {
      const hour = new Date(pattern.completedAt).getHours();
      const timeKey = `${hour.toString().padStart(2, '0')}:00`;
      timeGroups[timeKey] = (timeGroups[timeKey] || 0) + pattern.accuracy;
    });

    let bestTime = '09:00';
    let maxScore = 0;

    Object.entries(timeGroups).forEach(([time, score]) => {
      if (score > maxScore) {
        maxScore = score;
        bestTime = time;
      }
    });

    return bestTime;
  }

  // Phân tích độ khó ưa thích
  private analyzeDifficultyPreference(patterns: LearningPattern[]): 'easy' | 'medium' | 'hard' {
    const difficultyScores: { [key: string]: { total: number; count: number } } = {
      easy: { total: 0, count: 0 },
      medium: { total: 0, count: 0 },
      hard: { total: 0, count: 0 },
    };

    patterns.forEach(pattern => {
      difficultyScores[pattern.difficulty].total += pattern.accuracy;
      difficultyScores[pattern.difficulty].count += 1;
    });

    let preferredDifficulty: 'easy' | 'medium' | 'hard' = 'medium';
    let maxAvgScore = 0;

    Object.entries(difficultyScores).forEach(([difficulty, scores]) => {
      if (scores.count > 0) {
        const avgScore = scores.total / scores.count;
        if (avgScore > maxAvgScore) {
          maxAvgScore = avgScore;
          preferredDifficulty = difficulty as 'easy' | 'medium' | 'hard';
        }
      }
    });

    return preferredDifficulty;
  }

  // Phân tích độ dài session tối ưu
  private analyzeSessionLength(patterns: LearningPattern[]): number {
    const sessionGroups: { [key: string]: number[] } = {};
    
    patterns.forEach(pattern => {
      const duration = Math.ceil(pattern.timeSpent / 5) * 5; // Làm tròn đến 5 phút
      const durationKey = `${duration}min`;
      
      if (!sessionGroups[durationKey]) {
        sessionGroups[durationKey] = [];
      }
      sessionGroups[durationKey].push(pattern.accuracy);
    });

    let optimalLength = 30;
    let maxAvgAccuracy = 0;

    Object.entries(sessionGroups).forEach(([duration, accuracies]) => {
      const avgAccuracy = accuracies.reduce((sum, acc) => sum + acc, 0) / accuracies.length;
      if (avgAccuracy > maxAvgAccuracy) {
        maxAvgAccuracy = avgAccuracy;
        optimalLength = parseInt(duration.replace('min', ''));
      }
    });

    return optimalLength;
  }

  // Phân tích learning style
  private analyzeLearningStyle(patterns: LearningPattern[]): 'visual' | 'auditory' | 'kinesthetic' | 'mixed' {
    // Đây là logic đơn giản, có thể mở rộng dựa trên loại bài tập
    const visualExercises = patterns.filter(p => p.lessonId.includes('visual'));
    const auditoryExercises = patterns.filter(p => p.lessonId.includes('audio'));
    const kinestheticExercises = patterns.filter(p => p.lessonId.includes('interactive'));

    const scores = {
      visual: visualExercises.reduce((sum, p) => sum + p.accuracy, 0),
      auditory: auditoryExercises.reduce((sum, p) => sum + p.accuracy, 0),
      kinesthetic: kinestheticExercises.reduce((sum, p) => sum + p.accuracy, 0),
    };

    const maxScore = Math.max(...Object.values(scores));
    const dominantStyles = Object.entries(scores)
      .filter(([_, score]) => score === maxScore)
      .map(([style]) => style);

    if (dominantStyles.length === 1) {
      return dominantStyles[0] as 'visual' | 'auditory' | 'kinesthetic';
    } else {
      return 'mixed';
    }
  }

  // Xác định lĩnh vực yếu
  private identifyWeakAreas(patterns: LearningPattern[]): string[] {
    const topicScores: { [key: string]: number[] } = {};
    
    patterns.forEach(pattern => {
      const topic = pattern.lessonId.split('-')[0];
      if (!topicScores[topic]) {
        topicScores[topic] = [];
      }
      topicScores[topic].push(pattern.accuracy);
    });

    const weakAreas: string[] = [];
    Object.entries(topicScores).forEach(([topic, scores]) => {
      const avgScore = scores.reduce((sum, score) => sum + score, 0) / scores.length;
      if (avgScore < 0.7) { // Dưới 70%
        weakAreas.push(topic);
      }
    });

    return weakAreas;
  }

  // Xác định lĩnh vực mạnh
  private identifyStrongAreas(patterns: LearningPattern[]): string[] {
    const topicScores: { [key: string]: number[] } = {};
    
    patterns.forEach(pattern => {
      const topic = pattern.lessonId.split('-')[0];
      if (!topicScores[topic]) {
        topicScores[topic] = [];
      }
      topicScores[topic].push(pattern.accuracy);
    });

    const strongAreas: string[] = [];
    Object.entries(topicScores).forEach(([topic, scores]) => {
      const avgScore = scores.reduce((sum, score) => sum + score, 0) / scores.length;
      if (avgScore > 0.9) { // Trên 90%
        strongAreas.push(topic);
      }
    });

    return strongAreas;
  }

  // Tạo adaptive recommendations
  async generateRecommendations(userId: string): Promise<AdaptiveRecommendation[]> {
    const profile = await this.getUserProfile(userId);
    const patterns = await this.getUserLearningPatterns(userId);
    
    if (!profile || patterns.length === 0) {
      return [];
    }

    const recommendations: AdaptiveRecommendation[] = [];
    
    // Recommendation dựa trên weak areas
    profile.weakAreas.forEach(area => {
      recommendations.push({
        lessonId: `${area}-remedial`,
        reason: `Cải thiện kỹ năng ${area}`,
        priority: 'high',
        estimatedTime: profile.optimalSessionLength,
        difficulty: 'easy',
      });
    });

    // Recommendation dựa trên learning style
    if (profile.learningStyle === 'visual') {
      recommendations.push({
        lessonId: 'visual-learning-enhancement',
        reason: 'Tối ưu hóa cho người học trực quan',
        priority: 'medium',
        estimatedTime: profile.optimalSessionLength,
        difficulty: profile.preferredDifficulty,
      });
    }

    // Recommendation dựa trên thời gian học tập
    const currentHour = new Date().getHours();
    const profileHour = parseInt(profile.bestLearningTime.split(':')[0]);
    
    if (Math.abs(currentHour - profileHour) <= 2) {
      recommendations.push({
        lessonId: 'optimal-time-lesson',
        reason: 'Thời gian học tập tối ưu',
        priority: 'high',
        estimatedTime: profile.optimalSessionLength,
        difficulty: profile.preferredDifficulty,
      });
    }

    return recommendations;
  }

  // Lưu recommendations
  async saveRecommendations(userId: string, recommendations: AdaptiveRecommendation[]): Promise<void> {
    try {
      await AsyncStorage.setItem(
        `${this.STORAGE_KEYS.RECOMMENDATIONS}_${userId}`,
        JSON.stringify(recommendations)
      );
    } catch (error) {
      console.error('Error saving recommendations:', error);
    }
  }

  // Lấy recommendations
  async getRecommendations(userId: string): Promise<AdaptiveRecommendation[]> {
    try {
      const data = await AsyncStorage.getItem(`${this.STORAGE_KEYS.RECOMMENDATIONS}_${userId}`);
      return data ? JSON.parse(data) : [];
    } catch (error) {
      console.error('Error getting recommendations:', error);
      return [];
    }
  }

  // Cập nhật profile dựa trên kết quả học tập mới
  async updateProfileFromResult(
    userId: string,
    lessonId: string,
    accuracy: number,
    timeSpent: number
  ): Promise<void> {
    const pattern: LearningPattern = {
      userId,
      lessonId,
      timeSpent,
      accuracy,
      attempts: 1,
      completedAt: new Date().toISOString(),
      difficulty: 'medium', // Có thể cải thiện để xác định từ lesson
      preferredTime: new Date().toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' }),
      preferredDuration: Math.ceil(timeSpent / 60),
    };

    await this.saveLearningPattern(pattern);
    
    // Cập nhật profile
    const newProfile = await this.analyzeLearningPatterns(userId);
    await this.updateUserProfile(newProfile);
    
    // Tạo recommendations mới
    const recommendations = await this.generateRecommendations(userId);
    await this.saveRecommendations(userId, recommendations);
  }
}

export const adaptiveLearningService = new AdaptiveLearningService();
export default adaptiveLearningService;
