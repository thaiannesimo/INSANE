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
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CircularCrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;
import br.ufmg.dees.insane.util.geometry.IVolume;

/**
 * @author Débora Cordeiro
 *
 */
public class DiscretizeRadialCrossSectionDialog extends JDialog {

//Variables declaration
	
	//fields
	private TextField fieldForR;
	private TextField fieldForA;
	//labels
	private JLabel labelR;
	private JLabel labelA;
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
	public DiscretizeRadialCrossSectionDialog(InternalInterfaceCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (CrossSectionViewState) this.intFrame.getViewGL().getViewStateJOGL();
		//this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		initComponents();
	}
	
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		this.setSize(new Dimension(250, 190));
		this.setPreferredSize(new Dimension(250, 190));
		this.setMaximumSize(new Dimension(250, 190));
		this.setMinimumSize(new Dimension(250, 190));

		this.setResizable(false);
		this.setTitle("Discretize Radial Cross Section");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
	
		getContentPane().setLayout(null);
		
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null,"Number of divisions",
				TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 230, 115);
		getContentPane().add(panel);
		
		//labels
		// Ray
		labelR = new JLabel();
		labelR.setText("Radial Divisions: ");
		labelR.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelR);
		labelR.setBounds(10, 20, 100, 25);
		// y
		labelA = new JLabel();
		labelA.setText("Angular Divisions: ");
		labelA.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelA);
		labelA.setBounds(10, 50, 100, 25);
				
		//fields
		fieldForR = new TextField();
		fieldForR .setText("10");
		fieldForR .setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForR);
		fieldForR .setBounds(110, 20, 50, 25);
		
		fieldForA = new TextField();
		fieldForA.setText("10");
		fieldForA.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForA);
		fieldForA.setBounds(110, 50, 50, 25);
	
		// OK button
		okButton = new JButton();
		
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(30, 130, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				CircularCrossSectionGeometricModel CCS = new CircularCrossSectionGeometricModel();	
				//CCS = ((CrossSectionController)intFrame.getViewGL().getControllerJOGL()).getCrossSection();
				
				double R = CCS.getR();
				IPoint3d C = CCS.getP();
				
				double divR = Integer.parseInt(fieldForR.getText());
				double dr = R / divR;
						
				double divA = Integer.parseInt(fieldForA.getText());
				double dA = 2*Math.PI/ divA;
				
				double dz = 1.0;
				
				
				
				ArrayList<MaterialPoint> materialPointList = new ArrayList<MaterialPoint>();
				ArrayList<IPolygon> polyList = new ArrayList<IPolygon>();
				
				for (int i = 0; i < divR; i++) {
					for (int j = 0; j < divA; j++) {
					
						MaterialPoint MatPointP = new MaterialPoint();
						IPoint3d P = new IPoint3d(C.getX() + dr/2*Math.cos(dA/2*(i+1)), C.getY() + dr/2*Math.sin(dA/2*(j+1)), 0.0);
						MatPointP.setPoint(P);
					
							// 1 polygon for each material point
//							ArrayList<IPoint3d> mPPointsList = new ArrayList<IPoint3d>();
//							IPoint3d p1 = new IPoint3d(minX + (i + 1) * dx, minY + (j + 1) * dy, 0.0);
//							IPoint3d p2 = new IPoint3d(minX + (i + 1) * dx,	minY + j * dy, 0.0);
//							IPoint3d p3 = new IPoint3d(minX + i * dx, minY + j * dy, 0.0);
//							IPoint3d p4 = new IPoint3d(minX + i * dx, minY + (j + 1) * dy, 0.0);
//
//							mPPointsList.add(p1);
//							mPPointsList.add(p2);
//							mPPointsList.add(p3);
//							mPPointsList.add(p4);
//
//							IPolygon PD = new IPolygon(mPPointsList);
//							polyList.add(PD);

						
					}									
				}
				
				
				DiscreteCrossSectionModel DCS = new DiscreteCrossSectionModel();
				DCS.getDG().setMaterialPoints(materialPointList);
				DCS.setPolyList(polyList);
				
			
			System.out.println(" I Discretize!");
			
			InternalInterfaceDiscreteCrossSection discreteIntFrame = new InternalInterfaceDiscreteCrossSection();
			discreteIntFrame.setModel(DCS);
			intFrame.getOwner().addInternalFrame(discreteIntFrame);
			
			close();
				
			}
		});
		
		// Cancel button
        cancelButton = new JButton();
		cancelButton.setText("Cancel");
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(cancelButton);
		cancelButton.setBounds(140, 130, 80, 25);
		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});
				
	}//end of initComponents
	
	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}
	
	
	public double calculeMaxX(ArrayList<IPoint3d> pointList){
		double maxX = pointList.get(0).getX();
		for (int i = 0; i < pointList.size(); i++) {
			
			if (pointList.get(i).getX() >= maxX) {
									
			    maxX = pointList.get(i).getX();
									
			}//end of if
		}// end of for
		return maxX;
	}// end of cauculeMaxX
	
	public double calculeMaxY(ArrayList<IPoint3d> pointList){
		double maxY = pointList.get(0).getY();
		for (int i = 0; i < pointList.size(); i++) {
			
			if (pointList.get(i).getY() >= maxY) {
									
			    maxY = pointList.get(i).getY();
									
			}//end of if
		}// end of for
		return maxY;
	}// end of cauculeMaxY
	
	public double calculeMinX(ArrayList<IPoint3d> pointList){
		double minX = pointList.get(0).getX();
		for (int i = 0; i < pointList.size(); i++) {
			
			if (pointList.get(i).getX() <= minX) {
									
			    minX = pointList.get(i).getX();
									
			}//end of if
		}// end of for
		return minX;
	}// end of cauculeMinX
	
	public double calculeMinY(ArrayList<IPoint3d> pointList){
		double minY = pointList.get(0).getY();
		for (int i = 0; i < pointList.size(); i++) {
			
			if (pointList.get(i).getY() <= minY) {
									
			    minY = pointList.get(i).getY();
									
			}//end of if
		}// end of for
		return minY;
	}// end of cauculeMinY
}
