package org.ds.EX1.server;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * server that creates an RMI registry on port 1099
 */
public class QuizServer {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.createRegistry(1099);
            QuizServerImpl impl = new QuizServerImpl();
            registry.rebind("QuizService", impl);
            System.out.println("Quiz server ready on port 1099");
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }
}
