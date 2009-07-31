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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceMeshJOGL;

/**
 * An abstract class extending JDialog representing a dialog on screen.
 * @author Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @see gui.Interface
 * @since April 2004
 * @version 09/05/2008
 */
public class ChooseAnalysisModelDialog extends JDialog implements ActionListener { 

	private static final long			serialVersionUID = 1L;
	public static final int				OK_OPTION = 0;
    public static final int 			CANCEL_OPTION = 1;
    private int 						optionButton = CANCEL_OPTION;
    private JButton 					btnOk, btnCancel;
    private Container 					container;
	private InternalInterfaceMeshJOGL	intFrame;
	private InsaneInterface				frame;
	private String						gAnModelChoosed;
	private ResourceBundle				bundle;
	private final int 					w;
	private ArrayList<Face>				framedElemList, planeElemList;
	private JList 						groupList, anModelList;
	private Combinable					combinable;
	

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public ChooseAnalysisModelDialog(InternalInterfaceMeshJOGL parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.combinable = frame.getCombinable();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 450;
    	this.init();
    	this.setDimensionComponent(this, new Dimension(w, 390));
    	this.setLocationRelativeTo(frame); 
    	this.setResizable(false);
        this.setModal(true);
        this.validate();
	}
	
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init() {    	

    	this.setTitle(bundle.getString("dlgAnalysis_msg0"));
    	
    	this.makeFrameElemList();
    	this.makePlaneElemList();
    	
        container = getContentPane();
        container.add(BorderLayout.NORTH, getAnalysisGroupPanel());
        container.add(BorderLayout.CENTER, getAnalysisTypePanel());
        container.add(BorderLayout.SOUTH, getPanelButtons());
    }
    
//  ****************************************************************************
    
    /** 
     * Returns the loading column 1 panel.
     * @return loadingColumn1Panel
     */
    @SuppressWarnings("static-access")
	private JPanel getAnalysisGroupPanel() {
    	Dimension dimGroupPanel     = new Dimension(w, 120);
    	Dimension dimScrollPanel    = new Dimension(w - 20, 90);
    	
    	JPanel anGroupPanel = new JPanel();
    	anGroupPanel.setLayout(new BoxLayout(anGroupPanel, BoxLayout.Y_AXIS));
    	anGroupPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg201")));
  		this.setDimensionComponent(anGroupPanel, dimGroupPanel);
  		
  		//----------------------------------------------------------------------
  		String[] analysisTypeOptions = null;
  		analysisTypeOptions = combinable.getInstanciables();

  		groupList = new JList(analysisTypeOptions);
  		groupList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  		groupList.setSelectedIndex(0);
  		groupList.setVisibleRowCount(6);
  		groupList.setFixedCellHeight(20);
  		groupList.setAutoscrolls(true);
  		groupList.setForeground(Color.green);
  		groupList.setBackground(Color.black);
  		groupList.addListSelectionListener(
                new ListSelectionListener() {
             	   public void valueChanged(ListSelectionEvent e) {
             		  updateAnalysisModelList();
 					}
 				});

  		JScrollPane scrollPanel = new JScrollPane(groupList);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);

  		anGroupPanel.add(scrollPanel);
  		
  		return anGroupPanel;
    }  	
    
//  ****************************************************************************
    
    /** 
     * Returns the loading column 1 panel.
     * @return loadingColumn1Panel
     */
    private JPanel getAnalysisTypePanel() {
    	Dimension dimAnalysisPanel  = new Dimension(w, 190);
    	Dimension dimScrollPanel    = new Dimension(w - 20, 170);
    	
    	JPanel anTypePanel = new JPanel();
    	anTypePanel.setLayout(new BoxLayout(anTypePanel, BoxLayout.Y_AXIS));
    	anTypePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg301")));
  		this.setDimensionComponent(anTypePanel, dimAnalysisPanel);
  		
  		//----------------------------------------------------------------------
  		
  		anModelList = new JList();
  		anModelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  		anModelList.setSelectedIndex(0);
  		anModelList.setVisibleRowCount(6);
  		anModelList.setFixedCellHeight(20);
  		anModelList.setAutoscrolls(true);
  		anModelList.setForeground(Color.green);
  		anModelList.setBackground(Color.black);
  		this.updateAnalysisModelList();

  		JScrollPane scrollPanel = new JScrollPane(anModelList);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);

  		anTypePanel.add(scrollPanel);
  		
  		return anTypePanel;
    }  	
    
