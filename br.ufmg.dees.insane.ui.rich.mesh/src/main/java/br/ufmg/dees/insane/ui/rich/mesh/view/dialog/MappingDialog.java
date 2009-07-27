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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;

/** This class represents a dialog to Lofting and Bilinear mapping.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 14/12/2007
 * @version 20/12/2007
 */
public class MappingDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int optionButton = CANCEL_OPTION;
    private JButton btnOk, btnCancel;
    private int w;
    private Container container;
    private ResourceBundle bundle;
	private InsaneInterface frame;
	private JComboBox elementType = new JComboBox();
	private JPanel panelImage;
	private int pointsByElement = 4;
	private int pointsBySide = 2;
	private String elemShape = "Q4";
	private int mapType = 3;
	private int tranversePoints = 3;
	private JTextField txtfTransv;
	
	private static ImageIcon imgQ4 = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Shape_Q4.gif"));
	private static ImageIcon imgQ8 = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Shape_Q8.gif"));
	private static ImageIcon imgQ9 = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Shape_Q9.gif"));
	private static ImageIcon imgT3 = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Shape_T3.gif"));
	private static ImageIcon imgT6 = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Shape_T6.gif"));
	private static ImageIcon imgT10 = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Shape_T10.gif"));

//	****************************************************************************  	
    
	/**
	 * The default constructor.
	 * @param parent The InsaneInterface.
	 * @param mt The mapping type (1= Lofting, 2 = Trilinear, 3 = Bilinear).
	 */
    public MappingDialog(InsaneInterface parent, int mt) {
		this.frame = parent;
		this.mapType = mt;
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 200;
    	init();
    	this.setTitle(bundle.getString("cmdMakeRegion_msg0"));
    	this.setDimensionComponent(this, new Dimension(w, 375)); 
        this.setLocationRelativeTo(frame); 
        this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setVisible(true);
	}
    
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init() {
        container = getContentPane();
        container.add(BorderLayout.NORTH,  getMainPanel());
        container.add(BorderLayout.SOUTH,  getButtonsPanel());
	} 
    
//  ****************************************************************************  
    
    /** Return the main panel. 
     * @return The mainPanel.
     */
    private JPanel getMainPanel() {
        JPanel mainPanel = new JPanel();
	    this.setDimensionComponent(mainPanel, new Dimension(w, 305));
	    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    
	    mainPanel.add(getPanel1());
	    mainPanel.add(getPanel2());
	    mainPanel.add(getPanel3());

    	return mainPanel;
    }    
 
  
//  ****************************************************************************       
 
    /**
     * @return The panel1.
     */
    private JPanel getPanel1() {
    	
    	Dimension dimPanel1   = new Dimension(w, 55);
    	Dimension dimCombo    = new Dimension(w - 20, 25);

    	JPanel panel1 = new JPanel();
    	panel1.setLayout(new BoxLayout(panel1, BoxLayout.Y_AXIS));
    	panel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdMakeRegion_msg4")));
  		this.setDimensionComponent(panel1, dimPanel1);
  		
		elementType.addItem("Q4  - Lagrange 4 nodes");
		elementType.addItem("Q8  - Serendipity 8 nodes");
		elementType.addItem("Q9  - Lagrange 9 nodes");
		elementType.addItem("T3  - Triangle  3 nodes");
		elementType.addItem("T6  - Triangle  6 nodes");
		elementType.addItem("T10 - Triangle 10 nodes");
		elementType.setSelectedIndex(0);
		elementType.addActionListener(this);
		this.setDimensionComponent(elementType, dimCombo);
    
  		panel1.add(elementType);
        
    	return panel1;
    }
    
//  ****************************************************************************       
    
    /**
     * @return The panel2.
     */
    private JPanel getPanel2() {
    	
    	Dimension dimPanel2     = new Dimension(w, 195);
    	Dimension dimImgPanel   = new Dimension(w - 20, 160);

    	JPanel panel2 = new JPanel();
    	panel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0 , 0));
    	panel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdMakeRegion_msg8")));
  		this.setDimensionComponent(panel2, dimPanel2);
  		
    	panelImage = new JPanel();
	    this.setDimensionComponent(panelImage, dimImgPanel);
	    panelImage.setLayout(new FlowLayout(FlowLayout.CENTER, 0 , 0));
	    panelImage.setBorder(BorderFactory.createLoweredBevelBorder());
	    panelImage.setBackground(Color.BLACK);
	    panelImage.add(new JLabel(imgQ4));

  		panel2.add(panelImage);
        
    	return panel2;
    }    
    
