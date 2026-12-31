package os.intent;

import java.awt.*;
import javax.swing.Icon;

record StoryIcon(int index) implements Icon {
    public int getIconWidth() { return 44; }
    public int getIconHeight() { return 44; }
    public void paintIcon(Component c,Graphics g,int x,int y) {
        Graphics2D p=(Graphics2D)g.create();
        p.translate(x,y);
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        p.setColor(new Color(new int[]{0xbcefdc,0xd7e4fe,0xfde4b9,0xe5dcfe}[index]));
        p.fillRoundRect(0,0,44,44,16,16);
        p.setStroke(new BasicStroke(2,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        p.setColor(Desktop.ink);
        switch(index) {
            case 0 -> {
                p.drawArc(11,11,22,22,10,295);
                p.drawPolyline(new int[]{28,34,36},new int[]{18,21,14},3);
                p.drawPolyline(new int[]{22,22,26},new int[]{15,22,25},3);
            }
            case 1 -> {
                p.drawOval(10,10,24,24);
                p.drawArc(0,12,16,20,-70,140);
                p.drawArc(28,12,16,20,110,140);
            }
            case 2 -> {
                p.drawOval(12,12,10,10);
                p.drawOval(25,14,8,8);
                p.drawArc(8,25,18,14,0,180);
                p.drawArc(24,25,12,12,0,100);
            }
            case 3 -> {
                p.drawRoundRect(10,14,24,16,8,8);
                p.drawLine(22,10,22,14);
                p.fillOval(15,20,4,4);
                p.fillOval(25,20,4,4);
                p.drawLine(14,33,18,33);
                p.drawLine(26,33,30,33);
            }
        }
        p.dispose();
    }
}
