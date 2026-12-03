package app.gui;

import javax.swing.JButton;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


public class ModernButton extends JButton{

    //-------------------------------------------fields-------------------------------------------

    private static final int ANIMATION_INTERVAL_MS = 15;
    private static final float TRANSITION_SPEED = 0.22f;

    private Color baseColor;
    private Color hoverColor;
    private Color pressColor;
    private Color currentColor;
    private Color targetColor;
    private Color borderColor;
    private int cornerRadius = 10;

    private boolean hovered = false;
    private boolean pressed = false;
    private final Timer transitionTimer;

    //-------------------------------------------constructor-------------------------------------------

    public ModernButton(String text, Color baseColor, Color hoverColor, Color pressColor){
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.pressColor = pressColor;
        this.currentColor = baseColor;
        this.targetColor = baseColor;
        this.borderColor = new Color(255, 255, 255, 45);

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(9, 16, 9, 16));

        this.transitionTimer = new Timer(ANIMATION_INTERVAL_MS, e -> stepTransition());

        addMouseListener(new MouseAdapter(){
            @Override
            public void mouseEntered(MouseEvent e){
                if(!isEnabled()){
                    return;
                }
                hovered = true;
                updateTargetColor();
            }

            @Override
            public void mouseExited(MouseEvent e){
                hovered = false;
                pressed = false;
                updateTargetColor();
            }

            @Override
            public void mousePressed(MouseEvent e){
                if(!isEnabled()){
                    return;
                }
                pressed = true;
                updateTargetColor();
            }

            @Override
            public void mouseReleased(MouseEvent e){
                pressed = false;
                updateTargetColor();
            }

        });//MouseAdapter

    }//constructor

    //-------------------------------------------getters and setters-------------------------------------------

    public void setColors(Color baseColor, Color hoverColor, Color pressColor){
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.pressColor = pressColor;
        updateTargetColor();
    }

    public void setCornerRadius(int cornerRadius){
        this.cornerRadius = Math.max(0, cornerRadius);
        repaint();
    }

    @Override
    public void setEnabled(boolean enabled){
        super.setEnabled(enabled);
        if(!enabled){
            hovered = false;
            pressed = false;
        }
        updateTargetColor();
    }

    //-------------------------------------------methods-------------------------------------------

    private void updateTargetColor(){
        if(!isEnabled()){
            targetColor = darken(baseColor, 0.55f);
        }
        else if(pressed){
            targetColor = pressColor;
        }
        else if(hovered){
            targetColor = hoverColor;
        }
        else{
            targetColor = baseColor;
        }

        if(!transitionTimer.isRunning()){
            transitionTimer.start();
        }
    }

    private void stepTransition(){
        int r = lerp(currentColor.getRed(), targetColor.getRed(), TRANSITION_SPEED);
        int g = lerp(currentColor.getGreen(), targetColor.getGreen(), TRANSITION_SPEED);
        int b = lerp(currentColor.getBlue(), targetColor.getBlue(), TRANSITION_SPEED);
        int a = lerp(currentColor.getAlpha(), targetColor.getAlpha(), TRANSITION_SPEED);

        currentColor = new Color(r, g, b, a);
        repaint();

        if(isClose(currentColor, targetColor)){
            currentColor = targetColor;
            transitionTimer.stop();
            repaint();
        }
    }

    private static int lerp(int start, int end, float factor){
        int diff = end - start;
        if(Math.abs(diff) <= 1){
            return end;
        }
        return start + Math.round(diff * factor);
    }

    private static boolean isClose(Color c1, Color c2){
        return (
            Math.abs(c1.getRed() - c2.getRed()) <= 1
            && Math.abs(c1.getGreen() - c2.getGreen()) <= 1
            && Math.abs(c1.getBlue() - c2.getBlue()) <= 1
            && Math.abs(c1.getAlpha() - c2.getAlpha()) <= 1
        );
    }

    private static Color darken(Color color, float factor){
        return new Color(
            Math.round(color.getRed() * factor),
            Math.round(color.getGreen() * factor),
            Math.round(color.getBlue() * factor),
            color.getAlpha()
        );
    }

    @Override
    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(currentColor);
        g2.fillRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        if(hovered && isEnabled()){
            g2.setColor(new Color(255, 255, 255, 110));
        }
        else{
            g2.setColor(borderColor);
        }

        g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);
    }//paintComponent

}//class ModernButton

