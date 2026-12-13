package com.etnet.ui.portfolio.setup;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.miq.medportfolio.defaultscreen.MedPortfolioPanel;
import com.etnet.ui.miq.medportfolio.dualquote.MiqPortfolioPanel4DQ;
import com.etnet.ui.portfolio.PortfolioNumComboBoxRenderer;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel;
import com.etnet.ui.portfolio.defaultscreen.bean.ColumnInfo;
import com.etnet.ui.portfolio.multiQuotePortfolio.MultiPortfolioPanel;
import com.etnet.ui.translog.Util;
import com.sun.media.sound.AutoConnectSequencer;

public class SetupPanel extends JPanel {
    InnerPanel outterPanel;

    public SetupPanel(InnerPanel outterPanel) {
        this.outterPanel = outterPanel;
        portfolioSetPanel.setParentPanel(this);
        portfolioNameSetPanel.setParentPanel(this);
        columnSetPanel.setParentPanel(this);
        setColor();
        setText();
        setFont();
        createGUI();
    }

    IQComboBox portfolioComboBox = new IQComboBox();
    IQLabel portfolioSetLabel = new IQLabel();
    IQLabel columnSetLabel = new IQLabel();
    IQLabel portfolioNameSetLabel = new IQLabel();
    JSeparator separator = new JSeparator(JSeparator.VERTICAL);

    Color bgColor;
    Color separatorColor;
    Color borderColor;
    Color labelColor;
    Color comboBoxColor;
    Font comboBoxFont;
    Font linkFont;
    BottomPanel bottomPanel = new BottomPanel(this);

    ActivePanel activePanel;
    PortfolioSetPanel portfolioSetPanel = new PortfolioSetPanel();
    PortfolioNameSetPanel portfolioNameSetPanel = new PortfolioNameSetPanel();
    ColumnSetPanel columnSetPanel = new ColumnSetPanel();
    double autoResizeRatio = IQController.monitorRatio;

    public void createGUI() {
        double width = 774;
        double height = 407;
        double[][] size = {
                { 6 *autoResizeRatio, 71 *autoResizeRatio, 15 *autoResizeRatio, 1 *autoResizeRatio, 161 *autoResizeRatio, 520 *autoResizeRatio },
                { 5 *autoResizeRatio, 23 *autoResizeRatio, 6 *autoResizeRatio, 4 *autoResizeRatio, 18 *autoResizeRatio, 4*autoResizeRatio, 
                  18 *autoResizeRatio, 4 *autoResizeRatio,18 *autoResizeRatio, 259 *autoResizeRatio, 50 *autoResizeRatio } };
//        double[][] size = {
//                { 6 / width, 71 / width, 15 / width, 1 / width, 161 / width, 520 / width },
//                { 5 / height, 23 / height, 6 / height, 4 / height, 18 / height, 4 / height, 18 / height, 4 / height,
//                        18 / height, 259 / height, 50 / height } };
        this.setLayout(new UnResizableTableLayout(size));

        this.add(portfolioComboBox, "1,1,4,1");
        this.add(portfolioSetLabel, "1,4");
        this.add(columnSetLabel, "1,6");
        this.add(portfolioNameSetLabel, "1,8");
        this.add(portfolioSetPanel, "4,3,5,9");
        this.add(separator, "3,3,3,9");
        this.add(bottomPanel, "0,10,5,10");

        activePanel = portfolioSetPanel;

        portfolioSetLabel.setOpaque(true);
        columnSetLabel.setOpaque(true);
        portfolioNameSetLabel.setOpaque(true);

        columnSetLabel.setBorder(null);
        portfolioNameSetLabel.setBorder(null);

        portfolioSetLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                boolean isShowPortfolio = showPortfolioSet();
                if (isShowPortfolio) {
                    changeSaveButtonState(1);
                    portfolioSetLabel.setBackground(comboBoxColor);
                    columnSetLabel.setBackground(bgColor);
                    portfolioNameSetLabel.setBackground(bgColor);

                    portfolioSetLabel.setBorder(BorderFactory.createLineBorder(borderColor));
                    columnSetLabel.setBorder(null);
                    portfolioNameSetLabel.setBorder(null);
                }
            }

