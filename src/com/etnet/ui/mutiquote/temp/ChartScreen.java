package com.etnet.ui.mutiquote.temp;

import info.clearthought.layout.TableLayout;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.JTextField;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.ETChartPanel;
import com.etnet.ui.chart.IQChartScreen;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.translog.Util;

public class ChartScreen extends PluginScreen {
    IQChartScreen lb = null;
    ChartQuoteHeaderPanel header;
    TableLayout thisLayout;
    premChart prem = null;
    String currentcode;
    public Set<String> fieldSet = new HashSet<String>();
    private int viewType;

    public ChartScreen(IQViewPortControlBar controlBar, int viewType, boolean enableLock) {
        this.controlBar = controlBar;
        this.viewType = viewType;
        if (viewType == IQChartScreen.VIEW_TYPE_HALF_HORIZONTAL) {
            viewType = IQChartScreen.VIEW_TYPE_QUARTER;
            header = new ChartQuoteHeaderPanel(this, controlBar, enableLock, 890);
        } else {
            header = new ChartQuoteHeaderPanel(this, controlBar, enableLock, 445);
        }
        lb = IQChartScreen.createView(viewType);
        if (viewType == IQChartScreen.VIEW_TYPE_QUARTER) {
            lb.setDefaultFid("I5S2", ETChartPanel.TYPE_5_MIN);
        } else
            lb.setDefaultFid("I100", ETChartPanel.TYPE_DAILY);
        // lb.setHorizontalAlignment(SwingConstants.CENTER);

        /* layout */
        thisLayout = new TableLayout(new double[][] { { TableLayout.FILL, 0 }, { 41 / 296d, TableLayout.FILL } });
        if (viewType == IQChartScreen.VIEW_TYPE_HALF_VERTICAL) {
            thisLayout.setRow(0, 40 / 588d);
        }
        this.setLayout(thisLayout);
        this.add(header, "0, 0, 1, 0");
        this.add(lb, "0, 1");

        fieldSet.add("1");
        fieldSet.add("2");
        fieldSet.add("3");
        fieldSet.add("4");
        fieldSet.add(ResManager.getFieldID("prefixGBName"));
        setCdSearchJPanel(header.cdSearchJPanel);
    }

    public void keyPressed(int key) {
        lb.keyPressed(key);
    }

    @Override
    public void changeSecCode(String newCode) {
        newCode = Util.getDisCode(newCode);
        changeSH_VIEW_TYPE_HALF_HORIZONTALLayout(newCode);
        handelHeaderBgColor(newCode);
        final String sendcode = newCode;
        if (currentcode != null && !"".equalsIgnoreCase(currentcode))
            this.commandController.unSubscribeCode(Util.formatAShareCode(currentcode), new Vector<String>(fieldSet),
                                                   ChartScreen.this);
        header.changeSecCode(newCode);
        Thread t1 = new Thread(new Runnable() {
            public void run() {
                commandController.subscribeCode(Util.formatAShareCode(sendcode), new Vector<String>(fieldSet),
                                                ChartScreen.this);
            }
        });
        t1.start();
        this.saveSecCode(newCode);
        if (lb != null) {
            if (lb.getCommandController() == null)
                lb.setCommandController(commandController);
            lb.changeCode(newCode, 0, 0);
        }
        currentcode = newCode;
    }

    private void changeSH_VIEW_TYPE_HALF_HORIZONTALLayout(String newCode) {
        if (viewType == IQChartScreen.VIEW_TYPE_HALF_HORIZONTAL) {
            boolean isAshare = StaticDataController.isAShareCode(newCode);
            boolean isAshareCode = StaticDataController.isAShareCode(currentcode);
            if (isAshare && !isAshareCode) {
                thisLayout.setColumn(0, TableLayout.FILL);
                thisLayout.setColumn(1, 0);
            } else if (!isAshare && (isAshareCode || currentcode == null || currentcode.equals(""))) {
                thisLayout.setColumn(0, 1 / 2d);
                thisLayout.setColumn(1, 1 / 2d);
            }
        }
    }

    private void handelHeaderBgColor(String newCode) {
        boolean isAshare = StaticDataController.isAShareCode(newCode);
        boolean isAshareCode = StaticDataController.isAShareCode(currentcode);
        if (isAshare && !isAshareCode) {
            header.setBackground(ResManager.getColor("SHHongKong.HeaderColor"));
        } else if (!isAshare && (isAshareCode || currentcode == null || currentcode.equals(""))) {
            header.setBackground(ResManager.getColor("TitleBarBGColor"));
        }
    }

    @Override
    public void setColor() {
        if (lb != null)
            lb.setColor();
        if (prem != null) {
            prem.setColor();
        }
    }

    @Override
    public void setFont() {
        if (lb != null)
            lb.setFont();
        if (prem != null) {
            prem.setFont();
        }
    }

