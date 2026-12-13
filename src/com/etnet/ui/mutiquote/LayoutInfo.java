package com.etnet.ui.mutiquote;

import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.Icon;
import javax.swing.ImageIcon;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;

public class LayoutInfo {
    /* shortcut key */
    public static final String SHORTCUT_KEY_F1 = "Ctrl + F5";
    public static final String SHORTCUT_KEY_F2 = "Ctrl + F6";
    public static final String SHORTCUT_KEY_F3 = "Ctrl + F7";
    public static final String SHORTCUT_KEY_F4 = "Ctrl + F8";
    public static final String SHORTCUT_KEY_F6 = "Ctrl + F9";
    public static final String[] SHORT_KEY_LIST = new String[] { SHORTCUT_KEY_F1, SHORTCUT_KEY_F2, SHORTCUT_KEY_F3,
            SHORTCUT_KEY_F4, SHORTCUT_KEY_F6 };

    public static String[] getAllShortcutKey() {
        return SHORT_KEY_LIST;
    }

    public static final ImageIcon ICON_T1_B1 = ResManager.getIcon(StaticConst.ICON_LAYOUT_01);
    public static final ImageIcon ICON_L1_R1 = ResManager.getIcon(StaticConst.ICON_LAYOUT_02);
    public static final ImageIcon ICON_L2_R2 = ResManager.getIcon(StaticConst.ICON_LAYOUT_03);
    public static final ImageIcon ICON_T2_B1 = ResManager.getIcon(StaticConst.ICON_LAYOUT_04);
    public static final ImageIcon ICON_T1_B2 = ResManager.getIcon(StaticConst.ICON_LAYOUT_05);
    public static final ImageIcon ICON_L2_R1 = ResManager.getIcon(StaticConst.ICON_LAYOUT_06);
    public static final ImageIcon ICON_L1_R2 = ResManager.getIcon(StaticConst.ICON_LAYOUT_07);
    
