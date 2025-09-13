public class Obstacle {
    public int x, y; // 障碍物的位置
    public int width, height; // 障碍物的宽度和高度
    private final boolean destructible; // 是否可以被破坏
    private boolean isDestroyed; // 是否已被破坏
    private ChangeListener listener;

    public Obstacle(int x, int y, int width, int height, boolean destructible) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.destructible = destructible;
        this.isDestroyed = false;
    }

    public interface ChangeListener {
        void onStateChanged();
    }
    public void setChangeListener(ChangeListener listener) {
        this.listener = listener;
    }
    public int getX(){
        return x;
    }
    public int getY(){
        return y;
    }
    public int getWidth(){
        return width;
    }
    public int getHeight(){
        return height;
    }
    public boolean isDestructible() {
        return destructible;
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public void setDestroyed(boolean isDestroyed) {
        this.isDestroyed = isDestroyed;
        if (listener != null) {
            listener.onStateChanged();
        }
    }

}
