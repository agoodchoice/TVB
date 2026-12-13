package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JPanel;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.CodeStruct;
import com.etnet.storage.struct.newsstruct.NewsFilterInfo;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.formatter.Formatter;
import com.etnet.ui.formatter.FormatterFactory;

/**
 * This class display related news of security.
 * 
 * @author IQ team
 */
public class RelatedNewsPanel extends IQPanel {
    protected int maxNewsRows = 6;
    protected boolean isMutiQuote = false;

    protected JPanel headPanel;
    protected IQLabel freeTextLabel;
    protected JPanel bodyPanel;
    protected MouseMonitor mouseMonitor = new MouseMonitor();

    protected String currCode = null;
    protected String titleText = "";
    protected String freeText = "";

    protected Vector<NewsLabel> newsHeadlineVector = new Vector<NewsLabel>();
    protected RefreshableObj freeTextObj;

    protected NewsFilterInfo newFilterInfo = new NewsFilterInfo();
    protected Vector<NewsInfo> newsInfoVector = new Vector<NewsInfo>();
    protected SimpleDateFormat srcDateFormat = new SimpleDateFormat("yyyyMMddHHmm");
    protected SimpleDateFormat desDateFormat = new SimpleDateFormat("dd/MM HH:mm");

    private boolean isSQ = false;

