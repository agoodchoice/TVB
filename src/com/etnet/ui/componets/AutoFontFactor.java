package com.etnet.ui.componets;

public interface AutoFontFactor {
    Double maxRation = 1.0D;
    Double minRation = 0.97D;
    Double autoFactor = 0.5D;

    public Double getMaxRation();

    public Double getMinRation();

    public Double getAutoFactor();
}