    /* layout style */
    public static final int TOP_1_BOTTOM_1 = 0;
    public static final int LEFT_1_RIGHT_1 = 1;
    public static final int LEFT_2_RITHT_2 = 2;
    public static final int TOP_2_BOTTOM_1 = 3;
    public static final int TOP_1_BOTTOM_2 = 4;
    public static final int LEFT_2_RIGHT_1 = 5;
    public static final int LEFT_1_RIGHT_2 = 6;
    public static final int CHART_QUOTE = 7;
    /* layout style & layout icon map */
    private static Map<Integer, ImageIcon> layoutIconMap = new LinkedHashMap<Integer, ImageIcon>();
    /* mapping layout style with icon */
    static {
    	double autoResizeRatio = IQController.monitorRatio;
    	ICON_T1_B1.setImage(ICON_T1_B1.getImage()
                .getScaledInstance(Math.max((int) (ICON_T1_B1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (ICON_T1_B1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ICON_L1_R1.setImage(ICON_L1_R1.getImage()
                .getScaledInstance(Math.max((int) (ICON_L1_R1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (ICON_L1_R1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ICON_L2_R2.setImage(ICON_L2_R2.getImage()
                .getScaledInstance(Math.max((int) (ICON_L2_R2.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (ICON_L2_R2.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ICON_T2_B1.setImage(ICON_T2_B1.getImage()
                .getScaledInstance(Math.max((int) (ICON_T2_B1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (ICON_T2_B1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ICON_T1_B2.setImage(ICON_T1_B2.getImage()
                .getScaledInstance(Math.max((int) (ICON_T1_B2.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (ICON_T1_B2.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ICON_L2_R1.setImage(ICON_L2_R1.getImage()
                .getScaledInstance(Math.max((int) (ICON_L2_R1.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (ICON_L2_R1.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
    	ICON_L1_R2.setImage(ICON_L1_R2.getImage()
                .getScaledInstance(Math.max((int) (ICON_L1_R2.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (ICON_L1_R2.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));
        layoutIconMap.put(LayoutInfo.TOP_1_BOTTOM_1, LayoutInfo.ICON_T1_B1);
        layoutIconMap.put(LayoutInfo.LEFT_1_RIGHT_1, LayoutInfo.ICON_L1_R1);
        layoutIconMap.put(LayoutInfo.LEFT_2_RITHT_2, LayoutInfo.ICON_L2_R2);
        layoutIconMap.put(LayoutInfo.TOP_2_BOTTOM_1, LayoutInfo.ICON_T2_B1);
        layoutIconMap.put(LayoutInfo.TOP_1_BOTTOM_2, LayoutInfo.ICON_T1_B2);
        layoutIconMap.put(LayoutInfo.LEFT_2_RIGHT_1, LayoutInfo.ICON_L2_R1);
        layoutIconMap.put(LayoutInfo.LEFT_1_RIGHT_2, LayoutInfo.ICON_L1_R2);
    }

    public static ImageIcon[] getLayoutStyleIcons() {
        return layoutIconMap.values().toArray(new ImageIcon[] {});
    }

    public static Icon getIconByStyle(Integer layoutStyleID) {
        return layoutIconMap.get(layoutStyleID);
    }

    public static Integer getStyleByIcon(Icon layoutIcon) {
        Iterator<Integer> iter = layoutIconMap.keySet().iterator();
        Integer key = null;
        Icon value = null;
        while (iter.hasNext()) {
            key = iter.next();
            value = layoutIconMap.get(key);
            if (value == layoutIcon) {
                return key;
            }
        }
        return null;
    }

    private static Map<String, LayoutInfo> userLayoutInfoMap = new LinkedHashMap<String, LayoutInfo>();

    public static Map<String, LayoutInfo> getUserLayoutInfoMap() {
        return userLayoutInfoMap;
    }

    private static Map<String, LayoutInfo> nameToInfoMap = new LinkedHashMap<String, LayoutInfo>();

    public static LayoutInfo getUserlayoutInfoByName(String layoutName) {
        return nameToInfoMap.get(layoutName);
    }

    private static Map<String, Integer> defLayoutStyleMap = new HashMap<String, Integer>();

    public static Map<String, Integer> getDefaultLayoutStyleMap() {
        return defLayoutStyleMap;
    }

    private static Map<Integer, ContentInfo> defContentInfoMap = new HashMap<Integer, ContentInfo>();

    public static Map<Integer, ContentInfo> getDefContentInfoMap() {
        return defContentInfoMap;
    }

    private String shortcutKey;
    private String layoutTCSystemName;
    private String layoutSCSystemName;
    private String layoutENSystemName;
    private String layoutUserName;
    private Integer layoutStyle;
    private ContentInfo contentInfo;

    static {
        /* mapping default ContentInfo */
        {
            ContentInfo cif = null;

            // Total Styles : 7, if chart quotation is put aside
            // Style 1 --> TOP_1_BOTTOM_1
            cif = new ContentInfo();
            cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, "1");
            cif.setSecCode(IQViewPort.LEFT_BOTTOM_POSITION, "5");

            cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, false);
            cif.setLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION, true);

            cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, ContentInfo.QUOTE);
            defContentInfoMap.put(LayoutInfo.TOP_1_BOTTOM_1, cif);

            // Style 2 --> LEFT_1_RIGHT_1
            cif = new ContentInfo();
            cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, "1");
            cif.setSecCode(IQViewPort.RIGHT_TOP_POSITION, "5");

            cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, false);
            cif.setLockedFlag(IQViewPort.RIGHT_TOP_POSITION, true);

            // cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            // cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.TOP_RANK);

            // for temp test
            cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.WARRANT_MONITOR);

            defContentInfoMap.put(LayoutInfo.LEFT_1_RIGHT_1, cif);

            // Style 3 --> LEFT_2_RITHT_2
            // cif = new ContentInfo();
            // cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, "888");
            // cif.setSecCode(IQViewPort.RIGHT_TOP_POSITION, "888");
            // cif.setSecCode(IQViewPort.LEFT_BOTTOM_POSITION, "888");
            // cif.setSecCode(IQViewPort.RIGHT_BOTTOM_POSITION, "888");
            //
            // cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, false);
            // cif.setLockedFlag(IQViewPort.RIGHT_TOP_POSITION, true);
            // cif.setLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION, true);
            // cif.setLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION, false);
            //
            // cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            // cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.CHART);
            // cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, ContentInfo.NEWS);
            // cif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, ContentInfo.PORTFOLIO);
            // defContentInfoMap.put(LayoutInfo.LEFT_2_RITHT_2, cif);

            /* for temp muti-quote version */
            cif = new ContentInfo();
            cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, "1");
            cif.setSecCode(IQViewPort.RIGHT_TOP_POSITION, "5");
            cif.setSecCode(IQViewPort.LEFT_BOTTOM_POSITION, "941");
            cif.setSecCode(IQViewPort.RIGHT_BOTTOM_POSITION, "939");
            cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, false);
            cif.setLockedFlag(IQViewPort.RIGHT_TOP_POSITION, true);
            cif.setLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION, true);
            cif.setLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION, true);
            cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.QUOTE);
            cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, ContentInfo.QUOTE);
            cif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, ContentInfo.QUOTE);
            defContentInfoMap.put(LayoutInfo.LEFT_2_RITHT_2, cif);
            /* end */

            // Style 4 --> TOP_2_BOTTOM_1
            cif = new ContentInfo();
            cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, "1");
            cif.setSecCode(IQViewPort.RIGHT_TOP_POSITION, "5");
            cif.setSecCode(IQViewPort.LEFT_BOTTOM_POSITION, "941");

            cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, false);
            cif.setLockedFlag(IQViewPort.RIGHT_TOP_POSITION, true);
            cif.setLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION, true);

            // cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            // cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.CHART);
            // cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, ContentInfo.NEWS);

            // for temp test
            cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.NEWS);
            cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, ContentInfo.CHART);
            defContentInfoMap.put(LayoutInfo.TOP_2_BOTTOM_1, cif);

            // Style 5 --> TOP_1_BOTTOM_2
            cif = new ContentInfo();
            cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, "1");
            cif.setSecCode(IQViewPort.LEFT_BOTTOM_POSITION, "5");
            cif.setSecCode(IQViewPort.RIGHT_BOTTOM_POSITION, "941");

            cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, false);
            cif.setLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION, true);
            cif.setLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION, true);

            // cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            // cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, ContentInfo.NEWS);
            // cif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, ContentInfo.PORTFOLIO);

            // for temp test
            cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, ContentInfo.CHART);
            cif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, ContentInfo.NEWS);
            defContentInfoMap.put(LayoutInfo.TOP_1_BOTTOM_2, cif);

            // Style 6 -->LEFT_2_RIGHT_1
            cif = new ContentInfo();
            cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, "1");
            cif.setSecCode(IQViewPort.RIGHT_TOP_POSITION, "5");
            cif.setSecCode(IQViewPort.LEFT_BOTTOM_POSITION, "941");

            cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, false);
            cif.setLockedFlag(IQViewPort.RIGHT_TOP_POSITION, true);
            cif.setLockedFlag(IQViewPort.LEFT_BOTTOM_POSITION, true);

            // cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            // cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.TOP_RANK);
            // cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, ContentInfo.NEWS);

            // for temp test
            cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.CHART);
            cif.setFeatureID(IQViewPort.LEFT_BOTTOM_POSITION, ContentInfo.TOP_RANK);
            defContentInfoMap.put(LayoutInfo.LEFT_2_RIGHT_1, cif);

            // Style 7 --> LEFT_1_RIGHT_2
            cif = new ContentInfo();
            cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, "1");
            cif.setSecCode(IQViewPort.RIGHT_TOP_POSITION, "5");
            cif.setSecCode(IQViewPort.RIGHT_BOTTOM_POSITION, "941");

            cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, false);
            cif.setLockedFlag(IQViewPort.RIGHT_TOP_POSITION, true);
            cif.setLockedFlag(IQViewPort.RIGHT_BOTTOM_POSITION, true);

            // cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            // cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.CHART);
            // cif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, ContentInfo.PORTFOLIO);

            // for temp test
            cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.NEWS);
            cif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, ContentInfo.CHART);
            defContentInfoMap.put(LayoutInfo.LEFT_1_RIGHT_2, cif);

            // 8
            cif = new ContentInfo();
            cif.setSecCode(IQViewPort.LEFT_TOP_POSITION, "1");

            cif.setLockedFlag(IQViewPort.LEFT_TOP_POSITION, false);

            // cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.QUOTE);
            // cif.setFeatureID(IQViewPort.RIGHT_TOP_POSITION, ContentInfo.CHART);
            // cif.setFeatureID(IQViewPort.RIGHT_BOTTOM_POSITION, ContentInfo.PORTFOLIO);

            // for temp test
            cif.setFeatureID(IQViewPort.LEFT_TOP_POSITION, ContentInfo.CHART_QUOTE);
            defContentInfoMap.put(LayoutInfo.CHART_QUOTE, cif);
        }

        /* default LayoutInfo */
        {
            LayoutInfo info = null;

            info = new LayoutInfo(LayoutInfo.SHORTCUT_KEY_F1);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout01", ResManager.TC),
                                     ResManager.TC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout01", ResManager.SC),
                                     ResManager.SC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout01", ResManager.ENG),
                                     ResManager.ENG);
            info.setLayoutStyle(LayoutInfo.LEFT_2_RITHT_2);
            // info.setContentInfo(defContentInfoMap.get(info.getLayoutStyle()));
            info.setContentInfo(new ContentInfo().copyInfo(defContentInfoMap.get(info.getLayoutStyle())));
            userLayoutInfoMap.put(info.getShortcutKey(), info);
            defLayoutStyleMap.put(info.getShortcutKey(), info.getLayoutStyle());
            nameToInfoMap.put(info.getLayoutENSystemName(), info);
            nameToInfoMap.put(info.getLayoutSCSystemName(), info);
            nameToInfoMap.put(info.getLayoutTCSystemName(), info);

            info = new LayoutInfo(LayoutInfo.SHORTCUT_KEY_F2);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout02", ResManager.TC),
                                     ResManager.TC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout02", ResManager.SC),
                                     ResManager.SC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout02", ResManager.ENG),
                                     ResManager.ENG);
            info.setLayoutStyle(LayoutInfo.TOP_1_BOTTOM_1);
            // info.setContentInfo(defContentInfoMap.get(info.getLayoutStyle()));
            info.setContentInfo(new ContentInfo().copyInfo(defContentInfoMap.get(info.getLayoutStyle())));
            userLayoutInfoMap.put(info.getShortcutKey(), info);
            defLayoutStyleMap.put(info.getShortcutKey(), info.getLayoutStyle());
            nameToInfoMap.put(info.getLayoutENSystemName(), info);
            nameToInfoMap.put(info.getLayoutSCSystemName(), info);
            nameToInfoMap.put(info.getLayoutTCSystemName(), info);

            info = new LayoutInfo(LayoutInfo.SHORTCUT_KEY_F3);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout03", ResManager.TC),
                                     ResManager.TC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout03", ResManager.SC),
                                     ResManager.SC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout03", ResManager.ENG),
                                     ResManager.ENG);
            info.setLayoutStyle(LayoutInfo.LEFT_1_RIGHT_1);
            // info.setContentInfo(defContentInfoMap.get(info.getLayoutStyle()));
            info.setContentInfo(new ContentInfo().copyInfo(defContentInfoMap.get(info.getLayoutStyle())));
            userLayoutInfoMap.put(info.getShortcutKey(), info);
            defLayoutStyleMap.put(info.getShortcutKey(), info.getLayoutStyle());
            nameToInfoMap.put(info.getLayoutENSystemName(), info);
            nameToInfoMap.put(info.getLayoutSCSystemName(), info);
            nameToInfoMap.put(info.getLayoutTCSystemName(), info);

