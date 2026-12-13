package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JPanel;

import org.jfree.ui.RectangleInsets;
import org.jfree.util.UnitType;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.commchart.panel.GenerateTimeRange;
import com.etnet.ui.chart.commchart.panel.IChart;
import com.etnet.ui.chart.commchart.panel.mini.DecorateWithTIChartPanel;
import com.etnet.ui.chart.miniChart.DailyMiniChartPanel;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQLabel;

/**
 * This panel contains 2 types data: Broker Code and 5-Minute Chart of security.
 * 
 * @author IQ team
 */
public class FiveMinChartTabPanel_CBBC extends TabPanel {
    // private BrokerQueuePanel brokerCodePanel;

    private FiveMinChartPanel4SQ fiveMinChartPanel;
    private DecorateWithTIChartPanel dailyChart;
    private IQLabel dailyTitleLabel;
    private JPanel dChartTitlePanel = new JPanel();
    
    private SummaryDataPanel_CBBC summaryDataPanel_CBBC;
//    private DailyMiniChartPanel dailyMiniChartPanel;
    private String currentCode = "";

    public void changeChartMargin(){
    	double top = 1.0d;
    	double left = 0.0d;
    	double bottom = 1.0d;
    	double right= 2.0d;
    	RectangleInsets insets = new RectangleInsets(UnitType.ABSOLUTE, top, left, bottom, right);
    	
    	dailyChart.getWithTIChartPanel().getCombinedPlot().setInsets(insets);
    	//dailyChart.setChartLeftRightGap(0,1);
    }
    
    private void initChartLinks() {
    //    linkToBigChart(fiveMunitCompareChart, "TIME_INTERVAL", "I5S2");
        linkToBigChart(dailyChart.getWithTIChartPanel(), "TIME_INTERVAL", "I100");
    }
    private void linkToBigChart(JComponent comp, final String chartTimeType, final String Field) {
        HandCursorMouseListener mouseAction = new HandCursorMouseListener() {
            public void mouseClicked(MouseEvent e) {
                String code = screen.getCode();
                if (code != null && !code.equals("")) {
                    Map<Object, Object> paramMap = IQController.getInstance().getParamMap(IQClient.CHART_ID);
                    paramMap.put(chartTimeType, Field);
                    paramMap.put(StaticConst.SCREENPARAM_CODE, code);
                    IQController.getInstance().userPressedMenuitem(IQClient.CHART_ID, paramMap);
                }
            }
        };
        int count = comp.getComponentCount();
        for (int i = 0; i < count; i++) {
            comp.getComponent(i).addMouseListener(mouseAction);
        }
    }
    
    public void regFieldsToScreen(boolean bSubmit) {
        // brokerCodePanel.regFieldsToScreen(bSubmit);
        fiveMinChartPanel.regFieldsToScreen(bSubmit);
        summaryDataPanel_CBBC.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        // brokerCodePanel.unRegFieldsToScreen(bSubmit);
        fiveMinChartPanel.unRegFieldsToScreen(bSubmit);
        summaryDataPanel_CBBC.unRegFieldsToScreen(bSubmit);
    }

    public FiveMinChartTabPanel_CBBC(Screen screen) {
        super(screen);
    }

    private void createDailyChartTopPanel() {
        dailyTitleLabel = new IQLabel();
        dChartTitlePanel = new JPanel();
        dChartTitlePanel.setLayout(new TableLayout(
                new double[][] { { 5, 0.35, TableLayout.FILL }, { TableLayout.FILL } }));
        dChartTitlePanel.add(dailyTitleLabel, "1,0");
    }
    
    protected void createGUI() {
    	createDailyChartTopPanel();
    	
        // brokerCodePanel = new BrokerQueuePanel(IQBrokerQueue.BROKER_CODE, screen);
        fiveMinChartPanel = new FiveMinChartPanel4SQ();
        // fiveMinChartPanel.addMouseListener(new HandCursorMouseListener() {
        // public void mouseClicked(MouseEvent e) {
        // String code = screen.getCode();
        // IQController.getInstance().userPressedMenuitem(IQClient.CHART_ID,
        // IQController.putCode(IQClient.CHART_ID, code));
        // }
        // });
        fiveMinChartPanel.setScreen(screen);
        summaryDataPanel_CBBC = new SummaryDataPanel_CBBC(screen);
        
        dailyChart = new DecorateWithTIChartPanel(IChart.TIME_TYPE_DAILY, IChart.SHAPE_TYPE_CANDLESTICK, true);
        dailyChart.setTI("", "Vol");
        dailyChart.setDateTickUnitGap(5);
        dailyChart.addChartMouseMoveAction();
        // filter data by calendar days
        dailyChart.setFilterDataByCalDays(60);
        
        
        final double BH = 388d;
        int titleHeight = 22;
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { 155 / BH, titleHeight / BH, TableLayoutConstants.FILL, 39 / BH } };
        setLayout(new TableLayout(layoutSize));

        // this.add(brokerCodePanel, "0, 0");

        this.add(fiveMinChartPanel, "0, 0");
        
        this.add(dChartTitlePanel, "0,1");
        this.add(dailyChart, "0,2");
        this.add(summaryDataPanel_CBBC, "0, 3");

