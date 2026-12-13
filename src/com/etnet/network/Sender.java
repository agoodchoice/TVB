package com.etnet.network;

/**
 * It's an interface for TCPSender.
 * 
 * @classname : Sender.java
 * @author : Chris
 * @version :
 * @date : 2009-11-15
 */

public interface Sender {

    /** For TCP */
    /** Len */
    public static final String LEN_NONE = "-1";

    /** ReqIDs */
    public static final String REQID_HEARTBEAT = "0";
    public static final String REQID_QUOTE = "1";
    public static final String REQID_SORTING_INDUSTRY = "2";
    public static final String REQID_SORTING_INDEX = "3";
    public static final String REQID_SORTING_WARRANT = "4";
    public static final String REQID_SORTING_CBBC = "5";
    public static final String REQID_SORTING_STOCK = "6";
    public static final String REQID_SORTING_SH_SHARE_INDEX = "14";
    public static final String REQID_SORTING_SH_SHARE_INDUSTRY = "15";
    public static final String REQID_SORTING_SZ_SHARE_INDEX = "16";
    public static final String REQID_SORTING_SZ_SHARE_INDUSTRY = "17";

    public static final String REQID_BROKER = "7";
    public static final String REQID_LOGIN = "8";
    public static final String REQID_NEWS = "9";
    public static final String REQID_RECONNECT = "10";

    /** The type of the command */
    public static final String COMMAND_ADD_BROADCAST = "0";
    public static final String COMMAND_ADD_SNAPSHOT = "1";
    public static final String COMMAND_ADD_BOTH = "2";
    public static final String COMMAND_REMOVE = "3";

    /** The special fieldIDs */
    public static final String FIELD_NEW_WARR = "109";
    public static final String FIELD_NEW_CBBC = "110";
    public static final String FIELD_EXPIR_WARR = "111";
    public static final String FIELD_EXPIR_CBBC = "112";
    public static final String FIELD_CALLED_CBBC = "113";
    public static final String FIELD_HIGH_CBBC = "114";

    /** For HTTP */

}
