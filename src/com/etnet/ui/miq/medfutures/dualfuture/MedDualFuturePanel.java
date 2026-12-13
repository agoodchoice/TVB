package com.etnet.ui.miq.medfutures.dualfuture;

import info.clearthought.layout.TableLayout;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQScrollPane;

public class MedDualFuturePanel extends InnerPanel {

    private static final long serialVersionUID = 1L;

    MedDualFutureSinglePanel panel1;
    MedDualFutureSinglePanel panel2;
    public IQScrollPane scrollPane = new IQScrollPane();

    public MedDualFuturePanel(Screen screen) {
        this.screen = screen;
        createGUI();
        setColor();
        setText();
        setFont();
    }

    @Override
    public void createGUI() {
        double height = 286d;
        // double[][] size = { { TableLayout.FILL }, { 143, TableLayout.FILL } };
        double[][] size = { { TableLayout.FILL }, { 143 / height, 2 / height, 143 / height } };
        this.setLayout(new TableLayout(size));
        panel1 = new MedDualFutureSinglePanel(this.getScreen());
        panel1.setShowHyperLink(true);
        panel2 = new MedDualFutureSinglePanel(this.getScreen());
        panel2.setShowHyperLink(false);
        this.add(panel1, "0,0");
        this.add(panel2, "0,2");

    }

    @Override
    public boolean isActive() {
        boolean isActive1 = panel1.isActive;
        boolean isActive2 = panel2.isActive;
        return isActive1 && isActive2;
    }

    public boolean isDefActive() {
        boolean isActive1 = panel1.isActive;
        return isActive1;
    }

    @Override
    public void setActive(boolean isActive) {
        panel1.setActive(isActive);
        panel2.setActive(isActive);
        panel1.setFocus();
    }

    public void setColor() {
        panel1.setColor();
        panel2.setColor();
    }

    public void setFont() {
        panel1.setFont();
        panel2.setFont();
    }

    public void setText() {
        panel1.setText();
        panel2.setText();
    }

    @Override
    public void update(DataStruct obj) {
        panel1.update(obj);
        panel2.update(obj);
    }

    public void setDefaultFocus() {
        panel1.topPanel.indexComboBox.requestFocusInWindow();
    }

}
