package com.example.Brainio.config;

import com.example.Brainio.entity.*;
import com.example.Brainio.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
@Order(2) // Run after DataInitializer
@RequiredArgsConstructor
@Slf4j
public class Phase1DataInitializer implements CommandLineRunner {
    
    private final AchievementRepository achievementRepository;
    private final DailyChallengeRepository dailyChallengeRepository;
    private final StoryRepository storyRepository;
    private final AudioRepository audioRepository;
    private final ExerciseRepository exerciseRepository;
    private final LanguageRepository languageRepository;
    
    @Override
    @Transactional
    public void run(String... args) {
        try {
            if (achievementRepository.count() == 0) {
                initializeAchievements();
                log.info("✅ Phase 1: Achievements initialized");
            }
            
            if (dailyChallengeRepository.count() == 0) {
                initializeDailyChallenges();
                log.info("✅ Phase 1: Daily Challenges initialized");
            }
            
            if (storyRepository.count() == 0) {
                initializeStories();
                log.info("✅ Phase 1: Stories initialized");
            }
            
            if (audioRepository.count() == 0) {
                initializeAudio();
                log.info("✅ Phase 1: Audio samples initialized");
            }
            
            // updateExercisesWithNewTypes(); // Commented out due to CHECK constraint issue
            log.info("✅ Phase 1: Exercises update skipped (CHECK constraint issue)");
            
            log.info("🎉 Phase 1 data initialization completed successfully!");
            
        } catch (Exception e) {
            log.error("❌ Error during Phase 1 data initialization", e);
        }
    }
    
    private void initializeAchievements() {
        List<Achievement> achievements = Arrays.asList(
            // Streak achievements
            Achievement.builder()
                .name("First Steps")
                .description("Complete your first lesson")
                .type(Achievement.AchievementType.LESSONS_COMPLETED)
                .requirement(1)
                .rewardPoints(25)
                .badgeColor("bronze")
                .iconUrl("/images/badges/first-steps.png")
                .build(),
                
            Achievement.builder()
                .name("Learning Streak")
                .description("Maintain a 3-day learning streak")
                .type(Achievement.AchievementType.STREAK_MILESTONE)
                .requirement(3)
                .rewardPoints(50)
                .badgeColor("silver")
                .iconUrl("/images/badges/streak-3.png")
                .build(),
                
            Achievement.builder()
                .name("Week Warrior")
                .description("Maintain a 7-day learning streak")
                .type(Achievement.AchievementType.STREAK_MILESTONE)
                .requirement(7)
                .rewardPoints(100)
                .badgeColor("gold")
                .iconUrl("/images/badges/streak-7.png")
                .build(),
                
            // Points achievements
            Achievement.builder()
                .name("Point Collector")
                .description("Earn your first 100 points")
                .type(Achievement.AchievementType.POINTS_MILESTONE)
                .requirement(100)
                .rewardPoints(30)
                .badgeColor("bronze")
                .iconUrl("/images/badges/points-100.png")
                .build(),
                
            Achievement.builder()
                .name("Point Master")
                .description("Earn 1000 total points")
                .type(Achievement.AchievementType.POINTS_MILESTONE)
                .requirement(1000)
                .rewardPoints(150)
                .badgeColor("gold")
                .iconUrl("/images/badges/points-1000.png")
                .build(),
                
            // Lesson achievements
            Achievement.builder()
                .name("Lesson Lover")
                .description("Complete 5 lessons")
                .type(Achievement.AchievementType.LESSONS_COMPLETED)
                .requirement(5)
                .rewardPoints(75)
                .badgeColor("silver")
                .iconUrl("/images/badges/lessons-5.png")
                .build(),
                
            Achievement.builder()
                .name("Perfect Score")
                .description("Get 100% accuracy in a lesson")
                .type(Achievement.AchievementType.PERFECT_LESSON)
                .requirement(1)
                .rewardPoints(80)
                .badgeColor("gold")
                .iconUrl("/images/badges/perfect.png")
                .build(),
                
            // Time-based achievements
            Achievement.builder()
                .name("Early Bird")
                .description("Study before 9 AM")
                .type(Achievement.AchievementType.EARLY_BIRD)
                .requirement(1)
                .rewardPoints(40)
                .badgeColor("blue")
                .iconUrl("/images/badges/early-bird.png")
                .build(),
                
            Achievement.builder()
                .name("Night Owl")
                .description("Study after 10 PM")
                .type(Achievement.AchievementType.NIGHT_OWL)
                .requirement(1)
                .rewardPoints(40)
                .badgeColor("purple")
                .iconUrl("/images/badges/night-owl.png")
                .build(),
                
            // Speaking achievements
            Achievement.builder()
                .name("Voice Champion")
                .description("Excel at pronunciation (90%+ average)")
                .type(Achievement.AchievementType.PRONUNCIATION_MASTER)
                .requirement(90)
                .rewardPoints(120)
                .badgeColor("gold")
                .iconUrl("/images/badges/pronunciation.png")
                .build()
        );
        
        achievementRepository.saveAll(achievements);
    }
    
