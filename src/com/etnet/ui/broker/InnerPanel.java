package com.etnet.ui.broker;

import java.lang.reflect.InvocationTargetException;

import javax.swing.JPanel;

import com.etnet.commandcontroller.CommandController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.comm.Screen;

public abstract class InnerPanel extends JPanel {

    public abstract void createGUI();

    public abstract boolean isActive();

    public abstract void setActive(boolean isActive);

    public abstract void update(DataStruct obj) throws InterruptedException, InvocationTargetException;

    public Screen screen;

    public void cleanPanel() {
    }

    public void changeDate(String date) {
    }

    public void setFont() {
    }

    public void setText() {
    }

    public void setColor() {
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public CommandController getCommandController() {
        return screen.getCommandController();
    }

    public void setCommandController(CommandController commandController) {
        screen.setCommandController(commandController);
    }

    public void setFocus() {

    }

    public void reconnect() {
        // System.err.println("WANNING: reconnect is called in InnerPanel!!!!");
        // setActive(false);
        // setActive(true);
    }
}