            public void mouseEntered(MouseEvent e) {
                portfolioSetLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                portfolioSetLabel.setCursor(Cursor.getDefaultCursor());
            }

        });
        columnSetLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                boolean flag = showColumnSet();
                if (flag) {
                    changeSaveButtonState(1);
                    portfolioSetLabel.setBackground(bgColor);
                    columnSetLabel.setBackground(comboBoxColor);
                    portfolioNameSetLabel.setBackground(bgColor);

                    portfolioSetLabel.setBorder(null);
                    columnSetLabel.setBorder(BorderFactory.createLineBorder(borderColor));
                    portfolioNameSetLabel.setBorder(null);
                }
            }

            public void mouseEntered(MouseEvent e) {
                columnSetLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                columnSetLabel.setCursor(Cursor.getDefaultCursor());
            }

        });
        portfolioNameSetLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                boolean flag = showPortfolioNameSet();
                if (flag) {
                    portfolioSetLabel.setBackground(bgColor);
                    columnSetLabel.setBackground(bgColor);
                    portfolioNameSetLabel.setBackground(comboBoxColor);

                    portfolioSetLabel.setBorder(null);
                    columnSetLabel.setBorder(null);
                    portfolioNameSetLabel.setBorder(BorderFactory.createLineBorder(borderColor));
                }
            }

            public void mouseEntered(MouseEvent e) {
                portfolioNameSetLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                portfolioNameSetLabel.setCursor(Cursor.getDefaultCursor());
            }

        });
        portfolioComboBox.setMaximumRowCount(10);
        portfolioComboBox.setRenderer(new PortfolioNumComboBoxRenderer());
        portfolioComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    if (isUserAction) {
                        portfolioCode = portfolioComboBox.getSelectedIndex() + 1;
                        changePortfolio(portfolioCode);
                    }
                }
            }
        });
    }

    // modify by jason
    protected boolean showPortfolioSet() {
        // add by stephen
        if (getActivePanel() instanceof ColumnSetPanel) {
            if (!leaveColumnSetPage()) {
                return false;
            }
        }

        // add by stephen
        if (getActivePanel() instanceof PortfolioNameSetPanel) {
            if (!leavePortfolioNameSetPage()) {
                return false;
            }
        }

        this.remove(activePanel);
        activePanel.setActive(false);
        this.add(portfolioSetPanel, "4,3,5,9");
        activePanel = portfolioSetPanel;
        activePanel.setActive(true);
        this.revalidate();
        this.repaint();
        return true;
    }

    protected boolean showColumnSet() {
        if (getActivePanel() instanceof PortfolioSetPanel) {
            if (getPortfolioSetPanel().getDataAccess().isDataChanged()) {
                int option = Util.showYesNoOptionDialog(this, storeMessage);
                if (option != JOptionPane.YES_OPTION) {
                    return false;
                }
            }
        }

        // add by stephen
        if (getActivePanel() instanceof PortfolioNameSetPanel) {
            if (!leavePortfolioNameSetPage()) {
                return false;
            }
        }

        this.remove(activePanel);
        activePanel.setActive(false);
        this.add(columnSetPanel, "4,3,5,9");
        activePanel = columnSetPanel;
        activePanel.setActive(true);
        this.revalidate();
        this.repaint();
        return true;
    }

    protected boolean showPortfolioNameSet() {
        if (getActivePanel() instanceof PortfolioSetPanel) {
            if (!leavePortfolioSetPage()) {
                return false;
            }
        }

        // add by stephen
        if (getActivePanel() instanceof ColumnSetPanel) {
            if (!leaveColumnSetPage()) {
                return false;
            }
        }

        this.remove(activePanel);
        activePanel.setActive(false);
        this.add(portfolioNameSetPanel, "4,3,5,9");
        activePanel = portfolioNameSetPanel;
        activePanel.setActive(true);
        this.revalidate();
        this.repaint();
        return true;
    }

    public boolean leavePortfolioSetPage() {
        if (getPortfolioSetPanel().getDataAccess().isDataChanged()) {
            int option = Util.showYesNoOptionDialog(this, storeMessage);
            if (option != JOptionPane.YES_OPTION) {
                return false;
            }
        }
        return true;
    }

    // add stephen
    public boolean leaveColumnSetPage() {
        DefaultListModel initList = getColumnSetPanel().getRightListModel_backup();
        DefaultListModel currList = getColumnSetPanel().getRightListModel();
        ColumnInfo initInfo;
        ColumnInfo currInfo;

        boolean needPopup = false;

        int listCnt = Math.max(currList.size(), initList.size());

        if (currList.size() != initList.size()) {
            needPopup = true;
        } else {
            for (int i = 0; i < listCnt; i++) {
                initInfo = (ColumnInfo) initList.get(i);
                currInfo = (ColumnInfo) currList.get(i);

                if (!(currInfo.equals(initInfo))) {
                    needPopup = true;
                    break;
                }
            }
        }

        if (needPopup) {
            int option = Util.showYesNoOptionDialog(this, storeMessage);
            if (option != JOptionPane.YES_OPTION) {
                return false;
            } else {
                return true;
            }
        }
        return true;
    }

    // add stephen
    public boolean leavePortfolioNameSetPage() {
        if (!(getPortfolioNameSetPanel().getNameTextField().getText().equals(getPortfolioNameSetPanel()
                .getNameTextField_Backup().getText()))) {
            int option = Util.showYesNoOptionDialog(this, storeMessage);
            if (option != JOptionPane.YES_OPTION) {
                return false;
            }
        }
        return true;
    }

    int portfolioCode = 1;
    String promptStr;
    String storeMessage;
    private Color aShareNameLabelFg;

    public static void main(String[] args) {
        Util.testPanel(new SetupPanel(null), 774, 407);
    }

    public void setColor() {
        ResManager.getInstance();
        bgColor = new Color(234, 234, 234);
        // bgColor = ResManager.getColor("setupPanelBGColor");
        separatorColor = new Color(192, 192, 192);
        borderColor = new Color(150, 150, 150);
        // labelColor = ResManager.getColor("Text_Link");
        labelColor = new Color(0, 90, 115);
        comboBoxColor = Color.WHITE;
        // comboBoxColor = ResManager.getColor("comboBoxColor");

        this.setBackground(bgColor);
        separator.setForeground(separatorColor);
        portfolioSetLabel.setForeground(labelColor);
        columnSetLabel.setForeground(labelColor);
        portfolioNameSetLabel.setForeground(labelColor);
        // portfolioComboBox.setBackground(comboBoxColor);
        portfolioComboBox.setBackground(Color.WHITE);

        portfolioSetLabel.setBackground(comboBoxColor);
        columnSetLabel.setBackground(bgColor);
        portfolioNameSetLabel.setBackground(bgColor);

        portfolioSetLabel.setBorder(BorderFactory.createLineBorder(borderColor));
        aShareNameLabelFg = ResManager.getColor("PortfolioScreen.aShareNameLabelFg");
        bottomPanel.setColor();
        portfolioSetPanel.setColor();
        portfolioNameSetPanel.setColor();
        columnSetPanel.setColor();
    }

    public void setFont() {
        comboBoxFont = ResManager.getFont("PortfolioScreen.setup.comboBoxFont",autoResizeRatio);
        linkFont = ResManager.getFont("PortfolioScreen.setup.linkFont",autoResizeRatio);

        portfolioComboBox.setFont(comboBoxFont);
        portfolioSetLabel.setFont(linkFont);
        columnSetLabel.setFont(linkFont);
        portfolioNameSetLabel.setFont(linkFont);
        bottomPanel.setFont();
        portfolioSetPanel.setFont();
        portfolioNameSetPanel.setFont();
        columnSetPanel.setFont();
    }

    public void setText() {
        promptStr = ResManager.getText("PortfolioScreen.prompt");
        storeMessage = ResManager.getText("PortfolioScreen.storeMessage");
        portfolioSetLabel.setText(ResManager.getText("PortfolioScreen.setup.portfolioSetup"));
        columnSetLabel.setText(ResManager.getText("PortfolioScreen.setup.fieldSetup"));
        portfolioNameSetLabel.setText(ResManager.getText("PortfolioScreen.setup.rename"));
        portfolioDefaultName = ResManager.getText("PortfolioScreen.portfolioDefaultName");
        portfolioDefaultName_SH = ResManager.getText("PortfolioScreen.portfolioAShareDefaultName");
        bottomPanel.setText();
        portfolioSetPanel.setText();
        portfolioNameSetPanel.setText();
        columnSetPanel.setText();

        if (ResManager.getLanguage() != ResManager.ENG) {
            portfolioSetLabel.setHorizontalAlignment(SwingConstants.CENTER);
            columnSetLabel.setHorizontalAlignment(SwingConstants.CENTER);
            portfolioNameSetLabel.setHorizontalAlignment(SwingConstants.CENTER);
        } else {
            portfolioSetLabel.setHorizontalAlignment(SwingConstants.LEFT);
            columnSetLabel.setHorizontalAlignment(SwingConstants.LEFT);
            portfolioNameSetLabel.setHorizontalAlignment(SwingConstants.LEFT);
        }
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                activePanel.setActive(false);
                this.dataInit();
                activePanel.setActive(true);
            } else {
                activePanel.setActive(false);
            }
        }
    }

    String portfolioDefaultName;
    String portfolioDefaultName_SH;
    Thread initThread;

    public void dataInit() {
        portfolioNameList = new Vector<String>();
        Map<Integer, Portfolio> portForliosMap;
        if (Parameters.isBOC) {
            portForliosMap = outterPanel.getCommandController().getPortForliosBOC(-1);
        } else {
            portForliosMap = outterPanel.getCommandController().getPortForlios(-1);
        }
        for (int i = 1; i <= Util.getPorfolioNum(); i++) {
            Portfolio portfolio = portForliosMap.get(i);
            if (portfolio != null && portfolio.getPortName() != null && !portfolio.getPortName().equals("")) {
                portfolioNameList.add(portfolio.getPortName());
            } else {
                portfolioNameList.add(portfolioDefaultName + i);
            }
        }
        if (AccessRightController.getInstance().isHaveAShareAccessRight()) {
            if (outterPanel instanceof PortfolioPanel || outterPanel instanceof MultiPortfolioPanel) {
                portfolioNameList.add(portfolioDefaultName_SH);
            }
        }
        // portfolioNameList = new Vector(outterPanel.getTopPanel().getPortfolioNameList());
        DefaultComboBoxModel model = new DefaultComboBoxModel(portfolioNameList);
        portfolioComboBox.setModel(model);
        if (outterPanel.isActive()) {
            if (outterPanel instanceof PortfolioPanel) {
                PortfolioPanel tempPanel = (PortfolioPanel) outterPanel;
                if (model.getSize() > tempPanel.getTopPanel().getPortfolioCode() - 1) {
                    isUserAction = false;
                    portfolioComboBox.setSelectedIndex(tempPanel.getTopPanel().getPortfolioCode() - 1);
                    isUserAction = true;
                }
            } else if (outterPanel instanceof MultiPortfolioPanel) {
                MultiPortfolioPanel tempPanel = (MultiPortfolioPanel) outterPanel;
                if (model.getSize() > tempPanel.getTopPanel().getPortfolioCode() - 1) {
                    isUserAction = false;
                    portfolioComboBox.setSelectedIndex(tempPanel.getTopPanel().getPortfolioCode() - 1);
                    isUserAction = true;
                }
            } else if (outterPanel instanceof MedPortfolioPanel) {
                MedPortfolioPanel tempPanel = (MedPortfolioPanel) outterPanel;
                if (model.getSize() > tempPanel.getTopPanel().getPortfolioCode() - 1) {
                    isUserAction = false;
                    portfolioComboBox.setSelectedIndex(tempPanel.getTopPanel().getPortfolioCode() - 1);
                    isUserAction = true;
                }
            } else if (outterPanel instanceof MiqPortfolioPanel4DQ) {
                MiqPortfolioPanel4DQ tempPanel = (MiqPortfolioPanel4DQ) outterPanel;
                if (model.getSize() > tempPanel.getTopPanel().getPortfolioCode() - 1) {
                    isUserAction = false;
                    portfolioComboBox.setSelectedIndex(tempPanel.getTopPanel().getPortfolioCode() - 1);
                    isUserAction = true;
                }
            }

        } else { // add by stephen

            if (outterPanel instanceof PortfolioPanel) {
                PortfolioPanel tempPanel = (PortfolioPanel) outterPanel;
                if (model.getSize() > tempPanel.getTopPanel().getPortfolioCode() - 1) {
                    isUserAction = false;
                    portfolioComboBox.setSelectedIndex(tempPanel.getTopPanel().getPortfolioCode() - 1);
                    isUserAction = true;
                }
            } else if (outterPanel instanceof MedPortfolioPanel) {
                MedPortfolioPanel tempPanel = (MedPortfolioPanel) outterPanel;
                if (model.getSize() > tempPanel.getTopPanel().getPortfolioCode() - 1) {
                    isUserAction = false;
                    portfolioComboBox.setSelectedIndex(tempPanel.getTopPanel().getPortfolioCode() - 1);
                    isUserAction = true;
                }
            }
        }
    }

    boolean isUserAction = true;

    Vector<String> portfolioNameList;

    public Vector<String> getPortfolioNameList() {
        return portfolioNameList;
    }

    public void changePortfolio(final int portfolioCode) {
        activePanel.changePortfolio(portfolioCode);
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public ActivePanel getActivePanel() {
        return activePanel;
    }

    public void setActivePanel(ActivePanel activePanel) {
        this.activePanel = activePanel;
    }

    public int getPortfolioCode() {
        return portfolioCode;
    }

    public void setPortfolioCode(int portfolioCode) {
        this.portfolioCode = portfolioCode;
        if ((portfolioCode - 1) < portfolioComboBox.getModel().getSize())
            portfolioComboBox.setSelectedIndex(portfolioCode - 1);
    }

    public InnerPanel getScreen() {
        return outterPanel;
    }

    public void setScreen(InnerPanel screen) {
        this.outterPanel = screen;
    }

    public PortfolioSetPanel getPortfolioSetPanel() {
        return portfolioSetPanel;
    }

    public ColumnSetPanel getColumnSetPanel() {
        return columnSetPanel;
    }

    public PortfolioNameSetPanel getPortfolioNameSetPanel() {
        return portfolioNameSetPanel;
    }

    public void setPortfolioSetPanel(PortfolioSetPanel portfolioSetPanel) {
        this.portfolioSetPanel = portfolioSetPanel;
    }

    public void save() {
        activePanel.save();
    }

    public void updateScreen(PortfolioPanel.UpdateType type) {
        if (outterPanel instanceof PortfolioPanel) {
            ((PortfolioPanel) outterPanel).updateScreen(type);
        } else if (outterPanel instanceof MultiPortfolioPanel) {
            ((MultiPortfolioPanel) outterPanel).updateScreen(type);
        } else if (outterPanel instanceof MedPortfolioPanel) {
            ((MedPortfolioPanel) outterPanel).updateScreen();
        } else if (outterPanel instanceof MiqPortfolioPanel4DQ) {
            ((MiqPortfolioPanel4DQ) outterPanel).updateScreen();
        }
    }

    public void changePorfolioName() {
        setPortfolioCode(getPortfolioCode());
        if (outterPanel instanceof PortfolioPanel) {
            ((PortfolioPanel) outterPanel).setComboBox(getPortfolioCode());
            // ((PortfolioPanel) outterPanel).changePortfolio();
        } else if (outterPanel instanceof MultiPortfolioPanel) {
            ((MultiPortfolioPanel) outterPanel).setComboBox(getPortfolioCode());
        } else if (outterPanel instanceof MedPortfolioPanel) {
            ((MedPortfolioPanel) outterPanel).setComboBox(getPortfolioCode());
            // ((MedPortfolioPanel) outterPanel).changePortfolio();
        } else if (outterPanel instanceof MiqPortfolioPanel4DQ) {
            ((MiqPortfolioPanel4DQ) outterPanel).setComboBox(getPortfolioCode());
        }
    }

    public void changeSaveButtonState(int portfolioCode) {
        bottomPanel.changeSaveButtonState(portfolioCode);
    }
}
