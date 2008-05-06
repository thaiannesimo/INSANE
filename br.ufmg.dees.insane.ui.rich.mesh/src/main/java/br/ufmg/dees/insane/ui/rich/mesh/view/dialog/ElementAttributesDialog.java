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
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * This is a dialog to set element attributes.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 27/11/2007
 * @version 03/05/2008
 */
public class ElementAttributesDialog extends JDialog implements ActionListener {
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int optionButton = CANCEL_OPTION;
    private JButton btnCancel, btnOk, btnMaterial, btnSection;
    private InternalInterfaceMesh intFrame;
	private JComboBox cmbSectionList;
	private JComboBox cmbIntegration;
	private JComboBox cmbElemAnalysis;
	private ResourceBundle bundle;
	private MeshPrepModel meshModel;
	private ArrayList<Face> elemList;
	private Face firstElem;
	private int w, h;
	private Container container;
	private JTextField txtfMaterial, txtfConstModel;
	private JTextField txtfProblemDriver = new JTextField();
	private AnalysisModel globalAnModel;
	private String problemDriver;
	private String elementType;
	private String elementShape;
	
//  ****************************************************************************
	
	
	/**
	 * The default constructor.
	 * @param parent the active InternalInterfaceMesh.
	 * @param elementList the ArrayList of selected elements.
	 */
	public ElementAttributesDialog(InternalInterfaceMesh parent, ArrayList<Face> elementList) 
	{
		this.intFrame = parent;
		this.elemList = elementList;
		this.firstElem = elementList.get(0);
		this.meshModel = intFrame.getController().getMeshModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 450;
    	this.h = 435;
    	init();
    	this.setTitle(bundle.getString("cmdElemAttributes_msg0"));
    	this.setDimensionComponent(this, new Dimension(w, h));
    	this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner()); 
    	this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setVisible(true);
	}
	
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init() {
    	problemDriver = "";
    	elementType = "";
    	elementShape = "";
    	
        container = getContentPane();
        container.add(BorderLayout.NORTH, getMainPanel());
        container.add(BorderLayout.SOUTH, getPanelButtons());
    }
	
//  ****************************************************************************  
    
    /**
     * Gets the main panel.
     * @return mainPanel
     */
    private JPanel getMainPanel() {
        
    	JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    this.setDimensionComponent(mainPanel, new Dimension(w, h - 70));
	    
	    mainPanel.add(getSectionTypePanel());
	    mainPanel.add(getIntegrationPanel());
	    mainPanel.add(getSectionMaterialPanel());
	    mainPanel.add(getConstitutiveModelPanel());
	    mainPanel.add(getElemAnalysisPanel());
	    mainPanel.add(getProblemDriverPanel());
	    
	    this.updateFields();
	    
	    return mainPanel;
    }
    
//  ****************************************************************************
    
    /**
     * Returns the section type panel.
     * @return sectionTypePanel
     */
    private JPanel getSectionTypePanel() {
    	
    	Dimension dimSectionPanel   = new Dimension(w, 55);
    	Dimension dimComboBox       = new Dimension(w - 20, 25);
    	
        JPanel sectionTypePanel = new JPanel();
        sectionTypePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        sectionTypePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdElemAttributes_msg5")));
  		this.setDimensionComponent(sectionTypePanel, dimSectionPanel);
  		
    	cmbSectionList = new JComboBox();
		cmbSectionList.addItem(bundle.getString("dlgCrossSec_msg26")); // Nenhuma
    	
		for (int i = 0; i < meshModel.getSectionsList().size(); i++) {
    		cmbSectionList.addItem(meshModel.getSectionsList().get(i).getLabel());
    	}
    	cmbSectionList.addActionListener(this);
		this.setDimensionComponent(cmbSectionList, dimComboBox);
  		
		sectionTypePanel.add(cmbSectionList);
		
	    return sectionTypePanel;
    }
    
