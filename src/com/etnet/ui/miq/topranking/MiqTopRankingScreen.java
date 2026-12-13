package com.etnet.ui.miq.topranking;

import info.clearthought.layout.TableLayout;

import java.util.Map;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.miq.ScreenViewType;
import com.etnet.ui.sector.multiSector.TopFiftySecPanel4MQ;

public class MiqTopRankingScreen extends Screen {
    boolean isActive = false;
    TopFiftySecPanel4MQ topFiftySecPanel4MQ = null;
    InnerPanel activePanel = null;

    public MiqTopRankingScreen(Integer ID) {
        super(ID);
        this.setScreenViewType(ScreenViewType.MIQ);
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public MiqTopRankingScreen(Screen screen) {
        this.setScreenViewType(screen.getScreenViewType());
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void createGUI() {
        topFiftySecPanel4MQ = new TopFiftySecPanel4MQ(this);
        activePanel = topFiftySecPanel4MQ;
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(activePanel, "0,0");
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            activePanel.setActive(isActive);
        }
    }

    public boolean isActive() {
        return isActive;
    }

    public void active(String code) {
        this.setActive(true);
    }

    public void inactive() {
        this.setActive(false);
    }

    public void active(Map<Object, Object> linkInfoMap) {
        if (!this.isActive()) {
            this.setActive(true);
            setFocus();
        }

        this.isActive = true;
    }

    public void setColor() {
        activePanel.setColor();
    }

    public void setFont() {
        activePanel.setFont();
    }

    public void setText() {
        activePanel.setText();
    }

    @Override
    public void update(DataStruct dataStruct) {
        try {
            activePanel.update(dataStruct);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setFocus() {
        topFiftySecPanel4MQ.setDefaultFocuse();
    }

    /** Key action */
    // public void keyPressed(int key)
    // {
    // switch (key)
    // {
    // case ScreenAction.KEY_DECIMAL:
    // deciPressed();
    // break;
    // case ScreenAction.KEY_ADD:
    // addPressed();
    // break;
    // case ScreenAction.KEY_SUBTRANT:
    // subtraitPressed();
    // break;
    //
    // case ScreenAction.KEY_LEFT:
    // leftArrowPressed();
    // break;
    //
    // case ScreenAction.KEY_RIGHT:
    // rightArrowPressed();
    // break;
    //
    // default:
    // break;
    // }
    // }
    //
    // public void deciPressed()
    // {
    // topFiftySecPanel4MQ.changeTypeInFifty();
    // }
    //
    // public void leftArrowPressed()
    // {
    // topFiftySecPanel4MQ.scrollPane.scroll(SwingConstants.HORIZONTAL, -1);
    // }
    //
    // public void rightArrowPressed()
    // {
    // topFiftySecPanel4MQ.scrollPane.scroll(SwingConstants.HORIZONTAL, 1);
    // }
    //
    // public void addPressed()
    // {
    // topFiftySecPanel4MQ.scrollPane.scroll(SwingConstants.VERTICAL, 1);
    // }
    //
    // public void subtraitPressed()
    // {
    // topFiftySecPanel4MQ.scrollPane.scroll(SwingConstants.VERTICAL, -1);
    // }
    /** *********************** MIQ ******************************************** */
    @Override
    public boolean isBelongToFIQ() {
        return false;
    }
    /** *********************** MIQ ******************************************** */
}
