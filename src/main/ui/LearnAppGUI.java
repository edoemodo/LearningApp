package ui;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.LearnState;
import model.LearningActivity;
import model.PerformanceLog;
import model.Question;
import model.UserProfile;
import persistence.JsonReader;
import persistence.JsonWriter;

import javax.swing.*;
import java.awt.*;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

// GUI for the Gamified Learning App.
// Shows completed activities, lets the user answer questions,
// filter activities by topic, and save/load state.

@ExcludeFromJacocoGeneratedReport
public class LearnAppGUI extends JFrame {

    private static final String SAVE_FILE = "./data/learn_state.json";

    private final PerformanceLog log;
    private final UserProfile profile;
    private final ArrayList<Question> questions;

    private final JsonReader jsonReader;
    private final JsonWriter jsonWriter;

    // UI components
    private final DefaultListModel<String> activityListModel;
    private final JList<String> activityList;
    private final JLabel profileLabel;
    private final StatsPanel statsPanel; 

    // EFFECTS: constructs the GUI, initializing model, persistence, and components
    public LearnAppGUI() {
        super("Gamified Learning App");

        this.log = new PerformanceLog();
        this.profile = new UserProfile();
        this.questions = new ArrayList<>();
        pullQuestions(); // same question bank as console app

        this.jsonReader = new JsonReader(SAVE_FILE);
        this.jsonWriter = new JsonWriter(SAVE_FILE);

        this.activityListModel = new DefaultListModel<>();
        this.activityList = new JList<>(activityListModel);
        this.profileLabel = new JLabel();
        this.statsPanel = new StatsPanel();

        initFrame();
        initMenuBar();
        initMainLayout();

        refreshActivityList();
        updateProfileLabel();

        setVisible(true);
    }

    // MODIFIES: this
    // EFFECTS: configures top-level frame properties
    private void initFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    // MODIFIES: this
    // EFFECTS: creates menu bar with Save and Load items (load/save user story)
    private void initMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem saveItem = new JMenuItem("Save");
        saveItem.addActionListener(e -> saveState());

        JMenuItem loadItem = new JMenuItem("Load");
        loadItem.addActionListener(e -> loadState());

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        bar.add(fileMenu);

