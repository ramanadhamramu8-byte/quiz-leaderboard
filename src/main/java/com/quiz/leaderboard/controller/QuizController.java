package com.quiz.leaderboard.controller;

import com.quiz.leaderboard.model.LeaderboardEntry;
import com.quiz.leaderboard.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
public class QuizController {

    @Autowired
    private QuizService quizService;

    @GetMapping("/run")
    public Object runQuiz() throws InterruptedException {

        String regNo = "RA2311030020032";

        List<LeaderboardEntry> leaderboard = quizService.processQuiz(regNo);

        // prepare body for submission
        Map<String, Object> body = new HashMap<>();
        body.put("regNo", regNo);
        body.put("leaderboard", leaderboard);

        // OPTIONAL: submit to API
        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/submit";

            Object apiResponse = restTemplate.postForObject(url, body, Object.class);

            // return both (best for viva/exam)
            Map<String, Object> result = new HashMap<>();
            result.put("totalPolls", 10);
            result.put("leaderboard", leaderboard);
            result.put("apiResponse", apiResponse);

            return result;

        } catch (Exception e) {
            // if submit fails, still return leaderboard
            Map<String, Object> result = new HashMap<>();
            result.put("totalPolls", 10);
            result.put("leaderboard", leaderboard);
            return result;
        }
    }
}