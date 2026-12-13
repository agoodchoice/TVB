package com.etnet.ui.miq.medsinglequote.MedDTDCShare;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.util.HashMap;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.AbstractControlPanel;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.BuySellForceBar;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTranQueue;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.miq.ScreenViewType;

/**
 * This panel display transaction data.
 * 
 * @author IQ team
 */
public class MedDTDCTransactionPanel extends IQPanel {
    private BuySellForceBar buySellForceBar;
    private IQTranQueue tranQueue;
    private IQTranQueue tranQueue_ext;
    private IQLabel controlBtn;
    // private ControlPanel outsideControlPanel = null;
    private AbstractControlPanel outsideControlPanel = null;

    private ImageIcon expandIcon = ResManager.getIcon(StaticConst.ICON_EXPAND);
    private ImageIcon unexpandIcon = ResManager.getIcon(StaticConst.ICON_UNEXPAND);

    private double[] moreRowSize;
    private double[] lessRowSize;
    private TableLayout tableLayout;
    private boolean isOpenModel = false;
    // private boolean isOpenModel4TrasactionDepth = false;
    private double[] rowSize;
    // private boolean isMutiQuote = false;
    // private int minRows = 6;
    // private boolean isMIQ = false;

    private int minRows = 8;
    private int maxRows = 20;

    // private int rowCnt = 0; //workable now.
    private int fromIndex = 0; // compatible with the old module.

    private boolean isExpand = false;
    private String code = "";

    public JPanel getTranQueue_ext() {
        return tranQueue_ext;
    }

    public void setFromIndex(int fromIndex, int minRows) {
        this.fromIndex = fromIndex;
        if (this.minRows != minRows) {
            // relayout
        }

    }

    public void setOutsideControlPanel(AbstractControlPanel controlPanel) {
        this.outsideControlPanel = controlPanel;
    }

    // public void setShowConditon(int rowCnt, int fromIndex, boolean relayout)
    // {
    // this.rowCnt = rowCnt;
    // this.fromIndex = fromIndex;
    // if(relayout){
    //            
    // }
    // }
    //

    // public void SetRows(int fromIndex,boolean isOpenModel) {
    //
    //        
    // if(this.fromIndex != fromIndex && this.isOpenModel != isOpenModel)
    // {
    // this.fromIndex = fromIndex;
    // this.isOpenModel = isOpenModel;
    //            
    // this.revalidate();
    // this.repaint();
    //            
    // //do relayout
    // }
    // }

    public boolean getOpenModel() {
        return this.isOpenModel;// = isOpenModel;
    }

    public void setArrowIcon(boolean isOpenModel) {
        this.isOpenModel = isOpenModel;
        // controlBtn.setIcon(isOpenModel ? unexpandIcon : expandIcon);
    }

    public void setOpenModel(boolean isOpenModel) {
        // this.isOpenModel = isOpenModel;
        // tranQueue.changeRows(this.isOpenModel);
        changeLayout(isOpenModel);
    }

    public void setDefaultOpenModel(boolean isOpenModel) {
        this.isOpenModel = isOpenModel;
    }

    public void SwitchOpenModel() {
        // this.isOpenModel = !this.isOpenModel;
        tranQueue.changeRows(this.isOpenModel);
    }

