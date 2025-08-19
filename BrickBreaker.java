import java.awt.*;
import javax.swing.Timer;
import javax.swing.*;
import java.awt.event.*;
import javax.swing.JFrame;
import java.util.*;
import javax.imageio.*;
import java.io.*;

public class BrickBreaker{
    public static void main(String[] args) {
        //initialization handing over to "FinalProjectGame" class
        JFrame frame = new JFrame();
        frame.setBounds(0,0,1500,800);
        FinalProjectGame game = new FinalProjectGame(frame.getGraphics());
        frame.setTitle("notgraphwars :(");
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(game);
        frame.setVisible(true);
  

    }
}
//Ball Class
class Ball{
    public int x;
    public int y;
    public int radius;
    public int VelocityX;
    public int VelocityY;
    public int ballCenterX;
    public int ballCenterY;
    public Ball(int x, int y, int radius, int VelocityX, int VelocityY){
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.VelocityX = VelocityX;
        this.VelocityY = VelocityY;
        this.ballCenterX = x+radius;
        this.ballCenterY = y+radius;
    }
}
//brick class
class brick{
    public int x;
    public int y;
    public int width;
    public int height;

    public brick(int x, int y, int width, int height){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

}
//StrongBrick Class
class StrongBrick extends brick{
    public Color colorCoded[] = {Color.ORANGE, Color.YELLOW, new Color(255,223,142)};
    public int numLives;
    public StrongBrick(int x, int y, int width, int height, int numLives){
        super(x,y,width,height);
        this.numLives = numLives;
    }
}
class FinalProjectGame extends JPanel implements MouseListener, MouseMotionListener,ActionListener,KeyListener{
    //This initializes the project
    public static boolean BlindingGoingUp = true;
    private static int TextBoxSizeX = 200;
    private static int TextBoxSizeY= 10;
    private static Image background; 
    public static String NotgraphWarsFont = "Wlmsl";
    private static int TextBoxX = 400;
    private static int TextBoxY = 600;
    public static boolean TextBoxGoingUp = true;
    private static int FrameSpeed = 3; //lower num = higher speed
    private static int frameCount = 0;
    private static double Score = 10000;
    private static int gameScreen = 3;
    static Timer t;
    private static boolean isCollidePaddle = false;
    private static boolean AddX = false;
    private static boolean AddY = false;
    private static int speedPaddle = 10;
    private static Ball b = new Ball(400,400,30,2,2);
    ArrayList<brick> BrickArr = new ArrayList<brick>();
    public static boolean isCollided = false;
    //initialization of variables
    
