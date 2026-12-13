package com.etnet.ui.monitorlist.multi;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.translog.Util;

import info.clearthought.layout.TableLayout;

public class MonitorListMultiScreen extends PluginScreen {
    private ContentPanel contentPanel;
    private boolean isWarrant = true;
    private int viewType = IQViewPort.QUARTER_VIEW_PORT;
    private static List<MonitorListMultiScreen> screenList = new ArrayList<MonitorListMultiScreen>();

    public static void notifyUpdateStar(MonitorListMultiScreen notifyFromScreen) {
        if ((screenList != null) && (screenList.size() > 0)) {
            for (MonitorListMultiScreen screen : screenList) {
                if (screen != notifyFromScreen) {
                    if (screen.isWarrant == notifyFromScreen.isWarrant) {
                        screen.getContentPanel().getTablePanel().updateWhoelTable();
                    }
                }
            }
        }
    }

    public MonitorListMultiScreen(IQViewPortControlBar controlBar, int viewType, boolean isWarrant) {
        this.controlBar = controlBar;
        this.viewType = viewType;
        this.isWarrant = isWarrant;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        screenList.add(this);
    }

    private void createGUI() {
        contentPanel = new ContentPanel(this, isWarrant, viewType);
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(contentPanel, "0, 0");
    }

    public IQViewPortControlBar getControllBar() {
        return this.controlBar;
    }

    public ContentPanel getContentPanel() {
        return contentPanel;
    }

    @Override
    public void active(String code) {
        if (!isActive()) {
            this.setActive(true);

            if (isLocked) {
                this.changeSecCode(MutiQuoteScreen.getMainControlSecCode());
            } else {
                this.changeSecCode(code);
            }
        }
    }

    @Override
    public void inactive() {
        if (isActive()) {
            contentPanel.inactive();
            this.setActive(false);
        }
    }

    @Override
    public void clearData() {
        contentPanel.clearData();
    }

    @Override
    public void update(DataStruct dataStruct) {
        if (!isActive()) {
            return;
        }

        final DataStruct obj = dataStruct;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (isActive()) {
                    contentPanel.update(obj);
                }
            }
        });
    }

    @Override
    public void changeSecCode(String newCode) {
        if (!isActive()) {
            return;
        }

        if ((newCode == null) || (newCode.trim().equals(""))) {
            return;
        }
        newCode = Util.getDisCode(newCode);
        boolean isUnderly = false;
        if (!Util.validateCode(newCode)) {
            isUnderly = contentPanel.getTitlePanel().isUnderlyCode(newCode);
            if (!isUnderly) {
                return;
            }
        }

        int secType = Util.getSecType(newCode);
        String code = newCode;
        if (!StaticDataController.isAShareCode(newCode)) {
            code = Util.codeTrim(newCode);
        }
        if ((!isUnderly) && (secType != DataLoadScreen.SEC_TYPE_STOCK)) {
            code = StaticDataController.getUnderlyingCode(code);
        }

        // if (code.equalsIgnoreCase(contentPanel.getCode()))
        // {
        // return;
        // }
        //
        // if ((secType == DataLoadScreen.SEC_TYPE_WARR) || (secType == DataLoadScreen.SEC_TYPE_CBBC))
        // {
        // contentPanel.getTablePanel().getDataAccess().setCbbcWarCode(code);
        // }

        if ((secType == DataLoadScreen.SEC_TYPE_WARR) || (secType == DataLoadScreen.SEC_TYPE_CBBC)) {
            contentPanel.getTablePanel().getDataAccess().setCbbcWarCode(newCode);
        }

        // if ((secType == DataLoadScreen.SEC_TYPE_STOCK) || this.isSameType(secType))
        {
            contentPanel.changeSecCode(code);
            this.saveSecCode(code);
            contentPanel.getTablePanel().initCol();
        }
    }

    private boolean isSameType(int secType) {
        if (isWarrant) {
            return secType == DataLoadScreen.SEC_TYPE_WARR;
        } else {
            return secType == DataLoadScreen.SEC_TYPE_CBBC;
        }
    }

    public void windowDeIconified() {
        this.setFocus();
    }

    @Override
    public void setColor() {
        contentPanel.setColor();
        contentPanel.setColor();
    }

    @Override
    public void setFont() {
        //contentPanel.setFont();
        contentPanel.setFont();
    }

    @Override
    public void setText() {
        //contentPanel.setText();
        contentPanel.setText();
    }

    @Override
    public void destroy() {
        screenList.remove(this);
        contentPanel.destory();
        contentPanel = null;
        this.removeAll();
    }

    public void setFocus() {
        contentPanel.getTitlePanel().getTextField().requestFocusInWindow();
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL: {
            contentPanel.switchDisplayType();
            break;
        }
        case ScreenAction.KEY_ADD: {
            contentPanel.getTablePanel().getScrollPanel().scroll(SwingConstants.VERTICAL, 1);
            break;
        }
        case ScreenAction.KEY_SUBTRANT: {
            contentPanel.getTablePanel().getScrollPanel().scroll(SwingConstants.VERTICAL, -1);
            break;
        }
        case ScreenAction.KEY_LEFT: {
            contentPanel.getTablePanel().getScrollPanel().scroll(SwingConstants.HORIZONTAL, -1);
            break;
        }
        case ScreenAction.KEY_RIGHT: {
            contentPanel.getTablePanel().getScrollPanel().scroll(SwingConstants.HORIZONTAL, 1);
            break;
        }
        default:
            break;
        }
    }

    public boolean isNeedSetDefaultFocus() {
        return true;
    }

    @Override
    public JTextField getSecCodeInputTextField() {
        return contentPanel.getTitlePanel().getTextField();
    }

    public void setLocked(boolean isLocked) {
        super.setLocked(isLocked);
        contentPanel.getTitlePanel().getComboBox().setEnabled(!isLocked);

        if (isLocked) {
            this.changeSecCode(MutiQuoteScreen.getMainControlSecCode());
        }
    }

    public JTextField getTextField() {
        return getContentPanel().getTitlePanel().getTextField();
    };
}
