package com.etnet.ui.monitorlist.multi;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.util.Vector;

import javax.swing.SwingUtilities;

import com.etnet.storage.struct.QuoteQueue;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;
import com.etnet.ui.monitorlist.bean.UnderlyInfo;
import com.etnet.ui.translog.Util;

public class UnderlyingInfoPanel extends IQPanel {
    private IQLabel codeName;
    private IQLabel nameName;
    private IQLabel codeValue;
    private IQLabel nameValue;
    private UnderlyInfo underlyInfo = new UnderlyInfo();

    public UnderlyingInfoPanel() {
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.clearData();
    }

    private void createGUI() {
        codeName = new IQLabel();
        nameName = new IQLabel();

        codeValue = new IQLabel();
        nameValue = new IQLabel();

        Formatter formatter = null;
        formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);
        codeValue.setFormatter(formatter);
        nameValue.setFormatter(formatter);

        this.setLayout(new TableLayout(new double[][] { { 5, 0.3, TableLayout.FILL }, { TableLayout.FILL } }));
        this.add(codeValue, "1, 0");
        this.add(nameValue, "2, 0");
        // this.setLayout(new TableLayout(new double[][] { { 5, TableLayout.PREFERRED, 10, TableLayout.PREFERRED }, {
        // TableLayout.FILL } }));
        // this.add(codeValue, "1, 0");
        // this.add(nameValue, "3, 0");
    }

    public void update(QuoteQueue queue) {
        if (queue != null) {
            QuoteStruct struct = queue.getStruct(0);
            if (struct != null) {
                String code = Util.getDisCode(struct.getCode());
                if (code.equalsIgnoreCase(underlyInfo.getCode())) {
                    underlyInfo.update(struct);
                    // special underlying code, such as "HSI.HSI"
                    if (!code.matches("[0-9]+")) {
                        code = code.substring(code.indexOf(".") + 1);
                    }
                    codeValue.setText(code);
                    nameValue.setText(underlyInfo.getName());

                    // this.revalidate();
                }
            }
        }
    }

    @Override
    public void clearData() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                underlyInfo.clearData();
                codeValue.setText("");
                nameValue.setText("");
            }
        });
    }

    public Vector<String> getFieldIdsVector() {
        Vector<String> vector = new Vector<String>();
        vector.clear();
        vector.add(ResManager.getFieldID("code"));
        vector.add(ResManager.getFieldID("nameTChi"));
        vector.add(ResManager.getFieldID("nameSChi"));
        vector.add(ResManager.getFieldID("nameEng"));
        return vector;
    }

    public void setColor() {
        Color textColor = ResManager.getColor("MonitorListScreen.NoLinkTextColor");
        this.setBackground(ResManager.getColor("QuickFilterSearchBGColor"));
        codeValue.setForeground(textColor);
        nameValue.setForeground(textColor);
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("UnderlyNameFont");
        Font valueFont = ResManager.getFont("UnderlyValueFont");

        codeName.setBaseFont(nameFont);
        nameName.setBaseFont(nameFont);
        codeValue.setBaseFont(valueFont);
        nameValue.setBaseFont(nameFont);
    }

    public void setText() {
        codeName.setText(ResManager.getText("MonitorListScreen.UnderlyCode"));
        nameName.setText(ResManager.getText("MonitorListScreen.UnderlyName"));
    }

    public String getUnderlyingCode() {
        if (underlyInfo != null) {
            return underlyInfo.getCode();
        } else
            return null;
    }

    public void setUnderlyingCode(String underlyingCode) {
        if (underlyInfo != null) {
            underlyInfo.setCode(underlyingCode);
        }
    }
}
