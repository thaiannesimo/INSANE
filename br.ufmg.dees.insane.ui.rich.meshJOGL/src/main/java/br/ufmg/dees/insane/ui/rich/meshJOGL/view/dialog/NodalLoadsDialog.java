/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;

/**
 * A class to set the loads of the selected node(s).
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque & Cordeiro, Debora
 * @since 17 August 2009
 */
public class NodalLoadsDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
	public static final int CANCEL_OPTION = 1;
	private JButton btnClose;
	private JButton btnAdd, btnRemove, btnModify, btnApply;

	private JPanel propertiesPanel;
	private JList listPanel;
	private JTable tableLoad;
	
	private InternalInterface intFrame;
	private InsaneInterface frame;
	private Combinable combinable;
	
	private int w;
	private Container container;
	private NumberFormat nf;
	private ResourceBundle bundle;
	private ArrayList<String> loadsList;
	private int loadsIndex;
	private String[] loadsNames;
	private ArrayList<Vertex> vertexList;
	private String[] columnName;
	private Object[][] tabLines;
	private HalfEdgeDataStructure dataStructure;
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceCrossSection
	 * @param vertexList the list of vertices to set the loads
	 */
	public NodalLoadsDialog(InternalInterface parent, ArrayList<Vertex> vertexList) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.combinable = intFrame.getCombinable();
		this.vertexList = vertexList;
		this.loadsList = combinable.getLoadsOfNode(vertexList.get(0).getId());
		this.dataStructure = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure();
		
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 500;
		init();
		this.setTitle(bundle.getString("dlgMaterial_msg0"));
		this.setDimensionComponent(this, new Dimension(w, 405));
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

	/** Initializes the components of the dialog. */
	public void init() {
		
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);		
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		container = getContentPane();
		container.add(BorderLayout.NORTH, getLoadsPanel());
		container.add(BorderLayout.SOUTH, getButtonsPanel());
	}

	/** 
	 * @return loadsPanel
	 */
	private JPanel getLoadsPanel() {
		JPanel loadsPanel = new JPanel();
		this.setDimensionComponent(loadsPanel, new Dimension(w, 270));
		loadsPanel.setLayout(new BoxLayout(loadsPanel, BoxLayout.X_AXIS));
		loadsPanel.add(getLoadsListPanel());
		loadsPanel.add(getPropertiesPanel());

		return loadsPanel;
	}

	/**
	 * @return loadsPanel
	 */
	private JPanel getLoadsListPanel() {
		Dimension dimLoadsPanel = new Dimension(200, 270);
		Dimension dimPanelList = new Dimension(200, 270);
		Dimension dimScrollPanel = new Dimension(180, 245);

		JPanel panel = new JPanel();
		panel.setBorder(BorderFactory.createTitledBorder("Loads"));
		panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(panel, dimPanelList);

		listPanel = new JList(updateLoadsNames());
		listPanel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listPanel.setSelectedIndex(0);
		listPanel.setVisibleRowCount(10);
		listPanel.setFixedCellHeight(20);
		listPanel.setAutoscrolls(true);
		listPanel.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {

				if (listPanel.getSelectedValues().length != 0) {
					btnApply.setEnabled(false);
					if (listPanel.getSelectedIndex() == 0) {
						btnAdd.setEnabled(true);
						btnRemove.setEnabled(false);
						btnModify.setEnabled(false);
						updateLoadsPropertiesPanel("");
					} else {
						btnAdd.setEnabled(false);
						btnRemove.setEnabled(true);
						btnModify.setEnabled(true);
						loadsIndex = listPanel.getSelectedIndex();
						updateLoadsPropertiesPanel(loadsList.get(loadsIndex - 1));
					}
				} else {
					btnApply.setEnabled(false);
					btnAdd.setEnabled(true);
					btnRemove.setEnabled(false);
					btnModify.setEnabled(false);
					updateLoadsPropertiesPanel("");
				}
			}
		});

		JScrollPane scrollPanel = new JScrollPane(listPanel);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		listPanel.setForeground(Color.green);
		listPanel.setBackground(Color.black);
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panel.add(scrollPanel);

		JPanel loadsPanel = new JPanel();
		loadsPanel.setLayout(new BoxLayout(loadsPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(loadsPanel, dimLoadsPanel);
		loadsPanel.add(panel);

		return loadsPanel;
	}

	/**
	 * @return propertiesPanel
	 */
	private JPanel getPropertiesPanel() {
		Dimension dimPanelC2 = new Dimension(290, 270);
		Dimension dimScrollPanel = new Dimension(270, 240);
		Dimension dimTable = new Dimension(260, 220);

		propertiesPanel = new JPanel();
		propertiesPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg3")));
		propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(propertiesPanel, dimPanelC2);

		tabLines = new Object[11][2];
		columnName = new String[2];
		columnName[0] = "Load Direction";
		columnName[1] = "Value";

		TableModel tblModel = new LoadsTableModel(tabLines, columnName);

		tableLoad = new JTable(tblModel);
		tableLoad.setVisible(true);
		tableLoad.setRowHeight(20);
		tableLoad.setAutoCreateColumnsFromModel(true);
		tableLoad.setShowGrid(true);
		tableLoad.setColumnSelectionAllowed(true);
		tableLoad.setRowSelectionAllowed(true);
		tableLoad.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		this.setDimensionComponent(tableLoad, dimTable);

		JScrollPane scrollPanel = new JScrollPane(tableLoad);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		propertiesPanel.add(scrollPanel);

		ArrayList<String> list = loadsList;
		if (!list.isEmpty()) {
			String load = list.get(0);
			this.updateLoadsPropertiesPanel(load);
		}

		return propertiesPanel;
	}

	/**
	 * @return panelButtons
	 */
	private JPanel getButtonsPanel() {
		JPanel panelButtons = new JPanel();
		panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelButtons, new Dimension(w, 100));

		// ----------------------------------------------------------------------
		Dimension dimButtons = new Dimension(100, 25);

		btnAdd = new JButton(bundle.getString("btnAdd"));
		this.setDimensionComponent(btnAdd, dimButtons);
		btnAdd.addActionListener(this);

		btnRemove = new JButton(bundle.getString("btnRemove"));
		this.setDimensionComponent(btnRemove, dimButtons);
		btnRemove.addActionListener(this);

		btnModify = new JButton(bundle.getString("btnModify"));
		this.setDimensionComponent(btnModify, dimButtons);
		btnModify.addActionListener(this);

		JPanel panelButtons1 = new JPanel();
		panelButtons1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg4")));
		panelButtons1.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
		this.setDimensionComponent(panelButtons1, new Dimension(w, 60));

		btnApply = new JButton(bundle.getString("btnApply"));
		this.setDimensionComponent(btnApply, dimButtons);
		btnApply.addActionListener(this);
		getRootPane().setDefaultButton(btnApply);

		panelButtons1.add(btnAdd);
		panelButtons1.add(btnRemove);
		panelButtons1.add(btnModify);
		panelButtons1.add(btnApply);

		btnApply.setEnabled(false);
		btnAdd.setEnabled(true);
		btnRemove.setEnabled(false);
		btnModify.setEnabled(false);

		btnClose = new JButton(bundle.getString("btnClose"));
		this.setDimensionComponent(btnClose, dimButtons);
		btnClose.addActionListener(this);
		getRootPane().setDefaultButton(btnClose);
				
		JPanel panelButtons2 = new JPanel();
		this.setDimensionComponent(panelButtons2, new Dimension(w, 35));
		panelButtons2.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));

		panelButtons2.add(btnClose);
		panelButtons.add(panelButtons1);
		panelButtons.add(panelButtons2);

		return panelButtons;
	}

	/** Updates the loads names.
	 * @return loadsNames
	 */
	private String[] updateLoadsNames() {
		loadsList = combinable.getLoadsOfNode(vertexList.get(0).getId());

		loadsNames = new String[loadsList.size() + 1];
		loadsNames[0] = "< New Load >";
		
		for (int i = 1; i < loadsNames.length; i++) {
			loadsNames[i] = loadsList.get(i - 1);
		}
		
		return loadsNames;
	}

	/** 
	 * @param load The Load
	 */
	private void updateLoadsPropertiesPanel(String load) {
		if (load.equals("")) {
			tabLines = new Object[11][2];
			TableModel tblModel = new LoadsTableModel(tabLines, columnName);
			tableLoad.setModel(tblModel);
			tableLoad.setForeground(Color.black);
			tableLoad.setBackground(Color.white);
		} else {
			HashMap<String, Double> loadValues = combinable.getLoadsMap().get(vertexList.get(0).getId()).get(load);

			if (loadValues != null) {
				tabLines = new Object[combinable.getAnalysisModelDOFLabelsTransformed().length][2];
				for (int i = 0; i < tabLines.length; i++) {
					tabLines[i][1] = new Double(0.0);
				}
				
				TableModel tblModel = new LoadsTableModel(tabLines, columnName);
				tableLoad.setModel(tblModel);

				for (int i = 0; i < combinable.getAnalysisModelDOFLabelsTransformed().length; i++) {
					tableLoad.setValueAt(combinable.getAnalysisModelDOFLabelsTransformed()[i], i, 0);
					tableLoad.setValueAt(new Double(0.0), i, 1);
					try {
						tableLoad.setValueAt(combinable.getLoadsMap().get(vertexList.get(0).getId()).get(load).get(combinable.getAnalysisModelDOFLabelsTransformed()[i]), i, 1);
					} catch (NullPointerException e) {
						tableLoad.setValueAt(new Double(0.0), i, 1);
					}
				}

				tableLoad.setForeground(Color.green);
				tableLoad.setBackground(Color.black);
			}
			tableLoad.setEnabled(false);
			tableLoad.repaint();
		}
	}
	
	/**
	 * Adds a new load.
	 */
	private void addLoad() {
		loadsIndex = listPanel.getSelectedIndex();
		
		LoadNameDialog dlg = new LoadNameDialog(frame, this, this.loadsNames);
		
		if (dlg.getOptionButton() == 0) {
			String newName = dlg.getName();
			for (int i = 0; i < vertexList.size(); i++) {
				combinable.addLoadToNode(dataStructure, vertexList.get(i).getId(), newName);
			}
				
			listPanel.setListData(this.updateLoadsNames());
			listPanel.repaint();
			listPanel.setSelectedValue(newName, true);
			loadsIndex = listPanel.getSelectedIndex();

			tableLoad.setEnabled(true);
			tableLoad.setForeground(Color.black);
			tableLoad.setBackground(Color.white);

			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
		}
		
	}	

	/**
	 * Removes a load from the list.
	 */
	private void removeLoad() {
		loadsIndex = listPanel.getSelectedIndex();
		if (listPanel.getSelectedValues().length != 0) {
			String loadName = loadsList.get(loadsIndex - 1);

			int value;
			value = JOptionPane.showConfirmDialog(this, "Do you really want to remove the load '" + loadName, "'?", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (value == JOptionPane.YES_OPTION) {
				for (int i = 0; i < vertexList.size(); i++) {
					this.combinable.removeLoadOfNode(vertexList.get(i).getId(), loadName);
				}
					
				loadsList.remove(loadsIndex - 1);
				listPanel.setListData(this.updateLoadsNames());
				listPanel.repaint();
				listPanel.setSelectedIndex(0);
			}
		} else if (listPanel.getSelectedValues().length == 0) {
			tabLines = new Object[11][2];
			TableModel tblModel = new LoadsTableModel(tabLines, columnName);
			tableLoad.setModel(tblModel);
			tableLoad.repaint();
		}
	}	

	/** 
	 * Modifies the selected load.
	 */
	private void modifyLoad() {
		if (listPanel.getSelectedValues().length != 0) {
			loadsIndex = listPanel.getSelectedIndex();

			tableLoad.setEnabled(true);
			tableLoad.setForeground(Color.black);
			tableLoad.setBackground(Color.white);
			
			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
		}
	}

	/** 
	 * Sets the dimensions for the components. 
	 * @param comp The Component
	 * @param dim The Dimension
	 */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		loadsIndex = listPanel.getSelectedIndex();
		if (e.getSource() == btnApply) {
			String loadName = loadsList.get(this.loadsIndex - 1);
			
			for (int i = 0; i < vertexList.size(); i++) {
				try {
					String nodeId = vertexList.get(i).getId();
					for (int j = 0; j < this.combinable.getAnalysisModelDOFLabelsTransformed().length; j++) {
						String direction = this.combinable.getAnalysisModelDOFLabelsTransformed()[j];
						double value = Double.parseDouble(this.tableLoad.getValueAt(j, 1) + "");
						this.combinable.setLoadsMap(dataStructure, nodeId, loadName, direction, value);
						
						tableLoad.setEnabled(false);
						tableLoad.setForeground(Color.green);
						tableLoad.setBackground(Color.black);

						btnApply.setEnabled(false);
						btnAdd.setEnabled(false);
						btnRemove.setEnabled(true);
						btnModify.setEnabled(true);

						this.setVisible(true);
					}
				} catch (NumberFormatException nfe) {
					JOptionPane.showMessageDialog(this, "Some values weren't correctly entered.", "Ooops...!", JOptionPane.ERROR_MESSAGE);
					this.modifyLoad();
				}
			}
		} else if (e.getSource() == btnAdd) {
			this.addLoad();
		} else if (e.getSource() == btnRemove) {
			this.removeLoad();
		} else if (e.getSource() == btnModify) {
			this.modifyLoad();
		} else {
			this.setVisible(false);
			this.dispose();
		}
	}
		
	/**
	 * A class to represent the specific loads table model.
	 */
	private class LoadsTableModel extends AbstractTableModel {

		private static final long	serialVersionUID	= 1L;
		private String[]			columnNames;
		private Object[][]			cell;

		/**
		 * Default constructor.
		 * @param cell The Object[][]
		 * @param columnNames The String[]
		 */
		public LoadsTableModel(Object[][] cell, String[] columnNames) {
			this.cell = cell;
			this.columnNames = columnNames;
		}

		/**
		 * {@inheritDoc}
		 */
		public int getColumnCount() {
			return columnNames.length;
		}

		/**
		 * {@inheritDoc}
		 */
		public int getRowCount() {
			return cell.length;
		}

		/**
		 * {@inheritDoc}
		 */
		public Object getValueAt(int row, int col) {
			return cell[row][col];
		}

		/**
		 * {@inheritDoc}
		 */
		public String getColumnName(int col) {
			return columnNames[col];
		}

		/**
		 * {@inheritDoc}
		 */
		public boolean isCellEditable(int row, int col) {
			if (col > 0) {
				return true;
			} else {
				return false;
			}
		}

		/**
		 * {@inheritDoc}
		 */
		public void setValueAt(Object value, int row, int col) {
			if ((col == 1) && (value instanceof String)) {
				try {
					cell[row][col] = (Double.parseDouble((String) value));
				} catch (Exception ex) {
					Toolkit.getDefaultToolkit().beep();
					String msg = bundle.getString("dlgMaterial_msg11");
					JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				}
			} else {
				cell[row][col] = value;
			}
			fireTableCellUpdated(row, col);
		}

	}

}
