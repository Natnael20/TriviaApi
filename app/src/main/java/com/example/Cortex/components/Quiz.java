package com.example.Cortex.components;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.Cortex.R;
import com.example.Cortex.ResultActivity;
import com.example.Cortex.components.core.EdgeLightningView;
import com.example.Cortex.listener.QuizListener;
import com.example.Cortex.manager.EdgeLightningManager;
import com.example.Cortex.manager.QuizManager;
import com.example.Cortex.model.Question;
import com.example.Cortex.model.QuizSession;
import com.example.Cortex.util.AnimationUtils;
import com.example.Cortex.util.Constants;
import com.example.Cortex.util.ScoreCalculator;
import com.example.Cortex.Enum.Event;
import java.util.Locale;
import java.util.List;

/**
 * Component that manages the Quiz screen UI.
 * @author Natnael Yonas Weldetensae
 */
public class Quiz implements QuizListener {

    private final Activity activity;
    private final QuizManager quizManager = new QuizManager();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextView scoreTextView;
    private TextView timerTextView;
    private TextView streakTextView;
    private ProgressBar progressBar;
    private TextView progressTextView;
    private TextView categoryTextView;
    private TextView difficultyTextView;
    private TextView questionTextView;
    private LinearLayout answersContainer;
    private TextView nextButton;
    
    private EdgeLightningView edgeLightningView;
    private EdgeLightningManager lightning;

    private boolean answered = false;
    private int secondsLeft = Constants.TIME_PER_QUESTION_SECONDS;
    private int lastDisplayedScore = 0;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            secondsLeft--;
            updateTimerDisplay();