//  ****************************************************************************
    
    /**
     * Returns the section material panel.
     * @return materialPanel
     */
    private JPanel getSectionMaterialPanel() {
    	
    	Dimension dimMaterialPanel   = new Dimension(w, 55);
    	Dimension dimTxtf            = new Dimension(w - 20, 25);
    	
        JPanel materialPanel = new JPanel();
        materialPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        materialPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdElemAttributes_msg6")));
  		this.setDimensionComponent(materialPanel, dimMaterialPanel);
	    
  		txtfMaterial = new JTextField("");
  		txtfMaterial.setEditable(false);
  		this.setDimensionComponent(txtfMaterial, dimTxtf);
  		
  		materialPanel.add(txtfMaterial);
  		
  		return materialPanel;
    }
    
//  ****************************************************************************
    
    /**
     * Returns the analysis model panel.
     * @return elemAnalysisPanel
     */
    private JPanel getConstitutiveModelPanel() {
        
    	Dimension dimConstPanel  = new Dimension(w, 55);
    	Dimension dimTxtf        = new Dimension(w - 20, 25);
    	
    	JPanel elemConstModelPanel = new JPanel();
    	elemConstModelPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	elemConstModelPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdElemAttributes_msg10")));
    	this.setDimensionComponent(elemConstModelPanel, dimConstPanel);

    	txtfConstModel = new JTextField("");
    	txtfConstModel.setEditable(false);
  		this.setDimensionComponent(txtfConstModel, dimTxtf);

		elemConstModelPanel.add(txtfConstModel);
        
	    return elemConstModelPanel;
    }    
    
//  ****************************************************************************
    
    /**
     * Returns the integration panel.
     * @return elemAnalysisPanel
     */
    private JPanel getIntegrationPanel() {
    	Dimension dimIntegrationPanel  = new Dimension(w, 55);
    	Dimension dimComboBox          = new Dimension(w - 20, 25);
    	
    	JPanel integrationPanel = new JPanel();
    	integrationPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	integrationPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdElemAttributes_msg15")));
    	this.setDimensionComponent(integrationPanel, dimIntegrationPanel);
    	
    	cmbIntegration = new JComboBox();
		this.setDimensionComponent(cmbIntegration, dimComboBox);
		cmbIntegration.addItem(bundle.getString("cmdElemAttributes_msg16")); // Automatic
		cmbIntegration.addItem(bundle.getString("cmdElemAttributes_msg17")); // Linear
		cmbIntegration.addItem(bundle.getString("cmdElemAttributes_msg18")); // Quadratic
		cmbIntegration.addItem(bundle.getString("cmdElemAttributes_msg19")); // Cubic
		cmbIntegration.addItem(bundle.getString("cmdElemAttributes_msg20")); // Quartic
		
		integrationPanel.add(cmbIntegration);
    	
    	return integrationPanel;
    }
    
    
