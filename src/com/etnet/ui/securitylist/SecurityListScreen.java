package com.etnet.ui.securitylist;

import info.clearthought.layout.TableLayout;

import java.util.List;

import javax.swing.SwingConstants;

import com.etnet.actions.actioninstance.ScreenAction;
import com.etnet.client.IQClient;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.comm.Screen;

public class SecurityListScreen extends Screen {
    TopPanel topPanel;

    public static final String STOCK_LIST = "stock_list";
    public static final String ASHARE_STOCK_LIST = "ashare_stock_list";

    public TopPanel getTopPanel() {
        return topPanel;
    }

    public void setTopPanel(TopPanel topPanel) {
        this.topPanel = topPanel;
    }

    SecurityListTablePanel securityListTablePanel;

    public SecurityListScreen(Integer ID) {
        super(ID);
        if (ID == IQClient.SECURITY_LIST_ID) {
            screenType = StaticConst.SCREEN_TYPE_SEC_LIST;
        } else {
            screenType = StaticConst.SCREEN_TYPE_ASHARE_SEC_LIST;
        }
        createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public void createGUI() {
        final double BH = 590D;
        double[][] size = { { TableLayout.FILL }, { 40 / BH, TableLayout.FILL } };

        this.setLayout(new TableLayout(size));
        topPanel = new TopPanel(this);
        securityListTablePanel = new SecurityListTablePanel(this);
        this.add(topPanel, "0,0");
        this.add(securityListTablePanel, "0,1");
    }

    public void query(String queryStr, List<Integer> filterTypeList, String industryCode, int selectIndex) {
        securityListTablePanel.query(queryStr, filterTypeList, industryCode, selectIndex);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
        if (isActive) {
            topPanel.dataInit();
        }
        securityListTablePanel.setActive(isActive);
    }

    public void active(String code) {
        setActive(true);
    }

    public void update(DataStruct dataStruct) {
    }

    public void inactive() {
        setActive(false);
    }

    public void clearData() {
    }

    @Override
    public void setColor() {
        topPanel.setColor();
        securityListTablePanel.setColor();
    }

    @Override
    public void setFont() {
        topPanel.setFont();
        securityListTablePanel.setFont();
    }

    @Override
    public void setText() {
        topPanel.setText();
        securityListTablePanel.setText();
    }

    @Override
    public void setFocus() {
        super.setFocus();
        // System.err.println("setFocus--!!!%%%%!!!--");
        // topPanel.securityCodeTextField.requestFocusInWindow();
        securityListTablePanel.securityTable.setFocusable(true);
        // securityListTablePanel.securityTable.requestFocusInWindow();
        topPanel.industryIndexComboBox.requestFocusInWindow();

        // System.err.println("topPanel.industryIndexComboBox.requestFocusInWindow() is called!!");
    }

    /** Key action */
    // public void keyPressed(int key) {
    public void keyPressed(int key) {
        switch (key) {
        case ScreenAction.KEY_DECIMAL:

            deciPressed();
            break;
        case ScreenAction.KEY_ADD:
            // System.err.println("KEY_ADD");
            addPressed();
            break;
        case ScreenAction.KEY_SUBTRANT:
            // System.err.println("KEY_SUBTRANT");
            subtraitPressed();
            break;

        case ScreenAction.KEY_DIVIDE: // case ScreenAction.KEY_DIVIDE:
            // System.err.println("dividPressed--> KEY_DIVIDE!!!!");
            dividPressed();
            break;

        default:
            break;
        }
    }

    public void deciPressed() {
        if (!topPanel.securityCodeTextField.isFocusOwner()) {
            topPanel.changeTypeShOrSz();
        }
    }

    public void addPressed() {
        // topFiftySecPanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
        // System.out.println("addPressed");
        securityListTablePanel.scrollPane.scroll(SwingConstants.VERTICAL, 1);
    }

    public void subtraitPressed() {
        securityListTablePanel.scrollPane.scroll(SwingConstants.VERTICAL, -1);
    }

    public void dividPressed() {
    }

    // Edited by Kenneth, For Security List Screen HighLight
    public void keyCodeUp(boolean upOrDown) {
        securityListTablePanel.keyCodeUp(upOrDown);
    }

    // End Edited
    public void linkToSingleQuotion() {
        securityListTablePanel.linkToSingleQuotion();
    }

    public void setScrollBarToTop() {
        securityListTablePanel.setScrollBarToTop();
    }
}
