public class PlayerBag {

    private PlayerNode firstNode;
    private int count;

    public PlayerBag() {
        firstNode = null;
        count = 0;
    }

    public void add(Player player) {
        PlayerNode newNode = new PlayerNode(player);
        newNode.setNext(firstNode);
        firstNode = newNode;
        count++;
    }

    public int size() {
        return count;
    }

    public Player get(int index) {
        // Return null if the position does not exist
        if (index < 0 || index >= count) {
            return null;
        }

        PlayerNode current = firstNode;  // Start at the front

        // Step forward one node at a time until reaching the index
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }

        return current.getPlayer(); // Return the player stored in that node
    }
}