//  ****************************************************************************
    
    /**
     * Returns the analysis model panel.
     * @return elemAnalysisPanel
     */
    private JPanel getElemAnalysisPanel() {
        
    	Dimension dimAnalysisPanel  = new Dimension(w, 90);

    	Dimension dimLinePanel      = new Dimension(w - 20, 30);
    	Dimension dimLbl            = new Dimension(70, 25);
    	Dimension dimTxtf           = new Dimension(350, 25);
    	Dimension dimComboBox       = new Dimension(350, 25);

    	globalAnModel = AnalysisModel.createInstance(meshModel.getGlobalAnModelId());

    	//......................................................................
    
    	JPanel elemAnalysisPanel = new JPanel();
    	elemAnalysisPanel.setLayout(new BoxLayout(elemAnalysisPanel, BoxLayout.Y_AXIS));
    	elemAnalysisPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdElemAttributes_msg7")));
    	this.setDimensionComponent(elemAnalysisPanel, dimAnalysisPanel);

    	//......................................................................
		
    	JPanel panelGlobalAn = new JPanel();
		this.setDimensionComponent(panelGlobalAn, dimLinePanel);
		panelGlobalAn.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
    	
 		JLabel lbl1 = new JLabel("Global");
 		this.setDimensionComponent(lbl1, dimLbl);

 		String infoTxt = meshModel.getGlobalAnModelId() + this.getDOFLabels(globalAnModel);
 		JTextField txtfGlobalAnModel = new JTextField(infoTxt);
  		txtfGlobalAnModel.setEditable(false);
  		this.setDimensionComponent(txtfGlobalAnModel, dimTxtf);
  		
  		panelGlobalAn.add(lbl1);
  		panelGlobalAn.add(txtfGlobalAnModel);
  		

    	//......................................................................
		
  		JPanel panelElemAn = new JPanel();
		this.setDimensionComponent(panelElemAn, dimLinePanel);
		panelElemAn.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
		
 		JLabel lbl2 = new JLabel(bundle.getString("cmdElemAttributes_msg4")); // Element
 		this.setDimensionComponent(lbl2, dimLbl);
 		
    	cmbElemAnalysis = new JComboBox();
    	this.setDimensionComponent(cmbElemAnalysis, dimComboBox);
    	cmbElemAnalysis.addActionListener(this);
    	
    	ArrayList<AnalysisModel> anModelList = new ArrayList<AnalysisModel>();
  		
    	ArrayList<AnalysisModel> anCombinables = AnalysisModel.getCombinables(globalAnModel);
  
  		ArrayList<String> anCombinablesId = new ArrayList<String>();
  		for (int i = 0; i < anCombinables.size(); i++) {
  			anCombinablesId.add(anCombinables.get(i).getLabel());
  		}
    	
  		if (meshModel.getCombinedElemType().equalsIgnoreCase("FRAMED")) {
  			ArrayList<AnalysisModel> anLines = AnalysisModel.getLines(); 
  			for (int i = 0; i < anLines.size(); i++) {
  				AnalysisModel anTemp = anLines.get(i);
  				if (anCombinablesId.contains(anTemp.getLabel())) {
  	  				anModelList.add(anTemp);
  				}
  			}
  			
  		} else if (meshModel.getCombinedElemType().equalsIgnoreCase("PLANE")) {
  			ArrayList<AnalysisModel> anPlanes = AnalysisModel.getPlanes(); 
  			for (int i = 0; i < anPlanes.size(); i++) {
  				AnalysisModel anTemp = anPlanes.get(i);
  				if (anCombinablesId.contains(anTemp.getLabel())) {
  	  				anModelList.add(anTemp);
  				}
  			}
  			
  		} else {
  			anModelList = anCombinables;
  		}

		for (int i = 0; i < anModelList.size(); i++) {
			AnalysisModel anModel = anModelList.get(i);
			String anId = anModel.getLabel();
	    	cmbElemAnalysis.addItem(anId + this.getDOFLabels(anModel));
    	}

		panelElemAn.add(lbl2);
		panelElemAn.add(cmbElemAnalysis);
		
		
		//......................................................................
		elemAnalysisPanel.add(panelGlobalAn);
		elemAnalysisPanel.add(panelElemAn);
        
	    return elemAnalysisPanel;
    } 
    
//  ****************************************************************************
    
    /**
     * Returns the Problem Driver Panel.
     * @return elemProblemDriverPanel
     */
    private JPanel getProblemDriverPanel() {
    	
    	Dimension dimPDriverPanel  = new Dimension(w, 55);
    	Dimension dimTxtf          = new Dimension(w - 20, 25);
    	
    	JPanel elemProblemDriverPanel = new JPanel();
    	elemProblemDriverPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	elemProblemDriverPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdElemAttributes_msg21")));
    	this.setDimensionComponent(elemProblemDriverPanel, dimPDriverPanel);
    	
    	String idProblemDriver = (String) firstElem.getValue("PROBLEMDRIVER");
    	txtfProblemDriver.setText(idProblemDriver);
    	txtfProblemDriver.setEditable(false);
  		this.setDimensionComponent(txtfProblemDriver, dimTxtf);
  		
  		elemProblemDriverPanel.add(txtfProblemDriver);
    	
	    return elemProblemDriverPanel;
    }
    
	
