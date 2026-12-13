package com.etnet.newsscreen.mutinews;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.newsscreen.ContentInfo;
import com.etnet.newsscreen.NewsScrollPane;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.mutiquote.temp.NewsScreenBuilder;
import com.etnet.utilities.NumberFormatter;

/**
 * @classname : HoriContentPanel.java
 * @author : chris
 * @version :
 * @data : 2010-12-20
 */
public class HoriContentPanel extends JPanel {

    HoriNewsScreen parent;
    double autoResizeRatio = IQController.embedIQRatio; 
    
    TableLayout titlePanleLayout = null;

    public HoriContentPanel(HoriNewsScreen parent) {
        this.parent = parent;
        createGUI();
    }
    
    private JPanel headerJp = new JPanel();
    private JLabel headlineJl = new JLabel();
    private JLabel timeJl = new JLabel();

    int index = 2;
    int[] chi = { (int)(12*autoResizeRatio), (int)(13*autoResizeRatio), (int)(15*autoResizeRatio), (int)(16*autoResizeRatio), (int)(18*autoResizeRatio) };
    int[] eng = { (int)(12*autoResizeRatio), (int)(13*autoResizeRatio), (int)(14*autoResizeRatio), (int)(16*autoResizeRatio), (int)(18*autoResizeRatio) };
    Font headerFont = new Font("PMingLiU", Font.PLAIN, (int)(12*autoResizeRatio));
//    Font timeFont = new Font("Arial", Font.BOLD, (int)(10*autoResizeRatio));
    Font contentFont = new Font("PMingLiU", Font.PLAIN, (int)(15*autoResizeRatio));
    Font headerEngFont = new Font("Arial", Font.BOLD, (int)(10*autoResizeRatio));
    Font contentEngFont = new Font("Arial", Font.PLAIN, (int)(14*autoResizeRatio));

    NewsScrollPane contentJsp = new NewsScrollPane();
    JTextArea contentJta = new JTextArea();
    // Icon targetIc = new ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/target.gif"));
    Icon targetIc = ResManager.getIcon(StaticConst.ICON_TARGET);
    double[] adjustFactor = { 0.8, 0.86, 1, 1.12, 1.2 };

    private void createGUI() {
        initUI();
        setFont();
    }

