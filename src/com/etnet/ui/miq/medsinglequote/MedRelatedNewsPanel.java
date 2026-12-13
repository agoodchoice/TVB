package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

import javax.swing.JPanel;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.singlequote.NewsLabel;
import com.etnet.ui.singlequote.RelatedNewsPanel;

public class MedRelatedNewsPanel extends RelatedNewsPanel {
    protected IQLabel[] titleLabels;

    public MedRelatedNewsPanel(Screen screen) {
        super(screen);
    }

    public MedRelatedNewsPanel(Screen screen, boolean isMutiQuote) {
        super(screen, isMutiQuote);
    }

    @Override
    public void clearData() {
        super.clearData();
        freeTextLabel.setText("");
    }

    @Override
    protected void createGUI() {
        switch (screen.getScreenViewType()) {
        case MIQ_DQ: {
            maxNewsRows = 2;
            break;
        }
        case MIQ: {
            maxNewsRows = 1;
            break;
        }
        default: {
            maxNewsRows = 1;
            break;
        }
        }

        titleLabels = new IQLabel[maxNewsRows];
        for (int i = 0; i < titleLabels.length; i++) {
            titleLabels[i] = new IQLabel();
            titleLabels[i].setOpaque(true);
            titleLabels[i].setIconTextGap(0);
        }

        freeTextLabel = new IQLabel();
        freeTextObj = new RefreshableObj() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                freeTextLabel.setText(formatter.format(value));
            }
        };

        this.createNewsHeadlineLabels();

        double[] rowSize = new double[maxNewsRows * 2];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayout.FILL;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }

        // final double BW = 270D;
        // bodyPanel = new JPanel(new TableLayout(new double[][] { { 1, 53 / BW, TableLayout.FILL }, rowSize }));
        double width = 265D;
        if (screen.getScreenViewType() == ScreenViewType.MIQ_DQ) {
            width = 235D;
        }
        final double BW = width;
        bodyPanel = new JPanel(new TableLayout(new double[][] { { 1, 37 / BW, TableLayout.FILL }, rowSize }));
        for (int i = 0, j = 0; i < newsHeadlineVector.size(); i++, j++) {
            bodyPanel.add(newsHeadlineVector.get(i), "2, " + j + ", 2, " + (++j));
        }

        for (int i = 0, j = 0; i < 1; i++, j++) {
            bodyPanel.add(titleLabels[i], "1, " + (j++));
        }

        bodyPanel.setOpaque(false);

        // this.setLayout(new TableLayout(new double[][] { { 1, TableLayoutConstants.FILL }, { 0.7,
        // TableLayoutConstants.FILL } }));
        // this.add(bodyPanel, "1, 0");
        // this.add(freeTextLabel, "1, 1");

        switch (screen.getScreenViewType()) {
        case MIQ_DQ: {
            this.setLayout(new TableLayout(new double[][] { { 0, TableLayoutConstants.FILL },
                    { TableLayoutConstants.FILL } }));
            this.add(bodyPanel, "1, 0");
            break;
        }
        default: {
            this.setLayout(new TableLayout(new double[][] { { 0, TableLayoutConstants.FILL },
                    { 0.7, TableLayoutConstants.FILL } }));
            this.add(bodyPanel, "1, 0");
            this.add(freeTextLabel, "1, 1");
            break;
        }
        }

    }

    protected void createNewsHeadlineLabels() {
        NewsLabel lb = null;
        String newsHeadlineStr = " ";
        String newsDateTimeStr = " ";

        for (int i = 0; i < maxNewsRows; i++) {
            lb = new NewsLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    int x = 0;
                    int y = 0;
                    double ratio = TableLayout.miqRatio;

                    if (this.isOpaque()) {
                        g.setColor(this.getBackground());
                        g.fillRect(0, 0, this.getWidth(), this.getHeight());
                    }

                    if (isEmpty()) {
                        return;
                    }

                    Font f = new Font(newsHeadlineBaseFont.getName(), newsHeadlineBaseFont.getStyle(),
                            (int) (newsHeadlineBaseFont.getSize() * ratio));
                    FontMetrics fm = g.getFontMetrics(f);
                    int ascent = fm.getAscent();
                    int h = fm.getHeight();

                    x = x + frontGap;
                    y = (this.getHeight() / 2 - h) / 2 + ascent;

                    g.setFont(f);
                    g.setColor(newsHeadlineColor);
                    // g.drawString(newsHeadlineStr, x, y);
                    // int w = g.getFontMetrics().stringWidth(newsHeadlineStr);

                    int strW = 0;
                    int pos = -1;
                    while (strW < this.getWidth()) {
                        pos++;
                        if (pos <= newsHeadlineStr.length()) {
                            strW = frontGap + g.getFontMetrics().stringWidth(newsHeadlineStr.substring(0, pos));

                        } else {
                            break;
                        }
                    }

                    pos = pos - 1;
                    if (pos < 0) {
                        pos = 0;
                    }

                    String firstLineStr = newsHeadlineStr.substring(0, pos);
                    g.drawString(firstLineStr, x, y);
                    int w = g.getFontMetrics().stringWidth(firstLineStr);
                    // System.out.println("newsHeadlineStr = " + newsHeadlineStr);
                    // System.out.println("firstLineStr = " + firstLineStr);

                    y = this.getHeight() / 2 + (this.getHeight() / 2 - h) / 2 + ascent;
                    String restStr = newsHeadlineStr.substring(pos);
                    g.drawString(restStr, x, y);
                    w = g.getFontMetrics().stringWidth(restStr);

                    x = x + w + contentGap;
                    f = new Font(newsDateTimeBaseFont.getName(), newsDateTimeBaseFont.getStyle(),
                            (int) (newsDateTimeBaseFont.getSize() * ratio));
                    g.setFont(f);
                    g.setColor(newsDateTimeColor);
                    g.drawString(newsDateTimeStr, x, y);
                }
            };

            lb.setOpaque(true);
            lb.setNewsID("000" + i);
            lb.setNewsHeadlineStr(newsHeadlineStr);
            lb.setNewsDateTimeStr(newsDateTimeStr);
            lb.setFrontGap(0);
            lb.addMouseListener(mouseMonitor);
            newsHeadlineVector.add(lb);
        }
    }

    @Override
    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color textColor = ResManager.getColor("ColNameColor");
        Color newsDateTimeColor = ResManager.getColor("NewsDateTimeColor");
        for (NewsLabel lb : newsHeadlineVector) {
            lb.setNewsHeadlineColor(textColor);
            lb.setNewsDateTimeColor(newsDateTimeColor);
            lb.setBackground(backgroundColour);
        }

        this.setBackground(backgroundColour);

        for (IQLabel title : titleLabels) {
            title.setBackground(backgroundColour);
            title.setForeground(ResManager.getColor("TextDivLinkColor"));
        }

        freeTextLabel.setOpaque(true);
        freeTextLabel.setForeground(ResManager.getColor("MedSingleQuoteScreen.FreeTextFgColor"));
        freeTextLabel.setBackground(ResManager.getColor("MedSingleQuoteScreen.FreeTextBgColor"));

        this.setIcon();
    }

    private void setIcon() {
        // titleLabel.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_ARROW_02));
        for (IQLabel title : titleLabels) {
            // title.setIcon(ResManager.getIcon(StaticConst.ICON_LINK_ARROW_02));
        }
    }

    @Override
    public void setFont() {
        super.setFont();
        // Font newsHeadlineFont = ResManager.getFont("MiqDQ.NewsHeadlineFont");
        // Font newsDateTimeFont = ResManager.getFont("MiqDQ.NewsDateTimeFont");
        // Font newsTitleFont = ResManager.getFont("MiqDQ.NewsTitleFont");
        // freeTextLabel.setBaseFont(newsTitleFont);
        // for (NewsLabel lb : newsHeadlineVector)
        // {
        // lb.setNewsHeadlineBaseFont(newsHeadlineFont);
        // lb.setNewsDateTimeBaseFont(newsDateTimeFont);
        // }
        // for (IQLabel title : titleLabels)
        // {
        // title.setBaseFont(newsTitleFont);
        // }
        Font font;
        switch (screen.getScreenViewType()) {
        case MIQ_DQ:
            font = ResManager.getFont("MedMutiSingleQuoteScreen.DataReminderFont");
            break;
        case MIQ: {
            font = ResManager.getFont("MedSingleQuoteScreen.DataReminderFont");
            break;
        }
        default: {
            font = ResManager.getFont("DataReminderFont");
            break;
        }
        }
        Font newsDateTimeFont = ResManager.getFont("MedNewsDateTimeFont");
        for (IQLabel title : titleLabels) {
            title.setBaseFont(font);
        }
        for (NewsLabel lb : newsHeadlineVector) {
            lb.setNewsHeadlineBaseFont(font);
            lb.setNewsDateTimeBaseFont(newsDateTimeFont);
        }
        // freeTextLabel.setBaseFont(ResManager.getFont("MedSingleQuoteScreen.FreeTextFont"));
        freeTextLabel.setBaseFont(font);
    }

    @Override
    public void setText() {
        for (IQLabel title : titleLabels) {
            title.setText(ResManager.getText("MedSingleQuoteScreen.RelatedNewsTitle"));
        }
    }
}
