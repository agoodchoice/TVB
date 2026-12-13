package com.etnet.newsscreen;

import info.clearthought.layout.TableLayout;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.utilities.NumberFormatter;

/**
 * @classname : CenterContentPanel.java
 * @author : chris
 * @version :
 * @data : 2010-5-20
 */
public class CenterContentPanel extends JPanel {

    private JPanel headerJp = new JPanel();
    private JLabel headlineJl = new JLabel();
    private JLabel timeJl = new JLabel();
    double autoResizeRatio = IQController.monitorRatio;
    NewsScreen parent;
    TableLayout titlePanleLayout = null;

    int[] chi = { (int)(12*autoResizeRatio), (int)(13*autoResizeRatio), (int)(15*autoResizeRatio), (int)(16*autoResizeRatio), (int)(18*autoResizeRatio) };
    int[] eng = { (int)(12*autoResizeRatio), (int)(13*autoResizeRatio), (int)(14*autoResizeRatio), (int)(16*autoResizeRatio), (int)(18*autoResizeRatio) };
    int[] titlefontsize={(int)(11*autoResizeRatio), (int)(12*autoResizeRatio), (int)(13*autoResizeRatio), (int)(14*autoResizeRatio), (int)(15*autoResizeRatio)};
    int index = 2;
    Font headerFont = new Font("PMingLiU", Font.PLAIN, (int)(12*autoResizeRatio));
    Font timeFont = new Font("Arial", Font.BOLD, (int)(10*autoResizeRatio));
    Font contentFont = new Font("PMingLiU", Font.PLAIN, (int)(15*autoResizeRatio));
    Font headerEngFont = new Font("Arial", Font.BOLD, (int)(10*autoResizeRatio));
    Font contentEngFont = new Font("Arial", Font.PLAIN, (int)(14*autoResizeRatio));

    NewsScrollPane contentJsp = new NewsScrollPane();
    JTextArea contentJta = new JTextArea();
    // Icon targetIc = new ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/target.gif"));
    Icon targetIc = ResManager.getIcon(StaticConst.ICON_TARGET);

