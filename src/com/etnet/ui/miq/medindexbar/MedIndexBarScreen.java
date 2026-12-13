package com.etnet.ui.miq.medindexbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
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
import com.etnet.ui.mainwindowbar.indexbar.IndexBarScreen;
import com.etnet.ui.mainwindowbar.indexbar.NominalLabel;
import com.etnet.ui.mainwindowbar.indexbar.RotatePanel;
import com.etnet.ui.mainwindowbar.indexbar.Componet.DefaultScreen;
import com.etnet.ui.mainwindowbar.indexbar.bean.IndexBarDataAccess;
import com.etnet.ui.mainwindowbar.indexbar.bean.IndexInfo;
import com.etnet.ui.mainwindowbar.indexbar.childPanel.FutureIndexPanel;
import com.etnet.ui.mainwindowbar.indexbar.childPanel.GlobalIndexPanel;
import com.etnet.ui.mainwindowbar.indexbar.childPanel.MarketTurnoverPanel;
import com.etnet.ui.mainwindowbar.indexbar.childPanel.UpDownBarPanel;
import com.etnet.ui.translog.Util;

public class MedIndexBarScreen extends Screen {

    // Edited By Kenneth, For AHFT v6.9
    int cIndex = -1;
    int lIndex = -1;

    int AHFTStatus = 0;
    // boolean initTesting = false;
    Screen AHFTStatusProvider = AHFTStatusScreenProvider();

    private DefaultScreen AHFTStatusScreenProvider() {
        DefaultScreen result = new DefaultScreen() {
            String code = null;

            List<String> fields;
            {
                fields = new ArrayList<String>(1);
                fields.add(ResManager.getFieldID("AHFTMktStatus"));
            }

            public void active(String code) {
                this.code = code;
                clearRequest();
                requestData();
            }

            public void inactive() {
                clearRequest();
            }

            public void clearRequest() {
                CommandController commandController = MedIndexBarScreen.this.getCommandController();
                if ((commandController == null) || (this.code == null) || (this.code.trim().length() == 0)) {
                    return;
                }
                commandController.unSubscribeCode(this.code, fields, this);
            }

            public void requestData() {
                CommandController commandController = MedIndexBarScreen.this.getCommandController();
                if ((commandController == null) || (this.code == null) || (this.code.trim().length() == 0)) {
                    return;
                }
                commandController.subscribeCode(this.code, fields, this);
            }

            public void update(DataStruct dataStruct) {
                try {
                    QuoteQueue queue = (QuoteQueue) dataStruct;
                    QuoteStruct struct = queue.getStruct(0);
                    // System.out.println("CODE:"+ struct.getCode());
                    Map<String, Object> resultMap = struct.getFieldValueMap();
                    Object value = resultMap.get(ResManager.getFieldID("AHFTMktStatus"));
                    if (value != null) {
                        AHFTStatus = Integer.parseInt((String) value);
                        // System.out.println("AHFTStatus: " + AHFTStatus);
                        cFutureChange();
                        lFutureChange();
                    }
                } catch (Exception e) {
                    System.out.println("MedIndexBarScreen - AHFTStatusScreenProvider update - e: " + e.getMessage());
                }

            }
        };
        return result;
    }

    //
    // public void changeCodeForTesting() {
    // if (!initTesting) {
    // boolean abc = false;
    // if ((fhsiIndexCodeList != null) && (fhsiIndexCodeList.size() == 8)) {
    // if ((localAndFutureIndexCodeList != null) && (localAndFutureIndexCodeList.size() == 23)) {
    // if ((localIndexCodeList != null) && (localIndexCodeList.size() == 23)) {
    // for (int i = 0; i < fhsiIndexCodeList.size(); i++) {
    // if ((i == 2) || (i == 3) || (i == 6) || (i == 7)) {
    // String tempString = fhsiIndexCodeList.get(i);
    // tempString = tempString.replace('I', '1');
    // tempString = fhsiIndexCodeList.get(i) + "|" + tempString;
    // fhsiIndexCodeList.remove(i);
    // fhsiIndexCodeList.add(i, tempString);
    // }
    // }
    // for (int i = 0; i < localAndFutureIndexCodeList.size(); i++) {
    // if ((i == 17) || (i == 18) || (i == 21) || (i == 22)) {
    // String tempString = localAndFutureIndexCodeList.get(i);
    // tempString = tempString.replace('I', '1');
    // tempString = localAndFutureIndexCodeList.get(i) + "|" + tempString;
    // localAndFutureIndexCodeList.remove(i);
    // localAndFutureIndexCodeList.add(i, tempString);
    // }
    // }
    // for (int i = 0; i < localIndexCodeList.size(); i++) {
    // if ((i == 17) || (i == 18) || (i == 21) || (i == 22)) {
    // String tempString = localIndexCodeList.get(i);
    // tempString = tempString.replace('I', '1');
    // tempString = localIndexCodeList.get(i) + "|" + tempString;
    // localIndexCodeList.remove(i);
    // localIndexCodeList.add(i, tempString);
    // }
    // }
    // initTesting = true;
    // }
    // }
    // }
    // } else {
    // return;
    // }
    // }

