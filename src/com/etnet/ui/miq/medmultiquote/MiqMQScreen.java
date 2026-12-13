package com.etnet.ui.miq.medmultiquote;

import info.clearthought.layout.TableLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.cookie.MiqMQScreenCookieObj;

public class MiqMQScreen extends Screen {
    static final int DIVIDER_SIZE = 3;
    public static final int LEFT_TOP = 0;
    public static final int RIGHT_TOP = 1;
    public static final int LEFT_BOTTOM = 2;
    public static final int RIGHT_BOTTOM = 3;

    List<MedQuarterQuoteScreen> screenList = new ArrayList<MedQuarterQuoteScreen>();
    private boolean hasInited = false;
    private MiqMQScreenCookieObj cookieObj = new MiqMQScreenCookieObj();

    public MiqMQScreen(Integer ID) {
        super(ID);
        cookieObj.readCookie();
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void createGUI() {
        TableLayout layout = new TableLayout(new double[][] { { 0.5, MiqMQScreen.DIVIDER_SIZE, 0.5 },
                { 0.5, MiqMQScreen.DIVIDER_SIZE, 0.5 } });
        this.setLayout(layout);
        for (int i = 0; i < 4; i++) {
            screenList.add(new MedQuarterQuoteScreen(this, i));
        }

        int idx = 0;
        this.add(screenList.get(idx++), "0, 0");
        this.add(screenList.get(idx++), "2, 0");
        this.add(screenList.get(idx++), "0, 2");
        this.add(screenList.get(idx++), "2, 2");
    }

    @Override
    public void update(DataStruct dataStruct) {
        // do nothing here
    }

    @Override
    public void setCommandController(CommandController commandController) {
        this.commandController = commandController;
        if ((screenList != null) && (screenList.size() > 0)) {
            for (Screen screen : screenList) {
                screen.setCommandController(commandController);
            }
        }
    }

    @Override
    public void active(Map<Object, Object> linkInfoMap) {
        if ((screenList != null) && (screenList.size() > 0)) {
            String code = null;
            for (MedQuarterQuoteScreen screen : screenList) {
                code = hasInited ? null : cookieObj.getCode(screen.getViewPortPosition());
                screen.active(code);
                // screen.active("5");
            }
        }

        if (!hasInited) {
            hasInited = true;
        }
    }

    @Override
    public void inactive() {
        if ((screenList != null) && (screenList.size() > 0)) {
            for (Screen screen : screenList) {
                screen.inactive();
            }
        }
    }

    @Override
    public boolean isBelongToFIQ() {
        return false;
    }

    @Override
    public void keyPressed(int key) {
        // TODO Auto-generated method stub
    }

    @Override
    public void setColor() {
        this.setBackground(ResManager.getColor("MutiQuoteScreen.GridLineColor"));
        if ((screenList != null) && (screenList.size() > 0)) {
            for (Screen screen : screenList) {
                screen.setColor();
            }
        }
    }

    @Override
    public void setFont() {
        if ((screenList != null) && (screenList.size() > 0)) {
            for (Screen screen : screenList) {
                screen.setFont();
            }
        }
    }

    @Override
    public void setText() {
        if ((screenList != null) && (screenList.size() > 0)) {
            for (Screen screen : screenList) {
                screen.setText();
            }
        }
    }

    @Override
    public void setFocus() {
        screenList.get(0).setFocus();
    }

    public MiqMQScreenCookieObj getCookieObj() {
        return cookieObj;
    }

    public void setCookieObj(MiqMQScreenCookieObj cookieObj) {
        this.cookieObj = cookieObj;
    }
}
