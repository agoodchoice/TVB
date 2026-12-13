package com.etnet.storage.staticdata;

import java.util.Comparator;

import com.etnet.ui.ResManager;

public class IndexBaseInfo implements Comparable {
    String level;
    String code;
    String enName = "";
    String tcName;
    String scName;
    String position;

    static final private String SpererateString = " - ";
    String fullEnName = null;
    String fullTcName = null;
    String fullScName = null;
    Integer underlyingStockCode = 0;
    String displayCode = "";

    // public String getSimpleEnName() {
    // String retStr=this.enName;
    // if(this.simpleEnName == null) {
    // String[] names= retStr.split(SpererateString);
    // if(names.length >= 2) {
    // retStr = names[1];
    // }
    // this.simpleEnName =retStr;
    // }
    //        
    // return retStr;
    // }
    //
    //
    // public String getSimpleScName() {
    // String retStr=this.scName;
    // if(this.simpleScName == null) {
    // String[] names= retStr.split(SpererateString);
    // if(names.length >= 2) {
    // retStr = names[1];
    // }
    // this.simpleScName =retStr;
    // }
    //        
    // return retStr;
    // }
    //    
    // public String getSimpleTcName() {
    // String retStr=this.tcName;
    // if(this.simpleTcName == null) {
    // String[] names= retStr.split(SpererateString);
    // if(names.length >= 2) {
    // retStr = names[1];
    // }
    // this.simpleTcName =retStr;
    // }
    //        
    // return retStr;
    // }
    //
    // public String getScSimpleName() {
    // return scSimpleName;
    // }
    //
    // public void setScSimpleName(String scSimpleName) {
    // this.scSimpleName = scSimpleName;
    // }
    //
    // String scSimpleName = null;

    public Integer getUnderlyingStockCode() {
        return underlyingStockCode;
    }

