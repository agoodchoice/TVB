package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.Timer;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.fieldstruct.Top5TransMap;
import com.etnet.storage.struct.fieldstruct.Top5TransStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.ChartPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.translog.Util;

/**
 * This panel display top 5 transact price char data.
 * 
 * @author IQ team
 */
public class TransactionChart extends IQPanel {
    protected double ratio = 1.0;
    protected double xratio = 1.0;
    protected double yratio = 1.0;
    protected JPanel titlePanel;
    protected IQLabel titleLabel;
    // private IQLabel currencyValue;
    protected String currency = "";
    protected boolean isActive = false;

    protected Font wordsFont = null;
    protected Font numFont = null;
    protected Color AMSColor = null;
    protected Color nonAMSColor = null;
    protected Color titleNameColor = null;
    protected Color textColor = null;
    protected Color titleBgColor = null;
    protected String transPriceTitle = null;
    protected String transVolumeTitle = null;
    protected String AMSTitle = null;
    protected String nonAMSTitle = null;
    protected List<Top5TransStruct> dataList = new ArrayList<Top5TransStruct>();

    protected ChartPanel chartPanel = new ChartPanel() {
        public void paint(Graphics g) {
            ratio = getRatio();
            xratio = getXratio() * scaleX;
            yratio = getYratio() * scaleY;
            super.paint(g);
            paintChart(g);
        }
    };
    private int priceBeginY;
    private int barBeginY;
    private int volumnBeginY;
    private boolean isSH_HongKong = false;
    private int lineBeginY;
    private int lineEndYOffset;
    private double titleBaseHeight = 25;
    private double titleFontY = 18;
    private boolean isSH_MultiQuote = false;
    private double lineheight;

    public void redrawChart() {
        this.revalidate();
        this.repaint();
    }

