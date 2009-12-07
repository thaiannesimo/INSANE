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
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ThreePanelsTableLRR;
import br.ufmg.dees.insane.commons.view.TwoPanelsTable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.command.CreateNewLoadingCommand;

/**
 * This class represents a dialog to set node attributes.
 * @author Belem, Carlos & Cordeiro, Debora & Pitangueira, Roque
 * @since 5 August 2009
 */
public class ElementAttributesDialog extends JDialog implements ActionListener, ChangeListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private int						optionButton		= CANCEL_OPTION;
	
	private JButton					btnOk;
	private JButton					btnCancel;
	private JButton					btnNewLoadingTemp;
	private JButton					btnNewLoadingPS;
	private JButton					btnNewLoadingEN;
	private JButton					btnAccept;
	private JButton					btnModify;
	
	private TwoPanelsTable			tableTemperature;
	private ThreePanelsTableLRR		tableReleases;
	private ThreePanelsTableLRR		tablePreStrains;
	private ThreePanelsTableLRR		tableIniEq;
		
	private JComboBox				comboCS;
	private JComboBox               loadingsTemp;
	private JComboBox               loadingsPS;
	private JComboBox               loadingsEN;
	private JComboBox[]             loadingsArray;
	
	private InternalInterfaceAttributes	intFrame;
	private int						w;
	private Container				container;
	private JTabbedPane				tabbedPane;
	private ResourceBundle			bundle;
	private LinkedList<Edge>		edgeList;
	private Combinable				combinable;
	private HalfEdgeDataStructure   dataStructure;
	private ArrayList<String>		leftList;
	private ArrayList<String>		loadingsID;
	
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
		this.loadingsID = combinable.getLoadingsLabels();
		this.w = 600;
		this.leftList = combinable.getAnalysisModelDOFLabels().getPointValue();
		this.loadingsArray = new JComboBox[3];
		init();
		this.setDimensionComponent(this, new Dimension(w, 400));
		this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
		this.setResizable(false);
		this.setModal(false);
		this.validate();
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		tabbedPane = new JTabbedPane();
		this.setDimensionComponent(tabbedPane, new Dimension(480, 280));
		tabbedPane.add("Cross Section", getTabCS());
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
	 * Return the tab Cross Section. 
	 * @return panelCSMat
	 */
	private JPanel getTabCS() {
		JPanel panelCS = new JPanel();
		panelCS.setLayout(new BoxLayout(panelCS, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelCS, new Dimension(w, 190));
		ArrayList<String> idDegenerationsList = combinable.getDegenerationsKeys();
		Dimension dimComboBox = new Dimension(250, 25);
		
		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SectionI.gif"));
		panelCS.add(getImagePanel(img));
		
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
		
		panelCS.add(panelC1);
		panelCS.add(panelC2);

		return panelCS;
	}

// ****************************************************************************

	/** 
	 * Return the tab TempChanges. 
	 * @return panelTempChanges
	 */
	private JPanel getTabTempChanges() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		
		JPanel panelTempChanges = new JPanel();
		panelTempChanges.setLayout(new BoxLayout(panelTempChanges, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelTempChanges, new Dimension(w, 220));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelTempChanges.add(getImagePanel(img));
		
		ArrayList<String> list = new ArrayList<String>();
		list.add("Ts");
		list.add("Tm");
		list.add("Ti");
		
		tableTemperature = new TwoPanelsTable(panelTempChanges, leftList, TwoPanelsTable.COMPONENT_JTEXTFIELD);
		tableTemperature.setHeader("Temperature Position", "Value");
		tableTemperature.setColors(Color.BLACK, Color.GREEN);
		tableTemperature.enable();

		if ((dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-S") + "").equals("null")) {
			tableTemperature.setComponentValue(0, "0.0");
		} else {
			tableTemperature.setComponentValue(0, (dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-S")));
		}
		
		if ((dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-M") + "").equals("null")) {
			tableTemperature.setComponentValue(1, "0.0");
		} else {
			tableTemperature.setComponentValue(1, (dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-M")));
		}
		
		if ((dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-I") + "").equals("null")) {
			tableTemperature.setComponentValue(2, "0.0");
		} else {
			tableTemperature.setComponentValue(2, (dataStructure.getEdge(edgeList.get(0).getId()).getValue("TEMPERATURE-I")));
		}
		
		panel.add(getLoadingTempPanel());
		panel.add(panelTempChanges);
		panel.add(getPanelAcceptModify());
		
		return panel;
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
		
		tableReleases = new ThreePanelsTableLRR(panelReleases, leftList, ThreePanelsTableLRR.COMPONENT_JCHECKBOX);
		tableReleases.setHeader("Release Direction", "Value (Initial)", "Value (Final)");
		tableReleases.setColors(Color.BLACK, Color.GREEN);
		tableReleases.enable();
		
		for (int i = 0; i < leftList.size(); i++) {
			try {
				if ((Boolean) dataStructure.getEdge(edgeList.get(0).getId()).getValue("RELEASE-" + leftList.get(i) + "-I")) {
					tableReleases.setComponentValue(i, 1, true);
				} else {
					tableReleases.setComponentValue(i, 1, false);
				}
			} catch (NullPointerException e) {
				tableReleases.setComponentValue(i, 1, false);
			}
		}

		for (int i = 0; i < leftList.size(); i++) {
			try {
				if ((Boolean) dataStructure.getEdge(edgeList.get(0).getId()).getValue("RELEASE-" + leftList.get(i) + "-F")) {
					tableReleases.setComponentValue(i, 2, true);
				} else {
					tableReleases.setComponentValue(i, 2, false);
				}
			} catch (NullPointerException e) {
				tableReleases.setComponentValue(i, 2, false);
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
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		
		JPanel panelPreStrains = new JPanel();
		panelPreStrains.setLayout(new BoxLayout(panelPreStrains, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelPreStrains, new Dimension(w, 220));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelPreStrains.add(getImagePanel(img));
		
		tablePreStrains = new ThreePanelsTableLRR(panelPreStrains, leftList, ThreePanelsTableLRR.COMPONENT_JTEXTFIELD);
		tablePreStrains.setHeader("Pre Strain Direction", "Value (Initial)", "Value (Final)");
		tablePreStrains.setColors(Color.BLACK, Color.GREEN);
		tablePreStrains.enable();

		for (int i = 0; i < leftList.size(); i++) {
			if (!(dataStructure.getEdge(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-I") + "").equals("null")) {
				tablePreStrains.setComponentValue(i, 1, (dataStructure.getVertex(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-I")));
			} else {
				tablePreStrains.setComponentValue(i, 1, "0.0");
			}
		}

		for (int i = 0; i < leftList.size(); i++) {
			if (!(dataStructure.getEdge(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-F") + "").equals("null")) {
				tablePreStrains.setComponentValue(i, 2, (dataStructure.getVertex(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-F")));
			} else {
				tablePreStrains.setComponentValue(i, 2, "0.0");
			}
		}
		
		panel.add(getLoadingPSPanel());
		panel.add(panelPreStrains);
		panel.add(getPanelAcceptModify());
		
		return panel;
	}

// ****************************************************************************

	/** 
	 * Return the tab IniEquivalentForces. 
	 * @return panelIniEq
	 */
	private JPanel getTabIniEq() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));		
		
		JPanel panelIniEq = new JPanel();
		panelIniEq.setLayout(new BoxLayout(panelIniEq, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelIniEq, new Dimension(w, 220));
		
		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelIniEq.add(getImagePanel(img));
		
		tableIniEq = new ThreePanelsTableLRR(panelIniEq, leftList, ThreePanelsTableLRR.COMPONENT_JTEXTFIELD);
		tableIniEq.setHeader("Initial Equivalent Loads", "Value (Initial)", "Value (Final)");
		tableIniEq.setColors(Color.BLACK, Color.GREEN);
		tableIniEq.enable();

		for (int i = 0; i < leftList.size(); i++) {
//			if (!(dataStructure.getEdge(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-I") + "").equals("null")) {
//				tableIniEq.setComponentValue(i, 1, (dataStructure.getVertex(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-I")));
//			} else {
				tableIniEq.setComponentValue(i, 1, "0.0");
//			}
		}

		for (int i = 0; i < leftList.size(); i++) {
//			if (!(dataStructure.getEdge(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-F") + "").equals("null")) {
//				tableIniEq.setComponentValue(i, 2, (dataStructure.getVertex(edgeList.get(0).getId()).getValue("PRESTRAIN-" + leftList.get(i) + "-F")));
//			} else {
				tableIniEq.setComponentValue(i, 2, "0.0");
//			}
		}
		
		
		panel.add(getLoadingENPanel());
		panel.add(panelIniEq);
		panel.add(getPanelAcceptModify());

		return panel;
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
	
	/**
	 * Returns the panel buttons.
	 * @return panelButtons
	 */
	private JPanel getPanelAcceptModify() {
		btnAccept = new JButton("Accept");
		this.setDimensionComponent(btnAccept, dimButtons);
		btnAccept.addActionListener(this);
		btnAccept.setEnabled(false);
		
		btnModify = new JButton("Modify");
		this.setDimensionComponent(btnModify, dimButtons);
		btnAccept.setEnabled(false);
		btnModify.addActionListener(this);

		JPanel panelAcceptModify = new JPanel();
		this.setDimensionComponent(panelAcceptModify, new Dimension(w, 35));
		panelAcceptModify.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

		panelAcceptModify.add(btnAccept);
		panelAcceptModify.add(btnModify);

		return panelAcceptModify;
	}
	
	/**
     * Returns the loading panel.
     * @return elemAnalysisPanel
     */
    private JPanel getLoadingTempPanel() {
        
    	Dimension dimLoadingPanel  = new Dimension(w, 60);
    	    	
    	JPanel loadingPanel = new JPanel();
    	loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	loadingPanel.setBorder(BorderFactory.createTitledBorder("Choose the current Loading"));
    	this.setDimensionComponent(loadingPanel, dimLoadingPanel);
    	  		
  		Dimension dimComboBox = new Dimension(180, 25);
  		loadingsTemp = new JComboBox();
		this.setDimensionComponent(loadingsTemp, dimComboBox);

		for (int i = 0; i < loadingsID.size(); i++) {
			loadingsTemp.addItem(loadingsID.get(i));
		}
		
		if (loadingsID.size() != 0) {
			loadingsTemp.setSelectedIndex(0);
		}		
		loadingsArray[0] = loadingsTemp;
		
		loadingsTemp.addActionListener(this);

	
		btnNewLoadingTemp = new JButton("New");
		this.setDimensionComponent(btnNewLoadingTemp, dimButtons);
		btnNewLoadingTemp.addActionListener(new ActionListener() {
			
			public void actionPerformed(ActionEvent e) {
				Command cmd = new CreateNewLoadingCommand(intFrame, loadingsArray);
				cmd.execute();				
			}
		});
		
		
		loadingPanel.add(loadingsTemp);
		loadingPanel.add(btnNewLoadingTemp);
		
	    return loadingPanel;
    } 	
    
	/**
     * Returns the loading panel.
     * @return elemAnalysisPanel
     */
    private JPanel getLoadingPSPanel() {
        
    	Dimension dimLoadingPanel  = new Dimension(w, 60);
    	    	
    	JPanel loadingPanel = new JPanel();
    	loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	loadingPanel.setBorder(BorderFactory.createTitledBorder("Choose the current Loading"));
    	this.setDimensionComponent(loadingPanel, dimLoadingPanel);
    	  		
  		Dimension dimComboBox = new Dimension(180, 25);
  		loadingsPS = new JComboBox();
		this.setDimensionComponent(loadingsPS, dimComboBox);

		for (int i = 0; i < loadingsID.size(); i++) {
			loadingsPS.addItem(loadingsID.get(i));
		}
		
		if (loadingsID.size() != 0) {
			loadingsPS.setSelectedIndex(0);
		}		
		loadingsArray[1] = loadingsPS;
		loadingsPS.addActionListener(this);
	
		btnNewLoadingPS = new JButton("New");
		this.setDimensionComponent(btnNewLoadingTemp, dimButtons);
		btnNewLoadingPS.addActionListener(new ActionListener() {
			
			public void actionPerformed(ActionEvent e) {
				Command cmd = new CreateNewLoadingCommand(intFrame, loadingsArray);
				cmd.execute();				
			}
		});		
		
		loadingPanel.add(loadingsPS);
		loadingPanel.add(btnNewLoadingPS);
		
	    return loadingPanel;
    } 	
    
	/**
     * Returns the loading panel.
     * @return elemAnalysisPanel
     */
    private JPanel getLoadingENPanel() {
        
    	Dimension dimLoadingPanel  = new Dimension(w, 60);
    
    	JPanel loadingPanel = new JPanel();
    	loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	loadingPanel.setBorder(BorderFactory.createTitledBorder("Choose the current Loading"));
    	this.setDimensionComponent(loadingPanel, dimLoadingPanel);
    	  		
  		Dimension dimComboBox = new Dimension(180, 25);
  		loadingsEN = new JComboBox();
		this.setDimensionComponent(loadingsEN, dimComboBox);

		for (int i = 0; i < loadingsID.size(); i++) {
			loadingsEN.addItem(loadingsID.get(i));
		}
		
		if (loadingsID.size() != 0) {
			loadingsEN.setSelectedIndex(0);
		}	
		loadingsArray[2] = loadingsEN;
		loadingsEN.addActionListener(this);
		
	
		btnNewLoadingEN = new JButton("New");
		this.setDimensionComponent(btnNewLoadingEN, dimButtons);
		btnNewLoadingEN.addActionListener(new ActionListener() {
			
			public void actionPerformed(ActionEvent e) {
				Command cmd = new CreateNewLoadingCommand(intFrame, loadingsArray);
				cmd.execute();				
			}
		});		
		
		loadingPanel.add(loadingsEN);
		loadingPanel.add(btnNewLoadingEN);
		
	    return loadingPanel;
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
			try {
				for (int i = 0; i < edgeList.size(); i++) {
					String crossSectionName = (String) this.comboCS.getSelectedItem();
					if (!crossSectionName.equals("") && !crossSectionName.equals("< No cross sections to select! >")) {
						this.edgeList.get(i).setValue("DEGENERATION", crossSectionName);
					} else {
						//throw new NullPointerException();
					}

					for (int j = 0; j < leftList.size(); j++) {
						Boolean valueRI = (Boolean) tableReleases.getComponentValue(j, 1);
						this.edgeList.get(i).setValue("RELEASE-" + leftList.get(j) + "-I", valueRI);
						
						Boolean valueRF = (Boolean) tableReleases.getComponentValue(j, 2);
						this.edgeList.get(i).setValue("RELEASE-" + leftList.get(j) + "-F", valueRF);

						// for each Loading {
						
						//HashMap<String, Double> map1 = new HashMap<String, Double>();
						//HashMap<String, HashMap<String, Double>> map2 = new HashMap<String, HashMap<String, Double>>();
						
						Double valuePI = (Double) tablePreStrains.getComponentValue(j, 1);
						this.edgeList.get(i).setValue("PRESTRAIN-" + leftList.get(j) + "-I", valuePI);
						
						Double valuePF = (Double) tablePreStrains.getComponentValue(j, 2);
						this.edgeList.get(i).setValue("PRESTRAIN-" + leftList.get(j) + "-F", valuePF);
						
						Double valueII = (Double) tableIniEq.getComponentValue(j, 1);
						this.edgeList.get(i).setValue("INIEQ-" + leftList.get(j) + "-I", valueII);
						
						Double valueIF = (Double) tableIniEq.getComponentValue(j, 2);
						this.edgeList.get(i).setValue("INIEQ-" + leftList.get(j) + "-F", valueIF);
						
						// } end of for
					}
					
					// for each Loading {
					
					Double valueTS = (Double) tableTemperature.getComponentValue(0);
					this.edgeList.get(i).setValue("TEMPERATURE-S", valueTS);
					
					Double valueTM = (Double) tableTemperature.getComponentValue(1);
					this.edgeList.get(i).setValue("TEMPERATURE-M", valueTM);
					
					Double valueTI = (Double) tableTemperature.getComponentValue(2);
					this.edgeList.get(i).setValue("TEMPERATURE-I", valueTI);
					
					// } end of for
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
				
				this.dispose();
				
			//} catch (NullPointerException exc) {
				//JOptionPane.showMessageDialog(this, "The cross section wasn't selected.", "Error Message", JOptionPane.ERROR_MESSAGE);
			} catch (NumberFormatException exc2) {
				JOptionPane.showMessageDialog(this, "Some values weren't correctly entered.", "Error Message", JOptionPane.ERROR_MESSAGE);
			}
			
		} else if (e.getSource() == btnCancel) {
			this.dispose();
		} else if ((e.getSource() == loadingsEN)) {
			
						
		} else if ((e.getSource() == loadingsPS)) {
			
			
		} else if ((e.getSource() == loadingsTemp)) {
				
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
