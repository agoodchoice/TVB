package com.etnet.ui.futures.multQuoteFutures;

import info.clearthought.layout.TableLayout;

import java.util.Map;
import java.util.Vector;

import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.mainwindowbar.indexbar.Componet.AHFTStatusScreen;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.mutiquote.temp.FutureScreenBuilder;
import com.etnet.ui.translog.Util;

public class MultiFutureScreen extends PluginScreen {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    public MultiFutureScreen(Integer ID) {
        createGUI();
    }

    IQViewPortControlBar bar;
    int viewType;
    int position;
    String posViewTarget;// The target to recognize the panel in which position and with which viewtype.
    String code = "HSI";

    AHFTStatusScreen AHFTStatusProvider = new AHFTStatusScreen() {
        public void AHFTStatusChanged(int AHFTStatus) {
            MultiFutureScreen.this.changeAfhtStatus();
        }
    };

    public void changeAfhtStatus() {
        this.setText();
    }

    public int getViewType() {
        return viewType;
    }

    public void setViewType(int viewType) {
        this.viewType = viewType;
    }

    public IQViewPortControlBar getBar() {
        return bar;
    }

    public void setBar(IQViewPortControlBar bar) {
        this.bar = bar;
    }

    public MultiFutureScreen(IQViewPortControlBar bar, int position, int viewType) {
        this.bar = bar;
        this.position = position;
        this.viewType = viewType;
        // System.out.println("position : " + position + ", viewType : " + viewType);
        createGUI();
        setColor();
        setText();
        setFont();
    }

    protected String constructTarget() {
        return String.valueOf(position) + String.valueOf(viewType);
    }

    MultiFuturePanel futurePanel;
    InnerPanel activePanel;

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.posViewTarget = constructTarget();
        if (FutureScreenBuilder.mutiFutMap.get(posViewTarget) != null) {
            code = FutureScreenBuilder.mutiFutMap.get(posViewTarget);
        }
        futurePanel = new MultiFuturePanel(this);
        futurePanel.setCode(code);
        this.add(futurePanel, "0,0");
        activePanel = futurePanel;
        futurePanel.setPosViewTarget(posViewTarget);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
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

    public void update(DataStruct dataStruct) {
        try {
            activePanel.update(dataStruct);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void active(String code) {
        this.setActive(true);
    }

    public void active(Map<Object, Object> linkInfoMap) {

        if (!this.isActive()) {
            this.setActive(true);
        }
        // // }
        // }
        this.isActive = true;
    }

    public void inactive() {
        this.setActive(false);
    }

    public static void main(String[] args) {
        MultiFutureScreen screen = new MultiFutureScreen(null);
        Util.testPanel(screen, 890, 593);
    }

    public void clearData() {
    }

    public void regFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public void setColor() {
        futurePanel.setColor();
        // summaryPanel.setColor();
    }

    public void setFont() {
        futurePanel.setFont();

    }

    public void setText() {

        futurePanel.setText();
    }

    public String getCode() {
        return this.code;
    }

    public void unRegFields(Vector<String> fieldVector, IQPanel panel, boolean needProcess) {
    }

    public MultiFuturePanel getPortfolioPanel() {
        return futurePanel;
    }

    public void setPortfolioPanel(MultiFuturePanel futurePanel) {
        this.futurePanel = futurePanel;
    }

    public void destroy() {
        this.removeAll();
        this.futurePanel.destory();
        futurePanel = null;
    }

    @Override
    public IQTextField getSecCodeInputTextField() {
        return null;
    }

    @Override
    public void changeSecCode(String newCode) {
        // TODO Auto-generated method stub

    }

    @Override
    public void setFocus() {
        super.setFocus();
        futurePanel.setDefaultFocus();
    }

    /** Key action */
    public void keyPressed(int key) {

        // System.err.println("keyPressed in future!!!!");

        switch (key) {
        case ScreenAction.KEY_ADD:
            // System.err.println("KEY_ADD!!!!");
            addPressed();
            break;
        case ScreenAction.KEY_SUBTRANT:
            // System.err.println("dividPressed--> KEY_SUBTRANT!!!!");
            subtraitPressed();
            break;

        case ScreenAction.KEY_UP:
            // System.err.println("ScreenAction.KEY_UP!!!!");
            addPressed();
            break;

        case ScreenAction.KEY_DOWN:
            // System.err.println("ScreenAction.KEY_DOWN!");
            subtraitPressed();
            break;

        case ScreenAction.KEY_LEFT: // case ScreenAction.KEY_DIVIDE:
            // System.err.println("dividPressed--> KEY_LEFT!!!!");
            leftArrowPressed();
            break;

        case ScreenAction.KEY_RIGHT: // case ScreenAction.KEY_DIVIDE:
            // System.err.println("KEY_RIGHT!!!!");
            rightArrowPressed();
            break;

        default:
            break;
        }
    }

    public void leftArrowPressed() {
        futurePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
    }

    public void rightArrowPressed() {
        futurePanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
    }

    public void addPressed() {
        futurePanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
    }

    public void subtraitPressed() {
        futurePanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
    }

    public MultiFuturePanel getFuturePanel() {
        return futurePanel;
    }

    public JTextField getTextField() {
        return getFuturePanel().getTopPanel().getTextField();
    };
}
