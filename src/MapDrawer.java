import javax.swing.*;
import java.awt.*;
import java.awt.image.ImageObserver;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MapDrawer implements Serializable {
    private List<Obstacle> obstacles;
    //private Graphics graphics;
    final int wallThickness = 10; // 墙壁的厚度
    final int mapSize = 500;
    Image bk = null;

    public MapDrawer(int n) {
        obstacles = new ArrayList<>();
        if(n == 1){
            bk = Toolkit.getDefaultToolkit().getImage("img/bk1_image.png");
            initObstacles1();
        }
        else if(n == 2){
            bk = Toolkit.getDefaultToolkit().getImage("img/bk2_image.png");
            initObstacles2();
        }
    }

    public void drawMap(Graphics g, JPanel jPanel) {
        g.drawImage(bk, 0, 0, jPanel);

        g.setColor(Color.GRAY); // 设置障碍物颜色
        for (Obstacle obstacle : obstacles) {
            if (!obstacle.isDestroyed()) { // 只绘制未被破坏的障碍物
                g.fillRect(obstacle.getX(), obstacle.getY(), obstacle.getWidth(), obstacle.getHeight());
            }
        }
    }
    private void initObstacles1() {
        // 初始化障碍物
        obstacles.add(new Obstacle(60, 100, 90, 10,false));
        obstacles.add(new Obstacle(60, 390, 90, 10,false));
        obstacles.add(new Obstacle(350, 100, 80, 10,false));
        obstacles.add(new Obstacle(350, 390, 80, 10,false));
        obstacles.add(new Obstacle(245, 200, 10, 100,false));
        obstacles.add(new Obstacle(200, 245, 100, 10,false));
        final int wallThickness = 10; // 墙壁的厚度
        final int mapSize = 500; // 地图的大小
        // 上边墙壁
        obstacles.add(new Obstacle(0, 0, mapSize, wallThickness,false));
        // 下边墙壁
        obstacles.add(new Obstacle(0, mapSize - wallThickness, mapSize, wallThickness,false));
        // 左边墙壁
        obstacles.add(new Obstacle(0, 0, wallThickness, mapSize,false));
        // 右边墙壁
        obstacles.add(new Obstacle(mapSize - 36, 0, 36, mapSize,false));
        // 可以根据需要添加更多障碍物或其他地图元素
    }
    private void initObstacles2() {
        // 初始化障碍物
        obstacles.add(new Obstacle(0, 95, 80, 10,false));
        obstacles.add(new Obstacle(295, 0, 10, 80,false));
        obstacles.add(new Obstacle(420, 395, 80, 10,false));
        obstacles.add(new Obstacle(95, 420, 10, 80,false));
        obstacles.add(new Obstacle(170, 290, 80, 10,false));
        obstacles.add(new Obstacle(245, 200, 10, 100,false));
        obstacles.add(new Obstacle(250, 200, 80, 10,false));
        final int wallThickness = 10; // 墙壁的厚度
        final int mapSize = 500; // 地图的大小
        // 上边墙壁
        obstacles.add(new Obstacle(0, 0, mapSize, wallThickness,false));
        // 下边墙壁
        obstacles.add(new Obstacle(0, mapSize - wallThickness, mapSize, wallThickness,false));
        // 左边墙壁
        obstacles.add(new Obstacle(0, 0, wallThickness, mapSize,false));
        // 右边墙壁
        obstacles.add(new Obstacle(mapSize - 36, 0, 36, mapSize,false));
        // 可以根据需要添加更多障碍物或其他地图元素
    }
    // 可以添加更多方法，例如添加或移除障碍物
    public List<Obstacle> getObstacles() {
        return obstacles;
    }
}