package com.etnet.ui.componets;

import java.awt.Font;
import java.util.Vector;

import javax.swing.JList;
import javax.swing.ListModel;

public class IQList extends JList implements Resizable {
    Font baseFont = null;

    public void setFont(Font font) {
        if (baseFont == null)
            this.setBaseFont(font);
        super.setFont(font);
    }

    public Font getBaseFont() {
        return baseFont;
    }

    public void setBaseFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    public IQList() {
        super();
    }

    public IQList(ListModel dataModel) {
        super(dataModel);
    }

    public IQList(Object[] listData) {
        super(listData);
    }

    public IQList(Vector<?> listData) {
        super(listData);
    }

}
