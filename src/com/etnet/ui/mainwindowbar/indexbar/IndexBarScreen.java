package com.etnet.ui.mainwindowbar.indexbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.client.IQClient;
import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.ImageLabel;
import com.etnet.ui.componets.RollComponent;
import com.etnet.ui.componets.SteppedComboBox;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.mainwindowbar.indexbar.Componet.DefaultScreen;
import com.etnet.ui.mainwindowbar.indexbar.bean.IndexBarDataAccess;
import com.etnet.ui.mainwindowbar.indexbar.bean.IndexInfo;
import com.etnet.ui.mainwindowbar.indexbar.childPanel.FutureIndexPanel;
import com.etnet.ui.mainwindowbar.indexbar.childPanel.GlobalIndexPanel;
import com.etnet.ui.mainwindowbar.indexbar.childPanel.MarketTurnoverPanel;
import com.etnet.ui.mainwindowbar.indexbar.childPanel.UpDownBarPanel;
import com.etnet.ui.translog.Util;

public class IndexBarScreen extends Screen {
    IndexBarDataAccess dataAccess = new IndexBarDataAccess();
    int localIndexPosition = 0;
    int localAndFutureIndexPosition = 0;
    int futureIndexPosition = 0;
    private int AHFTStatus = 0;
    boolean initTesting = false;

    Vector<IndexBaseInfo> indexBaseListForCookie = new Vector<IndexBaseInfo>();

    // Screen AHFTStatusProvider = AHFTStatusScreenProvider();
    AHFTStatusScreen AHFTStatusProvider = new AHFTStatusScreen() {
        public void AHFTStatusChanged(int AHFTStatus) {
            // IQClient.setAHFTStatus(AHFTStatus);

            IndexBarScreen.this.AHFTStatus = AHFTStatus;
            if (getFutureRight()) {
                futurePanelChange();
            }
            localAndFutureIndexPanelChange();
            localIndexPanelChange();

        }
    };

    private String getCodeFromName(String name) {
        if ((name == null) || (indexBaseListForCookie == null) || (indexBaseListForCookie.size() <= 0)) {
            return null;
        } else {
            for (int i = 0; i < indexBaseListForCookie.size(); i++) {
                if (ResManager.getLanguage() == ResManager.TC) {
                    if (indexBaseListForCookie.get(i).getFullTcName().equals(name)) {
                        return indexBaseListForCookie.get(i).getCode();
                    }
                } else if (ResManager.getLanguage() == ResManager.SC) {

                    if (indexBaseListForCookie.get(i).getFullScName().equals(name)) {
                        return indexBaseListForCookie.get(i).getCode();
                    }
                } else {
                    if (indexBaseListForCookie.get(i).getFullEnName().equals(name)) {
                        return indexBaseListForCookie.get(i).getCode();
                    }
                }
            }
            return null;
        }
    }

    private String getNameFromCode(String code) {
        if ((code == null) || (indexBaseListForCookie == null) || (indexBaseListForCookie.size() <= 0)) {
            return null;
        } else {
            for (int i = 0; i < indexBaseListForCookie.size(); i++) {
                if (indexBaseListForCookie.get(i).getCode().equals(code)) {
                    if (ResManager.getLanguage() == ResManager.TC) {
                        return indexBaseListForCookie.get(i).getFullTcName();
                    } else if (ResManager.getLanguage() == ResManager.SC) {
                        return indexBaseListForCookie.get(i).getFullScName();
                    } else {
                        return indexBaseListForCookie.get(i).getFullEnName();
                    }
                }
            }
            return null;
        }

    }

    // public void checkIndexList() {
    // String lang = "";
    // if(ResManager.getLanguage()==ResManager.SC){
    // lang = "SC";
    // }else if(ResManager.getLanguage()==ResManager.TC){
    // lang = "SC";
    // }else if(ResManager.getLanguage()==ResManager.ENG){
    // lang = "ENG";
    // }

    // printList(futureUnderlyingCodeList, "futureUnderlyingCodeList");
    // printList(fhsiIndexCodeList, "fhsiIndexCodeList");
    // printList(fhsiIndexNameList, "fhsiIndexNameList");
    // printList(localAndFutureIndexCodeList, "localAndFutureIndexCodeList");
    // printList(localAndFutureIndexNameList, "localAndFutureIndexNameList");
    // printList(localIndexCodeList, "localIndexCodeList");
    // printList(localIndexNameList, "localIndexNameList");

    // }

    public void printList(List list, String listName) {
        if ((list == null) || (list.size() == 0)) {
            System.out.println(listName + " is null or empty!");
        }
        for (int i = 0; i < list.size(); i++) {
            System.out.println(listName + ".get(" + i + "): " + "'" + list.get(i) + "'");
        }
    }

