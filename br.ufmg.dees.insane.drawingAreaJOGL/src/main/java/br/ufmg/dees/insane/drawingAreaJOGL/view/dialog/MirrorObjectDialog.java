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

package br.ufmg.dees.insane.drawingAreaJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to mirror an object.
 * @author Vilela, Carlos Henrique Belem
 * @since 06 mar 2009
 */
public class MirrorObjectDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelPosition;

	// fields
	private DecimalField fieldPosition;

	// buttons
	private JButton buttonOk;
	private JButton buttonCancel;

	// radio buttons
	private JRadioButton radioButtonXY;
	private JRadioButton radioButtonXZ;
	private JRadioButton radioButtonYZ;

	// check boxes
	private JCheckBox checkBoxDelete;

	// panels
	private JPanel panelPlane;
	private JPanel panelDetails;

	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	// private GeoJOGLViewState state;

	// array lists
	private ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
	private ArrayList<Edge> edgesList = new ArrayList<Edge>();
	private ArrayList<Face> facesList = new ArrayList<Face>();

	private int plane = 0; // (1)XY / (2)XZ / (3)YZ
	private double position;
	private double delta;

// *****************************************************************************************************************************************

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public MirrorObjectDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		// this.state = (GeoJOGLViewState) ((IViewJOGL)
		// this.intFrame.getView()).getViewStateJOGL();
		// this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		initComponents();
	}

