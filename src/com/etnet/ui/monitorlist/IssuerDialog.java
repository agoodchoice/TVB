package com.etnet.ui.monitorlist;

import info.clearthought.layout.TableLayout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.cookie.MonitorListScreenCookieObj;

class IssuerDialog extends JDialog {
    private JPanel mainPanel;
    private JPanel titleBar;
    private JPanel btnBar;
    private JPanel contentPanel;

    private JLabel titleLabel;
    private JLabel closeLabel;

    private JButton enterBtn;
    private JButton cancelBtn;

    private List<JCheckBox> issuerList = new ArrayList<JCheckBox>();
    private final static int COL = 4;
    private FilterPanel filterPanel = null;
    private Vector<Integer> selectedVector = new Vector<Integer>();
    private Vector<Integer> selectedIssuers = null;
    private MonitorListScreenCookieObj cookieObj = MonitorListScreen.getCookieObj();

    private JCheckBox checkBox;
    double autoResizeRatio = IQController.monitorRatio;

    public IssuerDialog(Frame frame, final FilterPanel fltPanel, final JCheckBox checkBox) {
        super(frame);

        this.filterPanel = fltPanel;
        this.checkBox = checkBox;

        titleLabel = new JLabel();
        titleLabel.setHorizontalAlignment(JLabel.LEFT);
        titleLabel.setVerticalAlignment(JLabel.CENTER);

        closeLabel = new JLabel();
        // closeLabel.setIcon(ResManager.getIcon(StaticConst.ICON_CLOSE));
        closeLabel.setHorizontalAlignment(JLabel.RIGHT);
        closeLabel.setVerticalAlignment(JLabel.CENTER);
        closeLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                setVisible(false);
            }
        });

        titleBar = new JPanel();
        titleBar .setLayout(new TableLayout(new double[][] { { 5*autoResizeRatio, TableLayout.FILL, 50.0*autoResizeRatio, 5*autoResizeRatio }, { TableLayout.FILL } }));
//        titleBar .setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL, 2.0 / 5, 5 }, { TableLayout.FILL } }));
        titleBar.add(titleLabel, "1, 0");
        titleBar.add(closeLabel, "2, 0");

        contentPanel = new JPanel();

        enterBtn = new JButton();
        cancelBtn = new JButton();
        enterBtn.setFocusPainted(false);
        cancelBtn.setFocusPainted(false);
        enterBtn.setBorder(BorderFactory.createRaisedBevelBorder());
        cancelBtn.setBorder(BorderFactory.createRaisedBevelBorder());
        enterBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
                if (filterPanel != null) {
                    if (checkBox.isSelected()) {
                        filterPanel.gatherSimpleFilterValue(); // TODO
                    } else {
                        checkBox.setSelected(true);
                    }
                } else {
                    checkBox.setSelected(true);
                }

                selectedVector.clear();
                selectedIssuers.clear();
                JCheckBox box = null;
                for (int i = 0; i < issuerList.size(); i++) {
                    box = issuerList.get(i);
                    if (box.isSelected()) {
                        selectedVector.add(i);
                        selectedIssuers.add(i);
                    }
                }

                cookieObj.writeCookie();
            }
        });
        cancelBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                for (int i = 0; i < issuerList.size(); i++) {
                    issuerList.get(i).setSelected(false);
                }
            }
        });

        btnBar = new JPanel();
        btnBar.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, 0.2*autoResizeRatio, 5*autoResizeRatio, 0.2*autoResizeRatio, TableLayout.FILL },
                { TableLayout.FILL, 25*autoResizeRatio, TableLayout.FILL } }));
//        btnBar.setLayout(new TableLayout(new double[][] { { TableLayout.FILL, 0.2, 5, 0.2, TableLayout.FILL },
//                { TableLayout.FILL, 25, TableLayout.FILL } }));
        btnBar.add(enterBtn, "1, 1");
        btnBar.add(cancelBtn, "3, 1");

        double[][] layoutSize = new double[][] { { TableLayout.FILL }, { 25*autoResizeRatio, TableLayout.FILL, 45*autoResizeRatio } };
