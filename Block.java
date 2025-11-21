package BlockChain;

import java.io.Serializable;
import java.security.MessageDigest;

public class Block implements Serializable {
    private static final long serialVersionUID = 1L;
    String data;
    Long timestamp;
    int nonce;
    String hash;
    String prevHash;

    // Constructor for genesis block
    public Block(){
        this.data = "Genesis Block";
        this.timestamp = new java.util.Date().getTime();
        this.nonce = 0;
        this.prevHash = "0";
        this.hash = calculateBlockHash();
    }
    public Block(String data) {
        this.data = data;
        this.timestamp = new java.util.Date().getTime();
        this.nonce = 0;
        this.prevHash = "";
        this.hash = calculateBlockHash();
    }

    public String calculateBlockHash() {
        String instanceVarData = this.data + Long.toString(this.timestamp) + Integer.toString(nonce) + this.prevHash;
        try {
            MessageDigest myDigest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = myDigest.digest(instanceVarData.getBytes("UTF-8"));
            StringBuffer buffer = new StringBuffer();
            for (byte b : hashBytes) {
                buffer.append(String.format("%02x", b));
            }
            String hashStr = buffer.toString();
            return(hashStr);
        } catch (Exception e) {
            System.out.println("Something went wrong calculating the hash");
            throw new RuntimeException(e);
        }
    }

    public String getHash(){
        return(this.hash);
    }

    public void setHash(String hash){
        this.hash = hash;
    }

    public String getPrevHash(){
        return(this.prevHash);
    }

    public void setPrevHash(String prevHash){
        this.prevHash = prevHash;
    }

    public int getNonce(){
        return(this.nonce);
    }

    public void setNonce(int nonce){
        this.nonce = nonce;
    }

    @Override
    public String toString() {
        return("Data: " + this.data + "\t Timestamp: " + Long.toString(this.timestamp) + "\t Nonce: " + Integer.toString(nonce) + "\t Hash: " + this.hash + "\t Previous Hash: " + this.prevHash);
    }
}


