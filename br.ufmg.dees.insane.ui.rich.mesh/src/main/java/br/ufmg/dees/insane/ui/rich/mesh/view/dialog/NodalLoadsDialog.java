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
package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.analysis.MeshAnalysisModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * This class represents a dialog to set nodal attributes.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 08/03/2008
 */
public class NodalLoadsDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private int						optionButton		= CANCEL_OPTION;
	private JButton					btnOk, btnCancel;
	private JButton					btnApply, btnClearLoads;
	private InternalInterfaceMesh	intFrame;
	private int						w;
	private Container				container;
	private NumberFormat			nf;
	private ResourceBundle			bundle;
	private MeshPrepModel			meshModel;
	private Vertex					firstVertex;
	private ArrayList<Vertex>		nodeList;
	private String					gAnalysisType;
	private JTable					tableNodalLoads;
	private ATableModel				nodalLoadsTabModel;
	private String[]				columnName;

	private JDialog					thisDlg;
	private ArrayList<Integer>      tableCellsEditable;
	

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterface
	 * @param nodelist The ArrayList of vertex
	 */
	public NodalLoadsDialog(InternalInterfaceMesh parent, ArrayList<Vertex> nodelist) {
		this.intFrame = parent;
		this.nodeList = nodelist;
		this.firstVertex = nodelist.get(0);
		this.meshModel = intFrame.getController().getMeshModel();
		this.gAnalysisType = meshModel.getGlobalAnalysisModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		thisDlg = this;
		this.w = 635;
		init();
		this.setDimensionComponent(this, new Dimension(w, 280));
		this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		this.setTitle(bundle.getString("dlgNodalLoads_msg0") + "  /  " + bundle.getString("dlgAnalysis_msg0") + ":  " + gAnalysisType);
		
		MeshAnalysisModel mam = new MeshAnalysisModel(bundle);
		mam.makeAnalysis(meshModel.getGlobalAnalysisModel());
		this.tableCellsEditable = mam.getTableCellsEditable();
		
		container = getContentPane();
		container.add(BorderLayout.NORTH, getMainPanel());
		container.add(BorderLayout.SOUTH, getPanelButtons());
	}

// ****************************************************************************

	/**
	 * @return mainPanel
	 */
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
		mainPanel.setBorder(BorderFactory.createEtchedBorder());
		this.setDimensionComponent(mainPanel, new Dimension(w, 210));

		mainPanel.add(getNodalLoadsPanel());
		updateFields();

		return mainPanel;
	}

// ****************************************************************************

	/** Return the combination panel. 
	 * @return nodalLoadsPanel
	 */
	private JPanel getNodalLoadsPanel() {
		Dimension dimLoadsPanel = new Dimension(w, 200);
		Dimension dimScrollPanel = new Dimension(w - 20, 190);
		Dimension dimTable = new Dimension(w - 45, 190);

		JPanel nodalLoadsPanel = new JPanel();
		nodalLoadsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 10));
		this.setDimensionComponent(nodalLoadsPanel, dimLoadsPanel);

		int nl = meshModel.getLoadingList().size();
		Object[][] cells = new Object[nl][8];
		columnName = new String[8];
		columnName[0] = "N";
		columnName[1] = bundle.getString("dlgNodalLoads_msg1");
		columnName[2] = "Fx";
		columnName[3] = "Fy";
		columnName[4] = "Fz";
		columnName[5] = "Mx";
		columnName[6] = "My";
		columnName[7] = "Mz";

		nodalLoadsTabModel = new ATableModel(cells, columnName);

		tableNodalLoads = new JTable(nodalLoadsTabModel);
		tableNodalLoads.setVisible(true);
		tableNodalLoads.setRowHeight(25);
		tableNodalLoads.setRowSelectionAllowed(true);
		tableNodalLoads.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		TableColumnModel columnModel = tableNodalLoads.getColumnModel();
		for (int i = 2; i <= 7; i++) {
			JTextField txtf = new JTextField("");
			txtf.setBackground(new Color(255, 255, 204));
			columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(txtf));
		}

		tableNodalLoads.getColumnModel().getColumn(0).setPreferredWidth(30);
		tableNodalLoads.getColumnModel().getColumn(1).setPreferredWidth(200);
		for (int i = 2; i <= 7; i++) {
			tableNodalLoads.getColumnModel().getColumn(i).setPreferredWidth(60);
		}

		this.setDimensionComponent(tableNodalLoads, dimTable);

		JScrollPane scrollPanel = new JScrollPane(tableNodalLoads);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setAutoscrolls(true);
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		nodalLoadsPanel.add(scrollPanel);

		return nodalLoadsPanel;
	}

