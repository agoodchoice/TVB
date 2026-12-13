package com.etnet.ui.singlequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQBrokerQueue;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;

/**
 * This panel contain 2 type data: Broker Code, Stock assistant data.
 * 
 * @author IQ team
 */
public class AssistantDataTabPanel_Stock extends TabPanel {
    private BrokerQueuePanel brokerCodePanel;
    private AssistantDataPanel_Stock stockAssistantDataPanel;
    private DataReminderPanel dataReminderPanel;

    JPanel bottomPanel;
    IQScrollPane scrollPane;
    
    public void changeSecCode(String newCode) {
        double height = 35;
        changeHeight(height);
        dataReminderPanel.clearData();
        stockAssistantDataPanel.changeSecCode(newCode);
        brokerCodePanel.clearData();
    }

    public void regFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.regFieldsToScreen(bSubmit);
        stockAssistantDataPanel.regFieldsToScreen(bSubmit);
        dataReminderPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.unRegFieldsToScreen(bSubmit);
        stockAssistantDataPanel.unRegFieldsToScreen(bSubmit);
        dataReminderPanel.unRegFieldsToScreen(bSubmit);
    }

    public AssistantDataTabPanel_Stock(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        brokerCodePanel = new BrokerQueuePanel(IQBrokerQueue.BROKER_CODE, screen);
        stockAssistantDataPanel = new AssistantDataPanel_Stock(screen);
        dataReminderPanel = new DataReminderPanel(screen);
        this.dataReminderPanel.setParentPanel(this);
        
        bottomPanel = new IQPanel() {
            @Override
            public void mappingFieldToComponent() {
            	
            }
            
            @Override
            public void clearData() {
                // TODO Auto-generated method stub

            }
            
            
            public double w = 406D - 20;
            public double h = 40;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension((int) (w * TableLayout.xRatio), (int) (h * TableLayout.yRatio));
            }

            public void setPreferredSize(Dimension preferredSize) {
            	if(preferredSize.width != 0){
            		this.w = preferredSize.width;
            	}
            	
            	if(preferredSize.height != 0){
            		this.h = preferredSize.height;
            	}
            	
            }
            
            public void setPreferredSize(double w, double h) {
            	if(w != 0) {
            		this.w = w;
            	}
            	
            	if( h != 0) {
            		this.h = h;
            	}
            }

        };

        scrollPane = new IQScrollPane(bottomPanel);

        final double BH = 395d;
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { 200 / BH, 1, 125 / BH, TableLayoutConstants.FILL } }; // remain is 70d 
        
        setLayout(new TableLayout(layoutSize));
        
        this.add(brokerCodePanel, "0, 0");
        this.add(scrollPane, "0, 2, 0, 3");
        
        double height = 35;
        changeHeight(height);
        

//        this.add(stockAssistantDataPanel, "0, 2");
//        this.add(dataReminderPanel, "0, 3");
    }
    
// height of stockAssistantDataPanel : fixed 125.
// height of dataReminderPanel : 
    
    public void changeHeight(double height) {
    	double BW = 406d;
    	BW = 0d;
    	//BW = scrollPane.getPreferredSize().getWidth();
    	
    	//scrollPane.setPreferredSize(new Dimension((int)BW, (int)(height+ 125)));
    	//scrollPane.getVerticalScrollBar().sets
    	double aboveHeight = 125-17.5 + 20;
        double BH = height+ aboveHeight;
        
    	this.bottomPanel.setPreferredSize(new Dimension((int)BW, (int)(height+ 125+20)));
		
    	scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    	scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    	scrollPane.getVerticalScrollBar().setValue(0);   
        
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { aboveHeight / BH, TableLayoutConstants.FILL } };

        bottomPanel.removeAll();       
        bottomPanel.setLayout(new TableLayout(layoutSize));
        
        bottomPanel.add(stockAssistantDataPanel, "0, 0");
        
        bottomPanel.add(dataReminderPanel, "0, 1");
        
        
        bottomPanel.invalidate();
        
        scrollPane.invalidate();
        scrollPane.revalidate();
        scrollPane.repaint();
        
    }
    
    public void setColor() {
        brokerCodePanel.setColor();
        stockAssistantDataPanel.setColor();
        dataReminderPanel.setColor();



        changeHeight(35);
    }

    public void setFont() {
        brokerCodePanel.setFont();
        stockAssistantDataPanel.setFont();
        dataReminderPanel.setFont();
    }

    public void setText() {
        brokerCodePanel.setText();
        stockAssistantDataPanel.setText();
        dataReminderPanel.setText();
    }
}
