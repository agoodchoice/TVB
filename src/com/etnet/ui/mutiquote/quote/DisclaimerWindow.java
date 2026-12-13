package com.etnet.ui.mutiquote.quote;

import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.Parameters;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.comm.WebFunctionView;
import com.etnet.ui.componets.IQTextArea;
import com.etnet.ui.limitalarm.arlertwindow.LimitAlarmAddWindow;
import com.etnet.ui.limitalarm.setup.LimitAlarmSetupTabelModel;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

import info.clearthought.layout.TableLayout;

public class DisclaimerWindow  extends JPanel implements ActionListener{
	private static JButton okButton = new JButton("OK");
    private static JTextPane textComponent  = new JTextPane();
    private static JScrollPane jsp=new JScrollPane(textComponent);
    static double autoResizeRatio = 1.0;//autoResizeRatio = 1.0;
    
    private static int width = (int)(485 * autoResizeRatio);
    private static int height = (int)(300 * autoResizeRatio);

	public DisclaimerWindow() {
		// TODO Auto-generated constructor stub
		textComponent  = new JTextPane();
		textComponent.addHyperlinkListener(new IQHyperlinkListener());
		jsp = new JScrollPane(textComponent);
		jsp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		
		okButton = new JButton("OK");
		
		textComponent.setContentType("text/html");
		textComponent.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
		textComponent.setBackground(new Color(245, 245, 245));
		this.removeAll();
		this.setLayout(new TableLayout(new double[][] {  {2, TableLayout.FILL }, { 2,TableLayout.FILL,20.0/height, 1} }));
		// this.setLayout(new TableLayout(new double[][] {  {2, TableLayout.FILL }, { 2, TableLayout.FILL, 50.0, 1} }));

		this.add(jsp, "1, 1");

        this.add(okButton, " 1, 2");
        setFont();

        textComponent.setEditable(false);
        okButton.addActionListener(this);
        
        jsp.getVerticalScrollBar().setValue(0);
        this.jsp.updateUI();
	}
	
    public  void setColor() {
    	
    }

    public static void setFont() {
        int language = ResManager.getLanguage();
        Font buttonFont = null;
        autoResizeRatio = 1.0;
        Font textFont = new Font("Arial", Font.PLAIN, (int)(12*autoResizeRatio));
        
        if (language == ResManager.ENG){
        	buttonFont = new Font("Arial", Font.PLAIN, (int)(12*autoResizeRatio));
        } else if (language == ResManager.SC){
        	buttonFont = new Font("SimSun", Font.PLAIN, (int)(12*autoResizeRatio));
        } else if (language == ResManager.TC){
        	buttonFont = new Font("PMingLiU", Font.PLAIN, (int)(12*autoResizeRatio));
        }
        
        textComponent.setFont(textFont);
        okButton.setFont(buttonFont);
        
        okButton.setText(ResManager.getText("LimitAlarm.report_tipClose"));
		if(Parameters.NAV_disclaimers != null) {
			String text = Parameters.NAV_disclaimers[0];
			textComponent.setText(text);
		}
        
		jsp.getVerticalScrollBar().setValue(0);//,  do a update / refresh
		jsp.updateUI();
    }
    
    
    private static DisclaimerWindow window = new DisclaimerWindow();
    private static JDialog dialog = createDialog(null, true, width, height);

    static JDialog createDialog(Frame frame, boolean modal, int width, int height) {
        
        final JDialog dialog = new JDialog(frame, true);
        dialog.setUndecorated(true);
        dialog.getRootPane().setWindowDecorationStyle(JRootPane.PLAIN_DIALOG);
        
        dialog.setSize((int)(width*autoResizeRatio), (int)(height*autoResizeRatio));
        
        dialog.setContentPane(window);
        dialog.setResizable(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        return dialog;
    }

    public static void show(Frame client, String code, int x, int y, int width, int height) {
        dialog = createDialog(client, true, width, height);

        dialog.setLocation((int) (x - 0.5 * dialog.getBounds().getWidth()), y);

        dialog.setVisible(true);
    }

    public static void show2(Frame client, int x, int y) {
    	window = new DisclaimerWindow();
    	
        dialog = createDialog(client, true, width, height);
        String disclaimertext = ResManager.getText("SetupScreen.DisclaimerTabName");
        dialog.setTitle(disclaimertext);
        Point point = client.getLocationOnScreen();
        
        int newX = point.x + (int) client.getWidth() / 2 - window.getWidth() / 2;
        int newY = point.y + (int) client.getHeight() / 2 - window.getHeight() / 2 ;
        
        newX = newX - width / 2 + 15;
        newY = newY - height / 2 + 15;
        dialog.setLocation(newX, newY);
        
        dialog.setVisible(true);
        setFont();
        
        JScrollBar verticalScrollBar =jsp.getVerticalScrollBar();
        if(verticalScrollBar != null) {
        	verticalScrollBar.setValue(0);
        }

        JScrollBar horizontalScrollBar =jsp.createHorizontalScrollBar();
        if(horizontalScrollBar != null) {
        	horizontalScrollBar.setValue(0);
        }

    }
    
	public void actionPerformed(ActionEvent e) {
		dialog.setVisible(false);
	}

	
    class IQHyperlinkListener implements HyperlinkListener {

        public void hyperlinkUpdate(HyperlinkEvent e) {
            if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                String hrefContent = e.getDescription().trim();
                try {
                    WebFunctionView.openBrowserWindow(IQClient.getInstance(), hrefContent, "common", 823, 580);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

    }
    
}
