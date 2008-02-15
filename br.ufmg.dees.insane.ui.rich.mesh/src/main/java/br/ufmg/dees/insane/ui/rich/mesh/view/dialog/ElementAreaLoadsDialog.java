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
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.Loading;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshElementLoad;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** This class represents a dialog to set area loads at elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 18/01/2008
 * @version 18/01/2008
 */
public class ElementAreaLoadsDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int	OK_OPTION = 0;
    public static final int CLOSE_OPTION = 1;
    private int optionButton = CLOSE_OPTION;
    private JButton btnOk, btnCancel, btnUpdate, btnClearLoads;
    private JButton btnAddPointLoad, btnRemovePointLoad;
    private JButton btnAddAreaLoad, btnRemoveAreaLoad;
    private JList loadingList, areaLoadList; 
	private JCheckBox chkCoords;
	private JComboBox cmbCoordsFontSize;
    private final InternalInterfaceMesh intFrame;
    private final int w;
    private Container container;
	private NumberFormat nf;
    private final ResourceBundle bundle;
	private final MeshPrepModel meshModel;
	private final Face firstElem;
	private final MeshPrepController controller;
	private final ArrayList<Face> elementList;
	private final String gAnalysisType;
	private int loadingIndex = 0;
	private int elemLoadIndex = 0;
	private int nPointLoads = 0;
    private JTable tablePointLoads;
    private DTableModel tableModel;
    private String[] columnName;
    private PrepViewState state;

//	****************************************************************************  	
    
    /**
     * The default constructor.
     * @param parent the current InternalInterfaceMesh
     * @param elementList an ArrayList with the selected elements.
     */
    public ElementAreaLoadsDialog(InternalInterfaceMesh parent, ArrayList<Face> elementList)
	{
    	this.intFrame = parent;
    	this.elementList = elementList;
    	this.firstElem = elementList.get(0);
    	this.state = (PrepViewState) this.intFrame.getView().getViewState();
    	this.meshModel = intFrame.getController().getMeshModel();
    	this.gAnalysisType = meshModel.getGlobalAnalysisModel();
    	this.controller = this.intFrame.getController();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 635;
    	init();
    	this.setDimensionComponent(this, new Dimension(w, 495));
    	this.setLocationRelativeTo(intFrame.getOwner()); 
    	this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setVisible(true);
	}
    
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init() {    	
        nf = NumberFormat.getNumberInstance(Locale.UK);
  		nf.setMaximumFractionDigits(3);
  		nf.setMinimumFractionDigits(3);

    	this.setTitle(bundle.getString("dlgElAreaLoads_msg0") + "  /  " 
    			+ bundle.getString("dlgAnalysis_msg0") + ":  " + gAnalysisType);
    	
    	// Building the table
 		Object[][] cells = new Object[0][10];
  		columnName = new String[10];
  		columnName[0] = "P";
  		columnName[1] = "x";
  		columnName[2] = "y";
  		columnName[3] = "z";
  		columnName[4] = "Fx";
  		columnName[5] = "Fy";
  		columnName[6] = "Fz";
  		columnName[7] = "Mx";
  		columnName[8] = "My";
  		columnName[9] = "Mz";
  		tableModel = new DTableModel(0, 10);
  		tableModel.setDataVector(cells, columnName);
  		tablePointLoads = new JTable(tableModel);
    	
    	// Building the dialog
        container = getContentPane();
        container.add(BorderLayout.SOUTH, getPanelButtons());
        container.add(BorderLayout.NORTH, getMainPanel());
        
        this.updateTable();
	} 
    
//  ****************************************************************************  
    
    /**
     * Gets the main panel.
     * @return mainPanel
     */
    private JPanel getMainPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    this.setDimensionComponent(mainPanel, new Dimension(w, 425));
	    
	    mainPanel.add(getLoadingPanel());
	    mainPanel.add(getLineLoadPanel());
	    mainPanel.add(getPointLoadsPanel());
	    mainPanel.add(getCoordsPanel());
	    return mainPanel;
    }
        
//  ****************************************************************************
    
    /** 
     * Return the loading panel.
     * @return loadingPanel
     */
    private JPanel getLoadingPanel() {    	
    	Dimension dimLoadingPanel  = new Dimension(w, 120);
    	
    	JPanel loadingPanel = new JPanel();
    	loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(loadingPanel, dimLoadingPanel);
  		
  		loadingPanel.add(getLoadingColumn2Panel());
  		loadingPanel.add(getLoadingColumn1Panel());
  		
    	return loadingPanel;
    }
 