        setJMenuBar(bar);
    }

    // MODIFIES: this
    // EFFECTS: lays out profile label, activity list, buttons, and stats panel
    private void initMainLayout() {
        // top: profile summary
        profileLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(profileLabel, BorderLayout.NORTH);

        // center: list of completed learning activities (Xs in Y)
        activityList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(activityList);
        add(scrollPane, BorderLayout.CENTER);

        // south: buttons for answering questions and filtering
        JPanel buttonPanel = new JPanel();

        JButton answerButton = new JButton("Answer a Question");
        answerButton.addActionListener(e -> answerAQuestion());

        JButton filterButton = new JButton("Filter by Topic");
        filterButton.addActionListener(e -> filterByTopic());

        JButton showAllButton = new JButton("Show All Activities");
        showAllButton.addActionListener(e -> refreshActivityList());

        buttonPanel.add(answerButton);
        buttonPanel.add(filterButton);
        buttonPanel.add(showAllButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // east: visual component (simple bar chart of stats)
        statsPanel.setPreferredSize(new Dimension(220, 0));
        add(statsPanel, BorderLayout.EAST);
    }

    // MODIFIES: this
    // EFFECTS: refreshes panel to show all activities in the performance log
    private void refreshActivityList() {
        activityListModel.clear();
        List<LearningActivity> all = log.getActivities();
        int idx = 1;
        for (LearningActivity a : all) {
            activityListModel.addElement(formatActivity(idx, a));
            idx++;
        }
        statsPanel.repaint();
    }

    // EFFECTS: returns formatted string describing one learning activity
    private String formatActivity(int idx, LearningActivity a) {
        return idx + ". [" + a.getTopic() + "] " + a.getTitle()
                + " | score " + a.getScore() + "/" + a.getMaxScore()
                + " | diff " + a.getDifficulty()
                + " | xp " + a.computeEarnedXp();
    }

    // MODIFIES: this
    // EFFECTS: updates profile summary label
    private void updateProfileLabel() {
        String text = "Level: " + profile.getLevel()
                + " | XP: " + profile.getXp()
                + " | XP to next level: " + profile.xpToNextLevel();
        profileLabel.setText(text);
    }

    // QUESTION ANSWERING LOGIC

    // MODIFIES: this, log, profile
    // EFFECTS: runs a single Q&A session: pick topic via buttons, show passage,
    // ask, grade, update XP/log
    private void answerAQuestion() {
        if (questions.isEmpty()) {
            showInfo("No questions available.");
            return;
        }

        ArrayList<String> topics = buildTopicList();
        if (topics.isEmpty()) {
            showInfo("No topics available.");
            return;
        }

        String chosenTopic = pickTopicWithButtons(topics);
        if (chosenTopic == null) {
            return;
        }

        Question chosen = chooseQuestionByTopic(chosenTopic);
        if (chosen == null) {
            if (questions.isEmpty()) {
                showInfo("No questions available.");
                return;
            }
            chosen = questions.get(0);
        }

        showPassageIfAny(chosen);
        int earned = askAndGrade(chosen);
        log.addActivity(chosen);
        profile.gainXp(earned);
        giveFeedback(chosen, earned);
        offerReread(chosen);

        refreshActivityList();
        updateProfileLabel();
    }

    // EFFECTS: builds and returns unique topic list from question bank
    private ArrayList<String> buildTopicList() {
        ArrayList<String> topics = new ArrayList<>();
        for (Question q : questions) {
            String t = q.getTopic();
            if (!containsIgnoreCase(topics, t)) {
                topics.add(t);
            }
        }
        return topics;
    }

    // EFFECTS: counts questions in the bank for a given topic
    private int countQuestionsFor(String topic) {
        int c = 0;
        for (Question q : questions) {
            if (q.getTopic().equalsIgnoreCase(topic)) {
                c++;
            }
        }
        return c;
    }

    // EFFECTS: returns a chosen question based on user input (or first question as
    // fallback)
    private Question chooseQuestion(ArrayList<String> topics, String input) {
        if (topics.isEmpty()) {
            return questions.isEmpty() ? null : questions.get(0);
        }

        if (input == null) { // user cancelled dialog
            return null;
        }

        String pick = input.trim();
        if (pick.isEmpty()) {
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

        showInfo("Invalid choice; using first question.");
        return questions.get(0);
    }

    // EFFECTS: shows passage in a scrollable dialog if present
    private void showPassageIfAny(Question q) {
        String passage = q.getPassage();
        if (passage != null && passage.length() > 0) {
            JTextArea area = new JTextArea(passage);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setEditable(false);
            area.setColumns(40);
            area.setRows(10);

            JScrollPane scroll = new JScrollPane(area);
            JOptionPane.showMessageDialog(
                    this,
                    scroll,
                    "Reading Passage",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // MODIFIES: q
    // EFFECTS: asks the question, grades it, returns earned XP 
    private int askAndGrade(Question q) {
        String submitted = JOptionPane.showInputDialog(
                this,
                "Question: " + q.getPrompt() + "\n\nYour answer:",
                "Answer Question",
                JOptionPane.QUESTION_MESSAGE);

        if (submitted == null) {
            // treat cancel as no answer; keep score = 0 and XP = 0
            q.setScore(0);
            q.setMaxScore(1);
            return 0;
        }

        return q.answer(submitted);
    }

    // EFFECTS: shows correctness + XP + profile status
    private void giveFeedback(Question q, int earned) {
        String correctness = (q.getScore() == 1) ? "Correct!" : "Incorrect.";
        String msg = correctness
                + "\nYou earned " + earned + " XP."
                + "\nLevel: " + profile.getLevel()
                + " | XP: " + profile.getXp()
                + " | XP to next: " + profile.xpToNextLevel();
        JOptionPane.showMessageDialog(
                this,
                msg,
                "Result",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // EFFECTS: offers to re-display the passage after answering
    private void offerReread(Question q) {
        String passage = q.getPassage();
        if (passage != null && passage.length() > 0) {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    "Re-read the passage?",
                    "Re-read?",
                    JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                showPassageIfAny(q);
            }
        }
    }

    // FILTERING ACTIVITIES BY TOPIC

    // MODIFIES: this
    // EFFECTS: asks user to pick a topic, then shows only activities with that
    // topic
    private void filterByTopic() {
        List<LearningActivity> all = log.getActivities();
        if (all.isEmpty()) {
            showInfo("No activities logged yet.");
            return;
        }

        ArrayList<String> topics = new ArrayList<>();
        for (LearningActivity a : all) {
            String t = a.getTopic();
            if (!containsIgnoreCase(topics, t)) {
                topics.add(t);
            }
        }

        if (topics.isEmpty()) {
            showInfo("No topics available in the activity log.");
            return;
        }

        String chosen = (String) JOptionPane.showInputDialog(
                this,
                "Choose a topic to filter:",
                "Filter by Topic",
                JOptionPane.QUESTION_MESSAGE,
                null,
                topics.toArray(),
                topics.get(0));

        if (chosen == null) {
            return; // user cancelled
        }

        activityListModel.clear();
        List<LearningActivity> filtered = log.filterByTopic(chosen);
        int idx = 1;
        for (LearningActivity a : filtered) {
            activityListModel.addElement(formatActivity(idx, a));
            idx++;
        }
        statsPanel.repaint();
    }

    // SAVING AND LOADING

    // MODIFIES: file system
    // EFFECTS: saves current LearnState (profile + log) to SAVE_FILE
    private void saveState() {
        try {
            LearnState state = new LearnState(profile, log);
            jsonWriter.open();
            jsonWriter.write(state);
            jsonWriter.close();
            showInfo("Saved to " + SAVE_FILE);
        } catch (FileNotFoundException e) {
            showError("Save failed: " + e.getMessage());
        }
    }

    // MODIFIES: this, profile, log
    // EFFECTS: loads LearnState from SAVE_FILE, replaces profile/log, and refreshes
    // display
    private void loadState() {
        try {
            LearnState s = jsonReader.read();
            profile.setLevel(s.getUserProfile().getLevel());
            profile.setXp(s.getUserProfile().getXp());
            log.getActivities().clear();
            log.getActivities().addAll(s.getPerformanceLog().getActivities());
            refreshActivityList();
            updateProfileLabel();
            showInfo("Loaded from " + SAVE_FILE);
        } catch (Exception e) {
            showError("Load failed: " + e.getMessage());
        }
    }

    // QUESTION BANK

    // MODIFIES: this
    // EFFECTS: populates the questions list with built-in questions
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

    // SMALL HELPERS

    // EFFECTS: returns true if list contains value ignoring case
    private boolean containsIgnoreCase(ArrayList<String> list, String value) {
        for (String s : list) {
            if (s.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    // EFFECTS: parses s to int, or returns 0 on failure
    private int parseIntOrZero(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    // EFFECTS: shows an informational dialog with the given message
    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    // EFFECTS: shows an error dialog with the given message
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // REQUIRES: topics is non-empty
    // MODIFIES: this
    // EFFECTS: shows a dialog with one button per topic;
    // returns the chosen topic string, or null if user cancels/closes
    private String pickTopicWithButtons(java.util.List<String> topics) {
        final String[] result = { null };

        JDialog dialog = new JDialog(this, "Choose Topic", true);
        dialog.setLayout(new BorderLayout());

        JLabel label = new JLabel("Choose a topic:", SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dialog.add(label, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(0, 1, 5, 5));

        for (String topic : topics) {
            JButton btn = new JButton(topic);
            btn.addActionListener(e -> {
                result[0] = topic;
                dialog.dispose();
            });
            buttonsPanel.add(btn);
        }

        dialog.add(buttonsPanel, BorderLayout.CENTER);

        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });
        JPanel south = new JPanel();
        south.add(cancel);
        dialog.add(south, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }

    // EFFECTS: returns the first question matching chosenTopic (case-insensitive),
    // or null if none found
    private Question chooseQuestionByTopic(String chosenTopic) {
        if (chosenTopic == null) {
            return null;
        }
        for (Question q : questions) {
            if (q.getTopic().equalsIgnoreCase(chosenTopic)) {
                return q;
            }
        }
        return null;
    }

    // STATS CHART
    private class StatsPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int numActivities = log.size();
            int totalXp = log.totalXp();

            int width = getWidth();
            int height = getHeight();
            int margin = 30;

            g.drawString("Stats", margin, margin);

            int barWidth = (width - 3 * margin) / 2;
            int maxBarHeight = Math.max(10, height - 2 * margin);

            int maxValue = Math.max(1, Math.max(numActivities, totalXp));
            int actBarHeight = (int) ((numActivities / (double) maxValue) * maxBarHeight);
            int xpBarHeight = (int) ((totalXp / (double) maxValue) * maxBarHeight);

            int baseY = height - margin;

            int actX = margin;
            g.fillRect(actX, baseY - actBarHeight, barWidth, actBarHeight);
            g.drawString("#Activities: " + numActivities, actX, baseY + 15);

            int xpX = margin * 2 + barWidth;
            g.fillRect(xpX, baseY - xpBarHeight, barWidth, xpBarHeight);
            g.drawString("Total XP: " + totalXp, xpX, baseY + 15);
        }
    }

    // EFFECTS: launches the GUI on the Swing event dispatch thread
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LearnAppGUI::new);
    }
}