    public FinalProjectGame(Graphics g){
        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        t = new Timer(FrameSpeed, this); 
        t.start();
        try{        
            background = ImageIO.read(new File("TitleScreen Best.png"));
        }catch(Exception e){
            System.out.println(e);
        }
        //Basic initializaitons
       

    }
    public void paint(Graphics g){
        if (gameScreen == 0){
            //maingame
            
            if(BrickArr.size() == 0){
                gameScreen = 2;
            }
            if (!(FrameSpeed == 3)){
                Score-=50;
                
            }
            if (Score <= 0){
                gameScreen = 1;
            }
       
            g.setColor(Color.BLACK);
            g.fillRect(0, 0,1500,800);
            g.setColor(new Color(87,21,251));
            g.setFont(new Font(NotgraphWarsFont,Font.BOLD, 50));
            //Drawing of Score's X position depends on the length of Score in order for the end of the Score to hug the right end of the wall
            g.drawString("Score: " + (int)Score, 1150+ ((5-((""+(int)Score).length()))*20),700);
            //draws background + score
            if(TextBoxGoingUp && TextBoxY > 500){
                TextBoxY-=1;
            }else{
                TextBoxGoingUp = false;
            }
            if (!TextBoxGoingUp && TextBoxY < 700){
                TextBoxY+=1;
            }else{
                TextBoxGoingUp = true;
            }
            
            if (frameCount%300 == 0){
                isCollidePaddle = false;
            }
          
            if (Math.abs(b.VelocityX) >= 8){
                b.VelocityX/= 2;
            }
            //below is brick collision
            for (brick c: new ArrayList<>(BrickArr)){
                try{
                    //has to be in a try statement, some bricks in the arraylist aren't Strongbricks
                    StrongBrick d = (StrongBrick) c;
                    g.setColor(d.colorCoded[3-d.numLives]);
                    if (isBallInRange(c.x, c.y, c.width, c.height, b) && !isCollided){
                        b.VelocityX *= 1.5;
                        isCollidePaddle = false;
                        isCollided = true;
                        d.numLives-=1;
                        if (d.numLives == 0){
                            BrickArr.remove(c);
                            Score += 500;
                        }
                        
                        if (b.x+b.radius-b.VelocityX <= c.x || b.x-b.VelocityX >= c.x+c.width){
                            b.VelocityX = -b.VelocityX;
                        }else{
                            b.VelocityY = -b.VelocityY;
                        }
                        
                    }
                    
                    c=d;
                    
                }catch (ClassCastException e){
                    g.setColor(new Color(255,0,0));
                    if (isBallInRange(c.x, c.y, c.width, c.height, b) && !isCollided){
                        b.VelocityX *= 1.5;
                        isCollided = true;
                        BrickArr.remove(c);
                        Score+=250;
                        if (b.x+b.radius-b.VelocityX <= c.x || b.x-b.VelocityX >= c.x+c.width){
                            b.VelocityX = -b.VelocityX;
                        }else{
                            b.VelocityY = -b.VelocityY;
                        }
                    
                        
                    }
                }
                
                g.fillRect(c.x, c.y,c.width,c.height);
                
                
            }

            isCollided = false;
            //end of brick collision
            //Start of drawing. ball
            g.setColor(new Color(123,234,132,123));
            g.fillRoundRect(TextBoxX, TextBoxY,TextBoxSizeX,TextBoxSizeY,10,10);
            g.setColor(new Color(132,213,212,122));
            g.fillOval(b.x,b.y,b.radius,b.radius);
            
            //basic ball movement
            b.x += b.VelocityX;
            b.y += b.VelocityY;
            
            //Paddle Moving Up and Down Constantly
            if(AddX && TextBoxX > speedPaddle){

                TextBoxX -= speedPaddle;

            }
            if (AddY && TextBoxX+TextBoxSizeX < 1500-speedPaddle ){
                TextBoxX += speedPaddle;
            }

            //Paddle Collision
            if (!isCollidePaddle && isBallInRange(TextBoxX, TextBoxY,TextBoxSizeX, TextBoxSizeY, b)){
                isCollidePaddle = true;
                if (b.x+b.radius/2 > TextBoxX+TextBoxSizeX/2){
                    b.VelocityX = Math.abs(b.VelocityX);
                }else{
                    b.VelocityX = -(Math.abs(b.VelocityX));
                }
                int sign = b.VelocityX/Math.abs(b.VelocityX);
                b.VelocityX = (Math.abs(b.VelocityX)+(Math.abs(b.x+b.radius/2 - (TextBoxX + TextBoxSizeX/2))/30))*sign;
                b.VelocityY = -b.VelocityY;  
            

            }
            //Hitting the sides collision
            if (b.x <= 0){
                b.x = 0;
                b.VelocityX = -b.VelocityX;
            }
            if (b.x + b.radius >= 1500){
                b.VelocityX = -b.VelocityX;
            }
            if (b.y <= 0){
                b.y = 0;
                b.VelocityY = -b.VelocityY;
                isCollidePaddle = false;
            }
            if (b.y+b.radius >= 775){
                Score -= 5000;
                b.VelocityY = -b.VelocityY;
            }
            
            
       
        }else if(gameScreen == 1){
            //Lose Screen
            g.setColor(Color.BLACK);
            g.fillRect(0,0,1500,800);
            g.setColor(Color.RED);
            g.setFont(new Font(NotgraphWarsFont,Font.BOLD, 150));
            g.drawString("You Suck", 450,400);
            g.setColor(new Color(123,234,132));
            g.fillRect(500,500,500,100);
            g.setColor(Color.RED);
            g.setFont(new Font(NotgraphWarsFont,Font.BOLD, 50));
            g.drawString("Press Q to restart", 540,560);
            g.setColor(new Color(87,21,251));
            g.drawString("Score: " + (int)Score, 1150+ ((5-((""+(int)Score).length()))*20),700);
        }else if(gameScreen == 2){
            //Win Screen
            g.setColor(Color.BLACK);
            g.fillRect(0,0,1500,800);
            g.setColor(Color.RED);
            g.setFont(new Font(NotgraphWarsFont,Font.BOLD, 150));
            g.drawString("Your Okay", 350,400);
            g.setColor(new Color(123,234,132));
            g.fillRect(500,500,500,100);
            g.setColor(Color.RED);
            g.setFont(new Font(NotgraphWarsFont,Font.BOLD, 50));
            g.drawString("Press Q to restart", 540,560);
            g.setColor(new Color(87,21,251));
            g.drawString("Score: " + (int)Score, 1150+ ((5-((""+(int)Score).length()))*20),700);
            

        }else if(gameScreen == 3){
            //TitlePage/Menu
            g.drawImage(background,0,0,null);
            
        }
    

    }
    //Ball Collision Detection Method
    public boolean isBallInRange(int x, int y, int width, int height, Ball b){
        if((b.y + b.radius >= y && (b.y <= y+height)) && (b.x + b.radius >= x) && (b.x <= x+width) ){
            return true;
        }
        return false;
        
        
    }

