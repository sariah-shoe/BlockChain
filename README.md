# Sariah Shoemaker COMP-2362 BlockChain Cover Sheet

## Classes
**BCNode**
*Node that holds the blockchain, mines, and connects to other nodes*
    int N = Number of leading 0s
    int myPort = Port of the BCNode
    HashMap<Integer, Peer> = A hash map of all the peers I have accessed by port number
    Thread serverThread = The thread in charge of recieving connections
    ArrayList<Block> = List of blocks in my chain
    ReentrantLock chainLock = Lock for when I modify my chain
    ReenrantLock peerLock = Lock for when I modify my peers

    public BCNode(int myPort, List<Integer> remotePorts)
        Constructor for BC Node. Initializes my local variables. Checks if I have remote ports, if I do try to connect to the remote ports, add them to my peers list, and request the chain. If I don't, start a new chain. Create my connection handler thread.

    public boolean addBlock(Block b, boolean remote)
        Adds a block to my chain. We mine only if we are doing adding a local block, not if we're adding a remote block. We then lock the chain to validate and either keep or remove our new block. Unlock chain.

    private String mineBlock(Block b)
        Generates a hash for N number of leading 0s. Increases Nonce by 1 for each failed hash.

    private boolean validateChain()
        Locks the chain and goes through it and validaates that the previous hash is correct, it is mined correctly, and it is hashed correctly. Unlocks chain.

    public String toString()
        Locks the chain and makes a pretty string version of it. Unlocks chain.

    public ArrayList<Block> getBlocks
        Gets the blocks in my BCNode

    public void setBlocks(ArrayList<Block> blocks)
        Locks the chain. Checks if the chain is empty, if it is set blocks, otherwise ignore. Unlocks chain.

    public void broadcastToOthers(Object obj)
        Lock peers. Go through the list and write the value out to the peers. If we get an IO expection, remove the peer. Unlock peers.

    public void removePeer(int port)
        Lock peers. Remove the peer associated with the port. Unlock peers.

    public static void main(String[] args)
        Gets input from user, creates a new node, and lets the user interact with it.

**Block**
*The block itself that is being mined, holds some data*
    private static final long serialVersionUID = Lets block be serialized so it can be sent over streams
    String data = the data in the block
    Long timestamp = the time the block was created
    int nonce = used to mine the block
    String hash = hash of the block
    String prevHash = hash of the previous block

    public Block()
        This constructs the default block with the data "Genesis Block" and no prevHash

    public Block(String data)
        This constructs all other blocks with the data being passed in and everything else being set to default.

    public String calculateBlockHash()
        This combines all the information in the block, hashes it, and turns that hash into a string.

    public String getHash
        Returns the hash of the block

    public String getPrevHash
        Returns the hash of the previous block

    public int Nonce
        Returns the nonce

    public void setNonce(int nonce)
        Sets the nonce

    public String toString()
        String representation of block

**ConnectionHandler**
*Handles connections to my BCNodes in a thread*
    int myPort = port the class is handling
    ServerSocket ss = the server socket
    HashMap<Integer, Peer> peers = the peers the connection has
    BCNode chain = the BCNode who's connection we are handling
    Lock peerLock = A lock for modifying the chain

    public ConnectionHandler(int port, HashMap<Integer, Peer> peers, Lock peerLock, BCNode chain)
        This constructs a construction handler for port port. It is passed the peers, peerLock, and chain from the chain itself.

    public void run()
        Loops forever waiting for new locations. When it gets a new connection, it adds it to the peers.

**Peer**
*A helpful container for peers to keep OIS, OOS, ReadHandler Thread, and Socket all connected*
    Socket sock = Socket for the peer
    ObjectInputStream in = Object input stream for the peer
    ObjectOutputStream out = Object output stream for the peer
    Thread readThread = The thread in charge of reading from this peer

    Peer(Socket s, ObjectInputStream in, ObjectInputStream out, Thread t)
        Creates a new peer with all of it's properties


**ReadHandler**
*Listens for and reads input that comes into BCNode. There is a ReadHandler thread for each peer*
    ObjectInputStream remoteInputStream = Keeps track of an input stream for a peer
    ObjectOutputStream remoteOutputStream = Keeps track of an output stream for a peer
    BCNode chain = The BCNode who's peer the ReadHandler is managing
    int myPort = The port of the BCNode
    int remotePort = The port the ReadHandler is listening to

    public ReadHandler(int myPort, int remotePort, ObjectInputStream remoteInputStream, ObjectOutputStream, remoteOutputStream, BCNode chain, Lock ChainLock)
        Constructs the ReadHandler with the given inputs

    public void run()
        Runs a loop where it waits for an object to be sent. Once it recieves an object, it checks the instance. If the instance is block, it attempts to add it and share it with everyone it knows if successfull. If the instance is Integer, it is a signal that the connected peer wants the blockchain so it sends the blockchain. If the instance is an ArrayList of blocks, that was the requested chain, attempt to add it. If there is an unknown message type do nothing. If the peer closes, remove it from the chain.

## Example Run
The following steps were taken
- Create node on port 12345, remote ports none
- Create node on port 12346, remote ports 12345
- Create node on port 12347, remote ports 12345 12346