//  ****************************************************************************    
    
    /**
     * Returns the buttons panel.
     * @return panelButtons
     */
    private JPanel getPanelButtons() {
    	Dimension dimButtons = new Dimension(100, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 3));
        
        btnSection = new JButton(bundle.getString("dlgCrossSec_msg5") + "...");
        this.setDimensionComponent(btnSection, dimButtons);
        btnSection.addActionListener(this);
          
        btnMaterial = new JButton(bundle.getString("dlgMaterial_msg0") + "...");
        this.setDimensionComponent(btnMaterial, dimButtons);
        btnMaterial.addActionListener(this);

    	btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);
        getRootPane().setDefaultButton(btnOk);

        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
        
        panelButtons.add(btnSection);
        panelButtons.add(btnMaterial);
        panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        
    	return panelButtons;
    } 	    
    
//  ****************************************************************************
	
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent e) {
    	
    	if (e.getSource() == btnOk) { 
    		for (int i = 0; i < elemList.size(); i++) {
    			Face elem = elemList.get(i);
    			
    			String selected = (String) cmbElemAnalysis.getSelectedItem();
    			int pos = selected.indexOf("(");
    			String elemAnModelId = selected.substring(0, pos - 2);
    			
    			elem.setValue("ANALYSISMODEL", elemAnModelId);
    			elem.setValue("CROSSSECTION",  (String) cmbSectionList.getSelectedItem());
    			elem.setValue("INTEGRATION",   (String) cmbIntegration.getSelectedItem());
    			elem.setValue("CONSTMODEL",   txtfConstModel.getText());
    			
    			elem.setValue("PROBLEMDRIVER", problemDriver);
    			elem.setValue("ELEMENT", elementType);
    			
    			if (!elementShape.equalsIgnoreCase("NULL")) {
        			elem.setValue("SHAPE", elementShape);
    			}
    		}
    		
    		intFrame.setFemModel(null);
    		intFrame.updateMenuAndToolBarModel();
    		
    		this.optionButton = OK_OPTION;
    		this.setVisible(false);
    		this.dispose();
    		
    		
    	} else if (e.getSource() == cmbElemAnalysis) {
			String selected = (String) cmbElemAnalysis.getSelectedItem();
			int pos = selected.indexOf("(");
			String elemAnModelId = selected.substring(0, pos - 2);
    		
			this.initElementKeys(elemAnModelId);
    		this.txtfProblemDriver.setText(this.problemDriver);    		

    	} else if (e.getSource() == btnMaterial) {
    		new ModelMaterialListDialog(intFrame);
    		    	
    		
    	} else if (e.getSource() == btnSection) {
    		int currSection = cmbSectionList.getSelectedIndex();
    		
    		new ModelCrossSectionDialog(intFrame);
    		
    		cmbSectionList.removeAllItems();
    		cmbSectionList.addItem(bundle.getString("dlgCrossSec_msg26")); // Nenhuma
    		for (int i = 0; i < meshModel.getSectionsList().size(); i++) {
        		cmbSectionList.addItem(meshModel.getSectionsList().get(i).getLabel());
        	}    
    		int nItens = cmbSectionList.getItemCount() - 1;
    		if (currSection <= nItens) {
    			cmbSectionList.setSelectedIndex(currSection);
    		} else {
    			cmbSectionList.setSelectedIndex(0);
    		}
			String msg = bundle.getString("dlgCrossSec_msg28");
			JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
	
    	} else if (e.getSource() == cmbSectionList) {
    		MeshSection section = meshModel.getSection((String) cmbSectionList.getSelectedItem());
        	if (section != null) {
        		MeshMaterial matSection = section.getMaterial();
        		this.updateMaterialName(matSection);
        	} else {
        		txtfMaterial.setText(bundle.getString("dlgMaterial_msg15")); // None
        	}
        	
        	
    	} else {
    		this.optionButton = CANCEL_OPTION;
    		this.setVisible(false);
    		this.dispose();
    	} 
	}
    
