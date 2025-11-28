# My Personal Project

#### Overview
The project that I want to propose is a **gamified academic learning application**. This application accomodates learning activities, such as:
 - reading comprehension exercises
 - quizzes
 - flashcards 
 

#### Possible features to encourage learning
I plan to build a system that quantifies the performance of the user which increments their character/account's level and experience. I also plan to incorporate competitive aspects to the app by using:
- leaderboards
- social system (allowing users to add their friends)

These features aim to encourage users to collect experience points and learn more.

#### Who will use it?
The target users for this app are primarily students and professionals who wish to learn a certain topic, but in a gamified, fun twist. I do believe that this app can be used by just about anybody who wishes to learn in a fun way. 

#### Why is this project of interest to me?
This project appeals to me as I often find myself struggling to focus on my readings when learning, both in class and outside of class. A solution that I believe can help me in this problem is by gamifying learning through this app. I was initially inspired by Duolingo, which is an app I used to learn new languages. I was surprised by how much I was able to commit to learning a language, given that I am a lazy person. I thank their gamified interface for this.


### User stories

- As a user, I want to view the list of all completed learning activities so that I can track my performance.
- As a user, I want to be able to complete learning activities and add them to the list of completed activities.
- As a user, I want to be able to gain experience and level up my character as I complete more learning activities.
- As a user, I want to be able to browse available learning topics.

### Additional user stories, per phase 2

- As a user, I want to have the option to save my current learning progress and user profile to a file.
- As a user, I want to have the option to load my previous learning progress and user profile so I can resume where I left off.

## Instructions for End User

- **View completed learning activities:**  
    All learning activities you have completed (each answered question) are displayed in the **center panel** of the application window. This list updates automatically whenever you complete a new question.

- **Add a new LearningActivity (first required action):**  
    To answer a new question and add a completed activity to your log, click the **“Answer a Question”** button at the bottom of the window. you will be prompted to choose a topic, optionally read a passage, and submit your answer. Once submitted, the activity is recorded in your **PerformanceLog**, and your XP and level are updated.

- **Filter existing LearningActivities (second required action):**  
    To view only a subset of your recorded activities, click the **“Filter by Topic”** button. A list of topics will appear and selecting one will show only the activities matching that topic.

- **Visual Component:**  
    The visual statistics panel is located along the **right side** of the window.  
    This panel includes:
    - **Total number of completed activities**  
    - **Total XP earned**  
    - **A progress bar** showing how close you are to reaching the next user level  

- **Save the application state:**  
    You can save your progress at any time by opening the **File** menu at the top of the window and selecting **“Save.”**  

- **Load the application state:**  
    To reload previously saved progress, open the **File** menu and select **“Load.”**  
    This restores your UserProfile and all completed learning activities from the save file.


## Phase 4: Task 2
Sample of events that occur during a program run:

Thu Nov 27 21:30:12 PST 2025
Question answered (correct): "Derivative of x^2?"; earned XP = 135
Thu Nov 27 21:30:12 PST 2025
Activity added: "Q: Derivative of x^2?" [topic=Calculus, score=1/1, difficulty=3]
Thu Nov 27 21:30:12 PST 2025
User gained 135 XP (level 1, 0 XP → level 2, 35 XP).

## Phase 4: Task 3

If given more time, an improvement I would make is to refactor LearnAppGUI so that it has fewer responsibilities. It currently handles UI drawing, event handling, model updates, filtering, and persistence. Splitting this into smaller helper classes would make the architecture of the project much cleaner with better coupling and cohesion. This would also make the GUI class easier to maintain.

I would also consider refining the design of the LearningActivity classes by creating a clearer abstraction for different learning activities. For example, introducing an abstract superclass or interface for all activity types would make the hierarchy clearer (At this moment, it does not make sense for one to instantiate a LearningActivity, as it is a "category" as opposed to an actual Activity that a user can interact with). These changes would make the project more modular and easier to update.