package org.ds.EX1.shared;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;


public interface ILeaderboardCallback extends Remote {

    void updateLeaderboard(List<String> topStudents) throws RemoteException;
}
