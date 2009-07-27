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
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCase;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/**
 * A dialog to read a combination name. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 16/10/2007
 * @version 17/10/2007
 */
public class AddCombinationDialog extends JDialog implements ActionListener {

// -----------------------------------------------------------------------------
// Fields
// -----------------------------------------------------------------------------

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private JButton				btnOk, btnCancel;
	private JButton				btnAddLoadCase, btnRemoveLoadCase;
	private int					optionButton		= CANCEL_OPTION;
	private JTextField			txtfName;
	private Container			container;
	private ResourceBundle		bundle;
	private ArrayList<String>	listNames;
	private int					w;
	private DTableModel			combTabModel;
	private JTable				tableComb;
	private MeshPrepModel		meshModel;
	private MeshLoadCombination	currentComb;
	private JComboBox			loadCombo;

// -----------------------------------------------------------------------------
// Constructor
// -----------------------------------------------------------------------------

	/**
	 * Default constructor.
	 * @param frame The InsaneInterface
	 * @param meshModel The MeshPrepModel
	 * @param listNames The ArrayList of String
	 * @param current The MeshLoadCombination
	 */
	public AddCombinationDialog(InsaneInterface frame, MeshPrepModel meshModel, ArrayList<String> listNames, MeshLoadCombination current) {
		this.meshModel = meshModel;
		this.listNames = listNames;
		this.currentComb = current;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.w = 400;
		this.setTitle(bundle.getString("dlgLoading_msg15"));
		this.setDimensionComponent(this, new Dimension(w, 290));
		init();
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		this.setModal(true);
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		container = getContentPane();
		container.add(BorderLayout.NORTH, getMainPanel());
		container.add(BorderLayout.SOUTH, getButtonsPanel());
	}

// ****************************************************************************

	/** 
	 * Return the main panel.
	 * @return mainPanel
	 */
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		this.setDimensionComponent(mainPanel, new Dimension(w, 220));
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

		mainPanel.add(getCombNamePanel());
		mainPanel.add(getCombinationPanel());

		updateFields();

		return mainPanel;
	}

// ****************************************************************************

	/** 
	 * Initializes the components of the dialog. 
	 * @return combNamePanel
	 */
	public JPanel getCombNamePanel() {
		Dimension dimPanel = new Dimension(w, 60);
		Dimension dimTxtFields = new Dimension(w - 20, 25);

		JPanel combNamePanel = new JPanel();
		combNamePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		combNamePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg16")));
		this.setDimensionComponent(combNamePanel, dimPanel);

		txtfName = new JTextField(bundle.getString("dlgLoading_msg17") + (listNames.size() + 1));
		this.setDimensionComponent(txtfName, dimTxtFields);

		combNamePanel.add(txtfName);

		return combNamePanel;
	}

// ****************************************************************************

	/** 
	 * Return the combination panel. 
	 * @return combinationPanel
	 */
	private JPanel getCombinationPanel() {
		Dimension dimCombPanel1 = new Dimension(w, 160);

		Dimension dimCombPanel1a = new Dimension(260, 130);
		Dimension dimCombScrollPanel = new Dimension(260, 130);
		Dimension dimTable = new Dimension(260, 130);

		Dimension dimCombPanel1b = new Dimension(100, 130);
		Dimension dimCombButtons = new Dimension(100, 25);

		JPanel combinationPanel = new JPanel();
		combinationPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
		combinationPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg20")));
		this.setDimensionComponent(combinationPanel, dimCombPanel1);

		// ----------------------------------------------------------------------

		JPanel combPanel1a = new JPanel();
		combPanel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(combPanel1a, dimCombPanel1a);

		String[] columnName = { "Num", bundle.getString("dlgLoading_msg21") };
		Object[][] cells = new Object[0][2];

		combTabModel = new DTableModel(0, 2);
		combTabModel.setDataVector(cells, columnName);

		tableComb = new JTable(combTabModel);
		tableComb.setVisible(true);
		tableComb.setRowHeight(20);
		tableComb.setRowSelectionAllowed(true);
		tableComb.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		tableComb.getColumnModel().getColumn(0).setPreferredWidth(60);
		tableComb.getColumnModel().getColumn(1).setPreferredWidth(200);
		this.setDimensionComponent(tableComb, dimTable);

		loadCombo = new JComboBox();

		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
		for (int i = 0; i < loadingList.size(); i++) {
			loadCombo.addItem(loadingList.get(i).getLabel());
		}
		loadCombo.setSelectedIndex(0);

		TableColumnModel columnModel = tableComb.getColumnModel();
		columnModel.getColumn(1).setCellEditor(new DefaultCellEditor(loadCombo));

		// ----------------------------------------------------------------------

		JScrollPane scrollPanel = new JScrollPane(tableComb);

		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		this.setDimensionComponent(scrollPanel, dimCombScrollPanel);

		combPanel1a.add(scrollPanel);

		// ----------------------------------------------------------------------

		JPanel combPanel1b = new JPanel();
		combPanel1b.setLayout(new BoxLayout(combPanel1b, BoxLayout.Y_AXIS));
		this.setDimensionComponent(combPanel1b, dimCombPanel1b);

		btnAddLoadCase = new JButton(bundle.getString("btnAdd"));
		this.setDimensionComponent(btnAddLoadCase, dimCombButtons);
		btnAddLoadCase.addActionListener(this);

		btnRemoveLoadCase = new JButton(bundle.getString("btnRemove"));
		this.setDimensionComponent(btnRemoveLoadCase, dimCombButtons);
		btnRemoveLoadCase.addActionListener(this);

		JLabel space = new JLabel();
		this.setDimensionComponent(space, new Dimension(10, 10));

		combPanel1b.add(btnAddLoadCase);
		combPanel1b.add(this.includeSpace());
		combPanel1b.add(btnRemoveLoadCase);

		// ----------------------------------------------------------------------

		combinationPanel.add(combPanel1a);
		combinationPanel.add(combPanel1b);

		return combinationPanel;
	}

