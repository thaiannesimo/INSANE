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
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Locale;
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
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;

/**
 * This class represents a dialog to set node attributes.
 * @author Belem, Carlos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since 1 September 2009
 */
public class ElementAttributesDialogX extends JDialog implements ActionListener, ChangeListener {

	private static final long		serialVersionUID	= 1L;
	
	private JButton					btnCancel;
	private JButton					btnOk;

	private TwoPanelsTable			tableRestraints;
	private TwoPanelsTable			tableSprings;
	private TwoPanelsTable			tablePre;
	private TwoPanelsTable			tableMass;
	private TwoPanelsTable			tableConstraints;
	private TwoPanelsTable			tableAngles;
	
	private JComboBox				comboCS;
	
	private InternalInterfaceAttributes	intFrame;
	private int						w;
	private Container				container;
	private JTabbedPane				tabbedPane;
	private ResourceBundle			bundle;
	private HalfEdgeDataStructure	dataStructure;
	private LinkedList<Edge>		edgeList;
	private LinkedList<Vertex>		vertexList;
	private Combinable				combinable;
	private ArrayList<String>		leftList;
	
	private static Dimension		dimPanelC1			= new Dimension(10, 20);
	private static Dimension		dimPanelC2			= new Dimension(270, 190);
	private static Dimension		dimPanelImg			= new Dimension(160, 190);
	private static Dimension		dimButtons			= new Dimension(100, 25);
	
	private NumberFormat nf = NumberFormat.getNumberInstance(Locale.UK);

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceAttributes
	 * @param edgeList ArrayList of Edge
	 */
	public ElementAttributesDialogX(InternalInterfaceAttributes parent, LinkedList<Edge> edgeList) {
		this.intFrame = parent;
		this.edgeList = edgeList;
		this.combinable = intFrame.getCombinable();
		this.dataStructure = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure();
		this.leftList = combinable.getAnalysisModelDOFLabels().getPointValue();
		
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);
		
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 520;
		init();
		this.setDimensionComponent(this, new Dimension(w, 335));
		this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		tabbedPane = new JTabbedPane();
		this.setDimensionComponent(tabbedPane, new Dimension(480, 215));
		tabbedPane.add(bundle.getString("cmdElemAttributes_msg5"), getTabCSMat());
		//tabbedPane.add(bundle.getString("dlgNodeAttr_msg2"), getTabSprings());
		//tabbedPane.add(bundle.getString("dlgNodeAttr_msg3"), getTabMass());
		//tabbedPane.add(bundle.getString("dlgNodeAttr_msg4"), getTabConstraints());
		//tabbedPane.add(bundle.getString("dlgNodeAttr_msg5"), getTabPreDisplacements());
		//tabbedPane.add(bundle.getString("dlgNodeAttr_msg6"), getTabAngle());
		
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
		ArrayList<String> idDegenerationsList = combinable.getExistingDegenerationsList();
		Dimension dimComboBox = new Dimension(250, 25);
		
//		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAtt-01.gif"));
//		panelCSMat.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);
		
		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		
		JLabel label2 = new JLabel();
		label2.setText("Choose the element's degeneration:");
				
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
			
			if (edgeList.get(0).getValues().containsKey("DEGENERATION")) {
				comboCS.setSelectedItem(edgeList.get(0).getValues().get("DEGENERATION"));
			} else {
				comboCS.setSelectedItem(0);
			}
			
		}
		comboCS.setPreferredSize(dimComboBox);
				
		panelC2.add(label2);
		panelC2.add(comboCS);
		
		panelCSMat.add(panelC1);
		panelCSMat.add(panelC2);

		return panelCSMat;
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
		
		tableRestraints = new TwoPanelsTable(panelRestraints, leftList, TwoPanelsTable.COMPONENT_JCHECKBOX);
		tableRestraints.setDimensions(dimPanelC2.width, dimPanelC2.height);
		tableRestraints.setHeader("Restraint Direction", "Value");
		tableRestraints.setColors(Color.BLACK, Color.GREEN);
		tableRestraints.enable();
		
		for (int i = 0; i < leftList.size(); i++) {
			try {
				if ((Boolean) dataStructure.getVertex(vertexList.get(0).getId()).getValue("RESTRAINT-" + leftList.get(i))) {
					tableRestraints.setComponentValue(i, true);
				} else {
					tableRestraints.setComponentValue(i, false);
				}
			} catch (NullPointerException e) {
				tableRestraints.setComponentValue(i, false);
			}
		}
		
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
		
		tableSprings = new TwoPanelsTable(panelSprings, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD);
		tableSprings.setDimensions(dimPanelC2.width, dimPanelC2.height);
		tableSprings.setHeader("Spring Direction", "Value");
		tableSprings.setColors(Color.BLACK, Color.GREEN);
		tableSprings.enable();
		
		for (int i = 0; i < leftList.size(); i++) {
			if (!(dataStructure.getVertex(vertexList.get(0).getId()).getValue("SPRING-" + leftList.get(i)) + "").equals("null")) {
				tableSprings.setComponentValue(i, nf.format(dataStructure.getVertex(vertexList.get(0).getId()).getValue("SPRING-" + leftList.get(i))));
			} else {
				tableSprings.setComponentValue(i, "0.000");
			}
		}
		
		return panelSprings;
	}
	
