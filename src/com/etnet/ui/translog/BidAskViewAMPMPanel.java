package com.etnet.ui.translog;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.ChartLabel;
import com.etnet.ui.componets.IQLabel;

/**
 * @author jason
 * @date: 2011-02-22
 * @description: Add a remark of AM/PM
 */
public class BidAskViewAMPMPanel extends JPanel {
    public BidAskViewAMPMPanel() {
        super();
        this.createGUI();
    }

    // private ImageLabel buyImageLabel = new ImageLabel();
    // private ImageLabel sellImageLabel = new ImageLabel();

    private BidViewAMPMBar BidBarLabel = new BidViewAMPMBar();
    private AskViewAMPMBar AskBarLabel = new AskViewAMPMBar();

    private IQLabel buyLabel = new IQLabel();
    private IQLabel sellLabel = new IQLabel();


    /**
     * init panel
     */
    public void createGUI() {
        // setImage();
        double height = 20;
        double[][] size = { { 0.10, 0.40, 0.10, 0.40 }, { TableLayout.FILL, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.setOpaque(true);

        // this.add(buyImageLabel, "0,0");
        this.add(BidBarLabel, "0,0");
        this.add(buyLabel, "1,0");
        // this.add(sellImageLabel, "2,0");
        this.add(AskBarLabel, "2,0");
        this.add(sellLabel, "3,0");
        BidBarLabel.setVerticalAlignment(SwingConstants.CENTER);
        buyLabel.setVerticalAlignment(SwingConstants.CENTER);
        AskBarLabel.setVerticalAlignment(SwingConstants.CENTER);
        sellLabel.setVerticalAlignment(SwingConstants.CENTER);
    }

    // public void setImage() {
    // ImageIcon buyImage = ResManager.getIcon(StaticConst.TRANBUY_AM_PM);
    // ImageIcon sellImage = ResManager.getIcon(StaticConst.TRANSELL_AM_PM);
    // buyImageLabel.setIcon(buyImage);
    // sellImageLabel.setIcon(sellImage);
    // }

    public void setColor() {
        Color bgColor = ResManager.getColor("Background_colour");
        Color fgColor = ResManager.getColor("Text");
        this.setBackground(bgColor);
        // BidBarLabel.setForeground(fgColor);
        buyLabel.setForeground(fgColor);
        sellLabel.setForeground(fgColor);
    }

    public void setText() {
        buyLabel.setText(ResManager.getText("TranslogScreen.Bug_AM_PM"));
        sellLabel.setText(ResManager.getText("TranslogScreen.Sell_AM_PM"));

    }

    public void setFont() {
        Font wordsFont = ResManager.getFont("TranslogScreen.BuySellAMPMText");
        buyLabel.setBaseFont(wordsFont);
        sellLabel.setBaseFont(wordsFont);
    }

    // barColor[2] = {new Color(253, 165, 198)};
    Color[] barColors = { new Color(200, 240, 250), new Color(127, 197, 222), new Color(225, 172, 201),
            new Color(255, 202, 222) };

    /**
     * this class draw a bar to show the buy color;
     * 
     * @author Jason
     * @date: 2011-02-28 10:00
     */
    public class BidViewAMPMBar extends ChartLabel {
        public BidViewAMPMBar() {
            super();
            this.createGUI();
        }

        /**
         * init panel
         */
        public void createGUI() {
            this.setOpaque(true);
        }

        int barLength;
        int barHeight;

        //

        public void paint(Graphics g) {
            Color bgColor = ResManager.getColor("Background_colour");
            this.setBackground(bgColor);
            barLength = this.getWidth();// 29
            barHeight = barLength * 17 / 29;// 20
            int startY = barHeight / 4 + 2;
            super.paint(g);
            g.setColor(barColors[0]);
            g.fillRect(0, startY, barLength / 2, barHeight / 2);
            g.setColor(barColors[1]);
            g.fillRect(barLength / 2, startY, barLength, barHeight / 2);
        }
    }

    /**
     * this class draw a bar to show the sell color;
     * 
     * @author Jason
     * @date: 2011-02-28 10:10
     */
    public class AskViewAMPMBar extends ChartLabel {
        public AskViewAMPMBar() {
            super();
            this.createGUI();
        }

        /**
         * init panel
         */
        public void createGUI() {
            this.setOpaque(true);
        }

        int barLength;
        int barHeight;

        //

        public void paint(Graphics g) {
            Color bgColor = ResManager.getColor("Background_colour");
            this.setBackground(bgColor);
            barLength = this.getWidth();// 29
            barHeight = this.getHeight();
            barHeight = barLength * 17 / 29;// 20
            int startY = barHeight / 4 + 2;
            super.paint(g);
            g.setColor(barColors[2]);
            g.fillRect(0, startY, barLength / 2, barHeight / 2);
            g.setColor(barColors[3]);
            g.fillRect(barLength / 2, startY, barLength, barHeight / 2);
            g.setColor(Color.BLACK);
        }
    }
}
