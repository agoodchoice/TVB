package com.etnet.ui.chart.tvchart;

import com.etnet.ui.chart.resource.DataModel;

public class DataModelCopy {

    public static void copyChartColour(DataModel newModel, DataModel oldModel) {
        newModel.getCurrentColorConfig().setShapeCandleUpperColor(
                                                                  oldModel.getCurrentColorConfig()
                                                                          .getShapeCandleUpperColor());
        newModel.getCurrentColorConfig().setShapeCandleLowerColor(
                                                                  oldModel.getCurrentColorConfig()
                                                                          .getShapeCandleLowerColor());
        newModel.getCurrentColorConfig().setShapeHighLowColor(oldModel.getCurrentColorConfig().getShapeHighLowColor());
        newModel.getCurrentColorConfig().setShapeLineColor(oldModel.getCurrentColorConfig().getShapeLineColor());
        newModel.getCurrentColorConfig().setShapeAreaColor(oldModel.getCurrentColorConfig().getShapeAreaColor());
    }

    public static void copyBBW(DataModel newModel, DataModel oldModel) {
        newModel.setBbwintervals(oldModel.getBbintervals());
        newModel.setBbwstddev(oldModel.getBbstddev());
    }

    public static void copyBB(DataModel newModel, DataModel oldModel) {
        newModel.setBbintervals(oldModel.getBbintervals());
        newModel.setBbstddev(oldModel.getBbstddev());

        newModel.getCurrentColorConfig().setTiBBLowerColor(oldModel.getCurrentColorConfig().getTiBBLowerColor());
        newModel.getCurrentColorConfig().setTiBBUpperColor(oldModel.getCurrentColorConfig().getTiBBUpperColor());
        newModel.getCurrentColorConfig().setTiBBMiddleColor(oldModel.getCurrentColorConfig().getTiBBMiddleColor());
        newModel.getCurrentColorConfig().setTiPBPbColor(oldModel.getCurrentColorConfig().getTiPBPbColor());
        newModel.getCurrentColorConfig().setTiBWBwColor(oldModel.getCurrentColorConfig().getTiBWBwColor());
    }

    public static void copyDMI(DataModel newModel, DataModel oldModel) {
        newModel.setDmiIntervals(oldModel.getDmiIntervals());
        newModel.setDmiAddADXR(oldModel.isDmiAddADXR());

        newModel.getCurrentColorConfig().setTiDMIDiPColor(oldModel.getCurrentColorConfig().getTiDMIDiPColor());
        newModel.getCurrentColorConfig().setTiDMIDiNColor(oldModel.getCurrentColorConfig().getTiDMIDiNColor());
        newModel.getCurrentColorConfig().setTiDMIAdxColor(oldModel.getCurrentColorConfig().getTiDMIAdxColor());
        newModel.getCurrentColorConfig().setTiDMIAdxrColor(oldModel.getCurrentColorConfig().getTiDMIAdxrColor());
    }

    public static void copySMAText(DataModel newModel, DataModel oldModel) {
        newModel.setSmaMA1(oldModel.getSmaMA1());
        newModel.setSmaMA2(oldModel.getSmaMA2());
        newModel.setSmaMA3(oldModel.getSmaMA3());
        newModel.setSmaMA4(oldModel.getSmaMA4());
        newModel.setSmaMA5(oldModel.getSmaMA5());
    }

    public static void copyENV(DataModel newModel, DataModel oldModel) {
        newModel.setEnvEMA(newModel.getEnvEMA());
        newModel.setEnvEnvelopes(newModel.getEnvEnvelopes());
        newModel.getCurrentColorConfig().setTiENVUpperColor(oldModel.getCurrentColorConfig().getTiENVUpperColor());
        newModel.getCurrentColorConfig().setTiENVLowerColor(oldModel.getCurrentColorConfig().getTiENVLowerColor());
        newModel.getCurrentColorConfig().setTiENVMiddleColor(oldModel.getCurrentColorConfig().getTiENVMiddleColor());
    }

    public static void copyMTM(DataModel newModel, DataModel oldModel) {
        newModel.setMtmIntervals(oldModel.getMtmIntervals());
        newModel.getCurrentColorConfig().setTiMOMMomColor(oldModel.getCurrentColorConfig().getTiMOMMomColor());
    }

    public static void copyOBV(DataModel newModel, DataModel oldModel) {
        newModel.setObvPrice(oldModel.isObvPrice());
        newModel.getCurrentColorConfig().setTiOBVObvColor(oldModel.getCurrentColorConfig().getTiOBVObvColor());
    }

    public static void copyROC(DataModel newModel, DataModel oldModel) {
        newModel.setRocIntervals(oldModel.getRocIntervals());
        newModel.getCurrentColorConfig().setTiROCRocColor(oldModel.getCurrentColorConfig().getTiROCRocColor());
    }

    public static void copyRSI(DataModel newModel, DataModel oldModel) {
        newModel.setRsi1(oldModel.getRsi1());
        newModel.setRsiIntervals(oldModel.getRsiIntervals());
        newModel.setRsiSMA(oldModel.getRsiSMA());
        newModel.setRsiAddSMA(oldModel.isRsiAddSMA());

        newModel.getCurrentColorConfig().setTiRSIRsiColor(oldModel.getCurrentColorConfig().getTiRSIRsiColor());
        newModel.getCurrentColorConfig().setTiRSISma5Color(oldModel.getCurrentColorConfig().getTiRSISma5Color());

        newModel.setRsi2(oldModel.getRsi2());
        newModel.setRsiIntervals2(oldModel.getRsiIntervals2());

        newModel.setRsiSMA2(oldModel.getRsiSMA2());

        newModel.setRsiAddSMA2(oldModel.isRsiAddSMA2());

        newModel.getCurrentColorConfig().setTiRSIRsiColor2(oldModel.getCurrentColorConfig().getTiRSIRsiColor2());
        newModel.getCurrentColorConfig().setTiRSISma5Color2(oldModel.getCurrentColorConfig().getTiRSISma5Color2());
    }