// ****************************************************************************

	
	/**
	 * Returns the panel of buttons.
	 * @return panelButtons
	 */
	private JPanel getPanelButtons() {
		Dimension dimButtons = new Dimension(100, 25);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 3));

		btnApply = new JButton(bundle.getString("btnApply"));
		this.setDimensionComponent(btnApply, dimButtons);
		btnApply.addActionListener(this);
		getRootPane().setDefaultButton(btnApply);

		btnClearLoads = new JButton(bundle.getString("btnClearLoads..."));
		this.setDimensionComponent(btnClearLoads, dimButtons);
		btnClearLoads.addActionListener(this);

		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
		if (loadingList.isEmpty()) {
			btnApply.setEnabled(false);
			btnClearLoads.setEnabled(false);
		} else {
			btnApply.setEnabled(true);
			btnClearLoads.setEnabled(true);
		}

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);
		
		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);

		panelButtons.add(btnClearLoads);
		panelButtons.add(btnApply);
		panelButtons.add(this.includeSpace());
		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		return panelButtons;
	}

// ****************************************************************************

    /** 
     * Sets the dimensions for the components.
     * @param comp the component that will be dimensioned.
     * @param dim the value of dimension.
     */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

// ****************************************************************************

    /** 
     * Returns the option_button.
     * @return option_Button
     */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

    /** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnApply) {
			this.applyLoads();
		} else if (e.getSource() == btnClearLoads) {
			clearLoads();
		} else if (e.getSource() == btnOk) {
			this.applyLoads();
			this.optionButton = OK_OPTION;
			this.setVisible(false);
			this.dispose(); 			
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
			this.dispose();
		}
	}

// ****************************************************************************

	/** Removes the loads of each loading. */
	private void clearLoads() {
		TableColumnModel columnModel = tableNodalLoads.getColumnModel();
		for (int i = 2; i <= 7; i++) {
			columnModel.getColumn(i).getCellEditor().stopCellEditing();
		}

		int value;
		value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgNodalLoads_msg3"), bundle.getString("dlgNodalLoads_msg0"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (value == JOptionPane.YES_OPTION) {
			ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();

			int nl = loadingList.size();
			for (int i = 0; i < nl; i++) {
				for (int j = 2; j < 8; j++) {
					tableNodalLoads.setValueAt(0.0, i, j);
				}
			}
		}
	}

// ****************************************************************************

	/** Applies the loads to each loading. */
	private void applyLoads() {
		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
		
		if (!loadingList.isEmpty()) {
			TableColumnModel columnModel = tableNodalLoads.getColumnModel();
			for (int i = 2; i <= 7; i++) {
				columnModel.getColumn(i).getCellEditor().stopCellEditing();
			}
			int nl = loadingList.size();
			for (int i = 0; i < nl; i++) {
				MeshLoading currentLoading = loadingList.get(i);

				DoublePointValues dpv = new DoublePointValues();

    	    	for (int j = 0; j < this.tableCellsEditable.size(); j++) {
    	    		int col = tableCellsEditable.get(j) - 2;
					Double value = ((Double) tableNodalLoads.getModel().getValueAt(i, col));
					dpv.addPointValue(value);
				}

				for (int k = 0; k < nodeList.size(); k++) {
					Vertex no = nodeList.get(k);
					currentLoading.setNodalValues(no, dpv);
				}
			}
			meshModel.setIsModified(true);
			intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
    		intFrame.setFemModel(null);
    		intFrame.updateMenuAndToolBarModel();
			intFrame.getController().composeOnlyLoads();
			intFrame.getView().getDrawingArea().repaint();
		}
	}
	
