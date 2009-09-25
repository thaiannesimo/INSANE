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
import java.util.LinkedList;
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
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;

/**
 * This class represents a dialog to set node attributes.
 * @author Vilela, Carlos & Cordeiro, Debora & Pitangueira, Roque
 * @since 5 August 2009
 */
public class ElementAttributesDialog extends JDialog implements ActionListener, ChangeListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private int						optionButton		= CANCEL_OPTION;
	
	private JButton					btnCancel;
	private JButton					btnOk;

	private TwoPanelsTable			tableReleasesI;
	private TwoPanelsTable			tableReleasesF;
	private TwoPanelsTable			tablePreStrainsI;
	private TwoPanelsTable			tablePreStrainsF;
	
	private JComboBox				comboCS;
	
	private InternalInterfaceAttributes	intFrame;
	private int						w;
	private Container				container;
	private JTabbedPane				tabbedPane;
	private ResourceBundle			bundle;
	private LinkedList<Edge>		edgeList;
	private Combinable				combinable;
	private HalfEdgeDataStructure   dataStructure;
	private ArrayList<String>		leftList;
	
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
	public ElementAttributesDialog(InternalInterfaceAttributes parent, LinkedList<Edge> edgeList) {
		this.intFrame = parent;
		this.edgeList = edgeList;
		this.combinable = intFrame.getCombinable();
		this.dataStructure = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 740;
		this.leftList = combinable.getAnalysisModelDOFLabels().getPointValue();
		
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
		tabbedPane.add("Cross Section", getTabCSMat());
		tabbedPane.add("Temperature Changes", getTabTempChanges());
		tabbedPane.add("Releases", getTabReleases());
		tabbedPane.add("Pre-Strains", getTabPreStrains());
		tabbedPane.add("Initial Equivalent Nodal Forces", getTabIniEq());
		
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
		panelCSMat.setLayout(new BoxLayout(panelCSMat, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelCSMat, new Dimension(w, 190));
		ArrayList<String> idDegenerationsList = combinable.getDegenerationsKeys();
		Dimension dimComboBox = new Dimension(250, 25);
		
		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SectionI.gif"));
		panelCSMat.add(getImagePanel(img));
		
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
	 * Return the tab TempChanges. 
	 * @return panelTempChanges
	 */
	private JPanel getTabTempChanges() {
		JPanel panelTempChanges = new JPanel();
		panelTempChanges.setLayout(new BoxLayout(panelTempChanges, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelTempChanges, new Dimension(w, 220));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelTempChanges.add(getImagePanel(img));
		
		return panelTempChanges;
	}

// ****************************************************************************
	
	/** 
	 * Return the tab Releases. 
	 * @return panelReleases
	 */
	private JPanel getTabReleases() {
		JPanel panelReleases = new JPanel();
		panelReleases.setLayout(new BoxLayout(panelReleases, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelReleases, new Dimension(w, 220));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelReleases.add(getImagePanel(img));
		
		tableReleasesI = new TwoPanelsTable(panelReleases, leftList, TwoPanelsTable.COMPONENT_JCHECKBOX);
		tableReleasesI.setHeader("Release Direction", "Value (Initial Node)");
		tableReleasesI.setColors(Color.BLACK, Color.GREEN);
		tableReleasesI.enable();
		
		for (int i = 0; i < leftList.size(); i++) {
			try {
				if ((Boolean) dataStructure.getVertex(edgeList.get(0).getId()).getValue("RELEASE-" + leftList.get(i) + "-I")) {
					tableReleasesI.setComponentValue(i, true);
				} else {
					tableReleasesI.setComponentValue(i, false);
				}
			} catch (NullPointerException e) {
				tableReleasesI.setComponentValue(i, false);
			}
		}
		
		tableReleasesF = new TwoPanelsTable(panelReleases, leftList, TwoPanelsTable.COMPONENT_JCHECKBOX);
		tableReleasesF.setHeader("Release Direction", "Value (Final Node)");
		tableReleasesF.setColors(Color.BLACK, Color.GREEN);
		tableReleasesF.enable();
		
		for (int i = 0; i < leftList.size(); i++) {
			try {
				if ((Boolean) dataStructure.getVertex(edgeList.get(0).getId()).getValue("RELEASE-" + leftList.get(i) + "-F")) {
					tableReleasesF.setComponentValue(i, true);
				} else {
					tableReleasesF.setComponentValue(i, false);
				}
			} catch (NullPointerException e) {
				tableReleasesF.setComponentValue(i, false);
			}
		}
		
		return panelReleases;
	}

// ****************************************************************************

	/** 
	 * Return the TabPreStrains.
	 * @return panelPreStrains
	 */
	private JPanel getTabPreStrains() {
		JPanel panelPreStrains = new JPanel();
		panelPreStrains.setLayout(new BoxLayout(panelPreStrains, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelPreStrains, new Dimension(w, 220));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelPreStrains.add(getImagePanel(img));
		
		tablePreStrainsI = new TwoPanelsTable(panelPreStrains, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD);
		tablePreStrainsI.setHeader("Pre Strain Direction", "Value (Initial Node)");
		tablePreStrainsI.setColors(Color.BLACK, Color.GREEN);
		tablePreStrainsI.enable();
		
		for (int i = 0; i < leftList.size(); i++) {
			if (!(dataStructure.getVertex(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-I") + "").equals("null")) {
				tablePreStrainsI.setComponentValue(i, (dataStructure.getVertex(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-I")));
			} else {
				tablePreStrainsI.setComponentValue(i, "0.0");
			}
		}
		
		tablePreStrainsF = new TwoPanelsTable(panelPreStrains, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD);
		tablePreStrainsF.setHeader("Pre Strain Direction", "Value (Final Node)");
		tablePreStrainsF.setColors(Color.BLACK, Color.GREEN);
		tablePreStrainsF.enable();
		
		for (int i = 0; i < leftList.size(); i++) {
			if (!(dataStructure.getVertex(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-F") + "").equals("null")) {
				tablePreStrainsF.setComponentValue(i, (dataStructure.getVertex(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-F")));
			} else {
				tablePreStrainsF.setComponentValue(i, "0.0");
			}
		}
		
		return panelPreStrains;
	}

// ****************************************************************************

	/** 
	 * Return the tab IniEquivalentForces. 
	 * @return panelIniEq
	 */
	private JPanel getTabIniEq() {
		JPanel panelIniEq = new JPanel();
		panelIniEq.setLayout(new BoxLayout(panelIniEq, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelIniEq, new Dimension(w, 220));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelIniEq.add(getImagePanel(img));

		return panelIniEq;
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
			//try {
				for (int i = 0; i < edgeList.size(); i++) {
					String crossSectionName = (String) this.comboCS.getSelectedItem();
					if (!crossSectionName.equals("") && !crossSectionName.equals("< No cross sections to select! >")) {
						this.edgeList.get(i).setValue("DEGENERATION", crossSectionName);
					} else {
				//		throw new NullPointerException();
					}
					
					for (int j = 0; j < leftList.size(); j++) {
						Boolean valueRI = (Boolean) tableReleasesI.getComponentValue(j);
						this.edgeList.get(i).setValue("RELEASE-" + leftList.get(j) + "-I", valueRI);
						
						Boolean valueRF = (Boolean) tableReleasesF.getComponentValue(j);
						this.edgeList.get(i).setValue("RELEASE-" + leftList.get(j) + "-F", valueRF);
						
						Double valuePI = (Double) tablePreStrainsI.getComponentValue(j);
						this.edgeList.get(i).setValue("PRESTRAIN-" + leftList.get(j) + "-I", valuePI);
						
						Double valuePF = (Double) tablePreStrainsF.getComponentValue(j);
						this.edgeList.get(i).setValue("PRESTRAIN-" + leftList.get(j) + "-F", valuePF);
					}
					
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
				
				this.dispose();
				
		//	} catch (NullPointerException exc) {
			//	JOptionPane.showMessageDialog(this, "The cross section wasn't selected.", "Error Message", JOptionPane.ERROR_MESSAGE);
		//	} catch (NumberFormatException exc2) {
			//	JOptionPane.showMessageDialog(this, "Some values weren't correctly entered.", "Error Message", JOptionPane.ERROR_MESSAGE);
		//	}
			
		} else if (e.getSource() == btnCancel) {
			this.dispose();
		}
		
	}
	
//  ****************************************************************************
	
	/** {@inheritDoc} */
	public void stateChanged(ChangeEvent event) { }	

	/**
	 * @return the tabbedPane
	 */
	public JTabbedPane getTabbedPane() {
		return tabbedPane;
	}

}
