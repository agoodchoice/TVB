package com.etnet.ui.toprank.bean;

import java.text.Collator;
import java.text.RuleBasedCollator;
import java.util.Map;

// import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.StockInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.singlequote.bean.SecurityInfo;
// import com.etnet.ui.translog.Util;

public class AbstractComparator {
    protected RuleBasedCollator collator;
    protected int lang = -1;
    Map<String, StockInfo> allSecMap = StaticDataController.getStockInfoMap();

    protected void setAllSecMap(boolean isHSec) {
        if (isHSec) {
            allSecMap = StaticDataController.getStockInfoMap();
        } else {
            allSecMap = StaticDataController.getAShareStockInfoMap();
        }
    }

    public int compareNameEx(String nameA, String nameB) {
        if (nameA != null && !nameA.equals("") && nameB != null && !nameB.equals("")) {
            if (collator == null || lang != ResManager.getLanguage()) {
                if (ResManager.getLanguage() == ResManager.TC) {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
                } else if (ResManager.getLanguage() == ResManager.SC) {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.SIMPLIFIED_CHINESE);
                } else {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
                }
                lang = ResManager.getLanguage();
            }
            return collator.compare(nameA, nameB) * -ascNum;
        } else {
            if (nameA != null && !nameA.equals(""))
                return -1;
            if (nameB != null && !nameB.equals("")) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareChNameEx(SecurityInfo o1, SecurityInfo o2) {
        StockInfo info1 = allSecMap.get(o1.getCode());
        StockInfo info2 = allSecMap.get(o2.getCode());
        int index1 = info1.getChHighLightEndPostion();
        int index2 = info2.getChHighLightEndPostion();
        if (index1 == -1) {
            index1 = info1.getChSigleHighLightPostion()[info1.getChSigleHighLightPostion().length - 1] + 1;
        }
        if (index2 == -1) {
            index2 = info2.getChSigleHighLightPostion()[info2.getChSigleHighLightPostion().length - 1] + 1;
        }
        String nameA = o1.getSecChiName().substring(index1);
        String nameB = o2.getSecChiName().substring(index2);
        
        // code is added by Rocky. for differnt stock type. stock first, warrant/future second.  
//        
//        int type1 = Util.getSecType(o1.getCode());
//        int type2 = Util.getSecType(o2.getCode());
//        if(type1 != type2) {
//        	int retval = 1;
//        	if(type1 == DataLoadScreen.SEC_TYPE_STOCK) {
//        		retval = -1; 
//        	}
//        	
//        	retval *= -ascNum;
//        	return retval;
//        	
//        }
        
        if (nameA != null && nameB != null) {
            if (collator == null || lang != ResManager.getLanguage()) {
                if (ResManager.getLanguage() == ResManager.TC) {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
                } else if (ResManager.getLanguage() == ResManager.SC) {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.SIMPLIFIED_CHINESE);
                } else {
                    collator = (RuleBasedCollator) Collator.getInstance(java.util.Locale.TRADITIONAL_CHINESE);
                }
                lang = ResManager.getLanguage();
            }
            
            if (collator.compare(nameA, nameB) == 0) {
                return collator.compare(o1.getSecChiName(), o2.getSecChiName()) * -ascNum;
            } else {
                return collator.compare(nameA, nameB) * -ascNum;
            }
            
        } else {
            return 0;
        }
    }

    public int compareNameNoSpace(String nameA, String nameB) {
        nameA = nameA.replace(" ", "");
        nameA = nameA.replace(".", "");
        nameA = nameA.replace("-", "");
        nameB = nameB.replace(" ", "");
        nameB = nameB.replace(".", "");
        nameB = nameB.replace("-", "");
        if (nameA != null && !nameA.equals("") && nameB != null && !nameB.equals("")) {
            return nameA.compareTo(nameB) * -ascNum;
        } else {
            if (nameA != null && !nameA.equals(""))
                return -1;
            if (nameB != null && !nameB.equals("")) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareName(String nameA, String nameB) {
        if (nameA != null && !nameA.equals("") && nameB != null && !nameB.equals("")) {
            return nameA.compareTo(nameB) * -ascNum;
        } else {
            if (nameA != null && !nameA.equals(""))
                return -1;
            if (nameB != null && !nameB.equals("")) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareEnName(SecurityInfo o1, SecurityInfo o2) {
        StockInfo info11 = allSecMap.get(o1.getCode());
        StockInfo info22 = allSecMap.get(o2.getCode());
        int index1 = info11.getEnHighLightEndPostion();
        int index2 = info22.getEnHighLightEndPostion();
        String nameA = o1.getSecEngName().substring(index1);
        String nameB = o2.getSecEngName().substring(index2);
        if (nameA != null && nameB != null) {
            if (nameA.compareTo(nameB) == 0) {
                return o1.getSecEngName().compareTo(o2.getSecEngName()) * -ascNum;
            } else {
                return nameA.compareTo(nameB) * -ascNum;
            }
        } else {
            return 0;
        }
    }

    public int compareCode(String o1, String o2) {
        if (o1 != null && o2 != null) {
            try {
                int code1 = Integer.parseInt(o1);
                int code2 = Integer.parseInt(o2);
                return (code1 - code2) * -ascNum;
            } catch (NumberFormatException ne) {
                return o1.compareTo(o2) * -ascNum;
            }
        } else {
            if (o1 != null)
                return -1;
            if (o2 != null) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareInt(Integer i1, Integer i2) {
        if (i1 != null && i2 != null) {
            int i = i1 - i2;
            if (i > 0) {
                return ascNum;
            }
            if (i < 0) {
                return -ascNum;
            } else
                return 0;
        } else {
            if (i1 != null)
                return -1;
            if (i2 != null) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareDouble(Double d1, Double d2) {
        if (d1 != null && d2 != null) {
            double d = d1 - d2;
            if (d > 0) {
                return -ascNum;
            }
            if (d < 0) {
                return ascNum;
            } else
                return 0;
        } else {
            if (d1 != null)
                return -1;
            if (d2 != null) {
                return 1;
            } else
                return 0;
        }
    }

    public int compareLong(Long l1, Long l2) {
        if (l1 != null && l2 != null) {
            long l = l1 - l2;
            if (l > 0)
                return -ascNum;
            if (l < 0)
                return ascNum;
            else
                return 0;
        } else {
            if (l1 != null)
                return -1;
            if (l2 != null) {
                return 1;
            } else
                return 0;
        }
    }

    boolean isAsc = false;

    public boolean isAsc() {
        return isAsc;
    }

    public int ascNum;

    public void setAsc(boolean isAsc) {
        this.isAsc = isAsc;
        if (isAsc)
            ascNum = -1;
        else
            ascNum = 1;
    }

    public RuleBasedCollator getCollator() {
        return collator;
    }

    public void setCollator(RuleBasedCollator collator) {
        this.collator = collator;
    }

    public int getLang() {
        return lang;
    }

    public void setLang(int lang) {
        this.lang = lang;
    }
}