            if (secondsLeft <= 0) {
                onTimeUp();
            } else {
                handler.postDelayed(this, Constants.TIMER_TICK_MS);
            }
        }
    };

    public Quiz(Activity activity) {
        this.activity = activity;
    }

    /**
     * Starts the quiz with the given setup values.
     */
    public void start(String amountLabel, String category, String difficulty, String type) {
        lastDisplayedScore = 0;
        initializeViews();
        quizManager.setListener(this);
        quizManager.start(amountLabel, category, difficulty, type);
    }

    /**
     * Initializes the quiz screen views and attaches the next-button behavior.
     */
    private void initializeViews() {
        scoreTextView = activity.findViewById(R.id.scoreTextView);
        timerTextView = activity.findViewById(R.id.timerTextView);
        streakTextView = activity.findViewById(R.id.streakTextView);
        progressBar = activity.findViewById(R.id.progressBar);
        progressTextView = activity.findViewById(R.id.progressTextView);
        categoryTextView = activity.findViewById(R.id.categoryTextView);
        difficultyTextView = activity.findViewById(R.id.difficultyTextView);
        questionTextView = activity.findViewById(R.id.questionTextView);
        answersContainer = activity.findViewById(R.id.answersContainer);
        nextButton = activity.findViewById(R.id.nextButton);
        edgeLightningView = activity.findViewById(R.id.edgeLightningView);
        
        lightning = EdgeLightningManager.getInstance(activity);
        nextButton.setOnClickListener(v -> goToNextQuestion());
        edgeLightningView.setState(Event.NEUTRAL);
    }

    /**
     * Updates the UI for the newly loaded question and starts its countdown.
     *
     * @param question the question to display
     * @param number the current question number
     * @param total the total number of questions in the quiz
     */
    @Override 
    public void onQuestionReady(Question question, int number, int total) {
        progressTextView.setText(number + " / " + total);
        categoryTextView.setText(question.getCategory().toUpperCase());
        difficultyTextView.setText(applyDifficultyColor(question.getDifficulty()));
        questionTextView.setText(question.getQuestion());
        progressBar.setProgress(quizManager.calculateProgress(number, total));
        updateScoreAndStreak();

        answered = false;
        buildAnswerButtons(question);
        startTimer();
        edgeLightningView.setState(Event.NEW_QUESTION);
    }
    
    /**
     * Releases timer and quiz resources when the quiz is no longer active.
     */
    public void shutdown() {
        stopTimer();
        quizManager.shutdown();
    }

    /**
     * Refreshes the score and streak text shown in the header.
     */
    private void updateScoreAndStreak() {
        QuizSession session = quizManager.getSession();
        if (session == null) return;

        int target = session.getScore();
        if (target != lastDisplayedScore) {
            AnimationUtils.animateCount(scoreTextView, lastDisplayedScore, target, " pts");
            lastDisplayedScore = target;
        }

        int streak = session.getStreak();
        streakTextView.setText(ScoreCalculator.multiplierLabel(streak));

        if (streak > 0) {
            streakTextView.setTextColor(ContextCompat.getColor(activity, R.color.warning));
        } else {
            streakTextView.setTextColor(ContextCompat.getColor(activity, R.color.text_secondary));
        }
    }

    /* =============== Timer helper methods =============== */
    /**
     * Starts or restarts the countdown timer for the current question.
     * Resets the remaining time and schedules the periodic tick updates.
     */
    private void startTimer() {
        stopTimer();
        secondsLeft = Constants.TIME_PER_QUESTION_SECONDS;
        updateTimerDisplay();
        handler.postDelayed(timerRunnable, Constants.TIMER_TICK_MS);
    }

    /** Handles a timed-out question. */
    private void onTimeUp() {
        if (answered) {
            return;
        } 
        answered = true;

        quizManager.checkAnswer("");
        updateScoreAndStreak();

        Question current = quizManager.getCurrentQuestion();
        if (current != null) highlightAnswers(current, null);

        edgeLightningView.setState(Event.TIME_UP);
    }

    /**
     * Stops the active timer runnable so the question countdown is paused.
     */
    private void stopTimer() {
        handler.removeCallbacks(timerRunnable);
    }

    // ============ Answer Buttons ============
    /**
     * Builds the answer option views for the current question.
     *
     * @param question the active question whose possible answers should be rendered
     */
    private void buildAnswerButtons(Question question) {
        answersContainer.removeAllViews();

        List<String> answers = question.getAllAnswers();
        
        for (String answer : answers) {
            answersContainer.addView(createAnswerView(answer, question));
        }
    }

    /**
     * Creates a single clickable answer option view.
     *
     * @param answer the answer text displayed to the user
     * @param question the question this answer belongs to
     * @return the configured TextView for the answer option
     */
    private TextView createAnswerView(String answer, Question question) {
        TextView tv = new TextView(activity);
        tv.setText(answer);
        tv.setTextColor(ContextCompat.getColor(activity, R.color.text_primary));
        tv.setTextSize(16f);
        tv.setPadding(48, 32, 48, 32);
        tv.setBackgroundResource(R.drawable.answer_option_bg);
        tv.setClickable(true);
        tv.setFocusable(true);
        tv.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 12);
        tv.setLayoutParams(params);

        tv.setOnClickListener(v -> handleAnswerClick(tv, answer, question));
        return tv;
    }

    /**
     * Handles a user selecting an answer and updates the quiz state.
     *
     * @param clicked the view representing the selected answer
     * @param answer the chosen answer text
     * @param question the question being answered
     */
    private void handleAnswerClick(TextView clicked, String answer, Question question) {
        if (answered) return;
        answered = true;
        stopTimer();

        boolean isCorrect = quizManager.checkAnswer(answer);
        updateScoreAndStreak();
        highlightAnswers(question, clicked);

        edgeLightningView.setState(isCorrect ? Event.CORRECT : Event.WRONG);
    }

    /**
     * Highlights the correct answer and marks the user's 
     * selection when the question is resolved.
     *
     * @param question the current question
     * @param clicked the clicked answer view, or null when the question timed out
     */
    private void highlightAnswers(Question question, TextView clicked) {
        for (int i = 0; i < answersContainer.getChildCount(); i++) {
            TextView child = (TextView) answersContainer.getChildAt(i);
            String text = child.getText().toString();

            if (text.equals(question.getCorrectAnswer())) {
                child.setBackgroundResource(R.drawable.answer_correct_bg);
            } else if (child == clicked) {
                child.setBackgroundResource(R.drawable.answer_wrong_bg);
            }

            child.setClickable(false);
            child.setFocusable(false);
        }
    }

    /**
     * this method takes the user to the next question
     */
    private void goToNextQuestion() {
        stopTimer(); //it resets the timer
        Question next = quizManager.nextQuestion(); //next question is being called from the quizManager class

        if (next == null) {
            openResultScreen(); //if the questions are completed, the result screen comes up
        }
    }  

    /**
     * Normalizes the difficulty label and applies the matching 
     * color to the difficulty text.
     *
     * @param difficulty the raw difficulty string from the question
     * @return the normalized uppercase difficulty value
     */
    private String applyDifficultyColor(String difficulty) {
        String level = difficulty.trim().toLowerCase();
        int color;
        switch (level) {
            case Constants.DIFFICULTY_EASY:
                color = ContextCompat.getColor(activity, R.color.success);
                break;
            case Constants.DIFFICULTY_MEDIUM:
                color = ContextCompat.getColor(activity, R.color.warning);
                break;
            case Constants.DIFFICULTY_HARD:
                color = ContextCompat.getColor(activity, R.color.error);
                break;
            default:
                color = ContextCompat.getColor(activity, R.color.text_secondary);
                break;
        }

        difficultyTextView.setTextColor(color);
        return level.toUpperCase();
    }


    /**
     * Updates the timer label text and adjusts its color based on the remaining time.
     * The timer changes to danger or warning colors when time is running low.
     */
    private void updateTimerDisplay() {
        timerTextView.setText(String.valueOf(secondsLeft));

        int color;
        if (secondsLeft <= Constants.TIMER_DANGER_SECONDS) {
            color = ContextCompat.getColor(activity, R.color.error);
        } else if (secondsLeft <= Constants.TIMER_WARNING_SECONDS) {
            color = ContextCompat.getColor(activity, R.color.warning);
        } else {
            color = ContextCompat.getColor(activity, R.color.text_primary);
        }
        timerTextView.setTextColor(color);
    }

    /**
     * Launches the results screen and passes the quiz session summary and
     * selected quiz options back to the result activity.
     */
    private void openResultScreen() {
        QuizSession session = quizManager.getSession();

        Intent intent = new Intent(activity, ResultActivity.class);
        intent.putExtra(Constants.EXTRA_SCORE, session.getScore());
        intent.putExtra(Constants.EXTRA_CORRECT, session.getCorrectCount());
        intent.putExtra(Constants.EXTRA_WRONG, session.getWrongCount());
        intent.putExtra(Constants.EXTRA_BEST_STREAK, session.getBestStreak());
        intent.putExtra(Constants.EXTRA_ACCURACY, quizManager.getAccuracy()); 
        intent.putExtra(Constants.EXTRA_TOTAL, session.getTotalQuestions());

        intent.putExtra(Constants.EXTRA_AMOUNT,
            activity.getIntent().getStringExtra(Constants.EXTRA_AMOUNT));
        intent.putExtra(Constants.EXTRA_CATEGORY,
            activity.getIntent().getStringExtra(Constants.EXTRA_CATEGORY));
        intent.putExtra(Constants.EXTRA_DIFFICULTY,
            activity.getIntent().getStringExtra(Constants.EXTRA_DIFFICULTY));
        intent.putExtra(Constants.EXTRA_TYPE,
            activity.getIntent().getStringExtra(Constants.EXTRA_TYPE));

        activity.startActivity(intent);
        activity.finish();
    }
}