    private void initializeDailyChallenges() {
        LocalDate today = LocalDate.now();
        
        List<DailyChallenge> todaysChallenges = Arrays.asList(
            DailyChallenge.builder()
                .challengeDate(today)
                .type(DailyChallenge.ChallengeType.COMPLETE_LESSONS)
                .title("Lesson Master")
                .description("Complete 2 lessons today")
                .targetValue(2)
                .rewardPoints(60)
                .difficulty("easy")
                .build(),
                
            DailyChallenge.builder()
                .challengeDate(today)
                .type(DailyChallenge.ChallengeType.EARN_POINTS)
                .title("Point Hunter")
                .description("Earn 150 points today")
                .targetValue(150)
                .rewardPoints(50)
                .difficulty("medium")
                .build(),
                
            DailyChallenge.builder()
                .challengeDate(today)
                .type(DailyChallenge.ChallengeType.PERFECT_EXERCISES)
                .title("Perfectionist")
                .description("Get 3 exercises perfect")
                .targetValue(3)
                .rewardPoints(80)
                .difficulty("hard")
                .build(),
                
            DailyChallenge.builder()
                .challengeDate(today)
                .type(DailyChallenge.ChallengeType.SPEAKING_PRACTICE)
                .title("Voice Practice")
                .description("Complete 1 speaking exercise")
                .targetValue(1)
                .rewardPoints(70)
                .difficulty("medium")
                .build()
        );
        
        dailyChallengeRepository.saveAll(todaysChallenges);
        
        // Create challenges for tomorrow
        LocalDate tomorrow = today.plusDays(1);
        List<DailyChallenge> tomorrowsChallenges = Arrays.asList(
            DailyChallenge.builder()
                .challengeDate(tomorrow)
                .type(DailyChallenge.ChallengeType.STORY_READING)
                .title("Story Explorer")
                .description("Read 1 complete story")
                .targetValue(1)
                .rewardPoints(90)
                .difficulty("medium")
                .build(),
                
            DailyChallenge.builder()
                .challengeDate(tomorrow)
                .type(DailyChallenge.ChallengeType.LISTENING_PRACTICE)
                .title("Audio Expert")
                .description("Complete 3 listening exercises")
                .targetValue(3)
                .rewardPoints(75)
                .difficulty("medium")
                .build()
        );
        
        dailyChallengeRepository.saveAll(tomorrowsChallenges);
    }
    
