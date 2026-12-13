package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;

import info.clearthought.layout.TableLayout;

public class TVComboboxPopupMenu extends JPopupMenu {
	private static final long serialVersionUID = 1L;
	private JPanel innerPanel;
	private int panelType;
	private JComboBox combobox;

	public static final int HEAD_PANEL_HEIGHT = 24;

	public JComboBox getCombobox() {
		return combobox;
	}

	private JTextField textField;

	private JPanel bottomPanel;
	private IQLabel idxLb1;
	private IQLabel idxLb2;
	private IQLabel idxLb3;
	private IQLabel idxLb4;
	private TVComBoBoxTablePanel tablePanel;

	private double[][] sizeBoth = { { TableLayout.FILL }, { 32, TableLayout.FILL } };  //slove Top Tab bar's text and border too close
	private double[][] sizBottomPanel = { { 0.23, 2, 0.3, 2, 0.23, 2, 0.24 }, { TableLayout.FILL } };
	private TableLayout layout;
	private TVInputTextPanel inputTextPanel;
	private Font pulldownFont = null;
	private String pulldownTabidxLb1 = null;
	private String pulldownTabidxLb2 = null;
	private String pulldownTabidxLb3 = null;
	private String pulldownTabidxLb4 = null;
	private int keeplastTabID = 1;
	

	TVComboboxPopupMenu(TVInputTextPanel panel, JComboBox combobox) {
		super();
		this.inputTextPanel = panel;
		this.combobox = combobox;
		this.setFocusable(false);
		this.textField = (JTextField) combobox.getEditor().getEditorComponent();
		changeTabLangText();
		createGUI();
	}

	private void createGUI() {
		innerPanel = new JPanel();
		this.add(innerPanel);
		bottomPanel = new JPanel();
		bottomPanel.setLayout(new TableLayout(sizBottomPanel));
		tablePanel = new TVComBoBoxTablePanel(this);
		idxLb1 = new IQLabel();
		idxLb2 = new IQLabel();
		idxLb3 = new IQLabel();
		idxLb4 = new IQLabel();
		idxLb1.setOpaque(true);
		idxLb2.setOpaque(true);
		idxLb3.setOpaque(true);
		idxLb4.setOpaque(true);
		idxLb1.setHorizontalAlignment(SwingConstants.CENTER);
		idxLb2.setHorizontalAlignment(SwingConstants.CENTER);
		idxLb3.setHorizontalAlignment(SwingConstants.CENTER);
		idxLb4.setHorizontalAlignment(SwingConstants.CENTER);
		bottomPanel.setBackground(Color.WHITE);

		layout = new TableLayout(sizeBoth);
		innerPanel.setLayout(layout);
		bottomPanel.add(idxLb1, "0,0");
		bottomPanel.add(idxLb2, "2,0");
		bottomPanel.add(idxLb3, "4,0");
		bottomPanel.add(idxLb4, "6,0");
		innerPanel.add(bottomPanel, "0, 0");
		innerPanel.add(tablePanel, "0, 1");

		idxLb1.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {
				changeTab(1);
			}

		});

		idxLb2.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {
				changeTab(2);
			}

		});

		idxLb3.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {
				changeTab(3);
			}

		});

		idxLb4.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {
				changeTab(4);
			}

		});
	}

	public void changeTab(int index) {
	    
	    keeplastTabID = index;
		switch (index) {
		case 1:
			idxLb1.setBackground(Color.WHITE);
			idxLb2.setBackground(Color.GRAY);
			idxLb3.setBackground(Color.GRAY);
			idxLb4.setBackground(Color.GRAY);
			break;
		case 2:
			idxLb2.setBackground(Color.WHITE);
			idxLb1.setBackground(Color.GRAY);
			idxLb3.setBackground(Color.GRAY);
			idxLb4.setBackground(Color.GRAY);
			break;
		case 3:
			idxLb3.setBackground(Color.WHITE);
			idxLb1.setBackground(Color.GRAY);
			idxLb2.setBackground(Color.GRAY);
			idxLb4.setBackground(Color.GRAY);
			break;
		case 4:
			idxLb4.setBackground(Color.WHITE);
			idxLb1.setBackground(Color.GRAY);
			idxLb2.setBackground(Color.GRAY);
			idxLb3.setBackground(Color.GRAY);
			break;

		default:
			break;
		}
		tablePanel.changeTab(index);
		changeTabLangText();
		setText();
		setFont();
	}
	
   public void changeTabLangText() {
        int language = ResManager.getLanguage();
        
        if(language == ResManager.ENG){
            pulldownFont = new Font("Arial", Font.PLAIN, (int)(22));
            pulldownTabidxLb1 = "Index/Future";
            pulldownTabidxLb2 = "Forex/Commodity";
            pulldownTabidxLb3 = "Global Index";
            pulldownTabidxLb4 = "Treasury Yield";
        }else if (language == ResManager.SC){
           pulldownFont = new Font("SimSun", Font.PLAIN, (int)(22));
           pulldownTabidxLb1 = "指数/期货";
           pulldownTabidxLb2 = "外汇/商品";
           pulldownTabidxLb3 = "环球指数";
           pulldownTabidxLb4 = "国库债券";
        }else if (language == ResManager.TC){
           pulldownFont = new Font("PMingLiu", Font.PLAIN, (int)(22));
           pulldownTabidxLb1 = "指數/期貨";
           pulldownTabidxLb2 = "外匯/商品";
           pulldownTabidxLb3 = "環球指數";
           pulldownTabidxLb4 = "國庫債券";
        }
   }

	public void changeCodeFromCombobox(String fullName) {
		inputTextPanel.changeCodeFromCombobox(fullName);
	}

	public JPanel getInnerPanel() {
		return innerPanel;
	}

	/** Press the tab in the bottomoanel */
	// private String allText = "\u5168\u90e8";
	public void setActivePanel(int panelType) {
		this.panelType = panelType;
		this.textField = (JTextField) this.combobox.getEditor().getEditorComponent();
		textField.requestFocusInWindow();
		//old always tab#1
		//changeTab(panelType);
		changeTab(keeplastTabID);
		innerPanel.updateUI();
	}

	public int getPanelType() {
		return panelType;
	}

	public void setText(String text) {
		textField.setText(text);
	}

	public void setTextField(JTextField textField) {
		this.textField = textField;
	}

	public JComboBox getComboBox() {
		return combobox;
	}

	public boolean isShowing() {
		if (this.isVisible()) {
			return true;
		} else {
			return false;
		}
	}

	public void destroy() {
		// TODO Auto-generated method stub
	}

	public void setText() {
		idxLb1.setText(pulldownTabidxLb1);
        idxLb2.setText(pulldownTabidxLb2);
        idxLb3.setText(pulldownTabidxLb3);
        idxLb4.setText(pulldownTabidxLb4);
	}

	public void setFont() {
        idxLb1.setFont(pulldownFont);
        idxLb2.setFont(pulldownFont);
        idxLb3.setFont(pulldownFont);
        idxLb4.setFont(pulldownFont);
        setColor();
	}

	public void setColor() {
        idxLb1.setForeground(Color.black);
        idxLb2.setForeground(Color.black);
        idxLb3.setForeground(Color.black);
        idxLb4.setForeground(Color.black);
	}

}
