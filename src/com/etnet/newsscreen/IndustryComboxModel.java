package com.etnet.newsscreen;

import java.util.Collections;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;

import com.etnet.storage.struct.newsstruct.IndustryCode;

/**
 * @classname : IndustryComboModel.java
 * @author : chris
 * @version :
 * @data : 2010-6-13
 */
public class IndustryComboxModel extends DefaultComboBoxModel {
    Vector<IndustryCode> m_vIndustry = new Vector<IndustryCode>();
    Vector<IndustryCode> vIndustry = new Vector<IndustryCode>();
    int m_index = 0;
    private int lang;
    public static IndustryCode NA = new IndustryCode();
    IndustryComparator comparator = new IndustryComparator(true, lang);

    IndustryComboxModel() {// fireContentsChanged();
    }

    public void setIndustry(Vector<IndustryCode> vIndustry, int lang) {
        // if (m_vIndustry != null && m_vIndustry.size() == vIndustry.size()) {
        // return;
        // }
        this.lang = lang;
        this.vIndustry = new Vector<IndustryCode>(vIndustry);
        NA.setCode(null);
        NA.setEnName("N/A");
        comparator.setLang(lang);
        Collections.sort(this.vIndustry, comparator);
        NA.setTcName("\u4e0d\u9069\u7528");
        NA.setScName("\u4e0d\u9002\u7528");
        m_vIndustry.add(NA);
        m_vIndustry.addAll(vIndustry);
        removeAllElements();
        for (int i = 0; i < m_vIndustry.size(); i++) {
            IndustryCode industry = (IndustryCode) m_vIndustry.get(i);
            addElement(industry);
        }
        // super.fireContentsChanged(this, 0, super.getSize() - 1);
    }

    public void fireContentsChanged() {
        super.fireContentsChanged(this, 0, super.getSize() - 1);
    }

    public void setSelectedIndex(int index) {
        if (index == -1) {
            setSelectedItem(null);
        } else {
            setSelectedItem(getElementAt(index));
        }
    }

    public Object getElementAt(int index) {
        m_index = index;
        IndustryCode industry = (IndustryCode) m_vIndustry.get(index);
        // String item = industry.getName(this.lang);
        industry.setLang(lang);
        return industry;
    }

    public Vector<IndustryCode> getM_vIndustry() {
        return m_vIndustry;
    }

    public void setM_vIndustry(Vector<IndustryCode> industry) {
        m_vIndustry = industry;
    }

    public void setLang(int lang) {
        this.lang = lang;
        m_vIndustry.clear();
        NA.setCode(null);
        NA.setEnName("N/A");
        NA.setTcName("\u4e0d\u9069\u7528");
        NA.setScName("\u4e0d\u9002\u7528");
        m_vIndustry.add(NA);
        comparator.setLang(lang);
        Collections.sort(this.vIndustry, comparator);
        m_vIndustry.addAll(this.vIndustry);
        removeAllElements();
        for (int i = 0; i < m_vIndustry.size(); i++) {
            IndustryCode industry = (IndustryCode) m_vIndustry.get(i);
            addElement(industry);
        }
        // this.fireContentsChanged();
    }
    //
    // class IndustryComparator implements Comparator<IndustryCode> {
    //
    // private int lang = 0;
    //
    // IndustryComparator(int lang) {
    // this.lang = lang;
    // }
    //
    // IndustryComparator() {
    // }
    //
    // public int compare(IndustryCode o1, IndustryCode o2) {
    // String string1 = "";
    // String string2 = "";
    // switch (this.lang) {
    // case ResManager.TC:
    // string1 = o1.getTcName();
    // string2 = o2.getTcName();
    // break;
    // case ResManager.ENG:
    // string1 = o1.getEnName();
    // string2 = o2.getEnName();
    // break;
    // default:
    // break;
    // }
    //
    // return string1.compareTo(string2);
    // }
    //
    // public void setLang(int lang) {
    // this.lang = lang;
    // }
    //
    // }

}
