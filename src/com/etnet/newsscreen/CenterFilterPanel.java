package com.etnet.newsscreen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.ComboBoxUI;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.plaf.metal.MetalComboBoxUI;
import javax.swing.text.Document;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.util.KeyIgnorDocument;

/**
 * @classname : CenterFilterPanel.java
 * @author : chris
 * @version :
 * @data : 2010-5-19
 */
public class CenterFilterPanel extends ShadePanel {

    NewsScreen parent;
    private JLabel viewJl = new JLabel();
    JComboBox viewJcb = new JComboBox();
    private JLabel keywordJl = new JLabel();
    JTextField keywordJtf = new JTextField();
    private JLabel industryJl = new JLabel();
    JComboBox industryJcb = new JComboBox();
    public static  JLabel topicJl = new JLabel();
    double autoResizeRatio = IQController.monitorRatio;
    // private JComboBox topicJcb = new JComboBox();
    // Icon topicIcon = new
    // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/openTopic.gif"));
    ImageIcon topicIcon = ResManager.getIcon(StaticConst.ICON_OPEN_TOPIC);
    // JLabel topicJcb = new JLabel(topicIcon, SwingConstants.RIGHT);

    JPanel jcbTopicJPanel = new JPanel();
    JLabel jcbTopicText = new JLabel();
    private JLabel jcbTopicIcon = new JLabel();

    public CenterFilterPanel(NewsScreen parent) {
        this.parent = parent;
        init();
        setText();
        setFont();
        setColor();
    }

    public void init() {
        initUI();
    }