//  ****************************************************************************
    
    /**
     *  Updates the analysis model list component.
     */
    @SuppressWarnings("static-access")
	private void updateAnalysisModelList() {
    	String anTypeId = (String) groupList.getSelectedValue();
    	String[] anModelOptions = null;
    	
    	if (anTypeId.equals("Framed Static Linear Analysis")) {
    		anModelOptions = combinable.getInstance(anTypeId).getAnalysisModelTypes();
    	} else {
    		anModelOptions = new String[0];
    	}
    	
		anModelList.setListData(anModelOptions);
		anModelList.setSelectedIndex(0);
		anModelList.repaint();
    }
    
//  ****************************************************************************    
    
    /**
     * @return panelButtons
     */
    private JPanel getPanelButtons() {
    	Dimension dimButtons = new Dimension(100, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));
        
        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);
        
        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
       
        panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        
    	return panelButtons;
    }   
 	
// ****************************************************************************
    
    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent e) {
		
    	if (e.getSource() == btnOk) {
    		
    		if (this.verifyFramedModel()) {
    			this.optionButton = OK_OPTION;
    			this.setVisible(false);
    			this.dispose(); 
    		} else {
    			this.optionButton = CANCEL_OPTION;
    			this.setVisible(true);
    		}
   	
    	} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
			this.dispose();
		} 
	}
    
// ****************************************************************************
    
    /**
     * Verifies if the framed model has plane elements.
     * @return validModel
     */
    private Boolean verifyFramedModel() {
    	String anTypeId = (String) groupList.getSelectedValue();

		gAnModelChoosed  = (String) anModelList.getSelectedValue();
		
    	boolean validModel = true;

    	if ((anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg202")))    //  Framed elements
    	 || (anTypeId.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg206")))) { //  Unidimensional
			validModel = false;
			
			String msg = bundle.getString("dlgAnalysis_msg99") + gAnModelChoosed
					   + bundle.getString("dlgAnalysis_msg100")
					   + bundle.getString("dlgAnalysis_msg102");
			this.showMessage(msg);
    	}
    	
		return validModel;
    }
    
// ****************************************************************************
    
	/**
	 * Shows a message.
	 * @param msg A string.
	 */
	private void showMessage(String msg) {
		frame.getStatusBar().addText(msg);
		JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
	}
	
// ****************************************************************************	
	
	/**
	 * Gets the number of plane elements at the MeshModel.
	 */
	private void makePlaneElemList() {
		String faceType = "";
		HalfEdgeDataStructure meshModel = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure();
		PlanarSubdivision plnSub = meshModel.getPlanarSubdivision();
    	planeElemList  = new ArrayList<Face>();
		
    	ListIterator<Face> itr = plnSub.getFaceList().listIterator();
		while (itr.hasNext()) {
			Face face = itr.next();
			faceType = (String) face.getValue("FACETYPE");
			if (faceType.equals("AREA")) {
				planeElemList.add(face);
			}
		}
	}

// ****************************************************************************	
	
	/**
	 * Gets the number of plane elements at the MeshModel.
	 */
	private void makeFrameElemList() {
		String faceType = "";
		HalfEdgeDataStructure meshModel = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure();
		PlanarSubdivision plnSub = meshModel.getPlanarSubdivision();
    	framedElemList = new ArrayList<Face>();
		
		ListIterator<Face> itr = plnSub.getFaceList().listIterator();
		while (itr.hasNext()) {
			Face face = itr.next();
			faceType = (String) face.getValue("FACETYPE");
			if (faceType.equals("L2") || faceType.equals("L3") || faceType.equals("L4")) {
		    	framedElemList.add(face);
			}
		}
	}	
	
// ****************************************************************************
	
    /** 
     * Returns the option_button.
     * @return option_Button
     */
    public int getOptionButton() {
    	return this.optionButton;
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
	 * Returns a string to identifies the analysis type.
	 * @return the globalAnModelType
	 */
	public String getAnalysisTypeId() {
		return gAnModelChoosed;
	}  

//  ****************************************************************************
}
