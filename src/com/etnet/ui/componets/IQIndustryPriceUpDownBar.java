package com.etnet.ui.componets;

import com.etnet.storage.struct.fieldstruct.PriceUDStruct;

public class IQIndustryPriceUpDownBar extends IQRatioBar implements Refreshable {
    public IQIndustryPriceUpDownBar() {
        this(3);
    }

    public IQIndustryPriceUpDownBar(int totalRegions) {
        super(totalRegions);
    }

    public void refresh(String fieldID, Object value, boolean isSnapshot) {
        refresh(fieldID, value);
    }

    public void refresh(String fieldID, Object value) {
        // System.out.println("[IQIndustryPriceUpDownBar] refresh id = " + fieldID + ", value = " + value);
        if (value != null) {
            PriceUDStruct struct = (PriceUDStruct) value;
            int upNum = 0;
            int unchangeNum = 0;
            int downNum = 0;
            double[] percents = new double[3];
            if (struct != null) {
                upNum = struct.getUp().intValue();
                unchangeNum = struct.getNo().intValue();
                downNum = struct.getDown().intValue();
            }

            int total = upNum + unchangeNum + downNum;
            if (total != 0) {
                percents[0] = (double) upNum / total;
                percents[1] = (double) unchangeNum / total;
                percents[2] = (double) downNum / total;
            } else {
                percents[0] = 0;
                percents[1] = 0;
                percents[2] = 0;
            }
            // System.out.println("[IQIndustryPriceUpDownBar] upNum = " + upNum + ", unchangeNum = " + unchangeNum +
            // ", downNum = " + downNum);
            // System.out.println("[IQIndustryPriceUpDownBar] percents[0] = " + percents[0] + ", percents[1] = " +
            // percents[1] + ", percents[2] = " + percents[2]);
            this.setTextValueArray(new String[] { upNum + "", unchangeNum + "", downNum + "" });
            this.setRatioValueArray(new double[] { percents[0], percents[1], percents[2] });
            this.repaint();
        }
    }
}
