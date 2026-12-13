package com.etnet.ui.securitylist.bean;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.translog.Util;

public class SecurityInfo {
    private String code;
    private String industryCode;

    public String getIndustryName() {
        if (Util.getSecType(this.getCode()) == DataLoadScreen.SEC_TYPE_STOCK) {
            if (StaticDataController.isAShareCode(code)) {
                return StaticDataController.getAShareIndustryName(this.getIndustryCode(), ResManager.getLanguage());
            }
            return Util.getIndustryName(this.getIndustryCode());
        } else {
            return "";
        }
    }

    public String getSecEngName() {
        return Util.getSecName(this.code, ResManager.ENG);
    }

    public String getSecChiName() {
        return Util.getSecChiName(this.code);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIndustryCode() {
        return industryCode;
    }

    public void setIndustryCode(String industryCode) {
        this.industryCode = industryCode;
    }
}