    public RelatedNewsPanel(Screen screen) {
        if (screen instanceof SingleQuoteScreen) {
            this.isSQ = true;
        }
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public RelatedNewsPanel(Screen screen, boolean isMutiQuote) {
        this.isMutiQuote = isMutiQuote;
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    protected void createGUI() {
        // maxNewsRows = isMutiQuote ? 3 : 6;
        maxNewsRows = 3;

        freeTextLabel = new IQLabel();
        freeTextObj = new RefreshableObj() {
            Formatter formatter = FormatterFactory.getFormatter(FormatterFactory.STRING_NORMAL);

            @Override
            public void refresh(String fieldID, Object value) {
                freeText = formatter.format(value);
                freeTextLabel.setText(titleText + freeText);
            }
        };

        headPanel = new JPanel(new TableLayout(new double[][] { { 5, TableLayoutConstants.FILL },
                { TableLayoutConstants.FILL } }));
        headPanel.add(freeTextLabel, "1, 0");

        this.createNewsHeadlineLabels();
        bodyPanel = this.createBodyPanel();

        double titleHeightRatio = isMutiQuote ? (1.2 / 4) : (1.2D / 7);
        this.setLayout(new TableLayout(new double[][] { { TableLayoutConstants.FILL },
                { titleHeightRatio, TableLayoutConstants.FILL } }));

        this.add(headPanel, "0, 0");
        this.add(bodyPanel, "0, 1");
    }

    protected void createNewsHeadlineLabels() {
        NewsLabel lb = null;
        String newsHeadlineStr = " ";
        String newsDateTimeStr = " ";

        for (int i = 0; i < maxNewsRows; i++) {
            if (this.isSQ) {
                lb = new NewsLabel(true);
            } else {
                lb = new NewsLabel();
            }
            lb.setOpaque(true);
            lb.setNewsID("000" + i);
            lb.setNewsHeadlineStr(newsHeadlineStr);
            lb.setNewsDateTimeStr(newsDateTimeStr);
            lb.addMouseListener(mouseMonitor);
            newsHeadlineVector.add(lb);
        }
    }

    private JPanel createBodyPanel() {
        double[] rowSize = new double[maxNewsRows];
        for (int i = 0; i < rowSize.length; i++) {
            if (i == (rowSize.length - 1)) {
                rowSize[i] = TableLayout.FILL;
            } else {
                rowSize[i] = 1.0 / rowSize.length;
            }
        }

        JPanel panel = new JPanel(new TableLayout(new double[][] { { TableLayoutConstants.FILL }, rowSize }));
        for (int i = 0; i < newsHeadlineVector.size(); i++) {
            panel.add(newsHeadlineVector.get(i), "0, " + i);
        }
        panel.setOpaque(false);
        return panel;
    }

    public void changeSecCode(String newCode) {
        if ((newCode != null) && (!newCode.trim().equals(""))) {
            if (this.getUnderlyingCode(currCode) != null) {
                newFilterInfo.setCodeStruct(constructRelatedCode(currCode, this.getUnderlyingCode(currCode)));
                screen.getCommandController().removeNewsData(newFilterInfo, screen);
            }
            newFilterInfo.setTarget(ResManager.getText("NewsScreen.Target_Topic", convertToNewsLangInt(ResManager
                    .getLanguage())));
            CodeStruct codes = constructRelatedCode(newCode, this.getUnderlyingCode(newCode));
            newFilterInfo.setCodeStruct(codes);
            screen.getCommandController().addRelatedCode(newFilterInfo, convertToNewsLang(ResManager.getLanguage()),
                                                         screen);
            currCode = newCode;
        }
    }

    private CodeStruct constructRelatedCode(String code, String underlying) {
        CodeStruct codeStruct = new CodeStruct();
        codeStruct.setCode(code);
        if (code.equals(underlying)) {
        } else {
            codeStruct.setUnderlying(underlying);
        }
        return codeStruct;
    }

    private String convertToNewsLang(int lang) {
        if ((lang == ResManager.TC) || (lang == ResManager.SC)) {
            return NewsStorage.LANG_CH;
        } else if (lang == ResManager.ENG) {
            return NewsStorage.LANG_EN;
        } else {
            return NewsStorage.LANG_CH;
        }
    }

    private String getUnderlyingCode(String secCode) {
        String code = null;
        int secType = StaticDataController.getSecType(secCode);
        if (secType == DataLoadScreen.SEC_TYPE_STOCK) {
            code = secCode;
        } else if ((secType == DataLoadScreen.SEC_TYPE_WARR) || (secType == DataLoadScreen.SEC_TYPE_CBBC)) {
            code = StaticDataController.getUnderlyingCode(secCode);
        }
        return code;
    }

    @Override
    public void active() {
        currCode = screen.getCode();
        newFilterInfo.setTarget(ResManager.getText("NewsScreen.Target_Topic", convertToNewsLangInt(ResManager
                .getLanguage())));
        CodeStruct codes = constructRelatedCode(screen.getCode(), this.getUnderlyingCode(screen.getCode()));
        newFilterInfo.setCodeStruct(codes);
        screen.getCommandController()
                .addRelatedCode(newFilterInfo, convertToNewsLang(ResManager.getLanguage()), screen);
    }

    private int convertToNewsLangInt(int lang) {
        int newsLang;
        switch (lang) {
        case ResManager.TC:
        case ResManager.SC:
            newsLang = ResManager.TC;
            break;
        default:
            newsLang = lang;
            break;
        }
        return newsLang;
    }

    @Override
    public void inactive() {
        currCode = null;
        newFilterInfo.setTarget(ResManager.getText("NewsScreen.Target_Topic", convertToNewsLangInt(ResManager
                .getLanguage())));
        newFilterInfo.setCodeStruct(constructRelatedCode(screen.getCode(), this.getUnderlyingCode(screen.getCode())));
        screen.getCommandController().removeNewsData(newFilterInfo, screen);
    }

    public void update(DataStruct dataStruct) {
        if (dataStruct != null) {
            List<NewsInfo> infoList = ((NewsInfoList) dataStruct).getList();
            int state = NewsStorage.NEWS_STATE_ADD;
            NewsInfo newsInfo = null;
            for (int i = 0; i < infoList.size(); i++) {
                newsInfo = infoList.get(i);
                state = newsInfo.getNewsState();
                switch (state) {
                case NewsStorage.NEWS_STATE_ADD: {
                    newsInfoVector.add(newsInfo);
                    break;
                }
                case NewsStorage.NEWS_STATE_UPDATE: {
                    for (NewsInfo info : newsInfoVector) {
                        if ((info != null) && (info.getNewsID().equalsIgnoreCase(newsInfo.getNewsID()))) {
                            info.setNewsHeadLine(newsInfo.getNewsHeadLine());
                            info.setNewsDateTime(newsInfo.getNewsDateTime());
                            break;
                        }
                    }
                    newsInfoVector.add(newsInfo);
                    break;
                }
                case NewsStorage.NEWS_STATE_REMOVE: {
                    for (NewsInfo info : newsInfoVector) {
                        if (info.getNewsID().equalsIgnoreCase(newsInfo.getNewsID())) {
                            newsInfoVector.remove(newsInfo);
                            break;
                        }
                    }
                    break;
                }
                default:
                    break;
                }
            }

            /* refresh */
            this.refreshContent();
        }
    }

    public void refreshContent() {
        NewsLabel lb = null;
        NewsInfo info = null;
        String dateStr = null;
        for (int i = 0; ((i < maxNewsRows) && (i < newsInfoVector.size())); i++) {
            lb = newsHeadlineVector.get(i);
            info = newsInfoVector.get(i);
            if (info != null) {
                lb.setNewsID(info.getNewsID());
                lb.setNewsHeadlineStr(info.getNewsHeadLine());
                try {
                    dateStr = desDateFormat.format(srcDateFormat.parse(info.getNewsDateTime()));
                } catch (ParseException e) {
                    dateStr = "";
                    e.printStackTrace();
                }
                lb.setNewsDateTimeStr(dateStr);
                lb.setNewsType(info.getNewsType());
                lb.repaint();
            }
        }
        // bodyPanel.repaint();
        this.repaint();
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("FreeText"), freeTextObj);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    @Override
    public void clearData() {
        freeText = "";
        freeTextLabel.setText(titleText + freeText);

        newsInfoVector.clear();
        NewsLabel lb = null;
        for (int i = 0; i < maxNewsRows; i++) {
            lb = newsHeadlineVector.get(i);
            lb.setNewsID("");
            lb.setNewsHeadlineStr("");
            lb.setNewsDateTimeStr("");
            lb.repaint();
        }
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        Color textColor = ResManager.getColor("ColNameColor");
        Color newsDateTimeColor = ResManager.getColor("NewsDateTimeColor");
        Color pointColor = ResManager.getColor("NewsPointColor4SQ");

        this.setBackground(backgroundColour);
        headPanel.setBackground(titleBarBGColor);
        freeTextLabel.setForeground(titleTextColor);

        for (NewsLabel lb : newsHeadlineVector) {
            lb.setNewsHeadlineColor(textColor);
            lb.setNewsDateTimeColor(newsDateTimeColor);
            lb.setBackground(backgroundColour);
            lb.setPointColor(pointColor);
        }
    }

    public void setFont() {
        Font newsHeadlineFont = ResManager.getFont("NewsHeadlineFont");
        Font newsDateTimeFont = ResManager.getFont("NewsDateTimeFont");
        if (this.isSQ) {
            newsHeadlineFont = ResManager.getFont("SingleQuoteScreen.NewsHeadlineFont");
            newsDateTimeFont = ResManager.getFont("SingleQuoteScreen.NewsDateTimeFont");
        }
        Font titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        freeTextLabel.setBaseFont(titleBarSmallFont);
        for (NewsLabel lb : newsHeadlineVector) {
            lb.setNewsHeadlineBaseFont(newsHeadlineFont);
            lb.setNewsDateTimeBaseFont(newsDateTimeFont);
        }
    }

    public void setText() {
        titleText = ResManager.getText("SingleQuoteScreen.RelatedNewsTitle");
        freeTextLabel.setText(titleText + freeText);
    }

    private class MouseMonitor extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            String newsID = ((NewsLabel) e.getSource()).getNewsID();
            String newsType = ((NewsLabel) e.getSource()).getNewsType();
            // System.out.println("Click newsID = " + newsID + ", newsType = " + newsType);
            if (newsID != null && !newsID.equals("") && newsType != null && !newsType.equals("")) {
                Map<Object, Object> map = IQController.getInstance().getParamMap(IQClient.NEWS_ID);
                map.put(StaticConst.SCREENPARAM_NEWSID, newsID);
                map.put(StaticConst.SCREENPARAM_NEWSTYPE, newsType);
                // map.put(StaticConst.SCREENPARAM_CODE, screen.getCode());
                map.put(StaticConst.SCREENPARAM_CODE, constructRelatedCode(screen.getCode(), getUnderlyingCode(screen
                        .getCode())));
                IQController.getInstance().userPressedMenuitem(IQClient.NEWS_ID, map);
            }
            // link to [News Screen]
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            NewsLabel lb = (NewsLabel) e.getSource();
            if ((lb.getNewsID() != null) && (!lb.getNewsID().trim().equalsIgnoreCase(""))) {
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            NewsLabel lb = (NewsLabel) e.getSource();
            if ((lb.getNewsID() != null) && (!lb.getNewsID().trim().equalsIgnoreCase(""))) {
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }
        }
    }

    public IQLabel getFreeTextLabel() {
        return freeTextLabel;
    }
}
