package com.etnet.ui.setup;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingConstants;

import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQLabel;

public class DisclaimerPanel extends InnerPanel {

    IQLabel headerLabel = new IQLabel();
    IQLabel contentLabel = new IQLabel();

    public DisclaimerPanel() {
        setColor();
        setFont();
        setText();
        createGUI();
    }

    @Override
    public void createGUI() {
        double width = 890;
        double height = 594;

        double[][] size = { { 23 / width, 867 / width }, { 13 / height, 23 / height, 558 / height } };
        this.setLayout(new TableLayout(size));

        headerLabel.setHorizontalAlignment(SwingConstants.LEFT);
        headerLabel.setVerticalAlignment(SwingConstants.TOP);

        contentLabel.setHorizontalAlignment(SwingConstants.LEFT);
        contentLabel.setVerticalAlignment(SwingConstants.TOP);

        this.add(headerLabel, "1,1");
        this.add(contentLabel, "1,2");
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public void setActive(boolean isActive) {

    }

    @Override
    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {

    }

    public void setColor() {
        Color bgColor = ResManager.getColor("SetupScreen.SetupBG");
        Color textColor = ResManager.getColor("SetupScreen.TextColor");

        this.setBackground(bgColor);
        headerLabel.setForeground(textColor);
        contentLabel.setForeground(textColor);
    }

    public void setFont() {
        Font titleFont = ResManager.getFont("SetupScreen.textFont");
        headerLabel.setBaseFont(titleFont);
        contentLabel.setBaseFont(titleFont);
    }

    public void setText() {
        headerLabel.setText(ResManager.getText("SetupScreen.Disclaimer"));
        contentLabel.setText(ResManager.getText("SetupScreen.DisclaimerContent"));
        setFont();
    }

}
