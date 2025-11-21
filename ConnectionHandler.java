package BlockChain;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.concurrent.locks.Lock;

public class ConnectionHandler implements Runnable {
    int myPort;
    ServerSocket ss;
    HashMap<Integer, Peer> peers;
    BCNode chain;
    Lock peerLock;

    public ConnectionHandler(int port, HashMap<Integer, Peer> peers, Lock peerLock, BCNode chain) {
        this.myPort = port;
        this.peers = peers;
        this.chain = chain;
        this.peerLock = peerLock;
        // System.out.println("Initialized connection handler for port " + this.myPort);
        try {
            this.ss = new ServerSocket(this.myPort);
        } catch (Exception e) {
            // System.out.println("Creation of port " + Integer.toString(this.myPort) + "'s connection handler failed");
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        while (true) {
            try {
                // System.out.println("Waiting for new connection");
                Socket newConnection = ss.accept();
                // System.out.println("Port " + this.myPort + " accepting connection from " + newConnection.getPort());
                int newPort = newConnection.getPort();
                ObjectOutputStream newOos = new ObjectOutputStream(newConnection.getOutputStream());
                ObjectInputStream newIos = new ObjectInputStream(newConnection.getInputStream());
                Thread newT = new Thread(new ReadHandler(this.myPort, newPort, newIos, newOos, this.chain));
                
                this.peerLock.lock();
                this.peers.put(newPort, new Peer(newConnection, newIos, newOos, newT));
                this.peers.get(newPort).readThread.start();
                this.peerLock.unlock();
                
            } catch (Exception e) {
                System.out.println("Accepting a connection to port " + Integer.toString(this.myPort) + " went wrong");
                e.printStackTrace();
            }

        }
    }

}
