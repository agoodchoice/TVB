package com.etnet.ui.mutiquote;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import com.etnet.ui.componets.IQLabel;

public class LayoutIconLabel extends IQLabel {
    private int currLayoutStyle = LayoutInfo.TOP_1_BOTTOM_1;
    private int horizontalGap = 5;
    private int verticalGap = 5;

    public LayoutIconLabel() {
        super();
    }

    public LayoutIconLabel(int horizontalGap, int verticalGap) {
        this();
        this.horizontalGap = horizontalGap;
        this.verticalGap = verticalGap;
    }

    @Override
    protected void paintComponent(Graphics g) {
        ((Graphics2D) (g)).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = this.getWidth() - 2 * horizontalGap - 10;
        int h = this.getHeight() - 2 * verticalGap;
        g.setColor(this.getForeground());
        g.drawRect(horizontalGap, verticalGap, w, h);

        switch (currLayoutStyle) {
        case LayoutInfo.TOP_1_BOTTOM_1: {
            g.drawLine(horizontalGap, verticalGap + h / 2, horizontalGap + w, verticalGap + h / 2);
            break;
        }
        case LayoutInfo.LEFT_1_RIGHT_1: {
            g.drawLine(horizontalGap + w / 2, verticalGap, horizontalGap + w / 2, verticalGap + h);
            break;
        }
        case LayoutInfo.LEFT_2_RITHT_2: {
            g.drawLine(horizontalGap, verticalGap + h / 2, horizontalGap + w, verticalGap + h / 2);
            g.drawLine(horizontalGap + w / 2, verticalGap, horizontalGap + w / 2, verticalGap + h);
            break;
        }
        case LayoutInfo.TOP_2_BOTTOM_1: {
            g.drawLine(horizontalGap, verticalGap + h / 2, horizontalGap + w, verticalGap + h / 2);
            g.drawLine(horizontalGap + w / 2, verticalGap, horizontalGap + w / 2, verticalGap + h / 2);
            break;
        }
        case LayoutInfo.TOP_1_BOTTOM_2: {
            g.drawLine(horizontalGap, verticalGap + h / 2, horizontalGap + w, verticalGap + h / 2);
            g.drawLine(horizontalGap + w / 2, verticalGap + h / 2, horizontalGap + w / 2, verticalGap + h);
            break;
        }
        case LayoutInfo.LEFT_2_RIGHT_1: {
            g.drawLine(horizontalGap, verticalGap + h / 2, horizontalGap + w / 2, verticalGap + h / 2);
            g.drawLine(horizontalGap + w / 2, verticalGap, horizontalGap + w / 2, verticalGap + h);
            break;
        }
        case LayoutInfo.LEFT_1_RIGHT_2: {
            g.drawLine(horizontalGap + w / 2, verticalGap + h / 2, horizontalGap + w, verticalGap + h / 2);
            g.drawLine(horizontalGap + w / 2, verticalGap, horizontalGap + w / 2, verticalGap + h);
            break;
        }
        case LayoutInfo.CHART_QUOTE: {
            int w1 = (int) (3.0 / 4 * w);
            int h1 = (int) (1.0 / 3 * h);

            g.drawLine(horizontalGap + w1, verticalGap, horizontalGap + w1, verticalGap + h);

            w1 = (int) (1.0 / 8 * w1);
            g.drawLine(horizontalGap + w1, verticalGap + h, horizontalGap + 3 * w1, verticalGap + h1);
            g.drawLine(horizontalGap + 3 * w1, verticalGap + h1, horizontalGap + 4 * w1, verticalGap + 2 * h1);
            g.drawLine(horizontalGap + 4 * w1, verticalGap + 2 * h1, horizontalGap + 6 * w1, verticalGap + 0 * h1);
            g.drawLine(horizontalGap + 6 * w1, verticalGap + 0 * h1, horizontalGap + 7 * w1, verticalGap + h1);

            break;
        }

        default: {
            g.drawLine(horizontalGap, verticalGap + h / 2, horizontalGap + w, verticalGap + h / 2);
            break;
        }
        }
    }

    public int getCurrLayoutStyle() {
        return currLayoutStyle;
    }

    public void setCurrLayoutStyle(int currLayoutStyle) {
        this.currLayoutStyle = currLayoutStyle;
    }

    public int getHorizontalGap() {
        return horizontalGap;
    }

    public void setHorizontalGap(int horizontalGap) {
        this.horizontalGap = horizontalGap;
    }

    public int getVerticalGap() {
        return verticalGap;
    }

    public void setVerticalGap(int verticalGap) {
        this.verticalGap = verticalGap;
    }
}
