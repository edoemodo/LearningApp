package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.LearnState;
import model.LearningActivity;
import model.PerformanceLog;
import model.Question;
import model.UserProfile;
import persistence.JsonReader;
import persistence.JsonWriter;

@ExcludeFromJacocoGeneratedReport
public class LearnApp {
    private static final String SAVE_FILE = "./data/learn_state.json";
    private final Scanner in;
    private final PerformanceLog log;
    private final UserProfile profile;
    private final ArrayList<Question> questions;

    public LearnApp() {
        this.in = new Scanner(System.in);
        this.log = new PerformanceLog();
        this.profile = new UserProfile();
        this.questions = new ArrayList<>();
        pullQuestions();
    }

    // EFFECTS: welcomes user and calls showMenu 
    // MODIFIES: this
    public void run() {
        boolean running = true;
        System.out.println("Welcome to the Gamified Learning App!");
        while (running) {
            showMenu();
            running = handleChoice(prompt("Choose an option: ").trim());
        }
        System.out.println("Goodbye!");
    }

    // MODIFIES: this
    // EFFECTS: handles one menu selection and returns whether the app should keep
    // running
    private boolean handleChoice(String choice) {
        switch (choice.toLowerCase()) {
            case "1": listCompletedActivities();
                break;
            case "2": showProfile();
                break;
            case "3": browseTopics();
                break;
            case "4": answerAQuestion();
                break;
            case "s": saveState();
                break;
            case "l": loadState();
                break;
            case "q":
                return confirmQuit();
            default:
                System.out.println("Unknown option.");
        }
        return true;
    }

    // EFFECTS: prompts to save before quitting; returns false to end program
    private boolean confirmQuit() {
        String ans = prompt("Save before quitting? (y/N): ").trim();
        if (ans.equalsIgnoreCase("y")) {
            saveState();
        }
        return false;
    }

    // EFFECTS: prints the main menu options
    private void showMenu() {
        System.out.println();
        System.out.println("1) View completed activities");
        System.out.println("2) Show profile (level & XP)");
        System.out.println("3) Browse topics (available in app)");
        System.out.println("4) Answer a question");
        System.out.println("S) Save progress");
        System.out.println("L) Load progress");
        System.out.println("Q) Quit");
    }

    // EFFECTS: prints all completed activities and total XP; if none, prints a
    // message.
    private void listCompletedActivities() {
        List<LearningActivity> all = log.getActivities();
        if (all.isEmpty()) {
            System.out.println("No activities logged yet.");
            return;
        }
        System.out.println("Completed activities:");
        int idx = 1;
        for (LearningActivity a : all) {
            System.out.println(idx + ". [" + a.getTopic() + "] " + a.getTitle()
                    + " | score " + a.getScore() + "/" + a.getMaxScore()
                    + " | diff " + a.getDifficulty()
                    + " | xp " + a.computeEarnedXp());
            idx += 1;
        }
        System.out.println("Total XP: " + log.totalXp());
    }

    // EFFECTS: prints current level/xp and xp to next level
    private void showProfile() {
        System.out.println("Your current level: " + profile.getLevel());
        System.out.println("Current XP: " + profile.getXp());
        System.out.println("XP needed for next level: " + profile.xpToNextLevel());
    }

    // EFFECTS: prints all available topics (unique, case-insensitive) with counts
    private void browseTopics() {
        if (questions.isEmpty()) {
            System.out.println("No topics available.");
            return;
        }

        ArrayList<String> topics = new ArrayList<>();
        for (Question q : questions) {
            String t = q.getTopic();
            if (!containsIgnoreCase(topics, t)) {
                topics.add(t);
            }
        }

        System.out.println("Available topics in the app:");
        for (int i = 0; i < topics.size(); i++) {
            String t = topics.get(i);
            int count = countQuestionsFor(t); // how many questions exist for this topic
            System.out.println((i + 1) + ") " + t + " (" + count + " questions)");
        }
    }

    // EFFECTS: Counts how many questions exist in the bank for a given topic
    private int countQuestionsFor(String topic) {
        int c = 0;
        for (Question q : questions) {
            if (q.getTopic().equalsIgnoreCase(topic)) {
                c++;
            }
        }
        return c;
    }

    // MODIFIES: this (log, profile)
    // EFFECTS: asks one question end-to-end using helper methods (≤25 lines)
    private void answerAQuestion() {
        if (questions.isEmpty()) {
            System.out.println("No questions available.");
            return;
        }
        ArrayList<String> topics = buildTopicList();
        printTopics(topics);
        Question chosen = chooseQuestion(topics);
        showPassageIfAny(chosen);
        int earned = askAndGrade(chosen);
        log.addActivity(chosen);
        profile.gainXp(earned);
        giveFeedback(chosen, earned);
        offerReread(chosen);
    }

    // REQUIRES: none
    // MODIFIES: nothing
    // EFFECTS: builds and returns unique topic list from question bank
    private ArrayList<String> buildTopicList() {
        ArrayList<String> topics = new ArrayList<String>();
        for (Question q : questions) {
            String t = q.getTopic();
            if (!containsIgnoreCase(topics, t)) {
                topics.add(t);
            }
        }
        return topics;
    }

