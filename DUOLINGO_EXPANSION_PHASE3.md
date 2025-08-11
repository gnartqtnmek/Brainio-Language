# Phase 3: Advanced Learning Features

## 🎯 Goal: Advanced pedagogy và personalization như Duolingo

### 1. Adaptive Learning System

```java
@Entity
public class LearningPath {
    private Long id;
    private User user;
    private Language language;
    private String pathData; // JSON containing adaptive algorithm data
    private Double difficultyLevel = 1.0;
    private LocalDateTime lastUpdated;
}

@Entity
public class SkillAssessment {
    private Long id;
    private User user;
    private SkillType skill;
    private Language language;
    private Double proficiencyScore; // 0.0 - 1.0
    private LocalDateTime lastAssessed;
}

public enum SkillType {
    VOCABULARY, GRAMMAR, LISTENING, SPEAKING, READING, WRITING
}

@Entity
public class AdaptiveRecommendation {
    private Long id;
    private User user;
    private RecommendationType type;
    private Long targetId; // Exercise, Lesson, or Story ID
    private String reason;
    private Double confidence;
    private Boolean acted = false;
    private LocalDateTime createdAt;
}
```

### 2. Placement Test System

```java
@Entity
public class PlacementTest {
    private Long id;
    private Language language;
    private String name;
    private String description;
    private Integer totalQuestions;
    private Integer timeLimit; // minutes
    private Boolean isActive = true;
}

@Entity
public class PlacementQuestion {
    private Long id;
    private PlacementTest test;
    private String question;
    private String correctAnswer;
    private SkillType skillType;
    private Double difficulty; // 0.0 - 1.0
    private Integer orderNumber;
}

@Entity
public class PlacementResult {
    private Long id;
    private User user;
    private PlacementTest test;
    private Integer score;
    private Integer totalQuestions;
    private Double estimatedLevel;
    private String recommendations; // JSON
    private LocalDateTime completedAt;
}
```

### 3. Spaced Repetition System

```java
@Entity
public class SpacedRepetition {
    private Long id;
    private User user;
    private Exercise exercise;
    private Integer repetitionCount = 0;
    private Double easeFactor = 2.5;
    private Integer interval = 1; // days
    private LocalDate nextReview;
    private LocalDateTime lastReviewed;
}

@Entity
public class ReviewSession {
    private Long id;
    private User user;
    private Integer totalItems;
    private Integer correctAnswers;
    private Integer timeSpentMinutes;
    private LocalDateTime sessionDate;
}

// Service for spaced repetition algorithm
@Service
public class SpacedRepetitionService {
    
    public void updateRepetition(SpacedRepetition repetition, boolean correct) {
        // Implementation of SM-2 algorithm
    }
    
    public List<Exercise> getReviewExercises(User user, int limit) {
        // Get exercises due for review
    }
}
```

### 4. Advanced Progress Analytics

```java
@Entity
public class LearningSession {
    private Long id;
    private User user;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer exercisesCompleted;
    private Integer correctAnswers;
    private Double accuracyRate;
    private Integer pointsEarned;
    private String deviceType; // web, mobile, tablet
}

@Entity
public class LearningInsight {
    private Long id;
    private User user;
    private InsightType type;
    private String title;
    private String description;
    private String actionRecommendation;
    private LocalDate insightDate;
    private Boolean acknowledged = false;
}

public enum InsightType {
    PERFORMANCE_TREND,    // "Your accuracy improved this week"
    LEARNING_PATTERN,     // "You learn best in the morning"
    WEAK_SKILL,          // "Focus more on listening exercises"
    STRENGTH_SKILL,      // "You're excelling at vocabulary"
    STREAK_RISK,         // "You might break your streak"
    GOAL_PROGRESS        // "You're 80% to your monthly goal"
}
```

### 5. Intelligent Content System

