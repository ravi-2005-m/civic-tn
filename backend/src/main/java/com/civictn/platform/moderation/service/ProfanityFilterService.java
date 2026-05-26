package com.civictn.platform.moderation.service;

import com.civictn.platform.common.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight profanity filter for Civic TN content.
 * Maintains an in-memory set of disallowed terms (English + Tamil transliteration).
 * Performs case-insensitive whole-word matching via regex word boundaries.
 */
@Service
@Slf4j
public class ProfanityFilterService {

    private static final Set<String> BLOCKLIST = Set.of(
            // English
            "fuck", "shit", "asshole", "bitch", "bastard", "dick", "pussy",
            "cunt", "slut", "whore", "fag", "retard", "nigger", "motherfucker",
            "cock", "douche",
            // Tamil transliteration (commonly used profanity tokens)
            "punda", "pundai", "thevdiya", "thevadiya", "ommala", "kena",
            "myre", "loosu", "naaye", "soothu", "kuthi", "otha", "ootha",
            "thayoli", "kunju"
    );

    private final Pattern compiled;

    public ProfanityFilterService() {
        // Build a single case-insensitive regex with word boundaries:  \b(word1|word2|...)\b
        String joined = String.join("|", BLOCKLIST.stream().map(Pattern::quote).toList());
        this.compiled = Pattern.compile("\\b(" + joined + ")\\b", Pattern.CASE_INSENSITIVE);
    }

    /**
     * True if the supplied text contains any blocked token (case-insensitive, word-bounded).
     */
    public boolean containsProfanity(String text) {
        if (text == null || text.isBlank()) return false;
        return compiled.matcher(text).find();
    }

    /**
     * Returns a copy of {@code text} with each matched token replaced by asterisks of the same length.
     */
    public String maskProfanity(String text) {
        if (text == null || text.isBlank()) return text;
        Matcher m = compiled.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, "*".repeat(m.group().length()));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /**
     * Guard helper for write paths. Throws {@link ApiException#badRequest(String)} if the text
     * contains any blocked token. Callers should invoke before persisting user-generated content.
     */
    public void assertClean(String text) {
        if (containsProfanity(text)) {
            log.warn("Profanity filter blocked submission (length={})", text == null ? 0 : text.length());
            throw ApiException.badRequest("Content violates community guidelines");
        }
    }
}
