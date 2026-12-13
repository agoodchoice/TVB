package com.etnet.ui.util;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ComboBoxEditor;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.etnet.client.IQController;
import com.etnet.storage.struct.DataStruct;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.chart.tvchart.TVFutrueIndexComboBox;
import com.etnet.ui.chart.tvchart.TVFutrueIndexComboBox_TV3;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.ToolKitMouseEvent;
import com.etnet.ui.monitorlist.CodeSearchJPanel;
import com.etnet.ui.monitorlist.CodeSearchListTablePanel;
import com.etnet.ui.translog.Util;

public class PinYinSearchHelper {

	private CodeSearchJPanel cdSearchJPanel;
	private Screen screen;
	private JComponent invoker;
	private int width;
	private int height;
	private JLayeredPane layeredPane;
	private ToolKitMouseEvent toolKitMouseEvent;
	private boolean isCanShowPinYinSearch = true;
	private JComboBox comboBox;
	private PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
	protected String lastQueryStr;
	private JTextField textField;
	public static final String chartInfoKey = "ChartInfo";
	public static final String codeKey = "Code";
	private boolean isClearTextField = true;
	double autoResizeRatio = IQController.monitorRatio;
	boolean isTV3_Mode = false;
	public static PinYinSearchHelper newInstance() {
		return new PinYinSearchHelper();
	}

	public PinYinSearchHelper initChartPinYinSearch(final Screen screen, final JComponent invoker, int width,
			int height, boolean isTV3_Mode) {
		this.isTV3_Mode = isTV3_Mode;
		this.init(screen, invoker, width, height);
		cdSearchJPanel.getCurrSelectedTab().setListType(4);
		cdSearchJPanel.getCurrSelectedTab().setChartList(IndexFutureUtil.getIndexFutStructList());
		return this;
	}

	public PinYinSearchHelper initFutruePinYinSearch(final Screen screen, final JComponent invoker, int width,
			int height) {
		this.init(screen, invoker, width, height);
		cdSearchJPanel.getCurrSelectedTab().setListType(1);
		cdSearchJPanel.getCurrSelectedTab().setFutureList(null);
		return this;
	}

	public PinYinSearchHelper initOptionPinYinSearch(final Screen screen, final JComponent invoker, int width,
			int height) {
		this.init(screen, invoker, width, height);
		cdSearchJPanel.getCurrSelectedTab().setListType(3);
		cdSearchJPanel.getCurrSelectedTab().setOptionList(null);
		return this;
	}

	public PinYinSearchHelper initWarrantPinYinSearch(final Screen screen, final JComponent invoker, int width,
			int height) {
		this.init(screen, invoker, width, height);
		cdSearchJPanel.getCurrSelectedTab().setListType(2);
		cdSearchJPanel.getCurrSelectedTab().setWarrantList(null);
		return this;
	}

