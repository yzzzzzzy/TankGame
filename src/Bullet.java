import java.awt.*;
import java.io.Serializable;

public class Bullet implements Runnable, Serializable {
    int x, y;
    int direction;
    public int pace = 8;
    public static final int Bulletsize = 5;
    boolean islive = true;

    public Bullet(int x, int y, int direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
    }

    // 检测子弹与坦克的碰撞
    public boolean checkCollisionWithTank(Tank tank) {
        return x < tank.x + Tank.Tanksize &&
                x + Bulletsize > tank.x &&
                y < tank.y + Tank.Tanksize &&
                y + Bulletsize > tank.y;
    }

    // 检测子弹与障碍物的碰撞
    public boolean checkCollisionWithObstacle(Obstacle obstacle) {
        return x < obstacle.getX() + obstacle.getWidth() &&
                x + Bulletsize > obstacle.getX() &&
                y < obstacle.getY() + obstacle.getHeight() &&
                y + Bulletsize > obstacle.getY();
    }

    @Override
    public void run() {
        while (islive) {
            // 子弹移动逻辑
            move();
            // 检测子弹与障碍物的碰撞
            boolean collided = false;
            for (Obstacle obstacle : GameServer.mapDrawer.getObstacles()) { // 假设GameServer有一个静态的mapDrawer对象，其中包含所有障碍物
                if (checkCollisionWithObstacle(obstacle)) {
                    islive = false;// 碰撞后子弹消失
                    collided = true;
                    break; // 退出循环
                }
            }
            GameServer.Bulletcobstacles = collided ? 1 : 0;

            if (!islive) {
                break; // 如果子弹已经消失，则退出循环
            }
            try {
                Thread.sleep(50); // 控制子弹移动速度
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void move() {
        // 根据方向移动子弹
        switch (direction) {
            case 0:
                y -= pace;
                break;
            case 2:
                y += pace;
                break;
            case 3:
                x -= pace;
                break;
            case 1:
                x += pace;
                break;
        }
    }
}