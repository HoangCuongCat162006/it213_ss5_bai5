package com.example.it213_ss5_bai5.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChatMemoryService {
    private static final Pattern CUSTOMER_ID = Pattern.compile("\\bKH\\d+\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE = Pattern.compile("\\b0\\d{9,10}\\b");
    private final Map<String, StringBuilder> memory = new ConcurrentHashMap<>();

    public void append(String conversationId, String role, String content) {
        memory.computeIfAbsent(conversationId, ignored -> new StringBuilder())
                .append(role).append(": ").append(content).append("\n");
    }

    public String getCustomerId(String conversationId) {
        String text = memory.getOrDefault(conversationId, new StringBuilder()).toString();
        Matcher id = CUSTOMER_ID.matcher(text);
        if (id.find()) return id.group().toUpperCase();
        return null;
    }

    public String getPhoneNumber(String conversationId) {
        Matcher phone = PHONE.matcher(memory.getOrDefault(conversationId, new StringBuilder()));
        return phone.find() ? phone.group() : null;
    }

    public String history(String conversationId) { return memory.getOrDefault(conversationId, new StringBuilder()).toString(); }
}
