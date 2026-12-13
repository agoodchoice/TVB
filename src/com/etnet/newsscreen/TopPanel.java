package com.etnet.newsscreen;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.ui.ResManager;

/**
 * @classname : TopPanel.java
 * @author : chris
 * @version :
 * @data : 2010-5-19
 */
public class TopPanel extends ShadePanel {
    private NewsScreen parent;

    private JLabel etnewJlb = new JLabel();
    // private ImageIcon etnewsBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/etnews.gif"));
    private ImageIcon etnewsBtn = ResManager.getIcon(StaticConst.ICON_ETNET_NEWS);
    private JLabel tipsJlb = new JLabel();
    // private ImageIcon tipsBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/tips.gif"));
    private ImageIcon tipsBtn = ResManager.getIcon(StaticConst.ICON_TIPS);
    private JLabel rumourJlb = new JLabel();
    // private ImageIcon rumoursBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/rumours.gif"));
    private ImageIcon rumoursBtn = ResManager.getIcon(StaticConst.ICON_RUMOURS);
    private JLabel hkexJlb = new JLabel();
    // private ImageIcon hkexBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/hkex.gif"));
    private ImageIcon hkexBtn = ResManager.getIcon(StaticConst.ICON_HKEX);
    private JLabel searchJlb = new JLabel();
    // private ImageIcon searchBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/search.gif"));
    private ImageIcon searchBtn = ResManager.getIcon(StaticConst.ICON_SEARCH);
    private JLabel mynewsJlb = new JLabel();
    // private ImageIcon mynewsBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/mynews.gif"));
    private ImageIcon mynewsBtn = ResManager.getIcon(StaticConst.ICON_MY_NEWS);

    private JLabel eventnewsJlb = new JLabel();
    // private ImageIcon eventnewsBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/alert.gif"));
    private ImageIcon eventnewsBtn = ResManager.getIcon(StaticConst.ICON_ALERT);
    // private JLabel rssJlb = new JLabel();
    // private ImageIcon rssBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/rss.gif"));
    private ImageIcon rssBtn = ResManager.getIcon(StaticConst.ICON_RSS);
    private JButton alertSetupJb = new JButton();
    // private ImageIcon alertSetupBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/alertsetup.gif"));
    private ImageIcon alertSetupBtn = ResManager.getIcon(StaticConst.ICON_ALERT_SETUP);
    private JButton zoomInJb = new JButton();
    // private ImageIcon zoomInBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/zoomin.gif"));
    private ImageIcon zoomInBtn = ResManager.getIcon(StaticConst.ICON_ZOOM_IN);
    private JButton zoomOutJb = new JButton();
    // private ImageIcon zoomOutBtn = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/zoomout.gif"));
    private ImageIcon zoomOutBtn = ResManager.getIcon(StaticConst.ICON_ZOOM_OUT);
    private JButton printJb = new JButton();
    private ImageIcon printBtn = ResManager.getIcon(StaticConst.ICON_NEWS_PRINT);

    private int[] nFontSizeList = { 12, 13, 15, 16, 18 };
    private int nCurrentSizeID = 2;
    private int FONTSIZE = nFontSizeList[nCurrentSizeID];
    private Font hlFont;
    private Font contentFont;

    private boolean myNewsAble = true;

    private Color topColor;
    private Color bottomColor;

    int state = 0;
    double autoResizeRatio =IQController.monitorRatio;

