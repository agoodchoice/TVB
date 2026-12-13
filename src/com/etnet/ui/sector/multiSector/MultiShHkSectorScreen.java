package com.etnet.ui.sector.multiSector;

import info.clearthought.layout.TableLayout;

import java.util.Map;

import javax.swing.SwingConstants;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.mutiquote.temp.ShHkTopRankScreenBuilder;

public class MultiShHkSectorScreen extends PluginScreen {

    IQViewPortControlBar bar;
    int viewType;
    int position;
    String posViewTarget;// The target to recognize the panel in which position and with which viewtype.
    int portforlioCode = 1;

    ShHkTopFiftySecPanel4MQ topFiftySecPanel = null;// new TopFiftySecPanel4MQ(this);
    // SummaryPanel summaryPanel = new SummaryPanel(this);
    InnerPanel activePanel = null;
    private String topSessinString;

    public String getTopSessinString() {
        return topSessinString;
    }

    public MultiShHkSectorScreen(IQViewPortControlBar bar, int position, int viewType) {
        this.bar = bar;
        this.position = position;
        this.viewType = viewType;

        createGUI();

        this.setColor();
        this.setFont();
        this.setText();

    }

    IQViewPortControlBar getBar() {
        return this.bar;
    }

    public void createGUI() {
        double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.posViewTarget = constructTarget();
        if (ShHkTopRankScreenBuilder.mutiPortMap.get(posViewTarget) != null) {
            topSessinString = (String) ShHkTopRankScreenBuilder.mutiPortMap.get(posViewTarget);

        }
        topFiftySecPanel = new ShHkTopFiftySecPanel4MQ(this);
        this.add(topFiftySecPanel, "0,0");
        activePanel = topFiftySecPanel;
        topFiftySecPanel.setPosViewTarget(posViewTarget);
    }

    protected String constructTarget() {
        return String.valueOf(position) + String.valueOf(viewType);
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            activePanel.setActive(isActive);
        }
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    // this function will be called when MultiSecotorScreen is active.
    public void active(String code) {
        this.setActive(true);
    }

    public void active(Map<Object, Object> linkInfoMap) {
        if (!this.isActive()) {
            this.setActive(true);
        }

        this.isActive = true;
    }

    public void inactive() {
        topFiftySecPanel.inactive();
    }

    public void setColor() {
        if (activePanel != null) {
            activePanel.setColor();
        } else {
            // System.err.println("why activePanel is null!!!");
        }
        // summaryPanel.setColor();
    }

    public void setFont() {
        activePanel.setFont();
        // summaryPanel.setFont();
    }

    public void setText() {
        activePanel.setText();
        // summaryPanel.setText();
    }

    @Override
    public void changeSecCode(String newCode) {
        // XXX Auto-generated method stub

    }

    @Override
    public void destroy() {
        this.topFiftySecPanel.destory();
        this.topFiftySecPanel = null;
        this.removeAll();
    }

    @Override
    public IQTextField getSecCodeInputTextField() {
        // XXX Auto-generated method stub
        return null;
    }

    @Override
    public synchronized void update(DataStruct dataStruct) {
        // XXX Auto-generated method stub
        try {
            activePanel.update(dataStruct);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public int getViewType() {
        return viewType;
    }

    @Override
    public void setFocus() {
        topFiftySecPanel.setDefaultFocuse();
    }

    /** Key action */
    public synchronized void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL:
            deciPressed();
            break;
        case ScreenAction.KEY_ADD:
            addPressed();
            break;
        case ScreenAction.KEY_SUBTRANT:
            subtraitPressed();
            break;

        case ScreenAction.KEY_LEFT:
            leftArrowPressed();
            break;

        case ScreenAction.KEY_RIGHT:
            rightArrowPressed();
            break;

        default:
            break;
        }
    }

    public void deciPressed() {
        topFiftySecPanel.changeTypeInFifty();
    }

    public void leftArrowPressed() {
        topFiftySecPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
    }

    public void rightArrowPressed() {
        topFiftySecPanel.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
    }

    public void addPressed() {
        topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
    }

    public void subtraitPressed() {
        topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
    }

}
