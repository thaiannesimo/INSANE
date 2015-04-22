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

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.Date;
import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration.VariableDistanceBoundary;
import br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration.VariableDistanceCavendish;

/**
 * @author gabriel
 * 
 */
public class DefineRefiningGenerateMeshDialog extends JDialog implements ActionListener {


	/**
	 * @param parent 
	 * @param modal 
	 */
	public DefineRefiningGenerateMeshDialog(InternalInterfacePlaneMesh parent, boolean modal) {
		super(parent.getOwner(), modal);
		clearAll();
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		//this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		initComponents();
	}

	private static final long serialVersionUID = 1L;


	// labels
	private JLabel label1;

	// fields
	private DecimalField fieldSmoothLevel;

	//sliders
	private JSlider sliderSmoothLevel;

	// buttons
	private JRadioButton exp;
	private JRadioButton pol;
	private JButton okButton;
	private JButton closeButton;

	// panel
	private JPanel panelCenterDecision;


	private InternalInterfacePlaneMesh intFrame;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	private double smoothLevel;
	//private ResourceBundle bundle;

	/**
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);


		Dimension dim = new Dimension(450, 200);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel center decision
		panelCenterDecision = new JPanel();
		panelCenterDecision.setLayout(null);
		panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, "Refining algorithms", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelCenterDecision.setBounds(5, 5, 440, 120);
		getContentPane().add(panelCenterDecision);

		// exp radio button
		exp = new JRadioButton();
		exp.setText("EXP");
		exp.setFont(new Font("Arial", Font.PLAIN, 11));
		exp.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		exp.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (exp.isSelected()) {
					exp.setSelected(true);
					pol.setSelected(false);
					label1.setEnabled(false);
					sliderSmoothLevel.setEnabled(false);
				} else if (!pol.isSelected()) {
					exp.setSelected(true);
					label1.setEnabled(false);
					sliderSmoothLevel.setEnabled(false);
				}
			}
		});
		exp.setMargin(new Insets(0, 0, 0, 0));
		panelCenterDecision.add(exp);
		exp.setBounds(20, 20, 260, 20);

		// pol radio button
		pol = new JRadioButton();
		pol.setText("POL");
		pol.setFont(new Font("Arial", Font.PLAIN, 11));
		pol.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		pol.setSelected(true);
		pol.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (pol.isSelected()) {
					pol.setSelected(true);							
					exp.setSelected(false);
					label1.setEnabled(true);
					sliderSmoothLevel.setEnabled(true);
				} else if (!exp.isSelected()) {
					pol.setSelected(true);
					label1.setEnabled(true);
					sliderSmoothLevel.setEnabled(true);
				}
			}
		});
		pol.setMargin(new Insets(0, 0, 0, 0));
		panelCenterDecision.add(pol);
		pol.setBounds(20, 60, 50, 20);		

		// label 1
		label1 = new JLabel();
		label1.setText("Smoothness level");
		label1.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label1);
		label1.setBounds(120, 70, 150, 25);
		panelCenterDecision.add(label1);


		//		// field number of divisions
		//		fieldSmoothLevel = new DecimalField();
		//		fieldSmoothLevel.setText("1.0");
		//		fieldSmoothLevel.setFont(new Font("Arial", Font.PLAIN, 11));
		//		getContentPane().add(fieldSmoothLevel);
		//		fieldSmoothLevel.setBounds(210, 50, 50, 25);
		//		panelCenterDecision.add(fieldSmoothLevel);
		//		
		//		fieldSmoothLevel.addFocusListener(new FocusListener() {
		//
		//			public void focusGained(FocusEvent e) {
		//				fieldSmoothLevel.setSelectionStart(0);
		//				fieldSmoothLevel.setSelectionEnd(fieldSmoothLevel.getText().length());
		//			}
		//
		//
		//
		//			public void focusLost(FocusEvent e) {
		//				// TODO Auto-generated method stub
		//			}
		//
		//		});

		sliderSmoothLevel = new JSlider(0, 20);		
		
		if (controller.getModel().getValues().containsKey("smooth")) {
			sliderSmoothLevel.setValue((Integer) controller.getModel().getValue("smooth"));
		}
		
		sliderSmoothLevel.setBounds(230, 70, 200, 40);
		getContentPane().add(sliderSmoothLevel);
		//sliderSmoothLevel.addChangeListener(this);
		sliderSmoothLevel.setMinorTickSpacing(1);
		sliderSmoothLevel.setMajorTickSpacing(5);
		sliderSmoothLevel.setPaintTicks(true);
		sliderSmoothLevel.setPaintLabels(true);
		panelCenterDecision.add(sliderSmoothLevel);



		// ok button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(110, 130, 80, 25);		

		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				boolean ok = true;
				try {
					double s = (double) 5 * sliderSmoothLevel.getValue();
					smoothLevel = 0.0005 * Math.pow(s, 2.0) - 0.015 * s + 0.5;
					//smoothLevel = Double.parseDouble(fieldSmoothLevel.getText());
				} catch (Exception e) {
					smoothLevel = 0;
					ok = false;
				}

				if (ok) {

					HalfEdgeDataStructure original = new HalfEdgeDataStructure();

					if (controller.getModel().getValues().containsKey("originalDataStructure")) {
						original = (HalfEdgeDataStructure) controller.getModel().getValue("originalDataStructure");
					} else {
						original = controller.getModel();
					}

					intFrame.getView().getViewStateJOGL().getVertexVisualizable().setIsOn(false);
					controller.deSelectAll();

					double tStart = new Date().getTime();

					VariableDistanceBoundary boundary = new VariableDistanceBoundary(original.getFacesList().getFirst(), original, exp.isSelected(), smoothLevel);
					boundary.divideBoundary();

					double tEnd = new Date().getTime();
					double executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("boundary: " + executionTime);

					tStart = new Date().getTime();

					VariableDistanceCavendish cavendish = new VariableDistanceCavendish(boundary);
					cavendish.fillNodes();
					cavendish.fillHEDS();

					controller.setModel(cavendish.getNewDataStructure());

					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("cavendish: " + executionTime);

					tStart = new Date().getTime();

					LinkedList<Vertex> inverted = new LinkedList<Vertex>();
					int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
					do {
						inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
						i += -1;
					} while (i >= 0);

					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("invert: " + executionTime);

					tStart = new Date().getTime();

					double tol = boundary.getMinDist() * 0.000000001;
					Delaunay delaunay = new Delaunay(inverted);
					delaunay.setTolerance(tol);
					delaunay.compute();


					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("delaunay: " + executionTime);

					tStart = new Date().getTime();

					for (int j = 0; j < delaunay.getTris().size(); j++) {
						if (!boundary.checkBoundary(delaunay.getTriBaricenter(j))) {
							delaunay.getTris().remove(j);
							j--;
						}
					}

					controller.setModel(delaunay.fillHalfEdge());
					controller.getModel().setValue("originalDataStructure", original);
					controller.getModel().setValue("smooth", sliderSmoothLevel.getValue());

					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("remove: " + executionTime);

					intFrame.getView().getViewStateJOGL().getVertexStateVisualizable().setIsOn(false);
					controller.deSelectAll();
					da.recompose();
					da.display();
					close();
				}
			}
		});

		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(255, 130, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				close();
			}
		});
	}

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/**
	 * Clears the initial variables.
	 */
	private void clearAll() {
		intFrame = null;
		controller = null;
		da = null;
		//bundle = null;

	}

	/* 
	 * 
	 */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub

	}

}
