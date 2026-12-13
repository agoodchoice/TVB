package com.etnet.ui.chart.commchart.panel.composite.bean;

import com.etnet.ti.TiCalculator;
import com.etnet.ti.TiChandler;
import com.etnet.ti.BBollCalculator.BBollParameter;
import com.etnet.ti.BWCalculator.BWParameter;
import com.etnet.ti.DmiCalculator.DmiParameter;
import com.etnet.ti.EnvCalculator.EnvParameter;
import com.etnet.ti.MacdCalculator.MacdParameter;
import com.etnet.ti.MomCalculator.MomParameter;
import com.etnet.ti.ObvCalculator.ObvParameter;
import com.etnet.ti.PBCalculator.PBParameter;
import com.etnet.ti.RocCalculator.RocParameter;
import com.etnet.ti.SarCalculator.SarParameter;
import com.etnet.ti.SmaCalculator.MaParameter;
import com.etnet.ti.SriCalculator.SriParameter;
import com.etnet.ti.StcCalculator.StcParameter;
import com.etnet.ti.VolCalculator.VolParameter;
import com.etnet.ti.WilliamCalcultor.WillianParameter;
import com.etnet.ui.chart.resource.DataModel;

public class UpdateTiHanderParameter {

    public static void update(DataModel model, boolean isAllSMA) {
        TiCalculator cal = null;
        cal = TiChandler.getCalculator("Vol");
        if (cal != null) {
            VolParameter para = (VolParameter) cal.getBasicPara();
            para.setSmaDay(Integer.parseInt(model.getVolSMA()));
            para.setShowSma(model.isVolAddSMA());
        }

        cal = TiChandler.getCalculator("Sma");
        if (cal != null) {
            MaParameter para = (MaParameter) cal.getBasicPara();
            para.setType(model.getSmaMA());
            if (isAllSMA) {
                para.setSma1(isAllSMA);
                para.setSma2(isAllSMA);
                para.setSma3(isAllSMA);
                para.setSma4(isAllSMA);
                para.setSma5(isAllSMA);
            } else {
                para.setSma1(model.isSma1());
                para.setSma2(model.isSma2());
                para.setSma3(model.isSma3());
                para.setSma4(model.isSma4());
                para.setSma5(model.isSma5());
            }
            para.setDay1(Integer.parseInt(model.getSmaMA1()));
            para.setDay2(Integer.parseInt(model.getSmaMA2()));
            para.setDay3(Integer.parseInt(model.getSmaMA3()));
            para.setDay4(Integer.parseInt(model.getSmaMA4()));
            para.setDay5(Integer.parseInt(model.getSmaMA5()));
        }

        cal = TiChandler.getCalculator("BB");
        if (cal != null) {
            BBollParameter para = (BBollParameter) cal.getBasicPara();
            para.setBollDays(Integer.parseInt(model.getBbintervals()));
            para.setNoStdDev(Double.parseDouble(model.getBbstddev()));
        }

        cal = TiChandler.getCalculator("Sar");
        if (cal != null) {
            SarParameter para = (SarParameter) cal.getBasicPara();
            para.setMaxSpeed(Double.parseDouble(model.getSarMaxAcc()));
            para.setMinSpeed(Double.parseDouble(model.getSarAcc()));
        }

        cal = TiChandler.getCalculator("Dmi");
        if (cal != null) {
            DmiParameter para = (DmiParameter) cal.getBasicPara();
            para.setDayInterval(Integer.parseInt(model.getDmiIntervals()));
            para.setShowADXR(model.isDmiAddADXR());
        }
        cal = TiChandler.getCalculator("Env");
        if (cal != null) {
            EnvParameter para = (EnvParameter) cal.getBasicPara();
            para.setEma(Integer.parseInt(model.getEnvEMA()));
            para.setEnv(Double.parseDouble(model.getEnvEnvelopes()));
        }

        cal = TiChandler.getCalculator("Macd");
        if (cal != null) {
            MacdParameter para = (MacdParameter) cal.getBasicPara();
            para.setDiff(Integer.parseInt(model.getMacdDiff()));
            para.setMacd1(Integer.parseInt(model.getMacd1()));
            para.setMacd2(Integer.parseInt(model.getMacd2()));
        }

        cal = TiChandler.getCalculator("Mom");
        if (cal != null) {
            MomParameter para = (MomParameter) cal.getBasicPara();
            para.setDayInterval(Integer.parseInt(model.getMtmIntervals()));
        }

        cal = TiChandler.getCalculator("Roc");
        if (cal != null) {
            RocParameter para = (RocParameter) cal.getBasicPara();
            para.setDayInterval(Integer.parseInt(model.getRocIntervals()));
        }

        cal = TiChandler.getCalculator("Obv");
        if (cal != null) {
            ObvParameter para = (ObvParameter) cal.getBasicPara();
            para.setbWc(model.isObvPrice());
        }

        cal = TiChandler.getCalculator("Rsi");
        if (cal != null) {
            SriParameter para = (SriParameter) cal.getBasicPara();
            model.setTiPara(para);
        }

        cal = TiChandler.getCalculator("Stc");
        if (cal != null) {
            StcParameter para = (StcParameter) cal.getBasicPara();
            model.setTiPara(para, 1);// StcType =1 --> fast. Other --> slow
        }

        cal = TiChandler.getCalculator("Stc2");
        if (cal != null) {
            StcParameter para = (StcParameter) cal.getBasicPara();
            model.setTiPara(para, 0);
        }

        cal = TiChandler.getCalculator("Will");
        if (cal != null) {
            WillianParameter para = (WillianParameter) cal.getBasicPara();
            para.setN_diff(Integer.parseInt(model.getWilliamIntervals()));
            para.setSmaDay(Integer.parseInt(model.getWilliamSMA()));
            para.setShowSma(model.isWilliamAddSMA());
        }

        cal = TiChandler.getCalculator("BW");
        if (cal != null) {
            BWParameter para = (BWParameter) cal.getBasicPara();
            para.setBollDays(Integer.parseInt(model.getBbintervals()));
            para.setNoStdDev(Double.parseDouble(model.getBbstddev()));
        }

        cal = TiChandler.getCalculator("PB");
        if (cal != null) {
            PBParameter para = (PBParameter) cal.getBasicPara();
            para.setBollDays(Integer.parseInt(model.getBbintervals()));
            para.setNoStdDev(Double.parseDouble(model.getBbstddev()));
        }
    }
}
