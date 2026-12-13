package com.etnet.ui.inputable.bean;

import java.util.Vector;

import javax.swing.SwingUtilities;

public class HisStack {
    public static int limitSize = 10;
    private Vector<String> hisVector;

    public HisStack() {
        hisVector = new Vector<String>(limitSize);
    }

    public void setHisVector(Vector<String> hisVector) {
        this.hisVector = hisVector;
    }

    public HisStack(int limitSize) {
        this.limitSize = limitSize;
        hisVector = new Vector<String>(limitSize);
    }

    public void addHis(final String element) {
        SwingUtilities.invokeLater(new Runnable() {

            public void run() {
                String tempElement = element;
                if (tempElement.indexOf("SH.") >= 0) {
                    tempElement = tempElement.substring(3);
                }
                if (hisVector.contains(tempElement.trim())) {
                    hisVector.remove(tempElement.trim());
                }
                hisVector.add(0, tempElement.trim());
                if (hisVector.size() > limitSize) {
                    hisVector.remove(limitSize);
                }
            }

        });

    }

    public Vector<String> getVector() {
        return hisVector;
    }

    public int getSize() {
        return hisVector.size();
    }

    public boolean contains(String code) {
        return hisVector.contains(code);
    }
}
