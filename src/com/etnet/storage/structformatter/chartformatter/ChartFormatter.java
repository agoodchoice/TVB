package com.etnet.storage.structformatter.chartformatter;

import java.util.List;

import com.etnet.storage.struct.fieldstruct.chartstruct.ChartData;
import com.etnet.storage.structformatter.Formatter;

/**
 * @classname : ChartFormatter.java
 * @author : chris
 * @version :
 * @data : 2010-5-14
 */
public interface ChartFormatter extends Formatter {
    public abstract ChartData setTI(String code, String field, List<String> tiNames);

}
