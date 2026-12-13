package com.etnet.ui.broker.brokerlist;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQRadioButton;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.translog.Util;

public class TopPanel extends IQPanel {
    /**
	 *
	 */
    private static final long serialVersionUID = 1L;
    BrokerListScreen screen;

    public TopPanel(BrokerListScreen screen) {
        this.screen = screen;
        createGUI();
    }

    IQLabel brokerIndexTextLabel = new IQLabel();
    IQLabel filterByTextLabel = new IQLabel();
    IQLabel brokerTextLabel = new IQLabel();
    // IQLabel areaTextLbel = new IQLabel();
    private final IQTextField brokerCodeTextField = new IQTextField();
    // IQComboBox regionsComboBox = new IQComboBox();
    IQLabel displayTextLabel = new IQLabel();
    IQRadioButton severalBrokerButton = new IQRadioButton();
    // IQLabel severalBrokerTextLabel = new IQLabel();
    IQRadioButton brokerFirmButton = new IQRadioButton();
    // IQLabel brokerFirmTextLabel = new IQLabel();

    // private ImagePanel panel;
    JPanel whiteBorderPanel = new JPanel();

    ButtonGroup buttonGroup = new ButtonGroup();
    // Color blackColor = ResManager.getColor("Text");
    Color blackColor = new Color(0, 0, 0);
    Color greyColor = new Color(204, 204, 204);
    Font prestringFont = ResManager.getFont("BrokerListScreen.prestringFont");
    Font brokerCodeFont = ResManager.getFont("BrokerListScreen.BrokerCdFont");

    String preString = null; // BrokerListScreen.preString
    String preStringGrp = null;

