import * as Speech from 'expo-speech';
import * as Audio from 'expo-av';

export interface SpeechOptions {
  language?: string;
  pitch?: number;
  rate?: number;
  volume?: number;
}

export interface AudioRecordingOptions {
  quality?: Audio.RecordingQuality;
  sampleRate?: number;
  numberOfChannels?: number;
  bitRate?: number;
}

class SpeechService {
  private recording: Audio.Recording | null = null;
  private isRecording = false;

  // Text-to-Speech
  async speak(text: string, options: SpeechOptions = {}): Promise<void> {
    const defaultOptions: SpeechOptions = {
      language: 'vi-VN', // Tiếng Việt mặc định
      pitch: 1.0,
      rate: 0.75,
      volume: 1.0,
      ...options,
    };

    try {
      await Speech.speak(text, defaultOptions);
    } catch (error) {
      console.error('Speech error:', error);
      throw error;
    }
  }

  // Dừng nói
  async stopSpeaking(): Promise<void> {
    try {
      await Speech.stop();
    } catch (error) {
      console.error('Stop speech error:', error);
    }
  }

  // Kiểm tra xem có đang nói không
  isSpeaking(): boolean {
    return Speech.isSpeakingAsync();
  }

  // Bắt đầu ghi âm
  async startRecording(options: AudioRecordingOptions = {}): Promise<void> {
    try {
      // Yêu cầu quyền truy cập microphone
      const permission = await Audio.requestPermissionsAsync();
      if (permission.status !== 'granted') {
        throw new Error('Microphone permission not granted');
      }

      // Cấu hình audio
      await Audio.setAudioModeAsync({
        allowsRecordingIOS: true,
        playsInSilentModeIOS: true,
        shouldDuckAndroid: true,
        staysActiveInBackground: false,
        playThroughEarpieceAndroid: false,
      });

      const defaultOptions: AudioRecordingOptions = {
        quality: Audio.RecordingQuality.HIGH,
        sampleRate: 44100,
        numberOfChannels: 1,
        bitRate: 128000,
        ...options,
      };

      this.recording = new Audio.Recording();
      await this.recording.prepareToRecordAsync(defaultOptions);
      await this.recording.startAsync();
      this.isRecording = true;

      console.log('Recording started');
    } catch (error) {
      console.error('Start recording error:', error);
      throw error;
    }
  }

  // Dừng ghi âm
  async stopRecording(): Promise<string | null> {
    if (!this.recording || !this.isRecording) {
      return null;
    }

    try {
      await this.recording.stopAndUnloadAsync();
      this.isRecording = false;

      const uri = this.recording.getURI();
      this.recording = null;

      console.log('Recording stopped, URI:', uri);
      return uri;
    } catch (error) {
      console.error('Stop recording error:', error);
      throw error;
    }
  }

  // Phát audio file
  async playAudio(uri: string): Promise<void> {
    try {
      const { sound } = await Audio.Sound.createAsync({ uri });
      await sound.playAsync();
    } catch (error) {
      console.error('Play audio error:', error);
      throw error;
    }
  }

  // Kiểm tra trạng thái ghi âm
  getRecordingStatus(): boolean {
    return this.isRecording;
  }

  // Lấy thông tin về ngôn ngữ được hỗ trợ
  getSupportedLanguages(): string[] {
    return [
      'vi-VN', // Tiếng Việt
      'en-US', // Tiếng Anh (Mỹ)
      'en-GB', // Tiếng Anh (Anh)
      'fr-FR', // Tiếng Pháp
      'de-DE', // Tiếng Đức
      'es-ES', // Tiếng Tây Ban Nha
      'it-IT', // Tiếng Ý
      'pt-BR', // Tiếng Bồ Đào Nha (Brazil)
      'ru-RU', // Tiếng Nga
      'ja-JP', // Tiếng Nhật
      'ko-KR', // Tiếng Hàn
      'zh-CN', // Tiếng Trung (Giản thể)
      'zh-TW', // Tiếng Trung (Phồn thể)
      'ar-SA', // Tiếng Ả Rập
      'hi-IN', // Tiếng Hindi
    ];
  }

  // Chuyển đổi ngôn ngữ sang mã ISO
  getLanguageCode(language: string): string {
    const languageMap: { [key: string]: string } = {
      'vietnamese': 'vi-VN',
      'english': 'en-US',
      'french': 'fr-FR',
      'german': 'de-DE',
      'spanish': 'es-ES',
      'italian': 'it-IT',
      'portuguese': 'pt-BR',
      'russian': 'ru-RU',
      'japanese': 'ja-JP',
      'korean': 'ko-KR',
      'chinese': 'zh-CN',
      'arabic': 'ar-SA',
      'hindi': 'hi-IN',
    };

    return languageMap[language.toLowerCase()] || 'vi-VN';
  }

  // Dọn dẹp tài nguyên
  async cleanup(): Promise<void> {
    if (this.recording) {
      try {
        await this.recording.stopAndUnloadAsync();
      } catch (error) {
        console.error('Cleanup recording error:', error);
      }
      this.recording = null;
    }
    this.isRecording = false;
  }
}

export const speechService = new SpeechService();
export default speechService;
