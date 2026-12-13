package com.etnet.storage.struct.sortedstruct;

import java.util.Map;

/**
 * It's an interface for the data needs sorting.
 */
public interface SortedStruct {
    public Map getFieldMap();

    public MyComparable getData(String fieldID);

}
