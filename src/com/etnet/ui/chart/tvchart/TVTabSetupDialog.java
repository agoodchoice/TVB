package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQComboBox;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;
import com.etnet.ui.util.KeyIgnorDocumentEx;

public class TVTabSetupDialog extends JDialog {
	private static final long serialVersionUID = 1L;
	private IQButton okButton;
	private IQButton cancelButton;
	private IQComboBox typeComboBox;
	private IQLabel typeLabel;
	private TableLayout tablLayout;
	private AbstractUpdateScreen_TV chartScreen;

	private IQLabel flagNameLbl;
	private JRadioButton autoRadioButton;
	private JRadioButton inputNameRadioButton;
	private ButtonGroup buttonGroup;
	private JTextField inputNameTextField;
	protected boolean isAddNewTabSuccess;
	double autoResizeRatio = IQController.monitorRatio;

	enum TabType {
		SINGLE_CHART(), DUAL_CHART(), PORTFOLOIE();

		private String name;
		private long maxId = 0;
		private int count;

		public void setName(String name) {
			this.name = name;
		}

		public void setCurrId(long id) {
			count++;
			if (id > maxId) {
				this.maxId = id;
			}
		}

		public int getCount() {
			return this.count;
		}

		public long getUniqueId() {
			return this.maxId + 1;
		}

		@Override
		public String toString() {
			return this.name == null ? super.name() : this.name;
		}

		public static TabType getEnumByName(String enumName) {
			if (SINGLE_CHART.name().equals(enumName.trim())) {
				return SINGLE_CHART;
			} else if (DUAL_CHART.name().equals(enumName.trim())) {
				return DUAL_CHART;
			} else if (PORTFOLOIE.name().equals(enumName.trim())) {
				return PORTFOLOIE;
			}
			return null;
		}
	}

	public TVTabSetupDialog(JFrame frame, AbstractUpdateScreen_TV chartScreen) {
		super(frame);
		this.chartScreen = chartScreen;
		this.setModal(true);
		createGUI();
		this.setText();
		this.setFont();
	}

	private TVDynamicTabController dynamicTabControl;
	private boolean isModify = false;

	public TVTabSetupDialog(JFrame frame, AbstractUpdateScreen_TV chartScreen,
			TVDynamicTabController dynamicTabControl) {
		super(frame);
		this.chartScreen = chartScreen;
		this.dynamicTabControl = dynamicTabControl;
		isModify = true;
		this.setModal(true);
		createGUI();
		this.setText();
		this.setFont();
	}

