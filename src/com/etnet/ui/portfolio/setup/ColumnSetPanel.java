package com.etnet.ui.portfolio.setup;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.portfoliostruct.Portfolio;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQList;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel.UpdateType;
import com.etnet.ui.portfolio.defaultscreen.bean.ColumnInfo;
import com.etnet.ui.portfolio.defaultscreen.bean.PortfolioDataAccess;
import com.etnet.ui.translog.Util;

public class ColumnSetPanel extends ActivePanel {
    SetupPanel setupPanel;

    public ColumnSetPanel() {
        setText();
        setColor();
        setFont();
        createGUI();
    }

    IQScrollPane scrollPane1 = new IQScrollPane();
    IQScrollPane scrollPane2 = new IQScrollPane();
    IQButton addButton = new IQButton();
    IQButton removeButton = new IQButton();
    IQButton upButton = new IQButton();
    IQButton downButton = new IQButton();
    IQList rightList = new IQList();
    IQList leftList = new IQList();
    IQButton resetButton = new IQButton();
    double autoResizeRatio=IQController.monitorRatio;
    ImageIcon upImage1= new ImageIcon();
    ImageIcon downImage1 = new ImageIcon();

    Color bgColor;

    // URL upImageURL = this.getClass().getClassLoader().getResource("resource/images/portfolio_up.gif");
    // URL downImageURL = this.getClass().getClassLoader().getResource("resource/images/portfolio_down.gif");
    // ImageIcon upImage = new ImageIcon(upImageURL);
    // ImageIcon downImage = new ImageIcon(downImageURL);
    ImageIcon upImage = ResManager.getIcon(StaticConst.ICON_PORTFOLIO_UP);
    ImageIcon downImage = ResManager.getIcon(StaticConst.ICON_PORTFOLIO_DOWN);