    public void mousePressed(MouseEvent e){
        
    }
    public void mouseReleased(MouseEvent e){

    }
    public void mouseExited(MouseEvent e){

    }
    public void mouseClicked(MouseEvent e){
       
    }
    public void mouseEntered(MouseEvent e){

    }
    public void mouseMoved(MouseEvent e){
      
    }
    public void mouseDragged(MouseEvent e){

    }
    public void actionPerformed(ActionEvent e){
      
        frameCount++;
        repaint();

     }
    public void keyPressed(KeyEvent e){
        //Handles all Keys
        if (e.getKeyChar() == 'a' || e.getKeyCode() == KeyEvent.VK_LEFT){
            AddX= true;
        }else if(e.getKeyChar() == 'd' || e.getKeyCode() == KeyEvent.VK_RIGHT){
            AddY = true;
        }else if (e.getKeyChar() == 'j'){
            
        
            FrameSpeed = 100;
            if (!isCollidePaddle && isBallInRange(TextBoxX, TextBoxY,TextBoxSizeX, TextBoxSizeY, b)){
                isCollidePaddle = true;
                if (b.x+b.radius/2 > TextBoxX+TextBoxSizeX/2){
                    b.VelocityX = Math.abs(b.VelocityX);
                }else{
                    b.VelocityX = -(Math.abs(b.VelocityX));
                }
                int sign = b.VelocityX/Math.abs(b.VelocityX);
                b.VelocityX = (Math.abs(b.VelocityX)+(Math.abs(b.x+b.radius/2 - (TextBoxX + TextBoxSizeX/2))/30))*sign;
                b.VelocityY = -b.VelocityY;  
            

            }
            t.setDelay(FrameSpeed);
        
        }else if (e.getKeyChar() == 'q' && (gameScreen == 1||gameScreen==2)){
            b = new Ball(400,400,30,2,2);
            TextBoxY = 600;
            TextBoxX = 600;
            TextBoxGoingUp = false;
            BrickArr = new ArrayList<brick>();
            gameScreen = 3;

        
    }else if(gameScreen == 3 && e.getKeyCode() == 32){
        isCollidePaddle = false;
        frameCount = 0;
        BrickArr = new ArrayList<brick>();
        Score = 10000;
        for (int i = 0; i < 400; i+= 100){
            for (int j = 0; j < 1500; j+= 200){
                int k = (int)(Math.random()*101+1);
                if(k > 70){
                    BrickArr.add(new StrongBrick(j,i, 100, 20, 3));
                }else{
                    BrickArr.add(new brick(j,i,100,20));
                }
            }
        }
        gameScreen = 0;
    }
    }
    
    public void keyReleased(KeyEvent e){
        if (e.getKeyChar() == 'a' || e.getKeyCode() == KeyEvent.VK_LEFT){
            AddX= false;
        }else if(e.getKeyChar() == 'd'|| e.getKeyCode() == KeyEvent.VK_RIGHT){
            AddY = false;
        }else if(e.getKeyChar() == 'j'){
            FrameSpeed = 3;
            t.setDelay(FrameSpeed);
        }
    }
    public void keyTyped(KeyEvent e){
        
       
    }
}
