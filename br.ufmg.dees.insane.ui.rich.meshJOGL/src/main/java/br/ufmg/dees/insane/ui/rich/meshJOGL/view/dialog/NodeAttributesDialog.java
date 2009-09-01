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
import java.util.HashMap;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;

/**
 * This class represents a dialog to set node attributes.
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since 5 August 2009
 */
public class NodeAttributesDialog extends JDialog implements ActionListener, ChangeListener {

	private static final long		serialVersionUID	= 1L;
	
	private JButton					btnCancel;
	private JButton					btnOk;

	private JTable					tableSprings;
	private JTable					tablePre;
	private JTable					tableMass;
	private JTable					tableConstraints;
	private JTable					tableAngles;
	
	private InternalInterfaceAttributes	intFrame;
	private int						w;
	private Container				container;
	private JTabbedPane				tabbedPane;
	private ResourceBundle			bundle;
	private HalfEdgeDataStructure	dataStructure;
	private LinkedList<Vertex>		vertexList;
	private Combinable				combinable;
	private HashMap<Integer, Boolean> selected = new HashMap<Integer, Boolean>();
	
	private static Dimension		dimPanelC1			= new Dimension(20, 190);
	private static Dimension		dimPanelC2			= new Dimension(270, 190);
	private static Dimension		dimPanelImg			= new Dimension(160, 190);
	private static Dimension		dimButtons			= new Dimension(100, 25);

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceAttributes
	 * @param vertexList ArrayList of Vertex
	 */
	public NodeAttributesDialog(InternalInterfaceAttributes parent, LinkedList<Vertex> vertexList) {
		this.intFrame = parent;
		this.vertexList = vertexList;
		this.combinable = intFrame.getCombinable();
		this.dataStructure = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure();
		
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
		tabbedPane.add(bundle.getString("dlgNodeAttr_msg1"), getTabRestraints());
		tabbedPane.add(bundle.getString("dlgNodeAttr_msg2"), getTabSprings());
		if (!(combinable instanceof FramedStaticLinearAnalysis)) {
			tabbedPane.add(bundle.getString("dlgNodeAttr_msg3"), getTabMass());
			tabbedPane.add(bundle.getString("dlgNodeAttr_msg4"), getTabConstraints());
		}
		tabbedPane.add(bundle.getString("dlgNodeAttr_msg5"), getTabPreDisplacements());
		tabbedPane.add(bundle.getString("dlgNodeAttr_msg6"), getTabAngle());
		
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
	 * Return the tab Restraints. 
	 * @return panelRestraints
	 */
	private JPanel getTabRestraints() {
		JPanel panelRestraints = new JPanel();
		panelRestraints.setLayout(new BoxLayout(panelRestraints, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelRestraints, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAtt-01.gif"));
		panelRestraints.add(getImagePanel(img));
		
		ArrayList<String> leftList = this.combinable.getAnalysisModelDOFLabels().getPointValue();
		
		TwoPanelsTable table = new TwoPanelsTable(panelRestraints, leftList, TwoPanelsTable.COMPONENT_JCHECKBOX);
		table.setDimensions(dimPanelC2.width, dimPanelC2.height);
		table.setHeader("Restraint Direction", "Value");
		table.setColors(Color.BLACK, Color.GREEN);
		table.enable();
		
		return panelRestraints;
	}
    
// ****************************************************************************

	/** 
	 * Return the tab Restraints. 
	 * @return panelRestraints
	 */
	private JPanel getTabRestraints2() {
		JPanel panelRestraints = new JPanel();
		panelRestraints.setLayout(new BoxLayout(panelRestraints, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelRestraints, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAtt-01.gif"));
		panelRestraints.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);
		
		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);

		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[combinable.getAnalysisModelDOFLabels().getSize()][2];
		for (int i = 0; i < tabLines.length; i++) {
			Object value = dataStructure.getVertex(vertexList.get(0).getId()).getValue("RESTRAINT-" + combinable.getAnalysisModelDOFLabels().getPointValue(i));
			
			if (value != null) {
				tabLines[i][1] = value;
				selected.put(i, (Boolean) value);
			} else {
				tabLines[i][1] = new Boolean(false);
				selected.put(i, new Boolean(false));
			}
		}
		
		String[] columnName = new String[2];
		columnName[0] = "Restraint";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		JTable table = new JTable(tblModel);
		this.configTable(table, dimTable);
		
		TableCellRenderer rendererRestraints = new TableCellRenderer() {
			
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				Component comp = null;
				
				if (column == 1) {
					
					if (value instanceof String) {
						if (value.equals("false")) {
							selected.put(row, false);
						} else if (value.equals("true")) {
							selected.put(row, true);
						}
					}
					
					if (isSelected && !selected.get(row)) {
						value = "true";
						selected.put(row, true);
					} else if (isSelected && selected.get(row)) {
						value = "false";
						selected.put(row, false);
					}
					
					JCheckBox checkBox = new JCheckBox();
					checkBox.setBackground(Color.black);
					checkBox.setForeground(Color.green);
					
					if (selected.get(row)) {
						checkBox.setSelected(true);
						checkBox.setText("     RESTRICTED");
						checkBox.setToolTipText("Uncheck it to free.");
					} else {
						checkBox.setSelected(false);
						checkBox.setText("     FREE");
						checkBox.setToolTipText("Check it to restrict.");
					}
					
					comp = checkBox;
				} else {
					JLabel label = new JLabel();
					label.setText(value.toString());
					label.setBackground(Color.black);
					label.setForeground(Color.green);
					label.setFocusable(false);
					
					comp = label;
				}
				
				return comp;
			}
		};
		
		for (int i = 0; i < combinable.getAnalysisModelDOFLabels().getSize(); i++) {
			table.setDefaultRenderer(table.getColumnClass(1), rendererRestraints);
			table.setValueAt(combinable.getAnalysisModelDOFLabels().getPointValue(i), i, 0);
		}
		
		table.setToolTipText("Check or uncheck the boxes to set the restraints of the selected node(s).");

		JScrollPane scrollPanel = new JScrollPane(table);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);
		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		scrollPanel.setAutoscrolls(true);
		

		panelC2.add(scrollPanel);
		panelRestraints.add(panelC1);
		panelRestraints.add(panelC2);

		return panelRestraints;
	}

// ****************************************************************************

	/** 
	 * Return the tab Springs. 
	 * @return panelSprings
	 */
	private JPanel getTabSprings() {
		JPanel panelSprings = new JPanel();
		panelSprings.setLayout(new BoxLayout(panelSprings, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelSprings, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeSpring.gif"));
		panelSprings.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		
		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[combinable.getAnalysisModelDOFLabels().getSize()][2];
		for (int i = 0; i < tabLines.length; i++) {
			Object value = dataStructure.getVertex(vertexList.get(0).getId()).getValue("SPRING-" + combinable.getAnalysisModelDOFLabels().getPointValue(i));
			
			if (value != null) {
				tabLines[i][1] = value;
			} else {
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
		panelSprings.add(panelC1);
		panelSprings.add(panelC2);

		return panelSprings;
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
			Object value = dataStructure.getVertex(vertexList.get(0).getId()).getValue("PREDISPLACEMENT-" + combinable.getAnalysisModelDOFLabels().getPointValue(i));
			
			if (value != null) {
				tabLines[i][1] = value;
			} else {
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
			Object value = dataStructure.getVertex(vertexList.get(0).getId()).getValue("MASS-" + combinable.getAnalysisModelDOFLabels().getPointValue(i));
			
			if (value != null) {
				tabLines[i][1] = value;
			} else {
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
			Object value = dataStructure.getVertex(vertexList.get(0).getId()).getValue("CONSTRAINT-" + combinable.getAnalysisModelDOFLabels().getPointValue(i));
			
			if (value != null) {
				tabLines[i][1] = value;
			} else {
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
		
		Object valueX = dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-X");
		Object valueY = dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Y");
		Object valueZ = dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Z");
		
		if ((valueX != null) && (valueY != null) && (valueZ != null)) {
			tabLines[0][1] = valueX;
			tabLines[1][1] = valueY;
			tabLines[2][1] = valueZ;
		} else {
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

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			
			((IViewJOGL) this.intFrame.getView()).getViewStateJOGL().getRestraintsVisualizable().setIsOn(true);
			
			for (int i = 0; i < vertexList.size(); i++) {
				
				String nodeId = this.vertexList.get(i).getId();
				
				for (int j = 0; j < this.combinable.getAnalysisModelDOFLabels().getSize(); j++) {

					String direction = this.combinable.getAnalysisModelDOFLabels().getPointValue(j);
					
					Boolean valueR = this.selected.get(j);
					this.dataStructure.setNodeHashMap(nodeId, "RESTRAINT-" + direction, valueR);
					
					double valueS = Double.parseDouble(this.tableSprings.getValueAt(j, 1) + "");
					this.dataStructure.setNodeHashMap(nodeId, "SPRING-" + direction, valueS);
					
					double valueP = Double.parseDouble(this.tablePre.getValueAt(j, 1) + "");
					this.dataStructure.setNodeHashMap(nodeId, "PREDISPLACEMENT-" + direction, valueP);
					
					if (!(combinable instanceof FramedStaticLinearAnalysis)) {
						double valueM = Double.parseDouble(this.tableMass.getValueAt(j, 1) + "");
						this.dataStructure.setNodeHashMap(nodeId, "MASS-" + direction, valueM);
						
						double valueC = Double.parseDouble(this.tableConstraints.getValueAt(j, 1) + "");
						this.dataStructure.setNodeHashMap(nodeId, "CONSTRAINT-" + direction, valueC);
					}
					
				}
				
				double valueAX = Double.parseDouble(this.tableAngles.getValueAt(0, 1) + "");
				this.dataStructure.setNodeHashMap(nodeId, "ANGLE-X", valueAX);
				
				double valueAY = Double.parseDouble(this.tableAngles.getValueAt(1, 1) + "");
				this.dataStructure.setNodeHashMap(nodeId, "ANGLE-Y", valueAY);
				
				double valueAZ = Double.parseDouble(this.tableAngles.getValueAt(2, 1) + "");
				this.dataStructure.setNodeHashMap(nodeId, "ANGLE-Z", valueAZ);
				
			}
			
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
			this.dispose();
			
		} else if (e.getSource() == btnCancel) {
			
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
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
	 * 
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