	private void init(final Screen screen, final JComponent invoker, int width, int height) {
		this.screen = screen;
		this.invoker = invoker;
		this.width = width;
		this.height = height;
		if (invoker instanceof JComboBox) {
			this.comboBox = ((JComboBox) invoker);
			textField = (JTextField) comboBox.getEditor().getEditorComponent();
		} else if (invoker instanceof JTextField) {
			textField = (JTextField) invoker;
		} else {
			throw new IllegalArgumentException("invoker only be JTextField or JComboBox");
		}
		Screen pinYinScreen = new PinYinSearchScreen() {
			private static final long serialVersionUID = 1L;

			public void changeSelectedSecCode(IndexFutStruct chartInfo) {
				setCanShowPinYinSearch(false);
				propertyChangeSupport.firePropertyChange(chartInfoKey, null, chartInfo);
				setCanShowPinYinSearch(true);
			}

			@Override
			public void changeSecCode(String newCode) {
				setCanShowPinYinSearch(false);
				propertyChangeSupport.firePropertyChange(codeKey, null, newCode);
				setCanShowPinYinSearch(true);
			}

			@Override
			public void setCodeSearchVisible(boolean b) {
				PinYinSearchHelper.this.setCodeSearchVisible(b);
			}
		};
		pinYinScreen.setTextField(textField);
		if (cdSearchJPanel == null) {
			cdSearchJPanel = new CodeSearchJPanel(-1, pinYinScreen, true) {
				private static final long serialVersionUID = 1L;

				public void setVisible(boolean flag) {
					if (flag) {
						initSizeAndLocation();
					} else {
						lastQueryStr = null;
					}
					super.setVisible(flag);
				}

			};
			toolKitMouseEvent = new ToolKitMouseEvent(cdSearchJPanel);
		}
		textField.addKeyListener(new java.awt.event.KeyAdapter() {
			public void keyReleased(KeyEvent e) {
				// if input is stock, no code search
				if (Util.validateCode(textField.getText())) {
					setCodeSearchVisible(false);
					return;
				}
				cdSearchJPanel.getCurrSelectedTab().highlightRow = 0;
				cdSearchJPanel.getCurrSelectedTab().setTableInfocus(false);
				getLayeredPane().add(cdSearchJPanel, JLayeredPane.POPUP_LAYER, 0);
				cdSearchJPanel.getCurrSelectedTab().codeSearchTable.invalidate();
				cdSearchJPanel.getCurrSelectedTab().codeSearchTable.repaint();

				switch (e.getKeyCode()) {
				case KeyEvent.VK_ENTER:
					if (cdSearchJPanel.isVisible()) {
						cdSearchJPanel.getCurrSelectedTab().changeDefaultCode();
					}
				case KeyEvent.VK_ESCAPE:
					setCodeSearchVisible(false);
					if (isClearTextField) {
						textField.setText("");
					}
					textField.requestFocusInWindow();
					break;
				case KeyEvent.VK_SPACE:
					break;
				case KeyEvent.VK_DOWN:
					cdSearchJPanel.getCurrSelectedTab().setTableInfocus(true);
					cdSearchJPanel.getCurrSelectedTab().getCodeSearchTable().requestFocusInWindow();
					break;
				case KeyEvent.VK_UP:
					cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
					break;
				case KeyEvent.VK_PAGE_DOWN:
					cdSearchJPanel.getCurrSelectedTab().setCurrPage(0);
					break;
				case KeyEvent.VK_PAGE_UP:
					cdSearchJPanel.getCurrSelectedTab().setCurrPage(1);
					break;
				default:
					break;
				}
				if ("".equals(textField.getText()))
					setCodeSearchVisible(false);
			}
		});
		textField.getDocument().addDocumentListener(new DocumentListener() {
			public void changedUpdate(DocumentEvent e) {
			}

			public void insertUpdate(DocumentEvent e) {
				executePinYinSearch(screen, textField);
			}

			private void executePinYinSearch(final Screen screen, final JTextField textField) {
				String queryStr = textField.getText();
				if (queryStr == null) {
					return;
				}
				queryStr = queryStr.trim();
				if (!isCanShowPinYinSearch() || queryStr.equals("") || Util.validateCode(queryStr)) {
					return;
				}
				if (lastQueryStr != null && lastQueryStr.equals(textField.getText().trim())) {
					return;
				}
				lastQueryStr = textField.getText().trim();
				cdSearchJPanel.query(lastQueryStr.toUpperCase(), screen.getCode());
				if (invoker instanceof TVFutrueIndexComboBox_TV3) {
					((TVFutrueIndexComboBox_TV3) invoker).setTvComboboxPopupMenuVisible(false);
				}
				if (!isPinYinSearchVisible()) {
					setCodeSearchVisible(true);
				}
			}

			public void removeUpdate(DocumentEvent e) {
				executePinYinSearch(screen, textField);
			}
		});
		if (this.comboBox != null) {
			KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
			Object oldKey = comboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(ks);
			comboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks, "noList");
			Action oldAction = comboBox.getActionMap().get(oldKey);
			comboBox.getActionMap().put("noList", new NoListAction(oldAction));

			KeyStroke ks_space = KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0);
			comboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(ks_space, "space");
			comboBox.getActionMap().put("space", new SpaceAction());