```java
@Entity
public class ContentDifficulty {
    private Long id;
    private Exercise exercise;
    private Double difficultyScore; // Calculated from user performance
    private Integer totalAttempts;
    private Integer correctAttempts;
    private Double averageTime; // seconds
    private LocalDateTime lastUpdated;
}

@Entity
public class PersonalizedExercise {
    private Long id;
    private User user;
    private Exercise baseExercise;
    private String modifiedQuestion;
    private String modifiedOptions; // JSON
    private Double personalizedDifficulty;
    private String adaptationReason;
}

@Service
public class ContentAdaptationService {
    
    public Exercise adaptExerciseForUser(Exercise exercise, User user) {
        // Adapt exercise based on user's skill level
    }
    
    public List<Exercise> generatePersonalizedPractice(User user, SkillType skill) {
        // Generate targeted practice exercises
    }
}
```

### 6. Gamification Enhancements

```java
@Entity
public class XPMultiplier {
    private Long id;
    private User user;
    private Double multiplier; // 1.5x, 2.0x, etc.
    private String reason; // "Perfect lesson bonus", "Streak bonus"
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}

@Entity
public class PowerUp {
    private Long id;
    private String name;
    private String description;
    private PowerUpType type;
    private Integer cost; // in gems/coins
    private Integer duration; // minutes
    private String iconUrl;
}

@Entity
public class UserPowerUp {
    private Long id;
    private User user;
    private PowerUp powerUp;
    private LocalDateTime purchasedAt;
    private LocalDateTime usedAt;
    private LocalDateTime expiresAt;
}

public enum PowerUpType {
    DOUBLE_XP,           // 2x XP for duration
    STREAK_FREEZE,       // Protect streak for 1 day
    SKIP_EXERCISE,       // Skip difficult exercise
    EXTRA_HEARTS,        // Additional chances
    TIME_EXTENSION       // Extra time for timed exercises
}
```

### 7. API Endpoints for Advanced Features

```java
@RestController
@RequestMapping("/api/advanced")
public class AdvancedLearningApiController {
    
    // Placement tests
    @GetMapping("/placement-tests")
    @PostMapping("/placement-tests/{id}/start")
    @PostMapping("/placement-tests/{id}/submit")
    
    // Spaced repetition
    @GetMapping("/review-queue")
    @PostMapping("/review-sessions")
    @GetMapping("/review-calendar")
    
    // Analytics
    @GetMapping("/insights")
    @GetMapping("/learning-analytics")
    @GetMapping("/progress-trends")
    
    // Adaptive learning
    @GetMapping("/recommended-exercises")
    @PostMapping("/difficulty-feedback")
    @GetMapping("/learning-path")
    
    // Gamification
    @GetMapping("/powerups")
    @PostMapping("/powerups/{id}/purchase")
    @PostMapping("/powerups/{id}/activate")
}
```

## Implementation Priority

1. **Spaced Repetition** (4-5 days)
2. **Placement Tests** (3-4 days)
3. **Learning Analytics** (3-4 days)
4. **Adaptive Learning** (5-6 days)
5. **Advanced Gamification** (2-3 days)

## Technical Requirements

- **Machine Learning**: TensorFlow/PyTorch for adaptive algorithms
- **Analytics**: Time-series database for learning data
- **Real-time Processing**: Apache Kafka for event streaming
- **Data Science**: Python integration for advanced analytics

## Algorithm Implementations

### Spaced Repetition (SM-2)
```java
public void updateRepetition(SpacedRepetition rep, int quality) {
    if (quality >= 3) {
        if (rep.getRepetitionCount() == 0) {
            rep.setInterval(1);
        } else if (rep.getRepetitionCount() == 1) {
            rep.setInterval(6);
        } else {
            rep.setInterval((int) (rep.getInterval() * rep.getEaseFactor()));
        }
        rep.setRepetitionCount(rep.getRepetitionCount() + 1);
    } else {
        rep.setRepetitionCount(0);
        rep.setInterval(1);
    }
    
    rep.setEaseFactor(rep.getEaseFactor() + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)));
    if (rep.getEaseFactor() < 1.3) rep.setEaseFactor(1.3);
    
    rep.setNextReview(LocalDate.now().plusDays(rep.getInterval()));
}
```
