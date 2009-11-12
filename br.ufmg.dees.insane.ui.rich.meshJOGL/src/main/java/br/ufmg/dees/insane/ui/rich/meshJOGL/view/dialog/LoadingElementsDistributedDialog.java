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
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.PanelsTable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.command.CreateNewLineLoadCommand;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.command.CreateNewLoadingCommand;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.LineLoad;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * This class represents a dialog to set nodal load.
 * @author Cordeiro, Debora 
 * @since 21 Oct 2009
 */
public class LoadingElementsDistributedDialog extends JDialog implements ActionListener, ChangeListener {

private static final long		serialVersionUID	= 1L;
	
	private JButton					btnCancel;
	private JButton					btnOk;
	private JButton					btnNewLoading;
	private JButton					btnNewLineLoad;
	private JTextField				fieldLenght;
	private JTextField				fieldDistA;
	private JTextField				fieldDistB;
	private PanelsTable			    tableLoads;
	
	private InternalInterfaceAttributes	intFrame;
	private int						w;
	private Container				container;
	private JComboBox               loadings; 
	private JComboBox               lineLoads; 
	private ResourceBundle			bundle;
	private ArrayList<Edge>		    edgeList;
	private Combinable				combinable;
	private ArrayList<String>		leftList;
	private ArrayList<String>		loadingsID;
	private ArrayList<DomainLoad>   lineLoadsList;
	private ArrayList<String>		lineLoadsID;
	private Image                   ico;
	
	private static Dimension		dimPanelImg			= new Dimension(160, 190);
	private static Dimension		dimButtons			= new Dimension(100, 25);
	
// ****************************************************************************
 
	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceAttributes
	 * @param edgeList ArrayList of edges
	 */
	public LoadingElementsDistributedDialog(InternalInterfaceAttributes parent, ArrayList<Edge> edgeList) {
		this.intFrame = parent;
		this.edgeList = edgeList;
		this.combinable = intFrame.getCombinable();
		this.loadingsID = combinable.getLoadingsLabels();
		this.leftList = combinable.getAnalysisModelDOFLabels().getPointValue();
		this.lineLoadsList = new ArrayList<DomainLoad>();
		this.lineLoadsID = new ArrayList<String>();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 520;
		init();
		this.setTitle("Elements Distributed Loads");
		this.setDimensionComponent(this, new Dimension(w, 490));
		this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
		this.setResizable(false);
		this.setModal(false);
		this.validate();
		this.setVisible(true);
	}

	/** Initializes the components of the dialog. */
	public void init() {
		ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
					
		container = getContentPane();
		container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
		container.add(BorderLayout.NORTH, getLoadingPanel());
		container.add(getLineLoadPanel());
		container.add(getDistancePanel());
		container.add(getTabLoads());
		container.add(getAnalysisPanel());
		container.add(getPanelButtons());
	}
    
	/**
     * Returns the loading panel.
     * @return elemAnalysisPanel
     */
    private JPanel getLoadingPanel() {
        
    	Dimension dimLoadingPanel  = new Dimension(w, 60);
    	    	
    	JPanel loadingPanel = new JPanel();
    	loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	loadingPanel.setBorder(BorderFactory.createTitledBorder("Choose the current Loading"));
    	this.setDimensionComponent(loadingPanel, dimLoadingPanel);
    	  		
  		Dimension dimComboBox = new Dimension(180, 25);
  		loadings = new JComboBox();
		this.setDimensionComponent(loadings, dimComboBox);

		for (int i = 0; i < loadingsID.size(); i++) {
			loadings.addItem(loadingsID.get(i));
		}
		
		if (loadingsID.size() != 0) {
			loadings.setSelectedIndex(0);
		}		
		loadings.addActionListener(this);
		btnNewLoading = new JButton("New");
		this.setDimensionComponent(btnNewLoading, dimButtons);
		btnNewLoading.addActionListener(this);
		
		
		loadingPanel.add(loadings);
		loadingPanel.add(btnNewLoading);
		
	    return loadingPanel;
    } 	
    
    /**
     * Returns the loading panel.
     * @return elemAnalysisPanel
     */
    private JPanel getLineLoadPanel() {
        
    	Dimension dimLoadingPanel  = new Dimension(w, 60);
    	    	
    	JPanel loadingPanel = new JPanel();
    	loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	loadingPanel.setBorder(BorderFactory.createTitledBorder("Choose the current Line Load"));
    	this.setDimensionComponent(loadingPanel, dimLoadingPanel);
    	  		
  		Dimension dimComboBox = new Dimension(180, 25);
  		lineLoads = new JComboBox();
		this.setDimensionComponent(lineLoads, dimComboBox);
		
		this.updateLineLoads();
		
		lineLoads.addActionListener(this);
		
		btnNewLineLoad = new JButton("New");
		this.setDimensionComponent(btnNewLineLoad, dimButtons);
		btnNewLineLoad.addActionListener(this);
				
		loadingPanel.add(lineLoads);
		loadingPanel.add(btnNewLineLoad);
		
	    return loadingPanel;
    } 	
	