    public TopPanel(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    public void init() {
        initUI();
    }

    public void initUI() {
        // this.setBorder(new LineBorder(Color.BLACK, 1));
        // this.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, Color.BLACK));
        this.setLayout(null);
        this.add(etnewJlb);
        this.add(tipsJlb);
        this.add(rumourJlb);
        this.add(hkexJlb);
        this.add(searchJlb);
        this.add(mynewsJlb);
        // this.add(eventnewsJlb);
        // this.add(rssJlb);
//        this.add(alertSetupJb);
        this.add(zoomInJb);
        this.add(zoomOutJb);
        this.add(printJb);

        etnewJlb.setBounds((int)(5*autoResizeRatio), (int)(3*autoResizeRatio), (int)(70*autoResizeRatio), (int)(50*autoResizeRatio));
        tipsJlb.setBounds((int)(115*autoResizeRatio), (int)(3*autoResizeRatio), (int)(110*autoResizeRatio), (int)(28*autoResizeRatio));
        rumourJlb.setBounds((int)(225*autoResizeRatio), (int)(3*autoResizeRatio), (int)(65*autoResizeRatio), (int)(28*autoResizeRatio));
        hkexJlb.setBounds((int)(290*autoResizeRatio), (int)(3*autoResizeRatio), (int)(120*autoResizeRatio), (int)(28*autoResizeRatio));
        searchJlb.setBounds((int)(410*autoResizeRatio), (int)(3*autoResizeRatio), (int)(100*autoResizeRatio), (int)(28*autoResizeRatio));
        mynewsJlb.setBounds((int)(510*autoResizeRatio), (int)(3*autoResizeRatio), (int)(115*autoResizeRatio), (int)(28*autoResizeRatio));
        zoomInJb.setBounds((int)(650*autoResizeRatio), (int)(29*autoResizeRatio), (int)(25*autoResizeRatio), (int)(22*autoResizeRatio));
        zoomOutJb.setBounds((int)(675*autoResizeRatio), (int)(29*autoResizeRatio), (int)(25*autoResizeRatio), (int)(22*autoResizeRatio));
        printJb.setBounds((int)(700*autoResizeRatio), (int)(29*autoResizeRatio), (int)(25*autoResizeRatio), (int)(22*autoResizeRatio));
       
       
        
//        etnewJlb.setBounds(5, 3, 70, 50);
//        tipsJlb.setBounds(115, 3, 110, 28);
//        rumourJlb.setBounds(225, 3, 65, 28);
//        hkexJlb.setBounds(290, 3, 120, 28);
//        searchJlb.setBounds(410, 3, 100, 28);
//        mynewsJlb.setBounds(510, 3, 115, 28);
//        zoomInJb.setBounds(650, 29, 25, 22);
//        zoomOutJb.setBounds(675, 29, 25, 22);
//        printJb.setBounds(700, 29, 25, 22);
        
        
        // alertSetupJb.setBounds(625, 29, 25, 22);
        // eventnewsJlb.setBounds(625, 3, 100, 28);
        // rssJlb.setBounds(725, 3, 120, 28);
        // alertSetupJb.setBounds(825, 29, 25, 22);
        // zoomInJb.setBounds(850, 29, 25, 22);
        // zoomOutJb.setBounds(875, 29, 25, 22);

        etnewJlb.setIcon(etnewsBtn);
        etnewsBtn. setImage(etnewsBtn.getImage()
                .getScaledInstance(Math.max((int) (etnewsBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (etnewsBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        
        tipsJlb.setIcon(tipsBtn);
        tipsBtn. setImage(tipsBtn.getImage()
                .getScaledInstance(Math.max((int) (tipsBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (tipsBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        
        rumourJlb.setIcon(rumoursBtn);
        rumoursBtn. setImage(rumoursBtn.getImage()
                .getScaledInstance(Math.max((int) (rumoursBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (rumoursBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        
        hkexJlb.setIcon(hkexBtn);
        hkexBtn. setImage(hkexBtn.getImage()
                .getScaledInstance(Math.max((int) (hkexBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (hkexBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        
        searchJlb.setIcon(searchBtn);
        searchBtn. setImage(searchBtn.getImage()
                .getScaledInstance(Math.max((int) (searchBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (searchBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        
        mynewsJlb.setIcon(mynewsBtn);
        mynewsBtn. setImage(mynewsBtn.getImage()
                .getScaledInstance(Math.max((int) (mynewsBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (mynewsBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        
//        etnewsBtn. setImage(eventnewsBtn.getImage()
//                .getScaledInstance(Math.max((int) (eventnewsBtn.getIconWidth() * autoResizeRatio), 1),
//                                   Math.max((int) (eventnewsBtn.getIconHeight() * autoResizeRatio), 1),
//                                   Image.SCALE_DEFAULT));
//        eventnewsJlb.setIcon(eventnewsBtn);
//        
        
        

        etnewJlb.setVerticalTextPosition(SwingConstants.BOTTOM);
        etnewJlb.setVerticalAlignment(SwingConstants.CENTER);
        etnewJlb.setHorizontalTextPosition(SwingConstants.CENTER);
        tipsJlb.setVerticalTextPosition(SwingConstants.BOTTOM);
        tipsJlb.setVerticalAlignment(SwingConstants.CENTER);
        tipsJlb.setHorizontalTextPosition(SwingConstants.CENTER);
        rumourJlb.setVerticalTextPosition(SwingConstants.BOTTOM);
        rumourJlb.setVerticalAlignment(SwingConstants.CENTER);
        rumourJlb.setHorizontalTextPosition(SwingConstants.CENTER);
        hkexJlb.setVerticalTextPosition(SwingConstants.BOTTOM);
        hkexJlb.setVerticalAlignment(SwingConstants.CENTER);
        hkexJlb.setHorizontalTextPosition(SwingConstants.CENTER);
        searchJlb.setVerticalTextPosition(SwingConstants.BOTTOM);
        searchJlb.setVerticalAlignment(SwingConstants.CENTER);
        searchJlb.setHorizontalTextPosition(SwingConstants.CENTER);
        mynewsJlb.setVerticalTextPosition(SwingConstants.BOTTOM);
        mynewsJlb.setVerticalAlignment(SwingConstants.CENTER);
        mynewsJlb.setHorizontalTextPosition(SwingConstants.CENTER);
        eventnewsJlb.setVerticalTextPosition(SwingConstants.BOTTOM);
        eventnewsJlb.setVerticalAlignment(SwingConstants.CENTER);
        eventnewsJlb.setHorizontalTextPosition(SwingConstants.CENTER);

        alertSetupJb.setIcon(alertSetupBtn);
        alertSetupBtn. setImage(alertSetupBtn.getImage()
                .getScaledInstance(Math.max((int) (alertSetupBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (alertSetupBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        zoomInJb.setIcon(zoomInBtn);
        zoomInBtn. setImage(zoomInBtn.getImage()
                .getScaledInstance(Math.max((int) (zoomInBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (zoomInBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        zoomOutJb.setIcon(zoomOutBtn);
        zoomOutBtn. setImage(zoomOutBtn.getImage()
                .getScaledInstance(Math.max((int) (zoomOutBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (zoomOutBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        
        printJb.setIcon(printBtn);
        printBtn. setImage(printBtn.getImage()
                .getScaledInstance(Math.max((int) (printBtn.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (printBtn.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));

        etnewJlb.addMouseListener(parent);
        etnewJlb.setName("NewsScreen.ETNetNews");
        tipsJlb.addMouseListener(parent);
        tipsJlb.setName(NewsStorage.COMMENTARY);
        rumourJlb.addMouseListener(parent);
        rumourJlb.setName(NewsStorage.RUMOUR);
        hkexJlb.addMouseListener(parent);
        hkexJlb.setName("NewsScreen.HKEx");
        searchJlb.addMouseListener(parent);
        searchJlb.setName(NewsScreen.MENU_NEWS_SEARCH);
        mynewsJlb.addMouseListener(parent);
        mynewsJlb.setName(NewsScreen.MENU_MY_NEWS);
        eventnewsJlb.addMouseListener(parent);
        eventnewsJlb.setName(NewsScreen.MENU_EVENT_NEWS);
        printJb.addActionListener(parent);
        printJb.setActionCommand(NewsScreen.COMMAND_PRINT);

        alertSetupJb.addActionListener(parent);
        alertSetupJb.setActionCommand(NewsScreen.MENU_ALERT_SETUP);
        zoomInJb.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jbZoomInText_actionPerformed();
            }
        });
        zoomOutJb.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jbZoomOutText_actionPerformed();
            }
        });
        hlFont = ResManager.getFont("NewsHeadLineFont",autoResizeRatio);
        contentFont = ResManager.getFont("NewsContentFont",autoResizeRatio);
    }

    public void setMyNewsEnable(boolean able) {
        if (able) {
            mynewsJlb.setEnabled(true);
            this.myNewsAble = true;
        } else {
            mynewsJlb.setEnabled(false);
            this.myNewsAble = false;
        }
    }

    public boolean isMyNewsAble() {
        return myNewsAble;
    }

    public void changeState(int state) {
        setPressed(state);
    }

    public void setPressed(int state) {
        this.state = state;
        etnewJlb.setForeground(texColor);
        tipsJlb.setForeground(texColor);
        rumourJlb.setForeground(texColor);
        hkexJlb.setForeground(texColor);
        searchJlb.setForeground(texColor);
        mynewsJlb.setForeground(texColor);
        eventnewsJlb.setForeground(texColor);
        etnewJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        tipsJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        rumourJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        hkexJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        searchJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        mynewsJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        eventnewsJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        switch (state) {
        case NewsScreen.STATE_ETNEWS_CHI:
        case NewsScreen.STATE_ETNEWS_ENG:
            // etnewJlb.setBorder(new LineBorder(Color.BLACK, 1));
            etnewJlb.setForeground(highlightColor);
            etnewJlb.setFont(ResManager.getFont("MenuTitleHLFont",autoResizeRatio));
            break;
        case NewsScreen.STATE_TIPS:
        case NewsScreen.STATE_COMMENTARY:
            // tipsJlb.setBorder(new LineBorder(Color.BLACK, 1));
            tipsJlb.setForeground(highlightColor);
            tipsJlb.setFont(ResManager.getFont("MenuTitleHLFont",autoResizeRatio));
            break;
        case NewsScreen.STATE_RUMOUR:
            // rumourJlb.setBorder(new LineBorder(Color.BLACK, 1));
            rumourJlb.setForeground(highlightColor);
            rumourJlb.setFont(ResManager.getFont("MenuTitleHLFont",autoResizeRatio));
            break;
        case NewsScreen.STATE_HKEX_CHI:
        case NewsScreen.STATE_HKEX_ENG:
            // hkexJlb.setBorder(new LineBorder(Color.BLACK, 1));
            hkexJlb.setForeground(highlightColor);
            hkexJlb.setFont(ResManager.getFont("MenuTitleHLFont",autoResizeRatio));
            break;
        case NewsScreen.STATE_NEWS_SEARCH:
            // searchJlb.setBorder(new LineBorder(Color.BLACK, 1));
            searchJlb.setForeground(highlightColor);
            searchJlb.setFont(ResManager.getFont("MenuTitleHLFont",autoResizeRatio));
            break;
        case NewsScreen.STATE_MY_NEWS:
            // mynewsJlb.setBorder(new LineBorder(Color.BLACK, 1));
            mynewsJlb.setForeground(highlightColor);
            mynewsJlb.setFont(ResManager.getFont("MenuTitleHLFont",autoResizeRatio));
            break;
        case NewsScreen.STATE_EVENT_NEWS:
            // eventnewsJlb.setBorder(new LineBorder(Color.BLACK, 1));
            eventnewsJlb.setForeground(highlightColor);
            eventnewsJlb.setFont(ResManager.getFont("MenuTitleHLFont",autoResizeRatio));
            break;
        default:
            break;
        }
    }

    Color texColor;
    Color highlightColor;

    public void setColor() {
        // highlightColor = ResManager.getColor("TextColor");
        highlightColor = ResManager.getColor("NewsScreen.TextColor");

        // texColor = ResManager.getColor("TextLinkColor");
        texColor = ResManager.getColor("NewsScreen.TextLinkColor");

        this.setBackground(ResManager.getColor("NewsBarBGColor"));
        etnewJlb.setForeground(texColor);
        tipsJlb.setForeground(texColor);
        rumourJlb.setForeground(texColor);
        hkexJlb.setForeground(texColor);
        searchJlb.setForeground(texColor);
        mynewsJlb.setForeground(texColor);
        this.setTopColor(ResManager.getColor("NewsTopColor"));
        this.setBottomColor(ResManager.getColor("NewsBottomColor"));
    }

    public void setText() {
        switch (ResManager.getLanguage()) {
        case ResManager.ENG:
            etnewJlb.setBounds((int)(10*autoResizeRatio), (int)(3*autoResizeRatio), (int)(105*autoResizeRatio), (int)(50*autoResizeRatio));
            tipsJlb.setBounds((int)(110*autoResizeRatio), (int)(3*autoResizeRatio), (int)(140*autoResizeRatio), (int)(50*autoResizeRatio));
            rumourJlb.setBounds((int)(252*autoResizeRatio), (int)(3*autoResizeRatio), (int)(75*autoResizeRatio), (int)(50*autoResizeRatio));
            hkexJlb.setBounds((int)(327*autoResizeRatio), (int)(3*autoResizeRatio), (int)(110*autoResizeRatio), (int)(50*autoResizeRatio));
            searchJlb.setBounds((int)(426*autoResizeRatio), (int)(3*autoResizeRatio), (int)(100*autoResizeRatio), (int)(50*autoResizeRatio));
            mynewsJlb.setBounds((int)(526*autoResizeRatio), (int)(3*autoResizeRatio), (int)(115*autoResizeRatio), (int)(50*autoResizeRatio));
            eventnewsJlb.setBounds((int)(643*autoResizeRatio), (int)(3*autoResizeRatio), (int)(100*autoResizeRatio), (int)(50*autoResizeRatio));
            break;

        default:
            etnewJlb.setBounds((int)(10*autoResizeRatio),(int)(3*autoResizeRatio), (int)(120*autoResizeRatio), (int)(50*autoResizeRatio));
            tipsJlb.setBounds((int)(130*autoResizeRatio), (int)(3*autoResizeRatio), (int)(120*autoResizeRatio), (int)(50*autoResizeRatio));
            rumourJlb.setBounds((int)(243*autoResizeRatio), (int)(3*autoResizeRatio), (int)(60*autoResizeRatio), (int)(50*autoResizeRatio));
            hkexJlb.setBounds((int)(312*autoResizeRatio), (int)(3*autoResizeRatio), (int)(120*autoResizeRatio), (int)(50*autoResizeRatio));
            searchJlb.setBounds((int)(428*autoResizeRatio), (int)(3*autoResizeRatio), (int)(100*autoResizeRatio), (int)(50*autoResizeRatio));
            mynewsJlb.setBounds((int)(528*autoResizeRatio), (int)(3*autoResizeRatio), (int)(120*autoResizeRatio), (int)(50*autoResizeRatio));
            eventnewsJlb.setBounds((int)(645*autoResizeRatio), (int)(3*autoResizeRatio), (int)(100*autoResizeRatio), (int)(50*autoResizeRatio));

            break;
        }
        etnewJlb.setText(ResManager.getText("NewsScreen.ETNetNews"));
        tipsJlb.setText(ResManager.getText("NewsScreen.ComAndTips"));
        rumourJlb.setText(ResManager.getText("NewsScreen.Rumours"));
        hkexJlb.setText(ResManager.getText("NewsScreen.HKEx"));
        searchJlb.setText(ResManager.getText("NewsScreen.NewsSearch"));
        mynewsJlb.setText(ResManager.getText("NewsScreen.MyNews"));
        eventnewsJlb.setText(ResManager.getText("NewsScreen.EventNews"));
    }

    public void setFont() {
        etnewJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        tipsJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        rumourJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        hkexJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        searchJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        mynewsJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        eventnewsJlb.setFont(ResManager.getFont("MenuTitleFont",autoResizeRatio));
        this.setPressed(state);
    }

    public void setDefaultFontSizeSeq(int sizeSeq) {
        if (sizeSeq == 0) {
            zoomInJb.setEnabled(false);
        }
        if (sizeSeq == nFontSizeList.length - 1) {
            zoomOutJb.setEnabled(false);
        }
        nCurrentSizeID = sizeSeq;
        FONTSIZE = nFontSizeList[nCurrentSizeID];
    }

    public void jbZoomOutText_actionPerformed() {
        nCurrentSizeID++;
        if (nCurrentSizeID < nFontSizeList.length) {
            FONTSIZE = nFontSizeList[nCurrentSizeID];
        }

        if (nCurrentSizeID == nFontSizeList.length - 1) {
            zoomOutJb.setEnabled(false);
        }
        if (zoomInJb.isEnabled() == false) {
            zoomInJb.setEnabled(true);
        }

        parent.setContentFont(new Font(contentFont.getFontName(), contentFont.getStyle(), FONTSIZE), nCurrentSizeID);
        parent.setHeadLineFont(new Font(hlFont.getFontName(), hlFont.getStyle(), FONTSIZE), nCurrentSizeID);
    }

    public void jbZoomInText_actionPerformed() {
        nCurrentSizeID--;
        if (nCurrentSizeID < nFontSizeList.length) {
            FONTSIZE = nFontSizeList[nCurrentSizeID];
        }
        if (nCurrentSizeID == 0) {
            zoomInJb.setEnabled(false);
        }
        if (zoomOutJb.isEnabled() == false) {
            zoomOutJb.setEnabled(true);
        }
        parent.setContentFont(new Font(contentFont.getFontName(), contentFont.getStyle(), FONTSIZE), nCurrentSizeID);
        parent.setHeadLineFont(new Font(hlFont.getFontName(), hlFont.getStyle(), FONTSIZE), nCurrentSizeID);

        
    }
}
