package com.example.Cortex.listener;

import com.example.Cortex.model.Question;

/**
 * Listener for quiz events.
 * @author Natnael Yonas Weldetensae
 */
public interface QuizListener {
    /**
     * Called when a question is ready to be displayed.
     *
     * @param question the question to display
     * @param number the current question number
     * @param total the total number of questions
     */
    void onQuestionReady(Question question, int number, int total);
}