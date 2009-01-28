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
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.GenericPolygonCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.RectangularCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/** This is the dialog box for the DrawRectangle Command.This dialog allows the 
 * user to draw a rectangle by giving it's height and base.
 * @author Débora Cordeiro
 * @since 2008
 */
public class DrawRectangleDialog extends JDialog {

	//Variables declaration
	
	private static final long serialVersionUID = 1L;
	private ResourceBundle bundle;
	
	//fields
	private DecimalField fieldForBase;
	private DecimalField fieldForHeight;
	//labels
	private JLabel labelBase;
	private JLabel labelHeight;
	//buttons
	private JButton okButton;
	private JButton cancelButton;
	
	private JPanel panel;
	private InternalInterfaceCrossSection intFrame;
	private CrossSectionViewState state;
		
	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawRectangleDialog(InternalInterfaceCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
		initComponents();
	}
	
	/**
	 * This method initializes the dialog.
	 */
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		this.setSize(new Dimension(250, 105));
		this.setPreferredSize(new Dimension(250, 105));
		this.setMaximumSize(new Dimension(250, 105));
		this.setMinimumSize(new Dimension(250, 105));

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgDRTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
	
		getContentPane().setLayout(null);
		
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "",
				TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 230, 40);
		getContentPane().add(panel);
		
		//labels
		// base
		labelBase = new JLabel();
		labelBase.setText(bundle.getString("dlgDRLLabelBase"));
		labelBase.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelBase);
		labelBase.setBounds(10, 10, 50, 25);
		// height 
		labelHeight = new JLabel();
		labelHeight.setText(bundle.getString("dlgDRLLabelHeight"));
		labelHeight.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelHeight);
		labelHeight.setBounds(120, 10, 40, 25);
				
		//fields
		fieldForBase = new DecimalField();
		fieldForBase.setText("0.0");
		fieldForBase.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForBase);
		fieldForBase.setBounds(50, 10, 50, 25);
		
		fieldForHeight = new DecimalField();
		fieldForHeight.setText("0.0");
		fieldForHeight.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForHeight);
		fieldForHeight.setBounds(160, 10, 50, 25);
		
		
		// OK button
		okButton = new JButton();
		
		okButton.setText(bundle.getString("dlgDRBtnOk"));
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(30, 50, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).clearCS();

				double b = Double.parseDouble(fieldForBase.getText());
				double h = Double.parseDouble(fieldForHeight.getText());
				
				CrossSectionGeometricModel clearCS = new GenericPolygonCrossSectionGeometricModel();
				((CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL()).getPolygonVisualizable().setIsOn(true);
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setCrossSection(clearCS);
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSectionComposer().setCrossSection(clearCS);
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setCrossSection(clearCS);
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setCrossSection(clearCS);
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setCrossSection(clearCS);
				
				
				
				RectangularCrossSectionGeometricModel cS = new RectangularCrossSectionGeometricModel(b, h);
				
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setCrossSection(cS);
			   //	((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSectionComposer().setCrossSection(cS);
				
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setCrossSection(cS);
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setCrossSection(cS);
								
				((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).fit();			
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				
			    //test		
			    System.out.println(" I draw polygons!");
			    
			    close();	   		
			}
		});
		
		// Cancel button
        cancelButton = new JButton();
		cancelButton.setText(bundle.getString("dlgDRBtnCancel"));
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(cancelButton);
		cancelButton.setBounds(140, 50, 80, 25);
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
}