// *****************************************************************************************************************************************

	/**
	 * Initializes the components of the dialog.
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(250, 210);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Mirror Objects");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);
		clearAll();

// *****************************************************************************************************************************************

		// initializing all the variables
		labelPosition = new JLabel();
		fieldPosition = new DecimalField();
		buttonOk = new JButton();
		buttonCancel = new JButton();
		radioButtonXY = new JRadioButton();
		radioButtonXZ = new JRadioButton();
		radioButtonYZ = new JRadioButton();
		checkBoxDelete = new JCheckBox();
		panelPlane = new JPanel();
		panelDetails = new JPanel();

		verticesList = controller.getSelectedVerticesList();
		edgesList = controller.getSelectedEdgesList();
		facesList = controller.getSelectedFacesList();

// *****************************************************************************************************************************************

		// panel plane
		panelPlane.setLayout(null);
		panelPlane.setBorder(BorderFactory.createTitledBorder(null, "Plane of the mirror", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelPlane.setBounds(5, 5, 230, 50);
		getContentPane().add(panelPlane);

		// radio button XY
		radioButtonXY.setText("XY");
		radioButtonXY.setFont(new Font("Arial", Font.PLAIN, 11));
		radioButtonXY.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		radioButtonXY.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (radioButtonXY.isSelected()) {
					radioButtonXZ.setSelected(false);
					radioButtonYZ.setSelected(false);
					labelPosition.setText("Position of the mirror at axis Z =");
					labelPosition.repaint();
					panelDetails.repaint();
					plane = 1;
				}
			}
		});
		radioButtonXY.setMargin(new Insets(0, 0, 0, 0));
		panelPlane.add(radioButtonXY);
		radioButtonXY.setBounds(30, 20, 60, 20);

		// radio button XZ
		radioButtonXZ.setText("XZ");
		radioButtonXZ.setFont(new Font("Arial", Font.PLAIN, 11));
		radioButtonXZ.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		radioButtonXZ.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (radioButtonXZ.isSelected()) {
					radioButtonXY.setSelected(false);
					radioButtonYZ.setSelected(false);
					labelPosition.setText("Position of the mirror at axis Y =");
					labelPosition.repaint();
					panelDetails.repaint();
					plane = 2;
				}
			}
		});
		radioButtonXZ.setMargin(new Insets(0, 0, 0, 0));
		panelPlane.add(radioButtonXZ);
		radioButtonXZ.setBounds(100, 20, 60, 20);

		// radio button YZ
		radioButtonYZ.setText("YZ");
		radioButtonYZ.setFont(new Font("Arial", Font.PLAIN, 11));
		radioButtonYZ.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		radioButtonYZ.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (radioButtonYZ.isSelected()) {
					radioButtonXZ.setSelected(false);
					radioButtonXY.setSelected(false);
					labelPosition.setText("Position of the mirror at axis X =");
					labelPosition.repaint();
					panelDetails.repaint();
					plane = 3;
				}
			}
		});
		radioButtonYZ.setMargin(new Insets(0, 0, 0, 0));
		panelPlane.add(radioButtonYZ);
		radioButtonYZ.setBounds(160, 20, 60, 20);

// *****************************************************************************************************************************************

		// panel details
		panelDetails.setLayout(null);
		panelDetails.setBorder(BorderFactory.createTitledBorder(null, "Details", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelDetails.setBounds(5, 60, 230, 80);
		getContentPane().add(panelDetails);

		// label position
		labelPosition.setText("Position of the mirror at axis X =");
		labelPosition.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(labelPosition);
		labelPosition.setBounds(10, 15, 160, 25);

		// field vertex 1 ID
		fieldPosition.setText("0.0");
		fieldPosition.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(fieldPosition);
		fieldPosition.setBounds(175, 15, 30, 25);

		// check box delete
		checkBoxDelete.setText("Delete the original objects.");
		checkBoxDelete.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(checkBoxDelete);
		checkBoxDelete.setBounds(10, 50, 180, 25);

// *****************************************************************************************************************************************

		// button ok
		buttonOk = new JButton();
		buttonOk.setText("OK");
		buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonOk);
		buttonOk.setBounds(20, 150, 80, 25);
		buttonOk.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				position = Double.parseDouble(fieldPosition.getText().trim());

				mirrorVertices(verticesList);
				mirrorEdges(edgesList);
				mirrorFaces(facesList);
				
				da.repaint();
				controller.deSelectAll();
				clearAll();
				close();

			}
		});

		// close button
		buttonCancel = new JButton();
		buttonCancel.setText("Cancel");
		buttonCancel.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonCancel);
		buttonCancel.setBounds(140, 150, 80, 25);
		buttonCancel.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				close();
			}
		});

// *****************************************************************************************************************************************

		// initial selection
		radioButtonXY.setSelected(false);
		radioButtonXZ.setSelected(false);
		radioButtonYZ.setSelected(true);
		checkBoxDelete.setSelected(false);

	} // end of initComponents

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub

	}

	/**
	 * This command is to mirror the selected vertices.
	 */
	private void mirrorVertices(ArrayList<Vertex> vList) {
		for (int i = 0; i < vList.size(); i++) {
			String id = vList.get(i).getId();
			IPoint3d p = vList.get(i).getCoords();
			
			double x = 0;
			double y = 0;
			double z = 0;
			
			switch (plane) {
				case (1) : // plane: XY
					double deltaZ = Math.abs(position - p.getZ());
					z = p.getZ() + deltaZ;
				case (2) : // plane XZ
					double deltaY = Math.abs(position - p.getY());
					y = p.getY() + deltaY;
				case (3) : // plane YZ
					double deltaX = Math.abs(position - p.getX());
					x = p.getX() + deltaX;
			}
			
			IPoint3d coords = new IPoint3d(x, y, z);
			EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
			opMV.addVertex(coords);
			if (checkBoxDelete.isSelected()) {
				EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
				opKV.removeVertex(dataStructure.getPlanarSubdivision(), id);
				dataStructure.getVertex(coords).setId(id);
			}
		}
	}
	
	/**
	 * This command is to mirror the selected edges.
	 */
	private void mirrorEdges(ArrayList<Edge> eList) {
		
	}
	
	/**
	 * This command is to mirror the selected faces.
	 */
	private void mirrorFaces(ArrayList<Face> fList) {
		
	}
	
	/**
	 * This command is to delete the selected objects.
	 */
	private void delete(ArrayList<Vertex> vList, ArrayList<Edge> eList, ArrayList<Face> fList) {
		EulerOperatorKF opKF = new EulerOperatorKF(dataStructure);
		EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);
		EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
		
		for (int i = 0; i < fList.size(); i++) {
			opKF.removeFace(dataStructure.getPlanarSubdivision(), fList.get(i).getId());
		}
		
		for (int i = 0; i < eList.size(); i++) {
			opKE.removeEdge(dataStructure.getPlanarSubdivision(), eList.get(i).getId());
		}
		
		for (int i = 0; i < vList.size(); i++) {
			opKV.removeVertex(dataStructure.getPlanarSubdivision(), vList.get(i).getId());
		}
	}
	
	/**
	 * Clears the initial variables.
	 */
	private void clearAll() {
		delta = 0;
		plane = 0;
	}

} // end