    public void futurePanelChange() {
        if (!dataInitDone) {
            return;
        }

        if (futureIndexPosition < 0) {
            futureIndexPosition = 0;
        }
        String tempString = fhsiIndexCodeList.get(futureIndexPosition);
        // System.err.println("idxbarscr, tempString=" + tempString);
        if (tempString.contains("|")) {
            try {
                futureIndexPanel.clear();
                dataAccess.setFutureUnderlyingCode(futureUnderlyingCodeList.get(futureIndexPosition));
                String temp1 = tempString.substring(0, tempString.indexOf("|"));
                String temp2 = tempString.substring(tempString.indexOf("|") + 1);

                if (AHFTStatus % 2 != 1) {
                    dataAccess.setFutureIndexCode(temp1);
                } else {
                    dataAccess.setFutureIndexCode(temp2);
                }
                // System.err.println("indexbarscr, fhsiIndexNameList.get(futureIndexPosition)="
                // + fhsiIndexNameList.get(futureIndexPosition));
                String[] code = fhsiIndexNameList.get(futureIndexPosition)
                        .split(ResManager.getText("IndexBarScreen.AHFT.regex"));
                String delStr = ResManager.getText("IndexBarScreen.AHFT.DelString");
                futureIndexPanel.getFutureIndexNameLabel().setText(code[AHFTStatus % 2].replace(delStr, ""));
                // System.err.println("indexbarscr, code[AHFTStatus]=" + code[AHFTStatus]);
            } catch (Exception e) {
                // System.err.println("e: " + e.getMessage());
                e.printStackTrace();
                System.err.println("Error! IndexBarScreen - futurePanelChange()");
            }
        } else {
            futureIndexPanel.clear();
            dataAccess.setFutureUnderlyingCode(futureUnderlyingCodeList.get(futureIndexPosition));
            dataAccess.setFutureIndexCode(fhsiIndexCodeList.get(futureIndexPosition));
            futureIndexPanel.getFutureIndexNameLabel().setText(fhsiIndexNameList.get(futureIndexPosition));
        }

        CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_FUTURECODE, getCodeFromName(fhsiIndexNameList
                .get(futureIndexPosition)));
    }

    public void localAndFutureIndexPanelChange() {
        if (!dataInitDone) {
            return;
        }

        if (localIndexPosition == -1) {
            return;
        }
        String tempString = localAndFutureIndexCodeList.get(localIndexPosition);
        // System.err.println("localAndFutureIndexCodeList(localIndexPosition)=" + tempString);
        if (tempString.contains("|")) {
            try {
                clearLocalOrFutureIndex();
                String temp1 = tempString.substring(0, tempString.indexOf("|"));
                String temp2 = tempString.substring(tempString.indexOf("|") + 1);
                if (AHFTStatus % 2 != 1) {
                    dataAccess.setLocalOrFutureIndexCode(temp1);
                } else {
                    dataAccess.setLocalOrFutureIndexCode(temp2);
                }
                String[] code = localAndFutureIndexNameList.get(localIndexPosition)
                        .split(ResManager.getText("IndexBarScreen.AHFT.regex"));

                String delStr = ResManager.getText("IndexBarScreen.AHFT.DelString");
                localAndFutureIndexNameLabel.setText(code[AHFTStatus % 2].replace(delStr, ""));

            } catch (Exception e) {
                System.err.println("Error! IndexBarScreen - localAndFutureIndexPanelChange()");
            }
        } else {
            clearLocalOrFutureIndex();
            dataAccess.setLocalOrFutureIndexCode(localAndFutureIndexCodeList.get(localIndexPosition));
            localAndFutureIndexNameLabel.setText(localAndFutureIndexNameList.get(localIndexPosition));
        }
        CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE02, getCodeFromName(localAndFutureIndexNameList
                .get(localIndexPosition)));

    }

    public void localIndexPanelChange() {
        if (!dataInitDone) {
            return;
        }

        if (localAndFutureIndexPosition == -1) {
            return;
        }

        String tempString = localAndFutureIndexCodeList.get(localAndFutureIndexPosition);
        // System.err.println("localAndFutureIndexCodeList(localAndFutureIndexPosition)=" + tempString);
        if (tempString.contains("|")) {
            try {
                clearLocalIndex();
                // clearLocalOrFutureIndex();
                String temp1 = tempString.substring(0, tempString.indexOf("|"));
                String temp2 = tempString.substring(tempString.indexOf("|") + 1);
                if (AHFTStatus % 2 != 1) {
                    dataAccess.setLocalIndexCode(temp1);
                    // dataAccess.setLocalOrFutureIndexCode(temp1);
                } else {
                    dataAccess.setLocalIndexCode(temp2);
                    // dataAccess.setLocalOrFutureIndexCode(temp2);
                }
                // String[] code =
                // localIndexNameList.get(localAndFutureIndexPosition).split(ResManager.getText("IndexBarScreen.AHFT.regex"));
                String[] code = localAndFutureIndexNameList.get(localAndFutureIndexPosition)
                        .split(ResManager.getText("IndexBarScreen.AHFT.regex"));

                // System.err.println("localAndFutureIndexNameList(localAndFutureIndexPosition)="
                // + localAndFutureIndexNameList.get(localAndFutureIndexPosition));
                String delStr = ResManager.getText("IndexBarScreen.AHFT.DelString");
                localIndexNameLabel.setText(code[AHFTStatus % 2].replace(delStr, ""));
                // localAndFutureIndexNameLabel.setText(code[AHFTStatus % 2]);

                // System.err.println("code[AHFTStatus % 2]=" + code[AHFTStatus % 2]);

            } catch (Exception e) {
                System.err.println("Error! IndexBarScreen - localAndFutureIndexPanelChange()");
            }
        } else {
            clearLocalIndex();
            dataAccess.setLocalIndexCode(localIndexCodeList.get(localAndFutureIndexPosition));
            localIndexNameLabel.setText(localIndexNameList.get(localAndFutureIndexPosition));
            // clearLocalOrFutureIndex();
            // dataAccess.setLocalOrFutureIndexCode(localAndFutureIndexCodeList.get(localAndFutureIndexPosition));
            // localAndFutureIndexNameLabel.setText(localAndFutureIndexNameList.get(localAndFutureIndexPosition));
        }
        CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE01, getCodeFromName(localAndFutureIndexNameList
                .get(localAndFutureIndexPosition)));
    }

    // End Edited

    public IndexBarScreen() {
        createGUI();
        setColor();
        setFont();
        setText();
    }

    JPanel hsiPanel = new JPanel();
    JPanel localIndexPanel = new JPanel();
    RotatePanel upDownBarPanelRotatePanel = new RotatePanel();
    UpDownBarPanel upDownBarPanel = new UpDownBarPanel();
    MarketTurnoverPanel warrentMTPanel = new MarketTurnoverPanel();
    MarketTurnoverPanel cbbcMTPanel = new MarketTurnoverPanel();
    MarketTurnoverPanel shortSellMTPanel = new MarketTurnoverPanel();
    JPanel view2_0_1_panel1 = new JPanel();
    JPanel view2_0_1_panel2 = new JPanel();

    FutureIndexPanel futureIndexPanel = new FutureIndexPanel();
    JPanel localAndFutureIndexPanel = new JPanel();
    RotatePanel rollPanel = new RotatePanel();
    JPanel globalIndexPanel = new JPanel();
    ImageLabel rotateImgLabel = new ImageLabel();
    // URL rotateImageURL = this.getClass().getClassLoader().getResource("resource/images/rotate.gif");
    // URL rotateDimmedImageURL = this.getClass().getClassLoader().getResource("resource/images/rotate_dimmed.gif");
    // ImageIcon rotateImage = new ImageIcon(rotateImageURL);
    // ImageIcon rotateDimmedImage = new ImageIcon(rotateDimmedImageURL);
    ImageIcon rotateImage = ResManager.getIcon(StaticConst.ICON_ROTATE_ON);
    ImageIcon rotateDimmedImage = ResManager.getIcon(StaticConst.ICON_ROTATE_OFF);
    List<RollComponent> globalIndexPanelList;

    JSeparator separator = new JSeparator(JSeparator.VERTICAL);
    JSeparator separator1 = new JSeparator(JSeparator.VERTICAL);
    JSeparator separator2 = new JSeparator(JSeparator.VERTICAL);
    JSeparator separator3 = new JSeparator(JSeparator.VERTICAL);
    JSeparator separator4 = new JSeparator(JSeparator.HORIZONTAL);

    private IQLabel hsiTextLabel = new IQLabel();
    private NominalLabel hsiNominalLabel = new NominalLabel();
    private ChangeLabel hsiChangeLabel = new ChangeLabel();
    private IQLabel aoiTurnoverTextLabel = new IQLabel();
    private IQLabel aoiTurnoverLabel = new IQLabel();
    private IQLabel aoiTurnoverUnit = new IQLabel();
    private JPanel aoiTurnoverPanel = new JPanel();

    private IQLabel localIndexNameLabel = new IQLabel();
    private NominalLabel localIndexNominalLabel = new NominalLabel();
    private ChangeLabel4Index localIndexChangeLabel = new ChangeLabel4Index();
    private SteppedComboBox localIndexComboBox = new SteppedComboBox();

    // private IQLabel futureIndexNameLabel = new IQLabel();
    // private IQLabel futureIndexNominalLabel = new IQLabel();
    // private ChangeLabel futureIndexChangeLabel = new ChangeLabel();
    // private IQLabel premTextLabel = new IQLabel();
    // private IQLabel premLabel = new IQLabel();
    // private IQLabel futureIndexQuantityTextLabel = new IQLabel();
    // private IQLabel futureIndexQuantityLabel = new IQLabel();
    // private IQLabel quantityLabel = new IQLabel();
    // private SteppedComboBox futureIndexComboBox = new SteppedComboBox();

    private IQLabel localAndFutureIndexNameLabel = new IQLabel();
    private NominalLabel localAndFutureIndexNominalLabel = new NominalLabel();
    private ChangeLabel4Index localAndFutureIndexChangeLabel = new ChangeLabel4Index();
    private SteppedComboBox localAndFutureIndexComboBox = new SteppedComboBox();

    private double view2_0_1Width = 0.0;

    public void createGUI() {
        double width = 990;
        double height = 43;

        double hsiPanelWidth = 169;
        double futureIndexPanelWidth = 231; // 245
        double aoiTurnoverPanelWidth = 75;// 80
        double middlePanelWidth = 293; // 243
        double rightPanelWidth = 221;// 222

        view2_0_1Width = futureIndexPanelWidth;
        // leftPanelWidth + middlePanelWidth = 758
        // double[][] size = { { 452 / width, 1, 307 / width, 1, TableLayout.FILL }, { 21 / height, 1, TableLayout.FILL
        // } };
        // double[][] size = { { 412 / width, 1, 327 / width, 1, TableLayout.FILL }, { 21 / height, 1, TableLayout.FILL
        // } };
        // this.setLayout(new TableLayout(size));
        // double[][] size = { { 422 / width, 1, 317 / width, 1, TableLayout.FILL }, { 21 / height, 1, TableLayout.FILL
        // } };
        // double[][] size = { { hsiPanelWidth / width, 1, middlePanelWidth / width, 1, TableLayout.FILL },
        // { 21 / height, 1, TableLayout.FILL } };

        double[][] size = {
                { hsiPanelWidth / width, 1, futureIndexPanelWidth / width, 1, aoiTurnoverPanelWidth / width, 1,
                        middlePanelWidth / width, 1, TableLayout.FILL }, { 21 / height, 1, TableLayout.FILL } };

        this.setLayout(new TableLayout(size));

        this.add(hsiPanel, "0,0,0,2");
        this.add(separator, "1,0,1,2");
        this.add(futureIndexPanel, "2,0,2,2");
        this.add(separator1, "3,0,3,2");
        this.add(aoiTurnoverPanel, "4,0,4,2");
        this.add(separator2, "5,0,5,2");

        this.add(localIndexPanel, "6,0");
        this.add(localAndFutureIndexPanel, "6,2");
        this.add(separator3, "7,0,7,2");

        this.add(upDownBarPanelRotatePanel, "8,0");
        this.add(globalIndexPanel, "8,2");
        // this.add(futureIndexPanel, "0,2"); // with Future T+1 or Future T
        // this.add(localAndFutureIndexPanel, "2,2");

        this.add(separator4, "6,1,8,1");

        rollPanel.setOpaque(false);
        rollPanel.setSleepTime(5000);
        upDownBarPanelRotatePanel.setOpaque(true);
        upDownBarPanelRotatePanel.setSleepTime(10000);
        if (Parameters.isTestIndex) {
            rollPanel.setSleepTime(1000);
            upDownBarPanelRotatePanel.setSleepTime(1000);
        }

        localIndexComboBox.setPopupWidth(217, 2);
        localAndFutureIndexComboBox.setPopupWidth(217, 2);

        // to handle hsiPanel

        {
            // double panelWidth = 452;
            // double panelWidth = 412; //-40
            // double panelWidth = 422; //-30
            double panelWidth = hsiPanelWidth; // -25
            // double[][] panelSize = {
            // { 60 / panelWidth, 80 / panelWidth, 3 / panelWidth, 120 / panelWidth, 2 / panelWidth,
            // 85 / panelWidth, TableLayout.FILL, 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 60 / panelWidth, 80 / panelWidth, 3 / panelWidth, 120 / panelWidth, 2 / panelWidth,
            // 45 / panelWidth, TableLayout.FILL, 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 42 / panelWidth, 80 / panelWidth, 3 / panelWidth, 125 / panelWidth, 2 / panelWidth,
            // 54 / panelWidth, TableLayout.FILL, 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 60 / panelWidth, 80 / panelWidth, 3 / panelWidth, 125 / panelWidth, 2 / panelWidth,
            // 46 / panelWidth, TableLayout.FILL, 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 60 / panelWidth, 80 / panelWidth, 3 / panelWidth, 120 / panelWidth, 2 / panelWidth,
            // 52 / panelWidth, TableLayout.FILL, 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 66 / panelWidth, 80 / panelWidth, 3 / panelWidth, 120 / panelWidth, 2 / panelWidth,
            // 52 / panelWidth, TableLayout.FILL, 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 60 / panelWidth, 82 / panelWidth, 2 / panelWidth, 122 / panelWidth, 5 / panelWidth,
            // 52 / panelWidth, TableLayout.FILL, 20 / panelWidth }, { TableLayout.FILL } };
            double[][] panelSize = {
                    { 4 / panelWidth, 48 / panelWidth, TableLayout.FILL, 4 / panelWidth, 4 / panelWidth },
                    { 0.55, 0.4, 0.05 } };

            // if (!getFutureRight()) {
            // panelSize = new double[][] {
            // // { 78 / panelWidth, 80 / panelWidth, 10 / panelWidth, 120 / panelWidth, 4 / panelWidth,
            // // 70 / panelWidth, TableLayout.FILL, 22 / panelWidth }, { TableLayout.FILL } };
            // { 55 / panelWidth, 81 / panelWidth, 2 / panelWidth, 127 / panelWidth, 5 / panelWidth,
            // 52 / panelWidth, TableLayout.FILL, 20 / panelWidth }, { TableLayout.FILL } };
            //
            // hsiNominalLabel.setNominalHorizontalAlignment(SwingConstants.RIGHT);
            // }
            hsiPanel.removeAll();
            hsiPanel.setLayout(new TableLayout(panelSize));
            hsiPanel.add(hsiTextLabel, "0,0,1,0");
            hsiPanel.add(hsiNominalLabel, "2,0");

            hsiPanel.add(hsiChangeLabel, "0,1,3,1");
            // hsiPanel.add(aoiTurnoverTextLabel, "5,0");
            // hsiPanel.add(aoiTurnoverLabel, "6,0");
            // hsiPanel.add(this.aoiTurnoverPanel, "6,0"); // Modified for Yi Unit

            hsiTextLabel.setPreString(" ");
            if (Parameters.isNewColorStyle) {
                hsiNominalLabel.setAppliedNewColorStyle(true);
                hsiChangeLabel.setAppliedNewColorStyle(true);
            }

            hsiTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            hsiNominalLabel.setNominalHorizontalAlignment(SwingConstants.RIGHT);
            hsiChangeLabel.setChangeLabelHorizontalAlignment(SwingConstants.RIGHT);
            aoiTurnoverTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            aoiTurnoverLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            aoiTurnoverUnit.setHorizontalAlignment(SwingConstants.LEFT);

            hsiChangeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            // Layout for aoiTurnover separately
            double[][] laylout4AoiTurnover = {
                    { 4 / aoiTurnoverPanelWidth, TableLayout.FILL, 15 / aoiTurnoverPanelWidth,
                            2 / aoiTurnoverPanelWidth }, { 0.55, 0.4, 0.05 } };
            aoiTurnoverPanel.setLayout(new TableLayout(laylout4AoiTurnover));
            aoiTurnoverPanel.add(this.aoiTurnoverTextLabel, "1,0,2,0");
            aoiTurnoverPanel.add(this.aoiTurnoverLabel, "0,1,1,1");
            aoiTurnoverPanel.add(this.aoiTurnoverUnit, "2,1");
            aoiTurnoverLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            // this.aoiTurnoverUnit.setHorizontalAlignment(SwingConstants.RIGHT);
        }
        {
            // double panelWidth = 307;
            // double panelWidth = 327;
            // double panelWidth = 317;
            double panelWidth = middlePanelWidth;
            // 312;
            // double[][] panelSize = {
            // { 75 / panelWidth, 80 / panelWidth, 10 / panelWidth, 120 / panelWidth, 2 / panelWidth,
            // 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 95 / panelWidth, 80 / panelWidth, 10 / panelWidth, 120 / panelWidth, 2 / panelWidth,
            // 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 85 / panelWidth, 75 / panelWidth, 10 / panelWidth, 120 / panelWidth, 2 / panelWidth,
            // 20 / panelWidth }, { TableLayout.FILL } };

            // double[][] panelSize = {
            // { 85 / panelWidth, 89 / panelWidth, 3 / panelWidth, 112 / panelWidth, 2 / panelWidth,
            // 20 / panelWidth }, { TableLayout.FILL } };

            double[][] panelSize = {

            // { 70 / panelWidth, 87 / panelWidth, 6 / panelWidth, 60 / panelWidth, 2 / panelWidth, 20 /
                    // panelWidth },
                    // { TableLayout.FILL } };

                    // { 65/panelWidth,80/panelWidth, 6 / panelWidth, 65 / panelWidth, 2 / panelWidth, 20 / panelWidth
                    // },
                    // { TableLayout.FILL } };
                    { 3 / panelWidth, 48 / panelWidth, TableLayout.FILL, 3 / panelWidth, 133 / panelWidth,
                            16 / panelWidth, 1 }, { TableLayout.FILL } };
            // { 54 / panelWidth, TableLayout.FILL, 3 / panelWidth, 119 / panelWidth, 16 / panelWidth, 1 },
            // { TableLayout.FILL } };// TableLayout.FILL= 85

            localIndexPanel.setLayout(new TableLayout(panelSize));
            localIndexPanel.add(localIndexNameLabel, "1,0");
            localIndexPanel.add(localIndexNominalLabel, "2,0");
            localIndexPanel.add(localIndexChangeLabel, "4,0");
            // localIndexPanel.add(localIndexComboBox, "5,0");
            localIndexPanel.add(localIndexComboBox, "5, 0, C, C");

            // localIndexNameLabel.setPreString(" ");
            localIndexNameLabel.setHorizontalAlignment(SwingConstants.LEFT);
            localIndexChangeLabel.setHorizontalAlignment(SwingConstants.CENTER);
            localIndexNominalLabel.setNominalHorizontalAlignment(SwingConstants.LEFT);

            if (Parameters.isNewColorStyle) {
                localIndexNominalLabel.setAppliedNewColorStyle(true);
                localIndexChangeLabel.setAppliedNewColorStyle(true);
            }

        }
        {
            warrentMTPanel.setMarketTurnoverType(MarketTurnoverPanel.WARRENTTYPE);
            cbbcMTPanel.setMarketTurnoverType(MarketTurnoverPanel.CBBCTYPE);
            shortSellMTPanel.setMarketTurnoverType(MarketTurnoverPanel.SHORTSELL);

            List<RollComponent> upDownPanelList = new ArrayList();
            upDownPanelList.add(upDownBarPanel);
            upDownPanelList.add(warrentMTPanel);
            upDownPanelList.add(cbbcMTPanel);
            upDownPanelList.add(shortSellMTPanel);

            upDownBarPanelRotatePanel.setPanelList(upDownPanelList);
        }

        {
            // double panelWidth = 307;
            // double panelWidth = 327;
            // double panelWidth = 317;
            double panelWidth = middlePanelWidth;
            // double[][] panelSize = {
            // { 75 / panelWidth, 80 / panelWidth, 10 / panelWidth, 120 / panelWidth, 2 / panelWidth,
            // 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 95 / panelWidth, 80 / panelWidth, 10 / panelWidth, 120 / panelWidth, 2 / panelWidth,
            // 20 / panelWidth }, { TableLayout.FILL } };
            // double[][] panelSize = {
            // { 87 / panelWidth, 76 / panelWidth, 10 / panelWidth, 122 / panelWidth, 2 / panelWidth,
            // 20 / panelWidth }, { TableLayout.FILL } };
            double[][] panelSize = {

            // { 75 / panelWidth, 87 / panelWidth, 6 / panelWidth, 61 / panelWidth, 2 / panelWidth, 20 /
                    // panelWidth },
                    // { TableLayout.FILL } };

                    // { 63 / panelWidth, TableLayout.FILL, 3 / panelWidth, 75 / panelWidth, 16 / panelWidth, 1 },
                    // { TableLayout.FILL } };
                    { 3 / panelWidth, 48 / panelWidth, TableLayout.FILL, 3 / panelWidth, 133 / panelWidth,
                            16 / panelWidth, 1 }, { TableLayout.FILL } };

            localAndFutureIndexPanel.setLayout(new TableLayout(panelSize));
            localAndFutureIndexPanel.add(localAndFutureIndexNameLabel, "1,0");
            localAndFutureIndexPanel.add(localAndFutureIndexNominalLabel, "2,0");
            localAndFutureIndexPanel.add(localAndFutureIndexChangeLabel, "4,0");
            // localAndFutureIndexPanel.add(localAndFutureIndexComboBox, "5,0");
            localAndFutureIndexPanel.add(localAndFutureIndexComboBox, "5, 0, C, C");

            // localAndFutureIndexNameLabel.setPreString(" ");
            localAndFutureIndexNameLabel.setHorizontalAlignment(SwingConstants.LEFT);
            localAndFutureIndexChangeLabel.setHorizontalAlignment(SwingConstants.CENTER);
            localAndFutureIndexNominalLabel.setNominalHorizontalAlignment(SwingConstants.LEFT);

            if (Parameters.isNewColorStyle) {
                localAndFutureIndexNominalLabel.setAppliedNewColorStyle(true);
                localAndFutureIndexChangeLabel.setAppliedNewColorStyle(true);
            }

        }
        {
            double panelWidth = 229;
            double[][] panelSize = { { 210 / panelWidth, 19 / panelWidth }, { TableLayout.FILL } };
            globalIndexPanel.setLayout(new TableLayout(panelSize));
            globalIndexPanel.add(rollPanel, "0,0");
            globalIndexPanel.add(rotateImgLabel, "1,0");
            rotateImgLabel.setImage(rotateImage);
        }

        localIndexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    localAndFutureIndexPosition = localIndexComboBox.getSelectedIndex();
                    localIndexPanelChange();

                }
            }
        });

        futureIndexPanel.getFutureIndexComboBox().addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    futureIndexPosition = futureIndexPanel.getFutureIndexComboBox().getSelectedIndex();
                    futurePanelChange();
                    // System.err.println("indexBarscr, futureIndexPosition=" + futureIndexPosition);
                    // CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_FUTURECODE, fhsiIndexCodeList.get(index));
                }
            }
        });

        localAndFutureIndexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    localIndexPosition = localAndFutureIndexComboBox.getSelectedIndex();
                    localAndFutureIndexPanelChange();
                    // CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE02,
                    // localAndFutureIndexCodeList.get(index));
                }
            }
        });
        rotateImgLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                rollPanel.setFixed(!rollPanel.isFixed());
                if (rollPanel.isFixed()) {
                    rotateImgLabel.setImage(rotateDimmedImage);
                } else {
                    rotateImgLabel.setImage(rotateImage);
                }
                CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_RORATE, (rollPanel.isFixed() ? "1" : "0"));
            }

            public void mouseEntered(MouseEvent e) {
                rotateImgLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                rotateImgLabel.setCursor(Cursor.getDefaultCursor());
            }
        });

        if (!getFutureRight()) {
            initView2_0_1();
            this.remove(futureIndexPanel);
            this.add(view2_0_1, "2,0,2,2");
        }

        dataAccess.setShortSellMarkPanel(shortSellMTPanel);
    }

    private JPanel view2_0_1 = new JPanel();
    private String view2_0_1_code = null;
    private IQLabel view2_0_1_nameLabel = new IQLabel();
    private NominalLabel view2_0_1_nominalLabel = new NominalLabel();
    private ChangeLabel view2_0_1_changeLabel = new ChangeLabel();
    private SteppedComboBox view2_0_1_indexComboBox = new SteppedComboBox();
    private IQLabel view2_0_1_turnoverTipLabel = new IQLabel();
    // private IQLabel view2_0_1_turnoverValueLabel = new IQLabel();
    private JPanel view2_0_1_TurnoverPanel = new JPanel();
    private IQLabel view2_0_1_TurnoverLabel = new IQLabel();
    private IQLabel view2_0_1_TurnoverUnit = new IQLabel();

    final String view2_0_1_code_CookieKey = "IdxBarV2_0Code";

    private void initView2_0_1() {
        view2_0_1_nameLabel.setHorizontalAlignment(SwingConstants.LEFT);
        view2_0_1_nominalLabel.setNominalHorizontalAlignment(SwingConstants.LEFT);
        view2_0_1_changeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        view2_0_1_turnoverTipLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // view2_0_1_turnoverValueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        view2_0_1_indexComboBox.setPopupWidth(217, 2);

        view2_0_1_indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = view2_0_1_indexComboBox.getSelectedIndex();

                    // System.out.println("code="+view2_0_1_codeVector.get(index));

                    view2_0_1_code = view2_0_1_codeVector.get(index);

                    view2_0_1_dataProvider.active(view2_0_1_codeVector.get(index));
                    view2_0_1_nameLabel.setText(view2_0_1_NameVector.get(index));
                    CookieManager.setValue(view2_0_1_code_CookieKey, view2_0_1_codeVector.get(index));
                    setFont();
                }
            }
        });
        double panelWidth = view2_0_1Width;// =231
        view2_0_1_panel1 = new JPanel();
        view2_0_1_panel2 = new JPanel();
        double[][] panelSize = { { TableLayout.FILL }, { 0.55, 0.4, 0.05 } };
        view2_0_1.setLayout(new TableLayout(panelSize));
        view2_0_1.add(view2_0_1_panel1, "0,0");
        view2_0_1.add(view2_0_1_panel2, "0,1");

        double[][] panelSize1 = {
                { 2 / panelWidth, 59 / panelWidth, TableLayout.FILL, 54 / panelWidth, 16 / panelWidth },
                { TableLayout.FILL } };
        view2_0_1_panel1.setLayout(new TableLayout(panelSize1));
        view2_0_1_panel1.add(view2_0_1_nameLabel, "1,0");
        view2_0_1_panel1.add(view2_0_1_nominalLabel, "2,0");
        view2_0_1_panel1.add(view2_0_1_turnoverTipLabel, "3,0");

        view2_0_1_panel1.add(view2_0_1_indexComboBox, "4,0, C, C");

        double[][] panelSize2 = {
                { TableLayout.FILL, 4 / panelWidth, 59 / panelWidth, 1 / panelWidth, 15 / panelWidth, 4 / panelWidth },
                { TableLayout.FILL } };
        view2_0_1_panel2.setLayout(new TableLayout(panelSize2));
        view2_0_1_panel2.add(view2_0_1_changeLabel, "0,0");
        view2_0_1_panel2.add(view2_0_1_TurnoverLabel, "2,0");
        view2_0_1_panel2.add(view2_0_1_TurnoverUnit, "4,0");
        view2_0_1_changeLabel.setChangeLabelHorizontalAlignment(SwingConstants.RIGHT);
        view2_0_1_TurnoverLabel.setHorizontalAlignment(SwingConstants.CENTER);
        view2_0_1_TurnoverUnit.setHorizontalAlignment(SwingConstants.LEFT);

        if (Parameters.isNewColorStyle) {
            view2_0_1_nominalLabel.setAppliedNewColorStyle(true);
            view2_0_1_changeLabel.setAppliedNewColorStyle(true);
        }
    }

    public static void main(String[] args) {
        Util.testPanel(new IndexBarScreen(), 990, 43);
    }

    boolean dataInitDone = false;

    DefaultComboBoxModel localIndexComboBoxModel;
    DefaultComboBoxModel futureIndexComboBoxModel;
    DefaultComboBoxModel localAndFutureIndexComboBoxModel;

    Vector<String> localIndexCodeList;
    Vector<String> fhsiIndexCodeList;
    Vector<String> globalndexCodeList;
    Vector<String> localAndFutureIndexCodeList;
    Vector<String> futureUnderlyingCodeList;
    Vector<String> view2_0_1_codeVector;
    Vector<String> view2_0_1_NameVector;

    Vector<String> localIndexNameList;
    Vector<String> fhsiIndexNameList;
    Vector<String> localAndFutureIndexNameList;
    Vector<String> globalndexNameList;

    List<IndexBaseInfo> localIndexList;
    List<IndexBaseInfo> fhsiIndexList;
    List<IndexBaseInfo> globalndexList;

    public void dataInit() {
        if (!dataInitDone) {
            dataAccess.setFixedDataScreen(fixedDataScreen);
            dataAccess.setLocalIndexDataScreen(localIndexDataScreen);
            dataAccess.setFutureIndexDataScreen(futureIndexDataScreen);
            dataAccess.setLocalOrFutureIndexDataScreen(localOrFutureIndexDataScreen);
            futureUnderlyingCodeList = new Vector<String>();
            Thread t = new Thread(new Runnable() {
                public void run() {
                    while (localIndexList == null || fhsiIndexList == null || localIndexList.isEmpty()
                            || fhsiIndexList.isEmpty() || futureUnderlyingCodeList.isEmpty()) {
                        try {
                            Thread.sleep(500);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        localIndexList = Util.getCeiBarList();
                        fhsiIndexList = Util.getFhsiBarList();
                        fhsiIndexCodeList = new Vector<String>();
                        Util.getFhsiRealCode(fhsiIndexList, fhsiIndexCodeList, futureUnderlyingCodeList);
                    }
                    dataAccess.setFutureCodeList(fhsiIndexCodeList);
                    localIndexNameList = new Vector<String>();
                    localIndexCodeList = new Vector<String>();
                    for (int i = 0; i < localIndexList.size(); i++) {
                        if (ResManager.getLanguage() == ResManager.TC) {

                            localIndexNameList.add(localIndexList.get(i).getTcName());
                        } else if (ResManager.getLanguage() == ResManager.SC) {
                            localIndexNameList.add(localIndexList.get(i).getScName());
                        } else {
                            // localIndexNameList.add(localIndexList.get(i).getShowCode());
                            localIndexNameList.add(localIndexList.get(i).getEnName());
                        }
                        localIndexCodeList.add(localIndexList.get(i).getCode());
                    }

                    fhsiIndexNameList = new Vector<String>();
                    if (fhsiIndexList != null) {
                        for (int i = 0; i < fhsiIndexList.size(); i++) {
                            if (ResManager.getLanguage() == ResManager.TC) {
                                fhsiIndexNameList.add(fhsiIndexList.get(i).getTcName());
                            } else if (ResManager.getLanguage() == ResManager.SC) {
                                fhsiIndexNameList.add(fhsiIndexList.get(i).getScName());
                            } else {
                                fhsiIndexNameList.add(fhsiIndexList.get(i).getEnName());
                            }
                        }
                    }
                    futureIndexComboBoxModel = new DefaultComboBoxModel(fhsiIndexNameList);

                    // System.err.println("fhsiIndexNameList=" + fhsiIndexNameList);

                    globalndexList = Util.getGlobalBarList();

                    if (globalndexList == null || localIndexList == null || fhsiIndexList == null)
                        return;

                    indexBaseListForCookie.addAll(globalndexList);
                    indexBaseListForCookie.addAll(localIndexList);
                    indexBaseListForCookie.addAll(fhsiIndexList);

                    globalndexNameList = new Vector<String>();
                    globalndexCodeList = new Vector<String>();
                    for (int i = 0; i < globalndexList.size(); i++) {
                        if (ResManager.getLanguage() == ResManager.TC) {
                            globalndexNameList.add(globalndexList.get(i).getTcName());
                        } else if (ResManager.getLanguage() == ResManager.SC) {
                            globalndexNameList.add(globalndexList.get(i).getScName());
                        } else {
                            globalndexNameList.add(globalndexList.get(i).getEnName());
                        }
                        globalndexCodeList.add(globalndexList.get(i).getCode());
                    }

                    localAndFutureIndexNameList = new Vector<String>();
                    localAndFutureIndexCodeList = new Vector<String>();
                    localAndFutureIndexNameList.addAll(localIndexNameList);
                    localAndFutureIndexCodeList.addAll(localIndexCodeList);
                    // localAndFutureIndexComboBoxModel = new DefaultComboBoxModel(localAndFutureIndexNameList);

                    if (getFutureRight()) {
                        localIndexCodeList.addAll(fhsiIndexCodeList);
                        localIndexNameList.addAll(fhsiIndexNameList);
                        localAndFutureIndexCodeList.addAll(fhsiIndexCodeList);
                        localAndFutureIndexNameList.addAll(fhsiIndexNameList);
                    } else {
                        view2_0_1_NameVector = new Vector<String>();
                        view2_0_1_codeVector = new Vector<String>();
                        view2_0_1_NameVector.addAll(localIndexNameList);
                        view2_0_1_codeVector.addAll(localIndexCodeList);

                        String view2_0_code = CookieManager.getValue(view2_0_1_code_CookieKey);
                        int view2_0_codeIndex = view2_0_1_codeVector.indexOf(view2_0_code);
                        if (view2_0_codeIndex == -1) {
                            view2_0_codeIndex = 0;
                            CookieManager.setValue(view2_0_1_code_CookieKey, view2_0_1_codeVector
                                    .get(view2_0_codeIndex));
                        }
                        view2_0_1_indexComboBox.setModel(new DefaultComboBoxModel(view2_0_1_NameVector));
                        view2_0_1_indexComboBox.setSelectedIndex(-1);
                        if (view2_0_codeIndex < view2_0_1_indexComboBox.getItemCount()) {
                            view2_0_1_indexComboBox.setSelectedIndex(view2_0_codeIndex);
                        } else if (view2_0_1_indexComboBox.getItemCount() > 0) {
                            view2_0_1_nameLabel.setText(view2_0_1_NameVector.get(0));
                            view2_0_1_dataProvider.active(view2_0_1_codeVector.get(0));
                        }
                    }

                    // localIndexComboBoxModel = new DefaultComboBoxModel(localIndexNameList);
                    localIndexComboBoxModel = new DefaultComboBoxModel(localAndFutureIndexNameList);
                    localAndFutureIndexComboBoxModel = new DefaultComboBoxModel(localAndFutureIndexNameList);

                    // /* read cookie */
                    // boolean rorate = false;
                    // try {
                    // rorate = (Integer.parseInt(CookieManager.getValue(StaticConst.COOKIE_INDEXBAR_RORATE)) == 1) ?
                    // true
                    // : false;
                    // } catch (NumberFormatException e) {
                    // rorate = false;
                    // CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_RORATE, (rorate ? "1" : "0"));
                    // }
                    String futureCode = CookieManager.getValue(StaticConst.COOKIE_INDEXBAR_FUTURECODE);
                    String indexCode01 = CookieManager.getValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE01);
                    String indexCode02 = CookieManager.getValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE02);
                    int futureCodePos = fhsiIndexNameList.indexOf(getNameFromCode(futureCode));
                    int indexCode01Pos = localIndexNameList.indexOf(getNameFromCode(indexCode01));
                    int indexCode02Pos = localAndFutureIndexNameList.indexOf(getNameFromCode(indexCode02));
                    if (futureCodePos == -1) {
                        futureCodePos = 0;
                        if (fhsiIndexCodeList.size() > futureCodePos) {
                            CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_FUTURECODE, fhsiIndexCodeList
                                    .get(futureCodePos));
                        }
                    }
                    if (indexCode01Pos == -1) {
                        indexCode01Pos = 0;
                        if (!getFutureRight()) {
                            indexCode01Pos = 1;
                        }
                        if (localIndexCodeList.size() > indexCode01Pos) {
                            CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE01, localIndexCodeList
                                    .get(indexCode01Pos));
                        }
                    }
                    if (indexCode02Pos == -1) {
                        indexCode02Pos = 1;
                        if (!getFutureRight()) {
                            indexCode02Pos = 2;
                        }
                        if (localAndFutureIndexCodeList.size() > indexCode02Pos) {
                            CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE02, localAndFutureIndexCodeList
                                    .get(indexCode02Pos));
                        }
                    }
                    final int futureCodeIdx = futureCodePos;
                    final int indexCode01Idx = indexCode01Pos;
                    final int indexCode02Idx = indexCode02Pos;
                    // final boolean isRorate = rorate;
                    if (localIndexCodeList.size() > indexCode01Idx) {
                        dataAccess.setLocalIndexCode(localIndexCodeList.get(indexCode01Idx));
                    }
                    if (fhsiIndexCodeList.size() > futureCodeIdx) {
                        dataAccess.setFutureUnderlyingCode(futureUnderlyingCodeList.get(futureCodeIdx));
                        dataAccess.setFutureIndexCode(fhsiIndexCodeList.get(futureCodeIdx));
                    }
                    if (localAndFutureIndexCodeList.size() > indexCode02Idx) {
                        dataAccess.setLocalOrFutureIndexCode(localAndFutureIndexCodeList.get(indexCode02Idx));
                    }
                    dataAccess.setGlobalIndexCodeList(globalndexCodeList);

                    // SwingUtilities.invokeLater(new Runnable() {
                    // public void run() {
                    localIndexComboBox.setModel(localIndexComboBoxModel);
                    futureIndexPanel.getFutureIndexComboBox().setModel(futureIndexComboBoxModel);
                    localAndFutureIndexComboBox.setModel(localAndFutureIndexComboBoxModel);
                    if (localAndFutureIndexCodeList.size() > indexCode02Idx) {
                        localAndFutureIndexComboBox.setSelectedIndex(indexCode02Idx);
                        // localAndFutureIndexNameLabel.setText(localAndFutureIndexNameList.get(indexCode02Idx));
                    }
                    if (localIndexComboBox.getItemCount() > indexCode01Pos) {
                        localIndexComboBox.setSelectedIndex(indexCode01Pos);
                        // localIndexNameLabel.setText(localIndexNameList.get(indexCode02Idx));
                    }
                    if (futureIndexPanel.getFutureIndexComboBox().getItemCount() > futureCodePos) {
                        futureIndexPanel.getFutureIndexComboBox().setSelectedIndex(futureCodePos);
                    }
                    if (localIndexCodeList.size() > indexCode01Idx)
                        localIndexNameLabel.setText(localIndexNameList.get(indexCode01Idx));
                    if (fhsiIndexCodeList.size() > futureCodeIdx)
                        futureIndexPanel.getFutureIndexNameLabel().setText(fhsiIndexNameList.get(futureCodeIdx));
                    if (globalIndexPanelList == null)
                        globalIndexPanelList = new ArrayList();
                    if (globalndexCodeList.size() > 0) {
                        for (int i = 0; i < globalndexCodeList.size(); i++) {
                            GlobalIndexPanel panel = null;
                            if (globalIndexPanelList.size() <= i) {
                                panel = new GlobalIndexPanel();
                                globalIndexPanelList.add(panel);
                            } else {
                                panel = (GlobalIndexPanel) globalIndexPanelList.get(i);
                            }

                            panel.setName(globalndexNameList.get(i));
                        }
                    }
                    rollPanel.setPanelList(globalIndexPanelList);

                    // rollPanel.setFixed(isRorate);
                    if (rollPanel.isFixed()) {
                        rotateImgLabel.setImage(rotateDimmedImage);
                    } else {
                        rotateImgLabel.setImage(rotateImage);
                    }
                    // }
                    // });
                    dataInitDone = true;
                    dataAccess.requestFixedData();
                    // dataAccess.requestFutureIndexData();
                    // dataAccess.requestLocalIndexData();
                    // dataAccess.requestLocalOrFutureIndexData();
                    // System.out.println("fhsiIndexCodeList: " + (fhsiIndexCodeList == null));
                    // final int futureCodeIdx = futureCodePos;
                    // final int indexCode01Idx = indexCode01Pos;
                    // final int indexCode02Idx = indexCode02Pos;

                    if (getFutureRight()) {
                        futureIndexPosition = futureCodeIdx;
                    }

                    localAndFutureIndexPosition = indexCode01Idx;
                    localIndexPosition = indexCode02Idx;

                    if (getFutureRight()) {
                        futurePanelChange();
                    }
                    localAndFutureIndexPanelChange();
                    localIndexPanelChange();
                }

            });
            t.start();
        }

        AHFTStatusProvider.active("HSI");

    }

    public boolean getFutureRight() {
        return IQClient.getInstance().getAccessRightController().hasFutureDisRight();
    }

    // TODO
    Screen fixedDataScreen = new DefaultScreen() {
        public void update(DataStruct dataStruct) {
            dataAccess.updateData((QuoteQueue) dataStruct);
            IndexInfo hsiInfo = dataAccess.getData(dataAccess.getHsiCode());
            if (hsiInfo != null) {
                if (hsiInfo.fieldChange(StaticConst.FIELDID_NOMINAL)) {
                    hsiNominalLabel.setNominalStrFormat((String) hsiInfo.getShowValue(StaticConst.FIELDID_NOMINAL));
                    if (Parameters.isTestIndex) {
                        hsiNominalLabel.setNominalStrFormat("99999.99");
                    }

                }
                if (hsiInfo.fieldChange(StaticConst.FIELDID_CHANGE)) {
                    hsiChangeLabel.setChangeStr((String) hsiInfo.getShowValue(StaticConst.FIELDID_CHANGE));
                    hsiNominalLabel.setChange((Double) hsiInfo.getValue(StaticConst.FIELDID_CHANGE));

                    if (Parameters.isTestIndex) {
                        hsiChangeLabel.setChangeStr("+9,999.99");
                        hsiNominalLabel.setChange(new Double("+9999.99"));
                    }

                }
                if (hsiInfo.fieldChange(StaticConst.FIELDID_PERCHANGE)) {
                    hsiChangeLabel.setPerChangeStr((String) hsiInfo.getShowValue(StaticConst.FIELDID_PERCHANGE));
                    if (Parameters.isTestIndex) {
                        hsiChangeLabel.setPerChangeStr("+99.99%");
                    }

                }
            }
            IndexInfo aoiInfo = dataAccess.getData(dataAccess.getAoiCode());
            if (aoiInfo != null) {
                if (aoiInfo.fieldChange(StaticConst.FIELDID_TURNOVER)) {
                    // aoiTurnoverLabel.setText((String)
                    // aoiInfo.getShowValue(StaticConst.FIELDID_TURNOVER));
                    Object value = aoiInfo.getValue(StaticConst.FIELDID_TURNOVER);
                    String[] str = null;
                    if (value instanceof Long) {
                        str = com.etnet.ui.util.Formatter.formatLongWithUnit(ResManager.getLanguage(), (Long) value);
                        if (Parameters.isTestIndex) {
                            str[0] = "9999.99";
                        }
                    }

                    if (str != null && str.length == 2) {
                        // System.err.println(str[0] +"\t" + str[1]);
                        aoiTurnoverLabel.setText(str[0]);
                        aoiTurnoverUnit.setText(str[1]);
                        if (ResManager.getLanguage() != ResManager.ENG) {
                            aoiTurnoverLabel.setText(str[0]);
                            aoiTurnoverUnit.setText(str[1]);
                        } else {
                            aoiTurnoverLabel.setText(str[0]);
                            aoiTurnoverUnit.setText(str[1]);
                        }
                        // int bf = aoiTurnoverLabel.getBaseFont().getSize();
                        // int f = aoiTurnoverLabel.getFont().getSize();

                        // System.err.println("bf="+ bf +"\tf=" + f);
                        // System.err.println("bf="+ bf +"\tf=" + f);
                        //
                        int bf_U = aoiTurnoverUnit.getBaseFont().getSize();
                        int f_U = aoiTurnoverUnit.getFont().getSize();

                        // System.err.println("bf_U="+ bf_U +"\tf=" + f_U);
                        // System.err.println("bf_U="+ bf_U +"\tf=" + f_U);
                    }
                }
                if (aoiInfo.fieldChange(StaticConst.FIELDID_PRICEUPDOWN)) {
                    upDownBarPanel.refresh(aoiInfo);
                }
                if (aoiInfo.fieldChange("UNDERLYINGCBBCTURNOVER") || aoiInfo.fieldChange("CBBCTURNOVERPERCENTMT")) {
                    cbbcMTPanel.refresh(aoiInfo);
                }
                if (aoiInfo.fieldChange("UNDERLYINGWARTURNOVER") || aoiInfo.fieldChange("WARTURNOVERPERCENTMT")) {
                    warrentMTPanel.refresh(aoiInfo);
                }
            }
            IndexInfo shortSellInfo = dataAccess.getData(dataAccess.getMainCode());
            if (shortSellInfo != null) {
                shortSellMTPanel.refresh(shortSellInfo);
            }
            if (dataAccess.getGlobalIndexCodeList() != null) {
                for (int i = 0; i < dataAccess.getGlobalIndexCodeList().size(); i++) {
                    IndexInfo globalInfo = dataAccess.getData(dataAccess.getGlobalIndexCodeList().get(i));
                    GlobalIndexPanel globalIndexPanel = (GlobalIndexPanel) globalIndexPanelList.get(i);
                    if (globalInfo != null) {
                        globalIndexPanel.refresh(globalInfo);
                    }
                }
            }
        }
    };
    Screen localIndexDataScreen = new DefaultScreen() {
        public void update(DataStruct dataStruct) {
            dataAccess.updateData((QuoteQueue) dataStruct);
            IndexInfo localIndexInfo = dataAccess.getData(dataAccess.getLocalIndexCode());

            if (localIndexInfo != null) {
                if (localIndexInfo.fieldChange(StaticConst.FIELDID_NOMINAL)) {
                    // handle clear screen empty String case
                    if ("".equals(localIndexInfo.getShowValue(StaticConst.FIELDID_NOMINAL))) {
                        localIndexNominalLabel.clear();
                    } else {
                        localIndexNominalLabel.setNominalStrFormat((String) localIndexInfo
                                .getShowValue(StaticConst.FIELDID_NOMINAL));
                        if (Parameters.isTestIndex) {
                            localIndexNominalLabel.setNominalStrFormat("99,999.99");
                        }
                    }
                }
                if (localIndexInfo.fieldChange(StaticConst.FIELDID_CHANGE)) {
                    // handle clear screen empty String case
                    if ("".equals(localIndexInfo.getValue(StaticConst.FIELDID_CHANGE))) {
                        localIndexChangeLabel.setChangeStr(null);
                        localIndexNominalLabel.setChange(null);
                    } else {
                        localIndexChangeLabel.setChangeStr((String) localIndexInfo
                                .getShowValue(StaticConst.FIELDID_CHANGE));
                        localIndexNominalLabel.setChange((Double) localIndexInfo.getValue(StaticConst.FIELDID_CHANGE));
                        if (Parameters.isTestIndex) {
                            localIndexChangeLabel.setChangeStr("+9999.99");
                            localIndexNominalLabel.setChange(new Double("+9999.99"));
                        }
                    }
                }
                if (localIndexInfo.fieldChange(StaticConst.FIELDID_PERCHANGE)) {
                    // handle clear screen empty String case
                    if ("".equals(localIndexInfo.getShowValue(StaticConst.FIELDID_PERCHANGE))) {
                        localIndexChangeLabel.setPerChangeStr(null);
                    } else {
                        localIndexChangeLabel.setPerChangeStr((String) localIndexInfo
                                .getShowValue(StaticConst.FIELDID_PERCHANGE));
                        if (Parameters.isTestIndex) {
                            localIndexChangeLabel.setPerChangeStr("+99.99%");
                        }
                    }
                }
            }
        }
    };

    Screen view2_0_1_dataProvider = new DefaultScreen() {
        String code;
        List<String> fields;
        {
            fields = new ArrayList<String>(4);
            fields.add(StaticConst.FIELDID_NOMINAL);
            fields.add(StaticConst.FIELDID_CHANGE);
            fields.add(StaticConst.FIELDID_PERCHANGE);
            fields.add(StaticConst.FIELDID_TURNOVER);
        }

        public void active(String code) {
            clearCurRequest();
            this.code = code;
            requestDataForCurCode();
        }

        public void clearCurRequest() {
            CommandController commandController = IndexBarScreen.this.getCommandController();
            updateView(null);
            if (commandController == null) {
                return;
            }
            if (this.code == null || this.code.trim().length() == 0) {
                return;
            }
            commandController.unSubscribeCode(this.code, fields, this);
            updateView(null);
        }

        public void requestDataForCurCode() {
            CommandController commandController = IndexBarScreen.this.getCommandController();
            if (commandController == null) {
                return;
            }
            if (this.code == null || this.code.trim().length() == 0) {
                return;
            }
            commandController.subscribeCode(this.code, fields, this);
        }

        public void update(DataStruct dataStruct) {
            QuoteQueue queue = (QuoteQueue) dataStruct;
            IndexInfo info = null;
            for (int i = 0; i < queue.size(); i++) {
                QuoteStruct struct = queue.getStruct(i);
                String code = struct.getCode();
                if (this.code != null && this.code.equals(code)) {
                    info = new IndexInfo();
                    Iterator<Map.Entry<String, Object>> it = struct.getFieldValueMap().entrySet().iterator();
                    while (it.hasNext()) {
                        Map.Entry<String, Object> entry = it.next();
                        String fieldID = entry.getKey();
                        Object value = entry.getValue();
                        if (value != null) {
                            info.setValue(fieldID, value);
                        }
                    }
                }
            }
            if (info != null) {
                updateView(info);
            }
        }

        private void updateView(IndexInfo info) {
            if (info != null) {
                if (info.fieldChange(StaticConst.FIELDID_NOMINAL)) {
                    view2_0_1_nominalLabel.setNominalStrFormat((String) info.getShowValue(StaticConst.FIELDID_NOMINAL));
                    if (Parameters.isTestIndex) {
                        view2_0_1_nominalLabel.setNominalStrFormat("99999.99");
                    }
                }
                if (info.fieldChange(StaticConst.FIELDID_CHANGE)) {
                    view2_0_1_changeLabel.setChangeStr((String) info.getShowValue(StaticConst.FIELDID_CHANGE));
                    if (Parameters.isTestIndex) {
                        view2_0_1_changeLabel.setChangeStr("+9,999.99");
                    }
                    view2_0_1_nominalLabel.setChange((Double) info.getValue(StaticConst.FIELDID_CHANGE));
                }
                if (info.fieldChange(StaticConst.FIELDID_PERCHANGE)) {
                    view2_0_1_changeLabel.setPerChangeStr((String) info.getShowValue(StaticConst.FIELDID_PERCHANGE));
                    if (Parameters.isTestIndex) {
                        view2_0_1_changeLabel.setPerChangeStr("+99.99%");
                    }
                }
                if (info.fieldChange(StaticConst.FIELDID_TURNOVER)) {
                    // String turnoverStringValue = (String) info.getShowValue(StaticConst.FIELDID_TURNOVER);
                    Long turnoverStringValue = (Long) info.getValue(StaticConst.FIELDID_TURNOVER);
                    // Long turnoverStringValue = (Long) Util.toLong((Double) 123456789d);

                    // System.err.println("no future index value=" + turnoverStringValue);
                    String[] str = null;
                    str = com.etnet.ui.util.Formatter.formatLongWithUnit(ResManager.getLanguage(), turnoverStringValue);
                    if (Parameters.isTestIndex) {
                        str[0] = "9999.99";
                    }

                    // System.err.println("value in refresh=" + value + "\t str=" + Arrays.asList(str));
                    if (str != null && str.length == 2) {
                        if (ResManager.getLanguage() != ResManager.ENG) {
                            view2_0_1_TurnoverLabel.setText(str[0]);
                            // marketTurnoverLabel.setText("8429.622");
                            view2_0_1_TurnoverUnit.setText(str[1]);
                            // view2_0_1_TurnoverUnit.setBaseFont(wordFont);
                            // marketTurnoverUnit.setText("u842C");
                            // System.err.println("|" +str[0] +"|" + str[1]+"|");
                            // marketTurnoverLabel.setText(str[0] + str[1]); // cannot combine, as the fontstyle is
                            // different
                            // marketTurnoverUnit.setText("");
                        } else {
                            // marketTurnoverLabel.setText(str[0] + str[1]);
                            // marketTurnoverUnit.setText("");
                            // view2_0_1_TurnoverLabel.setText(str[0]);
                            // view2_0_1_TurnoverUnit.setText(str[1]);
                            view2_0_1_TurnoverLabel.setText(str[0]);
                            view2_0_1_TurnoverUnit.setText(str[1]);
                            // marketTurnoverLabel.setText("959.959");
                            // marketTurnoverUnit.setText("M");
                            // view2_0_1_TurnoverUnit.setBaseFont(numberFont);

                        }
                    }

                    if (turnoverStringValue.equals("1")) {
                        view2_0_1_TurnoverLabel.setText("");
                        view2_0_1_TurnoverUnit.setText("");
                    }
                }
            } else {
                view2_0_1_nominalLabel.clear();
                view2_0_1_changeLabel.clear();
                view2_0_1_TurnoverLabel.setText("");
                view2_0_1_TurnoverUnit.setText("");
            }
        }
    };

    public void clearLocalIndex() {
        localIndexNominalLabel.clear();
        localIndexChangeLabel.clear();
    }

    Screen futureIndexDataScreen = new DefaultScreen() {
        public void update(DataStruct dataStruct) {
            dataAccess.updateData((QuoteQueue) dataStruct);

            IndexInfo futureIndexInfo = dataAccess.getData(dataAccess.getFutureIndexCode());
            IndexInfo futureUnderlyingInfo = dataAccess.getData(dataAccess.getFutureUnderlyingCode());

            futureIndexPanel.refresh(futureIndexInfo, futureUnderlyingInfo);
        }
    };

    Screen localOrFutureIndexDataScreen = new DefaultScreen() {
        public void update(DataStruct dataStruct) {
            dataAccess.updateData((QuoteQueue) dataStruct);

            IndexInfo localOrFutureIndexInfo = dataAccess.getData(dataAccess.getLocalOrFutureIndexCode());
            if (localOrFutureIndexInfo != null) {
                if (localOrFutureIndexInfo.fieldChange(StaticConst.FIELDID_NOMINAL)) {
                    // handle clear screen empty String case
                    if ("".equals(localOrFutureIndexInfo.getShowValue(StaticConst.FIELDID_NOMINAL))) {
                        localAndFutureIndexNominalLabel.clear();
                    } else {
                        localAndFutureIndexNominalLabel.setNominalStrFormat((String) localOrFutureIndexInfo
                                .getShowValue(StaticConst.FIELDID_NOMINAL));
                        if (Parameters.isTestIndex) {
                            localAndFutureIndexNominalLabel.setNominalStrFormat("99999.99");
                        }
                    }
                }
                if (localOrFutureIndexInfo.fieldChange(StaticConst.FIELDID_CHANGE)) {
                    // handle clear screen empty String case
                    if ("".equals(localOrFutureIndexInfo.getShowValue(StaticConst.FIELDID_CHANGE))) {
                        localAndFutureIndexChangeLabel.setChangeStr(null);
                        localAndFutureIndexNominalLabel.setChange(null);
                    } else {
                        localAndFutureIndexChangeLabel.setChangeStr((String) localOrFutureIndexInfo
                                .getShowValue(StaticConst.FIELDID_CHANGE));
                        localAndFutureIndexNominalLabel.setChange((Double) localOrFutureIndexInfo
                                .getValue(StaticConst.FIELDID_CHANGE));
                        if (Parameters.isTestIndex) {
                            localAndFutureIndexChangeLabel.setChangeStr("+9999.99");
                            localAndFutureIndexNominalLabel.setChange(new Double("+9999.99"));
                        }
                    }
                }
                if (localOrFutureIndexInfo.fieldChange(StaticConst.FIELDID_PERCHANGE)) {
                    // handle clear screen empty String case
                    if ("".equals(localOrFutureIndexInfo.getShowValue(StaticConst.FIELDID_PERCHANGE))) {
                        localAndFutureIndexChangeLabel.setPerChangeStr(null);
                    } else {
                        localAndFutureIndexChangeLabel.setPerChangeStr((String) localOrFutureIndexInfo
                                .getShowValue(StaticConst.FIELDID_PERCHANGE));
                        if (Parameters.isTestIndex) {
                            localAndFutureIndexChangeLabel.setPerChangeStr("+99.99%");
                        }
                    }
                }
            }
        }
    };

    public void clearLocalOrFutureIndex() {
        localAndFutureIndexNominalLabel.clear();
        localAndFutureIndexChangeLabel.clear();
    }

    private boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                this.dataInit();
            } else {
                dataAccess.closeConnection();
            }
        }
    }

    public void active(String code) {
        this.setActive(true);
        AHFTStatusProvider.active("HSI");
    }

    public void inactive() {
        this.setActive(false);
        AHFTStatusProvider.inactive();
    }

    public void update(DataStruct dataStruct) {
        ;
    }

    public void setColor() {
        // Color bgColor = ResManager.getColor("Index_bar_BG");
        // Color divColor = ResManager.getColor("Index_Grid_Line");
        // Color whiteColor = ResManager.getColor("Index_Text");
        // Color comboBoxColor = ResManager.getColor("IndexBarScreen.comboBoxColor");
        Color bgColor = ResManager.getColor("IndexBarScreen.BgColor");
        Color divColor = ResManager.getColor("IndexBarScreen.GridLineColor");
        Color whiteColor = ResManager.getColor("IndexBarScreen.TextColor");
        Color comboBoxBgColor = ResManager.getColor("IndexBarScreen.ComboBoxBgColor");
        Color comboBoxFgColor = ResManager.getColor("IndexBarScreen.ComboBoxFgColor");
        Color comboBoxArrowColor = ResManager.getColor("IndexBarScreen.ComboBoxArrowColor");

        separator.setForeground(divColor);
        separator1.setForeground(divColor);
        separator2.setForeground(divColor);
        separator3.setForeground(divColor);
        separator4.setForeground(divColor);

        // this.setBackground(divColor);
        this.setBackground(bgColor);

        hsiPanel.setBackground(bgColor);
        localIndexPanel.setBackground(bgColor);
        upDownBarPanelRotatePanel.setBackground(bgColor);
        localAndFutureIndexPanel.setBackground(bgColor);
        globalIndexPanel.setBackground(bgColor);

        hsiTextLabel.setForeground(whiteColor);
        aoiTurnoverTextLabel.setForeground(whiteColor);
        aoiTurnoverLabel.setForeground(whiteColor);
        aoiTurnoverUnit.setForeground(whiteColor);
        aoiTurnoverPanel.setOpaque(false);

        localIndexNameLabel.setForeground(whiteColor);
        localIndexComboBox.setBackground(comboBoxBgColor);
        localIndexComboBox.setForeground(comboBoxFgColor);
        localIndexComboBox.setColor(comboBoxArrowColor, null);

        localAndFutureIndexNameLabel.setForeground(whiteColor);
        localAndFutureIndexComboBox.setForeground(comboBoxFgColor);
        localAndFutureIndexComboBox.setBackground(comboBoxBgColor);
        localAndFutureIndexComboBox.setColor(comboBoxArrowColor, null);

        hsiNominalLabel.setColor();
        localIndexNominalLabel.setColor();
        localAndFutureIndexNominalLabel.setColor();
        upDownBarPanel.setColor();
        warrentMTPanel.setColor();
        cbbcMTPanel.setColor();
        shortSellMTPanel.setColor();

        futureIndexPanel.setColor();

        hsiChangeLabel.setColor();
        localIndexChangeLabel.setColor();

        localAndFutureIndexChangeLabel.setColor();

        if (!getFutureRight()) {
            view2_0_1.setBackground(bgColor);
            view2_0_1_nameLabel.setForeground(whiteColor);
            view2_0_1_indexComboBox.setForeground(comboBoxFgColor);
            view2_0_1_indexComboBox.setBackground(comboBoxBgColor);
            view2_0_1_indexComboBox.setColor(comboBoxArrowColor, null);
            view2_0_1_nominalLabel.setColor();
            view2_0_1_changeLabel.setColor();
            view2_0_1_turnoverTipLabel.setForeground(whiteColor);
            // view2_0_1_turnoverValueLabel.setForeground(whiteColor);
            view2_0_1_TurnoverLabel.setForeground(whiteColor);
            view2_0_1_TurnoverUnit.setForeground(whiteColor);
            view2_0_1_TurnoverPanel.setOpaque(false);
            view2_0_1_panel1.setBackground(bgColor);
            view2_0_1_panel2.setBackground(bgColor);
        }

        if (globalIndexPanelList != null)
            for (int i = 0; i < globalIndexPanelList.size(); i++) {
                GlobalIndexPanel panel = (GlobalIndexPanel) globalIndexPanelList.get(i);
                panel.setColor();
            }
    }

    public void setFont() {
        // numberFont = ResManager.getFont("IndexBarNumber");
        // wordFont = ResManager.getFont("IndexBarText");
        Font hsiTextFont = ResManager.getFont("IndexBarScreen.hsiTextFont");

        Font aoiTurnoverrTextLabelFont = ResManager.getFont("IndexBarScreen.aoiTurnoverrTextLabelFont");
        Font aoiTurnoverLabelFont = ResManager.getFont("IndexBarScreen.aoiTurnoverrLabelFont");
        Font aoiTurnoverUnitFont = ResManager.getFont("IndexBarScreen.aoiTurnoverUnitFont");

        // System.out.println("index bar's text label's font size="+wordFont.getSize());
        Font hsiIndexNominalFont = ResManager.getFont("IndexBarScreen.hsiNominalFont");
        Font hsiChangeNumberFont = ResManager.getFont("IndexBarScreen.hsiChangeNumber");
        // System.out.println("index bar's text label after resize's font size="+wordFont.getSize()+" by ratio="+ratio);

        // localAndFutureIndexNameLabel.setBaseFont(wordFont);
        // localAndFutureIndexNominalLabel.setBaseFont(hsiNominalFont);
        // localAndFutureIndexChangeLabel.setBaseFont(numberFont);
        // localAndFutureIndexChangeLabel.setBaseFont(ResManager.getFont("IndexBarNumber"));
        // localAndFutureIndexChangeLabel.setBaseFont(new Font(numberFont.getName(), numberFont.getStyle(), (int)10));
        // localAndFutureIndexComboBox.setBaseFont(wordFont);

        hsiTextLabel.setBaseFont(hsiTextFont);
        hsiNominalLabel.setBaseFont(hsiIndexNominalFont);
        hsiChangeLabel.setBaseFont(hsiChangeNumberFont);

        aoiTurnoverTextLabel.setBaseFont(aoiTurnoverrTextLabelFont);
        aoiTurnoverLabel.setBaseFont(aoiTurnoverLabelFont);
        aoiTurnoverUnit.setBaseFont(aoiTurnoverUnitFont);

        // System.out.println("wordFont:"+wordFont);
        // System.out.println("hsiNominalFont:"+hsiNominalFont);
        // System.out.println("indexBarNumber:"+ResManager.getFont("IndexBarNumber"));

        // localIndexNameLabel.setBaseFont(wordFont);
        // localIndexNominalLabel.setBaseFont(hsiNominalFont);
        // localIndexChangeLabel.setBaseFont(numberFont);
        // localIndexChangeLabel.setBaseFont(ResManager.getFont("IndexBarNumber"));
        // localIndexComboBox.setBaseFont(wordFont);

        Font localIndexWordFont = ResManager.getFont("IndexBarLocalIndex.wordFont");
        Font localIndexNominalFont = ResManager.getFont("IndexBarLocalIndex.nominalFont");
        Font localIndexNumberFont = ResManager.getFont("IndexBarLocalIndex.numberFont");

        localIndexNameLabel.setBaseFont(localIndexWordFont);
        localIndexComboBox.setBaseFont(localIndexWordFont);
        localIndexNominalLabel.setBaseFont(localIndexNominalFont);
        localIndexChangeLabel.setBaseFont(localIndexNumberFont);

        localAndFutureIndexNameLabel.setBaseFont(localIndexWordFont);
        localAndFutureIndexComboBox.setBaseFont(localIndexWordFont);
        localAndFutureIndexNominalLabel.setBaseFont(localIndexNominalFont);
        localAndFutureIndexChangeLabel.setBaseFont(localIndexNumberFont);

        upDownBarPanel.setFont();
        warrentMTPanel.setFont();
        cbbcMTPanel.setFont();
        shortSellMTPanel.setFont();
        futureIndexPanel.setFont();

        if (!getFutureRight()) {
            Font changeFont = ResManager.getFont("IndexBarView2_0_1.changeFont");
            Font wordFont = ResManager.getFont("IndexBarView2_0_1.wordFont");
            Font numFont = ResManager.getFont("IndexBarView2_0_1.numFont");
            Font tipFont = ResManager.getFont("IndexBarView2_0_1.tipFont");
            // Font unitFont = ResManager.getFont("IndexBarView2_0_1.unitFont");
            view2_0_1_nameLabel.setBaseFont(hsiTextFont);
            view2_0_1_nominalLabel.setBaseFont(hsiIndexNominalFont);
            view2_0_1_changeLabel.setBaseFont(changeFont);
            view2_0_1_turnoverTipLabel.setBaseFont(tipFont);
            view2_0_1_TurnoverLabel.setBaseFont(numFont);
            view2_0_1_TurnoverUnit.setBaseFont(aoiTurnoverrTextLabelFont);
            // view2_0_1_indexComboBox.setBaseFont(wordFont);
            view2_0_1_indexComboBox.setBaseFont(localIndexWordFont);
        }

        if (globalIndexPanelList != null)
            for (int i = 0; i < globalIndexPanelList.size(); i++) {
                GlobalIndexPanel panel = (GlobalIndexPanel) globalIndexPanelList.get(i);
                panel.setFont();
            }
    }

    public void setText() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                hsiTextLabel.setText(ResManager.getText("IndexBarScreen.HSI"));
                aoiTurnoverTextLabel.setText(ResManager.getText("IndexBarScreen.MT"));
                upDownBarPanel.setText();
                warrentMTPanel.setText();
                cbbcMTPanel.setText();
                shortSellMTPanel.setText();

                futureIndexPanel.setText();

                if (!getFutureRight()) {
                    view2_0_1_turnoverTipLabel.setText(ResManager.getText("IndexBarScreen.bottomLeftTurnoverTip"));
                }
                if (dataInitDone) {
                    dataAccess.closeConnection();
                    List<IndexBaseInfo> allIndexList = new ArrayList<IndexBaseInfo>();
                    allIndexList.addAll(localIndexList);
                    allIndexList.addAll(fhsiIndexList);

                    if (getFutureRight()) {
                        for (int i = 0; i < allIndexList.size(); i++) {
                            if (ResManager.getLanguage() == ResManager.TC) {
                                localIndexNameList.set(i, allIndexList.get(i).getTcName());
                            } else if (ResManager.getLanguage() == ResManager.SC) {
                                localIndexNameList.set(i, allIndexList.get(i).getScName());
                            } else {
                                localIndexNameList.set(i, allIndexList.get(i).getEnName());
                            }
                        }
                        for (int i = 0; i < fhsiIndexList.size(); i++) {
                            if (ResManager.getLanguage() == ResManager.TC) {
                                fhsiIndexNameList.set(i, fhsiIndexList.get(i).getTcName());
                            } else if (ResManager.getLanguage() == ResManager.SC) {
                                fhsiIndexNameList.set(i, fhsiIndexList.get(i).getScName());
                            } else {
                                fhsiIndexNameList.set(i, fhsiIndexList.get(i).getEnName());
                            }
                        }
                        for (int i = 0; i < allIndexList.size(); i++) {
                            if (ResManager.getLanguage() == ResManager.TC) {
                                localAndFutureIndexNameList.set(i, allIndexList.get(i).getTcName());
                            } else if (ResManager.getLanguage() == ResManager.SC) {
                                localAndFutureIndexNameList.set(i, allIndexList.get(i).getScName());
                            } else {
                                // localAndFutureIndexNameList.set(i, allIndexList.get(i).getShowCode());
                                localAndFutureIndexNameList.set(i, allIndexList.get(i).getEnName());
                            }
                        }
                    } else {
                        Map<String, String> codeNameMap = new HashMap<String, String>();
                        if (ResManager.getLanguage() == ResManager.TC) {
                            for (int i = 0; i < allIndexList.size(); i++) {
                                codeNameMap.put(allIndexList.get(i).getCode(), allIndexList.get(i).getTcName());
                            }
                        } else if (ResManager.getLanguage() == ResManager.SC) {
                            for (int i = 0; i < allIndexList.size(); i++) {
                                codeNameMap.put(allIndexList.get(i).getCode(), allIndexList.get(i).getScName());
                            }
                        } else {
                            for (int i = 0; i < allIndexList.size(); i++) {
                                codeNameMap.put(allIndexList.get(i).getCode(), allIndexList.get(i).getShowCode());
                            }
                        }
                        for (int i = 0; i < localIndexCodeList.size(); i++) {
                            localIndexNameList.set(i, codeNameMap.get(localIndexCodeList.get(i)));
                        }
                        for (int i = 0; i < localAndFutureIndexCodeList.size(); i++) {
                            localAndFutureIndexNameList.set(i, codeNameMap.get(localAndFutureIndexCodeList.get(i)));
                        }

                        for (int i = 0; i < view2_0_1_codeVector.size(); i++) {
                            view2_0_1_NameVector.set(i, codeNameMap.get(view2_0_1_codeVector.get(i)));
                        }
                        // view2_0_1_turnoverTipLabel.setText(ResManager.getText("IndexBarScreen.bottomLeftTurnoverTip"));

                    }
                    String futureCode = getNameFromCode(CookieManager.getValue(StaticConst.COOKIE_INDEXBAR_FUTURECODE));
                    String indexCode01 = getNameFromCode(CookieManager
                            .getValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE01));
                    String indexCode02 = getNameFromCode(CookieManager
                            .getValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE02));

                    int futureCodePos = fhsiIndexNameList.indexOf(futureCode);
                    int indexCode01Pos = localIndexNameList.indexOf(indexCode01);
                    int indexCode02Pos = localAndFutureIndexNameList.indexOf(indexCode02);
                    if (futureCodePos == -1) {
                        futureCodePos = 0;
                        CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_FUTURECODE, fhsiIndexCodeList
                                .get(futureCodePos));
                    }
                    if (indexCode01Pos == -1) {
                        indexCode01Pos = 0;
                        if (!getFutureRight()) {
                            indexCode01Pos = 1;
                        }
                        CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE01, localIndexCodeList
                                .get(indexCode01Pos));
                    }
                    if (indexCode02Pos == -1) {
                        indexCode02Pos = 1;
                        if (!getFutureRight()) {
                            indexCode02Pos = 2;
                        }
                        CookieManager.setValue(StaticConst.COOKIE_INDEXBAR_INDEXCODE02, localAndFutureIndexCodeList
                                .get(indexCode02Pos));
                    }

                    if (!getFutureRight()) {
                        String view2_0_code = CookieManager.getValue(view2_0_1_code_CookieKey);
                        int view2_0_codeIndex = view2_0_1_codeVector.indexOf(view2_0_code);
                        if (view2_0_codeIndex == -1) {
                            view2_0_codeIndex = 0;
                            CookieManager.setValue(view2_0_1_code_CookieKey, view2_0_1_codeVector
                                    .get(view2_0_codeIndex));
                        }
                        view2_0_1_indexComboBox.setSelectedIndex(view2_0_codeIndex);
                    }

                    for (int i = 0; i < globalndexList.size(); i++) {
                        if (ResManager.getLanguage() == ResManager.TC) {
                            globalndexNameList.set(i, globalndexList.get(i).getTcName());
                        } else if (ResManager.getLanguage() == ResManager.SC) {
                            globalndexNameList.set(i, globalndexList.get(i).getScName());
                        } else {
                            globalndexNameList.set(i, globalndexList.get(i).getEnName());
                        }
                    }

                    if (localIndexComboBox.getItemCount() > indexCode01Pos) {
                        localIndexComboBox.setSelectedIndex(indexCode01Pos);
                    }
                    if (localAndFutureIndexComboBox.getItemCount() > indexCode02Pos) {
                        localAndFutureIndexComboBox.setSelectedIndex(indexCode02Pos);
                    }
                    if (futureIndexPanel.getFutureIndexComboBox().getItemCount() > futureCodePos) {
                        futureIndexPanel.getFutureIndexComboBox().setSelectedIndex(futureCodePos);
                    }

                    if (globalIndexPanelList != null)
                        for (int i = 0; i < globalIndexPanelList.size(); i++) {
                            GlobalIndexPanel panel = (GlobalIndexPanel) globalIndexPanelList.get(i);
                            panel.setName(globalndexNameList.get(i));
                        }

                    dataAccess.requestFixedData();
                    dataAccess.requestFutureIndexData();
                    dataAccess.requestLocalIndexData();
                    dataAccess.requestLocalOrFutureIndexData();
                    localIndexPanelChange();
                    localAndFutureIndexPanelChange();
                }
            }
        });
    }

    public IndexBarDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(IndexBarDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public void setCommandController(CommandController commandController) {
        super.setCommandController(commandController);

        fixedDataScreen.setCommandController(commandController);
        localIndexDataScreen.setCommandController(commandController);
        futureIndexDataScreen.setCommandController(commandController);
        localOrFutureIndexDataScreen.setCommandController(commandController);
        AHFTStatusProvider.setCommandController(commandController);
    }

}