//  ****************************************************************************
    
    /**
     * Initializes the variables: elementType, elementShape and problemDriver. 
     * @param elemAnModelId The String
     */
    private void initElementKeys(String elemAnModelId) {

		if (elemAnModelId.equalsIgnoreCase("Beam")) {
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
			
		} else if (elemAnModelId.equalsIgnoreCase("PlaneFrame")) {
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
		
		} else if (elemAnModelId.equalsIgnoreCase("PlaneTruss")) {
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
		
		} else if (elemAnModelId.equalsIgnoreCase("Grid")) {
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
		
		} else if (elemAnModelId.equalsIgnoreCase("SpaceFrame")) {
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
		
		} else if (elemAnModelId.equalsIgnoreCase("SpaceTruss")) {
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
		
		} else if ((elemAnModelId.equalsIgnoreCase("PlaneStress")) 
				|| (elemAnModelId.equalsIgnoreCase("PlaneStrain"))
				|| (elemAnModelId.equalsIgnoreCase("Axisymmetric"))) {
			elementType = "ParametricElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase("EulerSpaceFrame")) {
			elementType = "BarElement";
			elementShape = "HermiteL2";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase("TimoshenkoSpaceFrame")) {
			elementType = "BarElement";
			elementShape = "NULL"; // L2, L3 or L4
			problemDriver = "Parametric";
	
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg12"))) { // Reissner Mindlin Thick Plate
			elementType = "ParametricElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg13"))) { // Reissner Mindlin Thin Plate with Reduced Integration 
			elementType = "PlateRMRI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg14"))) { // Reissner Mindlin Thin Plate with Seletive Integration 
			elementType = "PlateRMSI";
			elementShape = "NULL";
			problemDriver = "ReissnerMindlinThinPlate";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg15"))) { // Reissner Mindlin Thin Plate with Substitutive Shear Strain 
			elementType = "PlateRMSSS";
			elementShape = "NULL";
			problemDriver = "RMThinPlateSubstituteShearStrain";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg16"))) { // Reissner Mindlin Heterosis Thin Plate
			elementType = "PlateRMH";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg17"))) { // Reissner Mindlin Heterosis Thin Plate with Reduced Integration
			elementType = "PlateRMHRI";
			elementShape = "NULL";
			problemDriver = "ReissnerMindlinThinPlate";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg18"))) { // Kirchhoff MZC Thin Plate
			elementType = "PlateKMZC_NI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg19"))) { // Kirchhoff MZC Thin Plate with Analytic Integration 
			elementType = "PlateKMZC_AI";
			elementShape = "NULL";
			problemDriver = "KirchhoffThinPlate";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg20"))) { // Kirchhoff BFS Thin Plate
			elementType = "PlateKBFS_NI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg21"))) { // Kirchhoff BFS Thin Plate with Analytic Integration 
			elementType = "PlateKBFS_AI";
			elementShape = "NULL";
			problemDriver = "KirchhoffThinPlate";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg22"))) { // Kirchhoff CKZ Thin Plate
			elementType = "PlateKCKZ_NI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg23"))) { // Kirchhoff CKZ Thin Plate with Analytic Integration 
			elementType = "PlateKCKZ_AI";
			elementShape = "NULL";
			problemDriver = "KirchhoffThinPlate";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg24"))) { // Kirchhoff Cowper Thin Plate
			elementType = "PlateKCowper_NI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg25"))) { // Kirchhoff Cowper Thin Plate with Analytic Integration 
			elementType = "PlateKCowper_AI";
			elementShape = "NULL";
			problemDriver = "KirchhoffThinPlate";
			
		} else if (elemAnModelId.equalsIgnoreCase("Line_1D")) {
			elementType = "BarElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase("Line_2D")) {
			elementType = "BarElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			
		} else if (elemAnModelId.equalsIgnoreCase("Line_3D")) {
			elementType = "BarElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
	
		} else if (elemAnModelId.equalsIgnoreCase("Solid")) {
			elementType = "SolidElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
						
		} else if ((elemAnModelId.equalsIgnoreCase("PolarPlaneStrain"))
				|| (elemAnModelId.equalsIgnoreCase("PolarPlaneStress"))) {
			elementType = "ParametricElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
		}
    }
    
    
