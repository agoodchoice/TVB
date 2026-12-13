package com.etnet.ui.componets;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.LineBorder;

import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;

import com.etnet.ui.mutiquote.quote.DisclaimerWindow;


import info.clearthought.layout.TableLayout;

public class PopTimingTip extends JComponent {
    private JPanel mainPanel;                                                                                                     
    private JTextArea textComponent;
    private JLabel button;
    private TipListener tipListener;                                                                                              
    private Component tipParent;                                                                                                  
    private int initTime = 0;                                                                                                     
    private int lastTime = 0;                                                                                                     
    private int vanishTime = 0;                                                                                                   
    private JLayeredPane windowLayer;            
    private Point constPoint = new Point(12, 5); 
    private Point constPoint2 = new Point(2,2);  
    private Timer tipTimer;                                                                                                       
    private TipTimerListener tipTimerListener;                                                                                    
    private static PopTimingTip popTimingTip;                                                                                     
    private JRootPane rootPane;               
    private Dimension curTipSize;                                                                                                 
    private int curConType;
    
    private boolean isMousePointIn = false;
    static double autoResizeRatio = 1.0;
    
    private void setMousePointIn(boolean isMousePointIn) {
    	this.isMousePointIn = isMousePointIn;
    }
    
    private boolean isMousePointIn() {
    	return this.isMousePointIn;
    }
    
	private PopTimingTip() {
		  super();
		  initTip();
		  
		  ContentMouseListener l = new ContentMouseListener();
		  mainPanel.addMouseListener(l);
		  textComponent.addMouseListener(l);
		  this.button.addMouseListener(l);
	}

    public static PopTimingTip getInstance() {                                                                                    
        if(popTimingTip == null)
        {                                                                                                
            popTimingTip = new PopTimingTip();                                                                                    
        }                                                                                                                         
        return popTimingTip;                                                                                                      
    } 
    