    public void checkIndexList() {
        printList(localIndexCodeList, "localIndexCodeList");
        printList(localIndexNameList, "localIndexNameList");
        printList(localAndFutureIndexCodeList, "localAndFutureIndexCodeList");
        printList(localAndFutureIndexNameList, "localAndFutureIndexNameList");

    }

    public void printList(List list, String listName) {
        if (list == null)
            return;
        for (int i = 0; i < list.size(); i++) {
            System.out.println(listName + ".get(" + i + "): " + "'" + list.get(i) + "'");
        }
    }

    public void cFutureChange() {
        // System.out.println("before");
        // checkIndexList();
        // changeCodeForTesting();
        // System.out.println("hello");
        // System.out.println("after");
        // checkIndexList();

        if (cIndex == -1) {
            return;
        }
        if (localIndexComboBox.getSelectedIndex() != cIndex) {
            localIndexComboBox.setSelectedIndex(cIndex);
        }
        String tempString = localIndexCodeList.get(cIndex);
        if (tempString.contains("|")) {
            try {
                clearLocalIndex();
                String temp1 = tempString.substring(0, tempString.indexOf("|"));
                String temp2 = tempString.substring(tempString.indexOf("|") + 1);
                if (AHFTStatus % 2 != 1) {
                    dataAccess.setLocalIndexCode(temp1);
                } else {
                    dataAccess.setLocalIndexCode(temp2);
                }

                String[] code = localIndexNameList.get(cIndex).split(ResManager.getText("IndexBarScreen.AHFT.regex"));
                String delStr = ResManager.getText("IndexBarScreen.AHFT.DelString");
                localIndexNameLabel.setText(code[AHFTStatus % 2].replace(delStr, ""));

            } catch (Exception e) {
                System.out.println("Error! MedIndexBarScreen - cFutureChange()");
            }
        } else {
            clearLocalIndex();
            dataAccess.setLocalIndexCode(localIndexCodeList.get(cIndex));
            localIndexNameLabel.setText(localIndexNameList.get(cIndex));
        }
    }