// ****************************************************************************

	/** 
	 * Return the tab PreDisp. 
	 * @return panelPreDisp
	 */
	private JPanel getTabPreDisplacements() {
		JPanel panelPreDisp = new JPanel();
		panelPreDisp.setLayout(new BoxLayout(panelPreDisp, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelPreDisp, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodePreDisplac.gif"));
		panelPreDisp.add(getImagePanel(img));
		
		tablePre = new TwoPanelsTable(panelPreDisp, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD);
		tablePre.setDimensions(dimPanelC2.width, dimPanelC2.height);
		tablePre.setHeader("Pre-displacement Direction", "Value");
		tablePre.setColors(Color.BLACK, Color.GREEN);
		tablePre.enable();
		
		for (int i = 0; i < leftList.size(); i++) {
			if (!(dataStructure.getVertex(vertexList.get(0).getId()).getValue("PREDISPLACEMENT-" + leftList.get(i)) + "").equals("null")) {
				tablePre.setComponentValue(i, nf.format(dataStructure.getVertex(vertexList.get(0).getId()).getValue("PREDISPLACEMENT-" + leftList.get(i))));
			} else {
				tablePre.setComponentValue(i, "0.000");
			}
		}
		
		return panelPreDisp;
	}
	
// ****************************************************************************

	/** 
	 * Return the tab Mass. 
	 * @return panelMass
	 */
	private JPanel getTabMass() {
		JPanel panelMass = new JPanel();
		panelMass.setLayout(new BoxLayout(panelMass, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelMass, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelMass.add(getImagePanel(img));
		
		tableMass = new TwoPanelsTable(panelMass, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD);
		tableMass.setDimensions(dimPanelC2.width, dimPanelC2.height);
		tableMass.setHeader("Mass Direction", "Value");
		tableMass.setColors(Color.BLACK, Color.GREEN);
		tableMass.enable();
		
		for (int i = 0; i < leftList.size(); i++) {
			if (!(dataStructure.getVertex(vertexList.get(0).getId()).getValue("MASS-" + leftList.get(i)) + "").equals("null")) {
				tableMass.setComponentValue(i, nf.format(dataStructure.getVertex(vertexList.get(0).getId()).getValue("MASS-" + leftList.get(i))));
			} else {
				tableMass.setComponentValue(i, "0.000");
			}
		}
		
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
		this.setDimensionComponent(panelConstraints, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelConstraints.add(getImagePanel(img));
		
		tableConstraints = new TwoPanelsTable(panelConstraints, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD);
		tableConstraints.setDimensions(dimPanelC2.width, dimPanelC2.height);
		tableConstraints.setHeader("Constraint Direction", "Value");
		tableConstraints.setColors(Color.BLACK, Color.GREEN);
		tableConstraints.enable();
		
//		for (int i = 0; i < leftList.size(); i++) {
//			if (!(dataStructure.getVertex(vertexList.get(0).getId()).getValue("CONSTRAINT-" + leftList.get(i)) + "").equals("null")) {
//				tableConstraints.setComponentValue(i, nf.format(dataStructure.getVertex(vertexList.get(0).getId()).getValue("CONSTRAINT-" + leftList.get(i))));
//			} else {
//				tableConstraints.setComponentValue(i, "0.000");
//			}
//		}
		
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
		this.setDimensionComponent(panelAngle, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAngle64.gif"));
		panelAngle.add(getImagePanel(img));
		
		ArrayList<String> list = new ArrayList<String>();
		list.add("x / X");
		list.add("y / Y");
		list.add("z / Z");
		
		tableAngles = new TwoPanelsTable(panelAngle, list, TwoPanelsTable.COMPONENT_JTEXTFIELD);
		tableAngles.setDimensions(dimPanelC2.width, dimPanelC2.height);
		tableAngles.setHeader("Angle Direction", "Value");
		tableAngles.setColors(Color.BLACK, Color.GREEN);
		tableAngles.enable();
		
//		if (!(dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-X") + "").equals("null")) {
//			tableAngles.setComponentValue(0, nf.format(dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-X")));
//		} else {
//			tableAngles.setComponentValue(0, "0.000");
//		}
//		
//		if (!(dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Y") + "").equals("null")) {
//			tableAngles.setComponentValue(1, nf.format(dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Y")));
//		} else {
//			tableAngles.setComponentValue(1, "0.000");
//		}
//		
//		if (!(dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Y") + "").equals("null")) {
//			tableAngles.setComponentValue(2, nf.format(dataStructure.getVertex(vertexList.get(0).getId()).getValue("ANGLE-Y")));
//		} else {
//			tableAngles.setComponentValue(2, "0.000");
//		}
		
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
			
			try {
				
				for (int i = 0; i < edgeList.size(); i++) {
					String elementID = this.edgeList.get(i).getId();
					String crossSectionName = (String) this.comboCS.getSelectedItem();
					if (!crossSectionName.equals("") && !crossSectionName.equals("< No cross sections to select! >")) {
						this.dataStructure.getEdge(elementID).setValue("DEGENERATION", crossSectionName);
					} else {
						throw new NullPointerException();
					}
				}
				
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
				this.dispose();
				
			} catch (NullPointerException exc) {
				JOptionPane.showMessageDialog(intFrame, "Please select a cross section.", "Error Message", JOptionPane.ERROR_MESSAGE);
			}
			
		} else if (e.getSource() == btnCancel) {
			
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
			this.dispose();
			
		}
	}

	/** {@inheritDoc} */
	public void stateChanged(ChangeEvent e) { }
	
	/**
	 * A method to get the tabbedPane.
	 * @return the tabbedPane
	 */
	public JTabbedPane getTabbedPane() {
		return tabbedPane;
	}
	
}