//  ****************************************************************************       
    
    /**
     * @return The panel3.
     */
    private JPanel getPanel3() {
    	
    	Dimension dimPanel3   = new Dimension(w, 55);
    	Dimension dimLbl      = new Dimension(140, 25);
    	Dimension dimTxtF     = new Dimension(40, 25);

    	JPanel panel3 = new JPanel();
    	panel3.setLayout(new FlowLayout(FlowLayout.CENTER, 0 , 0));
    	panel3.setBorder(BorderFactory.createTitledBorder(bundle.getString("cmdMakeRegion_msg5")));
  		this.setDimensionComponent(panel3, dimPanel3);
  		
  		JLabel lbl = new JLabel(bundle.getString("cmdMakeRegion_msg6"));
  		this.setDimensionComponent(lbl, dimLbl);
  		txtfTransv = new JTextField("3");
  		this.setDimensionComponent(txtfTransv, dimTxtF);
    
  		panel3.add(lbl);
  		panel3.add(txtfTransv);
  		
  		if (mapType == 1) {
  			lbl.setEnabled(true);
  			txtfTransv.setEnabled(true);
  		} else {
  			lbl.setEnabled(false);
  			txtfTransv.setEnabled(false);
  		}
        
    	return panel3;
    }    
        
//  ****************************************************************************    
    
    /**
     * @return The panelButtons.
     */
    private JPanel getButtonsPanel() {
    	Dimension dimButtons  = new Dimension(85, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
	    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 10 , 3));
    	
        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, dimButtons);
        btnOk.addActionListener(this);

        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, dimButtons);
        btnCancel.addActionListener(this);
        getRootPane().setDefaultButton(btnCancel);
    	        
	    panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        
    	return panelButtons;
    }

//  ****************************************************************************
    	
    /** Sets the dimensions for the components. 
     * @param comp The Component.
     * @param dim The Dimension.
     */
    private void setDimensionComponent(Component comp, Dimension dim) {
    	comp.setSize(dim);
    	comp.setPreferredSize(dim);
    	comp.setMinimumSize(dim);
    	comp.setMaximumSize(dim);
    }       
    	
//  ****************************************************************************

    /** The actionPerformed method. 
     *@param e The ActionEvent.
     */
    public void actionPerformed(ActionEvent e) {

    	if (e.getSource() == btnOk) {
    		
    		this.tranversePoints = Integer.valueOf(this.txtfTransv.getText());
    		this.setVisible(false); 
        	this.optionButton = OK_OPTION;
        	
    	} else if (e.getSource() == elementType) {
    		switch (elementType.getSelectedIndex()) {	
			case 0:
				pointsByElement = 4;
				pointsBySide = 2;
				elemShape = "Q4";
				this.updateImage(imgQ4);
				break; 
			case 1:
				pointsByElement = 8;
				pointsBySide = 3;
				elemShape = "Q8";
				this.updateImage(imgQ8);
				break;
			case 2:
				pointsByElement = 9;
				pointsBySide = 3;
				elemShape = "Q9";
				this.updateImage(imgQ9);
				break;
			case 3:
				pointsByElement = 3;
				pointsBySide = 2;
				elemShape = "T3";
				this.updateImage(imgT3);
				break; 	
			case 4:
				pointsByElement = 6;
				pointsBySide = 3;
				elemShape = "T6";
				this.updateImage(imgT6);
				break;
			case 5:
				pointsByElement = 10;
				pointsBySide = 4;
				elemShape = "T10";
				this.updateImage(imgT10);
				break;
			default:
				break;
    		}	
    	} else { 
    		this.setVisible(false); 
        	this.optionButton = CANCEL_OPTION;
    	}  
    } 
    
//  ****************************************************************************
    
    /**
     * @param img The image that represents the shape of the element.
     */
    private void updateImage(ImageIcon img) {
    	panelImage.removeAll();
    	panelImage.add(new JLabel(img));
    	panelImage.updateUI();
    }
   
//  ****************************************************************************
    
    /**
     * @return the option_button.
     */
    public int getOptionButton() {
    	return this.optionButton;
    } 
    	
	
	/** Returns the number of points by element.
	 * @return pointsByElement variable.
	 */
	public int getPointsByElement() {
		return this.pointsByElement;
	}
	
	/**
	 * @return the pointsBySide
	 */
	public int getPointsBySide() {
		return pointsBySide;
	}  

	/**
	 * @return the elemShape
	 */
	public String getElemShape() {
		return elemShape;
	}

	/**
	 * @return the tranversePoints
	 */
	public int getTranversePoints() {
		return tranversePoints;
	}

//  ****************************************************************************
}
