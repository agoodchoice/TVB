package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellRenderer;

import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.translog.Util;

import info.clearthought.layout.TableLayout;

public class TVComBoBoxTablePanel extends JPanel {
	private static final long serialVersionUID = 1L;
	protected IQTable table;
	protected IQScrollPane scrollPane;
	protected List<String> dataList;

	private IndexTableModel model;
	private IndexTableCellRenderer renderer;

	private TVComboboxPopupMenu comboboxPopupMenu;
	private Color COMBO_BOX_ROW_SELECTED_COLOR = new Color(163,184,204);
	private Font pulldownFont = null;
	private int tableKeepLastRowID = 0;
	private int tabKeepLastTabID = 1;

	double[][] size = { { TableLayout.FILL }, { TableLayout.FILL } };

	public TVComBoBoxTablePanel(TVComboboxPopupMenu comboboxPopupMenu) {
		this.comboboxPopupMenu = comboboxPopupMenu;
		createGUI();
		
		int language = ResManager.getLanguage();
        
         if(language == ResManager.ENG){
             pulldownFont = new Font("Arial", Font.PLAIN, (int)(21));
         }else if (language == ResManager.SC){
            pulldownFont = new Font("SimSun", Font.PLAIN, (int)(21));
         }else if (language == ResManager.TC){
            pulldownFont = new Font("PMingLiu", Font.PLAIN, (int)(21));
         }
	}

	private void createGUI() {
		scrollPane = new IQScrollPane();
		table = new IQTable();
		model = new IndexTableModel();
		renderer = new IndexTableCellRenderer();
		table.setModel(model);
		table.setDefaultRenderer(Object.class, renderer);
		table.setTableHeader(null);
		table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setShowHorizontalLines(false);
		table.setShowVerticalLines(false);
		table.setIntercellSpacing(new Dimension(0, 0));
		table.setShowGrid(false);

		table.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {

				String fullName = dataList.get(table.getSelectedRow());
				if (fullName != null) {
					comboboxPopupMenu.changeCodeFromCombobox(fullName);
					comboboxPopupMenu.setVisible(false);
				}

				tableKeepLastRowID = table.getSelectedRow();
			}
		});

		table.addMouseMotionListener(new MouseMotionAdapter() {
		    public void mouseMoved(MouseEvent e) {
		        Object source = e.getSource();
                JTable tbl = (JTable) source;
                int row = tbl.rowAtPoint( e.getPoint() );
                int column = tbl.columnAtPoint( e.getPoint() );
                tbl.changeSelection(row, column, false, false);
		    }
		    
		});

		this.setLayout(new TableLayout(size));
		this.add(scrollPane, "0, 0");
		scrollPane.getViewport().add(table);
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		//table.setBaseRowHeight(22);
        table.setBaseRowHeight(28);
		dataList = new ArrayList<String>();
	}


	public void changeTab(int index) {
		dataList.clear();
		switch (index) {
		case 1:
			dataList.addAll(Util.getChartFutureAndIndexFullNameList());
//			Vector<String> Util_add_data1 =  Util.getChartFutureAndIndexFullNameList();
//			System.err.println("--Util_add_data1=" + Util_add_data1);
			break;
		case 2:
			//dataList.addAll(Util.getChartFutureAndIndexFullNameList());
			dataList.addAll(Util.getFullNameList("Chart3_Forex_TVB"));
			
//			Vector<String> Util_add_data2 =  Util.getFullNameList("Chart3_Forex_TVB");
//			System.err.println("--Util_add_data2=" + Util_add_data2);
			break;
		case 3://"Chart3_Forex_TVB"
			dataList.addAll(Util.getFullNameList("Chart3_GI_TVB"));
			break;
		case 4://
			dataList.addAll(Util.getFullNameList("Chart3_TR_TVB"));
//			dataList.add("index11");
//			dataList.add("index22");
//			dataList.add("index33");
			break;

		default:
			break;
		}
		int language = ResManager.getLanguage();
        
        if(language == ResManager.ENG){
            pulldownFont = new Font("Arial", Font.PLAIN, (int)(21));
        }else if (language == ResManager.SC){
           pulldownFont = new Font("SimSun", Font.PLAIN, (int)(21));
        }else if (language == ResManager.TC){
           pulldownFont = new Font("PMingLiu", Font.PLAIN, (int)(21));
        }
        model.fireTableDataChanged();
        
		//hide old, add new keep last viewed item to selection back by Stephen
		//table.setRowSelectionInterval(0, 0);
		if (tabKeepLastTabID == index)
		    table.changeSelection(tableKeepLastRowID, tableKeepLastRowID, false, false);
		else 
		    table.setRowSelectionInterval(0, 0);
		
		tabKeepLastTabID = index;
	}

	public void setTableInfocus(boolean focus) {
		table.requestFocusInWindow();
	}

	public IQTable getTable() {
		return table;
	}

	public IQScrollPane getScrollPane() {
		return scrollPane;
	}

	public List<String> getDataList() {
		return dataList;
	}

	public void clearData() {
		dataList.clear();
	}

	class IndexTableModel extends AbstractTableModel {
		private static final long serialVersionUID = 1L;

		public IndexTableModel() {

		}

		public int getRowCount() {
			// TODO Auto-generated method stub
			return dataList.size();
		}

		public int getColumnCount() {
			// TODO Auto-generated method stub
			return 1;
		}

		public Object getValueAt(int rowIndex, int columnIndex) {
			// TODO Auto-generated method stub
			return dataList.get(rowIndex);
		}
	}

	class IndexTableCellRenderer implements TableCellRenderer {
		private JLabel label;

		public IndexTableCellRenderer() {
			label = new JLabel();
			label.setOpaque(true);
		}

		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
				int row, int column) {
			// TODO Auto-generated method stub

			if (table.isRowSelected(row)) {
				//label.setBackground(Color.YELLOW);
			    label.setBackground(COMBO_BOX_ROW_SELECTED_COLOR); //tv2 selected row 's highlight color
			} else {
				label.setBackground(Color.WHITE);
			}
			label.setText(value.toString());
			label.setForeground(Color.black);
			
			//kiki tell here:
            label.setFont(pulldownFont);
             
			return label;
		}
	}
}
