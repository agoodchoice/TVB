package com.etnet.ui.menubar;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.commandcontroller.CommandController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel;
import com.etnet.ui.portfolio.defaultscreen.PortfolioScreen;
import com.etnet.ui.util.PrintUtilities;

public class ToolMenuPanel extends JPanel {
    private IQLabel separatorLabel;
    private IQLabel printMenu;
    private IQLabel logoutMenu;
    private MenuListener menuListener = new MenuListener();
    private Color mouseOverFgColor;
    private Color normalFgColor;

    public ToolMenuPanel() {
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    private void createGUI() {
        printMenu = new IQLabel();
        separatorLabel = new IQLabel();
        separatorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        logoutMenu = new IQLabel();

        printMenu.addMouseListener(menuListener);
        logoutMenu.addMouseListener(menuListener);

        this.setLayout(new TableLayout(new double[][] { { 5, 0.32, TableLayout.FILL, 0.5 }, { TableLayout.FILL } }));
        this.setOpaque(false);
        this.add(printMenu, "1, 0");
        // add for BOC disable Logout, but keep Print
        if (!Parameters.disableLogout) {
            this.add(separatorLabel, "2, 0");
            this.add(logoutMenu, "3, 0");
        }

        // this.setLayout(new TableLayout(new double[][] { { 5, TableLayout.FILL }, { TableLayout.FILL } }));
        // this.setOpaque(false);
        // this.add(logoutMenu, "1, 0");
    }

    private void print() {
        // if (Parameters.isprint_keyStruct) {
        // IQClient.printFID_Log();
        // ChartCommand.printScreenTIMap();
        // return;
        // }

    	if(Parameters.isTestModel) {
    		com.etnet.TestPanel testPanel = new com.etnet.TestPanel();
    		testPanel.setCommandController(CommandController.getInstance());
    		testPanel.main(null);
    		// return;
    	}
    	
    	
        Screen curScreen = (Screen) IQController.getInstance().getCurFuncViewAtContentArea();
        if (curScreen instanceof PortfolioScreen) {
            PortfolioScreen pScreen = (PortfolioScreen) curScreen;
            if (pScreen.getActivePanel() instanceof PortfolioPanel) {
                pScreen.printTable();
                return;
            }
        }

        PrintUtilities.printComponent(IQClient.getInstance().getMainWindow());
    }

    private void logout() {
        if (IQClient.startFromMIQ && !TableLayout.isMIQ()) {
            IQController.getInstance().switchIQMode(IQClient.MIQ_MODE);
            return;
        }

        // For Ximen to call the this function via IQClient class from JS.
        IQClient.logoutByMenu();
    }

    class MenuListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQLabel) {
                IQLabel lb = (IQLabel) obj;
                if (lb.isEnabled()) {
                    if (lb == printMenu) {
                        // if (IQClient.FID_LOG) {
                        // IQClient.printFID_Log();
                        // }
                        print();
                    } else if (lb == logoutMenu) {
                        logout();
                    }
                }
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQLabel) {
                IQLabel lb = (IQLabel) obj;
                lb.setForeground(mouseOverFgColor);
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQLabel) {
                IQLabel lb = (IQLabel) obj;
                lb.setForeground(normalFgColor);
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }
        }
    }

    public void setColor() {
        normalFgColor = ResManager.getColor("IQMenuBar.UnselectedMenuFgColor");
        mouseOverFgColor = ResManager.getColor("IQMenuBar.MouseOverMenuFgColor");

        printMenu.setForeground(normalFgColor);
        separatorLabel.setForeground(normalFgColor);
        logoutMenu.setForeground(normalFgColor);
    }

    public void setFont() {
        Font menuFont = ResManager.getFont("MenuFont");
        printMenu.setBaseFont(menuFont);
        separatorLabel.setBaseFont(menuFont);
        logoutMenu.setBaseFont(menuFont);
    }

    public void setText() {
        printMenu.setText(ResManager.getText("IQMenuBar.PrintMenu"));
        separatorLabel.setText(ResManager.getText("IQMenuBar.Split"));
        logoutMenu.setText(ResManager.getText("IQMenuBar.LogoutMenu"));
        if (IQClient.getInstance().startFromMIQ) {
            logoutMenu.setText(ResManager.getText("IQMenuBar.BackToMiqMenu"));
        }
    }
}
