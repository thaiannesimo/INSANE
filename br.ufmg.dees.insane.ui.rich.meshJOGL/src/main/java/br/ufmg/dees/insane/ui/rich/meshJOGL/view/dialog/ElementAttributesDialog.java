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
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;

/**
 * This class represents a dialog to set node attributes.
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since 5 August 2009
 */
public class ElementAttributesDialog extends JDialog implements ActionListener, ChangeListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private int						optionButton		= CANCEL_OPTION;
	private JButton					btnCancel;
	private JButton					btnOk;

	private JTable					tableSprings;
	private JTable					tablePre;
	private JTable					tableMass;
	private JTable					tableConstraints;
	private JTable					tableAngles;
	
	private JComboBox				comboMat;
	private JComboBox				comboCS;
	
	private InternalInterfaceAttributes	intFrame;
	private int						w;
	private Container				container;
	private JTabbedPane				tabbedPane;
	private ResourceBundle			bundle;
	private ArrayList<Edge>			edgeList;
	private Combinable				combinable;
	
	private static Dimension		dimPanelC1			= new Dimension(10, 20);
	private static Dimension		dimPanelC2			= new Dimension(270, 190);
	private static Dimension		dimPanelImg			= new Dimension(160, 190);
	private static Dimension		dimButtons			= new Dimension(100, 25);

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceAttributes
	 * @param edgeList ArrayList of Edges
	 */
	public ElementAttributesDialog(InternalInterfaceAttributes parent, ArrayList<Edge> edgeList) {
		this.intFrame = parent;
		this.edgeList = edgeList;
		this.combinable = intFrame.getCombinable();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 520;
		init();
		this.setDimensionComponent(this, new Dimension(w, 335));
		this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		tabbedPane = new JTabbedPane();
		this.setDimensionComponent(tabbedPane, new Dimension(480, 215));
		tabbedPane.add("Cross Section & Material", getTabCSMat());
		tabbedPane.add("Temperature Changes", getTabTempChanges());
		//tabbedPane.add("Releases", getTabMass());
		//tabbedPane.add("Pre-Strains", getTabConstraints());
		//tabbedPane.add("Initial Equivalent Nodal Forces", getTabPreDisplacements());
		
		container = getContentPane();
		container.add(BorderLayout.NORTH, tabbedPane);
		container.add(BorderLayout.CENTER, getAnalysisPanel());
		container.add(BorderLayout.SOUTH, this.getPanelButtons());
	}
	
//  ****************************************************************************
    
    /**
     * Returns the analysis model panel.
     * @return elemAnalysisPanel
     */
    private JPanel getAnalysisPanel() {
        
    	Dimension dimAnalysisPanel  = new Dimension(w, 45);
    	Dimension dimTxtf           = new Dimension(w - 20, 20);
    	
    	JPanel elemAnalysisPanel = new JPanel();
    	elemAnalysisPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	elemAnalysisPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg0")));
    	this.setDimensionComponent(elemAnalysisPanel, dimAnalysisPanel);

    	JLabel label = new JLabel(combinable.getAnalysisModelLabel());
  		this.setDimensionComponent(label, dimTxtf);
    
		elemAnalysisPanel.add(label);
        
	    return elemAnalysisPanel;
    } 	

