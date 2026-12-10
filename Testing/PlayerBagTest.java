public class PlayerBagTest {
    public static void main(String[] args) {
        PlayerBag bag = new PlayerBag();
        System.out.println("size starts 0: " + (bag.size() == 0));
        Player joe = new Player("Joe44", false);
        bag.add(joe);
        System.out.println("add: " + (bag.size() == 1));
        System.out.println("get: " + (bag.get(0) == joe));
        System.out.println("get at an invalid index: " + (bag.get(5) == null));
    }
}
