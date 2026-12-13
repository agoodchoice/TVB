package com.etnet.ui.broker;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.BevelBorder;
import javax.swing.border.LineBorder;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.ScalePanel;

public class BrokerSearchJPanel extends ScalePanel {
    public final static int SCREEN_TYPE_FULL = 0;
    public final static int SCREEN_TYPE_MED_NORMAL = 1;
    public final static int SCREEN_TYPE_MED_HORI = 2;
    public final static int SCREEN_TYPE_MED_QUARTER = 3;

    private int screenType = SCREEN_TYPE_FULL;

    Color titleBGColor;
    Color titleColor;
    Color bgColor;

    Font titleFont;
    Font categoryFont;
    Font topicFont;

    JPanel jpCdSearch;

    Screen parent;
    public HeaderPanel headerPanel;

    public BrokerSearchListTablePanel brokerSearchListTablePanel;

    int jpCategoryH = 30;

    public BrokerSearchJPanel(Screen parent) {
        this.parent = parent;
        jbInit();
    }

    public BrokerSearchJPanel(int screenType, Screen parent) {
        this.screenType = screenType;
        this.parent = parent;
        jbInit();
    }

    public void active() {
        this.setVisible(true);
    }

    private void createTitileBar() {
        // headerPanel = new HeaderPanel();
        brokerSearchListTablePanel = new BrokerSearchListTablePanel(screenType, parent, this);
        // this.add(headerPanel, BorderLayout.NORTH);
        this.add(brokerSearchListTablePanel, BorderLayout.CENTER);
        // this.setBounds(0, 0, 800, 800);
    }

    private void jbInit() {
        // jpCdSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        // jpCdSearch.setBackground(Color.white);
        this.setLayout(new BorderLayout());
        // this.add(jpCdSearch);
        this.createTitileBar();
        // this.addFocusListener(new FocusListener() {
        // public void focusGained(FocusEvent e) {
        // }
        //
        // public void focusLost(FocusEvent e) {
        // // setCodeSearchVisible(false);
        // }
        // });
        setColor();
    }

    public void setColor() {
        titleBGColor = ResManager.getColor("PopupTitleBGColor");
        bgColor = ResManager.getColor("CodeSearch.ButtonBarBGColor");

        this.setBorder(new LineBorder(titleBGColor, 2));
        this.setBackground(bgColor);
        brokerSearchListTablePanel.getScrollPane().getViewport().setBackground(ResManager.getColor("BackgroundColour"));
        brokerSearchListTablePanel.getScrollPane().setBorder(BorderFactory.createEmptyBorder());
        repaint();
    }

    public void setText() {
        if (brokerSearchListTablePanel != null) {
            brokerSearchListTablePanel.setText();
        }
    }

    public void setFont() {
        if (brokerSearchListTablePanel != null) {
            brokerSearchListTablePanel.setFont();
        }
    }

    public class HeaderPanel extends JPanel {
        JLabel titleLabel;

        JLabel closeLabel;
        IQTextField textField;
        // Icon closeIcon = new
        // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/close.gif"));
        Icon closeIcon = ResManager.getIcon(StaticConst.ICON_CLOSE_02);

        public HeaderPanel() {
            titleLabel = new JLabel();
            closeLabel = new JLabel(closeIcon);
            textField = new IQTextField("");
            textField.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));

            final double BW = 890D;
            double[][] size = { { 5, 60 / BW, 10, 350 / BW, 5, TableLayoutConstants.FILL, 180 / BW, 5, 144 / BW },
                    { 5 / 40D, TableLayoutConstants.FILL, 8 / 40D } };
            TableLayout tableLayout = new TableLayout(size);
            this.setLayout(tableLayout);

            // this.setLayout(new BorderLayout());
            this.add(textField, "1, 1");
            // this.add(closeLabel, BorderLayout.EAST);
            // this.setPreferredSize(new Dimension(800, 30));
            textField.addKeyListener(new java.awt.event.KeyAdapter() {
                public void keyReleased(KeyEvent e) {
                    brokerSearchListTablePanel.setHighlightString(textField.getText().toUpperCase());
                    // brokerSearchListTablePanel.query(textField.getText().toUpperCase(),
                    // null, "");
                }
            });

            this.setText();
            this.setFont();
            this.setColor();
            textField.setBackground(Color.RED);
        }

        void setColor() {
            this.setBackground(titleBGColor);
            titleLabel.setForeground(titleColor);
        }

        void setFont() {
            titleLabel.setFont(titleFont);
        }

        int encod = 1;

        void setText() {
            titleLabel.setText(ResManager.getText("NewsScreen.PopupTitle"));
        }

        void destroyTB() {
            titleLabel = null;
            closeIcon = null;
            textField = null;
        }

        public IQTextField getTextField() {
            return textField;
        }
    }
}