//  ****************************************************************************
    
    /** 
     * Returns the loading column 1 panel.
     * @return loadingColumn1Panel
     */
    private JPanel getLoadingColumn1Panel() {
    	Dimension dimLoadingC1Panel1    = new Dimension(340, 120);
    	
    	Dimension dimLoadingC1Panel1a   = new Dimension(200, 90);
    	Dimension dimCombScrollPanel    = new Dimension(200, 90);
    	
    	Dimension dimLoadingC1Panel1b   = new Dimension(100, 90);
    	Dimension dimCombButtons        = new Dimension(100, 25);
    	
    	JPanel loadingColumn1Panel = new JPanel();
    	loadingColumn1Panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
    	loadingColumn1Panel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElAreaLoads_msg1")));
  		this.setDimensionComponent(loadingColumn1Panel, dimLoadingC1Panel1);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel loadingC1Panel1a = new JPanel();
    	loadingC1Panel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(loadingC1Panel1a, dimLoadingC1Panel1a);
    		
    	loadingList = new JList(updateLoadingList());
  		loadingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  		loadingList.setSelectedIndex(0);
  		loadingList.setVisibleRowCount(10);
  		loadingList.setFixedCellHeight(20);
  		loadingList.setAutoscrolls(true);
  		loadingList.addListSelectionListener(
                new ListSelectionListener() {
             	   public void valueChanged(ListSelectionEvent e) {
 						if (loadingList.getSelectedValues().length != 0) {
 							loadingIndex = loadingList.getSelectedIndex();
 							
 							areaLoadList.setListData(updateLineLoadList());
 							areaLoadList.repaint();
 							elemLoadIndex = 0;
 							areaLoadList.setSelectedIndex(0);
 							updateTable();
 						}
 					}
 				});

  		JScrollPane scrollPanel = new JScrollPane(loadingList);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimCombScrollPanel);

  		loadingC1Panel1a.add(scrollPanel);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel loadingC1Panel1b = new JPanel();
    	loadingC1Panel1b.setLayout(new BoxLayout(loadingC1Panel1b, BoxLayout.Y_AXIS));
  		this.setDimensionComponent(loadingC1Panel1b, dimLoadingC1Panel1b);
  		
    	btnAddAreaLoad = new JButton(bundle.getString("btnAdd"));
        this.setDimensionComponent(btnAddAreaLoad, dimCombButtons);
        btnAddAreaLoad.addActionListener(this);
        
    	btnRemoveAreaLoad = new JButton(bundle.getString("btnRemove"));
        this.setDimensionComponent(btnRemoveAreaLoad, dimCombButtons);
        btnRemoveAreaLoad.addActionListener(this);
 
        loadingC1Panel1b.add(btnAddAreaLoad);
        loadingC1Panel1b.add(this.includeSpace());
        loadingC1Panel1b.add(btnRemoveAreaLoad);
        
    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
    	
    	if (currentLoading.getElmAreaLoads().containsKey(firstElem.getId())) {
            if (currentLoading.getElmAreaLoads().get(firstElem.getId()).isEmpty()) {
	    		btnAddAreaLoad.setEnabled(true);
	            btnRemoveAreaLoad.setEnabled(false);
	    	} else {
	        	btnAddAreaLoad.setEnabled(true);
	        	btnRemoveAreaLoad.setEnabled(true);
	    	}
    	} else {
    		btnAddAreaLoad.setEnabled(true);
            btnRemoveAreaLoad.setEnabled(false);
    	}

  		//----------------------------------------------------------------------
  		
        loadingColumn1Panel.add(loadingC1Panel1a);
  		loadingColumn1Panel.add(loadingC1Panel1b);
    	
  		return loadingColumn1Panel;
    }
    
    
//  ****************************************************************************
   
    /**
     * @return loadingColumn2Panel
     */
    private JPanel getLoadingColumn2Panel() {   
    	Dimension dimPanel    = new Dimension(285, 120);
    	Dimension dimImgPanel = new Dimension(265, 90);
    	
    	JPanel loadingColumn2Panel = new JPanel();
    	loadingColumn2Panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	loadingColumn2Panel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElAreaLoads_msg3")));
  		this.setDimensionComponent(loadingColumn2Panel, dimPanel);
  		
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new GridLayout(1, 1, 2, 2));
        imagePanel.setBorder(BorderFactory.createLoweredBevelBorder());
        imagePanel.setBackground(Color.BLACK);
        this.setDimensionComponent(imagePanel, dimImgPanel);
        imagePanel.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"))));
    	
        loadingColumn2Panel.add(imagePanel);
        
  		return loadingColumn2Panel;
    } 
    
    
