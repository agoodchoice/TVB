package com.etnet.ui.futures.options;

import info.clearthought.layout.TableLayout;

import java.util.List;
import java.util.Vector;

import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.QuoteQueue;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.futures.options.bean.OptionsDataAccess;
import com.etnet.ui.translog.Util;

public class OptionsScreen extends Screen {

    private OptionsTablePanel tablePanel = new OptionsTablePanel(this);
    private OptionsTopPanel topPanel = new OptionsTopPanel(this);
    private OptionsDataAccess dataAccess = new OptionsDataAccess();
    int type = 1;

    public OptionsScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_OPTIONS;
        createGUI();
        dataInit();
    }

    public void createGUI() {
        double height = 593;
        double[][] size = { { TableLayout.FILL }, { 38 / height, 555 / height } };
        this.setLayout(new TableLayout(size));

        this.add(topPanel, "0,0");
        this.add(tablePanel, "0,1");
    }

    public void changeOptionCode() {
        getDataAccess().closeDataRequest(OptionsScreen.this);
        tablePanel.clearData();
//        SwingUtilities.invokeLater(new Runnable() {
//            public void run() {
                tablePanel.refresh(topPanel.getModeCode());
                // tablePanel.refresh();
//            }
//        });
        
        getDataAccess().setCode(getTopPanel().getOptionCode());
        String code = getTopPanel().getOptionCode();
        List<String> monthList = Util.getOptionMonth(code);
        if (monthList != null) {
            topPanel.setMonthList(monthList);
            if (topPanel.getMonthCode() != null && !topPanel.getMonthCode().equals("")) {
                getDataAccess().setMonth(topPanel.getMonthCode());
                getDataAccess().requestData(this);
            }
        }
        if (!getTopPanel().isDataInitDone())
            return;
        topPanel.setSelectedItem();
        // topPanel.getFocus(1);
    }

    public void changeMode() {
        getDataAccess().closeDataRequest(this);
        tablePanel.clearData();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                tablePanel.refresh(topPanel.getModeCode());
                // tablePanel.refresh();
            }
        });
        getDataAccess().setMode(topPanel.getModeCode());
        getDataAccess().requestData(this);
    }

    public void changeMonth() {
        tablePanel.clearData();
        getDataAccess().closeDataRequest(this);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                tablePanel.refresh(topPanel.getModeCode());
                // tablePanel.refresh();
            }
        });
        getDataAccess().setMonth(topPanel.getMonthCode());
        getDataAccess().requestData(this);
    }

    public void dataInit() {
        tablePanel.setDataAccess(getDataAccess());
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                getTopPanel().dataInit();
                changeOptionCode();
            } else {
                getDataAccess().closeDataRequest(this);
                tablePanel.clearData();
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
        if (dataStruct != null && dataStruct instanceof QuoteQueue) {
            try {
                tablePanel.update(dataStruct);
            } catch (Exception e) {
                // e.printStackTrace();
            }
        }
    }

    public void clearData() {
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void setColor() {
        topPanel.setColor();
        tablePanel.setColor();
    }

    public void setFont() {
        topPanel.setFont();
        tablePanel.setFont();
    }

    public void setText() {
        topPanel.setText();
        tablePanel.setText();
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public static void main(String[] args) {
        Util.testPanel(new OptionsScreen(null), 890, 593);
    }

    public OptionsDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(OptionsDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public OptionsTopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(OptionsTopPanel topPanel) {
        this.topPanel = topPanel;
    }

    @Override
    public void keyPressed(int key) {
        int typeTemp = 1;
        switch (key) {
        case ScreenAction.KEY_DIVIDE:
            if (type == 1) {
                typeTemp = 2;
            } else if (type == 2) {
                typeTemp = 3;
            } else if (type == 3) {
                typeTemp = 1;
            } else {
                typeTemp = 1;
            }
            type = typeTemp;
            topPanel.getFocus(typeTemp);
            break;
        case ScreenAction.KEY_ADD:
            tablePanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
            break;
        case ScreenAction.KEY_SUBTRANT:
            tablePanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
            break;
        default:
            break;
        }
    }

    @Override
    public void setFocus() {
        super.setFocus();
        topPanel.getFocus(1);
    }

    public JTextField getTextField() {
        return getTopPanel().getTextField();
    };
}
