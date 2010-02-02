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
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.command.CreateMaterialCommand;

/**
 * This class allows the user to create new materials.
 * @author Pitangueira, Roque & Cordeiro, Debora
 * @since 01/10/2007
 * @version 08/07/2009
 */
public class ModelCrossSectionListDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
	public static final int CANCEL_OPTION = 1;
	private JButton btnClose;
	private JButton btnAdd, btnRemove, btnModify, btnApply, btnAddMat;

	private JPanel propertiesPanel, panel1;

	private JList listPanel;
	private JTable tableMat;
	
	private InternalInterface intFrame;
	private InsaneInterface frame;
	private Combinable combinable;
	
	private int w;
	private Container container;
	private NumberFormat nf;
	private ResourceBundle bundle;
	private ResourceBundle bundle2;
	private ArrayList<String> degenerationsList;
	private int matIndex;
	private String[] columnName;
	private Object[][] tabLines;
	private String[] degenerationNames;
	private JComboBox cmbMatMedia, cmbDegMedia;
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceCrossSection
	 */
	public ModelCrossSectionListDialog(InternalInterface parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.combinable = intFrame.getCombinable();
		this.degenerationsList = combinable.getDegenerationsKeys();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichMeshJOGL", intFrame.getOwner().getLocale());
		this.w = 500;
		columnName = new String[2];
		columnName[0] = bundle.getString("dlgMaterial_msg5");
		columnName[1] = bundle.getString("dlgMaterial_msg6");
		init();
		this.setTitle(bundle2.getString("dlgMCSLTitle"));
		this.setDimensionComponent(this, new Dimension(w, 405));
		this.setLocationRelativeTo(frame);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		
	}

	/** Initializes the components of the dialog. */
	public void init() {
		
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);		
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		// ......................................................................

		container = getContentPane();
		container.add(BorderLayout.NORTH, getMaterialPanel());
		container.add(BorderLayout.SOUTH, getButtonsPanel());
	}



	/** 
	 * Return the tab Restraints.
	 * @return sectionPanel
	 */
	private JPanel getMaterialPanel() {
		JPanel sectionPanel = new JPanel();
		this.setDimensionComponent(sectionPanel, new Dimension(w, 270));
		sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.X_AXIS));
		sectionPanel.add(getMaterialListPanel());
		sectionPanel.add(getPropertiesPanel());

		return sectionPanel;
	}



	/**
	 * @return materialPanel
	 */
	private JPanel getMaterialListPanel() {
		Dimension dimMaterialPanel = new Dimension(200, 270);
		Dimension dimPanelCombo = new Dimension(200, 60);
		Dimension dimComboBox = new Dimension(180, 25);
		Dimension dimPanelList = new Dimension(200, 210);
		Dimension dimScrollPanel = new Dimension(180, 175);

		// ---------------------------------------------------------------------

		JPanel panel = new JPanel();
		panel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg1")));
		panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(panel, dimPanelCombo);

		// ComboBox
		ArrayList<String> idDegenerationList = combinable.getValidDegenerationTypes();
		
		cmbDegMedia = new JComboBox();
		for (int i = 0; i < idDegenerationList.size(); i++) {
			cmbDegMedia.addItem(idDegenerationList.get(i));
		}
		cmbDegMedia.setPreferredSize(dimComboBox);
		if (idDegenerationList.size() != 0) {
			cmbDegMedia.setSelectedIndex(0);
		}
		
		
		panel.add(cmbDegMedia);

		// ----------------------------------------------------------------------

		JPanel panel2 = new JPanel();
		panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg2")));
		panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		this.setDimensionComponent(panel2, dimPanelList);

		listPanel = new JList(updatesDegenerationNames());
		listPanel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listPanel.setSelectedIndex(0);
		listPanel.setVisibleRowCount(10);
		listPanel.setFixedCellHeight(20);
		listPanel.setAutoscrolls(true);
		listPanel.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {

				if (listPanel.getSelectedValues().length != 0) {
					btnApply.setEnabled(false);
					btnAdd.setEnabled(true);
					btnRemove.setEnabled(true);
					btnModify.setEnabled(true);

					matIndex = listPanel.getSelectedIndex();

					ArrayList<String> cssList = degenerationsList;
					String css = cssList.get(matIndex);
					updateCSSPropertiesPanel(css);
				}
			}
		});

		JScrollPane scrollPanel = new JScrollPane(listPanel);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		listPanel.setForeground(new Color(0, 255, 0));
		listPanel.setBackground(new Color(0, 0, 0));
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panel2.add(scrollPanel);

		// ----------------------------------------------------------------------

		JPanel materialPanel = new JPanel();
		materialPanel.setLayout(new BoxLayout(materialPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(materialPanel, dimMaterialPanel);

		materialPanel.add(panel);
		materialPanel.add(panel2);

		return materialPanel;
	}

	/**
	 * @return propertiesPanel
	 */
	private JPanel getPropertiesPanel() {
		Dimension dimPanelC2 = new Dimension(290, 270);
		Dimension dimScrollPanel = new Dimension(270, 180);
		Dimension dimTable = new Dimension(260, 300);

		propertiesPanel = new JPanel();
		propertiesPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg3")));
		propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(propertiesPanel, dimPanelC2);
	
		tabLines = new Object[11][2];

		TableModel tblModel = new MaterialTableModel(tabLines, columnName);

		tableMat = new JTable(tblModel);
		tableMat.setVisible(true);
		tableMat.setRowHeight(20);
		tableMat.setAutoCreateColumnsFromModel(true);
		tableMat.setShowGrid(true);
		tableMat.setColumnSelectionAllowed(true);
		tableMat.setRowSelectionAllowed(true);
		tableMat.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		this.setDimensionComponent(tableMat, dimTable);

		JScrollPane scrollPanel = new JScrollPane(tableMat);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		propertiesPanel.add(scrollPanel);

		ArrayList<String> cssList = degenerationsList;
		if (!cssList.isEmpty()) {
			String mat = cssList.get(0);
			this.updateCSSPropertiesPanel(mat);
		}
		
		Dimension dimPanelCombo = new Dimension(270, 60);
		Dimension dimComboBox = new Dimension(160, 25);
		panel1 = new JPanel();
		panel1.setBorder(BorderFactory.createTitledBorder("Material"));
		panel1.setLayout(new BoxLayout(panel1, BoxLayout.X_AXIS));
			
		this.setDimensionComponent(panel1, dimPanelCombo);

		// ComboBox
		ArrayList<String> idMaterialList = combinable.getMaterialsKeys();
		
		cmbMatMedia = new JComboBox();
		for (int i = 0; i < idMaterialList.size(); i++) {
			cmbMatMedia.addItem(idMaterialList.get(i));
		}
		this.setDimensionComponent(cmbMatMedia, dimComboBox);
		
		panel1.add(cmbMatMedia);
			
		
		//btn add new material
		Dimension dimButtons = new Dimension(100, 25);
			
		btnAddMat = new JButton("New Mat");
		this.setDimensionComponent(btnAddMat, dimButtons);
		btnAddMat.addActionListener(this);		
		panel1.add(btnAddMat);
		
		propertiesPanel.add(panel1);
		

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
		btnRemove.setEnabled(true);
		btnModify.setEnabled(true);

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

	/** Updates the material names.
	 * @return degenerationNames
	 */
	private String[] updatesDegenerationNames() {
		degenerationsList = combinable.getDegenerationsKeys();

		int nCSS = degenerationsList.size();
		degenerationNames = new String[nCSS];

		for (int i = 0; i < nCSS; i++) {
			degenerationNames[i] = degenerationsList.get(i);
		}

		return degenerationNames;
		
	}

	/** 
	 * Updates the names CrossSections. 
	 * @param css the degeneration name
	 */
	private void updateCSSPropertiesPanel(String css) {
		HashMap<String, Object> matValues = combinable.getDegenerationValues(css);
			
		if (matValues != null) {
			ArrayList<String> keys = new ArrayList<String>();

			Iterator<String> itr = matValues.keySet().iterator();
			while (itr.hasNext()) {
				String st = itr.next();
				keys.add(st);
			}
			
			Collections.sort(keys);

			tabLines = new Object[keys.size()][2];

			TableModel tblModel = new MaterialTableModel(tabLines, columnName);
			tableMat.setModel(tblModel);

			for (int i = 0; i < keys.size(); i++) {
				tableMat.setValueAt(keys.get(i), i, 0);
				tableMat.setValueAt(matValues.get(keys.get(i)), i, 1);
			}

			tableMat.setEnabled(false);
			tableMat.setForeground(new Color(0, 255, 0));
			tableMat.setBackground(new Color(0, 0, 0));
			TableColumn column0 = tableMat.getColumnModel().getColumn(0);
			TableColumn column1 = tableMat.getColumnModel().getColumn(1);

			column0.setPreferredWidth(85);
			column1.setPreferredWidth(85);
			
			tableMat.repaint();
		} 
	}
	
	/**
	 * Adds a new material.
	 */
	@SuppressWarnings("unchecked")
	private void addDegeneration() {
		String currentCSSMedia = (String) (cmbDegMedia.getSelectedItem());
		CrossSectionNameDialog dlg = new CrossSectionNameDialog(frame, this, degenerationsList);

		if (dlg.getOptionButton() == 0) {
			
			String newName = dlg.getName();
			if (currentCSSMedia.equals("CrossSection")) {
								
				InternalInterfaceCrossSection newIntFrame = new InternalInterfaceCrossSection();
				newIntFrame.setCombinable(combinable);
				intFrame.getOwner().addInternalFrame(newIntFrame);
				((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().setName(newName);
				dispose();
							
			} else {
				combinable.addDegeneration(newName, currentCSSMedia, combinable.getValidDegenerationMap(currentCSSMedia));
			}
					
			listPanel.setListData(this.updatesDegenerationNames());
			listPanel.repaint();
			listPanel.setSelectedValue(newName, true);
			matIndex = listPanel.getSelectedIndex();

			tableMat.setEnabled(true);
			tableMat.setForeground(new Color(0, 0, 0));
			tableMat.setBackground(Color.WHITE);
			
//			for (int i = 0; i < ((HashMap<String, Double>) combinable.getValidDegenerationMap(currentCSSMedia)).size(); i++) {
//				tableMat.setValueAt("1.0", i, 1);
//			}

			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
			
			cmbMatMedia.setEnabled(true);
			btnAddMat.setEnabled(true);

		}

	}	

	/**
	 * Removes a material from the list, as long as it's not used.
	 */
	private void removeDegeneration() {
		LinkedList<Edge>  edgesList = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure().getEdgesList();
		if (listPanel.getSelectedValues().length != 0) {
			String matName = degenerationsList.get(matIndex);

			int value;
			value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgMaterial_msg7") + matName, bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (value == JOptionPane.YES_OPTION) {
				int total = 0;
		
				if (!edgesList.isEmpty()) {
					
						for (int j = 0; j < edgesList.size(); j++) {
							if (edgesList.get(j).getValues().containsKey("DEGENERATION")) {
								if (edgesList.get(j).getValues().get("DEGENERATION").equals(degenerationsList.get(matIndex))) {
									total++;
									j = edgesList.size();
								}
							}
						}
					
					if (total != 0) {
						String msg = bundle.getString("dlgMaterial_msg14");
						frame.getStatusBar().addText(msg);
						JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
					} else {
						degenerationsList.remove(matIndex);
						listPanel.setListData(this.updatesDegenerationNames());
						listPanel.repaint();
						listPanel.setSelectedIndex(0);
					}
				} else {
					degenerationsList.remove(matIndex);
					listPanel.setListData(this.updatesDegenerationNames());
					listPanel.repaint();
					listPanel.setSelectedIndex(0);
				}
			
			}
		}
		if (listPanel.getSelectedValues().length == 0) {
			tabLines = new Object[11][2];
			TableModel tblModel = new MaterialTableModel(tabLines, columnName);
			tableMat.setModel(tblModel);
			tableMat.repaint();
		}
	}	

	/** 
	 * Modifies a cross section from a FEM Model.
	 */
	private void modifyMaterial() {
		if (listPanel.getSelectedValues().length != 0) {
			matIndex = listPanel.getSelectedIndex();

			tableMat.setEnabled(true);
			tableMat.setForeground(new Color(0, 0, 0));
			tableMat.setBackground(Color.WHITE);
			btnApply.setEnabled(true);
			btnAdd.setEnabled(false);
			btnRemove.setEnabled(false);
			btnModify.setEnabled(false);
			cmbMatMedia.setEnabled(true);
			btnAddMat.setEnabled(true);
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

		if (e.getSource() == btnApply) {
			String mat = degenerationsList.get(this.matIndex);

			ArrayList<String> keys = new ArrayList<String>();
			Iterator<String> itr = combinable.getDegenerationValues(mat).keySet().iterator();
			while (itr.hasNext()) {
				keys.add(itr.next());
			}
			Collections.sort(keys);

			int cont = combinable.getDegenerationValues(mat).keySet().size();
					
			for (int i = 0; i < cont; i++) {
				Object value = ((Object) tableMat.getModel().getValueAt(i, 1));
				combinable.getDegenerationValues(mat).put(keys.get(i), value);
			}
			
			String matLabel = (String) (cmbMatMedia.getSelectedItem());
			combinable.getDegenerationValues(mat).put("MATERIAL", matLabel);
			combinable.setMaterialAtDegeneration(mat, "PrescribedDegeneration", (String) (cmbMatMedia.getSelectedItem()));
			
			this.updateCSSPropertiesPanel(mat);
		
			tableMat.setEnabled(false);
			tableMat.setForeground(new Color(0, 255, 0));
			tableMat.setBackground(new Color(0, 0, 0));

			btnApply.setEnabled(false);
			btnAdd.setEnabled(true);
			btnRemove.setEnabled(true);
			btnModify.setEnabled(true);
			cmbMatMedia.setEnabled(false);
			btnAddMat.setEnabled(false);

			this.setVisible(true);
		} else if (e.getSource() == btnAdd) {
			this.addDegeneration();
		} else if (e.getSource() == btnRemove) {
			this.removeDegeneration();
		} else if (e.getSource() == btnModify) {
			this.modifyMaterial();
		} else if (e.getSource() == btnAddMat) {
			CreateMaterialCommand mat = new CreateMaterialCommand(intFrame);
			mat.execute();
		
			// ComboBox			
			ArrayList<String> idMaterialList = combinable.getMaterialsKeys();
			cmbMatMedia.removeAllItems();
			
			for (int i = 0; i < idMaterialList.size(); i++) {
				cmbMatMedia.addItem(idMaterialList.get(i));
			}
			
			panel1.repaint();
			cmbMatMedia.repaint();
			
		} else {
			this.setVisible(false);
			this.dispose();
		}
	}
		
	

			
	/**
	 * @author Reginaldo
	 *
	 */
	private class MaterialTableModel extends AbstractTableModel {

		private static final long	serialVersionUID	= 1L;
		private String[]			columnNames;
		private Object[][]			cell;

		/**
		 * 
		 * Default constructor.
		 * @param cell The Object[][]
		 * @param columnNames The String[]
		 */
		public MaterialTableModel(Object[][] cell, String[] columnNames) {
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
					//cell[row][col] = (Double.parseDouble((String) value));
					cell[row][col] = value;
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
