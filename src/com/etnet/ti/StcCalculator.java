package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

public class StcCalculator extends TiCalculator {
    public StcParameter para = new StcParameter();
    public int type = 1;
    private ArrayList[] resultData = new ArrayList[2];

    private String[] subTiName = { "%K", "%D" };

    StcCalculator(int type) {
        this.type = type;
        if (type != 1) {// slow STC
            subTiName = new String[] { "%SK", "%SD" };
        }
    }

    // Override.
    @Override
    public String[] getSubTiName() {

        String subTiNameTemp[] = para.getSubTiName();

        if (subTiNameTemp != null && subTiNameTemp.length > 0) {
            subTiName = subTiNameTemp;
        }

        return subTiName;
    }

    // Override
    @Override
    public TiParameter getBasicPara() {
        return para;
    }

    public void setParameter(StcParameter para_in) {
        para = para_in;
    }

    public StcParameter getParameter() {

        return para;
    }

    @Override
    public List[] GetTIdata() {
        if (para == null || oringalData == null || oringalData.getHighList() == null
                || oringalData.getLowList() == null || oringalData.getCloseList() == null) {
            return null;
        }

        List<Double> cList = oringalData.getCloseList();
        List<Double> hList = oringalData.getHighList();
        List<Double> lList = oringalData.getLowList();
        ArrayList<Double> stclist = new ArrayList<Double>();
        ArrayList<Double> emalist = new ArrayList<Double>();
        ArrayList<Double> emalist1 = new ArrayList<Double>();
        if (para.getType() == 1)// Fast STC
        {
            para.RemovePara("Stc");
            para.setPara("Stc", para.iPC_K_Day + "%K", "%K");
            para.setPara("Stc", para.iPC_D_Day + "%D", "%D");
            para.setPara("Stc", "STC(Fast)", "");
            boolean bRet = MultiCalculator.calculateSto(cList, hList, lList, stclist, emalist, para.getKDay(), para
                    .getDDay());
            if (bRet) {
                resultData[0] = stclist;
                resultData[1] = emalist;
            }
        } else {// slow STC
            para.RemovePara("Stc2");
            para.setPara("Stc2", para.iPC_pK_Day + "%SK", "%SK");
            para.setPara("Stc2", para.iPC_pD_Day + "%SD", "%SD");
            para.setPara("Stc2", "STC(Slow)", "");
            boolean bRet = MultiCalculator.calculateStoSlow(cList, hList, lList, stclist, emalist, emalist1, para
                    .getpKDay(), para.getpDDay());
            if (bRet) {
                resultData[0] = emalist;
                resultData[1] = emalist1;
            }
        }
        return resultData;
    }

    public class StcParameter extends TiParameter {
        int iPC_K_Day = 18;
        int iPC_D_Day = 5;
        int iType = 0;// 0--slow,1--fast
        int iPC_pK_Day = 18;
        int iPC_pD_Day = 5;

        // int msa[] = null;// {5,10,15};

        public int getKDay() {
            return this.iPC_K_Day;
        }

        public int getDDay() {
            return this.iPC_D_Day;
        }

        public int getpKDay() {
            return this.iPC_pK_Day;
        }

        public int getpDDay() {
            return this.iPC_pD_Day;
        }

        public int getType() {
            return this.iType;
        }

        public void setKDay(int iDay) {
            this.iPC_K_Day = iDay;
        }

        public void setDDay(int iDay) {
            this.iPC_D_Day = iDay;
        }

        public void setpKDay(int iDay) {
            this.iPC_pK_Day = iDay;
        }

        public void setpDDay(int iDay) {
            this.iPC_pD_Day = iDay;
        }

        public void setType(int type) {
            this.iType = type;
        }
    }

}