//  ****************************************************************************
	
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
    
//  ****************************************************************************
    
    /** 
     * Returns the option_button.
     * @return option_Button
     */
    public int getOptionButton() {
    	return this.optionButton;
    }
    
//  ****************************************************************************
    
    /**
     * Updates the txtfMaterial component.
     * @param matSection the material of the section.
     */
    private void updateMaterialName(MeshMaterial matSection) {
  		if (matSection != null) {
  	  		txtfMaterial.setText(matSection.getLabel());
  	  		txtfConstModel.setText(matSection.getMatContitutiveModel());
  		} else {
  			txtfMaterial.setText(bundle.getString("cmdElemAttributes_msg8"));
  		}
    }
    
//  ****************************************************************************
    
    /**
     * Updates the fields of the dialog.
     */
    private void updateFields() {
    	
    	String sectionName = ((String) firstElem.getValue("CROSSSECTION"));
    	this.cmbSectionList.setSelectedItem(sectionName);
    	
    	MeshSection section = this.meshModel.getSection(sectionName);
    	if (section != null) {
    		MeshMaterial matSection = section.getMaterial();
    		this.updateMaterialName(matSection);
    	} else {
    		this.txtfMaterial.setText(bundle.getString("dlgMaterial_msg15")); // Nenhum
    	}
    	
    	String elIntegrationOrder = ((String) firstElem.getValue("INTEGRATION"));
    	if (elIntegrationOrder == null) {
    		this.cmbIntegration.setSelectedItem(bundle.getString("cmdElemAttributes_msg16"));
    	} else {
    		this.cmbIntegration.setSelectedItem(elIntegrationOrder);
    	}
  		
  		String elAnModelId = ((String) firstElem.getValue("ANALYSISMODEL"));
  		AnalysisModel anModel = AnalysisModel.createInstance(elAnModelId);
  		String current = elAnModelId + this.getDOFLabels(anModel);
  		this.cmbElemAnalysis.setSelectedItem(current);

  		String elConstModel = ((String) firstElem.getValue("CONSTMODEL"));
  		if (elConstModel != null) {
  			this.txtfConstModel.setText(elConstModel);
  		}
  		
		String elemAnModelId = (String) firstElem.getValue("ANALYSISMODEL");
		this.initElementKeys(elemAnModelId);
    }    
    
    
//  ****************************************************************************
    
    
    /**
     * Returns the DOFs of an Analysis Model.
     * @param anModel The Analysis Model 
     * @return dofLabels
     */
    private String getDOFLabels(AnalysisModel anModel) {
    	
 		String dofLabels = "  ( ";
 		StringPointValues dofsList = anModel.getDOFLabels();
 		for (int i = 0; i < dofsList.getSize(); i++) {
 			dofLabels += dofsList.getStringPointValue(i);
 			if (i < dofsList.getSize() - 1) {
 				dofLabels += ", ";
 			} else {
 				dofLabels += " )";
 			}
 		}
    	return dofLabels;
    }

//  ****************************************************************************
}
