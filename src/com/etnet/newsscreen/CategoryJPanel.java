package com.etnet.newsscreen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.ui.ResManager;

/**
 * @classname : CategoryJPanel.java
 * @author : chris
 * @version :
 * @data : 2010-6-11
 */
public class CategoryJPanel extends JPanel {
    private static final Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
    NewsScreen parent;
    TitleBar tb;
    Map<String, Set<String>> mapCategory = Collections.synchronizedMap(new LinkedHashMap<String, Set<String>>());
    Map mapEnc = Collections.synchronizedMap(new HashMap());
    JPanel jpCategory;
    List<JPanel> jpList;
    JScrollPane jsp;
    Color titleBGColor;
    Color titleColor;
    Color categoryBGColor;
    Color categoryColor;
    Color topicBGColor;
    Color topicColor;

    Font titleFont;
    Font categoryFont;
    Font topicFont;
    ImageIcon image = new ImageIcon();
    double autoResizeRatio = IQController.monitorRatio;
    public CategoryJPanel(NewsScreen parent) {
        this.parent = parent;
        jbInit();
    }

    private void jbInit() {
        this.setBounds(0, 0, (int)(510*autoResizeRatio), (int)(280*autoResizeRatio));
        this.setBorder(BorderFactory.createLineBorder(Color.RED));
        jsp = new JScrollPane();
        jpCategory = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, (int)(5*autoResizeRatio)));
        jpList = new ArrayList<JPanel>();
        jpCategory.setBackground(Color.white);