    // REQUIRES: topics may be empty
    // MODIFIES: nothing
    // EFFECTS: prints the available topics with indices
    private void printTopics(ArrayList<String> topics) {
        if (topics.isEmpty()) {
            System.out.println("No topics available.");
            return;
        }
        System.out.println("Available topics:");
        for (int i = 0; i < topics.size(); i++) {
            System.out.println((i + 1) + ") " + topics.get(i));
        }
    }

    // REQUIRES: topics built from bank
    // MODIFIES: nothing
    // EFFECTS: returns a question matching user-picked topic, or first question on
    // invalid/empty pick
    private Question chooseQuestion(ArrayList<String> topics) {
        String pick = prompt("Pick a topic number (or press Enter to skip): ").trim();
        if (pick.isEmpty() || topics.isEmpty()) {
            return questions.get(0);
        }
        int idx = parseIntOrZero(pick);
        if (idx >= 1 && idx <= topics.size()) {
            String chosenTopic = topics.get(idx - 1);
            for (Question q : questions) {
                if (q.getTopic().equalsIgnoreCase(chosenTopic)) {
                    return q;
                }
            }
        }
        System.out.println("Invalid choice; using first question.");
        return questions.get(0);
    }

    // REQUIRES: q != null
    // MODIFIES: nothing
    // EFFECTS: prints the passage if present, then a blank line
    private void showPassageIfAny(Question q) {
        String passage = q.getPassage();
        if (passage != null && passage.length() > 0) {
            System.out.println();
            System.out.println("Reading passage:");
            System.out.println(passage);
            System.out.println();
        }
    }

    // REQUIRES: q != null
    // MODIFIES: q (sets score)
    // EFFECTS: asks the question, grades, returns earned XP
    private int askAndGrade(Question q) {
        System.out.println("Question: " + q.getPrompt());
        String submitted = prompt("Your answer: ");
        return q.answer(submitted);
    }

    // REQUIRES: q != null
    // EFFECTS: prints correctness, earned XP, and profile status
    private void giveFeedback(Question q, int earned) {
        System.out.println((q.getScore() == 1) ? "Correct!" : "Incorrect.");
        System.out.println("You earned " + earned + " XP.");
        System.out.println("Level: " + profile.getLevel()
                + " | XP: " + profile.getXp()
                + " | XP to next: " + profile.xpToNextLevel());
    }

    // REQUIRES: q != null
    // EFFECTS: offers to re-display the passage after answering
    private void offerReread(Question q) {
        String passage = q.getPassage();
        if (passage != null && passage.length() > 0) {
            String again = prompt("Type R to re-read the passage, or press Enter to continue: ").trim();
            if (again.equalsIgnoreCase("r")) {
                System.out.println();
                System.out.println("Reading passage (again):");
                System.out.println(passage);
            }
        }
    }

    // Question bank
    private void pullQuestions() {
        questions.clear();

        // Geography
        String geoPass = "Canada is a country in North America. "
                + "Its federal capital is known for Parliament Hill and the Rideau Canal. "
                + "Their capital city is Ottawa.";
        questions.add(new Question("What is the capital of Canada?", "Ottawa", "Geography", 2, geoPass));
        questions.add(new Question("Capital of Japan?", "Tokyo", "Geography", 2));

        // Calculus
        String calcPass = "Recall: The derivative of x^n is n*x^(n-1). This is called the power rule.";
        questions.add(new Question("Derivative of x^2?", "2x", "Calculus", 3, calcPass));
        questions.add(new Question("Integral of 2x dx?", "x^2 + C", "Calculus", 3));
    }

    // EFFECTS: returns true if list contains value ignoring case
    private boolean containsIgnoreCase(ArrayList<String> list, String value) {
        for (String s : list) {
            if (s.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    // EFFECTS: prints msg and returns a line of user input (may be empty)
    private String prompt(String msg) {
        System.out.print(msg);
        return in.nextLine();
    }

    // EFFECTS: parses s to int, or returns 0 on failure
    private int parseIntOrZero(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    // EFFECTS: returns a snapshot of the current program state containing
    // the user's profile and performance log
    private LearnState snapshot() {
        return new LearnState(profile, log);
    }

    // MODIFIES: file system
    // EFFECTS:  saves the current LearnState to SAVE_FILE and
    // prints confirmation if successful, otherwise prints an error
    // message if saving fails
    private void saveState() {
        try {
            JsonWriter w = new JsonWriter(SAVE_FILE);
            w.open();
            w.write(snapshot());
            w.close();
            System.out.println("Saved to " + SAVE_FILE);
        } catch (Exception e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    // MODIFIES: this, profile, log
    // EFFECTS: loads LearnState from SAVE_FILE and replaces this profile and log
    // with the loaded data; prints confirmation if successful,
    // otherwise prints an error message if loading fails.
    private void loadState() {
        try {
            LearnState s = new JsonReader(SAVE_FILE).read();
            profile.setLevel(s.getUserProfile().getLevel());
            profile.setXp(s.getUserProfile().getXp());
            log.getActivities().clear();
            log.getActivities().addAll(s.getPerformanceLog().getActivities());
            System.out.println("Loaded from " + SAVE_FILE);
        } catch (Exception e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }

}