    public TransactionChart(Screen screen) {
        super();
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public void setSH_HongKong(boolean isSH_HongKong) {
        this.isSH_HongKong = isSH_HongKong;
    }

    public void changeToMultiQuoteGUI() {
        titleBaseHeight = 18;
        titleFontY = 13;
        this.isSH_MultiQuote = true;
        this.removeAll();
        final double BH = 195D;
        double size[][] = { { TableLayout.FILL }, { 28 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(titlePanel, "0,0");
        this.add(chartPanel, "0,1");
        this.revalidate();
    }

    protected void initChartBeginY() {
        if (isSH_HongKong) {
            if (isSH_MultiQuote) {
                lineheight = 18;
                priceBeginY = 33;
                barBeginY = 23;
                volumnBeginY = 33;
                lineBeginY = 21;
                lineEndYOffset = 15;
            } else {
                lineheight = 22;
                priceBeginY = 43;
                barBeginY = 33;
                volumnBeginY = 43;
                lineBeginY = 31;
                lineEndYOffset = 23;
            }
        } else {
            lineheight = 22;
            priceBeginY = 50;
            barBeginY = 40;
            volumnBeginY = 50;
            lineBeginY = 38;
            lineEndYOffset = 30;
        }
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        // fieldToComponentMap.put(ResManager.getFieldID("bid"), bidPriceValue);
        fieldToComponentMap.put(ResManager.getFieldID("currency"), new Refreshable() {

            public void refresh(String fieldID, Object value, boolean isSnapshot) {
                // TODO Auto-generated method stub
                refresh(fieldID, value);
            }

            public void refresh(String fieldID, Object value) {
                // TODO Auto-generated method stub
                if (value != null) {
                    currency = value.toString();
                    if (currency.length() > 5) {
                        currency = " " + currency;
                    } else if (currency.length() >= 3) {
                        currency = " " + currency.substring(0, 3);
                    }

                } else {
                    currency = " ";
                }

                chartPanel.revalidate();
                chartPanel.repaint();
            }

        });

        // fieldToComponentMap.put(ResManager.getFieldID("currency"), TransactionChart.this);
        // System.err.println("mappingFieldToComponent is called!");
        this.fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void createGUI() {

        titleLabel = new IQLabel();
        // currencyValue = new IQLabel("");

        titlePanel = new JPanel(new TableLayout(new double[][] { { 5, TableLayout.FILL }, { TableLayout.FILL } }));
        titlePanel.add(titleLabel, "1, 0");

        final double BH = 195D;
        double size[][] = { { TableLayout.FILL }, { 25 / BH, TableLayout.FILL } };
        this.setLayout(new TableLayout(size));
        this.add(titlePanel, "0,0");
        this.add(chartPanel, "0,1");
        chartPanel.addMouseListener(new HandCursorMouseListener() {
            public void mouseClicked(MouseEvent e) {
                linkToOtherScreen();
            }
        });

        titlePanel.addMouseListener(new HandCursorMouseListener() {
            public void mouseClicked(MouseEvent e) {
                linkToOtherScreen();
            }
        });

        this.setOpaque(true);
    }

    private void linkToOtherScreen() {
        String code = screen.getCode();
        if (StaticDataController.isAShareCode(code)) {
            Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.SH_ASHARES_TRANS_ID);
            paramMap.put(StaticConst.SCREENPARAM_CODE, code);
            IQController.getInstance().userPressedMenuitem(IQClient.SH_ASHARES_TRANS_ID, paramMap);
        } else {
            Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.TRANSACTION_ID);
            paramMap.put(StaticConst.SCREENPARAM_CODE, code);
            IQController.getInstance().userPressedMenuitem(IQClient.TRANSACTION_ID, paramMap);
        }
    }

    protected void paintChart(Graphics g) {
        initChartBeginY();
        int space4Ams = 70; // Added by Rocky to adjust the space between Volume and ASM icon
        int tranPriceTitleX = (int) Math.rint(5 * xratio);
        int tranVolumeTitleX = (int) Math.rint(110 * xratio);
        int AMSTitleX = (int) Math.rint((178 + space4Ams) * xratio);
        int nonAMSTitleX = (int) Math.rint((258 + space4Ams) * xratio);
        int titley = (int) Math.rint(titleFontY * yratio);

        int blackbox1x = (int) Math.rint((160 + space4Ams) * xratio);
        int blackbox2x = (int) Math.rint((240 + space4Ams) * xratio);
        int blackboxy = (int) Math.rint(9 * yratio);

        int box1x = (int) Math.rint((158 + space4Ams) * xratio);
        int box2x = (int) Math.rint((238 + space4Ams) * xratio);
        int boxy = (int) Math.rint(7 * yratio);
        int boxwidth = (int) Math.rint(13 * ratio);

        int wordsSize = (int) Math.rint(wordsFont.getSize() * ratio);
        int numSize = (int) Math.rint(numFont.getSize() * ratio);
        Font newwordsFont = new Font(wordsFont.getFontName(), wordsFont.getStyle(), wordsSize);
        Font newnumFont = new Font(numFont.getFontName(), numFont.getStyle(), numSize);

        /* draw title background */
        int titleHeight = (int) Math.rint(titleBaseHeight * ratio);
        int titleWidth = (int) this.getSize().getWidth();
        g.setColor(titleBgColor);
        g.fillRect(0, 0, titleWidth, titleHeight);

        g.setColor(textColor);
        g.setFont(newwordsFont);

        g.drawString(transPriceTitle + currency, tranPriceTitleX, titley);
        g.drawString(transVolumeTitle, tranVolumeTitleX, titley);

        if (!this.isSH_HongKong) {
            g.drawString(AMSTitle, AMSTitleX, titley);
            g.drawString(nonAMSTitle, nonAMSTitleX, titley);
            g.fillRect(blackbox1x, blackboxy, boxwidth, boxwidth);
            g.fillRect(blackbox2x, blackboxy, boxwidth, boxwidth);

            g.setColor(AMSColor);
            g.fillRect(box1x, boxy, boxwidth, boxwidth);
            g.setColor(nonAMSColor);
            g.fillRect(box2x, boxy, boxwidth, boxwidth);
        }

        g.setFont(newnumFont);
        g.setColor(titleNameColor);
        if (dataList != null && dataList.size() != 0) {
            /* draw price text */
            int priceStrWidth = 0;
            int priceStrMaxWidth = 0;
            String priceStr = "";
            int priceStrX = 5;
            int gap = 5;
            int indexStrx = (int) Math.rint(1 * xratio);
            int indexStry = (int) Math.rint(priceBeginY * yratio);
            int lineheight = (int) Math.rint(this.lineheight * yratio);
            for (int i = 0; i < dataList.size(); i++) {
                double price = dataList.get(i).getPrice();
                // g.drawString(Util.priceFormat(price, 3), indexStrx, indexStry + lineheight * i);

                priceStr = Util.priceFormat(price, 3);
                g.drawString(priceStr, indexStrx, indexStry + lineheight * i);
                priceStrWidth = g.getFontMetrics().stringWidth(priceStr);
                priceStrMaxWidth = Math.max(priceStrMaxWidth, priceStrWidth);
            }

            /* draw vertical line */
            // int linex = (int) Math.rint(57 * xratio);
            // int linex = (int) Math.rint(67 * xratio);
            int linex = priceStrX + priceStrMaxWidth + gap;
            int linestarty = (int) Math.rint(lineBeginY * yratio);
            int lineendy = (int) Math.rint(lineEndYOffset * yratio + dataList.size() * lineheight);
            g.drawLine(linex, linestarty, linex, lineendy);

            double[] autopercents = new double[dataList.size()];
            double[] manualpercents = new double[dataList.size()];

            long maxVolume = 0;
            long tempVolume = 0;
            for (int i = 0; i < dataList.size(); i++) {
                tempVolume = Util.tolong(dataList.get(i).getAutoVolume())
                        + Util.tolong(dataList.get(i).getNAutoVolume());
                if (maxVolume < tempVolume) {
                    maxVolume = tempVolume;
                }
            }
            for (int i = 0; i < dataList.size(); i++) {
                autopercents[i] = Util.tolong(dataList.get(i).getAutoVolume()) / (double) maxVolume;
                manualpercents[i] = Util.tolong(dataList.get(i).getNAutoVolume()) / (double) maxVolume;
            }

            // The length of the sum of all the bar
            int totalLenth = 200;
            int maxLength = (int) Math.rint(totalLenth * xratio);
            // int barX = (int) Math.rint(66 * xratio);
            // int barX = (int) Math.rint(76 * xratio);
            int barX = linex + gap;
            int firstbarY = (int) Math.rint(barBeginY * yratio);
            int barHeight = (int) Math.rint(12 * yratio);

            for (int i = 0; i < dataList.size(); i++) {
                /* draw AMS */
                g.setColor(AMSColor);
                int autolength = 0;
                if (autopercents[i] > 0) {
                    autolength = (int) (maxLength * autopercents[i]);
                    if (autolength == 0)
                        autolength = 1;
                }
                g.fillRect(barX, firstbarY + i * lineheight, autolength, barHeight);

                /* draw nonAMS */
                int manuallength = 0;
                if (!this.isSH_HongKong) {
                    g.setColor(nonAMSColor);
                    if (manualpercents[i] > 0) {
                        manuallength = (int) (maxLength * manualpercents[i]);
                        if (manuallength == 0) {
                            manuallength = 1;
                        }
                    }
                    g.fillRect(barX + autolength, firstbarY + i * lineheight, manuallength, barHeight);
                }

                /* draw transact volume text */
                int x = barX + autolength + manuallength + gap;
                int y = (int) Math.rint(volumnBeginY * yratio) + i * lineheight;
                int charWidth = (int) Math.rint(6 * ratio);
                int wordspaceWidth = (int) Math.rint(10 * ratio);
                String autoNumStr = Util.volumeFormat(dataList.get(i).getAutoVolume());
                String manualNumStr = Util.volumeFormat(dataList.get(i).getNAutoVolume());
                g.setColor(AMSColor);
                g.drawString(autoNumStr, x, y);
                if (!this.isSH_HongKong) {
                    g.setColor(nonAMSColor);
                    g.drawString(manualNumStr, x + autoNumStr.length() * charWidth + wordspaceWidth, y);
                }
            }
        }
    }

    public void changeSecCode(String newCode) {
        if (isActive()) {
            this.sendTop5TranRequest();
        }
    }

    public void clearData() {
        dataList.clear();
        // currencyValue.setText("");
        currency = " ";
        this.repaint();
    }

    ActionListener top5Action = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            sendTop5TranRequest();
        }
    };

