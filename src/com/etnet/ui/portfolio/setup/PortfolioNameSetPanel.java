package com.etnet.ui.portfolio.setup;

import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.reflect.InvocationTargetException;
import java.util.Vector;

import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.InnerPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.miq.medportfolio.defaultscreen.MedPortfolioPanel;
import com.etnet.ui.miq.medportfolio.dualquote.MiqPortfolioPanel4DQ;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel;
import com.etnet.ui.portfolio.defaultscreen.PortfolioPanel.UpdateType;
import com.etnet.ui.portfolio.multiQuotePortfolio.MultiPortfolioPanel;
import com.etnet.ui.translog.Util;

public class PortfolioNameSetPanel extends ActivePanel {
    SetupPanel setupPanel;

    public PortfolioNameSetPanel() {
        setText();
        setColor();
        setFont();
        createGUI();
    }

    IQTextField nameTextField = new IQTextField();
    // add by stephen
    IQTextField nameTextField_Backup = new IQTextField();
    IQLabel textLabel = new IQLabel();

    Font labelFont;
    Font textFieldFont;

    Color bgColor;
    Color textFieldColor;
    double autoResizeRatio=IQController.monitorRatio;

    public void createGUI() {
        double height = 328;
        double width = 681;
        double[][] size = { { 12 / width, 140 / width, 419 / width },
                { 10 / height, 26 / height, 7 / height, 27 / height, 258 / height } };
        this.setLayout(new UnResizableTableLayout(size));
        this.setBackground(bgColor);
        this.add(textLabel, "1,1");
        this.add(nameTextField, "1,3");

        nameTextField.setBackground(textFieldColor);
        nameTextField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                save();
            }
        });
    }

    public static void main(String[] args) {
        Util.testPanel(new PortfolioNameSetPanel(), 581, 328);
    }

    boolean isActive = false;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        if (isActive != this.isActive) {
            this.isActive = isActive;
            if (isActive) {
                Vector<String> list = setupPanel.getPortfolioNameList();
                nameTextField.setText(list.get(setupPanel.getPortfolioCode() - 1));
                nameTextField_Backup.setText(list.get(setupPanel.getPortfolioCode() - 1));
                if (setupPanel.getPortfolioCode() == Util.getPortfolioAShareCode()) {
                    nameTextField.setEnabled(false);
                } else {
                    nameTextField.setEnabled(true);
                }
                setupPanel.changeSaveButtonState(setupPanel.getPortfolioCode());
                // Add by stephen
                setupPanel.setPortfolioCode(setupPanel.getPortfolioCode());

            } else {
                cancel();
            }
        }
    }

    public void update(DataStruct obj) throws InterruptedException, InvocationTargetException {
    }

    public void cancel() {
        nameTextField.setText("");
    }

    public void reset() {
        ;
    }

    String insertPortfolioMessage;
    String nameExistsMessage;
    String stringLengthValidateStr;
    String inValidReNameCharacter;

    /**
     * @author : jason
     * @date : 2011-02-16
     * @description: should not allow save the special characters,such as ',', '(', '@', '#', '%',space, etc...
     */
    private boolean isValidStr(char str) {
        boolean isValid = false;
        int strLength = invalidChar.length;
        for (int i = 0; i < strLength; i++) {
            if (str == invalidChar[i]) {
                isValid = false;
                break;
            } else {
                isValid = true;
            }
        }
        return isValid;
    }

    public static final char[] invalidChar = { '%', ',', '.', '/', '\\', '~', '!', '@', '$', '^', '*', '(', ')', '|',
            ' ' };

    public void save() {
        // String text = nameTextField.getText().trim();
        String text = nameTextField.getText();
        if (text.equals("")) {
            Util.showMessageDialog(this, insertPortfolioMessage);
            return;
        }

        int stringLength = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c > 0X0100) {
                stringLength += 2;
            } else {
                stringLength++;
            }
        }

        for (int j = 0; j < text.length(); j++) {
            char c = text.charAt(j);
            if (!this.isValidStr(c)) {
                Util.showMessageDialog(this, inValidReNameCharacter);
                return;
            }
        }

        if (stringLength > 20) {
            Util.showMessageDialog(this, stringLengthValidateStr);
            return;
        }

        Vector<String> list = setupPanel.getPortfolioNameList();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equals(text)) {
                Util.showMessageDialog(this, nameExistsMessage);
                return;
            }
        }
        boolean successedFlag = false;
        if (Parameters.isBOC) {
            successedFlag = setupPanel.getScreen().getCommandController()
                    .changePortNameBOC(setupPanel.getPortfolioCode(), text);
        } else {
            successedFlag = setupPanel.getScreen().getCommandController().changePortName(setupPanel.getPortfolioCode(),
                                                                                         text);
        }
        if (successedFlag) {
            Util.showMessageDialog(this, sucToSaveStr);
            nameTextField.setText("");
            list.set(setupPanel.getPortfolioCode() - 1, text);
            InnerPanel outterPanel = setupPanel.getScreen();
            if (outterPanel instanceof PortfolioPanel) {
                list = ((PortfolioPanel) outterPanel).getTopPanel().getPortfolioNameList();
            } else if (outterPanel instanceof MedPortfolioPanel) {
                list = ((MedPortfolioPanel) outterPanel).getTopPanel().getPortfolioNameList();
            } else if (outterPanel instanceof MultiPortfolioPanel) {
                list = ((MultiPortfolioPanel) outterPanel).getTopPanel().getPortfolioNameList();
            } else if (outterPanel instanceof MiqPortfolioPanel4DQ) {
                list = ((MiqPortfolioPanel4DQ) outterPanel).getTopPanel().getPortfolioNameList();
            }

            list.set(setupPanel.getPortfolioCode() - 1, text);
            setupPanel.changePorfolioName();
            // some problem
            if (!setupPanel.getScreen().isActive()) {
                setupPanel.updateScreen(UpdateType.NAME);
            }
        } else {
            Util.showMessageDialog(this, failToSaveStr);
        }
    }

    String failToSaveStr;
    String sucToSaveStr;

    public void changePortfolio(int portfolioCode) {
        this.setActive(false);
        this.setActive(true);
    }

    public void setText() {
        textLabel.setText(ResManager.getText("PortfolioScreen.setup.newPortfolioName"));
        insertPortfolioMessage = ResManager.getText("PortfolioScreen.setup.inputPortfolioName");
        nameExistsMessage = ResManager.getText("PortfolioScreen.setup.nameExist");
        failToSaveStr = ResManager.getText("PortfolioScreen.setup.storeFail");
        sucToSaveStr = ResManager.getText("PortfolioScreen.setup.storeSuc");
        stringLengthValidateStr = ResManager.getText("PortfolioScreen.setup.stringLengthValidate");
        inValidReNameCharacter = ResManager.getText("PortfolioScreen.setup.inValidReNameChar");
    }

    public void setColor() {
        bgColor = new Color(234, 234, 234);
        // bgColor = ResManager.getColor("PortfolioNameSetPanelBgColor");
        textFieldColor = Color.WHITE;
        // Color textLabelFGColor = ResManager.getColor("textLabelFGColor");
        // textLabel.setForeground(textLabelFGColor);
        textLabel.setForeground(Color.BLACK);
    }

    public void setFont() {
        labelFont = ResManager.getFont("PortfolioScreen.setup.commonFont",autoResizeRatio);
        textFieldFont = ResManager.getFont("PortfolioScreen.setup.tableChiTextFont",autoResizeRatio);

        nameTextField.setFont(textFieldFont);
        textLabel.setFont(labelFont);
    }

    public SetupPanel getSetupPanel() {
        return setupPanel;
    }

    public void setParentPanel(SetupPanel setupPanel) {
        this.setupPanel = setupPanel;
    }

    public void setSetupPanel(SetupPanel setupPanel) {
        this.setupPanel = setupPanel;
    }

    // add by stephen
    public IQTextField getNameTextField() {
        return nameTextField;
    }

    public IQTextField getNameTextField_Backup() {
        return nameTextField_Backup;
    }

}