    public void initUI() {
        this.setLayout(null);
        // this.setBorder(new LineBorder(Color.BLACK, 1));
        this.add(viewJl);
        this.add(viewJcb);
        this.add(keywordJl);
        this.add(keywordJtf);
        this.add(industryJl);
        this.add(industryJcb);
        this.add(topicJl);
        this.add(jcbTopicJPanel);
        viewJl.setBounds((int)(3*autoResizeRatio), (int)(5*autoResizeRatio), (int)(40*autoResizeRatio), (int)(22*autoResizeRatio));
        viewJcb.setBounds((int)(45*autoResizeRatio), (int)(5*autoResizeRatio), (int)(100*autoResizeRatio), (int)(22*autoResizeRatio));
        keywordJl.setBounds((int)(145*autoResizeRatio), (int)(5*autoResizeRatio), (int)(83*autoResizeRatio), (int)(22*autoResizeRatio));
        keywordJtf.setBounds((int)(230*autoResizeRatio), (int)(5*autoResizeRatio), (int)(88*autoResizeRatio), (int)(22*autoResizeRatio));
        industryJl.setBounds((int)(318*autoResizeRatio), (int)(5*autoResizeRatio), (int)(50*autoResizeRatio), (int)(22*autoResizeRatio));
        industryJcb.setBounds((int)(370*autoResizeRatio), (int)(5*autoResizeRatio), (int)(125*autoResizeRatio), (int)(22*autoResizeRatio));
        topicJl.setBounds((int)(498*autoResizeRatio), (int)(5*autoResizeRatio), (int)(40*autoResizeRatio), (int)(22*autoResizeRatio));
        
//        viewJl.setBounds(3, 5, 40, 22);
//        viewJcb.setBounds(45, 5, 100, 22);
//        keywordJl.setBounds(145, 5, 83, 22);
//        keywordJtf.setBounds(230, 5, 88, 22);
//        industryJl.setBounds(318, 5, 50, 22);
//        industryJcb.setBounds(370, 5, 125, 22);
//        topicJl.setBounds(498, 5, 40, 22);

        String[] ignor = ResManager.getIgnorKeys(IQClient.NEWS_ID);
        Document document = new KeyIgnorDocument(ignor);
        keywordJtf.setDocument(document);

        // keywordJtf.getDocument().addDocumentListener(new DocumentListener() {
        //
        // public void changedUpdate(DocumentEvent e) {
        // // TODO Auto-generated method stub
        //
        // }
        //
        // public void insertUpdate(DocumentEvent e) {
        // System.out.println("document : ");
        // String text = keywordJtf.getText();
        //
        // if (text.equals("")) {
        // return;
        // } else if (text.substring(text.length() - 1).equals("*")) {
        // final String textWrite = text.substring(0, text.length() - 1);
        // SwingUtilities.invokeLater(new Runnable() {
        //
        // public void run() {
        // // TODO Auto-generated method stub
        // keywordJtf.setText(textWrite);
        // }
        //
        // });
        // }
        // }
        //
        // public void removeUpdate(DocumentEvent e) {
        // // TODO Auto-generated method stub
        //
        // }
        //
        // });

        // keywordJtf.addCaretListener(new CaretListener(){
        // public void caretUpdate(CaretEvent e) {
        // System.out.println("care dot : " + e.getDot());
        // System.out.println("care mark : " + e.getMark());
        // System.out.println("care mark : " + e.getSource().toString());
        // String text = keywordJtf.getText();
        //
        // if(text.equals("")){
        // return;
        // } else if(text.substring(text.length() - 1).equals("*")){
        // final String textWrite = text.substring(0, text.length() - 1);
        // SwingUtilities.invokeLater(new Runnable(){
        //
        // public void run() {
        // // TODO Auto-generated method stub
        // keywordJtf.setText(textWrite);
        // }
        //
        // });
        // }
        // }
        //
        // });

        jcbTopicJPanel.setBorder(BorderFactory.createLineBorder(new Color(40, 60, 70)));
        jcbTopicIcon.setIcon(topicIcon);

        topicIcon.setImage(((ImageIcon) topicIcon).getImage()
                .getScaledInstance(Math.max((int) (topicIcon.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (topicIcon.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        
        jcbTopicJPanel.setLayout(new BorderLayout());
        jcbTopicJPanel.add(jcbTopicText, BorderLayout.CENTER);
        jcbTopicJPanel.add(jcbTopicIcon, BorderLayout.EAST);
//        jcbTopicJPanel.setBounds(540, 5, 100, 22);
        jcbTopicJPanel.setBounds((int)(540*autoResizeRatio), (int)(5*autoResizeRatio), (int)(100*autoResizeRatio), (int)(22*autoResizeRatio));
        viewJl.setHorizontalAlignment(SwingConstants.RIGHT);
        keywordJl.setHorizontalAlignment(SwingConstants.RIGHT);
        industryJl.setHorizontalAlignment(SwingConstants.RIGHT);
        topicJl.setHorizontalAlignment(SwingConstants.RIGHT);
        // topicJcb.setIconTextGap(10);
        viewJcb.addActionListener(parent);
        viewJcb.setActionCommand(NewsScreen.COMMAND_VIEW);
        viewJcb.setUI((ComboBoxUI) MyComboBoxUI.createUI(viewJcb));
        industryJcb.setUI((ComboBoxUI) MyComboBoxUI.createUI(industryJcb));
        keywordJtf.addActionListener(parent);
        keywordJtf.setActionCommand(NewsScreen.COMMAND_KEYWORD);
        industryJcb.addActionListener(parent);
        industryJcb.setActionCommand(NewsScreen.COMMAND_INDUSTRY_CHANGED);
        jcbTopicJPanel.addMouseListener(parent);
        jcbTopicJPanel.setName(NewsScreen.COMMAND_TOPIC_OPEN);
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("NewsBarBGColor"));
        viewJcb.setBackground(Color.WHITE);
        keywordJtf.setBackground(Color.WHITE);
        industryJcb.setBackground(Color.WHITE);
        jcbTopicJPanel.setBackground(Color.WHITE);
    }

    public void setFont() {
        viewJl.setFont(ResManager.getFont("FilterFont",autoResizeRatio));
        //viewJcb.setFont(ResManager.getFont("FilterFont", ResManager.TC));
        //viewJcb.setFont(ResManager.getFont("FilterFont",autoResizeRatio));
        viewJcb.setFont(ResManager.getFont("FilterFont", ResManager.TC, autoResizeRatio));
        
        keywordJl.setFont(ResManager.getFont("FilterFont",autoResizeRatio));
        //keywordJtf.setFont(ResManager.getFont("FilterFont", ResManager.TC));
        //keywordJtf.setFont(ResManager.getFont("FilterFont",autoResizeRatio));
        keywordJtf.setFont(ResManager.getFont("FilterFont", ResManager.TC, autoResizeRatio));
        
        industryJl.setFont(ResManager.getFont("FilterFont",autoResizeRatio));
        //industryJcb.setFont(ResManager.getFont("FilterFont", parent.getNewsLang()));
        //industryJcb.setFont(ResManager.getFont("FilterFont",autoResizeRatio));
        industryJcb.setFont(ResManager.getFont("FilterFont", parent.getNewsLang(), autoResizeRatio));
        
        topicJl.setFont(ResManager.getFont("FilterFont",autoResizeRatio));
        jcbTopicJPanel.setFont(ResManager.getFont("FilterFont",autoResizeRatio));
        jcbTopicText.setFont(ResManager.getFont("FilterFont", parent.getNewsLang(), autoResizeRatio));
        this.setTopColor(ResManager.getColor("NewsTopColor"));
        this.setBottomColor(ResManager.getColor("NewsBottomColor"));
    }

    public void setText() {
        viewJl.setText(ResManager.getText("NewsScreen.View"));
        keywordJl.setText(ResManager.getText("NewsScreen.CodeAndKey"));
        industryJl.setText(ResManager.getText("NewsScreen.Industry"));
        topicJl.setText(ResManager.getText("NewsScreen.Topic"));
    }

    public void changeState(int state) {

        industryJl.setVisible(false);
        industryJcb.setVisible(false);
        topicJl.setVisible(false);
        jcbTopicJPanel.setVisible(false);
        switch (state) {
        case NewsScreen.STATE_ETNEWS_CHI:
            industryJl.setVisible(true);
            industryJcb.setVisible(true);
            topicJl.setVisible(true);
            jcbTopicJPanel.setVisible(true);
            break;
        case NewsScreen.STATE_ETNEWS_ENG:
            industryJl.setVisible(true);
            industryJcb.setVisible(true);
            topicJl.setVisible(true);
            jcbTopicJPanel.setVisible(true);
            break;
        case NewsScreen.STATE_TIPS:
            break;
        case NewsScreen.STATE_RUMOUR:
            break;
        case NewsScreen.STATE_HKEX_CHI:
            break;
        case NewsScreen.STATE_NEWS_SEARCH:
            break;
        case NewsScreen.STATE_MY_NEWS:
            break;
        }
    }

    static class MyComboBoxUI extends MetalComboBoxUI {
        int newsBarTitleWidth = 0;
        double autoResizeRatio = IQController.monitorRatio;

        public static ComponentUI createUI(JComponent c) {
            return new MyComboBoxUI();
        }

        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                public void show() {
                    Dimension popupSize = new Dimension((int)(210*autoResizeRatio), (int)(18 * 8*autoResizeRatio));
                    scroller.setPreferredSize(popupSize);
                    show(comboBox, newsBarTitleWidth, comboBox.getHeight());// getPopupHeightForRowCount(10));
                }
            };
            popup.getAccessibleContext().setAccessibleParent(comboBox);
            return popup;
        }
    }
}