    private MouseListener linkListener = new HandCursorLabelMouseListener() {
        @Override
        public void mouseClicked(MouseEvent e) {
        	Component ponent = (Component)e.getSource();
            Point p = ponent.getLocationOnScreen();
            int x = p.x;
            int y = p.y;
            
            Frame frame = IQPanel.findParentFrame(PopTimingTip.this);
            if(tipParent != null){
            	frame = IQPanel.findParentFrame(tipParent);
            }
            
            hideTip();
            DisclaimerWindow.show2(frame, x, y);
        }
    };

    
    private void initTip() {                                                                                                      
        this.setLayout(new BorderLayout());                                                                                       
        this.setOpaque(false);                                                                                                    
                                                                                                   
        this.setVisible(false);                                                                                                   
        textComponent = new JTextArea();
        button = new JLabel("Test");
        button.addMouseListener(linkListener);
                                                                                
        textComponent.setBorder(new LineBorder(Color.BLACK));                                                                     
        textComponent.setBackground(new Color(255, 255, 225));
        this.setBackground(new Color(255, 255, 225));
        textComponent.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));                                                                     
        mainPanel = new JPanel();
        mainPanel.setBorder(new LineBorder(Color.BLACK));
        mainPanel.setBackground(new Color(255, 255, 225));
        
        JPanel temp = new JPanel();
        mainPanel.setLayout(new TableLayout(new double[][] {  { TableLayout.FILL }, { TableLayout.FILL,TableLayout.PREFERRED,2} }));
        temp.setBackground(new Color(255, 255, 225));
        mainPanel.add(textComponent, "0, 0");
        mainPanel.add(this.button, "0, 1");
        this.button.setHorizontalAlignment(SwingConstants.LEFT);
        
        this.add(mainPanel, BorderLayout.CENTER);

        tipTimerListener = new TipTimerListener();                                                                                
        tipTimerListener.state = 0;                                                                                               
                                                                                                                                  
        tipListener = new TipListener();                                                                                          
        tipTimer = new Timer(0, tipTimerListener);                                                                                
        tipTimer.setRepeats(true);                                                                                               
                                                                                                                                  
        curTipSize = new Dimension(0,0);                                                                                          
    } 
    
    
    public void showTip() {                                                                                                       
        this.setVisible(true);                                                                                                    
    }                                                                                                                             

    public void hideTip() {
    	if(tipTimer.isRunning()) {
    		tipTimer.stop();
    	}
    	
    	tipTimerListener.state = 1;
        this.setVisible(false);
        
        if(tipParent != null) {                                                                            
            tipParent.removeMouseListener(tipListener);                                                                           
            tipParent.removeMouseMotionListener(tipListener);
            this.setVisible(false);
            tipParent = null;
        }
        
    }
    public void setText() {
    }
    

    public void showTipText(JComponent parent, String text) {
    	showTipText(parent, text, null);
    }
    
    public void setFont() {
        int language = ResManager.getLanguage();
        Font textFont = null;
        
        autoResizeRatio = 1.0;
        if (language == ResManager.ENG){
        	textFont = new Font("Arial", Font.PLAIN, (int)(12 * autoResizeRatio));
        }
        
        if (language == ResManager.ENG){
        	textFont = new Font("Arial", Font.PLAIN, (int)(12 * autoResizeRatio));
        }
        
        else if (language == ResManager.SC){
        	textFont = new Font("SimSun", Font.PLAIN, (int)(12 * autoResizeRatio));
        }
        
        else if (language == ResManager.TC){
        	textFont = new Font("PMingLiU", Font.PLAIN, (int)(12 * autoResizeRatio));
        }
        
        Font linkFont = textFont;
        
        textComponent.setFont(textFont);
        button.setFont(linkFont);
    }
	
    public void showTipText(JComponent parent, String text, MouseEvent e) {
    	this.setVisible(false);
        if(parent == null) {                                                                                                      
            return;                                                                                                               
        }                                                                                                                         

        if(this.tipParent != null && this.tipParent != parent) {
        	hideTip(); 
        	this.tipParent.removeMouseListener(tipListener);                                                                           
        	this.tipParent.removeMouseMotionListener(tipListener);
        }
        
        this.tipParent = parent;                                                                                                       
                                                                                                                                  
        this.rootPane = parent.getRootPane();                                                                                          

        if(this.rootPane == null) {                                                                                                    
            return;                                                                                                               
        }                                                                                                                         
                                                                                                                                  
        JLayeredPane layerPane = rootPane.getLayeredPane();                                                                       

        if(windowLayer != null && windowLayer != layerPane) {                                                                     
            windowLayer.remove(this);                                                                                             
        }                                                                                                                         
        windowLayer = layerPane;                                                                                                  

        tipParent.removeMouseListener(tipListener);                                                                               
        tipParent.removeMouseMotionListener(tipListener);                                                                         
        layerPane.remove(this);                                                                                                   

        layerPane.add(this, JLayeredPane.POPUP_LAYER);                                                                            

        tipParent.addMouseMotionListener(tipListener);                                                                            
        tipParent.addMouseListener(tipListener);                                                                                  
        textComponent.setText(text);
        button.setText("Test");
                                                                                                             
        setFont();
        String Disclaimertext = ResManager.getText("SetupScreen.DisclaimerTabName");
        this.button.setText(Disclaimertext);
        
        Dimension textDimension= textComponent.getPreferredSize();
        Dimension buttonDimension= button.getPreferredSize();
        curTipSize.height  =  textDimension.height + buttonDimension.height;
        curTipSize.width  =  textDimension.width + 3; // + buttonDimension.width;
        this.setSize(curTipSize.width, curTipSize.height);
        Color textLinkColor = Color.BLUE;
        this.button.setForeground(textLinkColor);
        mainPanel.doLayout();
        this.setMousePointIn(false);
        this.setVisible(true);
        if(e != null) {
        	this.followWithMouse(e);
        }
    }                                                                                                                             

    public void setConfigure(int contentType, int initTime) {
        curConType = contentType;                                                                                                 
        this.initTime = initTime;                                                                                                 
    }                                                                                                                             

    private void followWithMouse(MouseEvent e) {                                                                                  
        if(windowLayer == null || tipParent == null) {                                                                                                 
            return;                                                                                                               
        }
        
        Point screenPoint = e.getPoint();
        Point ps = tipParent.getLocationOnScreen();

        SwingUtilities.convertPointToScreen(screenPoint,tipParent);
        if(TableLayout.isMIQ()){
        	screenPoint.x = ps.x +  tipParent.getWidth();
        }else {
        	screenPoint.y = ps.y +  tipParent.getHeight();
        }
        SwingUtilities.convertPointFromScreen(screenPoint, windowLayer);                                               
                                                                                                                                  
        int newLocationX = screenPoint.x + constPoint.x;                                                                          
        int newLocationY = screenPoint.y + constPoint.y;                                                                     
                                                                                                                                  
        Dimension textDimension= textComponent.getPreferredSize();
        Dimension buttonDimension= button.getPreferredSize();
        curTipSize.height  =  textDimension.height + buttonDimension.height + 5;
        curTipSize.width  =  textDimension.width;
        if(curTipSize.width < buttonDimension.width) {
        	curTipSize.width  =  buttonDimension.width;
        }
        
        this.setSize(curTipSize.width, curTipSize.height);

        
        if(newLocationX + curTipSize.width > rootPane.getWidth()) {                                                                  
            newLocationX = screenPoint.x - curTipSize.width - constPoint2.x;                                                         
        }                                                                                                                         
        if(newLocationY + curTipSize.height > rootPane.getHeight()) {                                                                
            newLocationY = screenPoint.y - curTipSize.height - constPoint2.y;                                                     
        }
        
        this.setLocation(newLocationX, newLocationY);
    }                                                                                                                             

    private void setTipState(int state) {                                                                                         
        tipTimer.stop(); 
        if(state == 0) {  //  delay to show
            tipTimerListener.state = 0;                                                                                           
            tipTimer.setInitialDelay(initTime);                                                                                   
            tipTimer.start();   
            setMousePointIn(false);
        } else if(state == 1) { //  wait a while to disappar  when mouse move off.
            tipTimerListener.state = 1;
            tipTimer.setInitialDelay(initTime);                                                                                   
            tipTimer.start();                                                                                                     
        } else {
            tipTimerListener.state = state;
            tipTimer.setInitialDelay(initTime);                                                                                   
            tipTimer.start();                                                                                                     
        }
    }  
    
    private class TipTimerListener implements ActionListener {                                                                    
        int state = 0;                                                                                                                
        public void actionPerformed(ActionEvent e) {
            if(state == 0) {                                                                                                      
                PopTimingTip.this.setVisible(true);
            }else if(state == 1) {
            	if(!isMousePointIn()) {
            		PopTimingTip.this.setVisible(false);
            		tipTimer.stop();
            	}
            }else {
            	state--;
            }
        }                                                                                                                         
    }  
    
    
    private void removeTipAndListener() {                                                                                         
        if(tipParent == null) {                                                                                                   
            return;                                                                                                               
        }                                                                                                                         
        tipParent.removeMouseListener(tipListener);                                                                               
        tipParent.removeMouseMotionListener(tipListener);                                                                         
        if(windowLayer != null) {                                                                                                 
            windowLayer.remove(this);                                                                                             
        }                                                                                                                         
    }                                                                                                                             
         
    private class TipListener extends MouseAdapter implements MouseMotionListener {                                                                              
        public void mouseEntered(MouseEvent e) {
        	setTipState(0);
            followWithMouse(e);                                                                                                   
        }                                                                                                                         
                                                                                                                    
        public void mouseExited(MouseEvent e) {
        	setTipState(8);
        }                                                                                                                         
 
        public void mouseMoved(MouseEvent e){
        }                                                                                                                         
                                                                                                                                  
        public void mouseClicked(MouseEvent e) {                                                                                  
        }

		public void mouseDragged(MouseEvent e) {
		}                                                                                                                         
    }  
    
    
    
    private class ContentMouseListener extends MouseAdapter{                                                                              
        public void mouseEntered(MouseEvent e) {
        	setMousePointIn(true);
        }                                                                                                                         

        public void mouseExited(MouseEvent e) {
        	setMousePointIn(false);
            setTipState(1);                                                                                                       
        }                                                                                                                         
                                                                                                                       
    }
}
