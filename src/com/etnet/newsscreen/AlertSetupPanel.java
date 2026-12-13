package com.etnet.newsscreen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.JTableHeader;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;
import com.etnet.utilities.NumberFormatter;

/**
 * @classname : NewsSetupPanel.java
 * @author : chris
 * @version :
 * @data : 2010-7-8
 */
public class AlertSetupPanel extends JDialog {

    private final static int CODE_W = 60;
    private final static int NAME_W = 100;
    private final static int TYPE_W = 80;
    private final static int CRI_W = 600;
    private final static int DEL_W = 32;

    private NewsScreen parent;
    AlertTableModel alertModel = new AlertTableModel();
    AlertCellRender alertRender = new AlertCellRender();
    List<AlertStruct> oldList = new ArrayList<AlertStruct>();
    List<AlertStruct> newList = new ArrayList<AlertStruct>();
    // private TitleBar tb;

    JPanel centerJp = new JPanel();
    JLabel singleCodeJl = new JLabel();
    MyPanel codePanel = new MyPanel();
    JLabel codeJl = new JLabel();
    JTextField codeJtf = new JTextField();
    JCheckBox resultJcb = new JCheckBox();
    JCheckBox researchJcb = new JCheckBox();
    JCheckBox corporateJcb = new JCheckBox();
    JCheckBox changeJcb = new JCheckBox();
    JCheckBox rumorsJcb = new JCheckBox();
    JButton add1Jb = new JButton();

    JLabel commJl = new JLabel();
    MyPanel commPanel = new MyPanel();
    JComboBox commJcb = new JComboBox();
    JButton add2Jb = new JButton();

    JLabel setupCritJl = new JLabel();
    JLabel numOfrecordJl = new JLabel();
    JScrollPane setupJsp = new JScrollPane();
    JTable setupJt = new JTable();

    JPanel bottomJp = new JPanel();
    JButton saveJb = new JButton();
    JButton cancelJb = new JButton();
    String alertCantAdd;
    String codeFirm;
    String commFirm;
    double autoResizeRatio = IQController.monitorRatio;

    public AlertSetupPanel(NewsScreen parent) {
        super(parent.frame, ResManager.getText("NewsScreen.Title"), true);
        this.parent = parent;
        init();
    }

    public void init() {
        initUI();
        setText();
        setFont();
        setColor();
    }

    public void initUI() {
        // this.setPreferredSize(new Dimension(850 - 50, 360));
        this.setLayout(new BorderLayout());
        this.setResizable(false);
        this.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        // this.set
        // this.createTitileBar();
        // tb.setPreferredSize(new Dimension(850, 18));

        // centerJp.setPreferredSize(new Dimension(800, ));
        centerJp.setLayout(null);
        this.add(centerJp, BorderLayout.CENTER);
        centerJp.add(singleCodeJl);
        centerJp.add(codePanel);
        centerJp.add(commJl);
        centerJp.add(commPanel);
        centerJp.add(setupCritJl);
        centerJp.add(numOfrecordJl);
        centerJp.add(setupJsp);
        singleCodeJl.setBounds(5, 11, 73, 20);
        codePanel.setBounds(78, 5, 770 - 50, 30);
        commJl.setBounds(5, 46, 73, 20);
        commPanel.setBounds(78, 40, 160, 30);
        setupCritJl.setBounds(5, 70, 120, 20);
        numOfrecordJl.setBounds(5, 95, 140, 20);
        setupJsp.setBounds(5, 120, 700, 180);
        setupJsp.getViewport().add(setupJt);
        setupJsp.setBorder(new LineBorder(Color.BLACK, 1));

        codePanel.setLayout(null);
        codePanel.add(codeJl);
        codePanel.add(codeJtf);
        codePanel.add(resultJcb);
        codePanel.add(researchJcb);
        codePanel.add(corporateJcb);
        codePanel.add(changeJcb);
        codePanel.add(rumorsJcb);
        codePanel.add(add1Jb);
        codeJl.setBounds(5, 3 + 3, 40, 20);
        codeJtf.setBounds(50, 4 + 3, 60, 20);
        resultJcb.setBounds(115, 3 + 3, 80, 20);
        researchJcb.setBounds(200, 3 + 3, 80, 20);
        corporateJcb.setBounds(285, 3 + 3, 80, 20);
        changeJcb.setBounds(370, 3 + 3, 80, 20);
        rumorsJcb.setBounds(455, 3 + 3, 70, 20);
        add1Jb.setBounds(700 - 50, 3 + 3, 40, 20);
        add1Jb.setMargin(new Insets(0, 0, 0, 0));
        add2Jb.setMargin(new Insets(0, 0, 0, 0));
        commPanel.setLayout(null);
        commPanel.add(commJcb);
        commPanel.add(add2Jb);
        commJcb.setBounds(5, 3 + 3, 90, 20);
        add2Jb.setBounds(100, 3 + 3, 40, 20);

        this.add(bottomJp, BorderLayout.SOUTH);
        bottomJp.setPreferredSize(new Dimension(850 - 50, 30));
        bottomJp.setLayout(null);
        bottomJp.add(saveJb);
        bottomJp.add(cancelJb);
        saveJb.setBounds(722 - 50, 5, 50, 20);
        cancelJb.setBounds(770 - 50, 5, 50, 20);
        saveJb.setMargin(new Insets(5, 0, 5, 0));
        cancelJb.setMargin(new Insets(5, 0, 5, 0));

        JTableHeader th = setupJt.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setAlignmentX(SwingConstants.LEFT);
        th.setDefaultRenderer(alertRender);

        Set<String> commSet = new LinkedHashSet<String>();
        commSet.add(NewsStorage.ALERT_SELECT);// xuanzemingjia
        commSet.add("\u77f3\u93e1\u6cc9");
        commSet.add("\u6881\u696d\u8c6a");
        commSet.addAll(parent.getCommList());
        Iterator<String> iterator = commSet.iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            commJcb.addItem(iterator.next());
        }

