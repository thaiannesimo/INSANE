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
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshLayersSection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.ShowImageDialog;

/**
 * This class represents a dialog to set a cross section in a FEM Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 24/09/2007
 */
public class SectionLayersDialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private int					optionButton		= CANCEL_OPTION;
	private JButton				btnOk, btnCancel;
	private JButton				btnAdd, btnRemove, btnExample;
	private JTextField			txtfName;
	private int					w;
	private Container			container;
	private NumberFormat		nf;
	private ResourceBundle		bundle;
	private MeshPrepModel		meshModel;
	private ArrayList<String>	listNames;
	private MeshLayersSection	currentSection, newSection;
	private JComboBox			cmbMaterial;
	private DTableModel			tabModel;
	private JTable				table;
	private String[]			columnName;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param frame The InsaneInterface
	 * @param meshModel The MeshPrepModel
	 * @param currentSection The MeshSection
	 */
	public SectionLayersDialog(InsaneInterface frame, MeshPrepModel meshModel, MeshSection currentSection) {
		this.currentSection = (MeshLayersSection) currentSection;
		this.meshModel = meshModel;
		this.listNames = meshModel.getSectionsLabels();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.w = 495;
		init();
		this.setTitle(bundle.getString("dlgCrossSec_msg14"));
		this.setDimensionComponent(this, new Dimension(w, 295));
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		this.initMaterialList();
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
		this.setDimensionComponent(mainPanel, new Dimension(w, 225));
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

		mainPanel.add(getNamePanel());
		mainPanel.add(getSectionPanel());
		this.updateFields();

		return mainPanel;
	}

// ****************************************************************************

	/**
	 * @return namePanel
	 */
	public JPanel getNamePanel() {
		Dimension dimPanel = new Dimension(w, 55);
		Dimension dimTxtf = new Dimension(w - 20, 25);

		JPanel namePanel = new JPanel();
		namePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		namePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg4")));
		this.setDimensionComponent(namePanel, dimPanel);

		txtfName = new JTextField();
		this.setDimensionComponent(txtfName, dimTxtf);

		namePanel.add(txtfName);

		return namePanel;
	}