// ****************************************************************************

	/**
	 * @return panelButtons
	 */
	private JPanel getButtonsPanel() {
		Dimension dimButtons = new Dimension(85, 25);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));

		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);
		getRootPane().setDefaultButton(btnCancel);

		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		return panelButtons;
	}

// ****************************************************************************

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

// ****************************************************************************

	/** 
	 * @return txtfName
	 */
	public String getLoadCombName() {
		return this.txtfName.getText();
	}

// ****************************************************************************

	/** 
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			TableColumnModel columnModel = tableComb.getColumnModel();
			columnModel.getColumn(1).getCellEditor().stopCellEditing();
			this.makeCombination();
			this.setVisible(false);
			this.optionButton = OK_OPTION;
		} else if (e.getSource() == btnAddLoadCase) {
			this.addLoadCase();
		} else if (e.getSource() == btnRemoveLoadCase) {
			this.removeLoadCase();
		} else {
			this.setVisible(false);
			this.optionButton = CANCEL_OPTION;
		}
	}

// ****************************************************************************

	/** 
	 * Makes a load combination and add it to FemModel.
	 */
	private void makeCombination() {
		ScalarFunction function = new ConstantFunction();
		function.setLabel(bundle.getString("dlgLoading_msg25"));
		function.setAmplitude(1.0);

		if (this.currentComb == null) {
			MeshLoadCombination newLoadComb = new MeshLoadCombination();
			newLoadComb.setLabel(txtfName.getText());

			for (int i = 0; i < tableComb.getRowCount(); i++) {
				MeshLoadCase loadCase = new MeshLoadCase();
				loadCase.setLabel((String) combTabModel.getValueAt(i, 1));
				loadCase.setIsIncremental(false);
				loadCase.setScalarFunction(function);
				newLoadComb.add(loadCase);
			}
			meshModel.getLoadCombinationsList().add(newLoadComb);
		} else {
			currentComb.setLabel(txtfName.getText());
			currentComb.getLoadCasesList().clear();

			for (int i = 0; i < tableComb.getRowCount(); i++) {
				MeshLoadCase loadCase = new MeshLoadCase();
				loadCase.setLabel((String) combTabModel.getValueAt(i, 1));
				loadCase.setIsIncremental(false);
				loadCase.setScalarFunction(function);
				currentComb.add(loadCase);
			}
		}
	}

// ****************************************************************************

	/** 
	 * Adds a new line at load cases table. 
	 */
	private void addLoadCase() {
		int nL = tableComb.getRowCount() + 1;
		Object[] newLine = new Object[2];
		newLine[0] = nL;
		newLine[1] = bundle.getString("dlgLoading_msg2");
		this.combTabModel.addRow(newLine);
		this.setDimensionComponent(tableComb, new Dimension(260, nL * 20));
	}

// ****************************************************************************

	/** 
	 * Removes the selected line at load cases table .
	 */
	private void removeLoadCase() {
		TableColumnModel columnModel = tableComb.getColumnModel();
		columnModel.getColumn(1).getCellEditor().stopCellEditing();

		int sel = tableComb.getSelectedRow();

		if (sel >= 0) {
			combTabModel.removeRow(sel);

			for (int i = 0; i < tableComb.getRowCount(); i++) {
				combTabModel.setValueAt(i + 1, i, 0);
			}
		}
	}

// ****************************************************************************

	/** 
	 * Updates the fields of this dialog. 
	 */
	private void updateFields() {
		if (this.currentComb != null) {
			this.txtfName.setText(currentComb.getLabel());

			int nlc = currentComb.getNumberOfLoadCases();

			for (int i = 0; i < nlc; i++) {
				Object[] newLine = new Object[2];
				newLine[0] = i + 1;
				newLine[1] = currentComb.getLoadCasesList().get(i).getLabel();
				this.combTabModel.addRow(newLine);
			}
			this.setDimensionComponent(tableComb, new Dimension(260, nlc * 20));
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

	/** 
	 * This class represents a table model. 
	 */
	private class DTableModel extends DefaultTableModel {

		private static final long	serialVersionUID	= 1L;

		/**
		 * 
		 * Default constructor.
		 * @param nRows The nRows
		 * @param nColumns The nColumns
		 */
		public DTableModel(int nRows, int nColumns) {
			super.setRowCount(nRows);
			super.setColumnCount(nColumns);
		}

		/**
		 * {@inheritDoc}
		 */
		public boolean isCellEditable(int row, int col) {
			if (col < 1) {
				return false;
			}
			return true;
		}
	}

// ****************************************************************************
} // end