    public CenterContentPanel(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    private void init() {
        initUI();
        setFont();
    }

    private void initUI() {
   		titlePanleLayout=new TableLayout(new double[][] {
   				{ TableLayout.FILL },
   				{ TableLayout.PREFERRED, TableLayout.FILL } });
   		this.setLayout(titlePanleLayout);    	
        this.add(headerJp, "0,0");
        this.add(contentJsp, "0, 1");
        double width = 660;
        headerJp.setLayout(new TableLayout(new double[][] {
                //{ 4 / width, 480 / width,  120 / width, TableLayout.FILL, },
                //{ 4 / width, TableLayout.PREFERRED,  180 / width, TableLayout.PREFERRED, TableLayout.FILL },
                { 4 / width, TableLayout.PREFERRED,  100, TableLayout.PREFERRED, TableLayout.FILL },
                { TableLayout.FILL} }));       

//        headlineJl.setBounds((int)(5*autoResizeRatio), 0, (int)(450*autoResizeRatio), (int)(20*autoResizeRatio));
//        timeJl.setBounds((int)(500*autoResizeRatio), 0, (int)(100*autoResizeRatio), (int)(20*autoResizeRatio));
        headlineJl.setIcon(targetIc);
        // headlineJl.setIconTextGap(8);
        headerJp.add(headlineJl,"1,0");
        headerJp.add(timeJl,"3,0");
        contentJsp.getViewport().add(contentJta);
        // contentJta.setPreferredSize(new Dimension(new Dimension(42 * 17 * chi[index] / 15 + 70, 100)));
        contentJta.setEditable(false);
    }

    public void setFont() {
         Font NewsBarFont= ResManager.getFont("NewsBarFont",autoResizeRatio);

        switch (NewsScreen.state_I) {
        case NewsScreen.STATE_ETNEWS_ENG:
        case NewsScreen.STATE_HKEX_ENG:
            if (parent.getNewsLang() == ResManager.ENG) {
                contentJta.setFont(new Font(contentEngFont.getFontName(), contentEngFont.getStyle(), eng[index]));
                headlineJl.setFont(headerEngFont);
            } else {
                contentJta.setFont(new Font(contentFont.getFontName(), contentFont.getStyle(), chi[index]));
                headlineJl.setFont(headerFont);
            }
            break;
        default:
            contentJta.setFont(new Font(contentFont.getFontName(), contentFont.getStyle(), chi[index]));
            headlineJl.setFont(headerFont);
            break;
        }

//        timeJl.setFont(ResManager.getFont("NewsBarFont",autoResizeRatio));
        headlineJl.setFont(new Font(headerFont.getFontName(), headerFont.getStyle(), titlefontsize[index]));
        timeJl.setFont(new Font(NewsBarFont.getFontName(), NewsBarFont.getStyle(), titlefontsize[index]));
    }

    public void setColor() {
        contentJta.setForeground(ResManager.getColor("NewsTextColor"));
        headlineJl.setForeground(ResManager.getColor("NewsTextColor"));
        timeJl.setForeground(ResManager.getColor("NewsTextColor"));
    }

    public void setZoomFont(Font font, int index) {
        this.index = index;
        this.setFont();
        // contentJta.setPreferredSize(new Dimension(42 * chi[index] + 23, (20 + 1) * lines));

        // contentJta.setPreferredSize(new Dimension(new Dimension(42 * chi[index] + 23, 100)));
        contentJta.invalidate();
        repaint();
    }

    public void clearContent() {
        timeJl.setText("");
        contentJta.setText("");
        headlineJl.setText("");
        contentJsp.getVerticalScrollBar().setValue(0);
        // contentJta.setPreferredSize(new Dimension(new Dimension(42 * 17 * chi[index] / 15 + 70, 100)));
        // contentJta.setPreferredSize(new Dimension(new Dimension(42 * chi[index] + 23, 100)));

        contentJta.setCaretPosition(0);
        contentJta.setMargin(new Insets(10, 10, 0, 10));
        contentJta.invalidate();
    }

    int lines = 0;

    private Font currContentFont;

    public Font getCurrContentFont() {
        return this.currContentFont;
    }

    public void setContent(ContentInfo info) {
        switch (NewsScreen.state_I) {
        case NewsScreen.STATE_ETNEWS_ENG:
        case NewsScreen.STATE_HKEX_ENG:
        	Font NewsBarFont= ResManager.getFont("NewsBarFont",autoResizeRatio);
            currContentFont = new Font(contentEngFont.getFontName(), contentEngFont.getStyle(), eng[index]);
            contentJta.setFont(currContentFont);
//            headlineJl.setFont(headerEngFont);
            headlineJl.setFont(new Font(headerEngFont.getFontName(), headerEngFont.getStyle(), titlefontsize[index]));
            timeJl.setFont(new Font(NewsBarFont.getFontName(), NewsBarFont.getStyle(), titlefontsize[index]));
            break;
        default:
        	NewsBarFont= ResManager.getFont("NewsBarFont",autoResizeRatio);
            currContentFont = new Font(contentFont.getFontName(), contentFont.getStyle(), chi[index]);
            contentJta.setFont(currContentFont);
//            headlineJl.setFont(headerFont);
            headlineJl.setFont(new Font(headerFont.getFontName(), headerFont.getStyle(), titlefontsize[index]));
            timeJl.setFont(new Font(NewsBarFont.getFontName(), NewsBarFont.getStyle(), titlefontsize[index]));
            break;
        }
        info.setFont(currContentFont);
        headlineJl.setText(info.getHeadLine());
        int lines = info.getRow();
        String time = info.getTime();
        if (time != null && !time.trim().equals("")) {
            String formatTime = NumberFormatter.formatFromYYYYMMDDHHMM(time);
            timeJl.setText(formatTime);
        } else {
            timeJl.setText("");
        }
        // timeJl.setText(text);
        if (info.getContent().trim().equals("")) {
            this.lines = 0;
            // contentJta.setPreferredSize(new Dimension(42 * chi[index], 100));
            switch (NewsScreen.state_I) {
            case NewsScreen.STATE_ETNEWS_ENG:
            case NewsScreen.STATE_HKEX_ENG:
                contentJta.setText(ResManager.getText("NewsScreen.Content_Default", ResManager.ENG));
                break;
            default:
                contentJta.setText(ResManager.getText("NewsScreen.Content_Default", ResManager.TC));
                break;
            }
        } else {

            contentJta.setText(info.getContent());
            // contentJta.setPreferredSize(new Dimension(42 * chi[index] + 23, (20 + 1) * lines));
            this.lines = lines;
        }
        contentJta.setCaretPosition(0);
        contentJta.setMargin(new Insets(10, 10, 0, 10));
        contentJta.invalidate();
    }

    public void scrollPane(int orientation, int direction) {
        contentJsp.scroll(orientation, direction);
    }
}