    private void initializeStories() {
        List<Language> languages = languageRepository.findAll();
        if (languages.isEmpty()) return;
        
        Language english = languages.stream()
            .filter(l -> "en".equals(l.getCode()))
            .findFirst()
            .orElse(languages.get(0));
            
        Language spanish = languages.stream()
            .filter(l -> "es".equals(l.getCode()))
            .findFirst()
            .orElse(languages.get(0));
        
        List<Story> stories = Arrays.asList(
            Story.builder()
                .title("The Coffee Shop")
                .description("A beginner story about ordering coffee")
                .language(english)
                .difficulty(1)
                .content(createSampleStoryContent("coffee"))
                .coverImageUrl("/images/stories/coffee-shop.jpg")
                .estimatedMinutes(3)
                .totalSlides(5)
                .type(Story.StoryType.INTERACTIVE)
                .isFeatured(true)
                .build(),
                
            Story.builder()
                .title("At the Restaurant")
                .description("Learn dining vocabulary and phrases")
                .language(english)
                .difficulty(2)
                .content(createSampleStoryContent("restaurant"))
                .coverImageUrl("/images/stories/restaurant.jpg")
                .estimatedMinutes(5)
                .totalSlides(7)
                .type(Story.StoryType.DIALOGUE)
                .isFeatured(true)
                .build(),
                
            Story.builder()
                .title("La Familia")
                .description("Una historia sobre la familia")
                .language(spanish)
                .difficulty(1)
                .content(createSampleStoryContent("familia"))
                .coverImageUrl("/images/stories/family.jpg")
                .estimatedMinutes(4)
                .totalSlides(6)
                .type(Story.StoryType.INTERACTIVE)
                .isFeatured(false)
                .build(),
                
            Story.builder()
                .title("The Weather Today")
                .description("Advanced story about weather patterns")
                .language(english)
                .difficulty(4)
                .content(createSampleStoryContent("weather"))
                .coverImageUrl("/images/stories/weather.jpg")
                .estimatedMinutes(8)
                .totalSlides(10)
                .type(Story.StoryType.NARRATIVE)
                .isFeatured(false)
                .build()
        );
        
        storyRepository.saveAll(stories);
    }
    
    private String createSampleStoryContent(String theme) {
        // In production, this would be proper JSON structure
        return switch (theme) {
            case "coffee" -> """
                {
                  "slides": [
                    {"text": "Sarah walks into a busy coffee shop.", "image": "coffee1.jpg"},
                    {"text": "She approaches the counter and looks at the menu.", "image": "coffee2.jpg"},
                    {"text": "'I'd like a large coffee, please,' she says.", "image": "coffee3.jpg", "question": {"text": "What size coffee did Sarah order?", "options": ["Small", "Medium", "Large"], "correct": "Large"}},
                    {"text": "The barista smiles and takes her order.", "image": "coffee4.jpg"},
                    {"text": "Sarah pays and waits for her coffee.", "image": "coffee5.jpg"}
                  ]
                }
                """;
            case "restaurant" -> """
                {
                  "slides": [
                    {"text": "Tom and Lisa enter an elegant restaurant.", "image": "rest1.jpg"},
                    {"text": "The waiter shows them to their table.", "image": "rest2.jpg"},
                    {"text": "'What would you recommend?' asks Tom.", "image": "rest3.jpg"},
                    {"text": "'Our pasta is excellent tonight,' replies the waiter.", "image": "rest4.jpg", "question": {"text": "What did the waiter recommend?", "options": ["Pizza", "Pasta", "Salad"], "correct": "Pasta"}},
                    {"text": "They order pasta and enjoy their meal.", "image": "rest5.jpg"},
                    {"text": "Tom asks for the check.", "image": "rest6.jpg"},
                    {"text": "They leave a tip and say goodbye.", "image": "rest7.jpg"}
                  ]
                }
                """;
            case "familia" -> """
                {
                  "slides": [
                    {"text": "María vive con su familia en Madrid.", "image": "fam1.jpg"},
                    {"text": "Su padre trabaja en una oficina.", "image": "fam2.jpg"},
                    {"text": "Su madre es profesora de español.", "image": "fam3.jpg", "question": {"text": "¿Qué hace la madre de María?", "options": ["Doctora", "Profesora", "Enfermera"], "correct": "Profesora"}},
                    {"text": "María tiene un hermano menor.", "image": "fam4.jpg"},
                    {"text": "Ellos cenan juntos todas las noches.", "image": "fam5.jpg"},
                    {"text": "Es una familia muy unida.", "image": "fam6.jpg"}
                  ]
                }
                """;
            default -> """
                {
                  "slides": [
                    {"text": "Sample story content.", "image": "sample.jpg"},
                    {"text": "This is a demonstration story.", "image": "sample2.jpg"}
                  ]
                }
                """;
        };
    }
    