            info = new LayoutInfo(LayoutInfo.SHORTCUT_KEY_F4);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout04", ResManager.TC),
                                     ResManager.TC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout04", ResManager.SC),
                                     ResManager.SC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout04", ResManager.ENG),
                                     ResManager.ENG);
            info.setLayoutStyle(LayoutInfo.TOP_1_BOTTOM_2);
            // info.setContentInfo(defContentInfoMap.get(info.getLayoutStyle()));
            info.setContentInfo(new ContentInfo().copyInfo(defContentInfoMap.get(info.getLayoutStyle())));
            userLayoutInfoMap.put(info.getShortcutKey(), info);
            defLayoutStyleMap.put(info.getShortcutKey(), info.getLayoutStyle());
            nameToInfoMap.put(info.getLayoutENSystemName(), info);
            nameToInfoMap.put(info.getLayoutSCSystemName(), info);
            nameToInfoMap.put(info.getLayoutTCSystemName(), info);

            info = new LayoutInfo(LayoutInfo.SHORTCUT_KEY_F6);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout05", ResManager.TC),
                                     ResManager.TC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout05", ResManager.SC),
                                     ResManager.SC);
            info.setLayoutSystemName(ResManager.getText("IQMenuBar.MutiQuote_MenuItem_CustomLayout05", ResManager.ENG),
                                     ResManager.ENG);
            // info.setLayoutStyle(LayoutInfo.LEFT_2_RIGHT_1);
            info.setLayoutStyle(LayoutInfo.CHART_QUOTE);
            // info.setContentInfo(defContentInfoMap.get(info.getLayoutStyle()));
            info.setContentInfo(new ContentInfo().copyInfo(defContentInfoMap.get(info.getLayoutStyle())));
            userLayoutInfoMap.put(info.getShortcutKey(), info);
            defLayoutStyleMap.put(info.getShortcutKey(), info.getLayoutStyle());
            nameToInfoMap.put(info.getLayoutENSystemName(), info);
            nameToInfoMap.put(info.getLayoutSCSystemName(), info);
            nameToInfoMap.put(info.getLayoutTCSystemName(), info);
        }
    }

    private static ImageIcon createImageIcon(String path) {
        URL imgURL = LayoutInfo.class.getClassLoader().getResource(path);
        if (imgURL != null) {
            return new ImageIcon(imgURL);
        } else {
            System.err.println("can't find file: " + path);
            return null;
        }
    }

    public LayoutInfo(String shortcutKey) {
        this.shortcutKey = shortcutKey;
    }

    public String getShortcutKey() {
        return shortcutKey;
    }

    public String getLayoutSystemName() {
        switch (ResManager.getLanguage()) {
        case ResManager.TC:
            return this.layoutTCSystemName;
        case ResManager.SC:
            return this.layoutSCSystemName;
        case ResManager.ENG:
            return this.layoutENSystemName;
        default:
            return this.layoutTCSystemName;
        }
    }

    public void setLayoutSystemName(String layoutSystemName, int lang) {
        switch (lang) {
        case ResManager.TC:
            this.layoutTCSystemName = layoutSystemName;
            break;
        case ResManager.SC:
            this.layoutSCSystemName = layoutSystemName;
            break;
        case ResManager.ENG:
            this.layoutENSystemName = layoutSystemName;
            break;
        default:
            this.layoutTCSystemName = layoutSystemName;
            break;
        }
    }

    public String getLayoutTCSystemName() {
        return layoutTCSystemName;
    }

    public void setLayoutTCSystemName(String layoutTCSystemName) {
        this.layoutTCSystemName = layoutTCSystemName;
    }

    public String getLayoutSCSystemName() {
        return layoutSCSystemName;
    }

    public void setLayoutSCSystemName(String layoutSCSystemName) {
        this.layoutSCSystemName = layoutSCSystemName;
    }

    public String getLayoutENSystemName() {
        return layoutENSystemName;
    }

    public void setLayoutENSystemName(String layoutENSystemName) {
        this.layoutENSystemName = layoutENSystemName;
    }

    public String getLayoutUserName(boolean realUserName) {
        // if (realUserName) {
        // return layoutUserName;
        // }
        //
        // if ((layoutUserName != null) && (!layoutUserName.trim().equals(""))) {
        // return layoutUserName;
        // } else {
        // return this.getLayoutSystemName();
        // }

        return this.getLayoutSystemName();
    }

    public void setLayoutUserName(String layoutName) {
        this.layoutUserName = layoutName;
    }

    public Integer getLayoutStyle() {
        return layoutStyle;
    }

    public void setLayoutStyle(Integer layoutStyleID) {
        this.layoutStyle = layoutStyleID;
    }

    public ContentInfo getContentInfo() {
        return contentInfo;
    }

    public void setContentInfo(ContentInfo contentInfo) {
        this.contentInfo = contentInfo;
    }

    public static int getShortKeyIndex(String shortCutKey) {
        int shortCut = 0;
        if (shortCutKey != null && !shortCutKey.equals("")) {
            if (shortCutKey.equals(SHORTCUT_KEY_F1)) {
                shortCut = 0;
            } else if (shortCutKey.equals(SHORTCUT_KEY_F2)) {
                shortCut = 1;
            } else if (shortCutKey.equals(SHORTCUT_KEY_F3)) {
                shortCut = 2;
            } else if (shortCutKey.equals(SHORTCUT_KEY_F4)) {
                shortCut = 3;
            } else if (shortCutKey.equals(SHORTCUT_KEY_F6)) {
                shortCut = 4;
            }
        }
        return shortCut;
    }

}