    public void lFutureChange() {
        // changeCodeForTesting();
        if (lIndex == -1) {
            return;
        }
        if (localAndFutureIndexComboBox.getSelectedIndex() != lIndex) {
            localAndFutureIndexComboBox.setSelectedIndex(lIndex);
        }
        String tempString = localAndFutureIndexCodeList.get(lIndex);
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

                String[] code = localAndFutureIndexNameList.get(lIndex)
                        .split(ResManager.getText("IndexBarScreen.AHFT.regex"));

                String delStr = ResManager.getText("IndexBarScreen.AHFT.DelString");
                localAndFutureIndexNameLabel.setText(code[AHFTStatus % 2].replace(delStr, ""));

            } catch (Exception e) {
                System.out.println("Error! MedIndexBarScreen - lFutureChange()" + e.getMessage());
            }
        } else {
            clearLocalOrFutureIndex();
            dataAccess.setLocalOrFutureIndexCode(localAndFutureIndexCodeList.get(lIndex));
            localAndFutureIndexNameLabel.setText(localAndFutureIndexNameList.get(lIndex));

        }
    }

    // End Edited

    public MedIndexBarScreen() {
        createGUI();
        setColor();
        setFont();
        setText();
    }

    public void createGUI() {
        JPanel volumePanel = new JPanel();

        final double BW = 600d;
        TableLayout thisLayout = new TableLayout(new double[][] { { 140 / BW, 182 / BW, 175 / BW, TableLayout.FILL },
                { TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(hsiPanel, "0, 0");
        this.add(localIndexPanel, "1, 0");
        this.add(localAndFutureIndexPanel, "2, 0");
        this.add(volumePanel, "3, 0");

        // double width = 990;
        // double height = 43;
        // double[][] size = { { 452 / width, 1, 307 / width, 1, TableLayout.FILL }, { 21 / height, 1, TableLayout.FILL
        // } };
        // this.setLayout(new TableLayout(size));
        //
        // this.add(hsiPanel, "0,0");
        // this.add(separator, "1,0,1,2");
        // this.add(localIndexPanel, "2,0");
        // this.add(separator1, "3,0,3,2");
        // this.add(upDownBarPanelRotatePanel, "4,0");
        // this.add(futureIndexPanel, "0,2");
        // this.add(localAndFutureIndexPanel, "2,2");
        // this.add(globalIndexPanel, "4,2");
        // this.add(separator2, "0,1,4,1");

        rollPanel.setOpaque(false);
        rollPanel.setSleepTime(5000);
        upDownBarPanelRotatePanel.setOpaque(true);
        upDownBarPanelRotatePanel.setSleepTime(10000);

        localIndexComboBox.setPopupWidth(180, 2);
        localAndFutureIndexComboBox.setPopupWidth(180, 2);

        {
            double panelWidth = 140d;// 452;
            double[][] panelSize = {
                    { 29 / panelWidth, 3 / panelWidth, 63 / panelWidth, 1 / panelWidth, TableLayout.FILL },
                    { TableLayout.FILL } };
            hsiPanel.setLayout(new TableLayout(panelSize));
            hsiPanel.add(hsiTextLabel, "0,0");
            hsiPanel.add(hsiNominalLabel, "2,0");
            hsiPanel.add(hsiChangeLabel, "4,0");
            // hsiPanel.add(aoiTurnoverTextLabel, "5,0");
            // hsiPanel.add(aoiTurnoverLabel, "6,0");

            hsiTextLabel.setPreString(" ");

            hsiTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            hsiChangeLabel.setHorizontalAlignment(SwingConstants.CENTER);
            aoiTurnoverTextLabel.setHorizontalAlignment(SwingConstants.LEFT);
            aoiTurnoverLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            volumePanel.setLayout(new TableLayout(
                    new double[][] { { 45 / 96d, TableLayout.FILL }, { TableLayout.FILL } }));

            volumePanel.add(aoiTurnoverTextLabel, "0,0");
            // volumePanel.add(aoiTurnoverLabel, "1,0");
            volumePanel.add(aoiTurnoverPanel, "1,0"); // Modified by Stephen for
            // Yi Unit

            // Layout for aoiTurnover separately
            // double[][] laylout4AoiTurnover = {{TableLayout.FILL, 18}, {
            // TableLayout.FILL } };
            double[][] laylout4AoiTurnover = { { TableLayout.FILL, 15 }, { TableLayout.FILL } };
            aoiTurnoverPanel.setLayout(new TableLayout(laylout4AoiTurnover));
            aoiTurnoverPanel.add(this.aoiTurnoverLabel, "0,0");
            aoiTurnoverPanel.add(this.aoiTurnoverUnit, "1,0");
            this.aoiTurnoverUnit.setHorizontalAlignment(SwingConstants.LEFT);

            volumePanel.setOpaque(false);
        }
        {
            double panelWidth = 182;
            double[][] panelSize = {
                    { 58 / panelWidth, 3 / panelWidth, TableLayout.FILL, 1 / panelWidth, 43 / panelWidth,
                            0 / panelWidth, 15 / panelWidth }, { TableLayout.FILL } };
            localIndexPanel.setLayout(new TableLayout(panelSize));
            localIndexPanel.add(localIndexNameLabel, "0,0");
            localIndexPanel.add(localIndexNominalLabel, "2,0");
            localIndexPanel.add(localIndexChangeLabel, "4,0");
            // localIndexPanel.add(localIndexComboBox, "5,0");
            localIndexPanel.add(localIndexComboBox, "6, 0, C, C");

            localIndexNameLabel.setPreString(" ");
            localIndexNameLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            localIndexChangeLabel.setHorizontalAlignment(SwingConstants.CENTER);
            localIndexNominalLabel.setNominalHorizontalAlignment(SwingConstants.RIGHT);
        }
        {
            warrentMTPanel.setMarketTurnoverType(MarketTurnoverPanel.WARRENTTYPE);
            cbbcMTPanel.setMarketTurnoverType(MarketTurnoverPanel.CBBCTYPE);

            List<RollComponent> upDownPanelList = new ArrayList();
            upDownPanelList.add(upDownBarPanel);
            upDownPanelList.add(warrentMTPanel);
            upDownPanelList.add(cbbcMTPanel);

            upDownBarPanelRotatePanel.setPanelList(upDownPanelList);
        }

        {
            double panelWidth = 182;
            double[][] panelSize = {
                    { 58 / panelWidth, 3 / panelWidth, TableLayout.FILL, 1 / panelWidth, 43 / panelWidth,
                            0 / panelWidth, 15 / panelWidth }, { TableLayout.FILL } };
            localAndFutureIndexPanel.setLayout(new TableLayout(panelSize));
            localAndFutureIndexPanel.add(localAndFutureIndexNameLabel, "0,0");
            localAndFutureIndexPanel.add(localAndFutureIndexNominalLabel, "2,0");
            localAndFutureIndexPanel.add(localAndFutureIndexChangeLabel, "4,0");
            // localAndFutureIndexPanel.add(localAndFutureIndexComboBox, "5,0");
            localAndFutureIndexPanel.add(localAndFutureIndexComboBox, "6, 0, C, C");

            localAndFutureIndexNameLabel.setPreString(" ");
            localAndFutureIndexNameLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            localAndFutureIndexChangeLabel.setHorizontalAlignment(SwingConstants.CENTER);
            localAndFutureIndexNominalLabel.setNominalHorizontalAlignment(SwingConstants.RIGHT);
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
                    int index = localIndexComboBox.getSelectedIndex();
                    // Edited By Kenneth, For AHFT v6.9
                    cIndex = index;
                    cFutureChange();
                    // End Edited
                    CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE01, localIndexCodeList
                            .get(index));
                }
            }
        });
        futureIndexPanel.getFutureIndexComboBox().addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = futureIndexPanel.getFutureIndexComboBox().getSelectedIndex();
                    futureIndexPanel.clear();
                    dataAccess.setFutureUnderlyingCode(futureUnderlyingCodeList.get(index));
                    dataAccess.setFutureIndexCode(fhsiIndexCodeList.get(index));
                    futureIndexPanel.getFutureIndexNameLabel().setText(fhsiIndexNameList.get(index));
                    CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_FUTURECODE, fhsiIndexCodeList
                            .get(index));
                }
            }
        });
        localAndFutureIndexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = localAndFutureIndexComboBox.getSelectedIndex();
                    // Edited By Kenneth, For AHFT v6.9
                    lIndex = index;
                    lFutureChange();
                    // End Edited
                    CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE02,
                                           localAndFutureIndexCodeList.get(index));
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
                CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_RORATE, (rollPanel.isFixed() ? "1" : "0"));
            }

            public void mouseEntered(MouseEvent e) {
                rotateImgLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                rotateImgLabel.setCursor(Cursor.getDefaultCursor());
            }
        });
    }

    IndexBarDataAccess dataAccess = new IndexBarDataAccess();

    JPanel hsiPanel = new JPanel();
    JPanel localIndexPanel = new JPanel();
    RotatePanel upDownBarPanelRotatePanel = new RotatePanel();
    UpDownBarPanel upDownBarPanel = new UpDownBarPanel();
    MarketTurnoverPanel warrentMTPanel = new MarketTurnoverPanel();
    MarketTurnoverPanel cbbcMTPanel = new MarketTurnoverPanel();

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
    JSeparator separator2 = new JSeparator(JSeparator.HORIZONTAL);

    private final IQLabel hsiTextLabel = new IQLabel();
    private final NominalLabel hsiNominalLabel = new NominalLabel();
    // private ChangeLabel hsiChangeLabel = new ChangeLabel();
    private final IQLabel hsiChangeLabel = new IQLabel();
    private final IQLabel aoiTurnoverTextLabel = new IQLabel();

    // private IQLabel aoiTurnoverLabel = new IQLabel();
    private final JPanel aoiTurnoverPanel = new JPanel();
    private final IQLabel aoiTurnoverLabel = new IQLabel(); // there should be
    // layout separately
    // for it. and
    // override
    // the refresh function
    private final IQLabel aoiTurnoverUnit = new IQLabel();

    private final IQLabel localIndexNameLabel = new IQLabel();
    private final NominalLabel localIndexNominalLabel = new NominalLabel();
    // private ChangeLabel localIndexChangeLabel = new ChangeLabel();
    private final IQLabel localIndexChangeLabel = new IQLabel();
    private final SteppedComboBox localIndexComboBox = new SteppedComboBox();

    // private IQLabel futureIndexNameLabel = new IQLabel();
    // private IQLabel futureIndexNominalLabel = new IQLabel();
    // private ChangeLabel futureIndexChangeLabel = new ChangeLabel();
    // private IQLabel premTextLabel = new IQLabel();
    // private IQLabel premLabel = new IQLabel();
    // private IQLabel futureIndexQuantityTextLabel = new IQLabel();
    // private IQLabel futureIndexQuantityLabel = new IQLabel();
    // private IQLabel quantityLabel = new IQLabel();
    // private SteppedComboBox futureIndexComboBox = new SteppedComboBox();

    private final IQLabel localAndFutureIndexNameLabel = new IQLabel();
    private final NominalLabel localAndFutureIndexNominalLabel = new NominalLabel();
    // private ChangeLabel localAndFutureIndexChangeLabel = new ChangeLabel();
    private final IQLabel localAndFutureIndexChangeLabel = new IQLabel();
    private final SteppedComboBox localAndFutureIndexComboBox = new SteppedComboBox();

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
            dataAccess.setFutureIndexDataScreen(null);
            dataAccess.setLocalOrFutureIndexDataScreen(localOrFutureIndexDataScreen);
            futureUnderlyingCodeList = new Vector<String>();
            Thread t = new Thread(new Runnable() {
                public void run() {
                    while (localIndexList == null || fhsiIndexList == null || futureUnderlyingCodeList == null
                            || localIndexList.size() == 0 || fhsiIndexList.size() == 0
                            || futureUnderlyingCodeList.size() == 0) {
                        try {
                            Thread.sleep(500);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        localIndexList = Util.getCeiBarList();
                        fhsiIndexList = Util.getFhsiBarList();
                        // localIndexNameList = new Vector<String>();
                        // localIndexCodeList = new Vector<String>();
                        fhsiIndexCodeList = new Vector<String>();
                        // futureUnderlyingCodeList = new Vector<String>();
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

                    globalndexList = Util.getGlobalBarList();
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
                    localAndFutureIndexComboBoxModel = new DefaultComboBoxModel(localAndFutureIndexNameList);

                    if (getFutureRight()) {
                        localIndexCodeList.addAll(fhsiIndexCodeList);
                        localIndexNameList.addAll(fhsiIndexNameList);
                        localAndFutureIndexCodeList.addAll(fhsiIndexCodeList);
                        localAndFutureIndexNameList.addAll(fhsiIndexNameList);
                    }

                    localIndexComboBoxModel = new DefaultComboBoxModel(localIndexNameList);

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
                    String futureCode = CookieManager.getValue(cPrefix + StaticConst.COOKIE_INDEXBAR_FUTURECODE);
                    String indexCode01 = CookieManager.getValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE01);
                    String indexCode02 = CookieManager.getValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE02);
                    int futureCodePos = fhsiIndexCodeList.indexOf(futureCode);
                    int indexCode01Pos = localIndexCodeList.indexOf(indexCode01);
                    int indexCode02Pos = localAndFutureIndexCodeList.indexOf(indexCode02);
                    if (futureCodePos == -1) {
                        futureCodePos = 0;
                        CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_FUTURECODE, fhsiIndexCodeList
                                .get(futureCodePos));
                    }
                    if (indexCode01Pos == -1) {
                        indexCode01Pos = 0;
                        if (getFutureRight()) {
                            indexCode01Pos = localIndexCodeList.indexOf(fhsiIndexCodeList.get(0));
                        }
                        CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE01, localIndexCodeList
                                .get(indexCode01Pos));
                    }
                    if (indexCode02Pos == -1) {
                        indexCode02Pos = 1;
                        if (getFutureRight()) {
                            indexCode02Pos = 0;
                        }
                        CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE02,
                                               localAndFutureIndexCodeList.get(indexCode02Pos));
                    }
                    final int futureCodeIdx = futureCodePos;
                    final int indexCode01Idx = indexCode01Pos;
                    final int indexCode02Idx = indexCode02Pos;
                    // final boolean isRorate = rorate;

                    if (fhsiIndexCodeList.size() > futureCodeIdx) {
                        dataAccess.setFutureUnderlyingCode(futureUnderlyingCodeList.get(futureCodeIdx));
                        dataAccess.setFutureIndexCode(fhsiIndexCodeList.get(futureCodeIdx));
                    }

                    dataAccess.setGlobalIndexCodeList(globalndexCodeList);

                    // SwingUtilities.invokeLater(new Runnable() {
                    // public void run() {
                    localIndexComboBox.setModel(localIndexComboBoxModel);
                    futureIndexPanel.getFutureIndexComboBox().setModel(futureIndexComboBoxModel);
                    localAndFutureIndexComboBox.setModel(localAndFutureIndexComboBoxModel);

                    if (futureIndexPanel.getFutureIndexComboBox().getItemCount() > futureCodePos) {
                        futureIndexPanel.getFutureIndexComboBox().setSelectedIndex(futureCodePos);
                    }
                    if (localIndexCodeList.size() > indexCode01Idx) {
                        cIndex = indexCode01Idx;
                        cFutureChange();
                    }
                    if (localAndFutureIndexCodeList.size() > indexCode02Idx) {
                        lIndex = indexCode02Idx;
                        lFutureChange();
                    }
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
                    hsiNominalLabel.setNominalStr(getTrimString((String) hsiInfo
                            .getShowValue(StaticConst.FIELDID_NOMINAL), ","));
                }
                if (hsiInfo.fieldChange(StaticConst.FIELDID_CHANGE)) {
                    // hsiChangeLabel.setChangeStr((String) hsiInfo.getShowValue(StaticConst.FIELDID_CHANGE));
                    hsiChangeLabel.setText((String) hsiInfo.getShowValue(StaticConst.FIELDID_CHANGE));
                    hsiNominalLabel.setChange((Double) hsiInfo.getValue(StaticConst.FIELDID_CHANGE));
                }
                // if (hsiInfo.fieldChange(StaticConst.FIELDID_PERCHANGE)) {
                // hsiChangeLabel.setPerChangeStr((String) hsiInfo.getShowValue(StaticConst.FIELDID_PERCHANGE));
                // }
            }
            IndexInfo aoiInfo = dataAccess.getData(dataAccess.getAoiCode());
            if (aoiInfo != null) {
                if (aoiInfo.fieldChange(StaticConst.FIELDID_TURNOVER)) {
                    // aoiTurnoverLabel.setText((String)
                    // aoiInfo.getShowValue(StaticConst.FIELDID_TURNOVER));
                    Object value = aoiInfo.getValue(StaticConst.FIELDID_TURNOVER);
                    String[] str = null;
                    if (value instanceof Long) {
                        str = com.etnet.ui.util.Formatter.formatMIQLongWithUnit(ResManager.getLanguage(), (Long) value);
                        if (Parameters.isTestIndex) {
                            str[0] = "9999";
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
                            aoiTurnoverLabel.setText(str[0] + str[1]);
                            aoiTurnoverUnit.setText("");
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
                    if (("").equals(localIndexInfo.getShowValue(StaticConst.FIELDID_NOMINAL))) {
                        localIndexNominalLabel.clear();
                    } else {
                        localIndexNominalLabel.setNominalStr(getTrimString((String) localIndexInfo
                                .getShowValue(StaticConst.FIELDID_NOMINAL), ","));
                        if (Parameters.isTestIndex) {
                            localIndexNominalLabel.setNominalStr("99,999.99");
                        }
                    }
                }
                if (localIndexInfo.fieldChange(StaticConst.FIELDID_CHANGE)) {
                    if ("".equals(localIndexInfo.getValue(StaticConst.FIELDID_CHANGE))) {
                        localIndexChangeLabel.setText("");
                        localIndexNominalLabel.setChange(null);
                    } else {
                        localIndexChangeLabel
                        // .setChangeStr((String) localIndexInfo.getShowValue(StaticConst.FIELDID_CHANGE));
                                .setText((String) localIndexInfo.getShowValue(StaticConst.FIELDID_CHANGE));
                        if (Parameters.isTestIndex) {
                            localIndexChangeLabel.setText("-9999.99");
                        }
                        localIndexNominalLabel.setChange((Double) localIndexInfo.getValue(StaticConst.FIELDID_CHANGE));
                    }

                }
                // if (localIndexInfo.fieldChange(StaticConst.FIELDID_PERCHANGE)) {
                // localIndexChangeLabel.setPerChangeStr((String) localIndexInfo
                // .getShowValue(StaticConst.FIELDID_PERCHANGE));
                // }
            }
        }
    };

    public void clearLocalIndex() {
        localIndexNominalLabel.clear();
        // localIndexChangeLabel.clear();
        localIndexChangeLabel.setText("");
    }

    Screen localOrFutureIndexDataScreen = new DefaultScreen() {
        public void update(DataStruct dataStruct) {
            dataAccess.updateData((QuoteQueue) dataStruct);
            IndexInfo localOrFutureIndexInfo = dataAccess.getData(dataAccess.getLocalOrFutureIndexCode());
            if (localOrFutureIndexInfo != null) {
                if (localOrFutureIndexInfo.fieldChange(StaticConst.FIELDID_NOMINAL)) {
                    if ("".equals(localOrFutureIndexInfo.getShowValue(StaticConst.FIELDID_NOMINAL))) {
                        localAndFutureIndexNominalLabel.clear();
                    } else {

                        localAndFutureIndexNominalLabel.setNominalStr(getTrimString((String) localOrFutureIndexInfo
                                .getShowValue(StaticConst.FIELDID_NOMINAL), ","));
                        if (Parameters.isTestIndex) {
                            localAndFutureIndexNominalLabel.setNominalStr("99,999.99");
                        }
                    }
                }
                if (localOrFutureIndexInfo.fieldChange(StaticConst.FIELDID_CHANGE)) {
                    // localAndFutureIndexChangeLabel.setChangeStr((String) localOrFutureIndexInfo
                    // .getShowValue(StaticConst.FIELDID_CHANGE));
                    if ("".equals(localOrFutureIndexInfo.getShowValue(StaticConst.FIELDID_CHANGE))) {
                        localAndFutureIndexChangeLabel.setText("");
                        localAndFutureIndexNominalLabel.setChange(null);
                    } else {

                        localAndFutureIndexChangeLabel.setText((String) localOrFutureIndexInfo
                                .getShowValue(StaticConst.FIELDID_CHANGE));
                        localAndFutureIndexNominalLabel.setChange((Double) localOrFutureIndexInfo
                                .getValue(StaticConst.FIELDID_CHANGE));
                        if (Parameters.isTestIndex) {
                            localAndFutureIndexChangeLabel.setText("-9999.99");
                            localAndFutureIndexNominalLabel.setChange(9999.99);
                        }
                    }
                }
                // if (localOrFutureIndexInfo.fieldChange(StaticConst.FIELDID_PERCHANGE)) {
                // localAndFutureIndexChangeLabel.setPerChangeStr((String) localOrFutureIndexInfo
                // .getShowValue(StaticConst.FIELDID_PERCHANGE));
                // }
            }
        }
    };

    public static String getTrimString(String nominalStr, String trimStr) {
        String value = null;
        if (nominalStr != null && !nominalStr.equals("")) {
            int length = nominalStr.length();
            StringBuffer strTemp = new StringBuffer();
            int index = nominalStr.indexOf(trimStr);
            if (index != -1) {
                strTemp.append(nominalStr.substring(0, index)).append(nominalStr.substring(index + 1, length));
                nominalStr = getTrimString(strTemp.toString(), trimStr);
            }
            value = nominalStr;
        }
        return value;
    }

    public void clearLocalOrFutureIndex() {
        localAndFutureIndexNominalLabel.clear();
        // localAndFutureIndexChangeLabel.clear();
        localAndFutureIndexChangeLabel.setText("");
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
    }

    public void inactive() {
        this.setActive(false);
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
        hsiNominalLabel.setUpImage(ResManager.getIcon(StaticConst.ICON_ARROW_UP));
        hsiNominalLabel.setDownImage(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN));
        localIndexNominalLabel.setColor();
        localIndexNominalLabel.setUpImage(ResManager.getIcon(StaticConst.ICON_ARROW_UP));
        localIndexNominalLabel.setDownImage(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN));
        localAndFutureIndexNominalLabel.setColor();
        localAndFutureIndexNominalLabel.setUpImage(ResManager.getIcon(StaticConst.ICON_ARROW_UP));
        localAndFutureIndexNominalLabel.setDownImage(ResManager.getIcon(StaticConst.ICON_ARROW_DOWN));
        upDownBarPanel.setColor();
        warrentMTPanel.setColor();
        cbbcMTPanel.setColor();

        futureIndexPanel.setColor();

        // hsiChangeLabel.setColor();
        // localIndexChangeLabel.setColor();
        //
        // localAndFutureIndexChangeLabel.setColor();
        hsiChangeLabel.setForeground(ResManager.getColor("IndexBarScreen.TextColor"));
        localIndexChangeLabel.setForeground(ResManager.getColor("IndexBarScreen.TextColor"));

        localAndFutureIndexChangeLabel.setForeground(ResManager.getColor("IndexBarScreen.TextColor"));

        if (globalIndexPanelList != null)
            for (int i = 0; i < globalIndexPanelList.size(); i++) {
                GlobalIndexPanel panel = (GlobalIndexPanel) globalIndexPanelList.get(i);
                panel.setColor();
            }
    }

    public void setFont() {
        Font numberFont = ResManager.getFont("IndexBarNumber");
        numberFont = new Font(numberFont.getName(), numberFont.getStyle(), 11);
        Font wordFont = ResManager.getFont("IndexBarText");
        wordFont = new Font(wordFont.getName(), wordFont.getStyle(), 11);

        localAndFutureIndexNameLabel.setBaseFont(wordFont);
        localAndFutureIndexNominalLabel.setBaseFont(numberFont);
        localAndFutureIndexChangeLabel.setBaseFont(numberFont);
        localAndFutureIndexComboBox.setBaseFont(wordFont);

        hsiTextLabel.setBaseFont(wordFont);
        hsiNominalLabel.setBaseFont(numberFont);
        hsiChangeLabel.setBaseFont(numberFont);
        aoiTurnoverTextLabel.setBaseFont(wordFont);
        aoiTurnoverLabel.setBaseFont(numberFont);
        aoiTurnoverUnit.setBaseFont(wordFont);

        localIndexNameLabel.setBaseFont(wordFont);
        localIndexNominalLabel.setBaseFont(numberFont);
        localIndexChangeLabel.setBaseFont(numberFont);
        localIndexComboBox.setBaseFont(wordFont);

        upDownBarPanel.setFont();
        warrentMTPanel.setFont();
        cbbcMTPanel.setFont();
        futureIndexPanel.setFont();

        if (globalIndexPanelList != null)
            for (int i = 0; i < globalIndexPanelList.size(); i++) {
                GlobalIndexPanel panel = (GlobalIndexPanel) globalIndexPanelList.get(i);
                panel.setFont();
            }
    }

    private final String cPrefix = "M";

    public void setText() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                hsiTextLabel.setText(ResManager.getText("IndexBarScreen.HSI"));
                aoiTurnoverTextLabel.setText(ResManager.getText("IndexBarScreen.MT"));

                upDownBarPanel.setText();
                warrentMTPanel.setText();
                cbbcMTPanel.setText();

                futureIndexPanel.setText();

                if (dataInitDone) {
                    dataAccess.closeConnection();
                    List<IndexBaseInfo> allIndexList = new ArrayList<IndexBaseInfo>();
                    allIndexList.addAll(localIndexList);
                    allIndexList.addAll(fhsiIndexList);

                    String futureCode = CookieManager.getValue(cPrefix + StaticConst.COOKIE_INDEXBAR_FUTURECODE);
                    String indexCode01 = CookieManager.getValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE01);
                    String indexCode02 = CookieManager.getValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE02);
                    int futureCodePos = fhsiIndexCodeList.indexOf(futureCode);
                    int indexCode01Pos = localIndexCodeList.indexOf(indexCode01);
                    int indexCode02Pos = localAndFutureIndexCodeList.indexOf(indexCode02);
                    if (futureCodePos == -1) {
                        futureCodePos = 0;
                        CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_FUTURECODE, fhsiIndexCodeList
                                .get(futureCodePos));
                    }
                    if (indexCode01Pos == -1) {
                        indexCode01Pos = 0;
                        indexCode01Pos = 0;
                        if (getFutureRight()) {
                            indexCode01Pos = localIndexCodeList.indexOf(fhsiIndexCodeList.get(0));
                        }
                        CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE01, localIndexCodeList
                                .get(indexCode01Pos));
                    }
                    if (indexCode02Pos == -1) {
                        indexCode02Pos = 1;
                        if (getFutureRight()) {
                            indexCode02Pos = 0;
                        }
                        CookieManager.setValue(cPrefix + StaticConst.COOKIE_INDEXBAR_INDEXCODE02,
                                               localAndFutureIndexCodeList.get(indexCode02Pos));
                    }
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
                                fhsiIndexNameList.set(i, fhsiIndexList.get(i).getCode());
                            }
                        }
                        for (int i = 0; i < allIndexList.size(); i++) {
                            if (ResManager.getLanguage() == ResManager.TC) {
                                localAndFutureIndexNameList.set(i, allIndexList.get(i).getTcName());
                            } else if (ResManager.getLanguage() == ResManager.SC) {
                                localAndFutureIndexNameList.set(i, allIndexList.get(i).getScName());
                            } else {
                                localAndFutureIndexNameList.set(i, allIndexList.get(i).getEnName());
                            }
                        }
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
        // futureIndexDataScreen.setCommandController(commandController);
        localOrFutureIndexDataScreen.setCommandController(commandController);
    }

}