// ****************************************************************************

	/**
	 * @return sectionPanel
	 */
	private JPanel getSectionPanel() {
		Dimension dimPanel = new Dimension(w, 170);

		Dimension dimPanelTable = new Dimension(355, 140);
		Dimension dimScrollPanel = new Dimension(355, 140);
		Dimension dimTable = new Dimension(330, 140);

		Dimension dimPanelButtons = new Dimension(100, 140);
		Dimension dimButtons = new Dimension(100, 25);

		JPanel sectionPanel = new JPanel();
		sectionPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
		sectionPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSecLayers_msg2")));
		this.setDimensionComponent(sectionPanel, dimPanel);

		// ----------------------------------------------------------------------

		JPanel panelTable = new JPanel();
		panelTable.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(panelTable, dimPanelTable);

		columnName = new String[4];
		columnName[0] = bundle.getString("dlgSecLayers_msg1");
		columnName[1] = "b";
		columnName[2] = "h";
		columnName[3] = "Material";
		Object[][] cells = new Object[0][4];

		tabModel = new DTableModel(0, 4);
		tabModel.setDataVector(cells, columnName);

		table = new JTable(tabModel);
		table.setVisible(true);
		table.setRowHeight(25);
		table.setRowSelectionAllowed(true);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		this.setDimensionComponent(table, dimTable);

		this.setTableFeatures();

		JScrollPane scrollPanel = new JScrollPane(table);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelTable.add(scrollPanel);

		// ----------------------------------------------------------------------

		JPanel panelButtons = new JPanel();
		panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelButtons, dimPanelButtons);

		btnAdd = new JButton(bundle.getString("btnAdd"));
		this.setDimensionComponent(btnAdd, dimButtons);
		btnAdd.addActionListener(this);

		btnRemove = new JButton(bundle.getString("btnRemove"));
		this.setDimensionComponent(btnRemove, dimButtons);
		btnRemove.addActionListener(this);

		btnExample = new JButton(bundle.getString("btnExample"));
		this.setDimensionComponent(btnExample, dimButtons);
		btnExample.addActionListener(this);

		panelButtons.add(btnAdd);
		panelButtons.add(this.includeSpace());
		panelButtons.add(btnRemove);
		panelButtons.add(this.includeSpace());
		panelButtons.add(btnExample);

		// ----------------------------------------------------------------------

		sectionPanel.add(panelTable);
		sectionPanel.add(panelButtons);

		return sectionPanel;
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
	 * @return cmbMaterial
	 */
	private JComboBox initMaterialList() {
		cmbMaterial = new JComboBox();

		if (meshModel.getMaterialsList().size() != 0) {
			for (int i = 0; i < meshModel.getMaterialsList().size(); i++) {
				cmbMaterial.addItem(meshModel.getMaterialsList().get(i).getLabel());
			}
		} else {
			cmbMaterial.addItem(bundle.getString("dlgMaterial_msg12"));
		}

		cmbMaterial.setPreferredSize(new Dimension(255, 25));
		cmbMaterial.setSelectedIndex(0);

		return cmbMaterial;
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
	 *  Applies the changes.
	 */
	private void applyChanges() {
		this.closeTableEditors();
		try {
			String currentLabel = newSection.getLabel();
			String newLabel = txtfName.getText();

			if (!currentLabel.equals(newLabel)) {
				LinkedList<Face> faceList = this.meshModel.getDataStructure().getFacesList();

				ListIterator<Face> itr = faceList.listIterator();
				while (itr.hasNext()) {
					Face face = itr.next();
					String sectionId = (String) face.getValue("CROSSSECTION");
					if (sectionId.equalsIgnoreCase(currentLabel)) {
						face.setValue("CROSSSECTION", newLabel);
					}
				}
			}
			newSection.setLabel(newLabel);

			for (int i = 0; i < table.getRowCount(); i++) {
				double b = Double.parseDouble((String) table.getModel().getValueAt(i, 1));
				double h = Double.parseDouble((String) table.getModel().getValueAt(i, 2));
				MeshMaterial mat = meshModel.getMaterial(((String) table.getModel().getValueAt(i, 3)));

				newSection.getBLayers().set(i, b);
				newSection.getHLayers().set(i, h);
				newSection.getLayerMaterial().set(i, mat);
			}

			double hTotal = 0;
			for (int i = 0; i < newSection.getHLayers().size(); i++) {
				hTotal += newSection.getHLayers().get(i);
			}

			newSection.setHeight(hTotal);

			this.setVisible(false);
			this.optionButton = OK_OPTION;
		} catch (Exception ex) {
			Toolkit.getDefaultToolkit().beep();
			String msg = bundle.getString("dlgAlertMsg2");
			JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			this.setVisible(true);
		}
	}

// ****************************************************************************

	/** 
	 * Adds a new line at load cases table. 
	 */
	private void addLayer() {
		double b = 1.0;
		double h = 0.10;
		MeshMaterial mat = meshModel.getMaterialsList().get(0);

		newSection.getBLayers().add(b);
		newSection.getHLayers().add(h);
		newSection.getLayerMaterial().add(mat);
		int nL = table.getRowCount() + 1;

		Object[] newLine = new Object[4];
		newLine[0] = nL;
		newLine[1] = "" + b;
		newLine[2] = "" + h;
		newLine[3] = mat.getLabel();
		this.tabModel.addRow(newLine);
		this.setDimensionComponent(table, new Dimension(330, nL * 25));
	}

// ****************************************************************************

	/** 
	 * Removes the selected line at load cases table.
	 */
	private void removeLayer() {
		this.closeTableEditors();

		int sel = table.getSelectedRow();

		if (sel >= 0) {
			tabModel.removeRow(sel);
			newSection.getBLayers().remove(sel);
			newSection.getHLayers().remove(sel);
			newSection.getLayerMaterial().remove(sel);

			for (int i = 0; i < table.getRowCount(); i++) {
				tabModel.setValueAt(i + 1, i, 0);
			}
		}
	}

// ****************************************************************************

	/** Updates all fields of this dialog. */
	private void updateFields() {
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(1);

		if (this.currentSection == null) {
			String label = bundle.getString("dlgCrossSec_msg5") + " " + (listNames.size() + 1);
			newSection = new MeshLayersSection();
			newSection.setLabel(label);
			newSection.setType(bundle.getString("dlgCrossSec_msg14")); // Layers
			meshModel.getSectionsList().add(newSection);
			txtfName.setText(label);
		} else {
			newSection = currentSection;
			txtfName.setText(currentSection.getLabel());

			int nL = currentSection.getHLayers().size();
			Object[][] cells = new Object[nL][4];
			for (int i = 0; i < nL; i++) {
				cells[i][0] = i + 1;
				cells[i][1] = "" + currentSection.getBLayers().get(i);
				cells[i][2] = "" + currentSection.getHLayers().get(i);
				cells[i][3] = "" + currentSection.getLayerMaterial().get(i).getLabel();
			}
			tabModel = new DTableModel(nL, 4);
			tabModel.setDataVector(cells, columnName);
			table.setModel(tabModel);
			this.setDimensionComponent(table, new Dimension(330, nL * 25));
			this.setTableFeatures();
			table.repaint();
		}
	}

// ****************************************************************************

	/** Closes the table's editor. */
	private void closeTableEditors() {
		TableColumnModel columnModel = table.getColumnModel();
		columnModel.getColumn(1).getCellEditor().stopCellEditing();
		columnModel.getColumn(2).getCellEditor().stopCellEditing();
		columnModel.getColumn(3).getCellEditor().stopCellEditing();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			this.applyChanges();
		
		} else if (e.getSource() == btnAdd) {
			this.addLayer();
		
		} else if (e.getSource() == btnRemove) {
			this.removeLayer();
		
		} else if (e.getSource() == btnExample) {
			String titulo = bundle.getString("dlgSecLayers_msg2");
			String fig = "SecLayers.gif";
			new ShowImageDialog(this, titulo, fig);
		} else {
			this.setVisible(false);
			this.optionButton = CANCEL_OPTION;
			this.dispose();
		}
	}

