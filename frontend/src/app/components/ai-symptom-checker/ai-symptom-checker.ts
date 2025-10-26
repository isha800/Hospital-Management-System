import { Component, NgZone } from '@angular/core';
import { AiService } from '../../services/ai-service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-ai-symptom-checker',
  imports: [CommonModule,FormsModule],
  templateUrl: './ai-symptom-checker.html',
  styleUrl: './ai-symptom-checker.css'
})
export class AiSymptomChecker {
symptoms = '';
  result: any = null;
  isLoading = false;
  errorMessage = '';
  isListening = false;
  recognition: any;

  constructor(private aiService: AiService, private ngZone: NgZone) {}

  // 🧠 Analyze Symptoms
  analyzeSymptoms(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.result = null;

    this.aiService.analyzeSymptoms(this.symptoms).subscribe({
      next: (response) => {
        this.result = response;
        this.isLoading = false;
        this.speakResult(response); // 🗣️ Speak AI Output
      },
      error: () => {
        this.errorMessage = 'Unable to analyze symptoms right now.';
        this.isLoading = false;
      }
    });
  }

  // 🎙️ Voice Input Logic
  startVoiceRecognition(): void {
    const SpeechRecognition =
      (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;

    if (!SpeechRecognition) {
      alert('Voice recognition is not supported in your browser.');
      return;
    }

    this.recognition = new SpeechRecognition();
    this.recognition.lang = 'en-IN';
    this.recognition.interimResults = false;

    this.recognition.onstart = () => {
      this.ngZone.run(() => (this.isListening = true));
    };

    this.recognition.onresult = (event: any) => {
      const transcript = event.results[0][0].transcript;
      this.ngZone.run(() => {
        this.symptoms = this.symptoms
          ? `${this.symptoms}, ${transcript}`
          : transcript;
      });
    };

    this.recognition.onend = () => {
      this.ngZone.run(() => (this.isListening = false));
    };

    this.recognition.onerror = () => {
      this.ngZone.run(() => (this.isListening = false));
    };

    this.recognition.start();
  }

  // 🔊 Text-to-Speech (AI Voice Output)
  speakResult(response: any): void {
    if (!window.speechSynthesis) {
      alert('Text-to-speech is not supported in your browser.');
      return;
    }

    const synth = window.speechSynthesis;
    synth.cancel();

    let text = `Based on your symptoms, possible conditions are: ${response.conditions.join(
      ', '
    )}. Risk level is ${response.riskLevel}. ${response.visitAdvice}. Suggested doctor: ${
      response.suggestedDoctor
    }. Advice: ${response.advice}`;

    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = 'en-IN';
    utterance.rate = 0.95;
    utterance.pitch = 1.05;
    utterance.volume = 1;

    const voices = synth.getVoices();
    utterance.voice =
      voices.find((v) => v.name.includes('Female') || v.name.includes('Google')) ||
      voices[0];

    synth.speak(utterance);
  }
}