			KeyStroke pdown = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
			Action oldPageDownAction = comboBox.getActionMap()
					.get(comboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(pdown));
			comboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pdown, "pagedown");
			comboBox.getActionMap().put("pagedown", new NoListAction(oldPageDownAction));

			KeyStroke pup = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, 0);
			Action oldPageUpAction = comboBox.getActionMap()
					.get(comboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).get(pup));
			comboBox.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(pup, "pageup");
			comboBox.getActionMap().put("pageup", new NoListAction(oldPageUpAction));
		}
	}

	public static class PinYinSearchScreen extends Screen {
		private static final long serialVersionUID = 1L;

		@Override
		public void update(DataStruct dataStruct) {
		}

		public void setCodeSearchVisible(boolean b) {
		}

		public void changeSelectedSecCode(IndexFutStruct chartInfo) {
		}
	}

	public void addPinYinSearchListener(PropertyChangeListener listener) {
		propertyChangeSupport.addPropertyChangeListener(listener);
	}

	private class NoListAction extends AbstractAction {
		private static final long serialVersionUID = 1L;
		private Action oldAction;

		public NoListAction(Action oldAction) {
			this.oldAction = oldAction;
		}

		public void actionPerformed(ActionEvent e) {
			if (this.oldAction != null && !cdSearchJPanel.isVisible()) {
				this.oldAction.actionPerformed(e);
			}
		}
	}

	private class SpaceAction extends AbstractAction {
		private static final long serialVersionUID = 1L;

		public void actionPerformed(ActionEvent e) {
			JComboBox comboBox = (JComboBox) e.getSource();
			ComboBoxEditor editor = comboBox.getEditor();
			JTextField text = (JTextField) editor.getEditorComponent();
			if (!"".equals(text.getText().trim())) {
				cdSearchJPanel.getCurrSelectedTab().setPageDown();
			}
		}
	}

	private JLayeredPane getLayeredPane() {
		if (this.layeredPane != null) {
			return this.layeredPane;
		} else if (screen.dialog != null) {
			layeredPane = screen.dialog.getLayeredPane();
		} else if (screen.frame != null) {
			layeredPane = screen.frame.getLayeredPane();
		} else {
			return null;
		}
		return layeredPane;
	}

	public void setCodeSearchVisible(boolean setVisible) {
		cdSearchJPanel.setVisible(setVisible);
	}

	private void initSizeAndLocation() {
		int windowHeight;
		if (screen.dialog != null) {
			windowHeight = screen.dialog.getContentPane().getHeight();
		} else if (screen.frame != null) {
			windowHeight = screen.frame.getContentPane().getHeight();
		} else {
			return;
		}
		cdSearchJPanel.getCurrSelectedTab().renderer.tableRatio = autoResizeRatio;
		if (getLayeredPane() != null) {
			int xy[] = getXYOnFrame(invoker);
			int x = xy[0];
			int y = xy[1];
			int showWindowHeight = (int) (this.height);
			int showWindowWidth = (int) (this.width);
			if (windowHeight - y - invoker.getHeight() >= showWindowHeight) {
				cdSearchJPanel.setBounds(x, y + invoker.getHeight(), showWindowWidth, showWindowHeight);
			} else {
				cdSearchJPanel.setBounds(x, y - showWindowHeight, showWindowWidth, showWindowHeight);
			}
		}
	}

	private int[] getXYOnFrame(Component component) {
		if (component == null) {
			throw new NullPointerException();
		}
		int y = component.getY();
		int x = component.getX();
		Component parent = component.getParent();
		while (parent != null && !(parent instanceof JRootPane)) {
			x = x + parent.getX();
			y = y + parent.getY();
			parent = parent.getParent();
		}
		return new int[] { x, y };
	}

	public void setText() {
		this.cdSearchJPanel.setText();
	}

	public void setColor() {
		this.cdSearchJPanel.setColor();
	}

	public void setFont() {
		this.cdSearchJPanel.setFont();
	}

	public void destory() {
		this.cdSearchJPanel.destory();
		toolKitMouseEvent.destory();
		PropertyChangeListener[] listeners = propertyChangeSupport.getPropertyChangeListeners();
		for (PropertyChangeListener listener : listeners) {
			propertyChangeSupport.removePropertyChangeListener(listener);
		}
		propertyChangeSupport = null;
	}

	public void setCanShowPinYinSearch(boolean isCanShowPinYinSearch) {
		this.isCanShowPinYinSearch = isCanShowPinYinSearch;
	}

	public boolean isCanShowPinYinSearch() {
		if (this.comboBox != null) {
			return !this.comboBox.isPopupVisible() && isCanShowPinYinSearch;
		}
		return isCanShowPinYinSearch;
	}

	public CodeSearchListTablePanel getCurrSelectedTab() {
		return this.cdSearchJPanel.getCurrSelectedTab();
	}

	public void setPageSize(int pageSize) {
		this.cdSearchJPanel.setPageSize(pageSize);
	}

	public boolean isPinYinSearchVisible() {
		return this.cdSearchJPanel.isVisible();
	}

	public void setClearTextField(boolean isClearTextField) {
		this.isClearTextField = isClearTextField;
	}

}
