import { getApiConfig } from '@/config/api';

// Cấu hình API
const config = getApiConfig();
const API_BASE_URL = config.BASE_URL;

// Log API configuration for debugging
console.log('API Configuration:', {
  BASE_URL: API_BASE_URL,
  ENV: process.env.NODE_ENV || 'development'
});

// Các endpoint - Cập nhật để sử dụng API mới
export const API_ENDPOINTS = {
  // Authentication - Sử dụng MobileAuthController
  LOGIN: '/auth/login',
  REGISTER: '/auth/register',
  LOGOUT: '/auth/logout',
  UPDATE_PROFILE: '/auth/profile',
  
  // User & Profile - Sử dụng MobileApiController
  USER_PROFILE: '/mobile/profile',
  
  // Courses - Sử dụng MobileApiController
  COURSES: '/mobile/courses',
  COURSE_DETAIL: (id: string) => `/mobile/courses/${id}`,
  
  // Lessons - Sử dụng MobileApiController
  LESSONS: '/lessons',
  LESSON_DETAIL: (id: string) => `/mobile/lessons/${id}`,
  LESSON_PROGRESS: (id: string) => `/mobile/progress/lesson/${id}`,
  
  // Exercises
  EXERCISES: '/exercises',
  EXERCISE_DETAIL: (id: string) => `/exercises/${id}`,
  SUBMIT_ANSWER: (id: string) => `/exercises/${id}/submit`,
  SUBMIT_SPEECH: (id: string) => `/exercises/${id}/submit-speech`,
  
  // Progress & Statistics - Sử dụng MobileApiController
  USER_PROGRESS: '/progress',
  USER_STATISTICS: '/mobile/stats',
  DAILY_STREAK: '/user/streak',
  
  // Achievements
  ACHIEVEMENTS: '/achievements',
  USER_ACHIEVEMENTS: '/user/achievements',
  
  // Daily Challenges
  DAILY_CHALLENGES: '/daily-challenges',
  USER_DAILY_CHALLENGES: '/user/daily-challenges',
  START_CHALLENGE: (id: string) => `/daily-challenges/${id}/start`,
  
  // Stories
  STORIES: '/stories',
  STORY_DETAIL: (id: string) => `/stories/${id}`,
  USER_STORIES: '/user/stories',
  START_STORY: (id: string) => `/stories/${id}/start`,
  UPDATE_STORY_PROGRESS: (id: string) => `/stories/${id}/progress`,
  COMPLETE_STORY: (id: string) => `/stories/${id}/complete`,
  
  // Leaderboard
  LEADERBOARD: '/leaderboard',
  
  // Search
  SEARCH: '/search',
  
  // Audio
  AUDIO_DETAILS: (id: string) => `/audio/${id}`,
  
  // Practice
  PRACTICE_SESSIONS: '/practice/sessions',
  PRACTICE_RESULTS: '/practice/results',
};

// Types
export interface ApiResponse<T = any> {
  success: boolean;
  data?: T;
  message?: string;
  error?: string;
}

export interface User {
  id: string;
  username: string;
  email: string;
  firstName?: string;
  lastName?: string;
  avatar?: string;
  level: string;
  xp: number;
  streak: number;
  totalLessons: number;
  accuracy: number;
  totalXP: number;
  longestStreak: number;
  joinDate: string;
  provider?: string; // OAuth2 provider
  providerId?: string; // OAuth2 provider user ID
}

export interface Course {
  id: string;
  title: string;
  description: string;
  language: string;
  difficulty: 'beginner' | 'intermediate' | 'advanced';
  totalLessons: number;
  completedLessons: number;
  progress: number;
  xpReward: number;
  imageUrl?: string;
}

export interface Lesson {
  id: string;
  title: string;
  description: string;
  topic: string;
  difficulty: 'beginner' | 'intermediate' | 'advanced';
  xpReward: number;
  progress: number;
  isCompleted: boolean;
  exercises: Exercise[];
  courseId: string;
  orderIndex: number;
  estimatedTime: number;
}