//  ****************************************************************************    
    
    /**
     * @return lineLoadPanel
     */
    private JPanel getLineLoadPanel() {
    	Dimension dimLineLoadPanel   = new Dimension(w, 90);
    	
    	Dimension dimColumn1Panel    = new Dimension(395, 60);
    	Dimension dimScrollPanel     = new Dimension(395, 60);
    	
    	Dimension dimColumn2Panel    = new Dimension(200, 60);
    	Dimension dimButtons         = new Dimension(200, 25);
    	
    	JPanel lineLoadPanel = new JPanel();
    	lineLoadPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
    	lineLoadPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElAreaLoads_msg5")));
  		this.setDimensionComponent(lineLoadPanel, dimLineLoadPanel);
  		
  		//......................................................................
    	JPanel column1Panel = new JPanel();
    	column1Panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(column1Panel, dimColumn1Panel);
  		
    	areaLoadList = new JList(updateLineLoadList());
    	areaLoadList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    	areaLoadList.setVisibleRowCount(10);
    	areaLoadList.setFixedCellHeight(20);
    	areaLoadList.setAutoscrolls(true);
    	areaLoadList.addListSelectionListener(
                new ListSelectionListener() {
             	   public void valueChanged(ListSelectionEvent e) {
 						if (areaLoadList.getSelectedValues().length != 0) {
 							elemLoadIndex = areaLoadList.getSelectedIndex();
 							updateTable();
 						}
 					}
 				});

    	JScrollPane scrollPanelPointLoad = new JScrollPane(areaLoadList);
  		scrollPanelPointLoad.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanelPointLoad.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanelPointLoad, dimScrollPanel);
  		
  		column1Panel.add(scrollPanelPointLoad);
  		
  		
  		//......................................................................
    	JPanel column2Panel = new JPanel();
    	column2Panel.setLayout(new BoxLayout(column2Panel, BoxLayout.Y_AXIS));
  		this.setDimensionComponent(column2Panel, dimColumn2Panel);
  		
    	btnAddPointLoad = new JButton(bundle.getString("btnAddPtLoad"));
        this.setDimensionComponent(btnAddPointLoad, dimButtons);
        btnAddPointLoad.addActionListener(this);
        btnAddPointLoad.setEnabled(false);
        
    	btnRemovePointLoad = new JButton(bundle.getString("btnRemovePtLoad"));
        this.setDimensionComponent(btnRemovePointLoad, dimButtons);
        btnRemovePointLoad.addActionListener(this);
        
        MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
        
        if (currentLoading.getElmAreaLoads().containsKey(firstElem.getId())) {
            ArrayList<MeshElementLoad> elemLineLoadList = currentLoading.getElmAreaLoads().get(firstElem.getId());
            if (elemLineLoadList.isEmpty()) {
            	btnAddPointLoad.setEnabled(false);
            	btnRemovePointLoad.setEnabled(false);
            } else {
            	areaLoadList.setSelectedIndex(0);
            	btnAddPointLoad.setEnabled(true);
                btnRemovePointLoad.setEnabled(true);	
            }
        } else {
        	btnAddPointLoad.setEnabled(false);
        	btnRemovePointLoad.setEnabled(false);
        }


        column2Panel.add(btnAddPointLoad);
        column2Panel.add(includeSpace());
        column2Panel.add(btnRemovePointLoad);
        
        //......................................................................
  		lineLoadPanel.add(column1Panel);
  		lineLoadPanel.add(column2Panel);

    	return lineLoadPanel;	
    }    
    
//  ****************************************************************************
    
    /**
     * Return the combination panel.
     * @return pointLoadsPanel
     */
    private JPanel getPointLoadsPanel() {
    	Dimension dimLoadsPanel   = new Dimension(w, 160);
    	Dimension dimScrollPanel  = new Dimension(w - 30, 130);
    	Dimension dimTable        = new Dimension(w - 55, 130);
    		
    	JPanel pointLoadsPanel = new JPanel();
    	pointLoadsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	pointLoadsPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElAreaLoads_msg2")));
  		this.setDimensionComponent(pointLoadsPanel, dimLoadsPanel);
  		
  		tablePointLoads.setVisible(true);
  		tablePointLoads.setRowHeight(25);
  		tablePointLoads.setRowSelectionAllowed(true);
  		tablePointLoads.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
  		this.setDimensionComponent(tablePointLoads, dimTable);
  		
  		tablePointLoads.getColumnModel().getColumn(0).setPreferredWidth(40);
  		
  		for (int i = 1; i <= 3; i++) { 
  			tablePointLoads.getColumnModel().getColumn(i).setPreferredWidth(50); 
  		}
        
        for (int i = 4; i <= 9; i++) { 
        	tablePointLoads.getColumnModel().getColumn(i).setPreferredWidth(65); 
        }
        
  		JScrollPane scrollPanel = new JScrollPane(tablePointLoads);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);
        
  		pointLoadsPanel.add(scrollPanel);

  		return pointLoadsPanel;
    }
    
 // ****************************************************************************

	/** 
	 * Returns the coordinates panel.
	 * @return panelCoordinates
	 */
	private JPanel getCoordsPanel() {	
		Dimension dimCoordsPanel = new Dimension(w, 55);
		
		JPanel panelCoordinates = new JPanel();
		panelCoordinates.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
		panelCoordinates.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElPtLoads_msg6")));
		this.setDimensionComponent(panelCoordinates, dimCoordsPanel);
		
		chkCoords = new JCheckBox();
		this.setDimensionComponent(chkCoords, new Dimension(300, 25));
		chkCoords.setText(bundle.getString("dlgElPtLoads_msg7"));
		chkCoords.setSelected(state.getNodalLoadVisualizable().isCoordsOn());
		chkCoords.addActionListener(this);
		
		JLabel lblFontSize = new JLabel();
		lblFontSize.setText(bundle.getString("dlgVEF_msg11"));
		this.setDimensionComponent(lblFontSize, new Dimension(80, 25));
		lblFontSize.setHorizontalAlignment(SwingConstants.LEFT);
		
		cmbCoordsFontSize = new JComboBox();
		this.setDimensionComponent(cmbCoordsFontSize, new Dimension(60, 20));
		cmbCoordsFontSize.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "8", "10", "12", "14", "16", "18" }));
		cmbCoordsFontSize.setSelectedItem(this.state.getNodalLoadVisualizable().getCoordsSize() + "");
		cmbCoordsFontSize.setFont(new Font("Arial", Font.PLAIN, 11));
		cmbCoordsFontSize.setEditable(true);
		cmbCoordsFontSize.addActionListener(this);
		
		panelCoordinates.add(chkCoords);
		panelCoordinates.add(lblFontSize);
		panelCoordinates.add(cmbCoordsFontSize);
		
		return panelCoordinates;
	}    
           