    public static void copySAR(DataModel newModel, DataModel oldModel) {
        newModel.setSarAcc(oldModel.getSarAcc());
        newModel.setSarMaxAcc(oldModel.getSarMaxAcc());

        newModel.getCurrentColorConfig().setTiSARSarColor(oldModel.getCurrentColorConfig().getTiSARSarColor());
    }

    public static void copyMACD(DataModel newModel, DataModel oldModel) {
        newModel.setMacd1(oldModel.getMacd1());
        newModel.setMacd2(oldModel.getMacd2());
        newModel.setMacdDiff(oldModel.getMacdDiff());
        newModel.getCurrentColorConfig().setTiMACD1Color(oldModel.getCurrentColorConfig().getTiMACD1Color());
        newModel.getCurrentColorConfig().setTiMACD2Color(oldModel.getCurrentColorConfig().getTiMACD2Color());
        newModel.getCurrentColorConfig().setTiMACDAboveDiffColor(
                                                                 oldModel.getCurrentColorConfig()
                                                                         .getTiMACDAboveDiffColor());
        newModel.getCurrentColorConfig().setTiMACDBelowDiffColor(
                                                                 oldModel.getCurrentColorConfig()
                                                                         .getTiMACDBelowDiffColor());
    }

    public static void copySTC(DataModel newModel, DataModel oldModel) {
        newModel.setStck(oldModel.getStck());
        newModel.setStcd(oldModel.getStcd());
        newModel.setStcsd(oldModel.getStcsd());
        newModel.setStcsk(oldModel.getStcsk());

        newModel.getCurrentColorConfig().setTiSTCSkColor(oldModel.getCurrentColorConfig().getTiSTCSkColor());
        newModel.getCurrentColorConfig().setTiSTCSdColor(oldModel.getCurrentColorConfig().getTiSTCSdColor());
        newModel.getCurrentColorConfig().setTiSTCSkColor2(oldModel.getCurrentColorConfig().getTiSTCSkColor2());
        newModel.getCurrentColorConfig().setTiSTCSdColor2(oldModel.getCurrentColorConfig().getTiSTCSdColor2());
    }

    public static void copyWILL(DataModel newModel, DataModel oldModel) {
        newModel.setWilliamIntervals(oldModel.getWilliamIntervals());
        newModel.setWilliamSMA(oldModel.getWilliamSMA());
        newModel.setWilliamAddSMA(oldModel.isWilliamAddSMA());

        newModel.getCurrentColorConfig().setTiWILLIAMRColor(oldModel.getCurrentColorConfig().getTiWILLIAMRColor());
        newModel.getCurrentColorConfig()
                .setTiWILLIAMSma5Color(oldModel.getCurrentColorConfig().getTiWILLIAMSma5Color());
    }

    public static void copyVol(DataModel newModel, DataModel oldModel) {
        newModel.setVolSMA(oldModel.getVolSMA());
        newModel.setVolAddSMA(oldModel.isVolAddSMA());

        newModel.getCurrentColorConfig().setTiVOLAvg5Color(oldModel.getCurrentColorConfig().getTiVOLAvg5Color());
        newModel.getCurrentColorConfig().setTiVOLInMainColor(oldModel.getCurrentColorConfig().getTiVOLInMainColor());
    }

    public static void copyEdtorStatus(DataModel newModel, DataModel oldModel) {
        newModel.setChartClose(oldModel.isChartClose());
        newModel.setChartMax(oldModel.isChartMax());
        newModel.setChartMin(oldModel.isChartMin());
        newModel.setChartOpen(oldModel.isChartOpen());
        newModel.setChartState(oldModel.getChartState());
        newModel.setChartTreadLine(oldModel.getChartTreadLine());
        newModel.setChartParalielLine(oldModel.getChartParalielLine());
        newModel.setLineTrend(oldModel.isLineTrend());
        newModel.setParallelSegment(oldModel.isParallelSegment());
        newModel.setApproxStr(oldModel.getApproxStr());
    }

    public static void copyDataModelExceptSMA(DataModel newModel, DataModel oldModel) {
        newModel.getDarkChartColorConfig().setValue(oldModel.getDarkChartColorConfig());
        newModel.getLightChartColorConfig().setValue(oldModel.getLightChartColorConfig());
        newModel.setChartColorTheme(oldModel.getChartColorTheme());
        newModel.setTv3ShowStyle(oldModel.getTv3ShowStyle());
        // rightDataModel.setTv3ShowStyle(leftChartPanel.chartPanel.getDataModel().getTv3ShowStyle());
        
        copyChartColour(newModel, oldModel);
        copyBBW(newModel, oldModel);
        copyBB(newModel, oldModel);
        copyDMI(newModel, oldModel);
        copyENV(newModel, oldModel);
        copyMTM(newModel, oldModel);
        copyOBV(newModel, oldModel);
        copyROC(newModel, oldModel);
        copyRSI(newModel, oldModel);
        copySAR(newModel, oldModel);
        copyMACD(newModel, oldModel);
        copySTC(newModel, oldModel);
        copyWILL(newModel, oldModel);
        copyVol(newModel, oldModel);
        copyEdtorStatus(newModel, oldModel);
    }

}