    public void setUnderlyingStockCode(Integer underlyingStockCode) {
        this.underlyingStockCode = underlyingStockCode;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getCode() {
        return code;
    }

    public String getShowCode() {
        if (code != null) {
            if (code.startsWith("HSIS.")) {
                return code.substring(5);
            } else if (code.startsWith("S&P.")) {
                return code.substring(4);
            } else
                return code;
        }

        return null;
    }

    public String getAHFTDispCode() {
        if (code != null) {
            String[] names = this.fullTcName.split(SpererateString);
            if (names.length >= 2) {
                String[] codeFNames = names[0].split(" ");
                if (codeFNames.length == 2) {
                    return codeFNames[1];
                }
                return names[0];
            }
        }

        return null;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = enName;
    }

    public String getTcName() {
        return tcName;
    }

    public void setTcName(String tcName) {
        this.tcName = tcName;
    }

    public String getScName() {
        return scName;
    }

    public void setScName(String scName) {
        this.scName = scName;
    }

    public String toString() {
        String printString = "level: " + level;
        printString += " ,code: " + code;
        printString += " ,enName: " + enName;
        printString += " ,tcName: " + tcName;
        printString += " ,scName: " + scName;
        printString += " ,position: " + position;
        printString += " ,SpererateString: " + SpererateString;
        printString += " ,fullEnName: " + fullEnName;
        printString += " ,fullTcName: " + fullTcName;
        printString += " ,fullScName: " + fullScName;
        printString += " ,underlyingStockCode: " + underlyingStockCode;
        printString += " ,displayCode: " + displayCode;
        printString += "\n";
        return printString;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getName() {
        int lang = ResManager.getLanguage();
        String finalName = this.getFullEnName();
        String name = finalName;
        if (lang == ResManager.TC) {
            name = this.getFullTcName();
            if (name != null && name.length() > 0) {
                finalName = name;
            }
        }

        if (lang == ResManager.SC) {
            name = this.getFullScName();
            if (name != null && name.length() > 0) {
                finalName = name;
            }
        }

        return finalName;
    }

    public boolean equals(Object obj) {
        boolean ret = false;
        if (obj instanceof IndexBaseInfo) {
            IndexBaseInfo info = (IndexBaseInfo) obj;
            ret = (info.code == this.code || (this.code != null && this.code.equals(info.code)));
        }
        return ret;
    }

    //This funtion is mainly for DataloadScreen to filter duplicated record, when reconnection.
    public boolean isSame4Filter(IndexBaseInfo info) {
        boolean ret = info.code.equalsIgnoreCase(this.code) && info.level.equalsIgnoreCase(this.level)
                && info.position.equalsIgnoreCase(this.position);

        //        if(Parameters.isRepeatMode  &&  info.code.indexOf("FHSI1")>=0 && this.code.indexOf("FHSI1")>=0){
        //            System.err.println("info.code=" + info.code +"| this.code=" +this.code +" |info.level=" +info.level +" | this.level=" +this.level +" | info.position =" + info.position  +" |this.position=" + this.position
        //                               +"\t ret=" +ret);
        //            System.err.println("====================================================");
        //            System.err.println(info);
        //            System.err.println("---------------------");
        //            System.err.println(this);
        //            System.err.println("====================================================");
        //        }

        return ret;
    }

    public String getFullName() {
        String fullName = "";

        if (ResManager.getLanguage() == ResManager.SC) {
            fullName = this.fullScName;
        } else if (ResManager.getLanguage() == ResManager.TC) {
            fullName = this.fullTcName;
        } else if (ResManager.getLanguage() == ResManager.ENG) {
            fullName = this.fullEnName;
        }

        return fullName;
    }

    public String getFullEnName() {
        return fullEnName;
    }

    public void setFullEnName(String fullEnName) {
        this.fullEnName = fullEnName;
        this.enName = this.fullEnName;

        if (this.fullEnName != null) {
            String[] names = this.fullEnName.split(SpererateString);
            if (names.length >= 2) {
                this.enName = names[1];

                if (this.displayCode == null || this.displayCode.length() < 1) {
                    this.displayCode = names[0];
                }
            }
        }
    }

    public String getFullTcName() {
        return fullTcName;
    }

    public void setFullTcName(String fullTcName) {
        this.fullTcName = fullTcName;
        this.tcName = this.fullTcName;

        if (this.fullTcName != null) {
            String[] names = this.fullTcName.split(SpererateString);
            if (names.length >= 2) {
                this.tcName = names[1];

                if (this.displayCode == null || this.displayCode.length() < 1) {
                    this.displayCode = names[0];
                }

            }
        }
    }

    public String getFullScName() {
        return fullScName;
    }

    public String getDisplayCode() {
        return displayCode;
    }

    public void setFullScName(String fullScName) {
        this.fullScName = fullScName;
        this.scName = this.fullScName;

        if (this.fullScName != null) {
            String[] names = this.fullScName.split(SpererateString);
            if (names.length >= 2) {
                this.scName = names[1];

                if (this.displayCode == null || this.displayCode.length() < 1) {
                    this.displayCode = names[0];
                }

            }
        }
    }

    public static class SortByEnName implements Comparator {
        public int compare(Object obj1, Object obj2) {
            IndexBaseInfo info1 = (IndexBaseInfo) obj1;
            IndexBaseInfo info2 = (IndexBaseInfo) obj2;
            int ret = -1;
            if (info1.getEnName() != null) {
                ret = info1.getEnName().compareTo(info2.getEnName());
            }
            return ret;
        }
    }

    public static class SortByStockCode implements Comparator {
        public int compare(Object obj1, Object obj2) {
            IndexBaseInfo info1 = (IndexBaseInfo) obj1;
            IndexBaseInfo info2 = (IndexBaseInfo) obj2;
            Integer code1 = info1.getUnderlyingStockCode();
            Integer code2 = info2.getUnderlyingStockCode();

            // try {
            // code1= Integer.parseInt(info1);
            // } catch (NumberFormatException e) {
            // code1 =0;
            // }
            //                  
            // try {
            // code2= Integer.parseInt(info2.getCode());
            // } catch (NumberFormatException e) {
            // code2 =0;
            // }
            //              
            // System.err.println("code1=" + code1 + "\t code2=" + code2);
            // System.err.println("code1=" + info1.getCode() + "\t code2=" + info2.getCode());

            return code1.compareTo(code2);
        }
    }

    public int compareTo(Object obj) {

        IndexBaseInfo info = (IndexBaseInfo) obj;
        Integer pos1 = 0;
        Integer pos2 = 0;

        try {
            pos1 = Integer.parseInt(this.position);
        } catch (Exception e) {
            pos1 = 0;
        }

        try {
            pos2 = Integer.parseInt(info.getPosition());
        } catch (Exception e) {
            pos2 = 0;
        }

        return pos1.compareTo(pos2);
    }
}
