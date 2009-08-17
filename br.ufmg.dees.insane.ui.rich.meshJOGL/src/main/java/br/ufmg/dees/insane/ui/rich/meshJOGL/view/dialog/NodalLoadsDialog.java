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
import javax.swing.JDialog;
import javax.swing.JLabel;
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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;

/**
 * This class represents a dialog to set node attributes.
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since 5 August 2009
 */
public class NodalLoadsDialog extends JDialog implements ActionListener, ChangeListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private int						optionButton		= CANCEL_OPTION;
	private JButton					btnCancel;
	private JButton					btnOk;

	private JTable					tableLoads;
	
	private InternalInterfaceAttributes	intFrame;
	private int						w;
	private Container				container;
	private JTabbedPane				tabbedPane;
	private ResourceBundle			bundle;
	private ArrayList<Vertex>		vertexList;
	private Combinable				combinable;
	
	private static Dimension		dimPanelC1			= new Dimension(20, 190);
	private static Dimension		dimPanelC2			= new Dimension(270, 190);
	private static Dimension		dimPanelImg			= new Dimension(160, 190);
	private static Dimension		dimButtons			= new Dimension(100, 25);

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 * @param vertexList ArrayList of Vertex
	 */
	public NodalLoadsDialog(InternalInterfaceAttributes parent, ArrayList<Vertex> vertexList) {
		this.intFrame = parent;
		this.vertexList = vertexList;
		this.combinable = intFrame.getCombinable();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 520;
		init();
		this.setDimensionComponent(this, new Dimension(w, 335));
		this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		//this.setAlwaysOnTop(true);
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		tabbedPane = new JTabbedPane();
		this.setDimensionComponent(tabbedPane, new Dimension(480, 215));
		tabbedPane.add(bundle.getString("dlgNodeAttr_msg2"), getTabLoads());
		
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
	 * Return the tab Springs. 
	 * @return panelSprings
	 */
	private JPanel getTabLoads() {
		JPanel panelLoads = new JPanel();
		panelLoads.setLayout(new BoxLayout(panelLoads, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelLoads, new Dimension(w, 190));

		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		
		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[combinable.getAnalysisModelDOFLabels().getSize()][2];
		for (int i = 0; i < tabLines.length; i++) {
			try {
				tabLines[i][1] = combinable.getLoadsMap().get(vertexList.get(0).getId()).get(combinable.getAnalysisModelDOFLabelsTransformed()[i]);
			} catch (NullPointerException e) {
				tabLines[i][1] = 0.000;
			}
		}

		String[] columnName = new String[2];
		columnName[0] = "Load Direction";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		tableLoads = new JTable(tblModel);
		this.configTable(tableLoads, dimTable);
		
		for (int i = 0; i < combinable.getAnalysisModelDOFLabelsTransformed().length; i++) {
			tableLoads.setValueAt(combinable.getAnalysisModelDOFLabelsTransformed()[i], i, 0);
		}
		
		tableLoads.setToolTipText("Change the right column to set the load values of the selected node(s).");

		JScrollPane scrollPanel = new JScrollPane(tableLoads);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelC2.add(scrollPanel);
		panelLoads.add(panelC1);
		panelLoads.add(panelC2);

		return panelLoads;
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
		if (e.getSource() == btnOk) {
			for (int i = 0; i < vertexList.size(); i++) {
				String nodeId = this.vertexList.get(i).getId();
				for (int j = 0; j < this.combinable.getAnalysisModelDOFLabelsTransformed().length; j++) {
					String direction = this.combinable.getAnalysisModelDOFLabelsTransformed()[j];
					double valueS = Double.parseDouble(this.tableLoads.getValueAt(j, 1) + "");
					//this.combinable.setLoadsMap(nodeId, direction, valueS);
				}
			}
			this.dispose();
		} else if (e.getSource() == btnCancel) {
			this.dispose();
		}
	}
	
//  ****************************************************************************
	
	/**
	 * A method to configure the tables.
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
