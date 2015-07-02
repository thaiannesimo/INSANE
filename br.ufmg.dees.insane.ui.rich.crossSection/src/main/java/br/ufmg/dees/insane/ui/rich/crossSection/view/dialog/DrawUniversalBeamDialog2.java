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
package br.ufmg.dees.insane.ui.rich.crossSection.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDegeneration;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.ICrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJOGLViewState;

/** This is the dialog box for the Universal Beam Command. 
 * @author Carlos Henrique Belem Vilela & Debora Cordeiro; Edicted: Procopio, Carlos & Amorim, Maria & Sales, Gabriel (02/07/2015).
 * @since September 2008
 */

public class DrawUniversalBeamDialog2 extends JDialog {
		
	private static final long serialVersionUID = 1L;
	private ResourceBundle bundle;
	
	//Variables declaration
		
	//fields
	private DecimalField fieldForFlangeThickness;
	private DecimalField fieldForWebThickness;
	private DecimalField fieldForFlangeLength;
	private DecimalField fieldForWebLength;
	//labels
	private JLabel labelFlangeThickness;
	private JLabel labelWebThickness;
	private JLabel labelFlangeLength;
	private JLabel labelWebLength;
	//buttons
	private JButton okButton;
	private JButton cancelButton;
	//panels
	private JPanel panel1;
	private JPanel panel2;
	
	private InternalInterfaceDegeneration intFrame;
	private GeoJOGLViewState state;


	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawUniversalBeamDialog2(InternalInterfaceDegeneration parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (GeoJOGLViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
		initComponents();
	}
	/**
	 * This method initializes the dialog.
	 */
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		this.setSize(new Dimension(270, 160));
		this.setPreferredSize(new Dimension(270, 160));
		this.setMaximumSize(new Dimension(270, 160));
		this.setMinimumSize(new Dimension(270, 160));

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgDUBTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
	
		getContentPane().setLayout(null);
		
		panel1 = new JPanel();
		panel1.setLayout(null);
		panel1.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDUBPPanel1"),
				TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel1.setBounds(5, 5, 110, 80);
		getContentPane().add(panel1);
		
		panel2 = new JPanel();
		panel2.setLayout(null);
		panel2.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDUBPPanel2"),
				TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel2.setBounds(125, 5, 110, 80);
		getContentPane().add(panel2);
		
		//labels
		//flange thickness
		labelFlangeThickness = new JLabel();
		labelFlangeThickness.setText(bundle.getString("dlgDUBLLabelFlangeThickness"));
		labelFlangeThickness.setFont(new Font("Arial", Font.PLAIN, 11));
		panel1.add(labelFlangeThickness);
		labelFlangeThickness.setBounds(10, 20, 40, 25);
		//web thickness
		labelWebThickness = new JLabel();
		labelWebThickness.setText(bundle.getString("dlgDUBLLabelWebThickness"));
		labelWebThickness.setFont(new Font("Arial", Font.PLAIN, 11));
		panel1.add(labelWebThickness);
		labelWebThickness.setBounds(10, 50, 40, 25);
		//flange length
		labelFlangeLength = new JLabel();
		labelFlangeLength.setText(bundle.getString("dlgDUBLLabelFlangeLength"));
		labelFlangeLength.setFont(new Font("Arial", Font.PLAIN, 11));
		panel2.add(labelFlangeLength);
		labelFlangeLength.setBounds(10, 20, 40, 25);
		//web length
		labelWebLength = new JLabel();
		labelWebLength.setText(bundle.getString("dlgDUBLLabelWebLength"));
		labelWebLength.setFont(new Font("Arial", Font.PLAIN, 11));
		panel2.add(labelWebLength);
		labelWebLength.setBounds(10, 50, 40, 25);
	
		//fields
		fieldForFlangeThickness = new DecimalField();
		fieldForFlangeThickness.setText("0.0");
		fieldForFlangeThickness.setFont(new Font("Arial", Font.PLAIN, 11));
		panel1.add(fieldForFlangeThickness);
		fieldForFlangeThickness.setBounds(50, 20, 50, 25);
		
		fieldForWebThickness = new DecimalField();
		fieldForWebThickness.setText("0.0");
		fieldForWebThickness.setFont(new Font("Arial", Font.PLAIN, 11));
		panel1.add(fieldForWebThickness);
		fieldForWebThickness.setBounds(50, 50, 50, 25);
		
		fieldForFlangeLength = new DecimalField();
		fieldForFlangeLength.setText("0.0");
		fieldForFlangeLength.setFont(new Font("Arial", Font.PLAIN, 11));
		panel2.add(fieldForFlangeLength);
		fieldForFlangeLength.setBounds(50, 20, 50, 25);
		
		fieldForWebLength = new DecimalField();
		fieldForWebLength.setText("0.0");
		fieldForWebLength.setFont(new Font("Arial", Font.PLAIN, 11));
		panel2.add(fieldForWebLength);
		fieldForWebLength.setBounds(50, 50, 50, 25);
					
		// OK button
		okButton = new JButton();
		
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(25, 95, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
			
				double wThic = Double.parseDouble(fieldForWebThickness.getText());
				double fThic = Double.parseDouble(fieldForFlangeThickness.getText());
				double wLen = Double.parseDouble(fieldForWebLength.getText());
				double fLen = Double.parseDouble(fieldForFlangeLength.getText());
				
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).clearComposers();
				
			ICrossSectionGeometricModel cS = new ICrossSectionGeometricModel(wThic, fThic, wLen, fLen);
			
			if (state.isZLocked()) {
				for (int i = 0; i < cS.getDataStructure().getVerticesList().size(); i++) {
					cS.getDataStructure().getVerticesList().get(i).getCoords().setZ(state.getZ());
				}					
			}
			
//			((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setCrossSection(cS);
//			((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setCrossSection(cS);
//			((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setCrossSection(cS);
//			((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setCrossSection(cS);
//			((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).fit();
//			 ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
//			 ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
//			 ((IViewJOGL) intFrame.getView()).getControllerJOGL().setModel(((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSection().getDataStructure());
//						
//			close();
			
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setModel(cS.getDataStructure());
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().getDataStructure().setEdgesList(cS.getDataStructure().getEdgesList());
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().getDataStructure().setFacesList(cS.getDataStructure().getFacesList());
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer();			
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).fit();
			 ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
			 ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
						
			close();
			
					
			}
			
		});
		
		// Cancel button
        cancelButton = new JButton();
		cancelButton.setText("Cancel");
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(cancelButton);
		cancelButton.setBounds(145, 95, 80, 25);
		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});
				
	} //end of initComponents
	
	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}
	/**
	 * @return the state
	 */
	public GeoJOGLViewState getState() {
		return state;
	}
	/**
	 * @param state the state to set
	 */
	public void setState(GeoJOGLViewState state) {
		this.state = state;
	}
	
}
