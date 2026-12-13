package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.plaf.ComboBoxUI;
import javax.swing.plaf.basic.BasicComboBoxEditor;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.componets.SteppedComboBoxUI;
import com.etnet.ui.util.KeyIgnorDocumentEx;
import com.etnet.ui.util.PinYinSearchHelper;

public class TVFutrueIndexComboBox_TV3 extends TVComBoBox {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	protected IQTextField textField;
	private PinYinSearchHelper pinYinSearchHelper;
	private KeyIgnorDocumentEx keyIgnorDocumentEx;
	double autoResizeRatio = IQController.monitorRatio;
	private TVComboboxPopupMenu tvComboboxPopupMenu;
	private TVInputTextPanel inputTextPanel;

	public TVFutrueIndexComboBox_TV3(Vector<String> dataList) {
		super(dataList);
		init(dataList);
		addNewAction();

	}

	public TVFutrueIndexComboBox_TV3(TVInputTextPanel inputTextPanel) {
		super(new Vector<String>());
		this.inputTextPanel = inputTextPanel;
		init(new Vector<String>());
		addNewAction();
	}

	private void init(Vector<String> dataList) {
		BasicComboBoxEditor editor = new BasicComboBoxEditor() {
			{
				editor = new IQTextField() {
					private static final long serialVersionUID = 1L;

					protected void firePropertyChange(String propertyName, Object oldValue, Object newValue) {
						if (!propertyName.equals("background")) {
							super.firePropertyChange(propertyName, oldValue, newValue);
						}
					}

					@Override
					public void setText(String t) {
						if (pinYinSearchHelper != null) {
							pinYinSearchHelper.setCanShowPinYinSearch(false);
							super.setText(t);
							pinYinSearchHelper.setCanShowPinYinSearch(true);
						} else {
							super.setText(t);
						}
					}
				};
			}
		};

		this.textField = (IQTextField) editor.getEditorComponent();
		keyIgnorDocumentEx = new KeyIgnorDocumentEx(ResManager.getIgnorKeys(IQClient.TVB_CHART_ID));
		this.textField.setDocument(keyIgnorDocumentEx);
		this.setEditor(editor);
		this.setSelectedItem(null);
		this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		this.setEditable(true);
		this.getEditor().setItem(null);
		// this.setPopupWidth((int)(387*autoResizeRatio));
		this.setPopupWidth(1, 1); // 3 - IQ Popup screen fixed layout ratio,
									// i.e. using IQController.ratio type
		this.setPopupLeftAlign(true);
		this.getClickButton().setBorderPainted(false);
		textField.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.lightGray));
		textField.setHorizontalAlignment(JTextField.CENTER);
		tvComboboxPopupMenu = new TVComboboxPopupMenu(inputTextPanel, this);

	}

	public void changeCodeFromCombobox(String fullName) {
		inputTextPanel.changeCodeFromCombobox(fullName);
	}

	private void addNewAction() {
		ComboBoxUI comboBoxUI = this.getUI();
		if (comboBoxUI instanceof SteppedComboBoxUI) {
			final JButton button = ((SteppedComboBoxUI) comboBoxUI).getClickButton();
			button.removeMouseListener(((SteppedComboBoxUI) comboBoxUI).getPopup().getMouseListener()); // remove
																										// arrow
			button.addMouseListener(new MouseAdapter() {
				public void mouseReleased(MouseEvent e) {
					if (!button.isEnabled()) {
						return;
					}
					if (pinYinSearchHelper.isPinYinSearchVisible()) {
						pinYinSearchHelper.setCodeSearchVisible(false);
					}
					if (tvComboboxPopupMenu.isVisible()) {
						tvComboboxPopupMenu.setVisible(false);
					} else {
						tvComboboxPopupMenu.getInnerPanel().setPreferredSize(new Dimension(636, 256));  //new height to fix 7.6 rows have shift up/down
					    tvComboboxPopupMenu.show(TVFutrueIndexComboBox_TV3.this, 0, -252);
						tvComboboxPopupMenu.setActivePanel(1);
						tvComboboxPopupMenu.requestFocus();
					}
				}
			});
		}

	}

	public void setTvComboboxPopupMenuVisible(boolean b) {
		tvComboboxPopupMenu.setVisible(b);
	}

	public void setIgnorArray(String[] ignorWords) {
		keyIgnorDocumentEx.setIgnorArray(ignorWords);
	}

	public void setNotFilterList(List<String> notFilterList) {
		keyIgnorDocumentEx.setNotFilterOrigionList(notFilterList);
	}

	public IQTextField getTextField() {
		return this.textField;
	}

	public void setFocus() {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				textField.requestFocusInWindow();
				textField.selectAll();
			}
		});
	}

	public void clearData() {
		this.setSelectedIndex(-1);
		textField.setText("");
	}

	public void setBaseFont(Font font) {
		//super.setBaseFont(ResManager.getFont("PinYinSrhFont"));
		//super.setEditorBaseFont(font);
		super.setBaseFont(font);
		super.setEditorBaseFont(font);

	}

	public void setTextColor(Color color, Color bgColor) {
		textField.setForeground(color);
		textField.setBackground(bgColor);
		this.setPopupBackground(Color.white);
	}

	public void setText(String codeText) {
		this.textField.setText(codeText);
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				textField.requestFocus();
			}
		});
	}

	public synchronized void refreshComboBoxData(final Vector<String> underlyCodeVector,
			final PinYinSearchHelper pinYinSearchHelper) {
		this.pinYinSearchHelper = pinYinSearchHelper;
		// SwingUtilities.invokeLater(new Runnable() {
		// public void run() {
		// if (pinYinSearchHelper != null) {
		// pinYinSearchHelper.setCanShowPinYinSearch(false);
		// resetComboxValue(underlyCodeVector);
		// pinYinSearchHelper.setCanShowPinYinSearch(true);
		// } else {
		// resetComboxValue(underlyCodeVector);
		// }
		// }
		//
		// private void resetComboxValue(final Vector<String> underlyCodeVector)
		// {
		// TVFutrueIndexComboBox.this.removeAllItems();
		// for (String item : underlyCodeVector) {
		// TVFutrueIndexComboBox.this.addItem(item);
		// }
		// }
		// });
		tvComboboxPopupMenu.setText();
	}

	public void destory() {
		this.removeAll();
	}
}
