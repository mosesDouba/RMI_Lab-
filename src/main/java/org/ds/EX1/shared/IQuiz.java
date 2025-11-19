package org.ds.EX1.shared;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public interface IQuiz extends Remote {
    Question getRandomQuestion() throws RemoteException;

    String submitAnswer(String studentName, String questionText, String answer) throws RemoteException;

    void registerCallback(String studentName, ILeaderboardCallback callback) throws RemoteException;

    void unregisterCallback(String studentName) throws RemoteException;

    Map<String, Integer> getScores() throws RemoteException;

    List<String> getTopN(int n) throws RemoteException;
}
