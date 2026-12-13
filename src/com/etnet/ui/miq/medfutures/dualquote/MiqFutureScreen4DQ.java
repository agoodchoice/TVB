package com.etnet.ui.miq.medfutures.dualquote;

import info.clearthought.layout.TableLayout;

import java.util.Map;
import java.util.Vector;

import javax.swing.SwingConstants;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.mutiquote.temp.FutureScreenBuilder;

public class MiqFutureScreen4DQ extends PluginScreen {

    private static final long serialVersionUID = 1L;

    IQViewPortControlBar bar;

    int viewType;
    int position;
    String posViewTarget;
    String code = "HSI";
    MedSingleFuturePanel4DQ futurePanel;

    InnerPanel activePanel;

    boolean isActive = false;
    AHFTStatusScreen AHFTStatusProvider = new AHFTStatusScreen() {
        public void AHFTStatusChanged(int AHFTStatus) {
            MiqFutureScreen4DQ.this.changeAfhtStatus();
        }
    };

    public void changeAfhtStatus() {
        this.setText();
    }

    public MiqFutureScreen4DQ(IQViewPortControlBar bar, int position, int viewType) {
        this.bar = bar;
        this.position = position;
        this.viewType = viewType;
        createGUI();
        setColor();
        setText();
        setFont();

    }

    public MiqFutureScreen4DQ(Screen screen) {
        createGUI();
    }

    public void active(Map<Object, Object> linkInfoMap) {

        if (!this.isActive()) {
            this.setActive(true);
        }
        this.isActive = true;
    }

    public void active(String code) {
        this.setActive(true);
    }

    public void addPressed() {
        futurePanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
    }

    @Override
    public void changeSecCode(String newCode) {

    }

    public void clearData() {
    }

    protected String constructTarget() {
        return String.valueOf(position) + String.valueOf(viewType);
    }

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.posViewTarget = constructTarget();
        if (FutureScreenBuilder.mutiFutMap.get(posViewTarget) != null) {
            code = FutureScreenBuilder.mutiFutMap.get(posViewTarget);
        }
        futurePanel = new MedSingleFuturePanel4DQ(this);
        this.add(futurePanel, "0,0");
        activePanel = futurePanel;
        futurePanel.setPosViewTarget(posViewTarget);
    }

    public void destroy() {
    }

    public IQViewPortControlBar getBar() {
        return bar;
    }

    public String getCode() {
        return this.code;
    }

    public MedSingleFuturePanel4DQ getPortfolioPanel() {
        return futurePanel;
    }

    @Override
    public IQTextField getSecCodeInputTextField() {
        return null;
    }

    public int getViewType() {
        return viewType;
    }

    public void inactive() {
        this.setActive(false);
    }

    public boolean isActive() {
        return isActive;
    }

    /** Key action */
    public void keyPressed(int key) {

        // System.err.println("keyPressed in future!!!!");

        switch (key) {
        case ScreenAction.KEY_ADD:
            addPressed();
            break;
        case ScreenAction.KEY_SUBTRANT:
            subtraitPressed();
            break;

        case ScreenAction.KEY_UP:
            addPressed();
            break;

        case ScreenAction.KEY_DOWN:
            subtraitPressed();
            break;

        case ScreenAction.KEY_LEFT: // case ScreenAction.KEY_DIVIDE:
            leftArrowPressed();
            break;

        case ScreenAction.KEY_RIGHT: // case ScreenAction.KEY_DIVIDE:
            rightArrowPressed();
            break;

        default:
            break;
        }
    }

    public void leftArrowPressed() {
        futurePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void rightArrowPressed() {
        futurePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            activePanel.setActive(isActive);
        }

        if (isActive) {
            AHFTStatusProvider.active("HSI");
        } else {
            AHFTStatusProvider.inactive();
        }
    }

    public void setBar(IQViewPortControlBar bar) {
        this.bar = bar;
    }

    public void setColor() {
        futurePanel.setColor();
    }

    @Override
    public void setFocus() {
        futurePanel.setDefaultFocus();
    }

    public void setFont() {
        futurePanel.setFont();

    }

    public void setPortfolioPanel(MedSingleFuturePanel4DQ futurePanel) {
        this.futurePanel = futurePanel;
    }

    public void setText() {

        futurePanel.setText();
    }

    public void setViewType(int viewType) {
        this.viewType = viewType;
    }

    public void subtraitPressed() {
        futurePanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void update(DataStruct dataStruct) {
        try {
            activePanel.update(dataStruct);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
