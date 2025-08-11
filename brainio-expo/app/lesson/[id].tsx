import AchievementModal from '@/components/AchievementModal';
import { ThemedText } from '@/components/ThemedText';
import { ThemedView } from '@/components/ThemedView';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { Colors } from '@/constants/Colors';
import { useLessons } from '@/contexts/LessonContext';
import { useColorScheme } from '@/hooks/useColorScheme';
import { router, useLocalSearchParams } from 'expo-router';
import React, { useEffect, useState } from 'react';
import { Alert, ScrollView, StyleSheet, TouchableOpacity, View } from 'react-native';

export default function LessonScreen() {
  const { id } = useLocalSearchParams();
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];
  const { getLessonById, updateLessonProgress, submitExerciseAnswer } = useLessons();
  
  const [currentExercise, setCurrentExercise] = useState(0);
  const [selectedAnswer, setSelectedAnswer] = useState<string | null>(null);
  const [showResult, setShowResult] = useState(false);
  const [score, setScore] = useState(0);
  const [showAchievement, setShowAchievement] = useState(false);
  const [lesson, setLesson] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    loadLesson();
  }, [id]);

  const loadLesson = async () => {
    try {
      setIsLoading(true);
      const lessonData = getLessonById(id as string);
      if (lessonData) {
        setLesson(lessonData);
      } else {
        Alert.alert('Lỗi', 'Không tìm thấy bài học');
        router.back();
      }
    } catch (error) {
      console.error('Load lesson error:', error);
      Alert.alert('Lỗi', 'Không thể tải bài học');
      router.back();
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading || !lesson) {
    return (
      <ThemedView style={styles.container}>
        <ThemedText type="title">Đang tải bài học...</ThemedText>
      </ThemedView>
    );
  }

  const exercise = lesson.exercises[currentExercise];

  if (!exercise) {
    return (
      <ThemedView style={styles.container}>
        <ThemedText type="title">Không tìm thấy bài tập</ThemedText>
      </ThemedView>
    );
  }

  const handleAnswerSelect = (answer: string) => {
    setSelectedAnswer(answer);
  };

  const handleCheckAnswer = async () => {
    if (!selectedAnswer) return;

    try {
      const result = await submitExerciseAnswer(exercise.id, selectedAnswer);
      
      if (result) {
        const isCorrect = result.correct;
        if (isCorrect) {
          setScore(score + 1);
        }
        setShowResult(true);
      } else {
        Alert.alert('Lỗi', 'Không thể kiểm tra câu trả lời');
      }
    } catch (error) {
      console.error('Check answer error:', error);
      Alert.alert('Lỗi', 'Đã xảy ra lỗi khi kiểm tra câu trả lời');
    }
  };

  const handleNext = async () => {
    if (currentExercise < lesson.exercises.length - 1) {
      setCurrentExercise(currentExercise + 1);
      setSelectedAnswer(null);
      setShowResult(false);
    } else {
      // Lesson completed
      try {
        const progress = {
          completed: true,
          score: score,
          totalQuestions: lesson.exercises.length,
          timeSpent: 0, // You can add timer logic here
          completedAt: new Date().toISOString(),
        };

        const success = await updateLessonProgress(lesson.id, progress);
        
        if (success) {
          setShowAchievement(true);
        } else {
          Alert.alert('Lỗi', 'Không thể cập nhật tiến độ bài học');
        }
      } catch (error) {
        console.error('Update progress error:', error);
        Alert.alert('Lỗi', 'Đã xảy ra lỗi khi cập nhật tiến độ');
      }
    }
  };

  const handleCloseAchievement = () => {
    setShowAchievement(false);
    router.back();
  };

  return (
    <ScrollView style={styles.container}>
      {/* Header */}
      <ThemedView style={styles.header}>
        <TouchableOpacity onPress={() => router.back()} style={styles.backButton}>
          <IconSymbol name="chevron.left" size={24} color={colors.text} />
        </TouchableOpacity>
        <View style={styles.headerInfo}>
          <ThemedText type="subtitle">{lesson.title}</ThemedText>
          <ThemedText type="default">
            Câu {currentExercise + 1}/{lesson.exercises.length}
          </ThemedText>
        </View>
        <View style={styles.progressContainer}>
          <View style={styles.progressBar}>
            <View 
              style={[
                styles.progressFill, 
                { width: `${((currentExercise + 1) / lesson.exercises.length) * 100}%` }
              ]} 
            />
          </View>
        </View>
      </ThemedView>

      {/* Exercise */}
      <ThemedView style={styles.exerciseContainer}>
        <ThemedText type="subtitle" style={styles.question}>
          {exercise.question}
        </ThemedText>
        
        <View style={styles.contentCard}>
          <ThemedText type="defaultSemiBold" style={styles.content}>
            {exercise.content}
          </ThemedText>
        </View>

        <View style={styles.optionsContainer}>
          {exercise.options?.map((option: string, index: number) => (
            <TouchableOpacity
              key={index}
              style={[
                styles.optionButton,
                selectedAnswer === option && styles.selectedOption,
                showResult && option === exercise.correctAnswer && styles.correctOption,
                showResult && selectedAnswer === option && option !== exercise.correctAnswer && styles.incorrectOption,
              ]}
              onPress={() => !showResult && handleAnswerSelect(option)}
              disabled={showResult}
            >
              <ThemedText 
                type="defaultSemiBold" 
                style={[
                  styles.optionText,
                  selectedAnswer === option && styles.selectedOptionText,
                  showResult && option === exercise.correctAnswer && styles.correctOptionText,
                  showResult && selectedAnswer === option && option !== exercise.correctAnswer && styles.incorrectOptionText,
                ]}
              >
                {option}
              </ThemedText>
              {showResult && option === exercise.correctAnswer && (
                <IconSymbol name="checkmark.circle.fill" size={20} color="#4CAF50" />
              )}
              {showResult && selectedAnswer === option && option !== exercise.correctAnswer && (
                <IconSymbol name="xmark.circle.fill" size={20} color="#F44336" />
              )}
            </TouchableOpacity>
          ))}
        </View>

        {showResult && (
          <View style={styles.resultContainer}>
            <View style={[
              styles.resultCard,
              { backgroundColor: selectedAnswer === exercise.correctAnswer ? '#E8F5E8' : '#FFEBEE' }
            ]}>
              <IconSymbol 
                name={selectedAnswer === exercise.correctAnswer ? "checkmark.circle.fill" : "xmark.circle.fill"} 
                size={24} 
                color={selectedAnswer === exercise.correctAnswer ? "#4CAF50" : "#F44336"} 
              />
              <View style={styles.resultText}>
                <ThemedText type="defaultSemiBold">
                  {selectedAnswer === exercise.correctAnswer ? 'Đúng!' : 'Sai!'}
                </ThemedText>
                <ThemedText type="default">{exercise.explanation}</ThemedText>
              </View>
            </View>
          </View>
        )}

        <View style={styles.actionContainer}>
          {!showResult ? (
            <TouchableOpacity
              style={[styles.actionButton, !selectedAnswer && styles.disabledButton]}
              onPress={handleCheckAnswer}
              disabled={!selectedAnswer}
            >
              <ThemedText type="defaultSemiBold" style={styles.actionButtonText}>
                Kiểm tra
              </ThemedText>
            </TouchableOpacity>
          ) : (
            <TouchableOpacity
              style={styles.actionButton}
              onPress={handleNext}
            >
              <ThemedText type="defaultSemiBold" style={styles.actionButtonText}>
                {currentExercise < lesson.exercises.length - 1 ? 'Tiếp theo' : 'Hoàn thành'}
              </ThemedText>
            </TouchableOpacity>
          )}
        </View>
      </ThemedView>

      <AchievementModal
        visible={showAchievement}
        onClose={handleCloseAchievement}
        score={score}
        total={lesson.exercises.length}
        xpEarned={Math.round((score / lesson.exercises.length) * lesson.xpReward)}
      />
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 16,
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 24,
    gap: 12,
  },
  backButton: {
    padding: 8,
  },
  headerInfo: {
    flex: 1,
  },
  progressContainer: {
    flex: 1,
  },
  progressBar: {
    height: 6,
    backgroundColor: '#E0E0E0',
    borderRadius: 3,
    overflow: 'hidden',
  },
  progressFill: {
    height: '100%',
    backgroundColor: '#4CAF50',
    borderRadius: 3,
  },
  exerciseContainer: {
    gap: 24,
  },
  question: {
    textAlign: 'center',
  },
  contentCard: {
    backgroundColor: '#F5F5F5',
    padding: 20,
    borderRadius: 12,
    alignItems: 'center',
  },
  content: {
    fontSize: 18,
    textAlign: 'center',
  },
  optionsContainer: {
    gap: 12,
  },
  optionButton: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    padding: 16,
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    borderWidth: 2,
    borderColor: '#E0E0E0',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  selectedOption: {
    borderColor: '#2196F3',
    backgroundColor: '#E3F2FD',
  },
  correctOption: {
    borderColor: '#4CAF50',
    backgroundColor: '#E8F5E8',
  },
  incorrectOption: {
    borderColor: '#F44336',
    backgroundColor: '#FFEBEE',
  },
  optionText: {
    flex: 1,
  },
  selectedOptionText: {
    color: '#2196F3',
  },
  correctOptionText: {
    color: '#4CAF50',
  },
  incorrectOptionText: {
    color: '#F44336',
  },
  resultContainer: {
    marginTop: 16,
  },
  resultCard: {
    flexDirection: 'row',
    alignItems: 'center',
    padding: 16,
    borderRadius: 12,
    gap: 12,
  },
  resultText: {
    flex: 1,
    gap: 4,
  },
  actionContainer: {
    marginTop: 24,
  },
  actionButton: {
    backgroundColor: '#4CAF50',
    padding: 16,
    borderRadius: 12,
    alignItems: 'center',
  },
  disabledButton: {
    backgroundColor: '#E0E0E0',
  },
  actionButtonText: {
    color: 'white',
  },
}); 