        setColor();
        initChartLinks();
        changeChartMargin();
    }

    public void setColor() {
        // brokerCodePanel.setColor();
       // fiveMinChartPanel.setColor();
        summaryDataPanel_CBBC.setColor();
        
        fiveMinChartPanel.setColor();
        Color tipFgColor = ResManager.getColor("SmallChart.Common.textColor");
        Color tipValFgColor = ResManager.getColor("BidTextColor");
        dailyChart.setOHLCForegroundColor(tipFgColor, tipValFgColor);
        
        Color titleTextColor = ResManager.getColor("TitleTextColor");
        Color titleBarBGColor = ResManager.getColor("TitleBarBGColor");
        dChartTitlePanel.setBackground(titleBarBGColor);
        dailyTitleLabel.setForeground(titleTextColor);

    }

    public void setFont() {
        // brokerCodePanel.setFont();
      //  fiveMinChartPanel.setFont();
        summaryDataPanel_CBBC.setFont();
        
        fiveMinChartPanel.setFont();
        Font titleBarSmallFont = ResManager.getFont("TitleBarSmallFont");
        dailyTitleLabel.setBaseFont(titleBarSmallFont);
        Font wordFont = new Font("", Font.BOLD, 13);
        dailyChart.setOHLCFont(titleBarSmallFont, wordFont, wordFont);
        dailyTitleLabel.setBaseFont(titleBarSmallFont);
    }

    public void setText() {
        // brokerCodePanel.setText();

        summaryDataPanel_CBBC.setText();

        fiveMinChartPanel.setText();        
        dailyChart.setOHLCTipText();
        dailyTitleLabel.setText(ResManager.getText("DailyMiniChartPanel.topPanel_title"));

    }

    public void refresh(DataStruct obj) {
        if (obj == null)
            return;
      //  fiveMinChartPanel.refresh(obj);
    }

    public void changeSecCode() {
        if (isActive()) {
            currentCode = screen.getCode();
            if(fiveMinChartPanel != null){
            	//fiveMinChartPanel.active(); //Future chart.
            	fiveMinChartPanel.changeSecCode(currentCode);
            }

            // Added by Rocky  for the new-60-day-chart (copied from SV2)
            if(dailyChart != null){
                List<String> codeList = new ArrayList<String>();
                codeList.add(currentCode);
              // Stop the previous chart request and then subscribe the new request
                dailyChart.changeSecCode(codeList); 
            }

        }
    }

    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);

            currentCode = screen.getCode();
            if(fiveMinChartPanel != null){
            	fiveMinChartPanel.active(); //Future chart.
            }

            // Added by Rocky  for the new-60-day-chart (copied from SV2)
            if(dailyChart != null){
                currentCode = screen.getCode();
                List<String> codeList = new ArrayList<String>();
                codeList.add(currentCode);
              // Stop the previous chart request and then subscribe the new request
                dailyChart.changeSecCode(codeList); 
            }
            
            this.setActive(true);
        }
    }

    public void stopDailyChartRequest() {
//        if (dailyMiniChartPanel != null) {
//            dailyMiniChartPanel.unSubChart(screen.getCode());
//        }
    }

    public void onlySendChartRequest() {
//        ((SendFiveMinChartReq) screen).subFiveChart(screen.getCode());
//        if (dailyMiniChartPanel != null) {
//            dailyMiniChartPanel.subChart(screen.getCode());
//        }
    	
        if(fiveMinChartPanel != null){
        	fiveMinChartPanel.active();
        	//fiveMinChartPanel.changeSecCode(screen.getCode());
        }

        if(dailyChart != null){
            currentCode = screen.getCode();
            List<String> codeList = new ArrayList<String>();
            codeList.add(currentCode);
            dailyChart.changeSecCode(codeList);
        }
    }

    public void reconnect() {
        ((SendFiveMinChartReq) screen).unsubFiveChart(screen.getCode());
        ((SendFiveMinChartReq) screen).subFiveChart(screen.getCode());
//        if (dailyMiniChartPanel != null) {
//            dailyMiniChartPanel.unSubChart(screen.getCode());
//            dailyMiniChartPanel.subChart(screen.getCode());
//        }
    }

    public void inactive() {
        if (isActive()) {
            if (isActive()) {
                //unRegFieldsToScreen(true);
                
                fiveMinChartPanel.inactive();
                fiveMinChartPanel.clearData();
                dailyChart.stopRequest();
                dailyChart.clearData();
                
                this.clearData();
                this.setActive(false);

            }
        }
    }

    public void addCode(String code) {
//        fiveMinChartPanel.singleChart.ClearData();
//        fiveMinChartPanel.singleChart.addCode(code);
        fiveMinChartPanel.SetText(code);
//        if (dailyMiniChartPanel != null) {
//            dailyMiniChartPanel.clearData();
//        }
    }

    public void removeCode(String code) {
//        fiveMinChartPanel.singleChart.removeCode(code);
    }

    public void addCode1(String code) {
//        fiveMinChartPanel.singleChart1.addCode(code);
    }

    public void removeCode1(String code) {
//        fiveMinChartPanel.singleChart1.removeCode(code);
    }
}
