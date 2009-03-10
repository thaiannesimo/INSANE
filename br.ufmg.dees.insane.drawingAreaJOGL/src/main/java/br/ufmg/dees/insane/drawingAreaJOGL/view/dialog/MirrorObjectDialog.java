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
import java.util.LinkedList;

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

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKV;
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

	private int plane = 3; // (1)XY / (2)XZ / (3)YZ
	private double position;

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
		JOptionPane.showMessageDialog(intFrame, "This command doesn't work for connected lines and circles.\n\n(this will be fixed soon)", "Sorry!", 2);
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

				for (int i = 0; i < facesList.size(); i++) {
					mirrorFace(facesList.get(i));
				}
				
				for (int i = 0; i < edgesList.size(); i++) {
					mirrorEdge(edgesList.get(i));
					if (checkBoxDelete.isSelected()) {
						EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
						opKV.removeVertex(dataStructure.getPlanarSubdivision(), edgesList.get(i).getVStart().getId());
						opKV.removeVertex(dataStructure.getPlanarSubdivision(), edgesList.get(i).getVEnd().getId());
					}
				}
				
				for (int i = 0; i < verticesList.size(); i++) {
					mirrorVertex(verticesList.get(i));
				}
				
				da.recompose();
				controller.deSelectAll();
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
	 * This command is to mirror the selected vertex.
	 * @param v the vertex to mirror
	 * @return the mirrored vertex
	 */
	private Vertex mirrorVertex(Vertex v) {
		String id = v.getId();
		IPoint3d p = v.getCoords();
		
		double x = v.getCoords().getX();
		double y = v.getCoords().getY();
		double z = v.getCoords().getZ();
		
		switch (plane) {
			case (1) : // plane: XY
				double deltaZ = position - p.getZ();
				z = p.getZ() + 2 * deltaZ;
				break;
			case (2) : // plane XZ
				double deltaY = position - p.getY();
				y = p.getY() + 2 * deltaY;
				break;
			case (3) : // plane YZ
				double deltaX = position - p.getX();
				x = p.getX() + 2 * deltaX;
				break;
			default :
				break;
		}
			
		IPoint3d coords = new IPoint3d(x, y, z);
		EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
		opMV.addVertex(coords);
		
		if (checkBoxDelete.isSelected() & dataStructure.getEdges(v).isEmpty()
				& dataStructure.getFaces(v, dataStructure.getPlanarSubdivision()).isEmpty()) {
			EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
			opKV.removeVertex(dataStructure.getPlanarSubdivision(), id);
			dataStructure.getVertex(coords).setId(id);
		}
		
		return dataStructure.getVertex(coords);
	}
	
//	/**
//	 * This method mirrors the selected edge.
//	 * @param e the edge to mirror
//	 * @return the mirrored edge
//	 */
//	private Edge mirrorEdge(Edge e) {
//		Curve curve = e.getShapeCurve();
//		
//		if (curve instanceof Circle) {
//			// mirror the center point
//			Vertex center = this.mirrorVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
//			verticesList.remove((Vertex) center);
//			((Circle) e.getShapeCurve()).setCenter(center.getCoords());
//			// mirror the start point
//			Vertex start = this.mirrorVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
//			verticesList.remove((Vertex) start);
//			((Circle) e.getShapeCurve()).setPStart(start.getCoords());
//			// redo the circle
//			((Circle) e.getShapeCurve()).makeAuxiliarPoints();
//		} else if (curve instanceof Arc) {
//			// mirror the center point
//			Vertex center = this.mirrorVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
//			verticesList.remove((Vertex) center);
//			((Arc) e.getShapeCurve()).setCenter(center.getCoords());
//			// mirror the start point
//			Vertex start = this.mirrorVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
//			verticesList.remove((Vertex) start);
//			((Arc) e.getShapeCurve()).setStart(start.getCoords());
//			// mirror the end point
//			Vertex end = this.mirrorVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
//			verticesList.remove((Vertex) end);
//			((Arc) e.getShapeCurve()).setEnd(end.getCoords());
//			// redo the arc
//			((Arc) e.getShapeCurve()).makeAuxiliarPoints();
//		} else if (curve instanceof QuadraticCurve) {
//			// mirror the control point
//			Vertex control = this.mirrorVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
//			verticesList.remove((Vertex) control);
//			((QuadraticCurve) e.getShapeCurve()).setCtrl((control.getCoords()));
//			// mirror the start point
//			Vertex start = this.mirrorVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
//			verticesList.remove((Vertex) start);
//			((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
//			// mirror the end point
//			Vertex end = this.mirrorVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
//			verticesList.remove((Vertex) end);
//			((QuadraticCurve) e.getShapeCurve()).setPEnd(end.getCoords());
//			// redo the quadratic curve
//			((QuadraticCurve) e.getShapeCurve()).discrete();
//		} else if (curve instanceof CubicCurve) {
//			// mirror the control point 1
//			Vertex control = this.mirrorVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
//			verticesList.remove((Vertex) control);
//			((CubicCurve) e.getShapeCurve()).setCtrl1(control.getCoords());
//			// mirror the control point 2
//			Vertex control2 = this.mirrorVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
//			verticesList.remove((Vertex) control2);
//			((CubicCurve) e.getShapeCurve()).setCtrl2(control2.getCoords());
//			// mirror the start point
//			Vertex start = this.mirrorVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
//			verticesList.remove((Vertex) start);
//			((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
//			// mirror the end point
//			Vertex end = this.mirrorVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
//			verticesList.remove((Vertex) end);
//			((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
//			// redo the cubic curve
//			((CubicCurve) e.getShapeCurve()).discrete();
//		}
//		
//		return e;
//	}
	
	/**
	 * This command is to mirror the selected edge.
	 * @param e the edge to mirror
	 * @return the mirrored edge
	 */
	private Edge mirrorEdge(Edge e) {
		String id = e.getId();
		EulerOperatorME opME = new EulerOperatorME(dataStructure);
		EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);
		EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
		
		// mirror the start vertex
		String idVStart = e.getVStart().getId();
		Vertex vStart = this.mirrorVertex(e.getVStart());
		this.verticesList.remove((Vertex) e.getVStart());
		
		// mirror the end vertex
		String idVEnd = e.getVEnd().getId();
		Vertex vEnd = this.mirrorVertex(e.getVEnd());
		this.verticesList.remove((Vertex) e.getVEnd());
		
		// get the shape curve of the edge
		Curve curve = e.getShapeCurve();
		Edge edge = null;
		
		if (curve == null) {
			// mirror the edge
			opME.addEdge(vStart, vEnd);
			edge = dataStructure.getEdgesList().getLast();
		} else if (curve instanceof Circle) {
			Circle circle = (Circle) curve;
			
			// mirror the center of the circle
			Vertex center = dataStructure.getVertex(circle.getCenter());
			Vertex vC = this.mirrorVertex(center);
			vC.setCtrlVertex(true);
			this.verticesList.remove((Vertex) center);
			
			// mirror the edge
			Circle circleNew = new Circle(vC.getCoords(), vStart.getCoords());
			opME.addEdge(vStart, vEnd, circleNew);
			edge = dataStructure.getEdgesList().getLast();
		} else if (curve instanceof Arc) {
			Arc arc = (Arc) curve;
			
			// mirror the center of the arc
			Vertex center = dataStructure.getVertex(arc.getCenter());
			Vertex vC = this.mirrorVertex(center);
			vC.setCtrlVertex(true);
			this.verticesList.remove((Vertex) center);
			
			// mirror the edge
			Vertex v3 = new Vertex("", new IPoint3d(vStart.getCoords().getX() + 10, vStart.getCoords().getY(), vStart.getCoords().getZ()));
			Arc arcNew = new Arc(vC.getCoords(), vStart.getCoords(), vEnd.getCoords(), v3.getCoords());
			opME.addEdge(vStart, vEnd, arcNew);
			edge = dataStructure.getEdgesList().getLast();
		} else if (curve instanceof QuadraticCurve) {
			QuadraticCurve quad = (QuadraticCurve) curve;
			
			// mirror the control point of the quadratic curve
			Vertex control = dataStructure.getVertex(quad.getControlPoint());
			Vertex vC = this.mirrorVertex(control);
			vC.setCtrlVertex(true);
			this.verticesList.remove((Vertex) control);
			
			// mirror the edge
			QuadraticCurve quadNew = new QuadraticCurve(vStart.getCoords(), vC.getCoords(), vEnd.getCoords());
			opME.addEdge(vStart, vEnd, quadNew);
			edge = dataStructure.getEdgesList().getLast();
		} else if (curve instanceof CubicCurve) {
			CubicCurve cubic = (CubicCurve) curve;
			
			// mirror the control point 1 of the cubic curve
			Vertex control1 = dataStructure.getVertex(cubic.getControlPoint1());
			Vertex vC = this.mirrorVertex(control1);
			vC.setCtrlVertex(true);
			this.verticesList.remove((Vertex) control1);
			
			// mirror the control point 2 of the cubic curve
			Vertex control2 = dataStructure.getVertex(cubic.getControlPoint2());
			Vertex vC2 = this.mirrorVertex(control2);
			vC2.setCtrlVertex(true);
			this.verticesList.remove((Vertex) control2);
			
			// mirror the edge
			CubicCurve cubicNew = new CubicCurve(vStart.getCoords(), vC.getCoords(), vC2.getCoords(), vEnd.getCoords());
			opME.addEdge(vStart, vEnd, cubicNew);
			edge = dataStructure.getEdgesList().getLast();
		}
		
		if (checkBoxDelete.isSelected()) {
			// delete the edge
			opKE.removeEdge(dataStructure.getPlanarSubdivision(), id);
			edge.setId(id);
			
			// delete the start and end vertices of the edge
			if ((dataStructure.getEdges(e.getVStart()).size() == 1) && (dataStructure.getEdges(e.getVStart()).getFirst().equals((Edge) e))) {
				opKV.removeVertex(dataStructure.getPlanarSubdivision(), e.getVStart().getId());
				vStart.setId(idVStart);
				opKV.removeVertex(dataStructure.getPlanarSubdivision(), e.getVEnd().getId());
				vEnd.setId(idVEnd);
			}
			
			return dataStructure.getEdge(id);
		} else {
			return dataStructure.getEdgesList().getLast();
		}
		
		
	}
	
	/**
	 * This command is to mirror the selected face.
	 * @param f the face to mirror
	 */
	private void mirrorFace(Face f) {
		// first loop (external edges)
		ArrayList<Edge> edgesToFace = new ArrayList<Edge>();
		LinkedList<Edge> eList = dataStructure.getEdgesFromLoop(f.getLoopList().get(0));
		for (int j = 0; j < eList.size(); j++) {
			Edge e = this.mirrorEdge(eList.get(j));
			edgesToFace.add(e);
			this.edgesList.remove((Edge) e);
		}
		
		LinkedList<HalfEdge> heList = dataStructure.getHalfEdgesToFace(edgesToFace);
		EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
		opMF.addFace(heList);
		Face face = dataStructure.getFacesList().getLast();
		
		// other loops (internal edges / holes)
		for (int j = 1; j < f.getLoopList().size(); j++) {
			edgesToFace = new ArrayList<Edge>();
			LinkedList<Edge> eHoleList = dataStructure.getEdgesFromLoop(f.getLoopList().get(j));
			for (int k = 0; k < eHoleList.size(); k++) {
				Edge e = this.mirrorEdge(eHoleList.get(k));
				edgesToFace.add(e);
				this.edgesList.remove((Edge) e);
			}
			
			LinkedList<HalfEdge> heList2 = dataStructure.getHalfEdgesToFace(edgesToFace);
			Loop loop = new Loop();
			loop.setHalfEdgeList(heList2);
			face.getLoopList().add(j, loop);
		}
	}
	
} // end
