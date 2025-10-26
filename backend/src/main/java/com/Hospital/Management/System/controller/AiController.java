package com.Hospital.Management.System.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:4200")
public class AiController {

    /**
     * 🤖 Analyze symptoms and provide smart health insights
     */
    @PostMapping("/analyze-symptoms")
    public ResponseEntity<Map<String, Object>> analyzeSymptoms(@RequestBody Map<String, String> body) {
        String symptoms = body.get("symptoms");
        if (symptoms == null || symptoms.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "No symptoms provided."));
        }

        symptoms = symptoms.toLowerCase();

        // 🔹 Base result fields
        List<String> conditions = new ArrayList<>();
        List<String> medicines = new ArrayList<>();
        String riskLevel = "Low";
        String visitAdvice = "No immediate visit required";
        String suggestedDoctor = "General Physician";
        String advice = "Maintain hydration, rest, and monitor your condition.";

        // 🧩 --- Symptom Rules Library ---

        // 🔹 Fever / Viral / Flu
        if (containsAny(symptoms, "fever", "temperature", "flu", "chills")) {
            conditions.add("Viral Fever");
            conditions.add("Flu");
            medicines.add("Paracetamol");
            medicines.add("Rest and fluids");
            visitAdvice = "Consult a doctor if fever persists beyond 3 days";
            suggestedDoctor = "General Physician";
            riskLevel = "Low";
        }

        // 🔹 Cold / Cough / Sore Throat
        if (containsAny(symptoms, "cold", "cough", "throat", "sneeze")) {
            conditions.add("Common Cold");
            medicines.add("Cough Syrup");
            medicines.add("Steam Inhalation");
            advice = "Avoid cold drinks and rest in a warm environment.";
        }

        // 🔹 Chest Pain / Shortness of Breath
        if (containsAny(symptoms, "chest", "breath", "breathing", "pressure", "tightness")) {
            conditions.add("Heart Disease");
            conditions.add("Pneumonia");
            suggestedDoctor = "Cardiologist or Pulmonologist";
            medicines.add("Consult doctor before taking medicines");
            visitAdvice = "Seek emergency medical care immediately";
            riskLevel = "High";
            advice = "Go to emergency room immediately.";
        }

        // 🔹 Headache / Dizziness / Migraine
        if (containsAny(symptoms, "headache", "dizzy", "migraine", "pain in head")) {
            conditions.add("Migraine");
            medicines.add("Pain Reliever (Ibuprofen)");
            riskLevel = "Medium";
            visitAdvice = "Visit doctor if pain continues for more than 2 days";
        }

        // 🔹 Stomach Ache / Nausea / Vomiting / Diarrhea
        if (containsAny(symptoms, "stomach", "nausea", "vomit", "diarrhea", "gas", "pain in abdomen")) {
            conditions.add("Food Poisoning");
            conditions.add("Gastroenteritis");
            medicines.add("ORS Solution");
            medicines.add("Antacid");
            suggestedDoctor = "Gastroenterologist";
            riskLevel = "Medium";
            advice = "Avoid spicy or oily foods and drink clean water.";
        }

        // 🔹 Chest Cough / Mucus / Breathing Difficulty
        if (containsAny(symptoms, "phlegm", "mucus", "breathing problem")) {
            conditions.add("Bronchitis");
            suggestedDoctor = "Pulmonologist";
            medicines.add("Expectorant Cough Syrup");
            riskLevel = "Medium";
        }

        // 🔹 Back / Joint Pain / Arthritis
        if (containsAny(symptoms, "back pain", "joint", "knee", "shoulder")) {
            conditions.add("Arthritis");
            conditions.add("Muscle Strain");
            suggestedDoctor = "Orthopedic";
            medicines.add("Pain Reliever");
            advice = "Do gentle exercise and avoid lifting heavy objects.";
        }

        // 🔹 Skin Problems
        if (containsAny(symptoms, "rash", "itching", "pimples", "allergy")) {
            conditions.add("Skin Allergy");
            conditions.add("Dermatitis");
            suggestedDoctor = "Dermatologist";
            medicines.add("Antihistamine");
            riskLevel = "Low";
            advice = "Apply soothing lotion and avoid allergens.";
        }

        // 🔹 Diabetes / Fatigue / Thirst / Urination
        if (containsAny(symptoms, "sugar", "fatigue", "thirst", "urination")) {
            conditions.add("Diabetes");
            suggestedDoctor = "Endocrinologist";
            medicines.add("Consult doctor for insulin dosage");
            riskLevel = "High";
            advice = "Maintain sugar-free diet and regular glucose monitoring.";
        }

        // 🔹 High Blood Pressure
        if (containsAny(symptoms, "bp", "pressure", "dizzy", "tired")) {
            conditions.add("Hypertension");
            suggestedDoctor = "Cardiologist";
            medicines.add("BP Medicine (as prescribed)");
            riskLevel = "Medium";
            advice = "Avoid salt, caffeine, and stress.";
        }

        // 🔹 Depression / Anxiety / Sleep Issues
        if (containsAny(symptoms, "sad", "depress", "sleep", "anxiety", "stress")) {
            conditions.add("Depression");
            conditions.add("Anxiety Disorder");
            suggestedDoctor = "Psychiatrist";
            medicines.add("Antidepressant (doctor prescription required)");
            riskLevel = "Medium";
            advice = "Take rest, meditate, and consult a mental health expert.";
        }

        // 🔹 Eye Pain / Blurred Vision
        if (containsAny(symptoms, "eye", "blur", "vision", "redness")) {
            conditions.add("Eye Infection");
            conditions.add("Conjunctivitis");
            suggestedDoctor = "Ophthalmologist";
            medicines.add("Eye Drops (as prescribed)");
            riskLevel = "Low";
            advice = "Avoid touching eyes and use clean tissues.";
        }

        // 🔹 Throat Pain / Tonsil
        if (containsAny(symptoms, "tonsil", "throat pain", "swallow")) {
            conditions.add("Tonsillitis");
            suggestedDoctor = "ENT Specialist";
            medicines.add("Antibiotic (if prescribed)");
            riskLevel = "Low";
        }

        // 🔹 Kidney / Urine Pain
        if (containsAny(symptoms, "urine pain", "burning", "kidney", "flank pain")) {
            conditions.add("Urinary Tract Infection");
            conditions.add("Kidney Stone");
            suggestedDoctor = "Urologist";
            medicines.add("Antibiotic (doctor prescribed)");
            riskLevel = "Medium";
            advice = "Drink more water and avoid dehydration.";
        }

        // 🩺 Default / Unknown
        if (conditions.isEmpty()) {
            conditions.add("General Fatigue");
            medicines.add("Multivitamin Tablets");
            advice = "Take proper rest and maintain a balanced diet.";
        }

        // ✅ Build Response
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("conditions", conditions);
        response.put("medicines", medicines);
        response.put("visitAdvice", visitAdvice);
        response.put("riskLevel", riskLevel);
        response.put("suggestedDoctor", suggestedDoctor);
        response.put("advice", advice);

        return ResponseEntity.ok(response);
    }

    /**
     * 🔍 Utility method: check if text contains any keywords
     */
    private boolean containsAny(String text, String... keywords) {
        for (String key : keywords) {
            if (text.contains(key)) {
                return true;
            }
        }
        return false;
    }
}