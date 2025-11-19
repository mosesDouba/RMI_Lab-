package org.ds.EX1.client;

import org.ds.EX1.shared.ILeaderboardCallback;
import org.ds.EX1.shared.IQuiz;
import org.ds.EX1.shared.Question;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Scanner;

public class QuizClient extends UnicastRemoteObject implements ILeaderboardCallback {
    protected QuizClient() throws RemoteException {
        super();
    }

    @Override
    public void updateLeaderboard(List<String> topStudents) throws RemoteException {
        // Callback invoked by the server when the leaderboard changes.
        System.out.println("--- Leaderboard update ---");
        if (topStudents.isEmpty()) {
            System.out.println("No scores yet.");
        } else {
            for (int i = 0; i < topStudents.size(); i++) {
                System.out.println((i + 1) + ". " + topStudents.get(i));
            }
        }
        System.out.println("--------------------------");
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            IQuiz quiz = (IQuiz) registry.lookup("QuizService");

            System.out.print("Enter your name: ");
            String name = scanner.nextLine().trim();

            QuizClient client = new QuizClient();
            quiz.registerCallback(name, client);
            // Registered for leaderboard updates; server will call updateLeaderboard
            // whenever scores change.

            // Simple interactive loop: request questions and submit answers.
            boolean running = true;
            while (running) {
                System.out.println("\nOptions:\n1) Get question  \n2) Exit");
                System.out.print("Choice: ");
                String choice = scanner.nextLine().trim();
                if (choice.equals("1")) {
                    // Fetch a random question from the server
                    Question q = quiz.getRandomQuestion();
                    if (q == null) {
                        System.out.println("No questions available.");
                        continue;
                    }
                    System.out.println("Question: " + q.getText());
                    System.out.print("Your answer: ");
                    String ans = scanner.nextLine();
                    // Submit answer and display server feedback
                    String feedback = quiz.submitAnswer(name, q.getText(), ans);
                    System.out.println(feedback);
                } else if (choice.equals("2")) {
                    running = false;
                } else {
                    System.out.println("Invalid choice.");
                }
            }

            // Unregister callback and unexport local client stub before exit.
            quiz.unregisterCallback(name);
            UnicastRemoteObject.unexportObject(client, true);
            System.out.println("Client exiting.");

        } catch (NotBoundException e) {
            throw new RuntimeException(e);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }
}