export interface Exercise {
  id: string;
  type: 'translate' | 'multiple_choice' | 'fill_blank' | 'matching' | 'speech';
  question: string;
  content: string;
  options?: string[];
  correctAnswer: string;
  explanation: string;
  audioUrl?: string;
  imageUrl?: string;
  xpReward: number;
}

export interface Progress {
  lessonId: string;
  completed: boolean;
  score: number;
  totalQuestions: number;
  timeSpent: number;
  completedAt: string;
}

export interface Achievement {
  id: string;
  title: string;
  description: string;
  icon: string;
  color: string;
  unlocked: boolean;
  unlockedAt?: string;
  xpReward: number;
  category: string;
}

export interface DailyChallenge {
  id: string;
  title: string;
  description: string;
  type: string;
  xpReward: number;
  isCompleted: boolean;
  completedAt?: string;
  difficulty: string;
}

export interface Story {
  id: string;
  title: string;
  content: string;
  language: string;
  difficulty: 'beginner' | 'intermediate' | 'advanced';
  type: string;
  xpReward: number;
  progress: number;
  isCompleted: boolean;
  audioUrl?: string;
  imageUrl?: string;
}

export interface LeaderboardEntry {
  rank: number;
  username: string;
  xp: number;
  level: string;
  streak: number;
  avatar?: string;
}

// API Service Class
class ApiService {
  private baseURL: string;
  private token: string | null = null;

  constructor(baseURL: string) {
    this.baseURL = baseURL;
  }

  // Set authentication token
  setToken(token: string) {
    this.token = token;
  }

  // Clear token
  clearToken() {
    this.token = null;
  }

  // Get headers for requests
  private getHeaders(): HeadersInit {
    const headers: HeadersInit = {
      'Content-Type': 'application/json',
    };

    if (this.token) {
      headers['Authorization'] = `Bearer ${this.token}`;
    }

    return headers;
  }

  // Generic request method
  private async request<T>(
    endpoint: string,
    options: RequestInit = {}
  ): Promise<ApiResponse<T>> {
    try {
      const url = `${this.baseURL}${endpoint}`;
      const config: RequestInit = {
        headers: this.getHeaders(),
        ...options,
      };

      const response = await fetch(url, config);
      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || 'Request failed');
      }

