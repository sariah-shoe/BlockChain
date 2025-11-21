package BlockChain;

import java.io.EOFException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.SocketException;
import java.util.ArrayList;

public class ReadHandler implements Runnable {
    ObjectInputStream remoteInputStream;
    ObjectOutputStream remoteOutputStream;
    BCNode chain;
    int myPort;
    int remotePort;

    public ReadHandler(int myPort, int remotePort, ObjectInputStream remoteInputStream, ObjectOutputStream remoteOutputStream, BCNode chain){
        this.myPort = myPort;
        this.remotePort = remotePort;
        this.remoteInputStream = remoteInputStream;
        this.remoteOutputStream = remoteOutputStream;
        this.chain = chain;
    }

    @Override
    public void run() {
        while(true){
            try{
                Object msg = this.remoteInputStream.readObject();
                if(msg instanceof Block b){
                    if(this.chain.addBlock(b, true)){
                        // System.out.println("Port " + this.myPort + "Recieved new block from port " + this.remotePort);
                        this.remoteOutputStream.writeObject(b);
                        this.remoteOutputStream.reset();
                    } else {
                        // System.out.println("Port " + this.myPort + "Recieved invalid block from port " + this.remotePort);
                    } 
                } else if (msg instanceof Integer requesterPort){
                    ArrayList<Block> blocks = chain.getBlocks();
                    this.remoteOutputStream.writeObject(blocks);
                    this.remoteOutputStream.reset();
                } else if (msg instanceof ArrayList<?> list){
                    if(!list.isEmpty() && list.get(0) instanceof Block){
                        ArrayList<Block> incoming = (ArrayList<Block>) list;
                        this.chain.setBlocks(incoming);
                    }
                } else {
                    System.out.println("Unknown message type: " + msg.getClass().getName());
                }
            } catch (EOFException | SocketException closed) {
                
                this.chain.removePeer(remotePort);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
}
