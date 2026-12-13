package com.etnet.ui.chart.compare.bean;

import com.etnet.ui.chart.commchart.bean.MainChartDataAccess.DataType;

public class DataTypeInfo {

    DataType dataType;
    Boolean isLeftAxis;

    public DataType getDataType() {
        return dataType;
    }

    public void setDataType(boolean isPriceChart) {
        this.dataType = isPriceChart ? DataType.price : DataType.percentage;
    }

    public Boolean isLeftAxis() {
        return isLeftAxis;
    }

    public void setLeftAxis(Boolean isLeftAxis) {
        this.isLeftAxis = isLeftAxis;
    }

    public boolean isPriceCompare() {
        return this.dataType == DataType.price ? true : false;
    }

}