//  ****************************************************************************    
    
    /**
     * @return panelButtons
     */
    private JPanel getPanelButtons() {
    	Dimension dimButtons = new Dimension(100, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 3));

    	btnUpdate = new JButton(bundle.getString("btnUpdate"));
        this.setDimensionComponent(btnUpdate, dimButtons);
        btnUpdate.addActionListener(this);
        getRootPane().setDefaultButton(btnUpdate);
        
    	btnClearLoads = new JButton(bundle.getString("btnClearLoads..."));
        this.setDimensionComponent(btnClearLoads, dimButtons);
        btnClearLoads.addActionListener(this);

        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);
        
        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
        
    	btnClearLoads.setEnabled(false);
    	btnUpdate.setEnabled(true);
    	btnOk.setEnabled(true);
    	btnCancel.setEnabled(true);

        panelButtons.add(btnClearLoads);
        panelButtons.add(btnUpdate);
        panelButtons.add(this.includeSpace());
        panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        
    	return panelButtons;
    }   
 
    
//  ****************************************************************************  

    /**
     * Updates the list of the line loads.
     * @return lineLoadsName
     */
    private String[] updateLineLoadList() {    	
    	String[] lineLoadsName;
    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
    
    	ArrayList<MeshElementLoad> areaLoadsList = currentLoading.getElmAreaLoads().get(firstElem.getId());
    	
    	if (areaLoadsList != null) {
	    	int nL = areaLoadsList.size();
        	lineLoadsName = new String[nL];
	    	
	    	for (int i = 0; i < nL; i++) {
	    		lineLoadsName[i] = bundle.getString("dlgElAreaLoads_msg6") + firstElem.getId() + "  "
	    					+ bundle.getString("dlgElAreaLoads_msg7") + (i + 1);
	    	}
    	} else {
    		lineLoadsName = new String[1];
    	}

    	 return lineLoadsName;
   }
    
