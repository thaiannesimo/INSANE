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

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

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
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.mesh.meshRefinement.PBRefinementMeshConstructor;
import br.ufmg.dees.insane.ui.rich.mesh.nodeGeneration.VDCavendishMeshConstructor;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The dialog to choose the refining method and start the mesh generation.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since March, 2015.
 */
public class RefineMeshDialog extends JDialog implements ActionListener {


	/**
	 * @param parent 
	 * @param modal 
	 */
	public RefineMeshDialog(InternalInterfacePlaneMesh parent, boolean modal, IPoint3d p) {
		super(parent.getOwner(), modal);
		clearAll();
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		initComponents();
		this.p = p;
	}

	private static final long serialVersionUID = 1L;


	IPoint3d p;

	// labels
	private JLabel label1;
	private JLabel label2;
	private JLabel label3;

	// fields
	private DecimalField fieldRange;
	private DecimalField fieldRate;

	//sliders
	private JSlider sliderSmoothLevel;

	// buttons
	private JButton okButton;
	private JButton closeButton;

	// panel
	private JPanel panelCenterDecision;


	private InternalInterfacePlaneMesh intFrame;
	private ControllerJOGL controller;


	/**
	 * Initializes the dialog's components.
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);


		Dimension dim = new Dimension(400, 200);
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
		panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, "Refining parameters", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelCenterDecision.setBounds(5, 5, 390, 120);
		getContentPane().add(panelCenterDecision);

		//field range
		fieldRange = new DecimalField();
		fieldRange.setText("1.0");
		fieldRange.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(fieldRange);
		fieldRange.setBounds(70, 30, 50, 20);
		panelCenterDecision.add(fieldRange);

		fieldRange.addFocusListener(new FocusListener() {

			public void focusGained(FocusEvent e) {
				fieldRange.setSelectionStart(0);
				fieldRange.setSelectionEnd(fieldRange.getText().length());
			}

			public void focusLost(FocusEvent e) {
				// TODO Auto-generated method stub
			}

		});

		//field rate
		fieldRate = new DecimalField();
		fieldRate.setText("0.2");
		fieldRate.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(fieldRate);
		fieldRate.setBounds(70, 60, 50, 20);
		panelCenterDecision.add(fieldRate);

		fieldRate.addFocusListener(new FocusListener() {

			public void focusGained(FocusEvent e) {
				fieldRate.setSelectionStart(0);
				fieldRate.setSelectionEnd(fieldRate.getText().length());
			}



			public void focusLost(FocusEvent e) {
				// TODO Auto-generated method stub
			}

		});		

		// label 1
		label1 = new JLabel();
		label1.setText("Smoothness level");
		label1.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label1);
		label1.setBounds(180, 40, 200, 20);
		panelCenterDecision.add(label1);

		// label 2
		label1 = new JLabel();
		label1.setText("Range: ");
		label1.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label1);
		label1.setBounds(20, 30, 50, 20);
		panelCenterDecision.add(label1);

		// label 3
		label1 = new JLabel();
		label1.setText("Rate: ");
		label1.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label1);
		label1.setBounds(20, 60, 50, 20);
		panelCenterDecision.add(label1);

		//		// field smooth level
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

		sliderSmoothLevel.setBounds(180, 70, 200, 40);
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

				HalfEdgeDataStructure original = new HalfEdgeDataStructure();

				//				if (controller.getModel().getValues().containsKey("originalDataStructure")) {
				//					original = (HalfEdgeDataStructure) controller.getModel().getValue("originalDataStructure");
				//				} else {
				//					original = controller.getModel();
				//				}
				//
				//				controller.setModel(original);
				//				controller.getModel().setValue("originalDataStructure", original);
				//				controller.getModel().setValue("smooth", sliderSmoothLevel.getValue());

				original = controller.getModel();

				intFrame.getView().getViewStateJOGL().getVertexVisualizable().setIsOn(false);
				controller.deSelectAll();

				double range = Double.parseDouble(fieldRange.getText());
				double rate = Double.parseDouble(fieldRate.getText());

				PBRefinementMeshConstructor meshConstructor = new PBRefinementMeshConstructor(controller, original, p, range, rate, false, sliderSmoothLevel.getValue());
				Thread threadMesh = new Thread(meshConstructor);

				GeneratingMeshDialog dlg = new GeneratingMeshDialog(intFrame, threadMesh, false);
				meshConstructor.setDlg(dlg);

				threadMesh.start();					

				clearAll();
				close();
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
	}

	/**
	 *  @param e 
	 */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub

	}

}