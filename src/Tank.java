import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Tank implements Serializable {
    public int x, y; // 坦克的位置
    public int direction;
    public static final int Tanksize = 40;
    public int pace = 5;
    public int hp = 3;
    List<Bullet> bullets = new ArrayList<>();
    private long lastShotTime = 0; // 上次发射时间
    private static final long SHOT_COOLDOWN = 500;
    public int isfire = 0;


    public Tank(int x, int y, int d) {
        this.x = x;
        this.y = y;
        this.direction = d;
    }

    public void tryShoot() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShotTime >= SHOT_COOLDOWN) {
            shotET();// 发射子弹的代码
            lastShotTime = currentTime; // 更新上次发射时间
        }
    }

    public void shotET(){
        int bulletX = x + 20; // 坦克宽度的一半
        int bulletY = y + 20; // 坦克高度的一半
        Bullet newBullet = null;
        switch (direction){
            case 0: // 向上
                newBullet = new Bullet(bulletX - 2, y - 5, direction); // 子弹宽度约为5，所以减去2使其居中
                break;
            case 1: // 向右
                newBullet = new Bullet(x + 40, bulletY - 2, direction);
                break;
            case 2: // 向下
                newBullet = new Bullet(bulletX - 2, y + 40, direction);
                break;
            case 3: // 向左
                newBullet = new Bullet(x - 5, bulletY - 2, direction);
                break;
        }
        bullets.add(newBullet); // 将新子弹添加到列表中
        new Thread(newBullet).start();
    }

    public int getWidth() {
        return Tanksize;
    }
    public int getHeight() {
        return Tanksize;
    }
    public List<Bullet> getBullets() {
        return bullets;
    }
    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }
}
