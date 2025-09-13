import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class DrawCircle extends JFrame {
    private MYpanel mp = null;

    public static void main(String[] args) {
        new DrawCircle();
    }

    public DrawCircle() {
        mp = new MYpanel();
        Thread thread = new Thread(mp);
        thread.start();
        this.add(mp);
        this.setSize(515, 530);
        //this.pack();
        this.addKeyListener(mp);
        this.addMouseListener(mp);
        this.setVisible(true);
        this.setFocusable(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}

class MYpanel extends JPanel implements KeyListener, Runnable, MouseListener {
    int page = 1;
    volatile int dir = 4;
    volatile int fire = 0;
    volatile int move = 0;
    int playid;
    int bgmStay = 0;
    int mapshow = 1;

    musicStuff music = new musicStuff();

    private Socket socket = null;
    private final Object lock = new Object();

    Tank tank1 = null;
    Tank tank2 = null;
    MapDrawer mapDrawer;
    //Bullet bullet1 = null;
    Image tankImage1_0;
    Image tankImage1_1;
    Image tankImage1_2;
    Image tankImage1_3;

    Image tankImage2_0;
    Image tankImage2_1;
    Image tankImage2_2;
    Image tankImage2_3;

    Image pageImage1;
    Image pageImage2;
    Image pageImage3;
    Image pageImage4;

    Image hp0;
    Image hp1;

    Image bk1;
    Image bk2;

    public MYpanel() {
        tank1 = new Tank(220, 380, 0);
        tank2 = new Tank(220, 80, 2);
        tankImage1_0 = Toolkit.getDefaultToolkit().getImage("img/tank1_image0.png");
        tankImage1_1 = Toolkit.getDefaultToolkit().getImage("img/tank1_image1.png");
        tankImage1_2 = Toolkit.getDefaultToolkit().getImage("img/tank1_image2.png");
        tankImage1_3 = Toolkit.getDefaultToolkit().getImage("img/tank1_image3.png");

        tankImage2_0 = Toolkit.getDefaultToolkit().getImage("img/tank2_image0.png");
        tankImage2_1 = Toolkit.getDefaultToolkit().getImage("img/tank2_image1.png");
        tankImage2_2 = Toolkit.getDefaultToolkit().getImage("img/tank2_image2.png");
        tankImage2_3 = Toolkit.getDefaultToolkit().getImage("img/tank2_image3.png");

        pageImage1 = Toolkit.getDefaultToolkit().getImage("img/page1_image.png");
        pageImage2 = Toolkit.getDefaultToolkit().getImage("img/page2_image.png");
        pageImage3 = Toolkit.getDefaultToolkit().getImage("img/page3_image.png");

        hp0 = Toolkit.getDefaultToolkit().getImage("img/hp0.png");
        hp1 = Toolkit.getDefaultToolkit().getImage("img/hp1.png");

        bk1 = Toolkit.getDefaultToolkit().getImage("img/bk1.png");
        bk2 = Toolkit.getDefaultToolkit().getImage("img/bk2.png");
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if(page == 4){//游戏界面
            mapDrawer = new MapDrawer(mapshow);
            g.fillRect(0, 0, 500, 500);
            mapDrawer.drawMap(g,this); // 调用MapDrawer的绘制方法

            drawTank(tank1.x, tank1.y, g, tank1.direction, 0);
            drawTank(tank2.x, tank2.y, g, tank2.direction, 1);

            drawhp(g);//绘制hp

            for(Bullet bullet : tank1.bullets) {
                if(bullet.islive) {
                    g.setColor(Color.RED); // 设置子弹颜色
                    g.fillRect(bullet.x, bullet.y, 5, 5); // 使用fillRect绘制子弹
                }
            }
            for(Bullet bullet : tank2.bullets) {
                if(bullet.islive) {
                    g.setColor(Color.CYAN); // 设置子弹颜色
                    g.fillRect(bullet.x, bullet.y, 5, 5); // 使用fillRect绘制子弹
                }
            }

            if(bgmStay == 0){
                bgmStay = 1;
                music.playMusicLoop("mus/bgm.wav");
            }

        }
        else if(page == 3){//准备界面
            g.drawImage(pageImage3, 0, 0, this);
            g.setColor(Color.WHITE);
            g.setFont(new Font("宋体", Font.BOLD, 20));
            g.drawString("进行匹配",200, 410);
            BufferedImage image = null;
            if(mapshow == 1){
                try {
                    image = ImageIO.read(new File("img/bk1_image.png"));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            else if(mapshow == 2){
                try {
                    image = ImageIO.read(new File("img/bk2_image.png"));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            Graphics2D g2d = (Graphics2D) g;
            // 目标位置
            int x = 150; // 指定x位置
            int y = 105;  // 指定y位置

            // 缩放比例
            double scaleX = 0.4; // 缩放为原来的50%
            double scaleY = 0.4; // 缩放为原来的50%
            // 创建一个变换对象
            AffineTransform at = new AffineTransform();
            // 设置平移变换
            at.translate(x, y);
            // 设置缩放变换
            at.scale(scaleX, scaleY);
            g2d.drawImage(image, at, this);
        }
        else if(page == 2){//说明界面
            g.drawImage(pageImage2, 0, 0, this);
            g.setColor(Color.WHITE);
            g.setFont(new Font("宋体", Font.BOLD, 20));
            g.drawString("操作指南：",50, 50);
            g.drawString("AD左右移动 WS上下移动 按J发射子弹",50, 120);
            g.drawString("如何开始：",50, 190);
            g.drawString("双方点击开始游戏->",50, 240);
            g.drawString("选择地图后双方点击进行匹配即可开始游戏",50, 265);
            g.drawString("游戏目标：",50, 330);
            g.drawString("敌方血量清零",50, 400);
        }
        else if(page == 1){//菜单界面
            g.drawImage(pageImage1, 0, 0, this);
            g.setColor(Color.WHITE);
            g.setFont(new Font("宋体", Font.BOLD, 20));
            g.drawString("开始游戏",340, 245);
            g.drawString("游戏说明",340, 330);
            g.drawString("退出游戏",340, 410);
            g.setColor(Color.BLACK);
            g.setFont(new Font("宋体", Font.BOLD, 60));
            g.drawString("坦克大战",50, 60);
        }
        else if(page == 5){
            try {
                socket.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            g.drawImage(pageImage2, 0, 0, this);
            if(tank1.hp != 0){
                g.drawImage(tankImage1_0, 210, 210, this);
            }
            else if(tank2.hp != 0){
                g.drawImage(tankImage2_0, 210, 210, this);
            }
            g.setColor(Color.red);
            g.setFont(new Font("宋体", Font.BOLD, 20));
            g.drawString("Win!",280, 240);
        }
    }

    //绘制坦克
    public void drawTank(int x, int y, Graphics g, int direct, int type) {
        Image tankImage0 = null;
        Image tankImage1 = null;
        Image tankImage2 = null;
        Image tankImage3 = null;
        switch (type) {
            case 0:
                tankImage0 = tankImage1_0;  // Replace with your actual Image instance
                tankImage1 = tankImage1_1;
                tankImage2 = tankImage1_2;
                tankImage3 = tankImage1_3;
                break;
            case 1:
                tankImage0 = tankImage2_0;  // Replace with your actual Image instance
                tankImage1 = tankImage2_1;
                tankImage2 = tankImage2_2;
                tankImage3 = tankImage2_3;
                break;
            default:
                return;  // Exit if type is invalid
        }
        switch (direct) {
            case 0:
                g.drawImage(tankImage0, x, y, this);
                break;
            case 1:
                g.drawImage(tankImage1, x, y, this);
                break;
            case 2:
                g.drawImage(tankImage2, x, y, this);
                break;
            case 3:
                g.drawImage(tankImage3, x, y, this);
                break;
            default:
                return;
        }

    }

    //绘制hp
    public void drawhp(Graphics g) {
        //tank1
        if(tank1.hp == 3){
            g.drawImage(hp0, 500-34, 500-50 , this);
            g.drawImage(hp0, 500-34, 500-90 , this);
            g.drawImage(hp0, 500-34, 500-130 , this);
        }
        else if(tank1.hp == 2){
            g.drawImage(hp0, 500-34, 500-50 , this);
            g.drawImage(hp0, 500-34, 500-90 , this);
            g.drawImage(hp1, 500-34, 500-130 , this);
        }
        else if(tank1.hp == 1){
            g.drawImage(hp0, 500-34, 500-50 , this);
            g.drawImage(hp1, 500-34, 500-90 , this);
            g.drawImage(hp1, 500-34, 500-130 , this);
        }

        //tank2
        if(tank2.hp == 3){
            g.drawImage(hp0, 500-34, 10, this);
            g.drawImage(hp0, 500-34, 50, this);
            g.drawImage(hp0, 500-34, 90, this);
        }
        else if(tank2.hp == 2){
            g.drawImage(hp0, 500-34, 10, this);
            g.drawImage(hp0, 500-34, 50 , this);
            g.drawImage(hp1, 500-34, 90 , this);
        }
        else if(tank2.hp == 1){
            g.drawImage(hp0, 500-34, 10, this);
            g.drawImage(hp1, 500-34, 50 , this);
            g.drawImage(hp1, 500-34, 90 , this);
        }
    }

    //键盘部分
    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        synchronized (lock) {
            if (e.getKeyCode() == KeyEvent.VK_W) {
                dir = 0;
                move = 1;
            } else if (e.getKeyCode() == KeyEvent.VK_D) {
                dir = 1;
                move = 1;
            } else if (e.getKeyCode() == KeyEvent.VK_S) {
                dir = 2;
                move = 1;
            } else if (e.getKeyCode() == KeyEvent.VK_A) {
                dir = 3;
                move = 1;
            } else {
                dir = 4;
            }
            if (e.getKeyCode() == KeyEvent.VK_J) {
                fire = 1;
                music.playMusicOne("mus/zd.wav");
            }
        }
        this.repaint();

    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    //鼠标部分
    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        int mouseX = e.getX();
        int mouseY = e.getY();

        if(page == 1){
            if(mouseX >= 280 && mouseX <= 480 && mouseY >= 215 && mouseY <= 295){
                page = 3;
                music.playMusicOne("mus/an.wav");
            }
            else if(mouseX >= 280 && mouseX <= 480 && mouseY >= 320 && mouseY <= 380){
                page = 2;
                music.playMusicOne("mus/an.wav");
            }
            else if(mouseX >= 280 && mouseX <= 480 && mouseY >= 400 && mouseY <= 460){
                music.playMusicOne("mus/an.wav");
                System.exit(0); // 退出程序
            }
        }
        else if(page == 2){
            page = 1;
            music.playMusicOne("mus/an.wav");
        }
        else if(page == 3){
            if(mouseX >= 70 && mouseX <= 425 && mouseY >= 370 && mouseY <= 430){
                music.playMusicOne("mus/an.wav");
                try {
                    socket = new Socket("10.237.147.217", 1234);
                    if(platerready(socket)){
                        page = 4;
                        new Thread(() -> handleServer(socket)).start();
                    }
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
            else if(mouseX >= 40 && mouseX <= 95 && mouseY >= 165 && mouseY <= 240){
                music.playMusicOne("mus/an.wav");
                mapshow++;
                if(mapshow > 2){
                    mapshow = 1;
                }
            }
            else if(mouseX >= 395 && mouseX <= 460 && mouseY >= 170 && mouseY <= 240){
                music.playMusicOne("mus/an.wav");
                mapshow++;
                if(mapshow > 2){
                    mapshow = 1;
                }
            }

        }
        else if(page == 5){
            System.exit(0);
        }
        this.repaint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }


    //用户线程
    public void handleServer(Socket socket){
        try {
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            mapshow = ois.readInt();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        while(true){
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            try {
                ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                int currentDir, currentFire, currentMove;
                synchronized (lock) {
                    currentDir = dir;
                    currentFire = fire;
                    currentMove = move;
                }
                oos.writeInt(currentDir);
                oos.writeInt(currentMove);
                oos.writeInt(currentFire);
                oos.flush();

                ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
                tank1 = (Tank)ois.readObject();
                tank2 = (Tank)ois.readObject();
                int f1 = ois.readInt();
                if(f1 != 0){
                    page = 5;
                    break;
                }
                int f2 = ois.readInt();
                if(f2 != 0){
                    music.playMusicOne("mus/hp.wav");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }


    //两个用户都准备好
    public boolean platerready(Socket socket){
        boolean flag = false;
        int twoready = 0;
        try {
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            while (ois.available() == 0) {
                try {
                    Thread.sleep(100); // 等待数据到达
                    System.out.println("用户等待中......");
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            twoready = ois.readInt();
            playid = twoready;
            if(twoready!=0){
                flag = true;
                ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                oos.writeInt(mapshow);
                oos.flush();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return flag;
    }


    //改变数据的方法集合
    public void ChangeDate(){
        synchronized (lock) {
            fire = 0;
        }
        synchronized (lock) {
            move = 0;
        }
    }


    //渲染线程
    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            ChangeDate();
            this.repaint();
        }
    }
}