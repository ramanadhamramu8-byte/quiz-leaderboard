package com.quiz.leaderboard.service;

import com.quiz.leaderboard.model.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class QuizService {

    private final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";

    public List<LeaderboardEntry> processQuiz(String regNo) throws InterruptedException {

        RestTemplate restTemplate = new RestTemplate();

        Set<String> uniqueKeys = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        // ✅ EXACTLY 10 POLLS
        for (int i = 0; i < 10; i++) {

            try {
                String url = BASE_URL + "/quiz/messages?regNo=" + regNo + "&poll=" + i;

                ApiResponse response = restTemplate.getForObject(url, ApiResponse.class);

                if (response == null || response.events == null) continue;

                for (Event event : response.events) {

                    String key = event.roundId + "_" + event.participant;

                    if (!uniqueKeys.contains(key)) {
                        uniqueKeys.add(key);

                        scores.put(
                            event.participant,
                            scores.getOrDefault(event.participant, 0) + event.score
                        );
                    }
                }

            } catch (Exception e) {
                System.out.println("API failed for poll " + i);
            }

            // small delay (safe)
            Thread.sleep(1000);
        }

        // convert to leaderboard list
        List<LeaderboardEntry> leaderboard = new ArrayList<>();

        for (String p : scores.keySet()) {
            leaderboard.add(new LeaderboardEntry(p, scores.get(p)));
        }

        // sort descending
        leaderboard.sort((a, b) -> b.totalScore - a.totalScore);

        return leaderboard;
    }
}