package com.baccalaureate.service;

import com.baccalaureate.model.ValidationResult;
import com.baccalaureate.repository.ValidatedWordRepository;
import com.baccalaureate.util.HttpClient;
// Imports removed
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WordValidationService {
    private static final String DICTIONARY_API = "https://api.dictionaryapi.dev/api/v2/entries/en/";
    private final ValidatedWordRepository wordRepository;
    private final ExecutorService executorService;

    public WordValidationService(ValidatedWordRepository wordRepository) {
        this.wordRepository = wordRepository;
        this.executorService = Executors.newCachedThreadPool();
    }

    public CompletableFuture<ValidationResult> validateWordAsync(String word, String category) {
        return CompletableFuture.supplyAsync(() -> validateWord(word, category), executorService);
    }

    public ValidationResult validateWord(String word, String category) {
        if (word == null || word.trim().isEmpty()) {
            return new ValidationResult(false, "Word cannot be empty");
        }

        // Check local cache first
        if (wordRepository.wordExists(word, category)) {
            return new ValidationResult(true, "Word found in local dictionary");
        }

        // If not in cache, check external API
        try {
            String response = HttpClient.get(DICTIONARY_API + word.toLowerCase());
            boolean isValid = isWordValidInApiResponse(response);

            if (isValid) {
                // Cache the valid word
                wordRepository.saveWord(word, category, "en");
                return new ValidationResult(true, "Word is valid");
            } else {
                return new ValidationResult(false, "Word not found in dictionary");
            }
        } catch (Exception e) {
            return new ValidationResult(false, "Error validating word: " + e.getMessage());
        }
    }

    private boolean isWordValidInApiResponse(String jsonResponse) {
        if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
            return false;
        }
        try {
            // Parse the JSON response to check if the word exists
            // Parse the JSON response to check if the word exists
            return jsonResponse.contains("\"word\"") && jsonResponse.contains("\"meanings\"");
        } catch (Exception e) {
            return false;
        }
    }

    public void shutdown() {
        executorService.shutdown();
    }
}
