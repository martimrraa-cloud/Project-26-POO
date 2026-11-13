package objects;

public abstract class StaticObject {
    private int x;
    private int y;

    public StaticObject(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