// ****************************************************************************

    /** 
     * Return a JLabel called space and put it between the buttons.
     * @return space
     */
	private JLabel includeSpace() {
		JLabel space = new JLabel();
		this.setDimensionComponent(space, new Dimension(10, 10));
		return space;
	}	

// ****************************************************************************

	/** Updates the fields of this dialog. */
	private void updateFields() {
		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();

		if (!loadingList.isEmpty()) {
			int nl = loadingList.size();

			for (int i = 0; i < nl; i++) {
				MeshLoading currentLoading = loadingList.get(i);
				
	        	for (int j = 2; j <= 7; j++) {
	        		tableNodalLoads.setValueAt(0.0, i, j);
	        	}
				
				tableNodalLoads.setValueAt(i + 1, i, 0);
				tableNodalLoads.setValueAt(loadingList.get(i).getLabel(), i, 1);
				
				DoublePointValues dpv = (DoublePointValues) currentLoading.getNodalValues(firstVertex);
				if (dpv != null) {
	        		int col;
	        		for (int k = 0; k < this.tableCellsEditable.size(); k++) {
	        			col = tableCellsEditable.get(k) - 2;
	        			tableNodalLoads.setValueAt(dpv.getDoublePointValue().get(k), i, col); 
	        		}
				}
			}
			tableNodalLoads.repaint();
		}
	}

// ****************************************************************************

	/** This class represents a table model. */
	private class ATableModel extends AbstractTableModel {
		private static final long	serialVersionUID	= 1L;
		private String[]			columnNames;
		private Object[][]			cell;

     	/** 
     	 * The default constructor.
     	 * @param cell the cells
     	 * @param columnNames the columnNames
     	 */
		public ATableModel(Object[][] cell, String[] columnNames) {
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

		/** {@inheritDoc} */
		public String getColumnName(int col) {
			return columnNames[col];
		}

		/** {@inheritDoc} */
		public boolean isCellEditable(int r, int c) {
			if (tableCellsEditable.contains(c + 2)) {
				return true;
			}
			return false;
		}
//			if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) { // Viga
//				// Only Fy, Mz
//				return c == 3 || c == 7;
//			} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) { // Pórtico Plano
//				// Only Fx, Fy, Mz
//				return c == 2 || c == 3 || c == 7;
//			} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) { // Treliça Plana
//				// Only Fx, Fy
//				return c == 2 || c == 3;
//			} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) { // Grelha
//				// Only Fy, Mx, Mz
//				return c == 3 || c == 5 || c == 7;
//			} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) { // Pórtico Espacial
//				// Only Fx, Fy, Fz, Mx, My, Mz
//				return c == 2 || c == 3 || c == 4 || c == 5 || c == 6 || c == 7;
//			} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6"))) { // Treliça Espacial
//				// Only Fx, Fy, Fz
//				return c == 2 || c == 3 || c == 4;
//			} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) { // Estado Plano de Tensão
//			   // Only Fx, Fy
//				return c == 2 || c == 3;
//			} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) { // Estado Plano de Deformação
//				   // Only Fx, Fy
//				return c == 2 || c == 3;				
//			}
//			return false;
//		}

		/** {@inheritDoc} */
		public void setValueAt(Object value, int row, int col) {
			if ((col > 1) && (value instanceof String)) {
				try {
					cell[row][col] = (Double.parseDouble((String) value));
				} catch (Exception ex) {
					Toolkit.getDefaultToolkit().beep();
					String msg = bundle.getString("dlgMaterial_msg11");
					JOptionPane.showMessageDialog(thisDlg, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				}
			} else {
				cell[row][col] = value;
			}
			fireTableCellUpdated(row, col);
		}
	}

// ****************************************************************************
}
