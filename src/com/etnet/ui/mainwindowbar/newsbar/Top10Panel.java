package com.etnet.ui.mainwindowbar.newsbar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.SortStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.RollComponent;
import com.etnet.ui.mainwindowbar.indexbar.Componet.DefaultScreen;
import com.etnet.ui.mainwindowbar.newsbar.bean.PriceTickerDataAccess;
import com.etnet.ui.mainwindowbar.newsbar.bean.StockInfo;
import com.etnet.ui.translog.Util;

public class Top10Panel extends InnerPanel implements RollComponent, Observer {

    public Top10Panel() {
        createGUI();
    }

    PriceTickerDataAccess dataAccess = new PriceTickerDataAccess();

    // IQLabel titleLabel = new IQLabel();
    StockPanel[] panelList;

    public PriceTickerDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(PriceTickerDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    int baseComponentWidth;
    int baseComponentHeight = 25;
    int componentWidth;
    int componentHeight;
    public static int titleWidth = 150;
    int startSpace = 210;
    int endSpace = 10;

    int stockLabelWidth = (int) StockPanel.panelWidth;

    public void createGUI() {
        this.setOpaque(false);
        layoutPanel();
    }

    private boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                dataAccess.requestCode();
                CommandController commandController = CommandController.getInstance();
                commandController.addObserver(this);
            } else {
                CommandController commandController = CommandController.getInstance();
                commandController.deleteObserver(this);
                dataAccess.closeConnection();
                this.setBounds(0, 0, 0, 0);
            }
        }
    }

    public void refresh() {
        for (int i = 0; i < dataAccess.getDataLength(); i++) {
            StockInfo info = dataAccess.getData(i);
            if (info != null) {
                StockPanel panel = panelList[i];
                if (info.fieldChange(StaticConst.FIELDID_NAMETCHI)
                        || (info.getShowValue(StaticConst.FIELDID_NAMETCHI) != null && panel.getName() == null)) {
                    panel.setName((String) info.getShowValue(StaticConst.FIELDID_NAMETCHI));
                }
                if (info.fieldChange(StaticConst.FIELDID_NOMINAL)) {
                    panel.setNominal((String) info.getShowValue(StaticConst.FIELDID_NOMINAL));
                }
                if (info.fieldChange(StaticConst.FIELDID_CHANGE)) {
                    panel.setChange((String) info.getShowValue(StaticConst.FIELDID_CHANGE));
                }
                if (info.fieldChange(StaticConst.FIELDID_PERCHANGE)) {
                    panel.setPerChange((String) info.getShowValue(StaticConst.FIELDID_PERCHANGE));
                }
            }
        }
    }

    public void layoutPanel() {
        if (dataAccess.getDataLength() >= 0) {
            this.removeAll();
            double[][] size = calculateSize(dataAccess.getDataLength());
            this.setLayout(new TableLayout(size));
            // this.add(titleLabel, "0,0");
            panelList = new StockPanel[dataAccess.getDataLength()];
            for (int i = 0; i < dataAccess.getDataLength(); i++) {
                StockPanel panel = null;
                if (panelList[i] == null) {
                    panel = new StockPanel();
                    panelList[i] = panel;
                } else {
                    panel = panelList[i];
                    panel.clear();
                }
                StockInfo info = dataAccess.getData(i);
                if (info != null) {
                    panel.setCode((String) info.getShowValue(StaticConst.FIELDID_CODE));
                    if (info.getValue(StaticConst.FIELDID_NAMETCHI) != null && panel.getName() == null) {
                        panel.setName((String) info.getShowValue(StaticConst.FIELDID_NAMETCHI));
                    }
                    if (info.getValue(StaticConst.FIELDID_NOMINAL) != null) {
                        panel.setNominal((String) info.getShowValue(StaticConst.FIELDID_NOMINAL));
                    }
                    if (info.getValue(StaticConst.FIELDID_CHANGE) != null) {
                        panel.setChange((String) info.getShowValue(StaticConst.FIELDID_CHANGE));
                    }
                    if (info.getValue(StaticConst.FIELDID_PERCHANGE) != null) {
                        panel.setPerChange((String) info.getShowValue(StaticConst.FIELDID_PERCHANGE));
                    }
                }
                this.add(panel, (i + 1) + ",0");

            }
        }
    }

    public void setScreen(Screen screen) {
        dataAccess.setScreen(this.screen);
        this.screen.setCommandController(screen.getCommandController());
    }

    public double[][] calculateSize(int length) {
        if (length == 0) {
            length = 1;
        }
        baseComponentWidth = startSpace + stockLabelWidth * length + endSpace;
        componentWidth = (int) Math.rint(baseComponentWidth * xratio);
        double[] sizeA = new double[length + 2];
        sizeA[0] = (double) startSpace / baseComponentWidth;
        double temp = (double) stockLabelWidth / baseComponentWidth;
        for (int i = 1; i < sizeA.length; i++) {
            sizeA[i] = temp;
        }
        sizeA[sizeA.length - 1] = (double) endSpace / baseComponentWidth;
        // System.out.println("sizeA:" + Arrays.toString(sizeA));
        return new double[][] { sizeA, { TableLayout.FILL } };
    }

    public static void main(String[] args) {
        Top10Panel p = new Top10Panel();
        p.setOpaque(true);
        p.setBackground(Color.BLACK);
        p.setType(PriceTickerDataAccess.TOP10GAINERS_STOCK);
        Util.testPanel(p, (int) p.getComponentWidth(), 25);
    }

    DefaultScreen screen = new DefaultScreen() {
        public void update(DataStruct obj) {
            if (obj instanceof SortStruct) {
                if (dataAccess.getDataLength() < 10 || !Top10Panel.this.isShow()) {
                    SortStruct struct = (SortStruct) obj;
                    List[] retArray = dataAccess.updateCode(struct);
                    // System.out.println(" type: " + dataAccess.getType() + "  code: " + struct.getList());
                    // System.out.println("panel.isShow():" + Top10Panel.this.isShow());
                    // if (retArray[0].size() != 0 || retArray[1].size() != 0)
                    layoutPanel();
                    dataAccess.requestStock(retArray);
                }
            } else if (obj instanceof QuoteQueue) {
                QuoteQueue queue = (QuoteQueue) obj;
                if (queue.size() >= 1) {
                    dataAccess.updateData(queue);
                    refresh();
                }
            }
        }
    };

    /**
     * If it's portfolio type , you must have set the portCode before this function
     * 
     * @param type
     */
    public void setType(String type) {
        dataAccess.setType(type);
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
    }

    public int getComponentWidth() {
        return componentWidth;
    }

    public void setComponentWidth(int componentWidth) {
        this.componentWidth = componentWidth;
    }

    public int getComponentHeight() {
        return componentHeight;
    }

    public void setComponentHeight(int componentHeight) {
        this.componentHeight = componentHeight;
    }

    double ratio = 1.0;
    double xratio = 1.0;
    double yratio = 1.0;

    public double getXratio() {
        return xratio;
    }

    public void setXratio(double xratio) {
        this.xratio = xratio;
        componentWidth = (int) Math.rint(baseComponentWidth * xratio);
    }

    public double getYratio() {
        return yratio;
    }

    public void setYratio(double yratio) {
        this.yratio = yratio;
        componentHeight = (int) Math.rint(baseComponentHeight * yratio);
    }

    public double getRatio() {
        return ratio;
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }

    public String getTitle() {
        return dataAccess.getTitle();
    }

    // public int getPortCode() {
    // return dataAccess.getPortCode();
    // }

    public void setPortCode(int portCode) {
        dataAccess.setPortCode(portCode);
    }

    boolean isShow = false;

    public boolean isShow() {
        return isShow;
    }

    PriceTickerPanel priceTickerPanel;

    public void setShow(boolean isShow) {
        if (isShow != this.isShow) {
            this.isShow = isShow;
            // if (!isShow) {
            // if (priceTickerPanel != null) {
            priceTickerPanel.changeTitle();
            // }
            // }
        }
    }

    public PriceTickerPanel getPriceTickerPanel() {
        return priceTickerPanel;
    }

    public void setPriceTickerPanel(PriceTickerPanel priceTickerPanel) {
        this.priceTickerPanel = priceTickerPanel;
    }

    public void setColor() {
        if (panelList != null) {
            for (int i = 0; i < panelList.length; i++) {
                if (panelList[i] != null) {
                    panelList[i].setColor();
                }
            }
        }
    }

    public void setFont() {
        if (panelList != null) {
            for (int i = 0; i < panelList.length; i++) {
                if (panelList[i] != null) {
                    panelList[i].setFont();
                }
            }
        }
    }

    public void setText() {
    }

    public void update(Observable o, Object arg) {
        dataAccess.requestCode();
    }
}