//  ****************************************************************************  
    
    /**
     * Updates the list of the loadings.
     * @return loadsName
     */
    private String[] updateLoadingList() {    	    	
    	ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();

    	int nL = loadingList.size();
    	String[] loadsName = new String[nL];
    	
    	for (int i = 0; i < nL; i++) { 
    		MeshLoading currentLoading = loadingList.get(i);
    		int nElemLoads = 0;
    		ArrayList<MeshElementLoad> elemLoadList = currentLoading.getElmAreaLoads().get(firstElem.getId());
    		if (elemLoadList != null) {
    			nElemLoads = elemLoadList.size();
    		}
    		loadsName[i] = currentLoading.getLabel() + " ( " + nElemLoads + " )";
    	}

    	 return loadsName;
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

    /** {@inheritDoc} */
    public void actionPerformed(ActionEvent e) {

    	if (e.getSource() == btnUpdate) { 
    		this.applyLoads(); 
    	} else if (e.getSource() == btnClearLoads) { 
    		this.clearLoads(); 
    	} else if (e.getSource() == btnAddAreaLoad) { 
    		this.addElemAreaLoad(); 
    	} else if (e.getSource() == btnRemoveAreaLoad) { 
    		this.removeLineLoad(); 
    	} else if (e.getSource() == btnAddPointLoad) { 
    		this.addPointLoad(); 
    	} else if (e.getSource() == btnRemovePointLoad) { 
    		this.removePointLoad(); 
		} else if (e.getSource() == chkCoords) {
			state.getNodalLoadVisualizable().setCoordsOn(chkCoords.isSelected());
    		controller.composeOnlyLoads();
    		intFrame.getView().getDrawingArea().repaint();	
		} else if (e.getSource() == cmbCoordsFontSize) {
			int h = Integer.parseInt((String) this.cmbCoordsFontSize.getSelectedItem());
			state.getNodalLoadVisualizable().setCoordsSize(h);
    		controller.composeOnlyLoads();
    		intFrame.getView().getDrawingArea().repaint();	    		
		} else if (e.getSource() == btnOk) {
			this.applyLoads();
			this.optionButton = OK_OPTION;
			this.setVisible(false);
			this.dispose();    		
    	} else {
    		this.optionButton = CLOSE_OPTION;
    		this.setVisible(false);
    		this.dispose();
    	}  
    }
    
//  ****************************************************************************
    
    /** Adds a line load to each element for the current loading. */
    private void addElemAreaLoad() {
    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
    	
    	for (int i = 0; i < this.elementList.size(); i++) {
        	Face el = elementList.get(i);
        	MeshElementLoad elemLoad = new MeshElementLoad();
        	currentLoading.addAreaLoad(el.getId(), elemLoad);
    	}

		loadingList.setListData(this.updateLoadingList());
		loadingList.repaint();
    	loadingList.setSelectedIndex(loadingIndex);
		
		areaLoadList.setListData(this.updateLineLoadList());
		areaLoadList.repaint();
		ArrayList<MeshElementLoad> elemAreaLoadList = currentLoading.getElmAreaLoads().get(firstElem.getId());
		areaLoadList.setSelectedIndex(elemAreaLoadList.size() - 1);
		
		btnRemoveAreaLoad.setEnabled(true);
		btnAddPointLoad.setEnabled(true);
		btnRemovePointLoad.setEnabled(false);
    }    
    
//  ****************************************************************************
    
    /** 
     * Adds a new line at point load table.
     */
    private void addPointLoad() {
    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
    	ArrayList<MeshElementLoad> elemAreaLoadList = currentLoading.getElmAreaLoads().get(firstElem.getId());
    	MeshElementLoad currentElemLoad = elemAreaLoadList.get(elemLoadIndex);
    	ArrayList<MeshPointLoad> pointLoadList = currentElemLoad.getPointLoadsList();
    	int npl = pointLoadList.size();

    	ArrayList<IPoint3d> loadCoords = new ArrayList<IPoint3d>();
        
    	for (int m = 0; m < this.elementList.size(); m++) {
        	Face el = elementList.get(m);
        	loadCoords.add((IPoint3d) el.getValue("CENTER"));
        }

        // Updates the Table
    	Object[] newLine = new Object[10];
    	newLine[0] = tablePointLoads.getRowCount() + 1;
    	newLine[1] = "" + loadCoords.get(0).getX();
    	newLine[2] = "" + loadCoords.get(0).getY();
    	newLine[3] = "" + loadCoords.get(0).getZ();
    	newLine[4] = "0.0";
    	newLine[5] = "0.0";
    	newLine[6] = "0.0";
    	newLine[7] = "0.0";
    	newLine[8] = "0.0";
    	newLine[9] = "0.0";
    	this.tableModel.addRow(newLine);
    	tablePointLoads.repaint();
    	
    	// Adding an editor to cells;
  		TableColumnModel columnModel = tablePointLoads.getColumnModel();
    	for (int i = 1; i <= 9; i++) { 
      		JTextField txtf = new JTextField("");
        	txtf.setBackground(new Color(255, 255, 204));
        	columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(txtf)); 
        }

    	// Updates the MeshModel
    	DoublePointValues dpv = new DoublePointValues();
    	for (int j = 0; j < 6; j++) { dpv.addPointValue(0.0); }
    	
        for (int k = 0; k < this.elementList.size(); k++) {
        	Face elem = elementList.get(k);
        	MeshPointLoad mpl = new MeshPointLoad();
        	mpl.setLoad(dpv);
        	mpl.setRelativeDistance(0);
        	mpl.setCoord(loadCoords.get(k));
        	
        	// Adding a new MeshPointLoad to the selected MeshElemLoad.
        	ArrayList<MeshElementLoad> elemAreaLoadsList = currentLoading.getElmAreaLoads().get(elem.getId());
        	MeshElementLoad elemLoad = elemAreaLoadsList.get(elemLoadIndex);
        	elemLoad.add(mpl);
        }
    	
		areaLoadList.setListData(this.updateLineLoadList());
		areaLoadList.repaint();
		areaLoadList.setSelectedIndex(elemLoadIndex);
        
    	btnRemovePointLoad.setEnabled(true);
    	btnClearLoads.setEnabled(true);
    	
    	if ((npl == 0) || (npl == 1)) {
    		this.addPointLoad();
    	}
    }
    
//  ****************************************************************************
    
    /** Removes the line load from the current loading. */
    private void removeLineLoad() {
    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
    	ArrayList<MeshElementLoad> elemAreaLoadList = currentLoading.getElmAreaLoads().get(firstElem.getId());
    	
    	MeshElementLoad elemLoad = elemAreaLoadList.get(elemLoadIndex);
    	elemLoad.getPointLoadsList().clear();
    	elemAreaLoadList.remove(elemLoad);
    	
    	loadingList.setListData(this.updateLoadingList());
    	loadingList.repaint();
    	loadingList.setSelectedIndex(loadingIndex);
    	
    	areaLoadList.setListData(this.updateLineLoadList());
    	areaLoadList.repaint();
    	areaLoadList.setSelectedIndex(0);
    	
        if (elemAreaLoadList.isEmpty()) {
    		btnAddPointLoad.setEnabled(false);
        	btnRemovePointLoad.setEnabled(false);
        	btnRemoveAreaLoad.setEnabled(false);
        }

    }
       
