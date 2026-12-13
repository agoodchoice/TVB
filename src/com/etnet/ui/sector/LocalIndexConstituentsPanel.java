package com.etnet.ui.sector;

import info.clearthought.layout.UnResizableTableLayout;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import com.etnet.client.AccessRightController;
import com.etnet.client.IQController;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.IndexBaseInfo;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ashare.sector.screen.ShHkSectorScreen;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTable;

public class LocalIndexConstituentsPanel extends InnerPanel implements OutterPanel {
    // SectorScreen screen;
    boolean isActive = false;

    private IndexInfoPanel indexInfoPanel;

    private JPanel tablePanel = new JPanel(new UnResizableTableLayout(new double[][] { { UnResizableTableLayout.FILL },
            { UnResizableTableLayout.FILL } }));

    public SortTablePanel currSortTablePanel;
    private List<IndexBaseInfo> infoList;

    public static String LOCAL_INDEX_CONS = "local_index_cons";
    public static String LOCAL_INDEX_CONS_ASHARE = "local_index_cons_ashare";
    private String indexConsType = LOCAL_INDEX_CONS;

    public static String ASHARE_DEFAULT_CODE = "CSI.000010";
    double autoResizeRatio = IQController.monitorRatio;
    IQTable sortTable = new IQTable();

    public LocalIndexConstituentsPanel(Screen screen) {
        this.screen = screen;
        if (screen instanceof ShHkSectorScreen) {
            indexConsType = LOCAL_INDEX_CONS_ASHARE;
        }
        this.createGUI();
        this.dataInit();
    }

    public void createGUI() {
        double[][] size = { { UnResizableTableLayout.FILL }, { 33 * autoResizeRatio, UnResizableTableLayout.FILL } };
        this.setLayout(new UnResizableTableLayout(size));
        indexInfoPanel = new IndexInfoPanel(indexConsType);
        currSortTablePanel = new SortTablePanel(indexConsType);
        indexInfoPanel.setOutterPanel(this);
        currSortTablePanel.setOutterPanel(this);

        tablePanel.add(currSortTablePanel, "0, 0");

        this.add(indexInfoPanel, "0,0");
        this.add(tablePanel, "0,1");
    }

    private void dataInit() {
        if (indexConsType.equals(LOCAL_INDEX_CONS_ASHARE)) {
            infoList = new ArrayList<IndexBaseInfo>();
            // infoList = DataLoadScreen.getScreenList(DataLoadScreen.ShHkSectorIndexList_ScreenList);
            List SH_List = null;
            List SZ_List = null;
            if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                SH_List = DataLoadScreen.getScreenList(DataLoadScreen.SectorSHIndexList_ScreenList);
                if (SH_List != null) {
                    infoList.addAll(SH_List);
                }
            }

            if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                SZ_List = DataLoadScreen.getScreenList(DataLoadScreen.SectorSZIndexList_ScreenList);
                if (SZ_List != null) {
                    infoList.addAll(SZ_List);
                }
            }

            // req ID: SZ is 16 and SH is 14
            if (AccessRightController.getInstance().isHaveSHShareAccessRight() && SH_List != null) {
                currSortTablePanel.setReqNo("14");
            } else if (AccessRightController.getInstance().isHaveSZShareAccessRight() && SZ_List != null) {
                currSortTablePanel.setReqNo("16");
            }

            // currSortTablePanel.setReqNo("14");
        } else {
            infoList = DataLoadScreen.getScreenList(DataLoadScreen.SectorIndexList_ScreenList);
            currSortTablePanel.setReqNo("3");
        }
        if (infoList != null && infoList.size() > 0) {
            indexInfoPanel.setCode(infoList.get(0).getCode());
            currSortTablePanel.setQueryStr(infoList.get(0).getCode());
        }

    }

    public void switchTablePanel(int idx) {
        int order = 0;
        boolean isAsc = false;

        if (currSortTablePanel != null) {
            if (currSortTablePanel.isActive) {
                currSortTablePanel.setActive(false);
                currSortTablePanel.getModel().setDataRow(0);
                order = currSortTablePanel.getDataAccess().getOrder();
                isAsc = currSortTablePanel.getDataAccess().isAsc();
            }
        }

        currSortTablePanel.setQueryStr(infoList.get(idx).getCode());

        // SH SZ
        if (indexConsType.equals(LOCAL_INDEX_CONS_ASHARE)) {
            if (AccessRightController.getInstance().isHaveSHShareAccessRight()) {
                List<IndexBaseInfo> list = DataLoadScreen.getScreenList(DataLoadScreen.SectorSHIndexList_ScreenList);
                if (idx < list.size()) {
                    currSortTablePanel.setReqNo("14");
                } else {
                    currSortTablePanel.setReqNo("16");
                }
            } else if (AccessRightController.getInstance().isHaveSZShareAccessRight()) {
                currSortTablePanel.setReqNo("16");
            }
        }

        if (currSortTablePanel != null) {
            currSortTablePanel.getDataAccess().setOrder(order);
            currSortTablePanel.getDataAccess().setAsc(isAsc);
            currSortTablePanel.setCacheRecordDefaultNumber();
            currSortTablePanel.setActive(true);
        }

        tablePanel.validate();
        tablePanel.repaint();
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        if (obj != null) {
            indexInfoPanel.update(obj);
            currSortTablePanel.update(obj);
        }
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(SectorScreen screen) {
        this.screen = screen;
    }

    public boolean isActive() {
        return isActive;
    }

    public void changeCode(String code) {
        if ("HSI".equals(code)) {
            indexInfoPanel.getIndexComboBox().setSelectedIndex(0);
        } else if ("CEI".equals(code)) {
            indexInfoPanel.getIndexComboBox().setSelectedIndex(1);
        } else if ("CCI".equals(code)) {
            indexInfoPanel.getIndexComboBox().setSelectedIndex(2);
        } else if ("MLH".equals(code)) {
            indexInfoPanel.getIndexComboBox().setSelectedIndex(3);
        }
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (infoList != null && infoList.size() > 0) {
                indexInfoPanel.setActive(isActive);
                currSortTablePanel.setActive(isActive);
            }
            indexInfoPanel.requestFocusInWindow();
        }
    }

    public void setColor() {
        indexInfoPanel.setColor();
        currSortTablePanel.setColor();
    }

    public void setFont() {
        indexInfoPanel.setFont();
        currSortTablePanel.setFont();
        sortTable.setRatio(autoResizeRatio);
    }

    public void setText() {
        indexInfoPanel.setText();
        currSortTablePanel.setText();
    }

    public void setFocus() {
        indexInfoPanel.getIndexComboBox().requestFocusInWindow();
    }
}
