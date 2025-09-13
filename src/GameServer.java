import java.io.*;
import java.net.*;
import java.util.*;

public class GameServer {
    private static final int PORT = 1234;
    private Socket socket1 = null;
    private Socket socket2 = null;
    Tank tank1 = null;
    Tank tank2 = null;
    static MapDrawer mapDrawer;
    int mapshow;
    public static int Bulletcobstacles = 0;
    int GameOver = 0;
    int OtkF = 0;


    public static void main(String[] args) {
        new GameServer().start();
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);
            int id = 0;
            socket1 = serverSocket.accept();
            System.out.println("Client1 connected");
            socket2 = serverSocket.accept();
            System.out.println("Client2 connected");
            tank1 = new Tank(220, 380, 0);
            tank2 = new Tank(220, 80, 2);
            //mapDrawer = new MapDrawer(1);
            ObjectOutputStream out1 = new ObjectOutputStream(socket1.getOutputStream());
            id++;
            out1.writeInt(id);
            out1.flush(); // 确保数据发送

            ObjectInputStream ois1 = new ObjectInputStream(socket1.getInputStream());
            mapshow = ois1.readInt();

            ObjectOutputStream out2 = new ObjectOutputStream(socket2.getOutputStream());
            id++;
            out2.writeInt(id);
            out2.flush();

            ObjectInputStream ois2 = new ObjectInputStream(socket2.getInputStream());
            mapshow = ois2.readInt();

            mapDrawer = new MapDrawer(mapshow);

            new Thread(() -> handleClient(socket1, tank1)).start();
            System.out.println("用户1与服务端正常通信中");
            new Thread(() -> handleClient(socket2, tank2)).start();
            System.out.println("用户2与服务端正常通信中");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleClient(Socket socket, Tank tank){
        try {
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            oos.writeInt(mapshow);
            oos.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        while (true) {
            OtkF = 0;
            updateTank(socket, tank);
            broadcastGameState(socket);
            if(GameOver == 1){
                break;
            }
        }
    }

    private void updateTank(Socket socket, Tank tank) {
        // 根据输入更新坦克状态
        // 示例：如果输入是"move"，则移动坦克
        try {
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            int n = ois.readInt();
            if(n != 4){
                tank.direction = n;
            }
            int move = ois.readInt();
            if(move == 1){
                Tankmove(tank);
            }
            tank.isfire = ois.readInt();
            if(tank.isfire == 1){
                tank.tryShoot();
            }
            BulletToTankCollisions();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private void broadcastGameState(Socket socket) {
        // 将当前游戏状态广播给所有客户端
        // 注意：这里需要实现序列化游戏状态并发送给所有客户端的逻辑
        try {
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            oos.writeObject(tank1);
            oos.writeObject(tank2);
            oos.writeInt(GameOver);
            oos.writeInt(OtkF);
            oos.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean TankToObstacleCollision(Tank tank,int newX, int newY) {
        for (Obstacle obstacle : mapDrawer.getObstacles()) {
            if (!obstacle.isDestroyed()) {
                // 检查坦克的新位置是否与障碍物重叠
                if (newX < obstacle.getX() + obstacle.getWidth() &&
                        newX + tank.getWidth() > obstacle.getX() &&
                        newY < obstacle.getY() + obstacle.getHeight() &&
                        newY + tank.getHeight() > obstacle.getY()) {

                    return true; // 发生碰撞
                }
            }
        }
        return false; // 未发生碰撞
    }

    public boolean TankToTankCollision(Tank tank1, Tank tank2, int newX, int newY){
        // 检查两个坦克的位置是否重叠
        return newX < tank2.x + Tank.Tanksize &&
                newX + Tank.Tanksize > tank2.x &&
                newY < tank2.y + Tank.Tanksize &&
                newY + Tank.Tanksize > tank2.y;
    }

    public void BulletToTankCollisions() {
        // 处理tank1的子弹与tank2的碰撞
        Iterator<Bullet> bulletIterator1 = tank1.getBullets().iterator();
        while (bulletIterator1.hasNext()) {
            Bullet bullet = bulletIterator1.next();
            if (bullet.checkCollisionWithTank(tank2)) {
                // 处理tank2被击中的逻辑
                bulletIterator1.remove(); // 安全删除子弹
                tank2.hp = tank2.hp - 1;
                OtkF = 1;
                if(tank2.hp == 0){
                    GameOver = 1;
                }
                break; // 子弹击中一个坦克后就不再继续
            }
        }

        // 处理tank2的子弹与tank1的碰撞
        Iterator<Bullet> bulletIterator2 = tank2.getBullets().iterator();
        while (bulletIterator2.hasNext()) {
            Bullet bullet = bulletIterator2.next();
            if (bullet.checkCollisionWithTank(tank1)) {
                // 处理tank1被击中的逻辑
                bulletIterator2.remove(); // 安全删除子弹
                tank1.hp = tank1.hp - 1;
                OtkF = 1;
                if(tank1.hp == 0){
                    GameOver = 1;
                }
                break; // 子弹击中一个坦克后就不再继续
            }
        }
    }

    public void Tankmove(Tank tank){
        int screenWidth = mapDrawer.mapSize; // 示例宽度
        int screenHeight = mapDrawer.mapSize; // 示例高度
        int tankWidth = Tank.Tanksize; // 坦克的宽度
        int tankHeight = Tank.Tanksize; // 坦克的高度
        int newX = tank.x;
        int newY = tank.y;
        switch (tank.direction) {
            case 0:
                newY -= tank.pace;
                break;
            case 2:
                newY += tank.pace;
                break;
            case 3:
                newX -= tank.pace;
                break;
            case 1:
                newX += tank.pace;
                break;
        }
        // 检查是否超出边界
        if (newX < 0 || newY < 0 || newX + tankWidth > screenWidth || newY + tankHeight > screenHeight) {
            return; // 如果超出边界，则不移动
        }
        // 检查是否与障碍物碰撞
        if (TankToObstacleCollision(tank,newX, newY)) {
            return; // 如果与障碍物碰撞，则不移动
        }
        // 检查是否与另一辆坦克碰撞
        Tank otherTank = tank == tank1 ? tank2 : tank1; // 获取另一辆坦克
        if (TankToTankCollision(tank, otherTank, newX, newY)) {
            return; // 如果与另一辆坦克碰撞，则不移动
        }
        tank.x = newX;
        tank.y = newY;
    }
}
