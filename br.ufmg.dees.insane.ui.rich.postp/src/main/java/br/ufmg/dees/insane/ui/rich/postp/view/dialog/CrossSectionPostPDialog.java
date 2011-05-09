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
package br.ufmg.dees.insane.ui.rich.postp.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldStepPostp;
import br.ufmg.dees.insane.parser.HalfEdgeToGeoPostModel;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.ui.rich.postp.CrossSectionEfforts;
import br.ufmg.dees.insane.ui.rich.postp.DegenerationPostP;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;

/**This is the dialog box to choose the cross section to be shown. 
 * @author Débora Cordeiro
 * @since 2010 
 */
public class CrossSectionPostPDialog extends JDialog {

	//Variables declaration
	private static final long serialVersionUID = 1L;
//	private ResourceBundle bundle;

	//fields
	private TextField fieldForLength;
	private TextField fieldForX;
	
	//labels
	private JLabel labelLength;
	private JLabel labelX;
		
	//buttons
	private JButton okButton;
	private JButton cancelButton;

	private JPanel panel;
	private InternalInterfacePostp intFrame;
	private Face face;
	private Double distanceX = null;
	private double length;
	
	/**
	 * The Constructor method for this class.
	 * @param intFrame the internal interface
	 * @param face the face
	 * @param modal the modal
	 */
	public CrossSectionPostPDialog(Face face, InternalInterfacePostp intFrame, boolean modal) {
	//	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
		super(intFrame.getOwner(), modal);
		this.intFrame = intFrame;
		this.face = face;
		this.length = face.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge().getLength();
		initComponents();
	}
	
	/**
	 * The method initializes this dialog.
	 */
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		this.setSize(new Dimension(230, 135));
		this.setPreferredSize(new Dimension(230, 135));
		this.setMaximumSize(new Dimension(230, 135));
		this.setMinimumSize(new Dimension(230, 135));

		this.setResizable(false);
		this.setTitle("Cross Section Post P");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 210, 70);
		getContentPane().add(panel);

		//labels
		
		// Length
		labelLength = new JLabel();
		labelLength.setText("Length:");
		labelLength.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelLength);
		labelLength.setBounds(10, 10, 100, 25);
		
		// x
		labelX = new JLabel();
		labelX.setText("Distance x:");
		labelX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelX);
		labelX.setBounds(10, 40, 100, 25);
		
		//fields
		fieldForLength = new TextField();
		fieldForLength.setText("" + length);
		fieldForLength.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForLength);
		fieldForLength.setBounds(120, 10, 80, 25);
		fieldForLength.setEditable(false);
		
		fieldForX = new TextField();
		fieldForX.setText("10");
		fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForX);
		fieldForX.setBounds(120, 40, 80, 25);
		
		// OK button
		okButton = new JButton();

		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(10, 80, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				if (Double.parseDouble(fieldForX.getText()) <= length) {
					distanceX = Double.parseDouble(fieldForX.getText());
					CrossSectionEfforts cse = new CrossSectionEfforts(face, distanceX);
					double[] efforts = cse.getEfforts();
							
					double n = efforts[0];
					double vy = efforts[1];
					double vz = efforts[2];
					double t = efforts[3];
					double my = efforts[4];
					double mz = efforts[5];
					
					String key = (String) face.getValue("DEGENERATION");
					
					DegenerationPostP dgPP = new DegenerationPostP(n, vy, vz, t, my, mz);
					dgPP.setDataStructure(((FramedStaticLinearAnalysis) ((InternalInterface) intFrame).getCombinable())
							.getDegenerationsDataStructureMap().get(key));
					
					dgPP.calculeStress();
					
					HalfEdgeDataStructure crossSection = dgPP.getDataStructure();
						
					HalfEdgeToGeoPostModel parser = new HalfEdgeToGeoPostModel(crossSection);
					OldStepPostp step = new OldStepPostp();
					step.addGeoPostpModel(parser.getGeoPostpModel());

					OldPostpModel postpModel = new OldPostpModel();
					postpModel.addStep(step);
					postpModel.setLabel("CrossSection");
					
					InternalInterfacePostp newintFrame = new InternalInterfacePostp();
					newintFrame.validate();
					newintFrame.setPostpModel(postpModel);
					newintFrame.setModel(step);
					newintFrame.setTitle(postpModel.getLabel());
					intFrame.getOwner().addInternalFrame(newintFrame);
					newintFrame.toFront();
					
					//PostpViewState state = (PostpViewState) (intFrame).getView().getViewState();
					
					//setting the contours configurations (on/off)
//					state.getElementsPlotContoursViewState().setIsOn(true);
//					state.getElementsPlotContoursViewState().setContourOnOff(false);
//					state.getElementsPlotContoursViewState().setDiscontinuosContourOnOff(true);
//					state.getNodalsPlotContoursViewState().setIsOn(false);
//					state.getNodalsPlotContoursViewState().setContourOnOff(false);
//					state.getNodalsPlotContoursViewState().setContourMeshStateOnOff(false);
					
//					state.getElementsPlotContoursViewState().setKeyValue(this.textField1.getText());
//					((PostpController) intFrame.getView().getController()).setKey(this.textField1.getText());
//					
//					this.state.setFracDigits(this.precision.getSelectedIndex());
//					state.getScaleColorsViewState().setScaleContoursOnOff(true);
					// ((PostpController)(this.intFrame).getView().getController()).width
					// = 2;
					((PostpController) (newintFrame).getView().getController()).compose();
					(newintFrame).getView().getDrawingArea().repaint();
					close();
				} else {
					JOptionPane.showMessageDialog(panel,  "This distance is not valid", "Error", JOptionPane.ERROR_MESSAGE);
				}
				
			}
		});

		// Cancel button
		cancelButton = new JButton();
		cancelButton.setText("Cancel");
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(cancelButton);
		cancelButton.setBounds(125, 80, 80, 25);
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
	 * @return the distanceX
	 */
	public double getDistanceX() {
		return distanceX;
	}

	/**
	 * @param distanceX the distanceX to set
	 */
	public void setDistanceX(double distanceX) {
		this.distanceX = distanceX;
	}
	
}