      return data;
    } catch (error) {
      console.error('API Request Error:', error);
      return {
        success: false,
        error: error instanceof Error ? error.message : 'Unknown error',
      };
    }
  }

  // GET request
  private async get<T>(endpoint: string): Promise<ApiResponse<T>> {
    return this.request<T>(endpoint, { method: 'GET' });
  }

  // POST request
  private async post<T>(endpoint: string, data?: any): Promise<ApiResponse<T>> {
    return this.request<T>(endpoint, {
      method: 'POST',
      body: data ? JSON.stringify(data) : undefined,
    });
  }

  // PUT request
  private async put<T>(endpoint: string, data?: any): Promise<ApiResponse<T>> {
    return this.request<T>(endpoint, {
      method: 'PUT',
      body: data ? JSON.stringify(data) : undefined,
    });
  }

  // DELETE request
  private async delete<T>(endpoint: string): Promise<ApiResponse<T>> {
    return this.request<T>(endpoint, { method: 'DELETE' });
  }

  // Authentication methods
  async login(username: string, password: string): Promise<ApiResponse<{ token: string; user: User }>> {
    return this.post(API_ENDPOINTS.LOGIN, { username, password });
  }

  async register(username: string, email: string, password: string, firstName?: string, lastName?: string): Promise<ApiResponse<{ token: string; user: User }>> {
    return this.post(API_ENDPOINTS.REGISTER, { username, email, password, firstName, lastName });
  }

  async logout(): Promise<ApiResponse> {
    return this.post(API_ENDPOINTS.LOGOUT);
  }

  // OAuth2 methods - Tạm thời không hỗ trợ trong API mới
  async getOAuth2Providers(): Promise<ApiResponse<{ providers: Record<string, string>; oauth2LoginUrl: string }>> {
    // Tạm thời trả về response rỗng vì chưa có OAuth2 trong API mới
    return Promise.resolve({
      success: true,
      data: { providers: {}, oauth2LoginUrl: '' },
      message: 'OAuth2 not yet implemented in new API'
    });
  }

  // User methods
  async getUserProfile(): Promise<ApiResponse<User>> {
    return this.get(API_ENDPOINTS.USER_PROFILE);
  }

  async updateUserProfile(data: Partial<User>): Promise<ApiResponse<User>> {
    return this.put(API_ENDPOINTS.UPDATE_PROFILE, data);
  }

  // Course methods
  async getCourses(language?: string): Promise<ApiResponse<Course[]>> {
    const endpoint = language ? `${API_ENDPOINTS.COURSES}?language=${language}` : API_ENDPOINTS.COURSES;
    return this.get<Course[]>(endpoint);
  }

  async getCourseDetail(id: string): Promise<ApiResponse<{ course: Course; lessons: Lesson[]; totalLessons: number }>> {
    return this.get<{ course: Course; lessons: Lesson[]; totalLessons: number }>(API_ENDPOINTS.COURSE_DETAIL(id));
  }

  // Lesson methods
  async getLessons(): Promise<ApiResponse<Lesson[]>> {
    return this.get<Lesson[]>(API_ENDPOINTS.LESSONS);
  }

  async getLessonDetail(id: string): Promise<ApiResponse<{ lesson: Lesson; exercises: Exercise[]; progress: Progress }>> {
    return this.get<{ lesson: Lesson; exercises: Exercise[]; progress: Progress }>(API_ENDPOINTS.LESSON_DETAIL(id));
  }

  async updateLessonProgress(lessonId: string, progress: Partial<Progress>): Promise<ApiResponse<Progress>> {
    return this.post<Progress>(API_ENDPOINTS.LESSON_PROGRESS(lessonId), progress);
  }

  // Exercise methods
  async getExercises(lessonId?: string): Promise<ApiResponse<Exercise[]>> {
    const endpoint = lessonId ? `${API_ENDPOINTS.EXERCISES}?lessonId=${lessonId}` : API_ENDPOINTS.EXERCISES;
    return this.get<Exercise[]>(endpoint);
  }

  async submitAnswer(exerciseId: string, answer: string): Promise<ApiResponse<{ correct: boolean; explanation: string; xpEarned: number }>> {
    return this.post<{ correct: boolean; explanation: string; xpEarned: number }>(API_ENDPOINTS.SUBMIT_ANSWER(exerciseId), { answer });
  }

  async submitSpeechExercise(exerciseId: string, audioData: string): Promise<ApiResponse<{ correct: boolean; explanation: string; xpEarned: number }>> {
    return this.post<{ correct: boolean; explanation: string; xpEarned: number }>(API_ENDPOINTS.SUBMIT_SPEECH(exerciseId), { audioData });
  }

  // Progress & Statistics methods
  async getUserProgress(): Promise<ApiResponse<{ lessons: Progress[]; totalXP: number; totalLessons: number; streak: number; accuracy: number }>> {
    return this.get<{ lessons: Progress[]; totalXP: number; totalLessons: number; streak: number; accuracy: number }>(API_ENDPOINTS.USER_PROGRESS);
  }

  async getUserStatistics(): Promise<ApiResponse<{ totalXP: number; totalLessons: number; streak: number; accuracy: number; level: string }>> {
    return this.get<{ totalXP: number; totalLessons: number; streak: number; accuracy: number; level: string }>(API_ENDPOINTS.USER_STATISTICS);
  }

  async getDailyStreak(): Promise<ApiResponse<{ currentStreak: number; longestStreak: number }>> {
    return this.get<{ currentStreak: number; longestStreak: number }>(API_ENDPOINTS.DAILY_STREAK);
  }

  // Achievement methods
  async getAchievements(): Promise<ApiResponse<Achievement[]>> {
    return this.get<Achievement[]>(API_ENDPOINTS.ACHIEVEMENTS);
  }

  async getUserAchievements(): Promise<ApiResponse<Achievement[]>> {
    return this.get<Achievement[]>(API_ENDPOINTS.USER_ACHIEVEMENTS);
  }

  // Daily Challenge methods
  async getDailyChallenges(): Promise<ApiResponse<DailyChallenge[]>> {
    return this.get<DailyChallenge[]>(API_ENDPOINTS.DAILY_CHALLENGES);
  }

  async getUserDailyChallenges(): Promise<ApiResponse<DailyChallenge[]>> {
    return this.get<DailyChallenge[]>(API_ENDPOINTS.USER_DAILY_CHALLENGES);
  }

  async startDailyChallenge(challengeId: string): Promise<ApiResponse<{ started: boolean; xpEarned: number }>> {
    return this.post<{ started: boolean; xpEarned: number }>(API_ENDPOINTS.START_CHALLENGE(challengeId), {});
  }

  // Story methods
  async getStories(language?: string, difficulty?: string, type?: string): Promise<ApiResponse<Story[]>> {
    const params = new URLSearchParams();
    if (language) params.append('language', language);
    if (difficulty) params.append('difficulty', difficulty);
    if (type) params.append('type', type);
    
    const endpoint = params.toString() ? `${API_ENDPOINTS.STORIES}?${params.toString()}` : API_ENDPOINTS.STORIES;
    return this.get<Story[]>(endpoint);
  }

  async getStoryDetail(id: string): Promise<ApiResponse<{ story: Story; progress: number; isCompleted: boolean }>> {
    return this.get<{ story: Story; progress: number; isCompleted: boolean }>(API_ENDPOINTS.STORY_DETAIL(id));
  }

  async getUserStories(): Promise<ApiResponse<{ stories: Story[]; totalCompleted: number; totalXP: number }>> {
    return this.get<{ stories: Story[]; totalCompleted: number; totalXP: number }>(API_ENDPOINTS.USER_STORIES);
  }

  async startStory(storyId: string): Promise<ApiResponse<{ started: boolean; sessionId: string }>> {
    return this.post<{ started: boolean; sessionId: string }>(API_ENDPOINTS.START_STORY(storyId), {});
  }

  async updateStoryProgress(storyId: string, progress: { progress: number; score: number }): Promise<ApiResponse<{ updated: boolean; xpEarned: number }>> {
    return this.post<{ updated: boolean; xpEarned: number }>(API_ENDPOINTS.UPDATE_STORY_PROGRESS(storyId), progress);
  }

  async completeStory(storyId: string, data: { finalScore: number; timeSpent: number }): Promise<ApiResponse<{ completed: boolean; xpEarned: number; achievement?: Achievement }>> {
    return this.post<{ completed: boolean; xpEarned: number; achievement?: Achievement }>(API_ENDPOINTS.COMPLETE_STORY(storyId), data);
  }

  // Leaderboard method
  async getLeaderboard(): Promise<ApiResponse<{ leaderboard: LeaderboardEntry[]; userRank: number; userXP: number }>> {
    return this.get<{ leaderboard: LeaderboardEntry[]; userRank: number; userXP: number }>(API_ENDPOINTS.LEADERBOARD);
  }

  // Search method
  async search(query: string): Promise<ApiResponse<{ courses: Course[]; lessons: Lesson[]; stories: Story[] }>> {
    return this.get<{ courses: Course[]; lessons: Lesson[]; stories: Story[] }>(`${API_ENDPOINTS.SEARCH}?query=${encodeURIComponent(query)}`);
  }

  // Audio method
  async getAudioDetails(audioId: string): Promise<ApiResponse<{ audioUrl: string; duration: number; transcript: string }>> {
    return this.get<{ audioUrl: string; duration: number; transcript: string }>(API_ENDPOINTS.AUDIO_DETAILS(audioId));
  }

  // Practice methods
  async startPracticeSession(): Promise<ApiResponse<{ sessionId: string }>> {
    return this.post(API_ENDPOINTS.PRACTICE_SESSIONS);
  }

  async submitPracticeResults(sessionId: string, results: any): Promise<ApiResponse<{ xpEarned: number }>> {
    return this.post(`${API_ENDPOINTS.PRACTICE_RESULTS}/${sessionId}`, results);
  }
}

// Export singleton instance
export const apiService = new ApiService(API_BASE_URL); 