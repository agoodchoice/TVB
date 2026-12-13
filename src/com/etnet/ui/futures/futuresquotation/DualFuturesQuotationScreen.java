package com.etnet.ui.futures.futuresquotation;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.util.Vector;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.StaticConst;
import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.MainWindow;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;

public class DualFuturesQuotationScreen extends Screen {
    MainWindow mainWindow;
    SingleFuturesQuotationScreen topScreen;
    SingleFuturesQuotationScreen bottomScreen;
    boolean flag = true;

    AHFTStatusScreen newAHFTStatusProvider = new AHFTStatusScreen() {
        public void AHFTStatusChanged(int AHFTStatus) {
            changeAfhtStatus();
        }
    };

    public void changeAfhtStatus() {
        topScreen.changeAfhtStatus();
        bottomScreen.changeAfhtStatus();
    }

    public DualFuturesQuotationScreen(Integer ID) {
        super(ID);
        screenType = StaticConst.SCREEN_TYPE_DUAL_FUTURES;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void createGUI() {
        double height = 593;
        double[][] size = { { TableLayout.FILL }, { 294 / height, 5 / height, 294 / height } };
        this.setLayout(new TableLayout(size));

        topScreen = new SingleFuturesQuotationScreen(this.mainWindow);
        bottomScreen = new SingleFuturesQuotationScreen(this.mainWindow);
        topScreen.setShowHyperLink(true);
        bottomScreen.setShowHyperLink(false);

        this.add(topScreen, "0,0");
        this.add(bottomScreen, "0,2");
    }

    public void active(String code) {
        topScreen.active(code);
        bottomScreen.active(code);
        topScreen.setFocus();
        newAHFTStatusProvider.active("HSI");
    }

    public void inactive() {
        topScreen.inactive();
        bottomScreen.inactive();
        newAHFTStatusProvider.inactive();
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void setColor() {
        Color bgColor = ResManager.getColor("FuturesScreen.Title_Text");
        this.setBackground(bgColor);
        topScreen.setColor();
        bottomScreen.setColor();
    }

    public void setFont() {
        topScreen.setFont();
        bottomScreen.setFont();
    }

    public void setText() {
        topScreen.setText();
        bottomScreen.setText();
    }

    public void clearData() {
        // System.err.println("clearData in DFQ!!");
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void update(DataStruct dataStruct) {
    }

    public void setCommandController(CommandController commandController) {
        super.setCommandController(commandController);
        topScreen.setCommandController(commandController);
        bottomScreen.setCommandController(commandController);
        newAHFTStatusProvider.setCommandController(commandController);
    }

    @Override
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DIVIDE:
            if (flag) {
                bottomScreen.setFocus();
                flag = false;
            } else {
                topScreen.setFocus();
                flag = true;
            }
            break;
        default:
            break;
        }
    }

    @Override
    public void setFocus() {
        super.setFocus();
        topScreen.setFocus();
    }
}