// ****************************************************************************

	/** 
	 * Return the tab Cross Section & Material. 
	 * @return panelCSMat
	 */
	private JPanel getTabCSMat() {
		JPanel panelCSMat = new JPanel();
		panelCSMat.setLayout(new BoxLayout(panelCSMat, BoxLayout.Y_AXIS));
		this.setDimensionComponent(panelCSMat, new Dimension(w, 190));

		ArrayList<String> idMaterialList = combinable.getExistingMaterialsList();
		ArrayList<String> idDegenerationsList = combinable.getExistingDegenerationsList();
		Dimension dimComboBox = new Dimension(250, 25);
		
//		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAtt-01.gif"));
//		panelCSMat.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);
		
		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);

		JLabel label1 = new JLabel();
		label1.setText("Choose the element's material:");
		
		JLabel label2 = new JLabel();
		label2.setText("Choose the element's cross section:");

		comboMat = new JComboBox();
		comboMat.setAutoscrolls(true);
		comboMat.setBackground(Color.white);
		comboMat.setForeground(Color.black);
		for (int i = 0; i < idMaterialList.size(); i++) {
			comboMat.addItem(idMaterialList.get(i));
		}
		if (comboMat.getItemCount() == 0) {
			comboMat.addItem("< No materials to select! >");
			comboMat.setSelectedIndex(0);
		} else {
			comboMat.setSelectedItem(combinable.getElementMaterialMap().get(edgeList.get(0).getId()));
		}
		comboMat.setPreferredSize(dimComboBox);
		
		comboCS = new JComboBox();
		comboCS.setAutoscrolls(true);
		comboCS.setBackground(Color.white);
		comboCS.setForeground(Color.black);
		for (int i = 0; i < idDegenerationsList.size(); i++) {
			comboCS.addItem(idDegenerationsList.get(i));
		}
		if (comboCS.getItemCount() == 0) {
			comboCS.addItem("< No cross sections to select! >");
			comboCS.setSelectedIndex(0);
		} else {
			comboCS.setSelectedItem(combinable.getElementCrossSectionMap().get(edgeList.get(0).getId()));
		}
		comboCS.setPreferredSize(dimComboBox);
		
		panelC2.add(label1);
		panelC2.add(comboMat);
		panelC2.add(label2);
		panelC2.add(comboCS);
		
		panelCSMat.add(panelC1);
		panelCSMat.add(panelC2);

		return panelCSMat;
	}