    public MedDTDCTransactionPanel(Screen screen, int minRows, int maxRows, boolean isExpand, boolean isAShare) {
        this.screen = screen;
        this.minRows = minRows;
        this.maxRows = maxRows;
        this.isExpand = isExpand;

        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    private void changeLayout(boolean isMore) { // Compatible for existing code
        double[] rowSize = null;
        if (isMore) {
            rowSize = moreRowSize;
        } else {
            rowSize = lessRowSize;
        }

        tableLayout.setRow(rowSize);
        this.removeAll();
        this.add(buySellForceBar, "0, 0, 1, 0");
        // this.add(controlBtn, "1, 1, R, T");
        this.add(tranQueue, "0, 1, 0, " + (rowSize.length - 1));

        tranQueue.changeRows(isMore);
        tranQueue_ext.setDataRowFromIndex(tranQueue.getCurrentRows());

        this.revalidate();
    }

    private void changeLayout() {// change for 10T
        moreRowSize = new double[maxRows + 1];
        for (int i = 0; i < moreRowSize.length; i++) {
            // moreRowSize[i] = 1.0 / (moreRowSize.length);
            moreRowSize[i] = TableLayoutConstants.FILL;
        }

        /* less-model layout */
        lessRowSize = new double[minRows + 1];
        for (int i = 0; i < lessRowSize.length; i++) {
            // lessRowSize[i] = 1.0 / (lessRowSize.length);
            lessRowSize[i] = TableLayoutConstants.FILL;
        }

        double[] rowSize = null;
        if (this.isOpenModel) {
            rowSize = moreRowSize;
        } else {
            rowSize = lessRowSize;
        }

        tableLayout = new TableLayout(new double[][] { { TableLayoutConstants.FILL, 3 }, rowSize });
        this.setLayout(tableLayout);

        // tableLayout.setRow(rowSize);
        this.removeAll();
        this.add(buySellForceBar, "0, 0, 1, 0");
        // this.add(controlBtn, "1, 1, R, T");
        // controlBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        this.add(tranQueue, "0, 1, 0, " + (rowSize.length - 1));

        tranQueue.changeRows(isOpenModel);
        this.revalidate();
    }

    @Override
    public void clearData() {
        buySellForceBar.clearData();
        tranQueue.clearData();
        tranQueue_ext.clearData();
    }

    public void setTranQueue_ext(int RowCnt, int dataRowFromIndex) {
        // bidAskSummaryQueue_ext = new IQBidAskSummaryQueue(screen,
        // screen.getScreenViewType(),RowCnt,dataRowFromIndex);
        tranQueue_ext = new IQTranQueue(screen.getScreenViewType(), RowCnt, RowCnt, screen, tranQueue.getTranList());
        tranQueue_ext.setDataRowFromIndex(dataRowFromIndex);
    }

    private void createGUI() {
        buySellForceBar = new BuySellForceBar();

        tranQueue = new IQTranQueue(screen.getScreenViewType(), minRows, maxRows, screen) {
            public void refresh(String fieldID, Object value) {

                super.refresh(fieldID, value);
                // bidAskSummaryQueue.refresh(fieldID, value);
                tranQueue_ext.refresh(fieldID, value);
            }

        };

        tranQueue_ext = new IQTranQueue(screen.getScreenViewType(), 12, 12, screen, tranQueue.getTranList());
        tranQueue_ext.setDataRowFromIndex(minRows);

        // controlBtn = new IQLabel(expandIcon);
        // controlBtn.addMouseListener(new MouseAdapter() {
        // @Override
        // public void mouseClicked(MouseEvent e) {
        // isOpenModel = !isOpenModel;
        // controlBtn.setIcon(isOpenModel ? unexpandIcon : expandIcon);
        // if (outsideControlPanel != null) {
        // outsideControlPanel.changeLayout();
        // } else if (screen instanceof SingleQuoteScreen) {
        // // ((SingleQuoteScreen) screen).hideSummaryDataLayer(isOpenModel);
        // // changeLayout(isOpenModel);
        // SingleQuoteScreen sq = (SingleQuoteScreen) screen;
        // sq.ChangeLayout();
        // // changeLayout(isOpenModel);
        // // redrawPanel();
        //
        // } else if (screen instanceof MedSingleQuoteScreen) {
        // ((MedSingleQuoteScreen) screen).hideSummaryDataLayer(isOpenModel);
        // changeLayout(isOpenModel);
        // }
        // }
        //
        // });

        this.setControllButtonVisible(isExpand);

        /* more-model layout */
        // moreRowSize = new double[maxRows + 1];
        // for (int i = 0; i < moreRowSize.length; i++) {
        // //moreRowSize[i] = 1.0 / (moreRowSize.length);
        // moreRowSize[i] = TableLayoutConstants.FILL;
        // }
        //
        // /* less-model layout */
        // lessRowSize = new double[minRows + 1];
        // for (int i = 0; i < lessRowSize.length; i++) {
        // //lessRowSize[i] = 1.0 / (lessRowSize.length);
        // lessRowSize[i] = TableLayoutConstants.FILL;
        // }
        //        
        // if(isOpenModel)
        // {
        // tableLayout = new TableLayout(new double[][] { { TableLayoutConstants.FILL, 15 }, moreRowSize });
        // }else{
        // tableLayout = new TableLayout(new double[][] { { TableLayoutConstants.FILL, 15 }, lessRowSize });
        // }
        //
        // this.setLayout(tableLayout);
        //        
        // this.changeLayout(isOpenModel);
        this.changeLayout();
    }

    public void setControllButtonVisible(boolean visible) {
        if (true)
            return;
        // controlBtn.setVisible(visible);
        // if (visible == true)
        // tranQueue.setControlButton(controlBtn);
        // else
        // tranQueue.setControlButton(null);
        // if(screen instanceof MedSingleQuoteScreen)
        if (screen.getScreenViewType() != ScreenViewType.FIQ && screen.getScreenViewType() != ScreenViewType.MIQ) {
            controlBtn.setVisible(visible); // Disabled by Rokcy. let controlBtn show always.
            tranQueue.setControlButton(visible ? controlBtn : null);
        }
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }

        fieldToComponentMap.clear();
        fieldToComponentMap.put(ResManager.getFieldID("buySellTurnoverRatioBar"), buySellForceBar);
        fieldToComponentMap.put(ResManager.getFieldID("transQueue"), tranQueue);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    public void setColor() {
        Color backgroundColour = ResManager.getColor("BackgroundColour");
        Color bidForceAMColor = ResManager.getColor("BidForceAMColor");
        Color bidForcePMColor = ResManager.getColor("BidForcePMColor");
        Color askForcePMColor = ResManager.getColor("AskForcePMColor");
        Color askForceAMColor = ResManager.getColor("AskForceAMColor");
        Color ratioBarTextColor = ResManager.getColor("SingleQuoteScreen.RatioBarText");
        Color bidTextColor = ResManager.getColor("BidTextColor");
        Color askTextColor = ResManager.getColor("AskTextColor");
        Color blockTradeFgColor = ResManager.getColor("SingleQuoteScreen.BlockTradeFgColor");
        Color tranQueueHighlightFgColor = ResManager.getColor("TranQueueHighlightFgColor");
        Color unknownColor = ResManager.getColor("ColNameColor");

        this.setBackground(backgroundColour);
        buySellForceBar
                .setColors(bidForceAMColor, bidForcePMColor, askForcePMColor, askForceAMColor, ratioBarTextColor);
        buySellForceBar.setBackground(backgroundColour);
        tranQueue.setColors(askTextColor, bidTextColor, unknownColor, blockTradeFgColor, tranQueueHighlightFgColor);
        tranQueue_ext.setColors(askTextColor, bidTextColor, unknownColor, blockTradeFgColor, tranQueueHighlightFgColor);
        this.setIcon();
    }

    private void setIcon() {
        expandIcon = ResManager.getIcon(StaticConst.ICON_EXPAND);
        unexpandIcon = ResManager.getIcon(StaticConst.ICON_UNEXPAND);
        // controlBtn.setIcon(isOpenModel ? unexpandIcon : expandIcon);
    }

    public void setFont() {
        // buySellForceBar.setBaseFont(ResManager.getFont("BuySellForceBarFont"));
        // Font tranQueueFont = ResManager.getFont("TranQueueFont");
        // Font blockTradeSignFont = ResManager.getFont("BlockTradeSignFont");
        // tranQueue.setFonts(tranQueueFont, blockTradeSignFont);

        Font busSellForceBarFont = null;
        Font tranQueueFont = null;
        Font blockTradeSignFont = null;

        ScreenViewType type = screen.getScreenViewType();
        switch (type) {
        case MIQ_DQ:
        case MIQ_MQ:
        case MIQ: {
            busSellForceBarFont = ResManager.getFont("MedSingleQuoteScreen.BuySellForceBarFont");
            tranQueueFont = ResManager.getFont("MedSingleQuoteScreen.DTDCTranQueueFont");
            blockTradeSignFont = ResManager.getFont("MedSingleQuoteScreen.BlockTradeSignFont");
            break;
        }
        default: {
            busSellForceBarFont = ResManager.getFont("BuySellForceBarFont");
            tranQueueFont = ResManager.getFont("TranQueueFont");
            blockTradeSignFont = ResManager.getFont("BlockTradeSignFont");
            break;
        }
        }
        buySellForceBar.setBaseFont(busSellForceBarFont);
        tranQueue.setFonts(tranQueueFont, blockTradeSignFont);
        tranQueue_ext.setFonts(tranQueueFont, blockTradeSignFont);
    }

    @Override
    public void setText() {
        tranQueue.setText();
        tranQueue_ext.setText();
    }

    public void regFieldForDTDC(String code) {

        if (this.code.equalsIgnoreCase(code)) {
            return;
        }
        if ((code != null) && (!code.trim().equals(""))) {
            screen.regFields(code, getFieldIDs(), this, true);
            this.code = code;
        }

    }

    public void unRegFieldForDTDC(String code) {
        if ((code != null) && (!code.trim().equals(""))) {
            screen.unRegFields(code, getFieldIDs(), this, true);
            this.code = "";
        }
    }

    /**
     * Active this panel, it will register field ID and send subscribe request.
     */
    public void active() {
        regFieldForDTDC(this.code);
    }

    /**
     * Active this panel, it will unregister field ID and send unSubscribe request.
     */
    public void inactive() {
        unRegFieldForDTDC(this.code);
    }
}