//  ****************************************************************************
    
    /** 
     * Removes the point load of the selected line table.
     */
    private void removePointLoad() {
    	int sel = tablePointLoads.getSelectedRow();
 
    	if (sel >= 0) {
    		MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
    		this.closeCellEditor();
    		
    		for (int k = 0; k < this.elementList.size(); k++) {
    			Face elem = elementList.get(k);
    			ArrayList<MeshElementLoad> elemLoadList = currentLoading.getElmAreaLoads().get(elem.getId());
    			MeshElementLoad elemLoad = elemLoadList.get(elemLoadIndex);
    			elemLoad.getPointLoadsList().remove(sel);
    		}
			meshModel.setIsModified(true);
			intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
    		intFrame.setFemModel(null);
    		intFrame.updateMenuAndToolBarModel();
    		controller.composeOnlyLoads();

    		tableModel.removeRow(sel);

    		for (int k = 0; k < tablePointLoads.getRowCount(); k++) { 
    			tableModel.setValueAt(k + 1, k, 0); 
    		}

    		if (tablePointLoads.getRowCount() < 0) {
    			btnRemovePointLoad.setEnabled(false);
    			btnClearLoads.setEnabled(false);
    		}

    		areaLoadList.setListData(this.updateLineLoadList());
    		areaLoadList.repaint();
    		areaLoadList.setSelectedIndex(elemLoadIndex);
    	} else {
    		Toolkit.getDefaultToolkit().beep();
    		String msg = bundle.getString("dlgElAreaLoads_msg4");
    		JOptionPane.showMessageDialog(this, msg,
    				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    	}
    }
        
//  ****************************************************************************
    
    /** Applies the loads to each loading. */
    private void applyLoads() {
    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);

    	for (int k = 0; k < this.elementList.size(); k++) {
    		Face face = elementList.get(k);

    		IPoint3d pc = (IPoint3d) face.getValue("CENTER");
    		IPoint3d pn = this.getNormalVector(face, pc);

    		ArrayList<MeshElementLoad> elemLoadList = currentLoading.getElmAreaLoads().get(face.getId());
    		if (!elemLoadList.isEmpty()) {

    			MeshElementLoad elemLoad = elemLoadList.get(elemLoadIndex);
    			ArrayList<MeshPointLoad> pointLoadList = elemLoad.getPointLoadsList();

    			if (!pointLoadList.isEmpty()) {
    				this.closeCellEditor();
    				
    				try {
    					for (int i = 0; i < pointLoadList.size(); i++) {
    						MeshPointLoad mpl = pointLoadList.get(i);

    						double x = Double.parseDouble((String) tablePointLoads.getModel().getValueAt(i, 1));
    						double y = Double.parseDouble((String) tablePointLoads.getModel().getValueAt(i, 2));
    						double z = Double.parseDouble((String) tablePointLoads.getModel().getValueAt(i, 3));

    						IPoint3d p3d = new IPoint3d(x, y, z);
    						Point p = InquiryView.getPointTransformed(controller.getView(), p3d);
    						AreaGPDraw faceDraw = this.getFaceDraw(face);
    						Polygon facePolygon = faceDraw.getFacePolygons().get(0);
    						boolean isInsideFace = ComputationalGeometry.pointInPolygon(p, facePolygon);
    						boolean isOnFacePlane = this.verifyPointOnPlane(p3d, pc, pn);

    						if (isOnFacePlane && isInsideFace) {
    							DoublePointValues dpv = new DoublePointValues();
    							for (int j = 4; j <= 9; j++) {
    								double value = Double.parseDouble((String) tablePointLoads.getModel().getValueAt(i, j));
    								dpv.addPointValue(value);
    							}
    							mpl.setCoord(x, y, z);
    							mpl.setLoad(dpv);
    						} else {
    							String msg = bundle.getString("dlgElPtLoads_msg5");
    							JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    						}
    					}
    				} catch (Exception ex) {
    					Toolkit.getDefaultToolkit().beep();
    					String msg = bundle.getString("dlgAlertMsg2");
    					JOptionPane.showMessageDialog(this, msg,
    							bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    				}
    				meshModel.setIsModified(true);
    				intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
    	    		intFrame.setFemModel(null);
    	    		intFrame.updateMenuAndToolBarModel();
    				controller.composeOnlyLoads();
    				intFrame.getView().getDrawingArea().repaint();
    			}	
    		}
    	}
    }
    
//  ****************************************************************************
	
	/**
	 * Makes the loadings list.
	 * @return The arrayList of elementLoad.
	 */
	private ArrayList<ElementLoad> makeLoadingsList() {

		ArrayList<MeshLoading> meshLoadings = this.meshModel.getLoadingList();
		ArrayList<ElementLoad> temp = new ArrayList<ElementLoad>();
		for (int i = 0; i < meshLoadings.size(); i++) {
			MeshLoading meshLoading = meshLoadings.get(i);
			
			Loading femLoading = new Loading();
			femLoading.setLabel(meshLoading.getLabel());
			femLoading.setElmAreaLoads(this.buildAreaLoadsMap(meshLoading));
			temp = femLoading.getElmAreaLoad((null));
		}
		return temp;
	}    
	
	
//  ****************************************************************************
	
	/**
	 * Builds a HashMap to the area loads.
	 * @param meshLoading The MeshLoading
	 * @return mapNodalLoads
	 */
	private HashMap<Element, ArrayList<ElementLoad>> buildAreaLoadsMap(MeshLoading meshLoading) {
		
		HashMap<Element, ArrayList<ElementLoad>> newMap = new HashMap<Element, ArrayList<ElementLoad>>();
		
		HashMap<String, ArrayList<MeshElementLoad>> meshAreaLoads = meshLoading.getElmAreaLoads();
		ArrayList<String> keysList = new ArrayList<String>();
		
		Iterator<String> itr = meshAreaLoads.keySet().iterator();
		while (itr.hasNext()) {
			keysList.add(itr.next());
		}
		
		for (int i = 0; i < keysList.size(); i++) {
			String key = keysList.get(i);
			
			ArrayList<ElementLoad> elemAreaLoadList = new ArrayList<ElementLoad>();
			
			ArrayList<MeshElementLoad> meshElemLoadList = meshAreaLoads.get(key);
			for (int j = 0; j < meshElemLoadList.size(); j++) {
            	ElementLoad elemAreaLoad = new ElementAreaLoad();
            	
            	MeshElementLoad mel = meshElemLoadList.get(j);
            	ArrayList<MeshPointLoad> mplList = mel.getPointLoadsList();
            	for (int k = 0; k < mplList.size(); k++) {
            		MeshPointLoad mpl = mplList.get(k);
            		PointLoad pl = new PointLoad();
            		pl.setCoord(mpl.getCoord());
            		pl.setLoad(mpl.getLoads());
            		elemAreaLoad.add(pl);
            	}
            	elemAreaLoad.initShape();
            	elemAreaLoadList.add(elemAreaLoad);
        	}
			//Element elem = femModel.getElement(key);
			newMap.put(null, elemAreaLoadList);
		}
		
		return newMap;
	}		
    
// ****************************************************************************
	
	/**
	 * Verifies if the point is on face's plane.
	 * @param p3d The point to be search
	 * @param pc  The center of the element (face)
	 * @param pn The coordinates of the normal vector
	 * @return ptOnPlane
	 */
	private boolean verifyPointOnPlane(IPoint3d p3d, IPoint3d pc, IPoint3d pn) {
	
		double xc = pc.getX();
		double yc = pc.getY();
		double zc = pc.getZ();
		
		double xn = pn.getX();
		double yn = pn.getY();
		double zn = pn.getZ();
		
		double soma = xn * (xc - p3d.getX()) + yn * (yc - p3d.getY()) + zn * (zc - p3d.getZ());

		boolean ptOnPlane;
		if (soma == 0.0) {
			ptOnPlane = true;
		} else {
			ptOnPlane = false;
		}
	
		return ptOnPlane;
	}
	
// ****************************************************************************	
	
	/**
	 * Searches by the draw that represents the element.
	 * @param elem The element
	 * @return drawObj
	 */
	private AreaGPDraw getFaceDraw(Face elem) {
		ListIterator<Draw> fcs = this.controller.getFacesDraw().listIterator();
		while (fcs.hasNext()) {
			AreaGPDraw drawObj = (AreaGPDraw) fcs.next();
			Face temp = (Face) drawObj.getRepresents();
			if (elem.equals(temp)) {
				return drawObj;
			}
		}
		return null;
	}
	
// ****************************************************************************
	
	/**
	 * Return the normal vector of a face.
	 * @param face The element
	 * @param pc The center of the face
	 * @return pNormal
	 */
	private IPoint3d getNormalVector(Face face, IPoint3d pc) {
		LinkedList<Vertex> vertexList = meshModel.getDataStructure().getVerticesFace(face);
		IPoint3d p0 = vertexList.get(0).getCoords();
		IPoint3d p1 = vertexList.get(1).getCoords();
		
		double u1 = p0.getX() - pc.getX();
		double u2 = p0.getY() - pc.getY();
		double u3 = p0.getZ() - pc.getZ();
		
		double v1 = p1.getX() - pc.getX();
		double v2 = p1.getY() - pc.getY();
		double v3 = p1.getZ() - pc.getZ();
			
		double x = (u2 * v3) - (u3 * v2);
		double y = (u3 * v1) - (u1 * v3);
		double z = (u1 * v2) - (u2 * v1);
		
		IPoint3d pNormal = new IPoint3d(x, y, z);
		
		return pNormal;
	}    
    
//  ****************************************************************************
    
    /** 
     * Clears the loads of each line load. 
     */
    private void clearLoads() {
		int value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgNodalLoads_msg3"),
			bundle.getString("dlgNodalLoads_msg0"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		
		if (value == JOptionPane.YES_OPTION) {
	    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
			ArrayList<MeshElementLoad> elemAreaLoadList = currentLoading.getElmAreaLoads().get(firstElem.getId());
			MeshElementLoad elemLoad = elemAreaLoadList.get(elemLoadIndex);
	    	ArrayList<MeshPointLoad> pointloadList = elemLoad.getPointLoadsList();
			
	    	if (pointloadList != null) {
	        	this.closeCellEditor();
	            
				for (int i = 0; i < pointloadList.size(); i++) {
					for (int j = 4; j <= 9; j++) {
						tablePointLoads.setValueAt("0.0", i, j);
					}
				}
				this.applyLoads();
			}
		}
    }    
    
//  ****************************************************************************
    
    /** Updates the Point Load Table of this dialog. */
    private void updateTable() {
    	if (!meshModel.getLoadingList().isEmpty()) {
	    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
			ArrayList<MeshElementLoad> elemAreaLoadList = currentLoading.getElmAreaLoads().get(firstElem.getId());

			if (elemAreaLoadList != null) {
		        if (elemAreaLoadList.isEmpty()) {
			    	btnClearLoads.setEnabled(false);
			    	btnUpdate.setEnabled(false);
		        } else {
			    	btnClearLoads.setEnabled(true);
			    	btnUpdate.setEnabled(true);	
		        }
		    	
		        if (!elemAreaLoadList.isEmpty()) {
		        	MeshElementLoad elemLoad = elemAreaLoadList.get(elemLoadIndex);
		        	ArrayList<MeshPointLoad> pointloadList = elemLoad.getPointLoadsList();

		        	nPointLoads = pointloadList.size();
		        	Object[][] cells = new Object[nPointLoads][10];

		        	for (int i = 0; i < nPointLoads; i++) {
		        		MeshPointLoad mpl = pointloadList.get(i);
		        		DoublePointValues dpv = mpl.getLoads();

		        		cells[i][0] = i + 1;
		        		cells[i][1] = "" + mpl.getCoord().getX();
		        		cells[i][2] = "" + mpl.getCoord().getY();
		        		cells[i][3] = "" + mpl.getCoord().getZ();
		        		cells[i][4] = "" + dpv.getDoublePointValue().get(0);
		        		cells[i][5] = "" + dpv.getDoublePointValue().get(1);
		        		cells[i][6] = "" + dpv.getDoublePointValue().get(2);
		        		cells[i][7] = "" + dpv.getDoublePointValue().get(3);
		        		cells[i][8] = "" + dpv.getDoublePointValue().get(4);
		        		cells[i][9] = "" + dpv.getDoublePointValue().get(5);
		        	}
		        	tableModel = new DTableModel(nPointLoads, 10);
		        	tableModel.setDataVector(cells, columnName);
		        	tablePointLoads.setModel(tableModel);
		        	this.setDimensionComponent(tablePointLoads, new Dimension(w - 55, nPointLoads * 25));

		        	TableColumnModel columnModel = tablePointLoads.getColumnModel();
		        	for (int i = 1; i <= 9; i++) { 
		        		JTextField txtf = new JTextField("");
		        		txtf.setBackground(new Color(255, 255, 204));
		        		columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(txtf)); 
		        	}

		        	if (this.nPointLoads > 0) {
		        		btnRemovePointLoad.setEnabled(true);
		        	} else {
		        		btnRemovePointLoad.setEnabled(false);	
		        	}
		        } else {
			    	btnClearLoads.setEnabled(false);
			    	btnUpdate.setEnabled(false);
			    	
			  		Object[][] cells = new Object[0][10];
			  		tableModel = new DTableModel(0, 10);
			  		tableModel.setDataVector(cells, columnName);
			  		tablePointLoads.setModel(tableModel);
		        }
			} else {
		    	btnClearLoads.setEnabled(false);
		    	btnUpdate.setEnabled(false);
		    	
		  		Object[][] cells = new Object[0][10];
		  		tableModel = new DTableModel(0, 10);
		  		tableModel.setDataVector(cells, columnName);
		  		tablePointLoads.setModel(tableModel);
			}
    	}
    }
        
//	****************************************************************************
    
    /** 
     * Return a JLabel called space and put it between the buttons.
     * @return space
     */
    private JLabel includeSpace() {
        JLabel space = new JLabel();
        this.setDimensionComponent(space, new Dimension(10, 10));
    	return space;
    } 
    
//	**************************************************************************** 
    
    /** Closes the table cell editor. */
    private void closeCellEditor() {
      TableColumnModel columnModel = tablePointLoads.getColumnModel();
      for (int i = 4; i <= 9; i++) {
      	columnModel.getColumn(i).getCellEditor().stopCellEditing();
      }
    }
      
//	****************************************************************************  
    
    /**
     * A class to represents the table model.
     * @author Ferreira, Reginaldo
     */
    private class DTableModel extends DefaultTableModel {
  	   
     	private static final long serialVersionUID = 1L;

     	/** 
     	 * The default constructor.
     	 * @param nRows the number of rows
     	 * @param nColumns the number of columns
     	 */
     	public DTableModel(int nRows, int nColumns) {
     		super.setRowCount(nRows);
     		super.setColumnCount(nColumns);
    	}
     	
     	/** {@inheritDoc} */
		public boolean isCellEditable(int r, int c) {
        	if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) { // Viga
        		// Only Fy, Mz
        		return c == 1 || c == 2 || c == 3 || c == 5 || c == 9;
        	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) { // Pórtico Plano
        		// Only Fx, Fy, Mz
        		return c == 1 || c == 2 || c == 3 || c == 4 || c == 5 || c == 9;
        	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) { // Treliça Plana
        		// Only Fx, Fy
        		return c == 1 || c == 2 || c == 3 || c == 4 || c == 5;
        	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) { // Grelha
        		// Only Fy, Mx, Mz
        		return c == 1 || c == 2 || c == 3 || c == 5 || c == 7 || c == 9;
        	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) { // Pórtico Espacial
        		// Only Fx, Fy, Fz, Mx, My, Mz
        		return c == 1 || c == 2 || c == 3 || c == 4 || c == 5 || c == 6 ||  c == 7 || c == 8 || c == 9;
        	} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6"))) { // Treliça Espacial
        		// Only Fx, Fy, Fz
        		return c == 1 || c == 2 || c == 3 || c == 4 || c == 5 || c == 6;
        	}  else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) { // Estado Plano de Tensão
			   // Only Fx, Fy
				return c == 1 || c == 2 || c == 3 || c == 4 || c == 5;
			} else if (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) { // Estado Plano de Deformação
				   // Only Fx, Fy
				return c == 1 || c == 2 || c == 3 || c == 4 || c == 5;				
			}
        	return false;
     	}
    	
    }
        	
//  ****************************************************************************
}