    /**
     * Returns the distance panel.
     * @return distancePanel
     */
    private JPanel getDistancePanel() {
        
    	Dimension dimDistancePanel  = new Dimension(w, 60);
    	    	
    	JPanel distancePanel = new JPanel();
    	distancePanel.setLayout(new BoxLayout(distancePanel, BoxLayout.X_AXIS));
    	this.setDimensionComponent(distancePanel, dimDistancePanel);
    	
    	NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(3);
    	
		String length = numberFormat.format(edgeList.get(0).getLength()); 
        	
		JPanel panelLength = new JPanel();
		panelLength.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		panelLength.setBorder(BorderFactory.createTitledBorder("Lenght:"));
		fieldLenght = new JTextField();
		fieldLenght.setText("" + length);
		fieldLenght.setEditable(false);
		this.setDimensionComponent(fieldLenght, dimButtons);
		panelLength.add(fieldLenght);
		
		JPanel panelDistA = new JPanel();
		panelDistA.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		panelDistA.setBorder(BorderFactory.createTitledBorder("Dist (A):"));
		fieldDistA = new JTextField();
		fieldDistA.setText("0.0");
		fieldDistA.setEditable(true);
		this.setDimensionComponent(fieldDistA, dimButtons);
		panelDistA.add(fieldDistA);
		
		JPanel panelDistB = new JPanel();
		panelDistB.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		panelDistB.setBorder(BorderFactory.createTitledBorder("Dist (B):"));
		fieldDistB = new JTextField();
		fieldDistB.setText("" + length);
		fieldDistB.setEditable(true);
		this.setDimensionComponent(fieldDistB, dimButtons);
		panelDistB.add(fieldDistB);
		
		if (edgeList.size() != 1) {
			fieldLenght.setText("");
			fieldDistA.setText("");
			fieldDistA.setEditable(false);
			fieldDistB.setText("");
			fieldDistB.setEditable(false);
			
		}
				
		distancePanel.add(panelLength);
		distancePanel.add(panelDistA);
		distancePanel.add(panelDistB);
		
	    return distancePanel;
    } 	
    
	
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

    /** 
	 * Return the tab Restraints. 
	 * @return panelLoads
	 */
	private JPanel getTabLoads() {
		JPanel panelLoads = new JPanel();
		panelLoads.setLayout(new BoxLayout(panelLoads, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelLoads, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAtt-01.gif"));
		panelLoads.add(getImagePanel(img));
		
		tableLoads = new PanelsTable(panelLoads, leftList, PanelsTable.COMPONENT_JTEXTFIELD);
		tableLoads.setHeader("Load Direction", "Values (A)", "Values (B)");
		tableLoads.setColors(Color.BLACK, Color.GREEN);
		tableLoads.enable();
		Loading l = combinable.getLoading((String) (loadings.getSelectedItem()));
		
		if (l != null) {
			DoublePointValues valuesA = l.getElementLoads().get(edgeList.get(0)).get(0).getList().get(0).getLoads();
			DoublePointValues valuesB = l.getElementLoads().get(edgeList.get(0)).get(0).getList().get(1).getLoads();
			
			for (int i = 0; i < leftList.size(); i++) {
				try {
					tableLoads.setComponentValue(i, 1, valuesA.getDoublePointValue(i));
					tableLoads.setComponentValue(i, 2, valuesB.getDoublePointValue(i));
				} catch (NullPointerException e) {
					tableLoads.setComponentValue(i, 1, 0.0);
					tableLoads.setComponentValue(i, 2, 0.0);
				}
			}
		} else {
			for (int i = 0; i < leftList.size(); i++) {
				tableLoads.setComponentValue(i, 1, 0.0);
				tableLoads.setComponentValue(i, 2, 0.0);			
			}
		}
		
		
		return panelLoads;
	}
    	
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

	private void updateLineLoads(){
					
		if (loadings.getSelectedItem() != null) {
			if (this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads().keySet().contains(edgeList.get(0).getId())) {
				lineLoadsList = this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads().get(edgeList.get(0).getId());
			}
		}
		
		for (int i = 0; i < lineLoadsList.size(); i++) {
			if (lineLoadsList.get(i) instanceof LineLoad) {
				lineLoads.addItem(lineLoadsList.get(i));
			}
		}				

		if (lineLoadsList.size() != 0) {
			lineLoads.setSelectedIndex(0);
		}		
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			
			try {
											
				for (int i = 0; i < edgeList.size(); i++) {
						ArrayList<DomainLoad> domainLoads = new ArrayList<DomainLoad>();
						
						DoublePointValues valuesA = new DoublePointValues();
						DoublePointValues valuesB = new DoublePointValues();
						for (int k = 0; k < leftList.size(); k++) {
							valuesA.addPointValue((Double) tableLoads.getComponentValue(k, 1));
							valuesB.addPointValue((Double) tableLoads.getComponentValue(k, 2));
						}
						
						domainLoads.add(new LineLoad());
						
						
						this.combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads().put(edgeList.get(i).getId(), null);
										
				}
				
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
				this.dispose();
				
			} catch (NumberFormatException exc) {
				JOptionPane.showMessageDialog(this, "Some values weren't correctly entered.", "Error Message", JOptionPane.ERROR_MESSAGE);
			}
			
		} else if (e.getSource() == btnCancel) {
			
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
			this.dispose();
			
		} else if (e.getSource() == btnNewLoading) {
		//	Command cmd = new CreateNewLoadingCommand(intFrame, loadings);
	//		cmd.execute();
						
		} else if (e.getSource() == loadings) {
			
			lineLoadsList = combinable.getLoading((String) loadings.getSelectedItem()).getElementLoads().get(edgeList.get(0)); 
			
			this.updateLineLoads();
			
		} else if (e.getSource() == btnNewLineLoad) {
			Command cmd = new CreateNewLineLoadCommand(intFrame, lineLoads);
			cmd.execute();
			
		} else if (e.getSource() == lineLoads) {
			
		}
		
	}

	public void stateChanged(ChangeEvent e) {
		// TODO Auto-generated method stub
		
	}

	}

