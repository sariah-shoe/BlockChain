package BlockChain;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Inet4Address;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.net.Socket;

public class BCNode {
    int N = 5;
    String ip = "localhost";
    int myPort;
    HashMap<Integer, Peer> peers;
    Thread serverThread;
    ArrayList<Block> blocks;
    ReentrantLock chainLock;
    ReentrantLock peerLock;

    public BCNode(int myPort, List<Integer> remotePorts) {
        this.myPort = myPort;
        this.peers = new HashMap<Integer, Peer>();
        this.blocks = new ArrayList<Block>();
        this.chainLock = new ReentrantLock();
        this.peerLock = new ReentrantLock();
        
        if (remotePorts.isEmpty()) {
            Block genesis = new Block();
            genesis.setHash(mineBlock(genesis));
            chainLock.lock();
            this.blocks.add(genesis);
            chainLock.unlock();
        } else {
            int numPorts = remotePorts.size();
            try {
                for (int i = 0; i < numPorts; i++) {
                    // System.out.println("Port " + this.myPort + " attempting to connect to " + remotePorts.get(i));
                    Socket newSocket = new Socket(ip, remotePorts.get(i));
                    int newPort = newSocket.getPort();
                    ObjectOutputStream newOos = new ObjectOutputStream(newSocket.getOutputStream());
                    ObjectInputStream newIos = new ObjectInputStream(newSocket.getInputStream());
                    Thread newT = new Thread(new ReadHandler(this.myPort, newPort, newIos, newOos, this));
                    peerLock.lock();
                    this.peers.put(newPort, new Peer(newSocket, newIos, newOos, newT));
                    this.peers.get(newPort).readThread.start();
                    peerLock.unlock();
                }

                // System.out.println("Waiting for initial chain information");
                peerLock.lock();
                Object[] ports = this.peers.keySet().toArray();
                this.peers.get(ports[0]).out.writeObject(this.myPort);
                this.peers.get(ports[0]).out.reset();
                peerLock.unlock();
            } catch (Exception e) {
                // System.out.println("Failed to connect to remote machines");
                e.getStackTrace();
            }
        }

        ConnectionHandler ch = new ConnectionHandler(this.myPort, this.peers, this.peerLock, this);
        // System.out.println("Port " + this.myPort + " set up connection handler.");
        this.serverThread = new Thread(ch);
        this.serverThread.start();

    }

    public boolean addBlock(Block b, boolean remote) {
        if (!remote) {
            b.setHash(mineBlock(b));
        }
        chainLock.lock();
        b.setPrevHash(blocks.get(blocks.size() - 1).getHash());
        this.blocks.add(b);
        if (validateChain()) {
            // System.out.println("Validation succeeded, block added to chain");
            if (!remote) {
                try {
                    broadcastToOthers(b);
                } catch (Exception e) {
                    System.out.println("Port " + this.myPort + " failed to send new block");
                    e.printStackTrace();
                }

            }
            chainLock.unlock();
            return (true);
        } else {
            this.blocks.remove(this.blocks.size() - 1);
            // System.out.println("Validation failed, block not added to chain");
            chainLock.unlock();
            return (false);
        }
    }

    private String mineBlock(Block b) {
        String theHash = b.calculateBlockHash();
        String prefixZeros = new String(new char[N]).replace('\0', '0');

        while (!theHash.substring(0, N).equals(prefixZeros)) {
            b.setNonce(b.getNonce() + 1);
            theHash = b.calculateBlockHash();
        }

        return (theHash);

    }

    private boolean validateChain() {
        String prefixZeros = new String(new char[N]).replace('\0', '0');
        String currHash;
        String prevHash = "0";

        chainLock.lock();
        int size = this.blocks.size();
        for (int i = 0; i < size; i++) {
            Block currBlock = this.blocks.get(i);
            currHash = currBlock.calculateBlockHash();
            if (!currBlock.getHash().equals(currHash)) {
                // System.out.println("Block " + currBlock.toString() + " \n Hash malformed");
                chainLock.unlock();
                return (false);
            } else if (!currBlock.getPrevHash().equals(prevHash)) {
                // System.out.println("Block " + currBlock.toString() + " Previous hash malformed");
                chainLock.unlock();
                return (false);
            } else if (!currHash.substring(0, N).equals(prefixZeros)) {
                // System.out.println("Block " + currBlock.toString() + " PoW incorrect");
                chainLock.unlock();
                return (false);
            }
            prevHash = currHash;
        }
        chainLock.unlock();

        return (true);
    }

    @Override
    public String toString() {
        chainLock.lock();
        int size = this.blocks.size();
        String returnString = "";
        for (int i = 0; i < size; i++) {
            returnString += this.blocks.get(i).toString() + "\n";
        }
        chainLock.unlock();
        return (returnString);
    }

    public ArrayList<Block> getBlocks() {
        return (this.blocks);
    }

    public void setBlocks(ArrayList<Block> blocks) {
        chainLock.lock();
        if (this.blocks.isEmpty()) {
            this.blocks = blocks;
        }
        chainLock.unlock();
    }

    public void broadcastToOthers(Object obj) {
        peerLock.lock();
        for (Map.Entry<Integer, Peer> e : peers.entrySet()) {
            Peer p = e.getValue();
            try {
                p.out.writeObject(obj);
                p.out.reset();
            } catch (IOException ex) {
                removePeer(e.getKey());
            }
        }
        peerLock.unlock();
    }

    public void removePeer(int port) {
        this.peerLock.lock();
        this.peers.remove(port);
        this.peerLock.unlock();
    }

    public static void main(String[] args) {
        Scanner keyScan = new Scanner(System.in);

        // Grab my port number on which to start this node
        System.out.print("Enter port to start (on current IP): ");
        int myPort = keyScan.nextInt();

        // Need to get what other Nodes to connect to
        System.out.print("Enter remote ports (current IP is assumed): ");
        keyScan.nextLine(); // skip the NL at the end of the previous scan int
        String line = keyScan.nextLine();
        List<Integer> remotePorts = new ArrayList<Integer>();
        if (line != "") {
            String[] splitLine = line.split(" ");
            for (int i = 0; i < splitLine.length; i++) {
                remotePorts.add(Integer.parseInt(splitLine[i]));
            }
        }
        // Create the Node
        BCNode n = new BCNode(myPort, remotePorts);

        String ip = "";
        try {
            ip = Inet4Address.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            e.printStackTrace();
            System.exit(1);
        }

        System.out.println("Node started on " + ip + ": " + myPort);

        // Node command line interface
        while (true) {
            System.out.println("\nNODE on port: " + myPort);
            System.out.println("1. Display Node's blockchain");
            System.out.println("2. Create/mine new Block");
            System.out.println("3. Kill Node");
            System.out.print("Enter option: ");
            int in = keyScan.nextInt();

            if (in == 1) {
                System.out.println(n);

            } else if (in == 2) {
                // Grab the information to put in the block
                System.out.print("Enter information for new Block: ");
                String blockInfo = keyScan.next();
                Block b = new Block(blockInfo);
                n.addBlock(b, false);

            } else if (in == 3) {
                // Take down the whole virtual machine (and all the threads)
                // for this Node. If we just let main end, it would leave
                // up the Threads the node created.
                keyScan.close();
                System.exit(0);
            }
        }
    }
}
