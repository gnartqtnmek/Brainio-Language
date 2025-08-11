import { ApiResponse, apiService, Lesson, Progress } from '@/services/api';
import React, { createContext, ReactNode, useContext, useEffect, useState } from 'react';
import { useAuth } from './AuthContext';

interface LessonContextType {
  lessons: Lesson[];
  isLoading: boolean;
  error: string | null;
  fetchLessons: () => Promise<void>;
  refreshLessons: () => Promise<void>;
  getLessonById: (id: string) => Lesson | undefined;
  updateLessonProgress: (lessonId: string, progress: Partial<Progress>) => Promise<boolean>;
  submitExerciseAnswer: (exerciseId: string, answer: string) => Promise<{ correct: boolean; explanation: string } | null>;
}

const LessonContext = createContext<LessonContextType | undefined>(undefined);

interface LessonProviderProps {
  children: ReactNode;
}

export function LessonProvider({ children }: LessonProviderProps) {
  const [lessons, setLessons] = useState<Lesson[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const { isAuthenticated } = useAuth();

  // Fetch lessons when user is authenticated
  useEffect(() => {
    if (isAuthenticated) {
      fetchLessons();
    }
  }, [isAuthenticated]);

  const fetchLessons = async () => {
    try {
      setIsLoading(true);
      setError(null);
      
      const response: ApiResponse<Lesson[]> = await apiService.getLessons();
      
      if (response.success && response.data) {
        setLessons(response.data);
      } else {
        setError(response.error || 'Failed to fetch lessons');
      }
    } catch (error) {
      console.error('Fetch lessons error:', error);
      setError('Network error occurred');
    } finally {
      setIsLoading(false);
    }
  };

  const getLessonById = (id: string): Lesson | undefined => {
    return lessons.find(lesson => lesson.id === id);
  };

  const updateLessonProgress = async (lessonId: string, progress: Partial<Progress>): Promise<boolean> => {
    try {
      const response = await apiService.updateLessonProgress(lessonId, progress);
      
      if (response.success && response.data) {
        // Update local lessons state
        setLessons(prevLessons => 
          prevLessons.map(lesson => 
            lesson.id === lessonId 
              ? { 
                  ...lesson, 
                  progress: response.data!.completed ? 100 : lesson.progress,
                  isCompleted: response.data!.completed 
                }
              : lesson
          )
        );
        return true;
      }
      return false;
    } catch (error) {
      console.error('Update lesson progress error:', error);
      return false;
    }
  };

  const submitExerciseAnswer = async (exerciseId: string, answer: string): Promise<{ correct: boolean; explanation: string } | null> => {
    try {
      const response = await apiService.submitAnswer(exerciseId, answer);
      
      if (response.success && response.data) {
        return response.data;
      }
      return null;
    } catch (error) {
      console.error('Submit answer error:', error);
      return null;
    }
  };

  const value: LessonContextType = {
    lessons,
    isLoading,
    error,
    fetchLessons,
    refreshLessons: fetchLessons,
    getLessonById,
    updateLessonProgress,
    submitExerciseAnswer,
  };

  return (
    <LessonContext.Provider value={value}>
      {children}
    </LessonContext.Provider>
  );
}

export function useLessons() {
  const context = useContext(LessonContext);
  if (context === undefined) {
    throw new Error('useLessons must be used within a LessonProvider');
  }
  return context;
} 