        setupJt.setModel(alertModel);
        newList = parent.queryNewsAlert();
        oldList = new ArrayList<AlertStruct>(newList);
        parent.displayEventNews(oldList);
        alertModel.setAlertList(newList);
        setupJt.setDefaultRenderer(Object.class, alertRender);
        setupJt.setShowHorizontalLines(false);
        setupJt.setRowSelectionAllowed(false);

        setupJt.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                jtHeadlines_mousePressed(e);
            }
        });

        add1Jb.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                List<String> criterias = getCriterias();
                String code = NumberFormatter.formatShorter(codeJtf.getText());
                if (isValidCode(code) && criterias.size() != 0 && newList.size() < 20) {
                    AlertStruct alertStruct = new AlertStruct();
                    alertStruct.setCriterias(criterias);
                    alertStruct.setTarget(AlertStruct.TARGET_CODE);
                    code = NumberFormatter.formatLonger(code);
                    alertStruct.setCode(code);
                    String name = StaticDataController.getSecName(code, ResManager.TC);
                    // alertStruct.setName(name);
                    alertStruct.setOrderNum(newList.size());
                    if (!hasAlertStruct(newList, alertStruct)) {

                        newList.add(alertStruct);
                        alertModel.fireTableRowsInserted(newList.size(), newList.size());
                        repaint();
                    }
                } else if (newList.size() == 20) {
                    // JOptionPane.showMessageDialog(null, alertCantAdd, alertCantAdd, JOptionPane.INFORMATION_MESSAGE);
                    Util.showMessageDialog(parent, alertCantAdd);
                } else {
                    // JOptionPane.showMessageDialog(null, codeFirm, codeFirm, JOptionPane.INFORMATION_MESSAGE);
                    Util.showMessageDialog(parent, codeFirm);
                }
            }
        });
        add2Jb.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String expert = (String) commJcb.getSelectedItem();
                if (!expert.equals(NewsStorage.ALERT_SELECT) && newList.size() < 20) {
                    AlertStruct alertStruct = new AlertStruct();
                    List<String> criterias = new ArrayList<String>();
                    criterias.add(expert);
                    alertStruct.setCriterias(criterias);
                    alertStruct.setTarget(AlertStruct.TARGET_COMM);
                    alertStruct.setOrderNum(newList.size());
                    if (!hasAlertStruct(newList, alertStruct)) {

                        newList.add(alertStruct);
                        alertModel.fireTableRowsInserted(newList.size(), newList.size());
                        repaint();
                    }
                } else if (newList.size() == 20) {
                    // JOptionPane.showMessageDialog(null, alertCantAdd, alertCantAdd, JOptionPane.INFORMATION_MESSAGE);
                    Util.showMessageDialog(parent, alertCantAdd);
                } else {
                    // JOptionPane.showMessageDialog(null, commFirm, commFirm, JOptionPane.INFORMATION_MESSAGE);
                    Util.showMessageDialog(parent, commFirm);
                }
            }
        });

        saveJb.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                oldList = new ArrayList<AlertStruct>(newList);
                parent.changeNewsAlert(oldList);
                parent.displayEventNews(oldList);
                inActive();
            }

        });

        cancelJb.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                newList.clear();
                inActive();
            }

        });
        // setColor();
    }

    private boolean hasAlertStruct(List<AlertStruct> newList, AlertStruct alertStruct) {
        if (newList.size() == 0)
            return false;
        for (int i = 0; i < newList.size(); i++) {
            if (newList.get(i).toString().equals(alertStruct.toString())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidCode(String code) {
        boolean isValidCode = false;
        if (!code.trim().equals("") && StaticDataController.isValidSecCode(code)) {
            isValidCode = true;
        }
        return isValidCode;
    }

    public List<String> getCriterias() {
        List<String> criList = new ArrayList<String>();
        if (resultJcb.isSelected()) {
            criList.add(NewsStorage.ALERT_RESULT);
        }
        if (researchJcb.isSelected()) {
            criList.add(NewsStorage.ALERT_RESEARCH);
        }
        if (corporateJcb.isSelected()) {
            criList.add(NewsStorage.ALERT_CORPORATE);
        }
        if (changeJcb.isSelected()) {
            criList.add(NewsStorage.ALERT_CHANGES);
        }
        if (rumorsJcb.isSelected()) {
            criList.add(NewsStorage.ALERT_RUMOURS);
        }
        return criList;
    }

    public void jtHeadlines_mousePressed(MouseEvent e) {
        if (e.getClickCount() >= 2) {
            alertModel.userChangedHeadlineSelection(setupJt.getSelectedRow(), setupJt.getSelectedColumn(), true);
        } else {
            alertModel.userChangedHeadlineSelection(setupJt.getSelectedRow(), setupJt.getSelectedColumn(), false);

        }
    }

    private void createTitileBar() {
        // tb = new TitleBar();
        // this.add(tb, BorderLayout.NORTH);
    }

    private void setColumeWeight() {
        setupJt.getColumnCount();
        this.setupJt.getColumnModel().getColumn(0).setPreferredWidth(CODE_W);
        this.setupJt.getColumnModel().getColumn(1).setPreferredWidth(NAME_W);
        this.setupJt.getColumnModel().getColumn(2).setPreferredWidth(TYPE_W);
        this.setupJt.getColumnModel().getColumn(3).setPreferredWidth(CRI_W);
        this.setupJt.getColumnModel().getColumn(4).setPreferredWidth(DEL_W);
        this.setupJt.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    }

    public void active() {
        newList = new ArrayList<AlertStruct>(oldList);
        alertModel.setAlertList(newList);

        this.setColumeWeight();
        this.setVisible(true);
    }

    public void inActive() {
        this.setVisible(false);
    }

    public void setText() {
        this.setTitle(ResManager.getText("NewsScreen.Title"));
        singleCodeJl.setText(ResManager.getText("NewsScreen.SingleCode"));
        codeJl.setText(ResManager.getText("NewsScreen.Code"));
        resultJcb.setText(ResManager.getText("NewsScreen.Result", ResManager.TC));
        researchJcb.setText(ResManager.getText("NewsScreen.Research", ResManager.TC));
        corporateJcb.setText(ResManager.getText("NewsScreen.Corporate", ResManager.TC));
        changeJcb.setText(ResManager.getText("NewsScreen.Changes", ResManager.TC));
        rumorsJcb.setText(ResManager.getText("NewsScreen.Rumours", ResManager.TC));
        add1Jb.setText(ResManager.getText("NewsScreen.Add"));

        commJl.setText(ResManager.getText("NewsScreen.Comm"));
        add2Jb.setText(ResManager.getText("NewsScreen.Add"));

        setupCritJl.setText(ResManager.getText("NewsScreen.SetupCri"));
        numOfrecordJl.setText(ResManager.getText("NewsScreen.NumofRe"));
        alertModel.setText();
        // setupJt.setText(ResManager.getText("NewsScreen.SingleCode"));

        saveJb.setText(ResManager.getText("NewsScreen.Save"));
        cancelJb.setText(ResManager.getText("NewsScreen.Cancel"));

        codeFirm = (ResManager.getText("NewsScreen.AlertCodeFirm"));
        commFirm = (ResManager.getText("NewsScreen.AlertCommFirm"));
        alertCantAdd = (ResManager.getText("NewsScreen.AlertCantAdd"));
    }

    public void setFont() {
        Font font = ResManager.getFont("N_AlertFont",autoResizeRatio);
        Font chiFont = ResManager.getFont("N_AlertFont", ResManager.TC);
        Font chiFont1 = ResManager.getFont("N_AlertFont",autoResizeRatio);
        
        this.setFont(font);
        singleCodeJl.setFont(font);
        codeJl.setFont(font);
        resultJcb.setFont(chiFont1);
        researchJcb.setFont(chiFont1);
        corporateJcb.setFont(chiFont1);
        changeJcb.setFont(chiFont1);
        rumorsJcb.setFont(chiFont1);
        add1Jb.setFont(font);

        commJl.setFont(font);
        commJcb.setFont(chiFont1);
        add2Jb.setFont(font);

        setupCritJl.setFont(font);
        numOfrecordJl.setFont(font);
        alertModel.setText();
        // setupJt.setText(ResManager.getText("NewsScreen.SingleCode"));

        saveJb.setFont(font);
        cancelJb.setFont(font);
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("N_AlertBGColor"));
        setupCritJl.setForeground(ResManager.getColor("N_AlertHDColor"));
    }

    class TitleBar extends JPanel {
        JLabel titleLabel;
        JLabel closeLabel;
        // Icon closeIcon = new
        // ImageIcon(this.getClass().getClassLoader().getResource("resource/images/news/close.gif"));
        Icon closeIcon = ResManager.getIcon(StaticConst.ICON_CLOSE_02);

        public TitleBar() {
            titleLabel = new JLabel();
            closeLabel = new JLabel(closeIcon);
            closeLabel.setName(NewsScreen.COMMAND_ALERT_CLOSE);
            closeLabel.addMouseListener(parent);

            this.setLayout(new BorderLayout());
            this.add(titleLabel, BorderLayout.CENTER);
            this.add(closeLabel, BorderLayout.EAST);
            this.setPreferredSize(new Dimension(800, 18));

            // this.changeEncoding(encod);
            this.setColor();
            this.setText();
        }

        void setColor() {
            // this.setBackground(titleBGColor);
            // titleLabel.setForeground(titleColor);
        }

        void setFont() {
            // titleLabel.setFont(titleFont);
        }

        void setText() {
            titleLabel.setText(ResManager.getText("NewsScreen.AlertSetup"));

        }

        int encod = 1;

        void changeEncoding(int i) {
            this.encod = i;
            this.setFont();
            // titleLabel.setText(titleText[i]);
        }

        void destroyTB() {
            titleLabel = null;
            closeLabel = null;
            closeIcon = null;
        }
    }

    class MyPanel extends JPanel {
        private int inset = 2;

        public void paintComponent(Graphics g) {
            Color borderColor1 = ResManager.getColor("N_AlertBorderColor1");
            Color borderColor2 = ResManager.getColor("N_AlertBorderColor2");
            int h = this.getHeight() - 2;
            int w = this.getWidth() - 2;
            int h2 = this.getHeight() - 1;
            int w2 = this.getWidth() - 1;
            g.setColor(borderColor1);
            g.drawLine(0, inset, inset, 0);
            g.drawLine(0, inset, 0, h - inset);
            g.drawLine(0, h - inset, inset, h);
            g.drawLine(inset, h, w - inset, h);
            g.drawLine(w - inset, h, w, h - inset);
            g.drawLine(w, inset, w, h - inset);
            g.drawLine(w, inset, w - inset, 0);
            g.drawLine(w - inset, 0, inset, 0);
            g.setColor(borderColor2);
            // g.drawLine(1, inset, inset, 1);
            // g.drawLine(1, inset, 1, h2 - inset);
            // g.drawLine(1, h2 - inset, inset, h2);
            // g.drawLine(inset, h2, w2 - inset, h2);
            // g.drawLine(w2 - inset, h2, w2, h2 - inset);
            // g.drawLine(w2, inset, w2, h2 - inset);
            // g.drawLine(w2, inset, w2 - inset, 1);
            // g.drawLine(w2 - inset, 1, inset, 1);

            g.drawLine(1, inset, inset, 1);
            g.drawLine(1, h - inset, inset, h + 1);
            g.drawLine(w - inset, h + 1, w + 1, h - inset);
            g.drawLine(w + 1, inset, w - inset, 1);

            g.drawLine(1, inset, 1, h - inset);
            g.drawLine(w + 1, inset, w + 1, h - inset);
            g.drawLine(inset, h + 1, w - inset, h + 1);
            g.drawLine(w - inset, 1, inset, 1);
        }
    }

}
