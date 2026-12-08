// [Level 4] Custom linked list holding all players (no Java Collections)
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
        if (index < 0 || index >= count) {
            return null;
        }

        PlayerNode current = firstNode;

        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }

        return current.getPlayer();
    }
}
