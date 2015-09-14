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
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.mesh.constructors.LBRefinementMeshConstructor;
import br.ufmg.dees.insane.ui.rich.mesh.constructors.PBRefinementMeshConstructor;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The dialog to choose the refining method and start the mesh generation.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since July, 2015.
 */
public class RefineMeshDialog extends JDialog implements ActionListener {

	/**
	 * The constructor of this class.
	 * @param parent The parent.
	 * @param modal 
	 * @param p The point.
	 */
	public RefineMeshDialog(InternalInterfacePlaneMesh parent, boolean modal, IPoint3d p1) {
		super(parent.getOwner(), modal);
		clearAll();
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		initComponents();
		this.p1 = p1;
	}
	
	public RefineMeshDialog(InternalInterfacePlaneMesh parent, boolean modal, IPoint3d p1, IPoint3d p2) {
		super(parent.getOwner(), modal);
		clearAll();
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		initComponents();
		this.p1 = p1;
		this.p2 = p2;
	}
	
	public RefineMeshDialog(InternalInterfacePlaneMesh parent, boolean modal, ArrayList<IPoint3d> TESTE) {
		super(parent.getOwner(), modal);
		clearAll();
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		initComponents();
		this.TESTE = TESTE;
	}

	private static final long serialVersionUID = 1L;


	private IPoint3d p1 = null;	
	private IPoint3d p2 = null;
	private ArrayList<IPoint3d> TESTE;


	// labels
	private JLabel label1;
	private JLabel label2;
	private JLabel label3;

	// fields
	private DecimalField fieldRange;
	private DecimalField fieldRate;

	//sliders
	private JSlider sliderSmoothLevel;

	// fields
	private DecimalField fieldSL;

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


		Dimension dim = new Dimension(470, 200);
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
		panelCenterDecision.setBounds(5, 5, 460, 120);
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
		label2 = new JLabel();
		label2.setText("Range: ");
		label2.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label2);
		label2.setBounds(20, 30, 50, 20);
		panelCenterDecision.add(label2);

		// label 3
		label3 = new JLabel();
		label3.setText("Rate: ");
		label3.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label3);
		label3.setBounds(20, 60, 50, 20);
		panelCenterDecision.add(label3);		

		sliderSmoothLevel = new JSlider(0, 100);		
		sliderSmoothLevel.setBounds(180, 70, 200, 40);
		getContentPane().add(sliderSmoothLevel);
		//sliderSmoothLevel.addChangeListener(this);
		sliderSmoothLevel.setMinorTickSpacing(10);
		sliderSmoothLevel.setMajorTickSpacing(20);
		sliderSmoothLevel.setPaintTicks(true);
		//sliderSmoothLevel.setPaintLabels(true);
		panelCenterDecision.add(sliderSmoothLevel);
		
		ChangeListener changeListener = new ChangeListener() {
			public void stateChanged(ChangeEvent changeEvent) {
				if (!sliderSmoothLevel.getValueIsAdjusting()) {
					System.out.println(sliderSmoothLevel.getValue());
					double sParam = (double) new Integer(sliderSmoothLevel.getValue());
					double s = 0.5 + sParam * 0.01;
					//double s = 0.0005 * Math.pow(sParam, 2.0) - 0.015 * sParam + 0.5;
					s = Math.round(s * 10000.0) / 10000.0;
					fieldSL.setText(s + "");
				}
			}
		};
		sliderSmoothLevel.addChangeListener(changeListener);


		//field smooth level
		fieldSL = new DecimalField();
		if (controller.getModel().getValues().containsKey("smooth")) {
			fieldSL.setText("" + ((Double) controller.getModel().getValue("smooth")));
		} else {
			fieldSL.setText("1.0");
		}
		fieldSL.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(fieldSL);
		fieldSL.setBounds(390, 70, 50, 20);
		panelCenterDecision.add(fieldSL);

		fieldSL.addFocusListener(new FocusListener() {

			public void focusGained(FocusEvent e) {
				fieldSL.setSelectionStart(0);
				fieldSL.setSelectionEnd(fieldSL.getText().length());
			}

			public void focusLost(FocusEvent e) {
				// TODO Auto-generated method stub
			}

		});

		// ok button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(110, 130, 80, 25);		

		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				HalfEdgeDataStructure original = new HalfEdgeDataStructure();
				original = controller.getModel();

				//intFrame.getView().getViewStateJOGL().getVertexVisualizable().setIsOn(false);
				controller.deSelectAll();

				double range = Double.parseDouble(fieldRange.getText());
				double rate = Double.parseDouble(fieldRate.getText());
				
				double sL = Double.parseDouble(fieldSL.getText());
				
//				if (p2 == null) {
//					
//					//PBRefinementMeshConstructor meshConstructor = new PBRefinementMeshConstructor(controller, original, p1, range, rate, false, sL);
//					LBRefinementMeshConstructor meshConstructor = new LBRefinementMeshConstructor(controller, original, p1, null, range, rate, sL);
//					Thread threadMesh = new Thread(meshConstructor);
//
//					GeneratingMeshDialog dlg = new GeneratingMeshDialog(intFrame, threadMesh, false);
//					meshConstructor.setDlg(dlg);
//
//					threadMesh.start();
//					
//				} else {
					
					//LBRefinementMeshConstructor meshConstructor = new LBRefinementMeshConstructor(controller, original, p1, p2, range, rate, sL);
					LBRefinementMeshConstructor meshConstructor = new LBRefinementMeshConstructor(controller, original, TESTE, range, rate, sL);
					Thread threadMesh = new Thread(meshConstructor);

					GeneratingMeshDialog dlg = new GeneratingMeshDialog(intFrame, threadMesh, false);
					meshConstructor.setDlg(dlg);

					threadMesh.start();
					
				//}
				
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