    public void sendTop5TranRequest() {
        new Thread(new Runnable() {
            public void run() {
                screen.getCommandController().subscribeTop5(screen.getCode(), ResManager.getFieldID("Top5TranPrice"),
                                                            screen);
            }
        }).start();
    }

    Timer top5Timer = new Timer(60 * 1000, top5Action);

    public void setTop5TranTimerStatus(boolean start) {
        boolean hasStart = top5Timer.isRunning();
        if (start) {
            this.sendTop5TranRequest();
            if (!hasStart) {
                top5Timer.restart();
            }
            // System.out.println("top5 timer start = " + top5Timer.isRunning());
        } else if ((!start) && (hasStart)) {
            top5Timer.stop();
            // System.out.println("top5 timer start = " + top5Timer.isRunning());
        }
    }

    @Override
    public void active() {
        if (!isActive()) {
            this.setTop5TranTimerStatus(true);
            this.setActive(true);
        }
    }

    public void reconnect() {
        // this.setTop5TranTimerStatus(true);
        this.sendTop5TranRequest();
    }

    @Override
    public void inactive() {
        if (isActive()) {
            this.setTop5TranTimerStatus(false);
            this.clearData();
            this.setActive(false);
        }
    }

    public void refresh(String fieldID, Object value) {
        // System.err.println("fieldID = " + fieldID);

        if (ResManager.getFieldID("currency").equals(fieldID)) {
            if (value != null) {
                currency = value.toString();
                if (currency.length() >= 3) {
                    currency = " " + currency.substring(0, 3);
                }
            } else {
                currency = " ";
            }
            // System.err.println("currency=" + currency);
        } else if (ResManager.getFieldID("Top5TranPrice").equals(fieldID)) {
            dataList.clear();
            if (value != null) {
                Top5TransMap top5TranMap = (Top5TransMap) value;
                Map<Double, Top5TransStruct> map = top5TranMap.getMap();
                Top5TransStruct struct = null;
                // Double price = null;
                // Long AMSVolume = null;
                // Long nonAMSVolume = null;
                for (Double key : map.keySet()) {
                    struct = map.get(key);
                    dataList.add(struct);
                    // price = struct.getPrice();
                    // AMSVolume = struct.getAutoVolume();
                    // nonAMSVolume = struct.getNAutoVolume();
                    // System.out.println("price = " + price + ", AMSVolume = " + AMSVolume + ", nonAMSVolume = " +
                    // nonAMSVolume);
                }
            }
        }
        chartPanel.revalidate();
        chartPanel.repaint();
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");

        titleNameColor = ResManager.getColor("ColNameColor");
        // titleBgColor = new Color(204, 236, 255);
        titleBgColor = ResManager.getColor("Legend_Title_BG");
        textColor = ResManager.getColor("TextColor");
        // AMSColor = ResManager.getColor("AMS");
        // nonAMSColor = ResManager.getColor("NonAMS");
        AMSColor = ResManager.getColor("AMS_Most_Active");
        nonAMSColor = ResManager.getColor("Non-AMS_Most_Active");

        this.setBackground(backgroundColour);
        chartPanel.setBackground(backgroundColour);
        titleLabel.setForeground(titleTextColor);
        titlePanel.setBackground(titleBarBGColor);
        // titlePanel.setBorder(BorderFactory.createMatteBorder(1, 1, 0, 1, titleTextColor));
    }

    public void setFont() {
        Font titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        wordsFont = ResManager.getFont("Top5TranNameFont");
        numFont = ResManager.getFont("Top5TranValueFont");
        titleLabel.setBaseFont(titleBarSmallFont);
    }

    public void setText() {
        titleLabel.setText(ResManager.getText("SingleQuoteScreen.Top5TranTitle"));
        transPriceTitle = ResManager.getText("SingleQuoteScreen.TransPriceTitle");
        transVolumeTitle = ResManager.getText("SingleQuoteScreen.TransVolumeTitlee");
        AMSTitle = ResManager.getText("SingleQuoteScreen.AMSTitle");
        nonAMSTitle = ResManager.getText("SingleQuoteScreen.NonAMSTitle");
    }

    private double scaleX = 1.0d;
    private double scaleY = 1.0d;

    public void setScaleRatio(double xRatio, double yRatio) {
        this.scaleX = xRatio;
        this.scaleY = yRatio;
        repaint();
    }
}