    public void createGUI() {
        double height = 328;
        double width = 681;
        double[][] size = {
                { 7 / width, 149 / width, 51 / width, 25 / width, 91 / width, 25 / width, 189 / width, 26 / width,
                        69 / width, 49 / width },
                { 53 / height, 35 / height, 70 / height, 30 / height, 92 / height, 9 / height, 30 / height, 9 / height } };
        this.setLayout(new UnResizableTableLayout(size));
        this.add(scrollPane1, "1,0,2,4");
        this.add(scrollPane2, "6,0,6,4");
        this.add(addButton, "4,1");
        this.add(removeButton, "4,3");
        this.add(upButton, "8,1");
        this.add(downButton, "8,3");
        this.add(resetButton, "1,6");

        scrollPane1.getViewport().add(leftList);
        scrollPane2.getViewport().add(rightList);
        
        double autoResizeRatio = IQController.embedIQRatio;
        upImage1.setImage(upImage.getImage()
                .getScaledInstance(Math.max((int) (upImage.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (upImage.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        downImage1.setImage(downImage.getImage()
                .getScaledInstance(Math.max((int) (downImage.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (downImage.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));

        upButton.setIcon(upImage1);
        downButton.setIcon(downImage1);
        addButton.setMargin(new Insets(0, 0, 0, 0));
        removeButton.setMargin(new Insets(0, 0, 0, 0));
        resetButton.setMargin(new Insets(0, 0, 0, 0));

        addButton.setHorizontalAlignment(SwingConstants.CENTER);
        removeButton.setHorizontalAlignment(SwingConstants.CENTER);
        upButton.setHorizontalAlignment(SwingConstants.CENTER);
        downButton.setHorizontalAlignment(SwingConstants.CENTER);
        resetButton.setHorizontalAlignment(SwingConstants.CENTER);

        rightList.setModel(rightListModel);
        leftList.setModel(leftListModel);

        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!leftList.isSelectionEmpty()) {
                    Object[] selectList = leftList.getSelectedValues();
                    for (int i = 0; i < selectList.length; i++) {
                        leftListModel.removeElement(selectList[i]);
                        rightListModel.addElement(selectList[i]);
                    }
                }
            }
        });
        removeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!rightList.isSelectionEmpty()) {
                    Object[] selectList = rightList.getSelectedValues();
                    for (int i = 0; i < selectList.length; i++) {
                        rightListModel.removeElement(selectList[i]);
                        leftListModel.addElement(selectList[i]);
                    }
                }
            }
        });
        upButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                moveSelectedElement(true);
            }
        });
        downButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                moveSelectedElement(false);
            }
        });
        rightList.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == 38) {
                    moveSelectedElement(true);
                    e.setKeyCode(48);
                } else if (e.getKeyCode() == 40) {
                    moveSelectedElement(false);
                    e.setKeyCode(48);
                }
            }
        });
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                initColumnSet(null);
            }
        });
    }

    public void moveSelectedElement(boolean upOrDown) {
        if (upOrDown) {
            if (!rightList.isSelectionEmpty()) {
                int selectIndex = rightList.getSelectedIndex();
                if (selectIndex > 0) {
                    Object objA = rightListModel.get(selectIndex - 1);
                    Object objB = rightListModel.get(selectIndex);
                    rightListModel.setElementAt(objB, selectIndex - 1);
                    rightListModel.setElementAt(objA, selectIndex);
                    rightList.setSelectedValue(objB, true);
                }
            }
        } else {
            if (!rightList.isSelectionEmpty()) {
                int selectIndex = rightList.getSelectedIndex();
                if (selectIndex < rightListModel.size() - 1) {
                    Object objA = rightListModel.get(selectIndex + 1);
                    Object objB = rightListModel.get(selectIndex);
                    rightListModel.setElementAt(objA, selectIndex);
                    rightListModel.setElementAt(objB, selectIndex + 1);
                    rightList.setSelectedValue(objB, true);
                }
            }
        }
    }

    public static void main(String[] args) {
        Util.testPanel(new ColumnSetPanel(), 681, 328);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                changePortfolio(setupPanel.getPortfolioCode());
            }
        }
    }

    public void cancel() {
        ;
    }

    public void reset() {
        ;
    }

    String keepOneColumnStr;
    String storeSucStr;
    String storeFailStr;

    public void save() {
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < rightListModel.size(); i++) {
            ColumnInfo info = (ColumnInfo) rightListModel.get(i);
            list.add(info.getCode().toString());
        }
        if (list.size() == 0) {
            Util.showMessageDialog(this, keepOneColumnStr);
            return;
        }
        // System.out.println("column list:" + list);
        boolean flag = false;
        if (Parameters.isBOC) {
            flag = setupPanel.getScreen().getCommandController().changeFieldsBOC(setupPanel.getPortfolioCode(), list);
        } else {
            flag = setupPanel.getScreen().getCommandController().changeFields(setupPanel.getPortfolioCode(), list);
        }
        if (flag) {
            Util.showMessageDialog(this, storeSucStr);
            setupPanel.updateScreen(UpdateType.COLUMN);
            // add by stephen
            changePortfolio(setupPanel.getPortfolioCode());
        } else {
            Util.showMessageDialog(this, storeFailStr);
        }
    }

    List<Integer> columnList;
    DefaultListModel leftListModel = new DefaultListModel();
    DefaultListModel rightListModel = new DefaultListModel();

    // backup rightlistmodel
    DefaultListModel rightListModel_backup = new DefaultListModel();

    public void changePortfolio(int portfolioCode) {
        Map<Integer, Portfolio> map;
        if (Parameters.isBOC) {
            map = setupPanel.getScreen().getCommandController().getPortForliosBOC(portfolioCode);
        } else {
            map = setupPanel.getScreen().getCommandController().getPortForlios(portfolioCode);
        }
        if (map != null) {
            Portfolio tempPort = map.get(portfolioCode);
            initColumnSet(tempPort);
        }
    }

    public void initColumnSet(Portfolio tempPort) {
        rightListModel.removeAllElements();
        rightListModel_backup.removeAllElements();
        leftListModel.removeAllElements();

        List<Integer> tempColumnList = new ArrayList<Integer>();
        if (tempPort != null) {
            List<String> fieldsList = tempPort.getPortFields();
            // System.out.println("fieldsList: " + fieldsList);
            for (int i = 0; i < fieldsList.size(); i++) {
                String columnField = fieldsList.get(i);
                if (columnField != null && !columnField.trim().equals(""))
                    tempColumnList.add(Integer.parseInt(columnField));
            }
        }
        if (tempColumnList != null && tempColumnList.size() != 0) {
            this.columnList = tempColumnList;
        } else {
            this.columnList = new ArrayList(PortfolioDataAccess.getDefaultColumnList());
        }
        Map<Integer, ColumnInfo> columnMap = PortfolioDataAccess.getColumnMap();
        for (int i = 0; i < this.columnList.size(); i++) {
            ColumnInfo columnInfo = columnMap.get(columnList.get(i));
            rightListModel.addElement(columnInfo);
            rightListModel_backup.addElement(columnInfo);
        }
        if (setupPanel.getPortfolioCode() == Util.getPortfolioAShareCode()) {
            for (int i = 2; i <= 26; i++) {
                if (!columnList.contains(i)) {
                    ColumnInfo columnInfo = columnMap.get(i);
                    leftListModel.addElement(columnInfo);
                }
            }
        } else {
            for (int i = 2; i <= 24; i++) {
                if (!columnList.contains(i)) {
                    ColumnInfo columnInfo = columnMap.get(i);
                    leftListModel.addElement(columnInfo);
                }
            }
        }
    }

    public void setText() {
        addButton.setText(ResManager.getText("PortfolioScreen.setup.columnAdd"));
        removeButton.setText(ResManager.getText("PortfolioScreen.setup.columnRemove"));
        resetButton.setText(ResManager.getText("PortfolioScreen.setup.columnReset"));

        keepOneColumnStr = ResManager.getText("PortfolioScreen.setup.validate");
        storeSucStr = ResManager.getText("PortfolioScreen.setup.storeSuc");
        storeFailStr = ResManager.getText("PortfolioScreen.setup.storeFail");
    }

    public void setColor() {
        bgColor = new Color(234, 234, 234);
        // bgColor = ResManager.getColor("ColumnSetPanelBgColor");
        scrollPane1.setBackground(bgColor);
        scrollPane2.setBackground(bgColor);
        this.setBackground(bgColor);
    }

    public void setFont() {
        Font buttonFont = ResManager.getFont("PortfolioScreen.setup.commonFont",autoResizeRatio);
        addButton.setFont(buttonFont);
        removeButton.setFont(buttonFont);
        upButton.setFont(buttonFont);
        downButton.setFont(buttonFont);
        resetButton.setFont(buttonFont);
        rightList.setFont(buttonFont);
        leftList.setFont(buttonFont);
    }

    public SetupPanel getSetupPanel() {
        return setupPanel;
    }

    public void setParentPanel(SetupPanel setupPanel) {
        this.setupPanel = setupPanel;
    }

    // add by stephen
    public DefaultListModel getRightListModel() {
        return rightListModel;
    }

    public DefaultListModel getRightListModel_backup() {
        return rightListModel_backup;
    }

}