Once all the nodes were attached, I displayed the chain for each of them
I then mined a node on 12345 and 12347 at roughly the same time, 1237 won the race and its block was accepted, 12345 was not
I mined a node on 12346
I mined a node on 12347
I had all nodes display their chain
I killed port 12346
I mined 12345
I had all nodes display their chain

The output is below

**Port 12345**
Enter port to start (on current IP): 12345
Enter remote ports (current IP is assumed):
Node started on 192.168.250.98: 12345

NODE on port: 12345
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 1
Data: Genesis Block      Timestamp: 1761154441206        Nonce: 844839   Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292      Previous Hash: 0


NODE on port: 12345
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 2
Enter information for new Block: Block12345

NODE on port: 12345
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 1
Data: Genesis Block      Timestamp: 1761154441206        Nonce: 844839   Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292      Previous Hash: 0
Data: Block12347         Timestamp: 1761154524349        Nonce: 1198439  Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10      Previous Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292
Data: Block12346         Timestamp: 1761154551137        Nonce: 2461510  Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc      Previous Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10
Data: Block212347        Timestamp: 1761154582712        Nonce: 1868258  Hash: 000007e22be841318094c1ed6e89d77bf830b03e087a76635902acdfcc96a03f      Previous Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc


NODE on port: 12345
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 2
Enter information for new Block: Block212345

NODE on port: 12345
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 1
Data: Genesis Block      Timestamp: 1761154441206        Nonce: 844839   Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292      Previous Hash: 0
Data: Block12347         Timestamp: 1761154524349        Nonce: 1198439  Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10      Previous Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292
Data: Block12346         Timestamp: 1761154551137        Nonce: 2461510  Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc      Previous Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10
Data: Block212347        Timestamp: 1761154582712        Nonce: 1868258  Hash: 000007e22be841318094c1ed6e89d77bf830b03e087a76635902acdfcc96a03f      Previous Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc
Data: Block212345        Timestamp: 1761154657807        Nonce: 197592   Hash: 00000734a0af307ecee0e29b9173d6fb574c170f52506c1dc54fb59622212f07      Previous Hash: 000007e22be841318094c1ed6e89d77bf830b03e087a76635902acdfcc96a03f


NODE on port: 12345
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option:

**Port 12346**
Enter port to start (on current IP): 12346
Enter remote ports (current IP is assumed): 12345
Node started on 192.168.250.98: 12346

NODE on port: 12346
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 1
Data: Genesis Block      Timestamp: 1761154441206        Nonce: 844839   Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292      Previous Hash: 0


NODE on port: 12346
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 2
Enter information for new Block: Block12346

NODE on port: 12346
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 1
Data: Genesis Block      Timestamp: 1761154441206        Nonce: 844839   Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292      Previous Hash: 0
Data: Block12347         Timestamp: 1761154524349        Nonce: 1198439  Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10      Previous Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292
Data: Block12346         Timestamp: 1761154551137        Nonce: 2461510  Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc      Previous Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10
Data: Block212347        Timestamp: 1761154582712        Nonce: 1868258  Hash: 000007e22be841318094c1ed6e89d77bf830b03e087a76635902acdfcc96a03f      Previous Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc


NODE on port: 12346
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 3

**Port 12347**
Enter port to start (on current IP): 12347
Enter remote ports (current IP is assumed): 12345 12346
Node started on 192.168.250.98: 12347

NODE on port: 12347
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 1
Data: Genesis Block      Timestamp: 1761154441206        Nonce: 844839   Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292      Previous Hash: 0


NODE on port: 12347
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 2
Enter information for new Block: Block12347

NODE on port: 12347
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 2
Enter information for new Block: Block212347

NODE on port: 12347
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 1
Data: Genesis Block      Timestamp: 1761154441206        Nonce: 844839   Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292      Previous Hash: 0
Data: Block12347         Timestamp: 1761154524349        Nonce: 1198439  Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10      Previous Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292
Data: Block12346         Timestamp: 1761154551137        Nonce: 2461510  Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc      Previous Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10
Data: Block212347        Timestamp: 1761154582712        Nonce: 1868258  Hash: 000007e22be841318094c1ed6e89d77bf830b03e087a76635902acdfcc96a03f      Previous Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc


NODE on port: 12347
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: 1
Data: Genesis Block      Timestamp: 1761154441206        Nonce: 844839   Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292      Previous Hash: 0
Data: Block12347         Timestamp: 1761154524349        Nonce: 1198439  Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10      Previous Hash: 000004b8894047015d95346114cdb21869bc897459aaebb63f6549dd65682292
Data: Block12346         Timestamp: 1761154551137        Nonce: 2461510  Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc      Previous Hash: 0000087a2d209b2e0f4fd9b3807bd820d2503339b5f772f0b4117b0fac8b0a10
Data: Block212347        Timestamp: 1761154582712        Nonce: 1868258  Hash: 000007e22be841318094c1ed6e89d77bf830b03e087a76635902acdfcc96a03f      Previous Hash: 000003d91735a615e67bad034e546f78884bfb4db085e416f1ce37fbdc61fcbc
Data: Block212345        Timestamp: 1761154657807        Nonce: 197592   Hash: 00000734a0af307ecee0e29b9173d6fb574c170f52506c1dc54fb59622212f07      Previous Hash: 000007e22be841318094c1ed6e89d77bf830b03e087a76635902acdfcc96a03f


NODE on port: 12347
1. Display Node's blockchain
2. Create/mine new Block
3. Kill Node
Enter option: