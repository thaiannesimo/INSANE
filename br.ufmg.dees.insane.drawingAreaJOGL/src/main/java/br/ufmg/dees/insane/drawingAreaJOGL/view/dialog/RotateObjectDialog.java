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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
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
	// private GeoJOGLViewState state;

	// array lists
	private ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
	private ArrayList<Edge> edgesList = new ArrayList<Edge>();

	private int axis = 3; // (1)X / (2)Y / (3)Z
	private double angle;
	private double position1;
	private double position2;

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

		Dimension dim = new Dimension(250, 260);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Rotate Objects");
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

		// *****************************************************************************************************************************************

		// panel rotate axis
		panelRotateAxis.setLayout(null);
		panelRotateAxis.setBorder(BorderFactory.createTitledBorder(null, "Rotate Axis", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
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
				}
			}
		});
		radioButtonZ.setMargin(new Insets(0, 0, 0, 0));
		panelRotateAxis.add(radioButtonZ);
		radioButtonZ.setBounds(160, 20, 60, 20);

		// *****************************************************************************************************************************************

		// panel axis position
		panelAxisPosition.setLayout(null);
		panelAxisPosition.setBorder(BorderFactory.createTitledBorder(null, "Axis Position", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelAxisPosition.setBounds(5, 60, 230, 50);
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
		panelDetails.setBorder(BorderFactory.createTitledBorder(null, "Details", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelDetails.setBounds(5, 110, 230, 80);
		getContentPane().add(panelDetails);

		// label rotation angle
		labelRotationAngle.setText("Rotation angle =                  degrees.");
		labelRotationAngle.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(labelRotationAngle);
		labelRotationAngle.setBounds(30, 15, 220, 25);

		// field rotation angle
		fieldRotationAngle.setText("90.0");
		fieldRotationAngle.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(fieldRotationAngle);
		fieldRotationAngle.setBounds(115, 15, 40, 25);

		// check box copy
		checkBoxCopy.setText("Make copies.");
		checkBoxCopy.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(checkBoxCopy);
		checkBoxCopy.setBounds(10, 45, 180, 25);
		checkBoxCopy.setEnabled(false);

		// *****************************************************************************************************************************************

		// button ok
		buttonOk = new JButton();
		buttonOk.setText("OK");
		buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonOk);
		buttonOk.setBounds(20, 200, 80, 25);
		buttonOk.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				double angleDegrees = Double.parseDouble(fieldRotationAngle.getText().trim());
				angle = (angleDegrees * 2 * Math.PI) / 360;
				position1 = Double.parseDouble(fieldPosition1.getText().trim());
				position2 = Double.parseDouble(fieldPosition2.getText().trim());

				for (int i = 0; i < edgesList.size(); i++) {
					rotateEdge(edgesList.get(i));
				}
				for (int i = 0; i < verticesList.size(); i++) {
					rotateVertex(verticesList.get(i));
				}

				da.repaint();
				controller.deSelectAll();
				close();

			}
		});

		// close button
		buttonCancel = new JButton();
		buttonCancel.setText("Cancel");
		buttonCancel.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonCancel);
		buttonCancel.setBounds(140, 200, 80, 25);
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

//		if (checkBoxCopy.isSelected()) {
//			EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
//			opMV.addVertex(coords);
//		} else {
			v.setCoords(coords);
//		}
		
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
			Vertex start = this.rotateVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			verticesList.remove((Vertex) start);
			((Circle) e.getShapeCurve()).setPStart(start.getCoords());
			// redo the circle
			((Circle) e.getShapeCurve()).makeAuxiliarPoints();
		} else if (curve instanceof Arc) {
			// move the center point
			Vertex center = this.rotateVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			verticesList.remove((Vertex) center);
			((Arc) e.getShapeCurve()).setCenter(center.getCoords());
			// move the start point
			Vertex start = this.rotateVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			verticesList.remove((Vertex) start);
			((Arc) e.getShapeCurve()).setStart(start.getCoords());
			// move the end point
			Vertex end = this.rotateVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			verticesList.remove((Vertex) end);
			((Arc) e.getShapeCurve()).setEnd(end.getCoords());
			// redo the arc
			((Arc) e.getShapeCurve()).makeAuxiliarPoints();
		} else if (curve instanceof QuadraticCurve) {
			// move the control point
			Vertex control = this.rotateVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			verticesList.remove((Vertex) control);
			((QuadraticCurve) e.getShapeCurve()).setCtrl((control.getCoords()));
			// move the start point
			Vertex start = this.rotateVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			verticesList.remove((Vertex) start);
			((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
			// move the end point
			Vertex end = this.rotateVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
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
			Vertex start = this.rotateVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			verticesList.remove((Vertex) start);
			((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
			// move the end point
			Vertex end = this.rotateVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
			verticesList.remove((Vertex) end);
			((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
			// redo the cubic curve
			((CubicCurve) e.getShapeCurve()).discrete();
		}
	}

} // end