    private void createGUI() {
        // ImageIcon titleIcon = new
        // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/titleBar.gif"));
        // panel = new ImagePanel(titleIcon);
        // panel.setBaseSize(889, 40);
        // double width = 890d;
        // double height = 39d;
        // double[][] size = { { 91 / width, 64 / width, 253 / width, 37 / width, 11 / width, 169 / width, 51 / width,
        // 45 / width, 125 / width, 37 / width, 7 / width }, { 3 / height, 30 / height, 6 / height } };
        // panel.setLayout(new TableLayout(size));

        setColor();
        setFont();
        setText();

        // panel.add(brokerIndexTextLabel, "0,1");
        // panel.add(whiteBorderPanel, "2,1");
        // panel.add(filterByTextLabel, "6,1");
        // panel.add(brokerTextLabel, "7,1");
        // panel.add(brokerCodeTextField, "8,1");
        // panel.add(areaTextLbel, "5,1");
        // panel.add(regionsComboBox, "7,1");

        double width = 890d;
        double height = 39d;
        double[][] size = {
                { 91 / width, 64 / width, 253 / width, 37 / width, 11 / width, 169 / width, 51 / width, 45 / width,
                        125 / width, 37 / width, 7 / width }, { 3 / height, 30 / height, 6 / height } };
        this.setLayout(new TableLayout(size));
        this.add(brokerIndexTextLabel, "0,1");
        this.add(whiteBorderPanel, "2,1");
        this.add(filterByTextLabel, "6,1");
        this.add(brokerTextLabel, "7,1");
        this.add(brokerCodeTextField, "8,1");

        {
            double newWidth = 250;
            /*
             * double[][] size1 = { { 24 / newWidth, 70 / newWidth, 14 / newWidth, 21 / newWidth, 42 / newWidth, 79 /
             * newWidth }, { TableLayout.FILL } };
             */
            double[][] size1 = {
                    { 57 / newWidth, 24 / newWidth + 55 / newWidth, 14 / newWidth, 21 / newWidth,
                            42 / newWidth + 37 / newWidth }, { TableLayout.FILL } };
            whiteBorderPanel.setLayout(new TableLayout(size1));

            severalBrokerButton.setOpaque(false);
            brokerFirmButton.setOpaque(false);

            buttonGroup.add(severalBrokerButton);
            buttonGroup.add(brokerFirmButton);
            severalBrokerButton.setSelected(true);

            whiteBorderPanel.add(displayTextLabel, "0,0");
            whiteBorderPanel.add(severalBrokerButton, "1,0");
            severalBrokerButton.setFocusable(false);
            // whiteBorderPanel.add(severalBrokerTextLabel, "2,0");
            whiteBorderPanel.add(brokerFirmButton, "4,0");
            brokerFirmButton.setFocusable(false);
            // whiteBorderPanel.add(brokerFirmTextLabel, "5,0");
        }

        brokerIndexTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        filterByTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        brokerTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        brokerCodeTextField.setHorizontalAlignment(SwingConstants.LEFT);
        // areaTextLbel.setHorizontalAlignment(SwingConstants.RIGHT);
        displayTextLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // severalBrokerTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
        // brokerFirmTextLabel.setHorizontalAlignment(SwingConstants.LEFT);

        // this.setBorder(Util.createTitleBarBorder());

        FilterActionListener actionListener = new FilterActionListener();

        /*
         * change from mouse listener to action listener, the aim is to avoid this case that sometime the radio button
         * was selected ,but it not executed it's function editor: david
         */
        brokerFirmButton.addActionListener(actionListener);
        severalBrokerButton.addActionListener(actionListener);

        brokerCodeTextField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() != KeyEvent.VK_UP && e.getKeyCode() != KeyEvent.VK_LEFT
                        && e.getKeyCode() != KeyEvent.VK_DOWN && e.getKeyCode() != KeyEvent.VK_RIGHT
                        && e.getKeyCode() != KeyEvent.VK_ADD && e.getKeyCode() != KeyEvent.VK_MULTIPLY) {
                    screen.setScrollBarToTop();
                    queryStr = brokerCodeTextField.getText().trim();
                    screen.query(queryStr, 0, groupFlag);
                }
            }

            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    screen.keyCodeUp(true);
                    break;
                case KeyEvent.VK_LEFT:
                    screen.keyCodeUp(true);
                    break;
                case KeyEvent.VK_DOWN:
                    screen.keyCodeUp(false);
                    break;
                case KeyEvent.VK_RIGHT:
                    screen.keyCodeUp(false);
                    break;
                case KeyEvent.VK_ENTER:
                    screen.linkToBrokerMonitoring();
                    break;
                default:
                    break;
                }
            }
        });

        brokerCodeTextField.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (!brokerCodeTextField.getText().equals("")) {
                    // fixed bug 13648, the line code have nothing use, except it cause this bug.
                    // because after this setFont , tableLayout resetfont it to prestringFont
                    // brokerCodeTextField.setFont(brokerCodeFont);
                    brokerCodeTextField.setText("");
                    brokerCodeTextField.setForeground(blackColor);
                }
            }
        });

        brokerCodeTextField.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {

            }

            public void focusLost(FocusEvent e) {
                if (brokerCodeTextField.getText().trim().equals(""))
                    clearQuery();
            }
        });
        brokerCodeTextField.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str.equals("*") || str.equals("+") || str.equals("-") || str.equals(".") || str.equals("/")) {
                    return;
                }
                super.insertString(offs, str, a);
            }
        });

        /*
         * before, two radio buttons were combined by two radio buttons and two labels, they make codes look like more
         * complex, in fact, two radio buttons can achieve this function , so note some before codes editor: david
         */

        // severalBrokerTextLabel.addMouseListener(new MouseAdapter() {
        // public void mouseClicked(MouseEvent e) {
        // severalBrokerButton.setSelected(true);
        // groupFlag = false;
        // screen.query(queryStr, region, groupFlag);
        // if (groupFlag) {
        // if (brokerCodeTextField.getText().trim().equals(ResManager.getText("BrokerListScreen.preString"))) {
        // brokerCodeTextField.setText(ResManager.getText("BrokerListScreen.preStringGrp"));
        // }
        // } else {
        // if (brokerCodeTextField.getText().trim()
        // .equals(ResManager.getText("BrokerListScreen.preStringGrp"))) {
        // brokerCodeTextField.setText(ResManager.getText("BrokerListScreen.preString"));
        // }
        // }
        // }
        // });
        // brokerFirmTextLabel.addMouseListener(new MouseAdapter() {
        // public void mouseClicked(MouseEvent e) {
        // brokerFirmButton.setSelected(true);
        // groupFlag = true;
        // screen.query(queryStr, region, groupFlag);
        // if (groupFlag) {
        // if (brokerCodeTextField.getText().trim().equals(ResManager.getText("BrokerListScreen.preString"))) {
        // brokerCodeTextField.setText(ResManager.getText("BrokerListScreen.preStringGrp"));
        // }
        // } else {
        // if (brokerCodeTextField.getText().trim()
        // .equals(ResManager.getText("BrokerListScreen.preStringGrp"))) {
        // brokerCodeTextField.setText(ResManager.getText("BrokerListScreen.preString"));
        // }
        // }
        // }
        // });
        // this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        // this.add(panel, "0, 0");
    }

    int region = 0;
    String queryStr;
    boolean groupFlag = false;

    public boolean getGroupFlag() {
        return groupFlag;
    }

    public void setGroupFlag(boolean groupFlag) {
        this.groupFlag = groupFlag;
    }

    private class FilterActionListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            groupFlag = brokerFirmButton.isSelected();
            clearQuery();
            screen.query(queryStr, region, groupFlag);
            screen.setScrollBarToTop();
            if (groupFlag) {
                brokerCodeTextField.setText(ResManager.getText("BrokerListScreen.preStringGrp"));
            } else {
                brokerCodeTextField.setText(ResManager.getText("BrokerListScreen.preString"));
            }
        }
    }

    public void clearQuery() {
        brokerCodeTextField.setFont(prestringFont);
        if (groupFlag) {
            brokerCodeTextField.setText(preStringGrp);
        } else {
            brokerCodeTextField.setText(preString);
        }
        brokerCodeTextField.setForeground(greyColor);
        queryStr = "";
    }

    @Override
    public void clearData() {
        // secChiEngNameLabel.clearData();
        // eventReminderValue.setText("");
        // evtReminderStruct.clearData();
        // industryPriceUDPanel.clearData();
    }

    public int getRegion() {
        return region;
    }

    public void setRegion(int region) {
        this.region = region;
    }

    public String getQueryStr() {
        return queryStr;
    }

    public void setQueryStr(String queryStr) {
        this.queryStr = queryStr;
    }

    public static void main(String[] args) {
        Util.testPanel(new TopPanel(null), 890, 39);
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("Title_Bar_BG");
        // Color bgColor = ResManager.getColor("Background_colour");
        Color whiteColor = ResManager.getColor("Title_Text");
        Color buttonColor = ResManager.getColor("ButtonColor");

        // Color greyColor = new Color(150, 150, 150);
        // this.setBackground(bgColor);
        whiteBorderPanel.setBackground(bgColor);
        // whiteBorderPanel.setBorder(BorderFactory.createLineBorder(whiteColor));
        brokerIndexTextLabel.setForeground(whiteColor);
        filterByTextLabel.setForeground(whiteColor);
        brokerTextLabel.setForeground(whiteColor);
        brokerCodeTextField.setForeground(greyColor);
        // areaTextLbel.setForeground(whiteColor);
        displayTextLabel.setForeground(whiteColor);
        // severalBrokerTextLabel.setForeground(whiteColor);
        // brokerFirmTextLabel.setForeground(whiteColor);
        // regionsComboBox.setForeground(whiteColor);
        severalBrokerButton.setForeground(whiteColor);
        brokerFirmButton.setForeground(whiteColor);
        // regionsComboBox.setBackground(bgColor);

        this.setBackground(bgColor);
        this.setBorder(Util.createTitleBarBorder());
    }

    public void setFont() {
        // Font numberFont = ResManager.getFont("BrokerListScreen.titleBarLabelNumber");
        Font wordFont = ResManager.getFont("BrokerScreen.titleBarLabelText");
        Font bigFont = ResManager.getFont("BrokerScreen.titleBar");

        brokerIndexTextLabel.setBaseFont(bigFont);
        filterByTextLabel.setBaseFont(wordFont);
        brokerTextLabel.setBaseFont(wordFont);
        // brokerCodeTextField.setBaseFont(brokerCodeFont);
        // brokerCodeTextField.setFont(prestringFont);
        displayTextLabel.setBaseFont(wordFont);
        // severalBrokerTextLabel.setBaseFont(wordFont);
        // brokerFirmTextLabel.setBaseFont(wordFont);
        severalBrokerButton.setBaseFont(wordFont);
        brokerFirmButton.setBaseFont(wordFont);
        /*
         * brokerCodeTextField.setFont(wordFont); brokerNameComboBox.setFont(comboBoxFont);
         * indexIndustryComboBox.setFont(comboBoxFont); secNameCodeButton.setFont(smallWordFont);
         */
    }

    public void setText() {
        preString = ResManager.getText("BrokerListScreen.preString");
        preStringGrp = ResManager.getText("BrokerListScreen.preStringGrp");

        brokerIndexTextLabel.setText(ResManager.getText("BrokerListScreen.brokerIndexText")); // "經紀索引"
        filterByTextLabel.setText(ResManager.getText("BrokerListScreen.filterByText")); // "篩選:"
        brokerTextLabel.setText(ResManager.getText("BrokerListScreen.brokerText")); // "券商"
        // if(brokerCodeTextField.equals("") || brokerCodeTextField.equals("代號/中文/英文") ||
        // brokerCodeTextField.equals("Code/Chi/Eng")) {
        brokerCodeTextField.setForeground(greyColor);
        brokerCodeTextField.setFont(prestringFont);
        if (groupFlag) {
            brokerCodeTextField.setText(ResManager.getText("BrokerListScreen.preStringGrp"));
        } else {
            brokerCodeTextField.setText(ResManager.getText("BrokerListScreen.preString"));
        }
        // }
        // areaTextLbel.setText(ResManager.getText("BrokerListScreen.areaText")); //"地區"
        displayTextLabel.setText(ResManager.getText("BrokerScreen.display")); // "顯示: "
        // severalBrokerTextLabel.setText(ResManager.getText("BrokerListScreen.severalBrokerText")); // "個別經紀"
        // brokerFirmTextLabel.setText(ResManager.getText("BrokerListScreen.brokerFirmText")); // "券商"
        // screen.query(queryStr, 0, groupFlag);
        severalBrokerButton.setText(ResManager.getText("BrokerListScreen.severalBrokerText")); // "個別經紀"
        brokerFirmButton.setText(ResManager.getText("BrokerListScreen.brokerFirmText")); // "券商"
    }
}
