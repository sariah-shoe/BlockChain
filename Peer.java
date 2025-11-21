package BlockChain;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Peer {
    final Socket sock;
    final ObjectInputStream in;
    final ObjectOutputStream out;
    final Thread readThread;
    Peer(Socket s, ObjectInputStream in, ObjectOutputStream out, Thread t) {
        this.sock = s; this.in = in; this.out = out; this.readThread = t;
    }
}
