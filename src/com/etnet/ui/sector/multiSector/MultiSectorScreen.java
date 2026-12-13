package com.etnet.ui.sector.multiSector;

import info.clearthought.layout.TableLayout;

import java.util.Map;

import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.PluginScreen;
import com.etnet.ui.mutiquote.temp.TopRankScreenBuilder;

public class MultiSectorScreen extends PluginScreen {

    IQViewPortControlBar bar;
    int viewType;
    int position;
    String posViewTarget;// The target to recognize the panel in which position and with which viewtype.
    int portforlioCode = 1;

    TopFiftySecPanel4MQ topFiftySecPanel4MQ = null;// new TopFiftySecPanel4MQ(this);
    // SummaryPanel summaryPanel = new SummaryPanel(this);
    InnerPanel activePanel = null;
    private String topSessinString;

    public String getTopSessinString() {
        return topSessinString;
    }

    public MultiSectorScreen(IQViewPortControlBar bar, int position, int viewType) {
        this.bar = bar;
        this.position = position;
        this.viewType = viewType;

        // if(topFiftySecPanel4MQ ==null){
        // topFiftySecPanel4MQ = new TopFiftySecPanel4MQ(this);
        // }

        // topFiftySecPanel4MQ.setScreen(this);
        // System.out.println("position : " + position + ", viewType : " + viewType);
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
        this.posViewTarget = constructTarget();// I do not know why?

        // if (PortfolioScreenBuilder.mutiPortMap.get(posViewTarget) != null) {
        // portforlioCode = Integer.valueOf(PortfolioScreenBuilder.mutiPortMap.get(posViewTarget));
        // }

        // topFiftySecPanel4MQ = new TopFiftySecPanel4MQ(this);
        // topFiftySecPanel4MQ.setCommandController(this.getCommandController());
        this.posViewTarget = constructTarget();
        if (TopRankScreenBuilder.mutiPortMap.get(posViewTarget) != null) {
            topSessinString = (String) TopRankScreenBuilder.mutiPortMap.get(posViewTarget);

        }
        topFiftySecPanel4MQ = new TopFiftySecPanel4MQ(this);
        this.add(topFiftySecPanel4MQ, "0,0");
        activePanel = topFiftySecPanel4MQ;
        topFiftySecPanel4MQ.setPosViewTarget(posViewTarget);
        // topFiftySecPanel.setPosViewTarget(posViewTarget); do not dot that at present.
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

    public void inactive() {
        topFiftySecPanel4MQ.inactive();
    }

    // this function will be called when MultiSecotorScreen is active.
    public void active(String code) {
        this.setActive(true);
    }

    // public void setCommandController(CommandController commandController) {
    // super.setCommandController(commandController);
    // // topFiftySecPanel4MQ.setScreen(this);
    // // this.commandController = commandController;
    // }
    public void active(Map<Object, Object> linkInfoMap) {
        if (!this.isActive()) {
            this.setActive(true);
        }

        this.isActive = true;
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
        this.topFiftySecPanel4MQ.destory();
        this.topFiftySecPanel4MQ = null;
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
        topFiftySecPanel4MQ.setDefaultFocuse();
    }

    /** Key action */
    public synchronized void keyPressed(int key) {
        // System.err.println("keyPressed in Sector!!!!");
        switch (key) {
        case ScreenAction.KEY_DECIMAL:
            deciPressed();
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    setFocus();
                }
            });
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
        topFiftySecPanel4MQ.changeTypeInFifty();
    }

    public void leftArrowPressed() {
        topFiftySecPanel4MQ.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
    }

    public void rightArrowPressed() {
        topFiftySecPanel4MQ.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
    }

    public void addPressed() {
        topFiftySecPanel4MQ.scrollPane.scroll(SwingConstants.VERTICAL, 1);
    }

    public void subtraitPressed() {
        topFiftySecPanel4MQ.scrollPane.scroll(SwingConstants.VERTICAL, -1);
    }

}
