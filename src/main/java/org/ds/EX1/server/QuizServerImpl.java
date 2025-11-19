package org.ds.EX1.server;

import org.ds.EX1.shared.ILeaderboardCallback;
import org.ds.EX1.shared.IQuiz;
import org.ds.EX1.shared.Question;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

/**
 * Server-side implementation of the quiz service.
 */
public class QuizServerImpl extends UnicastRemoteObject implements IQuiz {
    private static final long serialVersionUID = 1L;

    // Questions for the quiz.
    private final List<Question> questions = new ArrayList<>();

    // Scores for student name.
    private final Map<String, Integer> scores = new HashMap<>();
    private final Map<String, ILeaderboardCallback> callbacks = new HashMap<>();

    // Random generator used to pick a question.
    private final Random random = new Random();

    /**
     * Initialize server with some sample questions.
     */
    protected QuizServerImpl() throws RemoteException {
        super();
        //  questions
        questions.add(new Question("who is the GOAT of football?", "Messi"));
        questions.add(new Question("1 + 1 = ?", "2"));
        questions.add(new Question("Whats the subject for this project?", "RMI"));
        questions.add(new Question("Which port does RMI registry use by default?", "1099"));
        questions.add(new Question("What type of architecture does RMI follow?", "Client-Server"));
    }

    /**
     * Return a randomly chosen question.
     */
    @Override
    public synchronized Question getRandomQuestion() throws RemoteException {
        if (questions.isEmpty()) return null;
        return questions.get(random.nextInt(questions.size()));
    }

    /**
     * Evaluate the provided answer and update the student's score.
     */
    @Override
    public synchronized String submitAnswer(String studentName, String questionText, String answer) throws RemoteException {
        // find question
        Optional<Question> qOpt = questions.stream()
                .filter(q -> q.getText().equals(questionText))
                .findFirst();
        if (!qOpt.isPresent()) {
            return "Question not found.";
        }

        Question q = qOpt.get();
        boolean correct = q.getAnswer().trim().equalsIgnoreCase(answer.trim());
        int newScore = scores.getOrDefault(studentName, 0) + (correct ? 1 : 0);
        scores.put(studentName, newScore);

        // After updating the score, notify all registered clients with the
        // latest top three leaderboard .
        sendLeaderboardUpdate();

        if (correct) {
            return "Correct! Your score: " + newScore;
        } else {
            return "Incorrect. Correct answer was: '" + q.getAnswer() + "'. Your score: " + newScore;
        }
    }

    /** Register a client callback so we can push leaderboard updates. */
    @Override
    public synchronized void registerCallback(String studentName, ILeaderboardCallback callback) throws RemoteException {
        callbacks.put(studentName, callback);
    }

    /** Unregister a previously registered client callback. */
    @Override
    public synchronized void unregisterCallback(String studentName) throws RemoteException {
        callbacks.remove(studentName);
    }

    /** Return the scores map. */
    @Override
    public synchronized Map<String, Integer> getScores() throws RemoteException {
        return new HashMap<>(scores);
    }

    /** Return the top N students . */
    @Override
    public synchronized List<String> getTopN(int n) throws RemoteException {
        return computeTopN(n);
    }

    /**
     * Internal helper to push leaderboard updates to all registered users.
     */
    private void sendLeaderboardUpdate() {
        List<String> top3 = computeTopN(3);
        List<ILeaderboardCallback> cbList = new ArrayList<>(callbacks.values());
        for (ILeaderboardCallback cb : cbList) {
            try {
                cb.updateLeaderboard(top3);
            } catch (RemoteException e) {
            }
        }
    }

    /** Compute top N students sorted by score descending. */
    private List<String> computeTopN(int n) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(scores.entrySet());
        entries.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        List<String> top = new ArrayList<>();
        for (int i = 0; i < Math.min(n, entries.size()); i++) {
            Map.Entry<String, Integer> e = entries.get(i);
            top.add(e.getKey() + " (" + e.getValue() + ")");
        }
        return top;
    }
}