// ****************************************************************************

	/**
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

	/**
	 * @return txtfName
	 */
	public String getSectionName() {
		return this.txtfName.getText();
	}

// ****************************************************************************

	/** Sets the columns size and columns editor for the table. */
	private void setTableFeatures() {
		table.getColumnModel().getColumn(0).setPreferredWidth(30);
		table.getColumnModel().getColumn(1).setPreferredWidth(40);
		table.getColumnModel().getColumn(2).setPreferredWidth(40);
		table.getColumnModel().getColumn(3).setPreferredWidth(220);

		TableColumnModel columnModel = table.getColumnModel();

		JTextField txtf = new JTextField("");
		txtf.setBackground(new Color(255, 255, 204));
		columnModel.getColumn(1).setCellEditor(new DefaultCellEditor(txtf));
		columnModel.getColumn(2).setCellEditor(new DefaultCellEditor(txtf));
		columnModel.getColumn(3).setCellEditor(new DefaultCellEditor(this.cmbMaterial));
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

	/** This class represents a table model. */
	private class DTableModel extends DefaultTableModel {

		private static final long	serialVersionUID	= 1L;

		/**
		 * Default constructor.
		 * @param nRows The number of rows
		 * @param nColumns The number of columns
		 */
		public DTableModel(int nRows, int nColumns) {
			super.setRowCount(nRows);
			super.setColumnCount(nColumns);
		}

		/**
		 * {@inheritDoc}
		 */
		public boolean isCellEditable(int row, int col) {
			if (col == 0) {
				return false;
			}
			return true;
		}
	}

// ****************************************************************************
}
