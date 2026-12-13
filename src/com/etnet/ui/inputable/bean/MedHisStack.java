package com.etnet.ui.inputable.bean;

import java.util.Vector;

import javax.swing.SwingUtilities;

public class MedHisStack {
    public static int limitSize = 10;
    private Vector<String> hisVector;

    public MedHisStack() {
        hisVector = new Vector<String>(limitSize);
    }

    public void setHisVector(Vector<String> hisVector) {
        this.hisVector = hisVector;
    }

    public MedHisStack(int limitSize) {
        this.limitSize = limitSize;
        hisVector = new Vector<String>(limitSize);
    }

    public void addHis(final String element) {
        SwingUtilities.invokeLater(new Runnable() {

            public void run() {
                if (hisVector.contains(element.trim())) {
                    hisVector.remove(element.trim());
                }
                hisVector.add(0, element.trim());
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
