package com.etnet.ui.chart.tvchart;

import java.awt.Graphics;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JPanel;

import com.etnet.ui.chart.commchart.panel.ResizeInterface;
import com.etnet.ui.componets.ChartPanel;

public class TVTabScrollPanel extends JPanel implements ResizeInterface {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    public static final String CHECH_MOVE = "checkMove";
    private ChartPanel chartPanel;
    private int currX = 0;
    private int pauseTime = 12;
    private double ratio;
    public static String CHECH_RIGHT_MOVE = "checkRightMove";
    public static String CHECH_LEFT_MOVE = "checkLeftMove";

    enum Direction {
        left, right
    }

    enum RollType {
        Only_Roll_Left, Only_Roll_Right, None_Roll, Both_Roll
    }

    public TVTabScrollPanel(final ChartPanel chartPanel) {
        this.chartPanel = chartPanel;
        chartPanel.addPropertyChangeListener(new PropertyChangeListener() {
            public void propertyChange(final PropertyChangeEvent evt) {
                int width = getTabTotalWidth();
                if (evt.getPropertyName().equals(CHECH_RIGHT_MOVE)) {
                    if (currX + width < 100 || width <= TVTabScrollPanel.this.getWidth()) {
                        scroll(Direction.right);
                    }
                } else if (evt.getPropertyName().equals(CHECH_LEFT_MOVE)) {
                    if (currX + width > TVTabScrollPanel.this.getWidth()) {
                        scroll(Direction.left);
                    }
                } else if (evt.getPropertyName().equals(CHECH_MOVE)) {
                    int rightX = Integer.parseInt(evt.getNewValue().toString());
                    int rightOffset = rightX + currX;
                    int leftX = Integer.parseInt(evt.getOldValue().toString());
                    int leftOffset = leftX + currX;
                    if (leftOffset <= 10) {
                        scroll(Direction.right);
                    } else if (rightOffset >= TVTabScrollPanel.this.getWidth()) {
                        scroll(Direction.left);
                    }
                }
            }
        });
        this.setLayout(null);
        this.add(chartPanel);
    }

    public int getTabTotalWidth() {
        return chartPanel.getPreferredSize().width;
    }

    public RollType getRollType() {
        int width = getTabTotalWidth();
        if (this.currX < 0) {
            if (this.currX + width <= this.getWidth()) {
                return RollType.Only_Roll_Left;
            } else {
                return RollType.Both_Roll;
            }
        } else {
            if (width > this.getWidth()) {
                return RollType.Only_Roll_Right;
            }
        }
        return RollType.None_Roll;
    }

    public void setRatio(double ratio, double xratio, double yratio) {
        chartPanel.setRatio(ratio);
        chartPanel.setXratio(xratio);
        chartPanel.setYratio(yratio);
        if (this.ratio != ratio) {
            this.ratio = ratio;
            setLocation(this.currX);
        }
    }

    public void setPauseTime(int pauseTime) {
        this.pauseTime = pauseTime;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(this.chartPanel.getBackground());
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
        if (chartPanel.getBounds().width != getTabTotalWidth()) {
            setLocation(this.currX);
        }
    }

    private void setLocation(int currX) {
        this.currX = currX;
        int width = getTabTotalWidth();
        if (width < this.getWidth()) {
            width = this.getWidth();
            this.currX = 0;
            currX = 0;
        }
        chartPanel.setBounds(currX, 0, width, this.getHeight());
        chartPanel.revalidate();
        chartPanel.repaint();
    }

    public void scroll(final Direction direction) {
        int width = getTabTotalWidth();
        int aimX = 0;
        if (Direction.right == direction && currX <= 0) {
            if (Math.abs(currX) <= getWidth() / 2) {
                aimX = 0;
            } else {
                aimX = currX + getWidth() / 2;
            }
            animationRoll(aimX, direction);
        } else if (currX + width >= getWidth()) {
            aimX = currX - getWidth() / 2;
            animationRoll(aimX, direction);
        }
    }

    private void animationRoll(final int aimX, final Direction direction) {
        new Thread(new Runnable() {
            public void run() {
                int speed = 0;
                int tmpCurrX = TVTabScrollPanel.this.currX;
                if (Direction.left == direction) {
                    while (TVTabScrollPanel.this.currX > aimX) {
                        if (TVTabScrollPanel.this.currX >= (tmpCurrX + aimX) / 2) {
                            speed += 2;
                        } else {
                            speed -= 2;
                        }
                        int moveX = TVTabScrollPanel.this.currX - Math.abs(speed);
                        if (moveX < aimX) {
                            moveX = aimX;
                        }
                        setLocation(moveX);
                        try {
                            Thread.sleep((long) (pauseTime / chartPanel.getXratio()));
                        } catch (InterruptedException e) {
                            //e.printStackTrace();
                        }
                    }
                } else {
                    while (TVTabScrollPanel.this.currX < aimX) {
                        if (TVTabScrollPanel.this.currX <= (tmpCurrX + aimX) / 2) {
                            speed += 2;
                        } else {
                            speed -= 2;
                        }
                        int moveX = TVTabScrollPanel.this.currX + Math.abs(speed);
                        if (moveX > aimX) {
                            moveX = aimX;
                        }
                        setLocation(moveX);
                        try {
                            Thread.sleep((long) (pauseTime / chartPanel.getXratio()));
                        } catch (InterruptedException e) {
                            //e.printStackTrace();
                        }
                    }
                }
                fireOneScrollCompleted();
            }
        }).start();
    }

    protected void fireOneScrollCompleted() {
        // TODO Auto-generated method stub

    }

}