    private void initUI() {
    	titlePanleLayout=new TableLayout(new double[][] {
              { TableLayout.FILL },
              { TableLayout.PREFERRED, TableLayout.FILL } });
    	this.setLayout(titlePanleLayout);
        this.add(headerJp, "0,0");
//        headerJp.setPreferredSize(new Dimension((int)(660*autoResizeRatio), (int)(20*autoResizeRatio)));
//        headerJp.setLayout(null);
        double width = 660;
        headerJp.setLayout(new TableLayout(new double[][] {
                //{ 4 / width, 450 / width,  120 / width, TableLayout.FILL, },
                //{ 4 / width, TableLayout.PREFERRED,  180 / width, TableLayout.PREFERRED, TableLayout.FILL },
                { 4 / width, TableLayout.PREFERRED,  100, TableLayout.PREFERRED, TableLayout.FILL },
                { TableLayout.FILL} }));

//        headlineJl.setBounds((int)(5*autoResizeRatio), 0, (int)(450*autoResizeRatio), (int)(20*autoResizeRatio));
//        timeJl.setBounds((int)(500*autoResizeRatio), 0, (int)(100*autoResizeRatio), (int)(20*autoResizeRatio));
        
        headlineJl.setIcon(targetIc);
        // headlineJl.setIconTextGap(8);
        headerJp.add(headlineJl,"1,0");
        headerJp.add(timeJl,"3,0");
        this.add(contentJsp, "0, 1");
        contentJsp.getViewport().add(contentJta);
        //contentJta.setPreferredSize(new Dimension(new Dimension(42 * 17 * chi[index] / 15 + 70, 130)));
        contentJta.setEditable(false);
        
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                setZoomFont();
            }
        });
    }

    public void setFont() {
        autoResizeRatio = TableLayout.ratio;
        chi = new int[5];
        chi[0]=(int)(12*autoResizeRatio);
        chi[1]=(int)(13*autoResizeRatio);
        chi[2]=(int)(15*autoResizeRatio);
        chi[3]=(int)(16*autoResizeRatio);
        chi[4]=(int)(18*autoResizeRatio);

        eng = new int[5];
        eng[0] = (int)(12*autoResizeRatio);
        eng[1] = (int)(13*autoResizeRatio);
        eng[2] = (int)(14*autoResizeRatio);
        eng[3] = (int)(16*autoResizeRatio);
        eng[4] = (int)(18*autoResizeRatio);

        headerFont = new Font("PMingLiU", Font.PLAIN, (int)(12*autoResizeRatio));
//        timeFont = new Font("Arial", Font.BOLD, (int)(10*autoResizeRatio));
        contentFont = new Font("PMingLiU", Font.PLAIN, (int)(15*autoResizeRatio));
        headerEngFont = new Font("Arial", Font.BOLD, (int)(10*autoResizeRatio));
        contentEngFont = new Font("Arial", Font.PLAIN, (int)(14*autoResizeRatio));
        Font NewsBarFont= ResManager.getFont("NewsBarFont",autoResizeRatio);

        if ((parent.state == NewsScreenBuilder.RELATED_NEWS && ResManager.getLanguage() == ResManager.ENG)
                || parent.state == NewsScreenBuilder.ENG_NEWS) {
            contentJta.setFont(new Font(contentEngFont.getFontName(), contentEngFont.getStyle(), eng[index]));
        } else {
            contentJta.setFont(new Font(contentFont.getFontName(), contentFont.getStyle(), chi[index]));
        }
        headlineJl.setFont(new Font(headerFont.getFontName(), headerFont.getStyle(), chi[index]));
        timeJl.setFont(new Font(NewsBarFont.getFontName(), NewsBarFont.getStyle(), chi[index]));
    }

    public void setColor() {
        contentJta.setForeground(ResManager.getColor("NewsTextColor"));
        headlineJl.setForeground(ResManager.getColor("NewsTextColor"));
        timeJl.setForeground(ResManager.getColor("NewsTextColor"));
    }

    public void setZoomFont() {
        this.index = parent.fontIndex;
        this.setFont();
        //contentJta.setPreferredSize(new Dimension(42 * chi[index] + 23, (20 + 1) * lines));
        //contentJta.setPreferredSize(new Dimension(42 * chi[index] + 23, 100));
        repaint();
    }

    public void clearContent() {
        timeJl.setText("");
        contentJta.setText("");
        headlineJl.setText("");
        // contentJta.setPreferredSize(new Dimension(new Dimension(42 * 17 * chi[index] / 15 + 70, 100)));
        //contentJta.setPreferredSize(new Dimension(42 * chi[index] + 23, 100));

        contentJta.setCaretPosition(0);
        contentJta.setMargin(new Insets(10, 20, 0, 0));
        contentJta.invalidate();
    }

    int lines = 0;

    private Font currContentFont;

    public Font getCurrContentFont() {
        return this.currContentFont;
    }

    public void setContent(ContentInfo info) {
        //test
        //setFont();
        
        if (info == null) {
            clearContent();
            return;
        }
        
        switch (parent.state) {
        case NewsScreenBuilder.ENG_NEWS:
            currContentFont = new Font(contentEngFont.getFontName(), contentEngFont.getStyle(), eng[index]);
            Font NewsBarFont= ResManager.getFont("NewsBarFont",autoResizeRatio);
            contentJta.setFont(currContentFont);
//            headlineJl.setFont(headerEngFont);
            headlineJl.setFont(new Font(headerEngFont.getFontName(), headerEngFont.getStyle(), chi[index]));
            timeJl.setFont(new Font(NewsBarFont.getFontName(), NewsBarFont.getStyle(), chi[index]));
            break;
        case NewsScreenBuilder.CHI_NEWS:
            currContentFont = new Font(contentFont.getFontName(), contentFont.getStyle(), chi[index]);
            NewsBarFont= ResManager.getFont("NewsBarFont",autoResizeRatio);
            contentJta.setFont(currContentFont);
//            headlineJl.setFont(headerFont);
            headlineJl.setFont(new Font(headerFont.getFontName(), headerFont.getStyle(), chi[index]));
            timeJl.setFont(new Font(NewsBarFont.getFontName(), NewsBarFont.getStyle(), chi[index]));
            break;
        default:
            if (ResManager.getLanguage() == ResManager.ENG) {
                currContentFont = new Font(contentEngFont.getFontName(), contentEngFont.getStyle(), eng[index]);
                NewsBarFont= ResManager.getFont("NewsBarFont",autoResizeRatio);
                contentJta.setFont(currContentFont);
//                headlineJl.setFont(headerEngFont);
                headlineJl.setFont(new Font(headerEngFont.getFontName(), headerEngFont.getStyle(), chi[index]));
                timeJl.setFont(new Font(NewsBarFont.getFontName(), NewsBarFont.getStyle(), chi[index]));
            } else {
                currContentFont = new Font(contentFont.getFontName(), contentFont.getStyle(), chi[index]);
                NewsBarFont= ResManager.getFont("NewsBarFont",autoResizeRatio);
                contentJta.setFont(currContentFont);
//                headlineJl.setFont(headerFont);
                headlineJl.setFont(new Font(headerFont.getFontName(), headerFont.getStyle(), chi[index]));
                timeJl.setFont(new Font(NewsBarFont.getFontName(), NewsBarFont.getStyle(), chi[index]));
            }
            break;
        }

        info.setFont(currContentFont);
        
        //move from top place to here
        setFont();
        
        headlineJl.setText(info.getHeadLine());
        int lines = info.getRow();
        String time = info.getTime();
        if (time != null && !time.trim().equals("")) {
            String formatTime = NumberFormatter.formatFromYYYYMMDDHHMM(time);
            timeJl.setText(formatTime);
        } else {
            timeJl.setText("");
        }

        if (info.getContent().trim().equals("")) {
            this.lines = 0;
            //contentJta.setPreferredSize(new Dimension(42 * chi[index], 100));

            switch (parent.state) {
            case NewsScreenBuilder.ENG_NEWS:
                contentJta.setText(ResManager.getText("NewsScreen.Content_Default", ResManager.ENG));
                break;
            case NewsScreenBuilder.CHI_NEWS:
                contentJta.setText(ResManager.getText("NewsScreen.Content_Default", ResManager.TC));
                break;
            default:
                if (ResManager.getLanguage() == ResManager.ENG) {
                    contentJta.setText(ResManager.getText("NewsScreen.Content_Default", ResManager.ENG));
                } else {
                    contentJta.setText(ResManager.getText("NewsScreen.Content_Default", ResManager.TC));
                }
                break;
            }

        } else {

            contentJta.setText(info.getContent());
            //contentJta.setPreferredSize(new Dimension(42 * chi[index] + 23, (20 + 1) * lines));
            this.lines = lines;
        }
        contentJta.setCaretPosition(0);
        contentJta.setMargin(new Insets(10, 20, 0, 0));
        contentJta.invalidate();
    }

    public void scrollPane(int orientation, int direction) {
        contentJsp.scroll(orientation, direction);
    }

}
