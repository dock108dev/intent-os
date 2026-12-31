package os.intent;

import java.awt.*;
import javax.swing.JComponent;

final class Board extends JComponent {
    final RoverGame g;
    Board(RoverGame game) {
        g=game;
        setPreferredSize(new Dimension(410,247));
        setMaximumSize(getPreferredSize());
    }
    protected void paintComponent(Graphics graphics) {
        Graphics2D p=(Graphics2D)graphics.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        p.setFont(Desktop.font(13,true));
        for(int i=0;i<9;i++) {
            int x=i%3*132, y=i/3*82;
            p.setColor(i==4?new Color(0xf2d7ae):i==5?Desktop.mint:new Color(0xdde7e8));
            p.fillRoundRect(x,y,126,76,16,16);
            p.setColor(Desktop.ink);
            p.drawString(""+(char)('A'+i%3)+(i/3+1),x+8,y+19);
            if(i==4 || i==5) p.drawString(i==4?"Loose":"Charge",x+40,y+70);
        }
        p.translate(63+132*g.x(),34+82*g.y());
        p.rotate(g.heading()*Math.PI/2);
        p.setColor(Desktop.teal);
        p.fillOval(-22,-22,44,44);
        p.setColor(Color.WHITE);
        p.fillPolygon(new int[]{0,13,0,-13},new int[]{-15,12,6,12},4);
        p.dispose();
    }
}
