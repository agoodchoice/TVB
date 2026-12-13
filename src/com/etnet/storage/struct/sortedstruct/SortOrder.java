package com.etnet.storage.struct.sortedstruct;

import java.util.ArrayList;
import java.util.List;

/**
 * It's the order for the sorting.
 */
public class SortOrder {

    protected ArrayList<SortFieldInfo> sortInfo = new ArrayList<SortFieldInfo>();

    public void addOrder(SortFieldInfo fieldInfo) {
        this.sortInfo.add(fieldInfo);
    }

    public SortFieldInfo getOrder(int i) {
        SortFieldInfo object = null;
        if (sortInfo.size() != 0) {
            object = sortInfo.get(i);
        }
        return object;
    }

    public void setOrder(int i, SortFieldInfo fieldInfo) {
        if (i < sortInfo.size()) {
            sortInfo.set(i, fieldInfo);
        } else {
            sortInfo.add(i, fieldInfo);
        }
    }

    public SortFieldInfo get(int index) {
        if (index >= size())
            return null;
        return sortInfo.get(index);
    }

    public int size() {
        return sortInfo.size();
    }

    public String toString() {
        String info = "[";
        for (int p = 0; p < sortInfo.size(); p++) {
            SortFieldInfo sfi = sortInfo.get(p);
            if (p != 0) {
                info = info + ", ";
            }
            info = info + "FieldID = " + sfi.getFieldID() + ", Order = " + sfi.getOrder();
        }
        info = info + "]";
        return info;
    }

    public List<String> getAllSortFieldIds() {
        List<String> fieldIdList = new ArrayList<String>();
        String fieldID = null;
        for (SortFieldInfo sfi : sortInfo) {
            fieldID = sfi.getFieldID();
            if (fieldID != null) {
                fieldIdList.add(fieldID);
            }
        }
        return fieldIdList;
    }

    public void clear() {
        if ((sortInfo != null) && (sortInfo.size() > 0)) {
            sortInfo.clear();
        }
    }
}
