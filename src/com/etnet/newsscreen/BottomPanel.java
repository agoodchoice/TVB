package com.etnet.newsscreen;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Set;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.ResManager;

/**
 * @classname : BottomPanel.java
 * @author : chris
 * @version :
 * @data : 2010-5-19
 */
public class BottomPanel extends JPanel {
    private static final Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
    NewsScreen parent;

    JLabel topicJl = new JLabel();
    JLabel topicValueJl = new UnderLineLabel();

    JLabel stockJl = new JLabel();
    JPanel stockJp = new JPanel();

    JLabel industryJl = new JLabel();
    JLabel industryValueJl = new UnderLineLabel();

    JLabel totalJl = new JLabel();
    JLabel totalValueJl = new JLabel();

    JLabel ensureJl = new JLabel();
    double autoResizeRatio = IQController.getInstance().monitorRatio;
    

    public BottomPanel(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    private void init() {
        initUI();
        initData();
    }

    private void initUI() {
        this.setPreferredSize(new Dimension((int)(950*autoResizeRatio), (int)(16*autoResizeRatio)));
       
        this.setLayout(null);
        this.add(topicJl);
        this.add(topicValueJl);
        this.add(stockJl);
        this.add(stockJp);
        this.add(industryJl);
        this.add(industryValueJl);
        this.add(totalJl);
        this.add(totalValueJl);
        this.add(ensureJl);
        topicJl.setBounds((int)((120 + 40 - 20)*autoResizeRatio), 0, (int)((68 + 40)*autoResizeRatio), ((int)(16*autoResizeRatio)));
        topicValueJl.setBounds((int)((190 + 40 + 40 + 5 - 20)*autoResizeRatio), 0, (int)(100*autoResizeRatio), ((int)(16*autoResizeRatio)));
        stockJl.setBounds((int)((290 + 80 - 20)*autoResizeRatio), 0, (int)((58 + 40)*autoResizeRatio), ((int)(16*autoResizeRatio)));
        // stockJl.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.BLACK));
        stockJp.setBounds((int)((350 + 120 - 20)*autoResizeRatio), 0, (int)((100 + 10+10)*autoResizeRatio), ((int)(16*autoResizeRatio)));
        stockJp.setLayout(new FlowLayout(FlowLayout.LEFT, (int)(5*autoResizeRatio), (int)(1*autoResizeRatio)));
        // 350, 100
        industryJl.setBounds((int)((450 + 160 - 80+10)*autoResizeRatio), 0, (int)((38 + 40)*autoResizeRatio), ((int)(16*autoResizeRatio)));
        // industryJl.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.BLACK));
        industryValueJl.setBounds((int)((490 + 200 + 5 - 80+10)*autoResizeRatio), 0, (int)((100 + 80)*autoResizeRatio), ((int)(16*autoResizeRatio)));

        totalJl.setBounds((int)(700*autoResizeRatio), 0, (int)(40*autoResizeRatio), ((int)(16*autoResizeRatio)));
        // totalJl.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.BLACK));
        totalValueJl.setBounds((int)(740*autoResizeRatio), 0, (int)(30*autoResizeRatio), ((int)(16*autoResizeRatio)));
        ensureJl.setBounds((int)(2*autoResizeRatio), 0, (int)(400*autoResizeRatio), ((int)(16*autoResizeRatio)));
        // totalValueJl.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.BLACK));

        topicJl.setHorizontalAlignment(SwingConstants.RIGHT);
    
        stockJl.setHorizontalAlignment(SwingConstants.RIGHT);
        industryJl.setHorizontalAlignment(SwingConstants.RIGHT);
        ensureJl.setHorizontalAlignment(SwingConstants.LEFT);

        topicValueJl.addMouseListener(parent);
        topicValueJl.setName(NewsScreen.COMMAND_BOTTOM_TOPIC);
        topicValueJl.setCursor(handCursor);
        industryValueJl.addMouseListener(parent);
        industryValueJl.setName(NewsScreen.COMMAND_BOTTOM_INDUSTRY);
        industryValueJl.setCursor(handCursor);

    }

    private void initData() {

    }

    public void setColor() {
        this.setBackground(ResManager.getColor("NewsBarBGColor"));
        stockJl.setBackground(ResManager.getColor("NewsBarBGColor"));
        stockJp.setBackground(ResManager.getColor("NewsBarBGColor"));

        topicJl.setForeground(ResManager.getColor("NewsScreen.TextColor"));
        stockJl.setForeground(ResManager.getColor("NewsScreen.TextColor"));
        industryJl.setForeground(ResManager.getColor("NewsScreen.TextColor"));

        topicValueJl.setForeground(ResManager.getColor("NewsScreen.TextLinkColor"));
        industryValueJl.setForeground(ResManager.getColor("NewsScreen.TextLinkColor"));
        totalJl.setForeground(ResManager.getColor("NewsScreen.TextLinkColor"));
        totalValueJl.setForeground(ResManager.getColor("NewsScreen.TextLinkColor"));

        ensureJl.setForeground(ResManager.getColor("BottomLinkColor"));

    }

    public void setFont() {
        topicJl.setFont(ResManager.getFont("FooterFont",autoResizeRatio));
        stockJl.setFont(ResManager.getFont("FooterFont",autoResizeRatio));
      
        industryJl.setFont(ResManager.getFont("FooterFont",autoResizeRatio));
        topicValueJl.setFont(ResManager.getFont("FooterFont", parent.getNewsLang(), autoResizeRatio));
       
        industryValueJl.setFont(ResManager.getFont("FooterFont", parent.getNewsLang(),autoResizeRatio));
    
        totalJl.setFont(ResManager.getFont("FooterFont", ResManager.ENG,autoResizeRatio));
      
        totalValueJl.setFont(ResManager.getFont("FooterFont", ResManager.ENG, autoResizeRatio));

        ensureJl.setFont(ResManager.getFont("FooterFont",autoResizeRatio));
    }

    public void setText() {
        topicJl.setText(ResManager.getText("NewsScreen.RelatedTopic"));
        stockJl.setText(ResManager.getText("NewsScreen.RelatedCode"));
        industryJl.setText(ResManager.getText("NewsScreen.RelatedIndustry"));
        totalJl.setText("Total : ");
        ensureJl.setText(ResManager.getText("NewsScreen.AlertBottom"));
    }

    public void changeState(int state) {
        switch (state) {
        case NewsScreen.STATE_NEWS_SEARCH:
            topicJl.setVisible(false);
            stockJl.setVisible(false);
            industryJl.setVisible(false);
            topicValueJl.setVisible(false);
            industryValueJl.setVisible(false);
            stockJp.setVisible(false);
            totalJl.setVisible(true);
            totalValueJl.setVisible(true);
            ensureJl.setVisible(false);
            break;

        // case NewsScreen.STATE_MY_NEWS:
        // case NewsScreen.STATE_EVENT_NEWS:
        // topicJl.setVisible(false);
        // stockJl.setVisible(false);
        // industryJl.setVisible(false);
        // topicValueJl.setVisible(false);
        // industryValueJl.setVisible(false);
        // stockJp.setVisible(false);
        // totalJl.setVisible(false);
        // totalValueJl.setVisible(false);
        // break;

        case NewsScreen.STATE_ETNEWS_CHI:
        case NewsScreen.STATE_ETNEWS_ENG:
            topicJl.setVisible(true);
            stockJl.setVisible(true);
            industryJl.setVisible(true);
            topicValueJl.setVisible(true);
            industryValueJl.setVisible(true);
            stockJp.setVisible(true);
            totalJl.setVisible(false);
            totalValueJl.setVisible(false);
            ensureJl.setVisible(false);
            break;
        case NewsScreen.STATE_EVENT_NEWS:
            topicJl.setVisible(false);
            stockJl.setVisible(false);
            industryJl.setVisible(false);
            topicValueJl.setVisible(false);
            industryValueJl.setVisible(false);
            stockJp.setVisible(false);
            totalJl.setVisible(false);
            totalValueJl.setVisible(false);
            ensureJl.setVisible(true);
            break;
        default:
            topicJl.setVisible(false);
            stockJl.setVisible(false);
            industryJl.setVisible(false);
            topicValueJl.setVisible(false);
            industryValueJl.setVisible(false);
            stockJp.setVisible(false);
            totalJl.setVisible(false);
            totalValueJl.setVisible(false);
            ensureJl.setVisible(false);
            break;
        }
        this.validate();
        repaint();
    }

    public void setTotalNum(int total) {
        totalValueJl.setText(String.valueOf(total));
    }

    public void setBottomData(NewsInfo info) {
        topicValueJl.setText("");
        stockJp.removeAll();
        industryValueJl.setText("");
        industryValueJl.setVisible(false);
        stockJp.validate();
        stockJp.repaint();
        if (info == null) {
            return;
        }
        String topic = info.getNewsTopic();
        String[] relatedStocks = info.getRelatedStocks();
        Set<String> relatedIndustrys = info.getRelatedIndustrys();
        if (topic != null) {
            topicValueJl.setText(topic);
        }
        if (relatedStocks != null) {
            for (int i = 0; i < relatedStocks.length && i < 3; i++) {
                UnderLineLabel label = new UnderLineLabel(relatedStocks[i]);
                stockJp.add(label);
                label.setName(NewsScreen.COMMAND_BOTTOM_STOCK);
                
                label.addMouseListener(parent);
                label.setFont(ResManager.getFont("FooterNumFont",autoResizeRatio));
                label.setForeground(ResManager.getColor("NewsScreen.TextLinkColor"));
                label.setCursor(handCursor);
            }
        }
        if (parent.state_I != NewsScreen.STATE_MY_NEWS && parent.state_I != NewsScreen.STATE_COMMENTARY
                && relatedIndustrys != null && relatedIndustrys.size() != 0) {
            String relatedIndustry = relatedIndustrys.iterator().next();
            int lang;
            switch (parent.getNewsLang()) {
            case ResManager.ENG:
                lang = ResManager.ENG;
                break;

            default:
                lang = ResManager.TC;
                break;
            }
            String ind = StaticDataController.getIndustryName(relatedIndustry, lang);
            industryValueJl.setVisible(true);
            industryValueJl.setText(ind);
            industryValueJl.setToolTipText(relatedIndustry);
        }
        invalidate();
        repaint();
    }

    public void displayData(boolean display) {
        if (!display) {
            topicJl.setVisible(false);
            stockJl.setVisible(false);
            industryJl.setVisible(false);
            topicValueJl.setVisible(false);
            industryValueJl.setVisible(false);
            stockJp.setVisible(false);
        } else {
            topicJl.setVisible(true);
            stockJl.setVisible(true);
            industryJl.setVisible(true);
            topicValueJl.setVisible(true);
            industryValueJl.setVisible(true);
            stockJp.setVisible(true);
        }

    }

    public void resetBottom() {
        topicValueJl.setText("");
        stockJp.removeAll();
        industryValueJl.setText("");
        industryValueJl.setVisible(false);
        stockJp.validate();
        stockJp.repaint();
        totalValueJl.setText("");
    }

}
