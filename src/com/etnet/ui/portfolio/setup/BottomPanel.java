package com.etnet.ui.portfolio.setup;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JPanel;

import com.etnet.client.IQController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.miq.medportfolio.defaultscreen.MedPortfolioPanel;
import com.etnet.ui.miq.medportfolio.defaultscreen.MedPortfolioTopPanel;
import com.etnet.ui.miq.medportfolio.dualquote.MiqPortfolioPanel4DQ;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel;
import com.etnet.ui.portfolio.defaultscreen.PortfolioTopPanel;
import com.etnet.ui.portfolio.multiQuotePortfolio.MultiPortfolioPanel;
import com.etnet.ui.translog.Util;

public class BottomPanel extends JPanel {
    SetupPanel setupPanel;
    // Color bgColor = new Color(248, 248, 248);
    Color bgColor;
    Color buttonColor;
    Font buttonFont;
    double autoResizeRatio=IQController.monitorRatio;

    public BottomPanel(SetupPanel setupPanel) {
        this.setupPanel = setupPanel;
        setText();
        setFont();
        setColor();
        createGUI();
    }

    IQButton saveButton = new IQButton();
    IQButton cancelButton = new IQButton();

    public void createGUI() {
        double height = 50;
        double width = 664;
        double[][] size = { { 539 / width, 56 / width, 2 / width, 56 / width, 11 / width },
                { 12 / height, 30 / height, 8 / height } };
        this.setBackground(bgColor);
        this.setLayout(new UnResizableTableLayout(size));
        this.add(saveButton, "1,1");
        this.add(cancelButton, "3,1");

        saveButton.setBackground(buttonColor);
        cancelButton.setBackground(buttonColor);

        saveButton.setMargin(new Insets(0, 0, 0, 0));
        cancelButton.setMargin(new Insets(0, 0, 0, 0));

        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setupPanel.save();
            }
        });
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (setupPanel.getActivePanel() instanceof PortfolioSetPanel) {
                    if (!setupPanel.leavePortfolioSetPage()) {
                        return;
                    } else {
                        setupPanel.setActive(false);
                        if (setupPanel.getScreen() instanceof PortfolioPanel) {
                            PortfolioTopPanel.dialog.setVisible(false);
                        } else if (setupPanel.getScreen() instanceof MedPortfolioPanel) {
                            MedPortfolioTopPanel.dialog.setVisible(false);
                        } else if (setupPanel.getScreen() instanceof MultiPortfolioPanel) {
                            MultiPortfolioPanel portfolioPanel = (MultiPortfolioPanel) setupPanel.getScreen();
                            portfolioPanel.getTopPanel().getDialog().setVisible(false);
                        } else if (setupPanel.getScreen() instanceof MiqPortfolioPanel4DQ) {
                            MiqPortfolioPanel4DQ portfolioPanel = (MiqPortfolioPanel4DQ) setupPanel.getScreen();
                            portfolioPanel.getTopPanel().getDialog().setVisible(false);
                        }
                    }
                } else {
                    setupPanel.setActive(false);
                    if (setupPanel.getScreen() instanceof PortfolioPanel) {
                        PortfolioTopPanel.dialog.setVisible(false);
                    } else if (setupPanel.getScreen() instanceof MedPortfolioPanel) {
                        MedPortfolioTopPanel.dialog.setVisible(false);
                    } else if (setupPanel.getScreen() instanceof MultiPortfolioPanel) {
                        MultiPortfolioPanel portfolioPanel = (MultiPortfolioPanel) setupPanel.getScreen();
                        portfolioPanel.getTopPanel().getDialog().setVisible(false);
                    } else if (setupPanel.getScreen() instanceof MiqPortfolioPanel4DQ) {
                        MiqPortfolioPanel4DQ portfolioPanel = (MiqPortfolioPanel4DQ) setupPanel.getScreen();
                        portfolioPanel.getTopPanel().getDialog().setVisible(false);
                    }
                }
            }
        });
    }

    public static void main(String[] args) {
        Util.testPanel(new BottomPanel(null), 664, 50);
    }

    // boolean isActive = false;
    //
    // public boolean isActive() {
    // return isActive;
    // }
    //
    // public void setActive(boolean isActive) {
    // if (isActive != this.isActive) {
    // ;
    // }
    // }

    public void setText() {
        saveButton.setText(ResManager.getText("PortfolioScreen.setup.save"));
        cancelButton.setText(ResManager.getText("PortfolioScreen.setup.cancel"));
    }

    public void setColor() {
        // bgColor = ResManager.getColor("BottomPanelBgColor");
        bgColor = new Color(234, 234, 234);
        buttonColor = new Color(221, 221, 221);
    }

    public void setFont() {
        buttonFont = ResManager.getFont("PortfolioScreen.setup.commonFont",autoResizeRatio);
        saveButton.setFont(buttonFont);
        cancelButton.setFont(buttonFont);
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
        ;
    }

    public void changeSaveButtonState(int portfolioCode) {
        if (portfolioCode == Util.getPortfolioAShareCode()) {
            saveButton.setEnabled(false);
        } else {
            saveButton.setEnabled(true);
        }
    }
}
