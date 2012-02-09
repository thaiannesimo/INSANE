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

package br.ufmg.dees.insane.commons.dialogs;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * A dialog to rotate an object.
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Coelho Debora
 * @since 09 mar 2009
 */
public class RotateObjectDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelPosition1;
	private JLabel labelPosition2;
	private JLabel labelRotationAngle;

	// fields
	private DecimalField fieldPosition1;
	private DecimalField fieldPosition2;
	private DecimalField fieldRotationAngle;

	// buttons
	private JButton buttonOk;
	private JButton buttonCancel;

	// check box
	private JCheckBox checkBoxCopy;

	// radio buttons
	private JRadioButton radioButtonX;
	private JRadioButton radioButtonY;
	private JRadioButton radioButtonZ;

	// panels
	private JPanel panelRotateAxis;
	private JPanel panelAxisPosition;
	private JPanel panelDetails;

	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	private ResourceBundle bundle;

	// array lists
	private ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
	private ArrayList<Edge> edgesList = new ArrayList<Edge>();
	private ArrayList<Face> facesList = new ArrayList<Face>();
	private ArrayList<String> alreadyMoveds = new ArrayList<String>();

	private int axis = 3; // (1)X / (2)Y / (3)Z
	private double angle;
	private double position1;
	private double position2;
	private Face face;

	// *****************************************************************************************************************************************

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public RotateObjectDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		initComponents();
	}

	// *****************************************************************************************************************************************

	/**
	 * Initializes the components of the dialog.
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(243, 252);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgRotOTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// *****************************************************************************************************************************************

		// initializing all the variables
		labelRotationAngle = new JLabel();
		labelPosition1 = new JLabel();
		labelPosition2 = new JLabel();
		fieldRotationAngle = new DecimalField();
		fieldPosition1 = new DecimalField();
		fieldPosition2 = new DecimalField();
		buttonOk = new JButton();
		buttonCancel = new JButton();
		checkBoxCopy = new JCheckBox();
		radioButtonX = new JRadioButton();
		radioButtonY = new JRadioButton();
		radioButtonZ = new JRadioButton();
		panelRotateAxis = new JPanel();
		panelAxisPosition = new JPanel();
		panelDetails = new JPanel();

		verticesList = controller.getSelectedVerticesList();
		edgesList = controller.getSelectedEdgesList();
		facesList = controller.getSelectedFacesList();

		/*if (edgesList.size()!=0 && verticesList.size()<(edgesList.size()*2)){
			verticesList.clear();
			for (int i = 0; i < edgesList.size(); i++) {
				if(verticesList.contains(edgesList.get(i).getVStart())==false){
				verticesList.add(edgesList.get(i).getVStart());
				}
				if(verticesList.contains(edgesList.get(i).getVEnd())==false){
				verticesList.add(edgesList.get(i).getVEnd());
				}
			}
		}*/

		// *****************************************************************************************************************************************

		// panel rotate axis
		panelRotateAxis.setLayout(null);
		panelRotateAxis.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgRotORotAxis"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelRotateAxis.setBounds(5, 5, 230, 50);
		getContentPane().add(panelRotateAxis);

		// radio button X
		radioButtonX.setText("X");
		radioButtonX.setFont(new Font("Arial", Font.PLAIN, 11));
		radioButtonX.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		radioButtonX.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (radioButtonX.isSelected()) {
					radioButtonY.setSelected(false);
					radioButtonZ.setSelected(false);
					labelPosition1.setText("Y =");
					labelPosition1.repaint();
					labelPosition2.setText("Z =");
					labelPosition2.repaint();
					panelAxisPosition.repaint();
					axis = 1;
				} else if (!radioButtonY.isSelected() && !radioButtonZ.isSelected()) {
					radioButtonX.setSelected(true);
				}
			}
		});
		radioButtonX.setMargin(new Insets(0, 0, 0, 0));
		panelRotateAxis.add(radioButtonX);
		radioButtonX.setBounds(30, 20, 60, 20);

		// radio button Y
		radioButtonY.setText("Y");
		radioButtonY.setFont(new Font("Arial", Font.PLAIN, 11));
		radioButtonY.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		radioButtonY.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (radioButtonY.isSelected()) {
					radioButtonX.setSelected(false);
					radioButtonZ.setSelected(false);
					labelPosition1.setText("X =");
					labelPosition1.repaint();
					labelPosition2.setText("Z =");
					labelPosition2.repaint();
					panelAxisPosition.repaint();
					axis = 2;
				} else if (!radioButtonX.isSelected() && !radioButtonZ.isSelected()) {
					radioButtonY.setSelected(true);
				}
			}
		});
		radioButtonY.setMargin(new Insets(0, 0, 0, 0));
		panelRotateAxis.add(radioButtonY);
		radioButtonY.setBounds(100, 20, 60, 20);

		// radio button Z
		radioButtonZ.setText("Z");
		radioButtonZ.setFont(new Font("Arial", Font.PLAIN, 11));
		radioButtonZ.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		radioButtonZ.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (radioButtonZ.isSelected()) {
					radioButtonY.setSelected(false);
					radioButtonX.setSelected(false);
					labelPosition1.setText("X =");
					labelPosition1.repaint();
					labelPosition2.setText("Y =");
					labelPosition2.repaint();
					panelAxisPosition.repaint();
					axis = 3;
				} else if (!radioButtonY.isSelected() && !radioButtonX.isSelected()) {
					radioButtonZ.setSelected(true);
				}
			}
		});
		radioButtonZ.setMargin(new Insets(0, 0, 0, 0));
		panelRotateAxis.add(radioButtonZ);
		radioButtonZ.setBounds(160, 20, 60, 20);

		// *****************************************************************************************************************************************

		// panel axis position
		panelAxisPosition.setLayout(null);
		panelAxisPosition.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgRotOAxisPosition"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelAxisPosition.setBounds(5, 58, 230, 50);
		getContentPane().add(panelAxisPosition);

		// label position 1
		labelPosition1.setText("X =");
		labelPosition1.setFont(new Font("Arial", Font.PLAIN, 11));
		panelAxisPosition.add(labelPosition1);
		labelPosition1.setBounds(35, 15, 50, 25);

		// field position 1
		fieldPosition1.setText("0.0");
		fieldPosition1.setFont(new Font("Arial", Font.PLAIN, 11));
		panelAxisPosition.add(fieldPosition1);
		fieldPosition1.setBounds(65, 15, 30, 25);

		// label position 2
		labelPosition2.setText("Y =");
		labelPosition2.setFont(new Font("Arial", Font.PLAIN, 11));
		panelAxisPosition.add(labelPosition2);
		labelPosition2.setBounds(135, 15, 50, 25);

		// field position 2
		fieldPosition2.setText("0.0");
		fieldPosition2.setFont(new Font("Arial", Font.PLAIN, 11));
		panelAxisPosition.add(fieldPosition2);
		fieldPosition2.setBounds(165, 15, 30, 25);

		// *****************************************************************************************************************************************

		// panel details
		panelDetails.setLayout(null);
		panelDetails.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMOPanelDetails"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelDetails.setBounds(5, 110, 230, 77);
		getContentPane().add(panelDetails);

		// label rotation angle
		labelRotationAngle.setText(bundle.getString("dlgRotORotAngle"));
		labelRotationAngle.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(labelRotationAngle);
		labelRotationAngle.setBounds(10, 15, 150, 25);

		// field rotation angle
		fieldRotationAngle.setText("90.0");
		fieldRotationAngle.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(fieldRotationAngle);
		fieldRotationAngle.setBounds(175, 15, 40, 25);

		// check box copy
		checkBoxCopy.setText(bundle.getString("dlgRotOMakeCopies"));
		checkBoxCopy.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(checkBoxCopy);
		checkBoxCopy.setBounds(10, 45, 180, 25);

		// *****************************************************************************************************************************************

		// button ok
		buttonOk = new JButton();
		buttonOk.setText("OK");
		buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonOk);
		buttonOk.setBounds(20, 192, 80, 25);
		buttonOk.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				double angleDegrees = 0;
				boolean aux = false;
				try {
					angleDegrees = Double.parseDouble(fieldRotationAngle.getText().trim());
					angle = Math.toRadians(angleDegrees);
					position1 = Double.parseDouble(fieldPosition1.getText().trim());
					position2 = Double.parseDouble(fieldPosition2.getText().trim());
					aux = true;
				} catch (NumberFormatException nfe) {
					aux = false;
				}


				if (aux & (angle != 0)) {
					if (!checkBoxCopy.isSelected()) {
						for (int i = 0; i < edgesList.size(); i++) {
							rotateEdge(edgesList.get(i));
						}
					} else {
						for (int i = 0; i < facesList.size(); i++) {
							rotateAndCopyFace(facesList.get(i));
						}
						for (int i = 0; i < edgesList.size(); i++) {
							rotateAndCopyEdge(edgesList.get(i));
						}
					}

					for (int i = 0; i < verticesList.size(); i++) {
						rotateVertex(verticesList.get(i));
					}

					for (int i = 0; i < alreadyMoveds.size(); i++) {
						alreadyMoveds.remove(i);
					}

					da.recompose();
					da.display();
					controller.deSelectAll();
					close();
				} else {
					JOptionPane.showMessageDialog(
							intFrame,
							bundle.getString("dlgRotOError1")
							+ bundle.getString("dlgRotOError2"),
							bundle.getString("dlgRotOError"), 2);
				}
			}
		});

		// close button
		buttonCancel = new JButton();
		buttonCancel.setText(bundle.getString("dlgClose"));
		buttonCancel.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonCancel);
		buttonCancel.setBounds(140, 192, 80, 25);
		buttonCancel.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

		// *****************************************************************************************************************************************

		// initial selection
		radioButtonX.setSelected(false);
		radioButtonY.setSelected(false);
		radioButtonZ.setSelected(true);
		checkBoxCopy.setSelected(false);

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
	 * This command is to rotate the selected vertex.
	 * @param v the vertex to rotate
	 * @return the rotated vertex
	 */
	private Vertex rotateVertex(Vertex v) {
		if (!checkBoxCopy.isSelected()) {
			if (!alreadyMoveds.contains(v.getId())) {
				double deltaX, deltaY, deltaZ;
				double x = 0.0;
				double y = 0.0;
				double z = 0.0;
				alreadyMoveds.add(v.getId());

				switch (axis) {
				case (1): // axis X
					deltaY = v.getCoords().getY() - position1;
				deltaZ = v.getCoords().getZ() - position2;

				x = v.getCoords().getX();
				y = -Math.sin(angle) * deltaZ + Math.cos(angle) * deltaY;
				z = -Math.cos(angle) * deltaZ - Math.sin(angle) * deltaY;
				break;
				case (2): // axis Y
					deltaX = v.getCoords().getX() - position1;
				deltaZ = v.getCoords().getZ() - position2;

				x = Math.sin(angle) * deltaZ + Math.cos(angle) * deltaX;
				y = v.getCoords().getY();
				z = Math.cos(angle) * deltaZ - Math.sin(angle) * deltaX;
				break;
				case (3): // axis Z
					deltaX = v.getCoords().getX() - position1;
				deltaY = v.getCoords().getY() - position2;


				x = Math.cos(angle) * deltaX - Math.sin(angle) * deltaY;
				y = Math.sin(angle) * deltaX + Math.cos(angle) * deltaY;
				z = v.getCoords().getZ();
				break;
				default:
					break;
				}

				IPoint3d coords = new IPoint3d(x, y, z);

				if (checkBoxCopy.isSelected()) {
					if (dataStructure.verifyVertex(coords)) {
						EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
						opMV.addVertex(coords);
						v = opMV.getVertex();
					} else {
						v = dataStructure.getVertex(coords);
					}
				} else {
					v.setCoords(coords);
				}
			} 
		} else {
			double deltaX, deltaY, deltaZ;
			double x = 0.0;
			double y = 0.0;
			double z = 0.0;

			switch (axis) {
			case (1): // axis X
				deltaY = v.getCoords().getY() - position1;
			deltaZ = v.getCoords().getZ() - position2;

			x = v.getCoords().getX();
			y = -Math.sin(angle) * deltaZ + Math.cos(angle) * deltaY;
			z = -Math.cos(angle) * deltaZ - Math.sin(angle) * deltaY;
			break;
			case (2): // axis Y
				deltaX = v.getCoords().getX() - position1;
			deltaZ = v.getCoords().getZ() - position2;

			x = Math.sin(angle) * deltaZ + Math.cos(angle) * deltaX;
			y = v.getCoords().getY();
			z = Math.cos(angle) * deltaZ - Math.sin(angle) * deltaX;
			break;
			case (3): // axis Z
				deltaX = v.getCoords().getX() - position1;
			deltaY = v.getCoords().getY() - position2;


			x = Math.cos(angle) * deltaX - Math.sin(angle) * deltaY;
			y = Math.sin(angle) * deltaX + Math.cos(angle) * deltaY;
			z = v.getCoords().getZ();
			break;
			default:
				break;
			}

			IPoint3d coords = new IPoint3d(x, y, z);

			if (checkBoxCopy.isSelected()) {
				if (dataStructure.verifyVertex(coords)) {
					EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
					opMV.addVertex(coords);
					v = opMV.getVertex();
				} else {
					v = dataStructure.getVertex(coords);
				}
			} else {
				v.setCoords(coords);
			}
		}

		return v;
	}

	private Vertex rotateVertex(Vertex v, Vertex c) {
		double deltaX, deltaY, deltaZ;
		double x = 0.0;
		double y = 0.0;
		double z = 0.0;

		switch (axis) {
		case (1): // axis X
			deltaY = v.getCoords().getY() - position1;
		deltaZ = v.getCoords().getZ() - position2;

		x = v.getCoords().getX();
		y = -Math.sin(angle) * deltaZ + Math.cos(angle) * deltaY;
		z = -Math.cos(angle) * deltaZ - Math.sin(angle) * deltaY;
		break;
		case (2): // axis Y
			deltaX = v.getCoords().getX() - position1;
		deltaZ = v.getCoords().getZ() - position2;

		x = Math.sin(angle) * deltaZ + Math.cos(angle) * deltaX;
		y = v.getCoords().getY();
		z = Math.cos(angle) * deltaZ - Math.sin(angle) * deltaX;
		break;
		case (3): // axis Z
			deltaX = (v.getCoords().getX()-c.getCoords().getX()) - position1;
		deltaY = (v.getCoords().getY()-c.getCoords().getY()) - position2;


		x = c.getCoords().getX()+(Math.cos(angle) * deltaX - Math.sin(angle) * deltaY);
		y = c.getCoords().getY()+(Math.sin(angle) * deltaX + Math.cos(angle) * deltaY);//Math.sin(angle) * deltaX + Math.cos(angle) * deltaY;
		z = v.getCoords().getZ();
		break;
		default:
			break;
		}

		IPoint3d coords = new IPoint3d(x, y, z);

		if (checkBoxCopy.isSelected()) {
			if (dataStructure.verifyVertex(coords)) {
				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
				opMV.addVertex(coords);
				v = opMV.getVertex();
			} else {
				v = dataStructure.getVertex(coords);
			}
		} else {
			v.setCoords(coords);
		}

		return v;
	}

	/**
	 * This method rotates the selected edge.
	 * @param e the edge to rotate
	 */
	private void rotateEdge(Edge e) {
		Curve curve = e.getShapeCurve();

		if (curve instanceof Circle) {
			// move the center point
			Vertex center = this.rotateVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			verticesList.remove((Vertex) center);
			((Circle) e.getShapeCurve()).setCenter(center.getCoords());
			// move the start point
			Vertex start = this.rotateVertex(e.getVStart());
			verticesList.remove((Vertex) start);
			((Circle) e.getShapeCurve()).setPStart(start.getCoords());
			// redo the circle
			((Circle) e.getShapeCurve()).makeAuxiliarPoints();
		} else if (curve instanceof Arc) {
			// move the center point
			Vertex center = this.rotateVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			verticesList.remove((Vertex) center);
			((Arc) e.getShapeCurve()).setCenter(center.getCoords());	 

			// move the control point
			IPoint3d aux = new IPoint3d(center.getCoords().getX() + 10, center.getCoords().getY(), center.getCoords().getZ());
			((Arc) e.getShapeCurve()).setAuxiliarPoint(aux);

			// move the end point
			Vertex end = this.rotateVertex(e.getVEnd());
			verticesList.remove((Vertex) end);
			((Arc) e.getShapeCurve()).setEnd(end.getCoords());

			// move the start point
			Vertex start = this.rotateVertex(e.getVStart());
			verticesList.remove((Vertex) start);
			((Arc) e.getShapeCurve()).setStart(start.getCoords());

			// redo the arc
			((Arc) e.getShapeCurve()).setEnd(e.getVEnd().getCoords());
			((Arc) e.getShapeCurve()).setStart(e.getVStart().getCoords());	
			((Arc) e.getShapeCurve()).makeAuxiliarPoints();
		} else if (curve instanceof QuadraticCurve) {
			// move the control point
			Vertex control = this.rotateVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			verticesList.remove((Vertex) control);
			((QuadraticCurve) e.getShapeCurve()).setControlPoint((control.getCoords()));
			// move the start point
			Vertex start = this.rotateVertex(e.getVStart());
			verticesList.remove((Vertex) start);
			((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
			// move the end point
			Vertex end = this.rotateVertex(e.getVEnd());
			verticesList.remove((Vertex) end);
			((QuadraticCurve) e.getShapeCurve()).setPEnd(end.getCoords());
			// redo the quadratic curve
			((QuadraticCurve) e.getShapeCurve()).discrete();
		} else if (curve instanceof CubicCurve) {
			// move the control point 1
			Vertex control = this.rotateVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			verticesList.remove((Vertex) control);
			((CubicCurve) e.getShapeCurve()).setCtrl1(control.getCoords());
			// move the control point 2
			Vertex control2 = this.rotateVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			verticesList.remove((Vertex) control2);
			((CubicCurve) e.getShapeCurve()).setCtrl2(control2.getCoords());
			// move the start point
			Vertex start = this.rotateVertex(e.getVStart());
			verticesList.remove((Vertex) start);
			((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
			// move the end point
			Vertex end = this.rotateVertex(e.getVEnd());
			verticesList.remove((Vertex) end);
			((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
			// redo the cubic curve
			((CubicCurve) e.getShapeCurve()).discrete();
		} else if (curve == null) {
			// move the start point
			Vertex start = this.rotateVertex(e.getVStart());
			verticesList.remove((Vertex) start);
			e.setVStart(start);

			// move the end point
			Vertex end = this.rotateVertex(e.getVEnd());
			verticesList.remove((Vertex) end);
			e.setVEnd(end);
		}
	}

	/**
	 * This method rotates and copies the selected edge.
	 * @param e the edge to rotate and copy
	 * @return the rotated and copied edge
	 */
	private Edge rotateAndCopyEdge(Edge e) {
		Curve curve = e.getShapeCurve();
		Edge edge = new Edge();

		if (curve == null) {
			// copy the start point
			Vertex start = this.rotateVertex(e.getVStart());
			this.verticesList.remove((Vertex) e.getVStart());
			// copy the end point
			Vertex end = this.rotateVertex(e.getVEnd());
			this.verticesList.remove((Vertex) e.getVEnd());
			// make a new straight edge
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end);
			edge = opME.getEdge();
		} else if (curve instanceof Circle) {
			// copy the center point
			Vertex center = this.rotateVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			if (dataStructure.getEdges(center).isEmpty()) {
				center.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			// copy the start point
			Vertex start = this.rotateVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			this.verticesList.remove(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			// make a new circle
			Circle circle = new Circle(center.getCoords(), start.getCoords());
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, start, circle);
			edge = opME.getEdge();
		} else if (curve instanceof Arc) {
			// copy the center point
			Vertex center = this.rotateVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			if (dataStructure.getEdges(center).isEmpty()) {
				center.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			// copy the start point
			Vertex start = this.rotateVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			// copy the end point
			Vertex end = this.rotateVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			// make a new arc
			IPoint3d aux = new IPoint3d(center.getCoords().getX() + 10, center.getCoords().getY(), center.getCoords().getZ());
			Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), aux);
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end, arc);
			edge = opME.getEdge();


		} else if (curve instanceof QuadraticCurve) {
			// copy the control point
			Vertex control = this.rotateVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			if (dataStructure.getEdges(control).isEmpty()) {
				control.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			// copy the start point
			Vertex start = this.rotateVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			// copy the end point
			Vertex end = this.rotateVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			// make a new quadratic curve
			QuadraticCurve quad = new QuadraticCurve(start.getCoords(), control.getCoords(), end.getCoords());
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end, quad);
			edge = opME.getEdge();
		} else if (curve instanceof CubicCurve) {
			// copy the control point 1
			Vertex control1 = this.rotateVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			if (dataStructure.getEdges(control1).isEmpty()) {
				control1.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			// copy the control point 2
			Vertex control2 = this.rotateVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			if (dataStructure.getEdges(control2).isEmpty()) {
				control2.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			// copy the start point
			Vertex start = this.rotateVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			// copy the end point
			Vertex end = this.rotateVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
			// make a new quadratic curve
			CubicCurve cubic = new CubicCurve(start.getCoords(), control1.getCoords(), control2.getCoords(), end.getCoords());
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end, cubic);
			edge = opME.getEdge();
		}

		return edge;

	}

	/**
	 * This method rotates and copies the face.
	 * @param f the face to rotate and copy
	 */
	private void rotateAndCopyFace(Face f) {
		for (int i = 0; i < f.getLoopList().size(); i++) {
			boolean isCircle = false;
			Edge e = new Edge();
			ArrayList<Edge> copiedEdgesForFaceList = new ArrayList<Edge>();
			// coping the edges (and vertices) of the face
			if (f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) { // if it's a circle
				isCircle = true;
				e = this.rotateAndCopyEdge(f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());
				this.edgesList.remove((Edge) f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());

				Circle auxCurve = (Circle) e.getShapeCurve();
				int np = auxCurve.getAuxiliarPoints().length;
				for (int a = 0; a < (np - 1); a++) {
					IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
					IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
					Vertex v1 = new Vertex("", coord1);
					Vertex v2 = new Vertex("", coord2);
					Edge aux = new Edge(v1, v2);
					copiedEdgesForFaceList.add(aux);
				}
				IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
				IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
				Vertex v1 = new Vertex("", coord1);
				Vertex v2 = new Vertex("", coord2);
				Edge aux = new Edge(v1, v2);
				copiedEdgesForFaceList.add(aux);
			} else { // if it isn't a circle
				isCircle = false;
				LinkedList<Edge> edgesOfFaceList = new LinkedList<Edge>();
				for (int j = 0; j < f.getLoopList().get(i).getHalfEdgeList().size(); j++) {
					if (!edgesOfFaceList.contains((Edge) f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge())) {
						edgesOfFaceList.add(f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge());
					}
				}
				for (int j = 0; j < edgesOfFaceList.size(); j++) {
					e = this.rotateAndCopyEdge(edgesOfFaceList.get(j));
					copiedEdgesForFaceList.add(e);
					this.edgesList.remove((Edge) edgesOfFaceList.get(j));
				}
			}

			// composing the face
			LinkedList<HalfEdge> heList = dataStructure.getHalfEdgesToFace(copiedEdgesForFaceList);
			if (i == 0) { // if external loop, create new face
				EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
				opMF.addFace(heList);
				if (isCircle) {
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
					dataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);
				}
				face = dataStructure.getFacesList().getLast();
			} else { // if internal loop, add hole to the face
				Loop loop = new Loop();
				loop.setHalfEdgeList(heList);
				face.getLoopList().add(loop);
				if (isCircle) {
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
					dataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);
				}
			}
		}
	}

} // end