// ****************************************************************************

	/** 
	 * Return the tab TempChanges. 
	 * @return panelTempChanges
	 */
	private JPanel getTabTempChanges() {
		JPanel panelTempChanges = new JPanel();
		panelTempChanges.setLayout(new BoxLayout(panelTempChanges, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelTempChanges, new Dimension(w, 190));

//		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeSpring.gif"));
//		panelTempChanges.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		
		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[3][2];
		for (int i = 0; i < tabLines.length; i++) {
			try {
				//tabLines[i][1] = combinable.getSpringsMap().get(vertexList.get(0).getId()).get(combinable.getAnalysisModelDOFLabels().getPointValue(i));
			} catch (NullPointerException e) {
				tabLines[i][1] = 0.000;
			}
		}

		String[] columnName = new String[2];
		columnName[0] = "Spring Direction";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		tableSprings = new JTable(tblModel);
		this.configTable(tableSprings, dimTable);
		
		for (int i = 0; i < combinable.getAnalysisModelDOFLabels().getSize(); i++) {
			tableSprings.setValueAt(combinable.getAnalysisModelDOFLabels().getPointValue(i), i, 0);
		}
		
		tableSprings.setToolTipText("Change the right column to set the spring values of the selected node(s).");

		JScrollPane scrollPanel = new JScrollPane(tableSprings);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelC2.add(scrollPanel);
		panelTempChanges.add(panelC1);
		panelTempChanges.add(panelC2);

		return panelTempChanges;
	}

// ****************************************************************************

	/** 
	 * Return the tab PreDesloc. 
	 * @return panelPreDesloc
	 */
	private JPanel getTabPreDisplacements() {

		JPanel panelPreDisplacements = new JPanel();
		panelPreDisplacements.setLayout(new BoxLayout(panelPreDisplacements, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelPreDisplacements, new Dimension(w, 195));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodePreDisplac.gif"));
		panelPreDisplacements.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);

		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[combinable.getAnalysisModelDOFLabels().getSize()][2];
		for (int i = 0; i < tabLines.length; i++) {
			try {
				//tabLines[i][1] = combinable.getPreDisplacementsMap().get(vertexList.get(0).getId()).get(combinable.getAnalysisModelDOFLabels().getPointValue(i));
			} catch (NullPointerException e) {
				tabLines[i][1] = 0.000;
			}
		}

		String[] columnName = new String[2];
		columnName[0] = "Pre-displacement Direction";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		tablePre = new JTable(tblModel);
		this.configTable(tablePre, dimTable);
		
		for (int i = 0; i < combinable.getAnalysisModelDOFLabels().getSize(); i++) {
			tablePre.setValueAt(combinable.getAnalysisModelDOFLabels().getPointValue(i), i, 0);
		}
		
		tablePre.setToolTipText("Change the right column to set the pre-displacement values of the selected node(s).");

		JScrollPane scrollPanel = new JScrollPane(tablePre);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelC2.add(scrollPanel);
		panelPreDisplacements.add(panelC1);
		panelPreDisplacements.add(panelC2);

		return panelPreDisplacements;
	}

// ****************************************************************************

	/** 
	 * Return the tab Mass. 
	 * @return panelMass
	 */
	private JPanel getTabMass() {
		JPanel panelMass = new JPanel();
		panelMass.setLayout(new BoxLayout(panelMass, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelMass, new Dimension(w, 195));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelMass.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);

		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[combinable.getAnalysisModelDOFLabels().getSize()][2];
		for (int i = 0; i < tabLines.length; i++) {
			try {
				//tabLines[i][1] = combinable.getMassMap().get(vertexList.get(0).getId()).get(combinable.getAnalysisModelDOFLabels().getPointValue(i));
			} catch (NullPointerException e) {
				tabLines[i][1] = 0.000;
			}
		}

		String[] columnName = new String[2];
		columnName[0] = "Mass Direction";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		tableMass = new JTable(tblModel);
		this.configTable(tableMass, dimTable);
		
		for (int i = 0; i < combinable.getAnalysisModelDOFLabels().getSize(); i++) {
			tableMass.setValueAt(combinable.getAnalysisModelDOFLabels().getPointValue(i), i, 0);
		}

		tableMass.setToolTipText("Change the right column to set the mass values of the selected node(s).");
		
		JScrollPane scrollPanel = new JScrollPane(tableMass);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelC2.add(scrollPanel);
		panelMass.add(panelC1);
		panelMass.add(panelC2);

		return panelMass;
	}

// ****************************************************************************

	/** 
	 * Return the tab Constraints. 
	 * @return panelConstraints
	 */
	private JPanel getTabConstraints() {
		JPanel panelConstraints = new JPanel();
		panelConstraints.setLayout(new BoxLayout(panelConstraints, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelConstraints, new Dimension(w, 195));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelConstraints.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);

		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[combinable.getAnalysisModelDOFLabels().getSize()][2];
		for (int i = 0; i < tabLines.length; i++) {
			try {
				//tabLines[i][1] = combinable.getConstraintsMap().get(vertexList.get(0).getId()).get(combinable.getAnalysisModelDOFLabels().getPointValue(i));
			} catch (NullPointerException e) {
				tabLines[i][1] = 0.000;
			}
		}

		String[] columnName = new String[2];
		columnName[0] = "Constraint Direction";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		tableConstraints = new JTable(tblModel);
		this.configTable(tableConstraints, dimTable);
		
		for (int i = 0; i < combinable.getAnalysisModelDOFLabels().getSize(); i++) {
			tableConstraints.setValueAt(combinable.getAnalysisModelDOFLabels().getPointValue(i), i, 0);
		}

		tableConstraints.setToolTipText("Change the right column to set the constraints values of the selected node(s).");
		
		JScrollPane scrollPanel = new JScrollPane(tableConstraints);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelC2.add(scrollPanel);
		panelConstraints.add(panelC1);
		panelConstraints.add(panelC2);

		return panelConstraints;
	}

// ****************************************************************************

	/** 
	 * Return the tab Angle. 
	 * @return panelAngle
	 */
	private JPanel getTabAngle() {
		JPanel panelAngle = new JPanel();
		panelAngle.setLayout(new BoxLayout(panelAngle, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelAngle, new Dimension(w, 195));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAngle64.gif"));
		panelAngle.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		
		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[3][2];
		tabLines[0][0] = "x / X";
		tabLines[1][0] = "y / Y";
		tabLines[2][0] = "z / Z";
			try {
				//tabLines[0][1] = combinable.getAnglesMap().get(vertexList.get(0).getId()).get("x");
				//tabLines[1][1] = combinable.getAnglesMap().get(vertexList.get(0).getId()).get("y");
				//tabLines[2][1] = combinable.getAnglesMap().get(vertexList.get(0).getId()).get("z");
			} catch (NullPointerException e) {
				tabLines[0][1] = 0.000;
				tabLines[1][1] = 0.000;
				tabLines[2][1] = 0.000;
			}

		String[] columnName = new String[2];
		columnName[0] = "Angle between";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		tableAngles = new JTable(tblModel);
		this.configTable(tableAngles, dimTable);
		
		tableAngles.setToolTipText("Change the right column to set the angle between the 'local' axis and the 'GLOBAL' axis of the selected node(s).");
		
		JScrollPane scrollPanel = new JScrollPane(tableAngles);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelC2.add(scrollPanel);
		panelAngle.add(panelC1);
		panelAngle.add(panelC2);

		return panelAngle;
	}

// ****************************************************************************

	/** 
	 * Returns a panel with a image.
	 * @param img The ImageIcon
	 * @return panelImage
	 */
	private JPanel getImagePanel(ImageIcon img) {
		JPanel panelImage = new JPanel();
		this.setDimensionComponent(panelImage, dimPanelImg);
		panelImage.setBorder(BorderFactory.createLoweredBevelBorder());
		panelImage.setLayout(new GridLayout(1, 1, 2, 2));
		panelImage.add(new JLabel(img));

		return panelImage;
	}

// ****************************************************************************

	/**
	 * Returns the panel buttons.
	 * @return panelButtons
	 */
	private JPanel getPanelButtons() {
		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);
		getRootPane().setDefaultButton(btnOk);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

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
	 * Returns the option_button. 
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		NullPointerException e1 = new NullPointerException();
		NullPointerException e2 = new NullPointerException();
		
		if (e.getSource() == btnOk) {
			try {
				for (int i = 0; i < edgeList.size(); i++) {
					String elementID = this.edgeList.get(i).getId();
					
					String materialName = (String) this.comboMat.getSelectedItem();
					if (materialName != "") {
						this.combinable.setElementMaterialMap(elementID, materialName);
					} else {
						throw e1;
					}
					
					String crossSectionName = (String) this.comboCS.getSelectedItem();
					if (crossSectionName != "") {
						this.combinable.setElementCrossSectionMap(elementID, crossSectionName);
					} else {
						throw e2;
					}
				}
				this.dispose();
			} catch (NullPointerException exc) {
				if (exc.equals(e1)) {
					JOptionPane.showMessageDialog(intFrame, "Please select a material.", "Error Message", JOptionPane.ERROR_MESSAGE);
				} else if (exc.equals(e2)) {
					JOptionPane.showMessageDialog(intFrame, "Please select a cross section.", "Error Message", JOptionPane.ERROR_MESSAGE);
				}
			}
		} else if (e.getSource() == btnCancel) {
			this.dispose();
		}
	}
	
//  ****************************************************************************
	
	/**
	 * A method to configure the tables.
	 * @param table the table to configure
	 * @param dimTable the dimensions of the table to configure
	 */
	public void configTable(JTable table, Dimension dimTable) {
		table.setVisible(true);
		table.setRowHeight(20);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setAutoCreateColumnsFromModel(true);
		table.setShowGrid(true);
		table.setColumnSelectionAllowed(true);
		table.setRowSelectionAllowed(true);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		table.setBackground(Color.black);
		table.setForeground(Color.green);
		table.setSelectionBackground(Color.green);
		table.setSelectionForeground(Color.black);
		this.setDimensionComponent(table, dimTable);
	}
	
	/** {@inheritDoc} */
	public void stateChanged(ChangeEvent event) { }	

	/**
	 * @return the tabbedPane
	 */
	public JTabbedPane getTabbedPane() {
		return tabbedPane;
	}

// ****************************************************************************
	
	/**
	 * An inner class to set the specific table model.
	 */
	private class AttributesTableModel extends AbstractTableModel {

		private static final long	serialVersionUID	= 1L;
		private String[]			columnNames;
		private Object[][]			cell;

		/**
		 * 
		 * Default constructor.
		 * @param cell The Object[][]
		 * @param columnNames The String[]
		 */
		public AttributesTableModel(Object[][] cell, String[] columnNames) {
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
			cell[row][col] = value;
			fireTableCellUpdated(row, col);
		}

	}

}
