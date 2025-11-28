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

import java.awt.event.WindowEvent;

import model.Event;
import model.EventLog;

import java.awt.event.WindowListener;

// GUI for the Gamified Learning App.
// Shows completed activities, lets the user answer questions,
// filter activities by topic, and save/load state.

@ExcludeFromJacocoGeneratedReport
public class LearnAppGUI extends JFrame implements WindowListener {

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

        log = new PerformanceLog();
        profile = new UserProfile();
        questions = new ArrayList<>();
        pullQuestions();

        jsonReader = new JsonReader(SAVE_FILE);
        jsonWriter = new JsonWriter(SAVE_FILE);

        activityListModel = new DefaultListModel<>();
        activityList = new JList<>(activityListModel);
        profileLabel = new JLabel();
        statsPanel = new StatsPanel();

        initFrame();
        initMenuBar();
        initMainLayout();

        refreshActivityList();
        updateProfileLabel();

        setVisible(true);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(this);
    }

    // MODIFIES: this
    // EFFECTS: configures top-level frame properties
    private void initFrame() {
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
        profileLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(profileLabel, BorderLayout.NORTH);

        activityList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(activityList);
        add(scrollPane, BorderLayout.CENTER);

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
        statsPanel.updateStats(); // <- was statsPanel.repaint();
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
    // EFFECTS: runs a single Q&A session: choose a question then run the session
    private void answerAQuestion() {
        Question chosen = prepareQuestionForSession();
        if (chosen == null) {
            return;
        }
        runQuestionSession(chosen);
    }

    // MODIFIES: this
    // EFFECTS: chooses a question based on topic buttons; returns null if user
    // cancels
    private Question prepareQuestionForSession() {
        if (questions.isEmpty()) {
            showInfo("No questions available.");
            return null;
        }

        ArrayList<String> topics = buildTopicList();
        if (topics.isEmpty()) {
            showInfo("No topics available.");
            return null;
        }

        String chosenTopic = pickTopicWithButtons(topics);
        if (chosenTopic == null) {
            return null;
        }

        Question chosen = chooseQuestionByTopic(chosenTopic);
        if (chosen == null && !questions.isEmpty()) {
            chosen = questions.get(0);
        }
        if (chosen == null) {
            showInfo("No questions available.");
        }
        return chosen;
    }

    // MODIFIES: this, log, profile
    // EFFECTS: shows passage, asks and grades, updates XP/log, refreshes UI
    private void runQuestionSession(Question chosen) {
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
    // EFFECTS: asks user to pick a topic, then shows only activities with that
    // topic
    private void filterByTopic() {
        List<LearningActivity> all = log.getActivities();
        if (all.isEmpty()) {
            showInfo("No activities logged yet.");
            return;
        }

        ArrayList<String> topics = buildActivityTopics(all);
        if (topics.isEmpty()) {
            showInfo("No topics available in the activity log.");
            return;
        }

        String chosen = chooseFilterTopic(topics);
        if (chosen == null) {
            return;
        }

        updateListWithFilteredTopic(chosen);
    }

    // REQUIRES: activities not null
    // EFFECTS: builds and returns unique topic list from activities
    private ArrayList<String> buildActivityTopics(List<LearningActivity> activities) {
        ArrayList<String> topics = new ArrayList<>();
        for (LearningActivity a : activities) {
            String t = a.getTopic();
            if (!containsIgnoreCase(topics, t)) {
                topics.add(t);
            }
        }
        return topics;
    }

    // REQUIRES: topics not empty
    // MODIFIES: this
    // EFFECTS: shows a chooser dialog and returns selected topic, or null if
    // cancelled
    private String chooseFilterTopic(List<String> topics) {
        Object selection = JOptionPane.showInputDialog(
                this,
                "Choose a topic to filter:",
                "Filter by Topic",
                JOptionPane.QUESTION_MESSAGE,
                null,
                topics.toArray(),
                topics.get(0));
        if (selection == null) {
            return null;
        }
        return selection.toString();
    }

    // MODIFIES: this
    // EFFECTS: updates the list model to show only activities with given topic
    private void updateListWithFilteredTopic(String topic) {
        activityListModel.clear();
        List<LearningActivity> filtered = log.filterByTopic(topic);
        int idx = 1;
        for (LearningActivity a : filtered) {
            activityListModel.addElement(formatActivity(idx, a));
            idx++;
        }
        statsPanel.updateStats(); // <- was statsPanel.repaint();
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

        String geoPass = "Canada is a country in North America. "
                + "Its federal capital is known for Parliament Hill and the Rideau Canal. "
                + "Their capital city is Ottawa.";
        questions.add(new Question("What is the capital of Canada?",
                "Ottawa", "Geography", 2, geoPass));
        questions.add(new Question("Capital of Japan?", "Tokyo", "Geography", 2));

        String calcPass = "Recall: The derivative of x^n is n*x^(n-1). "
                + "This is called the power rule.";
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
    private String pickTopicWithButtons(List<String> topics) {
        final String[] result = { null };

        JDialog dialog = new JDialog(this, "Choose Topic", true);
        dialog.setLayout(new BorderLayout());

        dialog.add(buildTopicLabel(), BorderLayout.NORTH);
        dialog.add(buildTopicButtonsPanel(topics, result, dialog), BorderLayout.CENTER);
        dialog.add(buildTopicCancelPanel(result, dialog), BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }

    // EFFECTS: returns label used at top of topic dialog
    private JLabel buildTopicLabel() {
        JLabel label = new JLabel("Choose a topic:", SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return label;
    }

    // REQUIRES: topics not null; result length >= 1
    // MODIFIES: result, dialog
    // EFFECTS: returns panel with one button per topic; clicking sets result and
    // closes dialog
    private JPanel buildTopicButtonsPanel(List<String> topics, String[] result, JDialog dialog) {
        JPanel buttonsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        for (String topic : topics) {
            JButton btn = new JButton(topic);
            btn.addActionListener(e -> {
                result[0] = topic;
                dialog.dispose();
            });
            buttonsPanel.add(btn);
        }
        return buttonsPanel;
    }

    // REQUIRES: result length >= 1
    // MODIFIES: result, dialog
    // EFFECTS: returns panel with a Cancel button that closes dialog with null
    private JPanel buildTopicCancelPanel(String[] result, JDialog dialog) {
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });
        JPanel south = new JPanel();
        south.add(cancel);
        return south;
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

    // TASK 2 of PHASE 4

    // EFFECTS: prints all logged events to console, then exits the app
    private void printEventLogAndExit() {
        for (Event event : EventLog.getInstance()) {
            System.out.println(event);
        }
        dispose();
        System.exit(0);
    }

    @Override
    public void windowClosing(WindowEvent e) {
        printEventLogAndExit();
    }

    @Override
    public void windowOpened(WindowEvent e) {
        // not used
    }

    @Override
    public void windowClosed(WindowEvent e) {
        // not used
    }

    @Override
    public void windowIconified(WindowEvent e) {
        // not used
    }

    @Override
    public void windowDeiconified(WindowEvent e) {
        // not used
    }

    @Override
    public void windowActivated(WindowEvent e) {
        // not used
    }

    @Override
    public void windowDeactivated(WindowEvent e) {
        // not used
    }

    // STATS CHART

    private class StatsPanel extends JPanel {

        private final JLabel activitiesLabel;
        private final JLabel totalXpLabel;
        private final JProgressBar xpBar;

        // MODIFIES: this
        // EFFECTS: constructs a panel showing counters and an XP progress bar
        StatsPanel() {
            setLayout(new GridLayout(0, 1, 2, 5));
            setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

            Font bold = getBoldFont();

            JLabel title = new JLabel("User statistics", SwingConstants.CENTER);
            title.setFont(bold);

            activitiesLabel = new JLabel();
            activitiesLabel.setFont(bold);

            totalXpLabel = new JLabel();
            totalXpLabel.setFont(bold);

            JLabel xpTextLabel = new JLabel("XP progress to next level:", SwingConstants.CENTER);
            xpTextLabel.setFont(bold);

            xpBar = new JProgressBar(0, 100);
            xpBar.setStringPainted(true);

            add(title);
            add(activitiesLabel);
            add(totalXpLabel);
            add(xpTextLabel);
            add(xpBar);

            updateStats();
        }

        // EFFECTS: returns a bold font based on the panel's current font / UI defaults
        private Font getBoldFont() {
            Font base = getFont();
            if (base == null) {
                base = UIManager.getFont("Label.font");
            }
            if (base == null) {
                base = new Font("SansSerif", Font.PLAIN, 12);
            }
            return base.deriveFont(Font.BOLD);
        }

        // MODIFIES: this
        // EFFECTS: updates labels and XP bar based on current log/profile
        void updateStats() {
            int numActivities = log.size();
            int totalXp = log.totalXp();

            int threshold = profile.thresholdFor(profile.getLevel());
            int xpToNext = profile.xpToNextLevel();
            int currentInLevel = threshold - xpToNext;

            int percent = (int) Math.round(
                    (currentInLevel / (double) threshold) * 100.0);

            activitiesLabel.setText("Total activities completed: " + numActivities);
            totalXpLabel.setText("Total XP earned: " + totalXp);

            xpBar.setValue(percent);
            xpBar.setString(percent + "% of level " + profile.getLevel());

            revalidate();
            repaint();
        }

    }


}