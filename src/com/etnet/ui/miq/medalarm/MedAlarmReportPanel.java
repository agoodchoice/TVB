package com.etnet.ui.miq.medalarm;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.table.JTableHeader;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.limitalarm.AlarmReportAddedListener;
import com.etnet.ui.limitalarm.report.LimitAlarmReportScreen;
import com.etnet.ui.limitalarm.report.LimitAlarmReportTabelCellRenderer;
import com.etnet.ui.limitalarm.report.LimitAlarmReportTabelModel;
import com.etnet.ui.limitalarm.report.bean.LimitAlarmReport;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupPanel;
import com.etnet.ui.translog.Util;

public class MedAlarmReportPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public MedAlarmReportPanel() {
        createGUI();
        moreInit();
    }

    private void moreInit() {
        setTableColumnWidth();
        closeButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                hideThis();
            }

        });
        setupButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                popupSetup();
            }

        });
        model.setDataAccess(LimitAlarmReportScreen.getInstance().getDataAccess());
        renderer.setDataAccess(LimitAlarmReportScreen.getInstance().getDataAccess());
        AlarmReportAddedListener reportAddedListener = new AlarmReportAddedListener() {

            public void reportAdded(LimitAlarmReport report) {
                model.fireTableDataChanged();
            }

            public boolean isActive() {
                return MedAlarmReportPanel.this.active;
            }

        };
        model.getDataAccess().addAlarmAddedListener(reportAddedListener);
    }

    JPanel titlePanel;

    private void createGUI() {
        // final double BW = 335d;
        final double BH = 160d;

        titlePanel = createTitlePanel();
        JPanel contentPanel = createContentPanel();

        TableLayout thisLayout = new TableLayout(new double[][] { { 0, TableLayout.FILL, 0 },
                { 20 / BH, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titlePanel, "1, 0");
        this.add(contentPanel, "1, 1");
    }

    private IQLabel titleLabel;
    private IQButton setupButton;
    private IQButton closeButton;

    private JPanel createTitlePanel() {
        titleLabel = new IQLabel("title");
        setupButton = new IQButton("Setup");
        setupButton.setFocusable(false);
        setupButton.setBorderPainted(false);
        setupButton.setFocusPainted(false);
        setupButton.setMargin(new Insets(0, 0, 0, 0));
        closeButton = new IQButton(new ImageIcon(this.getClass().getClassLoader()
                .getResource("resource/images/miq_alarmRport_close.gif")));
        closeButton.setFocusable(false);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);

        TableLayout titPaneleLayout = new TableLayout(new double[][] {
                { 3, TableLayout.FILL, 60 / 330d, 5, 18 / 330d, 2 }, { 2, TableLayout.FILL, 2 } });
        JPanel result = new JPanel(titPaneleLayout);
        result.add(titleLabel, "1, 1");
        result.add(setupButton, "2, 1");
        result.add(closeButton, "4, 1");
        return result;
    }

    IQTable reportTable;
    IQScrollPane scrollPane;
    LimitAlarmReportTabelModel model;
    LimitAlarmReportTabelCellRenderer renderer;

    private JPanel createContentPanel() {
        model = new LimitAlarmReportTabelModel() {
            public int getRowCount() {
                if (this.getDataAccess() == null) {
                    return 0;
                }
                return this.getDataAccess().getRowCount();
            }
        };
        renderer = new LimitAlarmReportTabelCellRenderer() {
            // Color oddRowColor = new Color(255, 255, 205);
            //
            // public Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean
            // isSelected,
            // boolean hasFocus, int row, int column) {
            // Component superComponent = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
            // column);
            // if (row >= 0) {
            // if (row % 2 == 0) {
            // superComponent.setBackground(oddRowColor);
            // } else {
            // superComponent.setBackground(Color.white);
            // }
            // }
            // return superComponent;
            // }

            public void setFont() {
                Font nameFont = ResManager.getFont("AlarmTableNameFont");
                Font valueFont = ResManager.getFont("AlarmTableValueFont");
                setNameFont(new Font(nameFont.getName(), nameFont.getStyle(), 11));
                setValueFont(new Font(valueFont.getName(), valueFont.getStyle(), 11));
            }
        };
        reportTable = new IQTable();
        reportTable.setModel(model);
        reportTable.setDefaultRenderer(Object.class, renderer);
        reportTable.setRowHeight(20);
        reportTable.setRowSelectionAllowed(true);
        reportTable.setShowGrid(false);
        reportTable.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = reportTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(renderer);

        scrollPane = new IQScrollPane(reportTable);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        JPanel result = new JPanel();
        result.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        result.add(scrollPane, "0, 0");
        return result;
    }

    private void setTableColumnWidth() {
        Util.setColumnWidth(reportTable, new int[] { 40, 65, 100, 75, 80 });
    }

    public void hideThis() {
        if (this.getParent() != null) {
            final Container parent = this.getParent();
            parent.remove(this);
            this.setActive(false);
            parent.repaint();
        }
    }

    private void popupSetup() {
        LimitAlarmSetupPanel.getInstance().setActive(true);
    }

    static MedAlarmReportPanel instance = new MedAlarmReportPanel();

    public static MedAlarmReportPanel getInstance() {
        return instance;
    }

    public static void main(String[] args) {
        MedAlarmReportPanel demo = new MedAlarmReportPanel();
        com.etnet.ui.translog.Util.testPanel(demo, 335, 160 + 5);
    }

    boolean active = false;

    public void setActive(boolean b) {
        if (active == b) {
            return;
        }
        this.active = b;
        if (this.active) {
            LimitAlarmReportScreen.getInstance().getDataAccess().setUnread(false);
            reportTable.scrollRectToVisible(reportTable.getCellRect(0, 0, true));
        }
    }

    public void setColor() {
        titleLabel.setForeground(Color.white);
        setupButton.setBackground(new Color(162, 20, 50));
        setupButton.setForeground(Color.white);
        titlePanel.setBackground(new Color(94, 94, 94));
        renderer.setColor();
        scrollPane.getViewport().setBackground(ResManager.getColor("Row_BG1"));
    }

    public void setFont() {
        renderer.setFont();
    }

    public void setText() {
        titleLabel.setText(ResManager.getText("LimitAlarm.report_tipTitle"));
        setupButton.setText(ResManager.getText("LimitAlarm.report_tipSetup"));
        model.setText();
        model.fireTableDataChanged();
        model.fireTableRowsUpdated(-1, -1);
        setTableColumnWidth();
    }
}