    @Override
    public void setText() {
        if (lb != null)
            lb.setText();
        if (prem != null) {
            prem.setText();
        }
    }

    @Override
    public void active(String code) {
        code = Util.getDisCode(code);
        handelHeaderBgColor(code);
        currentcode = code;
        final String sendcode = code;
        header.changeSecCode(code);
        Thread t1 = new Thread(new Runnable() {
            public void run() {
                commandController.subscribeCode(Util.formatAShareCode(sendcode), new Vector<String>(fieldSet),
                                                ChartScreen.this);
            }
        });
        t1.start();
        if (lb != null) {
            lb.setCommandController(this.commandController);
            lb.active(code);
        }
        if (prem != null) {
            String indexcode = "HSIS.HSI";
            String futurecode = "HSI";
            String currentmonth;
            String nextmonth;
            List<String> monthList = StaticDataController.getFutureMonth("HSI");
            if (monthList != null) {
                Collections.sort(monthList);
                currentmonth = monthList.get(0);
                nextmonth = monthList.get(1);
                prem.changeCodeAndMonth(indexcode, futurecode, currentmonth, true);
            }
        }
    }

    @Override
    public void clearData() {
    }

    @Override
    public void inactive() {
        this.commandController.unSubscribeCode(Util.formatAShareCode(currentcode), new Vector<String>(fieldSet),
                                               ChartScreen.this);
        if (lb != null)
            lb.inactive();
        if (prem != null) {
            prem.inacive();
        }
    }

    @Override
    public void update(DataStruct dataStruct) {
        if (dataStruct == null)
            return;
        if (prem != null) {
            prem.update(dataStruct);
        }
        if (dataStruct instanceof QuoteQueue && header != null) {
            QuoteQueue queue = (QuoteQueue) dataStruct;
            QuoteStruct struct = queue.getStruct(0);
            Map<String, Object> map = struct.getFieldValueMap();
            Object value1 = map.get(ResManager.getFieldID("code"));
            Object value2 = map.get(ResManager.getFieldID("nameTChi"));
            Object value3 = map.get(ResManager.getFieldID("nameSChi"));
            Object value4 = map.get(ResManager.getFieldID("nameEng"));
            Object value5 = map.get(ResManager.getFieldID("prefixGBName"));
            if (value1 != null) {
                header.refresh(ResManager.getFieldID("code"), value1);
            }
            if (value2 != null) {
                header.refresh(ResManager.getFieldID("nameTChi"), value2);
            }
            if (value3 != null) {
                header.refresh(ResManager.getFieldID("nameSChi"), value3);
            }
            if (value4 != null) {
                header.refresh(ResManager.getFieldID("nameEng"), value4);
            }
            if (value5 != null) {
                header.refresh(ResManager.getFieldID("prefixGBName"), value5);
            }

        }
    }

    @Override
    public IQTextField getSecCodeInputTextField() {
        return header.getTextField();
    }

    @Override
    public void destroy() {
        header.setScreen(null);
        header.removeAll();
        header.cdSearchJPanel.destory();
        header = null;
        lb.destroy();
        this.removeAll();
    }

    @Override
    public void setLocked(boolean isLocked) {
        super.setLocked(isLocked);
        getSecCodeInputTextField().setEnabled(!isLocked);
        if (isLocked) {
            getSecCodeInputTextField().setText("");
            this.changeSecCode(MutiQuoteScreen.getMainControlSecCode());
        }
    }

    @Override
    public void setFocus() {
        getSecCodeInputTextField().requestFocusInWindow();
    }

    public static ChartScreen getVerticalViewInstance(IQViewPortControlBar bar) {
        ChartScreen result = new ChartScreen(bar, IQChartScreen.VIEW_TYPE_HALF_VERTICAL, true);

        return result;
    }

    public static ChartScreen getHorizontalViewInstance(IQViewPortControlBar bar) {
        ChartScreen result = new ChartScreen(bar, IQChartScreen.VIEW_TYPE_HALF_HORIZONTAL, true);
        result.prem = new premChart();
        result.prem.setColor();
        result.prem.setText();
        result.prem.setFont();
        result.prem.setScreen(result);
        result.thisLayout.setColumn(0, 1 / 2d);
        result.thisLayout.setColumn(1, 1 / 2d);
        result.add(result.prem, "1, 1");

        return result;
    }

    public static ChartScreen getQuarterViewInstance(IQViewPortControlBar bar) {
        ChartScreen result = new ChartScreen(bar, IQChartScreen.VIEW_TYPE_QUARTER, true);
        return result;
    }

    public JTextField getTextField() {
        return this.header.getTextField();
    }

    public ChartQuoteHeaderPanel getChartQuoteHeaderPanel() {
        return this.header;
    }
}