	private void createGUI() {
		JPanel typePanel = this.createTypePanel();
		JPanel flagPanel = this.createFlagPanel();

		JPanel contentPanel = new JPanel();
		tablLayout = new TableLayout(new double[][] {
				{ 0.05, TableLayout.FILL, 0.05 },
				{ 0.06, 0.16, 0.06, 0.42, 0.06, 0.16, 0.06 } });
		contentPanel.setLayout(tablLayout);
		contentPanel.add(typePanel, "1,1");
		contentPanel.add(flagPanel, "1,3");
		contentPanel.add(createButtonPanel(), "1,5");

		this.setResizable(false);
		this.getContentPane().add(contentPanel);
		this.setSize((int)(310*autoResizeRatio), (int)(200*autoResizeRatio));
		this.setTitle(SystemProperty.getResource("TvbAddDlg.Tab.Setup"));
		this.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				closeDialog();
			}
		});
	}

	private JPanel createFlagPanel() {
		flagNameLbl = new IQLabel();
		inputNameTextField = new JTextField();
		inputNameTextField
				.setBorder(BorderFactory.createLineBorder(Color.gray));
		inputNameTextField.setDocument(new KeyIgnorDocumentEx(ResManager
				.getIgnorKeys(IQClient.TVB_CHART_ID)));
		flagNameLbl.setHorizontalAlignment(IQLabel.LEFT);
		autoRadioButton = new JRadioButton("", true);
		autoRadioButton.setFont(new Font("", Font.PLAIN, (int)(12*autoResizeRatio)));
		inputNameRadioButton = new JRadioButton();
		buttonGroup = new ButtonGroup();
		buttonGroup.add(autoRadioButton);
		buttonGroup.add(inputNameRadioButton);

		inputNameTextField.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseReleased(MouseEvent e) {
				autoRadioButton.setSelected(false);
				inputNameRadioButton.setSelected(true);
			}
		});

		JPanel panel = new JPanel();
		panel.setOpaque(false);
		panel.setLayout(new TableLayout(new double[][] { { 0.26, 23, 0.59 },
				{ TableLayout.FILL, 0.05, 0.4, 0.05 } }));
		panel.add(flagNameLbl, "0,0");
		panel.add(autoRadioButton, "1,0,2,0");

		panel.add(inputNameRadioButton, "1,1,1,3");
		panel.add(inputNameTextField, "2,2");
		return panel;
	}

	private JPanel createTypePanel() {
		typeLabel = new IQLabel();
		typeLabel.setHorizontalAlignment(IQLabel.LEFT);
		typeComboBox = new IQComboBox(TabType.values());
		typeComboBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				TabType tabType = (TabType) typeComboBox.getSelectedItem();
				if (tabType == TabType.SINGLE_CHART) {
					autoRadioButton.setEnabled(true);
					inputNameTextField.setText(SystemProperty
							.getResource("TvbAddDlg.Chart"));
				} else if (tabType == TabType.DUAL_CHART) {
					autoRadioButton.setEnabled(true);
					inputNameTextField.setText(SystemProperty
							.getResource("TvbAddDlg.Dual.Chart"));
				} else {
					inputNameRadioButton.setSelected(true);
					inputNameTextField.setEnabled(true);
					autoRadioButton.setEnabled(false);
					inputNameTextField.setText(SystemProperty
							.getResource("TvbAddDlg.Portfolio"));
				}
			}
		});
		JPanel panel = new JPanel();
		panel.setOpaque(false);
		panel.setLayout(new TableLayout(new double[][] {
				{ 0.25, TableLayout.FILL }, { TableLayout.FILL } }));
		panel.add(typeLabel, "0,0");
		panel.add(typeComboBox, "1,0");
		return panel;
	}

	private JPanel createButtonPanel() {
		okButton = new IQButton();
		okButton.setFocusPainted(false);
		okButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				isAddNewTabSuccess = fireAddAction();
				if (isAddNewTabSuccess) {
					closeDialog();
				}
			}
		});
		cancelButton = new IQButton();
		cancelButton.setFocusPainted(false);
		cancelButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				closeDialog();
			}
		});
		JPanel panel = new JPanel();
		panel.setOpaque(false);
		panel.setLayout(new TableLayout(new double[][] {
				{ 0.15, 0.29, 0.2, 0.29, TableLayout.FILL },
				{ TableLayout.FILL } }));
		panel.add(okButton, "1,0");
		panel.add(cancelButton, "3,0");
		return panel;
	}

	private void closeDialog() {
		typeComboBox.setSelectedIndex(0);
		if (this.isVisible()) {
			this.setVisible(false);
		}
	}

	private int modifyIndex = 0;

	private Map<String, Object> modifyTabMap;

	public void initModifyStatusAndValue(int modifyIndex) {
		try {
			List<Map<String, Object>> tabsList = dynamicTabControl
					.getTabsList();
			modifyTabMap = tabsList.get(modifyIndex);
			String enumName = (String) modifyTabMap
					.get(TVDynamicTabController.tabTypeKey);
			TabType tabType = TabType.getEnumByName(enumName);
			if (tabType != null) {
				switch (tabType) {
				case SINGLE_CHART:
					typeComboBox.setSelectedIndex(0);
					break;
				case DUAL_CHART:
					typeComboBox.setSelectedIndex(1);
					break;
				case PORTFOLOIE:
					typeComboBox.setSelectedIndex(2);
					break;
				}
			}
			typeComboBox.setEnabled(false);

			Object codAsName = modifyTabMap
					.get(TVDynamicTabController.userCodeAsTabName);
			if (codAsName != null
					&& (Boolean) modifyTabMap
							.get(TVDynamicTabController.userCodeAsTabName)) {
				autoRadioButton.setSelected(true);
				inputNameRadioButton.setSelected(false);
				String oldName = (String) modifyTabMap.get("oldName");
				if (oldName != null && !oldName.equals("")) {
					inputNameTextField.setText(oldName);
				}
			} else {
				autoRadioButton.setSelected(false);
				inputNameRadioButton.setSelected(true);
				// inputJtf.setEnabled(true);
				String initName = modifyTabMap.get("tcName") == null ? ""
						: modifyTabMap.get("tcName").toString();
				inputNameTextField.setText(initName);
			}

			this.modifyIndex = modifyIndex;
		} catch (Exception e) {
			System.err.println("initModifyStatusAndValue : " + e);
		}

	}

	private String formatTabName(String newCode) {
		if ("".equals(newCode)) {
			return "";
		}
		if (IndexFutureUtil.containDisplayCodeOrRealCode(newCode)) {
			return IndexFutureUtil.realCode2DisplayCode(newCode);
		}
		return Util.formatCodeWidthTypePostfix(newCode);
		// return Util.formatCode(newCode);
	}

	protected boolean fireAddAction() {
		if (isModify) {
			TabType tabType = (TabType) this.typeComboBox.getSelectedItem();
			String tabName = "";
			if (autoRadioButton.isSelected()) {
				String showName = tabType.name;
				if (tabType == TabType.SINGLE_CHART) {
					Object object = modifyTabMap
							.get(TVSingleChartPanel.defaultCodeKey);
					String codeStr = object == null ? "" : object.toString();
					String displayName = formatTabName(codeStr);
					if (displayName != null && !"".equals(displayName)) {
						showName = displayName;
					}
				} else if (tabType == TabType.DUAL_CHART) {
					Object leftObj = modifyTabMap
							.get(TVDualChartPanel.leftDefaultCodeKey);
					String leftCodeStr = leftObj == null ? "" : leftObj
							.toString();
					Object rightObj = modifyTabMap
							.get(TVDualChartPanel.rightDefaultCodeKey);
					String rightCodeStr = rightObj == null ? "" : rightObj
							.toString();
					String leftDisplayName = formatTabName(leftCodeStr);
					String rightDisplayName = formatTabName(rightCodeStr);
					boolean isHaveLeft = false;
					if (leftDisplayName != null && !"".equals(leftDisplayName)) {
						showName = leftDisplayName + ",";
						isHaveLeft = true;
					}
					if (rightDisplayName != null
							&& !"".equals(rightDisplayName)) {
						if (isHaveLeft) {
							showName = showName + rightDisplayName;
						} else {
							showName = "," + rightDisplayName;
						}
					}
				} else {
					return false;
				}

				chartScreen.modifyTabName(modifyTabMap, showName, modifyIndex,
						true);
				return true;
			} else {
				tabName = inputNameTextField.getText().trim();
				if (isNameTooLong()
						&& this.checkText(tabName, SystemProperty
								.getResource("TvbAddDlg.Name.Empty"))) {
					chartScreen.modifyTabName(modifyTabMap, tabName,
							modifyIndex, false);
					return true;
				}
			}
			return false;
		}

		TabType tabType = (TabType) this.typeComboBox.getSelectedItem();
		String tabName = "";
		if (autoRadioButton.isSelected()) {
			chartScreen.addDynamicNameTab(tabType, tabType.name);
			return true;
		} else {
			tabName = inputNameTextField.getText().trim();
			if (isNameTooLong()
					&& this.checkText(tabName, SystemProperty
							.getResource("TvbAddDlg.Name.Empty"))) {
				chartScreen.addFixNameTab(tabType, tabName, tabName, tabName,
						"");
				return true;
			}

		}
		return false;
	}

	private boolean isNameTooLong() {
		String tabName = inputNameTextField.getText().trim();
		int stringLength = 0;
		for (int i = 0; i < tabName.length(); i++) {
			char c = tabName.charAt(i);
			if (c > 0X0100) {
				stringLength += 2;
			} else {
				stringLength++;
			}
		}
		if (stringLength > 20) {
			Util.showMessageDialog(this, SystemProperty
					.getResource("TvbAddDlg.ChartName.Tip"));
			return false;
		}
		return true;
	}

	private boolean checkText(String text, String errTips) {
		if ("".equals(text)) {
			Util.showMessageDialog(this, errTips);
			return false;
		}
		return true;
	}

	public boolean isAddNewTabSuccess() {
		return isAddNewTabSuccess;
	}

	public void show(Point locationOnScreen, int height, int buttonStartX,
			int buttonEndX) {
		isAddNewTabSuccess = false;
		int x = locationOnScreen.x + buttonStartX - this.getWidth() / 2
				+ (buttonEndX - buttonStartX) / 2;
		x = x < 0 ? 0 : x;
		int y = locationOnScreen.y + height + 10;
		this.setLocation(x, y);
		this.setVisible(true);
	}

	public void setFont() {
		Font labelFont = new Font("", Font.PLAIN, (int)(12*autoResizeRatio));
		Font textFieldFont = new Font("", Font.PLAIN, (int)(12*autoResizeRatio));
		this.typeComboBox.setBaseFont(textFieldFont);
		typeLabel.setBaseFont(labelFont);
		flagNameLbl.setBaseFont(labelFont);
		inputNameTextField.setFont(textFieldFont);
		okButton.setBaseFont(labelFont);
		cancelButton.setBaseFont(labelFont);
	}

	public void setText() {
		flagNameLbl.setText(SystemProperty.getResource("TvbAddDlg.Tab.Name"));
		autoRadioButton
				.setText(SystemProperty.getResource("TvbAddDlg.Default"));
		inputNameRadioButton.setText("");
		inputNameTextField.setText(SystemProperty
				.getResource("TvbAddDlg.Chart"));
		okButton.setText(SystemProperty.getResource("TvbAddDlg.OK.Button"));
		this.cancelButton.setText(SystemProperty
				.getResource("TvbAddDlg.OK.Cancel"));
		this.typeLabel
				.setText(SystemProperty.getResource("TvbAddDlg.Tab.Type"));
		this.setTitle(SystemProperty.getResource("TvbAddDlg.Tab.Setup"));
	}

}