//        double[][] layoutSize = new double[][] { { TableLayout.FILL }, { 25, TableLayout.FILL, 45 } };
        mainPanel = new JPanel();
        mainPanel.setLayout(new TableLayout(layoutSize));
        mainPanel.add(titleBar, "0, 0");
        mainPanel.add(contentPanel, "0, 1");
        mainPanel.add(btnBar, "0, 2");

        this.add(mainPanel, BorderLayout.CENTER);
        this.setUndecorated(true);
        this.setModal(true);

        this.setColor();
        this.setFont();
        this.setText();
    }

    private void rebuildContentPanel() {
        contentPanel.removeAll();
        int totalIssuer = issuerList.size();
        if (totalIssuer <= 0) {
            this.setSize((int)(420*autoResizeRatio), (int)((70 + 30)*autoResizeRatio));
//            this.setSize(420, 70 + 30);
            contentPanel.revalidate();
            contentPanel.repaint();
            return;
        }

        int row = (totalIssuer % 4 == 0) ? (totalIssuer / 4) : (totalIssuer / 4 + 1);
        double[] rowSize = new double[row];

        if (rowSize.length == 1) {
            rowSize[0] = TableLayout.FILL;
        } else {
            for (int i = 0; i < rowSize.length; i++) {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }
        double[] colSize = new double[IssuerDialog.COL];
        for (int i = 0; i < colSize.length; i++) {
            colSize[i] = 1.0 / colSize.length;
        }

        contentPanel.setLayout(new TableLayout(new double[][] { colSize, rowSize }));
        JCheckBox box = null;
        Color bgColol = Color.WHITE;
        Font font = new Font("PMingLiU", Font.PLAIN, (int)(13*autoResizeRatio));
        for (int i = 0; i < totalIssuer; i++) {
            box = issuerList.get(i);
            box.setBackground(bgColol);
            box.setFont(font);
            contentPanel.add(box, (i % IssuerDialog.COL) + ", " + (i / IssuerDialog.COL));
        }

        int h = (int)(row) * 25;
        this.setSize((int)(420*autoResizeRatio), (int)((70 + h)*autoResizeRatio));
//        this.setSize(420, 70 + h);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void setIssuerList(List<JCheckBox> issuerList) {
        this.issuerList = issuerList;
        if (issuerList != null) {
            for (int i = 0; i < issuerList.size(); i++) {
                if (selectedVector.contains(i)) {
                    issuerList.get(i).setSelected(true);
                }
            }
        }
        this.rebuildContentPanel();
    }

    public void setSelectedIssuers(Vector<Integer> selectedIssuers) {
        this.selectedIssuers = selectedIssuers;
        selectedVector.clear();

        if ((selectedIssuers != null) && (selectedIssuers.size() > 0)) {
            for (int i = 0; i < selectedIssuers.size(); i++) {
                selectedVector.add(selectedIssuers.get(i));
            }
        }
    }

    public void setColor() {
        Color titleBarBgColor = ResManager.getColor("MonitorListScreen.IssuerDialogTitleBarBgColor");
        Color titleBarFgColor = ResManager.getColor("MonitorListScreen.IssuerDialogTitleBarFgColor");
        Color borderColor = ResManager.getColor("MonitorListScreen.IssuerDialogBorderColor");
        Color contentBgColor = ResManager.getColor("MonitorListScreen.IssuerDialogContentBgColor");
        Color btnBgColor = ResManager.getColor("MonitorListScreen.IssuerDialogButtonBgColor");
        Color textColor = ResManager.getColor("MonitorListScreen.IssuerDialogTextColor");

        titleBar.setBackground(titleBarBgColor);
        titleLabel.setForeground(titleBarFgColor);
        closeLabel.setForeground(titleBarFgColor);

        mainPanel.setBorder(BorderFactory.createMatteBorder(0, 2, 2, 2, borderColor));
        contentPanel.setBackground(contentBgColor);
        btnBar.setBackground(contentBgColor);

        if ((issuerList != null) && (issuerList.size() > 0)) {
            for (JCheckBox box : issuerList) {
                box.setBackground(contentBgColor);
                box.setForeground(textColor);
            }
        }

        enterBtn.setBackground(btnBgColor);
        cancelBtn.setBackground(btnBgColor);
        enterBtn.setForeground(textColor);
        cancelBtn.setForeground(textColor);

        closeLabel.setIcon(ResManager.getIcon(StaticConst.ICON_CLOSE));
    }

    public void setFont() {
        Font font = ResManager.getFont("IssuerDialogFont",autoResizeRatio);
        titleLabel.setFont(font);
        closeLabel.setFont(font);
        enterBtn.setFont(font);
        cancelBtn.setFont(font);
    }

    public void setText() {
        titleLabel.setText(ResManager.getText("MonitorListScreen.IssuerDialog_Title"));
        closeLabel.setText(ResManager.getText("MonitorListScreen.IssuerDialog_Close"));
        enterBtn.setText(ResManager.getText("MonitorListScreen.IssuerDialog_OK"));
        cancelBtn.setText(ResManager.getText("MonitorListScreen.IssuerDialog_Reset"));
    }

    public List<String> getSelectedIssuers() {
        if ((issuerList != null) && (issuerList.size() > 0)) {
            List<String> list = new ArrayList<String>();
            for (JCheckBox box : issuerList) {
                if (box.isSelected()) {
                    list.add(box.getText());
                }
            }
            return list;
        } else {
            return null;
        }
    }
}