//        jsp.setPreferredSize(new Dimension(480, 280));
        jsp.setPreferredSize(new Dimension((int)(480*autoResizeRatio), (int)(280*autoResizeRatio)));
        jsp.setViewportView(jpCategory);

        this.setLayout(new BorderLayout());
        this.add(jsp, BorderLayout.CENTER);
        this.createTitileBar();
        jsp.setVisible(true);
        setCategory();

        // mapEnc.put(TotalNewsStorage.HOT_NEWST, hotNews);
        // mapEnc.put(TotalNewsStorage.CHINA_NEWST, chinaNews);
        // mapEnc.put(TotalNewsStorage.BLOCK_TRADET, blockTrade);
        // mapEnc.put(TotalNewsStorage.RESEARCHT, research);
        // mapEnc.put(TotalNewsStorage.RESULTS_ANNT, result);
        // mapEnc.put(TotalNewsStorage.DATAT, data);
        // mapEnc.put(TotalNewsStorage.M_ECONOMYT, mEconomy);
        // mapEnc.put(TotalNewsStorage.OTHERT, other);

        jpCategory.setPreferredSize(new Dimension((int)(480*autoResizeRatio), (int)((jpCategoryH + 40)*autoResizeRatio)));

        setColor();
       
    }

    private void createTitileBar() {
        tb = new TitleBar();
        this.add(tb, BorderLayout.NORTH);
    }

    class TitleBar extends JPanel {
        JLabel titleLabel;
        JLabel closeLabel;
        // Icon closeIcon = new
        // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/close.gif"));
        ImageIcon closeIcon = ResManager.getIcon(StaticConst.ICON_CLOSE_02);
        

        public TitleBar() {
            titleLabel = new JLabel();
          
            image.setImage(closeIcon.getImage()
                    .getScaledInstance(Math.max((int) (closeIcon.getIconWidth() * autoResizeRatio), 1),
                                       Math.max((int) (closeIcon.getIconHeight() * autoResizeRatio), 1),
                                       Image.SCALE_DEFAULT));
            closeLabel = new JLabel(image);

            
            closeLabel.setName(NewsScreen.COMMAND_TOPIC_CLOSE);
            closeLabel.addMouseListener(parent);

            this.setLayout(new BorderLayout());
            this.add(titleLabel, BorderLayout.CENTER);
            this.add(closeLabel, BorderLayout.EAST);
            this.setPreferredSize(new Dimension((int)(800*autoResizeRatio), (int)(18*autoResizeRatio)));

            this.setText();
            this.setFont();
            this.setColor();
        }

        void setColor() {
            this.setBackground(titleBGColor);
            titleLabel.setForeground(titleColor);
        }

        void setFont() {
        	titleFont = ResManager.getFont("PopupTitleFont",parent.getNewsLang(),autoResizeRatio);
            titleLabel.setFont(titleFont);
        }

        int encod = 1;

        void setText() {
            titleLabel.setText(ResManager.getText("NewsScreen.PopupTitle",parent.getNewsLang()));
        }

        void destroyTB() {
            titleLabel = null;
            closeLabel = null;
            closeIcon = null;
        }
    }

    public void setCategory() {
        Set<String> set = null;

        if (parent.getCategoryMap(NewsStorage.ETNET_NEWS) != null) {
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.HOT_TOPICS));
            mapCategory.put(NewsStorage.HOT_TOPICS, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.MARKET_TREND));
            mapCategory.put(NewsStorage.MARKET_TREND, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.HK_Economy));
            mapCategory.put(NewsStorage.HK_Economy, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.CHINA_NEWS));
            mapCategory.put(NewsStorage.CHINA_NEWS, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.BLOCK_TRADE));
            mapCategory.put(NewsStorage.BLOCK_TRADE, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.RESULT_AN));
            mapCategory.put(NewsStorage.RESULT_AN, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.RESEARCH_RE));
            mapCategory.put(NewsStorage.RESEARCH_RE, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.MACRO_ECON));
            mapCategory.put(NewsStorage.MACRO_ECON, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.COMPANY_NEWS));
            mapCategory.put(NewsStorage.COMPANY_NEWS, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.PROPERTY_BUSINESS));
            mapCategory.put(NewsStorage.PROPERTY_BUSINESS, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.IPO));
            mapCategory.put(NewsStorage.IPO, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.ETF));
            mapCategory.put(NewsStorage.ETF, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.WARRANT_CBBC));
            mapCategory.put(NewsStorage.WARRANT_CBBC, set);
            set = (parent.getCategoryMap(NewsStorage.ETNET_NEWS).get(NewsStorage.FOREX_METALS));
            mapCategory.put(NewsStorage.FOREX_METALS, set);
        }
        // return parent.getCategoryMap(NewsStorage.ETNET_NEWS);
    }

    public void active() {
        setCategory();
        drawCategory();
        jpCategory.setPreferredSize(new Dimension((int)(487*autoResizeRatio), (int)((jpCategoryH + 40)*autoResizeRatio)));
        this.jsp.updateUI();
        jsp.getVerticalScrollBar().setValue(0);
        this.setVisible(true);
    }

    public void inActive() {
        this.setVisible(false);
        this.destroy();

    }

    public void drawCategory() {
        jpCategory.removeAll();
        jpList = new ArrayList<JPanel>();
        jsp.setViewportView(jpCategory);
        drawNews();

    }

    int jpCategoryH = 0;

    public void drawNews() {
        jpCategoryH = tb.getHeight();
        int h = 0;
        int posH = 0;

        Iterator<String> iterator = mapCategory.keySet().iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            String key = iterator.next();
            Set<String> set = mapCategory.get(key);
            if (set != null) {

                List<String> values = new ArrayList<String>(set);
                JPanel jp = new CJPanel(key, values);
                jpCategory.add(jp);
                jpList.add(jp);
                h = posH = ((CJPanel) jp).getCHeight();
                jp.setBounds(0, 0, (int)(510*autoResizeRatio), (int)(h*autoResizeRatio));
                jpCategoryH = jpCategoryH + h;
            }

        }
        jpCategoryH = jpCategoryH + 20;
    }

    public void setFont() {
        titleFont = ResManager.getFont("PopupTitleFont",autoResizeRatio);
        
        if (tb != null)
            tb.setFont();
        this.setBorder(new LineBorder(titleBGColor, 2));
    }

    public void setText() {
        tb.setText();
    }

    public void setColor() {
        titleBGColor = ResManager.getColor("PopupTitleBGColor");
        titleColor = ResManager.getColor("PopupTitleColor");
        categoryBGColor = ResManager.getColor("CategoryBGColor");
        categoryColor = ResManager.getColor("CategoryColor");
        topicBGColor = ResManager.getColor("PopupTopicBGColor");
        topicColor = ResManager.getColor("PopupTopicColor");
        if (tb != null)
            tb.setColor();
        this.setBorder(new LineBorder(titleBGColor, 2));
        for (int i = 0; i < jpList.size(); i++) {
            CJPanel jp = (CJPanel) jpList.get(i);
            if (jp != null) {
                jp.setTitleColor(categoryBGColor);
            }
        }
        repaint();
    }

    class CJPanel extends JPanel {
        String category;
        ArrayList v_category;
        Color titleColor;
        int height;

        JPanel jpTitle;
        JLabel jlTitle;

        public int getCHeight() {
            return height;
        }

        public void setCHeight(int height) {
            this.height = height;
        }

        CJPanel(String category, List v_Category) {
            this.category = category;
            this.v_category = (ArrayList) v_Category;
            jbInit();
        }

        public void setTitleColor(Color c) {
            this.titleColor = c;
            jpTitle.setBackground(titleColor);
        }

        private void jbInit() {
            this.setLayout(new BorderLayout());
            addTitleP();
            addTopicP();
        }

        int encod = 1;

        private void addTitleP() {
            jpTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, (int)(4*autoResizeRatio), 0));
            jpTitle.setPreferredSize(new Dimension((int)(487*autoResizeRatio), (int)(22*autoResizeRatio)));
            // encod = cateEnc;
            // String[] cate = (String[]) mapEnc.get(category);
            // String s = cate[encod];

            jlTitle = new JLabel(category);
            // jlTitle.setText(s);
            jlTitle.setPreferredSize(new Dimension((int)(487*autoResizeRatio), (int)(22*autoResizeRatio)));
            jlTitle.setHorizontalAlignment(SwingConstants.LEFT);
            jlTitle.setFont(new Font("PMingLiU", Font.PLAIN, (int)(12*autoResizeRatio)));
            jpTitle.setBackground(categoryBGColor);
            jlTitle.setForeground(categoryColor);
            jpTitle.add(jlTitle);
            this.add(jpTitle, BorderLayout.NORTH);

        }

        class Comparators implements Comparator {

            Vector v = new Vector();

            public int compare(Object o1, Object o2) {
                return ((String) o2).compareTo((String) o1);

            }

            public void setV(Vector v) {
                this.v = v;
            }
        }

        Comparators co = new Comparators();

        private synchronized void addTopicP() {

            JPanel jpTopic = new JPanel();
            JPanel jpTopicC = new JPanel();

            jpTopic.setBackground(topicBGColor);
            jpTopicC.setBackground(topicBGColor);
            jpTopic.setLayout(null);
            v_category = repair();
            Collections.sort(v_category, co);
            if (v_category == null || v_category.size() == 0) {
                this.height = 22;
                return;
            }
            ArrayList v = reBuild(v_category);
            int vSize = v.size();
            int rows = vSize / 6;
            GridLayout gr = new GridLayout(rows, (int)(6*autoResizeRatio));
            jpTopicC.setLayout(gr);

            for (int i = 0; i < vSize; i++) {
                // JLabel jlTopic = new JLabel();
                UnderLineLabel jlTopic = new UnderLineLabel();
                jlTopic.setFont(new Font("PMingLiU", Font.PLAIN, (int)(12*autoResizeRatio)));
                String topic = (String) v.get(i);
                // jlTopic.setPreferredSize(new Dimension(60, 80));
                // jlTopic.setText("<html><u>" + topic + "</u>");
                jlTopic.setText(topic);
                // jlTopic.setBounds(topicX + col * 60, topicY + row * 20, topicW, topicH);
                if (topic != null && !topic.equals("")) {
                    jlTopic.setName(NewsScreen.COMMAND_TOPIC_CHANGED);
                    jlTopic.addMouseListener(parent);
                    jlTopic.setCursor(handCursor);
                }
                jlTopic.setForeground(topicColor);
                jpTopicC.add(jlTopic);
            }

            int w = 487;
            int h = rows * 20;
            // jpTopic.add(jpRight, BorderLayout.CENTER);
            jpTopic.setPreferredSize(new Dimension((int)(w*autoResizeRatio), (int)(h*autoResizeRatio)));
            jpTopicC.setBounds((int)(10*autoResizeRatio), 0, (int)((w - 20)*autoResizeRatio), (int)(h*autoResizeRatio));
            jpTopic.add(jpTopicC);

            this.add(jpTopic, BorderLayout.CENTER);
            this.height = h + 22;
            v_category = repair();
        }

        public synchronized ArrayList reBuild(ArrayList v) {
            int more;
            int size = v.size();
            more = 6 - ((size) % 6);
            if (more != 6)
                for (int i = 0; i < more; i++) {
                    v.add("");
                }
            return v;
        }

        public ArrayList repair() {
            ArrayList v = new ArrayList();
            for (int i = 0; i < v_category.size(); i++) {
                if (!v_category.get(i).equals("") && v_category.get(i) != null) {
                    v.add((String) v_category.get(i));
                }
            }
            return v;
        }

        public void destroy() {
            v_category = null;
        }

        public void changeEncoding(int enc) {
            encod = enc;
            String[] cate = (String[]) mapEnc.get(category);
            jlTitle.setText(cate[enc]);
        }

    }

    public void destroy() {
        // v_hotNews = null;
        // v_chinaNews = null;
        // v_blockTrade = null;
        // v_research = null;
        // v_results = null;
        // v_data = null;
        // v_mEconomy = null;
        // jpList = null;
        // mapCategory = null;
        // jpCategory = null;
        // System.gc();
    }
}