    private void initializeAudio() {
        List<Language> languages = languageRepository.findAll();
        if (languages.isEmpty()) return;
        
        Language english = languages.stream()
            .filter(l -> "en".equals(l.getCode()))
            .findFirst()
            .orElse(languages.get(0));
            
        Language spanish = languages.stream()
            .filter(l -> "es".equals(l.getCode()))
            .findFirst()
            .orElse(languages.get(0));
        
        List<Audio> audioSamples = Arrays.asList(
            Audio.builder()
                .text("Hello, how are you?")
                .language(english)
                .type(Audio.AudioType.SENTENCE_PRONUNCIATION)
                .audioUrl("/audio/samples/hello-how-are-you.mp3")
                .duration(3)
                .speaker("native_female")
                .phonetics("/həˈloʊ haʊ ɑr ju/")
                .build(),
                
            Audio.builder()
                .text("Good morning")
                .language(english)
                .type(Audio.AudioType.WORD_PRONUNCIATION)
                .audioUrl("/audio/samples/good-morning.mp3")
                .duration(2)
                .speaker("native_male")
                .phonetics("/ɡʊd ˈmɔrnɪŋ/")
                .build(),
                
            Audio.builder()
                .text("I would like a coffee, please")
                .language(english)
                .type(Audio.AudioType.CONVERSATION_SNIPPET)
                .audioUrl("/audio/samples/coffee-order.mp3")
                .duration(4)
                .speaker("native_female")
                .phonetics("/aɪ wʊd laɪk ə ˈkɔfi pliz/")
                .build(),
                
            Audio.builder()
                .text("Hola, ¿cómo estás?")
                .language(spanish)
                .type(Audio.AudioType.SENTENCE_PRONUNCIATION)
                .audioUrl("/audio/samples/hola-como-estas.mp3")
                .duration(3)
                .speaker("native_male")
                .phonetics("/ˈola ˈkomo esˈtas/")
                .build(),
                
            Audio.builder()
                .text("Buenos días")
                .language(spanish)
                .type(Audio.AudioType.WORD_PRONUNCIATION)
                .audioUrl("/audio/samples/buenos-dias.mp3")
                .duration(2)
                .speaker("native_female")
                .phonetics("/ˈbwenos ˈdias/")
                .build()
        );
        
        audioRepository.saveAll(audioSamples);
    }
    
    private void updateExercisesWithNewTypes() {
        List<Exercise> exercises = exerciseRepository.findAll();
        if (exercises.isEmpty()) return;
        
        // Update first few exercises with new types for demonstration
        for (int i = 0; i < Math.min(5, exercises.size()); i++) {
            Exercise exercise = exercises.get(i);
            
            switch (i % 4) {
                case 0 -> {
                    exercise.setType(Exercise.ExerciseType.LISTENING);
                    exercise.setHasAudio(true);
                    exercise.setQuestion("Listen and type what you hear");
                    exercise.setInstruction("Click play and type the sentence you hear");
                }
                case 1 -> {
                    exercise.setType(Exercise.ExerciseType.SPEAKING);
                    exercise.setRequiresSpeaking(true);
                    exercise.setQuestion("Pronounce this sentence correctly");
                    exercise.setInstruction("Click record and speak the sentence");
                }
                case 2 -> {
                    exercise.setType(Exercise.ExerciseType.SENTENCE_BUILDING);
                    exercise.setQuestion("Arrange these words to form a sentence");
                    exercise.setInstruction("Drag and drop the words in the correct order");
                }
                case 3 -> {
                    exercise.setType(Exercise.ExerciseType.PRONUNCIATION_PRACTICE);
                    exercise.setRequiresSpeaking(true);
                    exercise.setHasAudio(true);
                    exercise.setQuestion("Listen and repeat");
                    exercise.setInstruction("Listen to the pronunciation and repeat it");
                }
            }
            
            exerciseRepository.save(exercise);
        }
    }
}
