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
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKFMH;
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
 * A dialog to offset an object.
 * @author Vilela, Carlos Henrique Belem  &  Silveira, Marco Túlio
 * @since 09 mar 2009
 */
public class OffsetObjectDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelNumber;
	private JLabel labelDistance;
	
	// fields
	private DecimalField fieldNumber;
	private DecimalField fieldDistance;
	
	// buttons
	private JButton buttonOk;
	private JButton buttonCancel;
	
	// radio buttons
	private JRadioButton radioButtonX;
	private JRadioButton radioButtonY;
	private JRadioButton radioButtonZ;

	// panels
	private JPanel panelAxis;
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

	private int axis = 3; // (1)X / (2)Y / (3)Z
	private int numberOfCopies;
	private double distance;
	private Face face;
	private Face faceProv;

// *****************************************************************************************************************************************

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public OffsetObjectDialog(InternalInterface parent, boolean modal) {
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

		Dimension dim = new Dimension(250, 210);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgOfOTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

// *****************************************************************************************************************************************

		// initializing all the variables
		labelDistance = new JLabel();
		labelNumber = new JLabel();
		fieldDistance = new DecimalField();
		fieldNumber = new DecimalField();
		buttonOk = new JButton();
		buttonCancel = new JButton();
		radioButtonX = new JRadioButton();
		radioButtonY = new JRadioButton();
		radioButtonZ = new JRadioButton();
		panelAxis = new JPanel();
		panelDetails = new JPanel();

		verticesList = controller.getSelectedVerticesList();
		edgesList = controller.getSelectedEdgesList();
		facesList = controller.getSelectedFacesList();

// *****************************************************************************************************************************************

		// panel axis
		panelAxis.setLayout(null);
		panelAxis.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgOfOPanelAxis"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelAxis.setBounds(5, 5, 230, 50);
		getContentPane().add(panelAxis);

		// radio button X
		radioButtonX.setText("X");
		radioButtonX.setFont(new Font("Arial", Font.PLAIN, 11));
		radioButtonX.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		radioButtonX.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (radioButtonX.isSelected()) {
					radioButtonY.setSelected(false);
					radioButtonZ.setSelected(false);
					axis = 1;
				} else if (!radioButtonY.isSelected() && !radioButtonZ.isSelected()) {
					radioButtonX.setSelected(true);
				}
			}
		});
		radioButtonX.setMargin(new Insets(0, 0, 0, 0));
		panelAxis.add(radioButtonX);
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
					axis = 2;
				} else if (!radioButtonX.isSelected() && !radioButtonZ.isSelected()) {
					radioButtonY.setSelected(true);
				}
			}
		});
		radioButtonY.setMargin(new Insets(0, 0, 0, 0));
		panelAxis.add(radioButtonY);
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
					axis = 3;
				} else if (!radioButtonY.isSelected() && !radioButtonX.isSelected()) {
					radioButtonZ.setSelected(true);
				}
			}
		});
		radioButtonZ.setMargin(new Insets(0, 0, 0, 0));
		panelAxis.add(radioButtonZ);
		radioButtonZ.setBounds(160, 20, 60, 20);

// *****************************************************************************************************************************************

		// panel details
		panelDetails.setLayout(null);
		panelDetails.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgMOPanelDetails"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelDetails.setBounds(5, 60, 230, 80);
		getContentPane().add(panelDetails);

		// label number of copies
		labelNumber.setText(bundle.getString("dlgOfONumberOfCopies"));
		labelNumber.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(labelNumber);
		labelNumber.setBounds(30, 15, 220, 25);

		// field number of copies
		fieldNumber.setText("1");
		fieldNumber.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(fieldNumber);
		fieldNumber.setBounds(120, 15, 40, 25);
		
		// label distance
		labelDistance.setText(bundle.getString("dlgOfODistance"));
		labelDistance.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(labelDistance);
		labelDistance.setBounds(30, 45, 220, 25);

		// field distance
		fieldDistance.setText("-3.0");
		fieldDistance.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(fieldDistance);
		fieldDistance.setBounds(120, 45, 40, 25);

// *****************************************************************************************************************************************

		// button ok
		buttonOk = new JButton();
		buttonOk.setText("OK");
		buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonOk);
		buttonOk.setBounds(20, 150, 80, 25);
		buttonOk.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				numberOfCopies = (int) Double.parseDouble(fieldNumber.getText().trim());
				distance = Double.parseDouble(fieldDistance.getText().trim());

				for (int j = 0; j < facesList.size(); j++) {
					face = offsetFace(facesList.get(j));
					for (int i = 1; i < numberOfCopies; i++) {
					faceProv = offsetFace(face);
					face = faceProv;
					}
				}
				for (int i = 0; i < edgesList.size(); i++) {
					offsetEdge(edgesList.get(i));
				}
				for (int i = 0; i < verticesList.size(); i++) {
					offsetVertex(verticesList.get(i));
				}

				da.recompose();
				da.display();
				
				controller.deSelectAll();
				close();
			}
		});

		// close button
		buttonCancel = new JButton();
		buttonCancel.setText(bundle.getString("dlgCancel"));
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
		radioButtonX.setSelected(false);
		radioButtonY.setSelected(false);
		radioButtonZ.setSelected(true);

	} // end of initComponents

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

	}

	/**
	 * This method is to offset the selected vertex.
	 * @param v the vertex to offset
	 * @return the new vertex
	 */
	private /*Vertex*/ArrayList<Vertex> offsetVertex(Vertex v) {
		Vertex vertex = null;
		ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
		
		for (int j = 0; j < numberOfCopies; j++) {
			IPoint3d coords = v.getCoords();
			
			double x = coords.getX();
			double y = coords.getY();
			double z = coords.getZ();
			
			switch(axis) {
				case (1) : // axis X
					x += (j + 1) * distance;
					break;
				case (2) : // axis Y
					y += (j + 1) * distance;
					break;
				case (3) : // axis Z
					z += (j + 1) * distance;
					break;
				default :
					break;	
			}

			IPoint3d p = new IPoint3d(x, y, z);

			if (dataStructure.getVertex(p) == null) {
				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
				opMV.addVertex(p);
				
				if (v.isCtrlVertex()) {
					dataStructure.getVertex(p).setCtrlVertex(true);
				}
				
				if (v.isNotMovable()) {
					dataStructure.getVertex(p).setNotMovable(true);
				}
				
				vertex = dataStructure.getVertex(p);
			} else {
				vertex = dataStructure.getVertex(p);
			}
			
			vertexList.add(vertex);
			
		}
		
		return /*vertex*/vertexList;
	}
	
	/**
	 * This method offsets the selected edge.
	 * @param e the edge to offset
	 * @return the list of offsetted edges
	 */
	private LinkedList<Edge> offsetEdge(Edge e) {
		LinkedList<Edge> edges = new LinkedList<Edge>();
		Curve curve = e.getShapeCurve();
		Edge edge = new Edge();

		//	for (int j = 0; j < numberOfCopies; j++) {
		if (curve == null) {
			// copy the start point
			//Vertex start = this.offsetVertex(e.getVStart());
			ArrayList<Vertex> vertexStart = this.offsetVertex(e.getVStart());
			this.verticesList.remove((Vertex) e.getVStart());
			// copy the end point
			//Vertex end = this.offsetVertex(e.getVEnd());
			ArrayList<Vertex> vertexEnd = this.offsetVertex(e.getVEnd());
			this.verticesList.remove((Vertex) e.getVEnd());
			// make a new straight edge
			for (int k = 0; k < numberOfCopies; k++){
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				//opME.addEdge(start, end);
				opME.addEdge(vertexStart.get(k),vertexEnd.get(k));
				edge = opME.getEdge();
				edges.add(edge);
			}

		} else if (curve instanceof Circle) {
			// copy the center point
			ArrayList<Vertex> vertexCenter = this.offsetVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));

			for(int j = 0; j < vertexCenter.size(); j++){
				if (dataStructure.getEdges(vertexCenter.get(j)).isEmpty()) {
					vertexCenter.get(j).setCtrlVertex(true);
				}
			}
			this.verticesList.remove(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			// copy the start point
			ArrayList<Vertex> vertexStart = this.offsetVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			this.verticesList.remove(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			// make a new circle
			for (int k = 0; k < numberOfCopies; k++){
				Circle circle = new Circle(vertexCenter.get(k).getCoords(), vertexStart.get(k).getCoords());
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				opME.addEdge(vertexStart.get(k), vertexStart.get(k), circle);
				edge = opME.getEdge();
				edges.add(edge);
			}

		} else if (curve instanceof Arc) {
			// copy the center point
			ArrayList<Vertex> vertexCenter = this.offsetVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			for(int j = 0; j < vertexCenter.size(); j++){
				if (dataStructure.getEdges(vertexCenter.get(j)).isEmpty()) {
					vertexCenter.get(j).setCtrlVertex(true);
				}
			}
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			// copy the start point
			ArrayList<Vertex> vertexStart = this.offsetVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			// copy the end point
			ArrayList<Vertex> vertexEnd = this.offsetVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			// make a new arc
			for (int k = 0; k < numberOfCopies; k++){
				IPoint3d aux = new IPoint3d(vertexCenter.get(k).getCoords().getX() + 10, vertexCenter.get(k).getCoords().getY(), vertexCenter.get(k).getCoords().getZ());
				Arc arc = new Arc(vertexCenter.get(k).getCoords(), vertexStart.get(k).getCoords(), vertexEnd.get(k).getCoords(), aux);
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				opME.addEdge(vertexStart.get(k), vertexEnd.get(k), arc);
				edge = opME.getEdge();
				edges.add(edge);
			}

		} else if (curve instanceof QuadraticCurve) {
			// copy the control point
			ArrayList<Vertex> vertexControl = this.offsetVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			for(int j = 0; j < vertexControl.size(); j++){
				if (dataStructure.getEdges(vertexControl.get(j)).isEmpty()) {
					vertexControl.get(j).setCtrlVertex(true);
				}
			}
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			// copy the start point
			ArrayList<Vertex> vertexStart = this.offsetVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			// copy the end point
			ArrayList<Vertex> vertexEnd = this.offsetVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			// make a new quadratic curve
			for (int k = 0; k < numberOfCopies; k++){
				QuadraticCurve quad = new QuadraticCurve(vertexStart.get(k).getCoords(), vertexControl.get(k).getCoords(), vertexEnd.get(k).getCoords());
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				opME.addEdge(vertexStart.get(k), vertexEnd.get(k), quad);
				edge = opME.getEdge();
				edges.add(edge);
			}


		} else if (curve instanceof CubicCurve) {
			// copy the control point 1
			ArrayList<Vertex> vertexControl1 = this.offsetVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			for(int j = 0; j < vertexControl1.size(); j++){
				if (dataStructure.getEdges(vertexControl1.get(j)).isEmpty()) {
					vertexControl1.get(j).setCtrlVertex(true);
				}
			}
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			// copy the control point 2
			ArrayList<Vertex> vertexControl2 = this.offsetVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			for(int k = 0; k < vertexControl2.size(); k++){
				if (dataStructure.getEdges(vertexControl2.get(k)).isEmpty()) {
					vertexControl2.get(k).setCtrlVertex(true);
				}
			}
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			// copy the start point
			ArrayList<Vertex> vertexStart = this.offsetVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			// copy the end point
			ArrayList<Vertex> vertexEnd = this.offsetVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
			// make a new quadratic curve

			for (int i = 0; i < numberOfCopies; i++){
				CubicCurve cubic = new CubicCurve(vertexStart.get(i).getCoords(), vertexControl1.get(i).getCoords(), vertexControl2.get(i).getCoords(), vertexEnd.get(i).getCoords());
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				opME.addEdge(vertexStart.get(i), vertexEnd.get(i), cubic);
				edge = opME.getEdge();
				edges.add(edge);
			}
		}
		//	}

		return edges;

	}
	
	/**
	 * This method is to offset the selected vertex.
	 * @param v the vertex to offset
	 * @return the new vertex
	 */
	private Vertex offsetVertex2(Vertex v) {
		Vertex vertex = null;
		IPoint3d coords = v.getCoords();
		int j = 0;
		
		double x = coords.getX();
		double y = coords.getY();
		double z = coords.getZ();
		
		switch(axis) {
			case (1) : // axis X
				x += (j + 1) * distance;
				break;
			case (2) : // axis Y
				y += (j + 1) * distance;
				break;
			case (3) : // axis Z
				z += (j + 1) * distance;
				break;
			default :
				break;	
		}
		
		IPoint3d p = new IPoint3d(x, y, z);
		
		if (dataStructure.getVertex(p) == null) {
			EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
			opMV.addVertex(p);
			
			if (v.isCtrlVertex()) {
				dataStructure.getVertex(p).setCtrlVertex(true);
			}
			
			if (v.isNotMovable()) {
				dataStructure.getVertex(p).setNotMovable(true);
			}
			
			vertex = dataStructure.getVertex(p);
		} else {
			vertex = dataStructure.getVertex(p);
		}
		
		
		
		return /*dataStructure.getVertex(p);*/vertex;
	}
	
	/**
	 * This method offsets the selected edge.
	 * @param e the edge to offset
	 * @return the new edge
	 */
	private Edge offsetEdge2(Edge e) {
		Curve curve = e.getShapeCurve();
		Edge edge = new Edge();
		
		if (curve == null) {
			// copy the start point
			Vertex start = this.offsetVertex2(e.getVStart());
			this.verticesList.remove((Vertex) e.getVStart());
			// copy the end point
			Vertex end = this.offsetVertex2(e.getVEnd());
			this.verticesList.remove((Vertex) e.getVEnd());
			// make a new straight edge
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end);
			edge = opME.getEdge();
		} else if (curve instanceof Circle) {
			// copy the center point
			Vertex center = this.offsetVertex2(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			if (dataStructure.getEdges(center).isEmpty()) {
				center.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			// copy the start point
			Vertex start = this.offsetVertex2(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			this.verticesList.remove(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			// make a new circle
			Circle circle = new Circle(center.getCoords(), start.getCoords());
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, start, circle);
			edge = opME.getEdge();
		} else if (curve instanceof Arc) {
			// copy the center point
			Vertex center = this.offsetVertex2(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			if (dataStructure.getEdges(center).isEmpty()) {
				center.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			// copy the start point
			Vertex start = this.offsetVertex2(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			// copy the end point
			Vertex end = this.offsetVertex2(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			this.verticesList.remove(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			// make a new arc
			IPoint3d aux = new IPoint3d(center.getCoords().getX() + 10, center.getCoords().getY(), center.getCoords().getZ());
			Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), aux);
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end, arc);
			edge = opME.getEdge();
		} else if (curve instanceof QuadraticCurve) {
			// copy the control point
			Vertex control = this.offsetVertex2(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			if (dataStructure.getEdges(control).isEmpty()) {
				control.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			// copy the start point
			Vertex start = this.offsetVertex2(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			// copy the end point
			Vertex end = this.offsetVertex2(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			this.verticesList.remove(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			// make a new quadratic curve
			QuadraticCurve quad = new QuadraticCurve(start.getCoords(), control.getCoords(), end.getCoords());
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(start, end, quad);
			edge = opME.getEdge();
		} else if (curve instanceof CubicCurve) {
			// copy the control point 1
			Vertex control1 = this.offsetVertex2(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			if (dataStructure.getEdges(control1).isEmpty()) {
				control1.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			// copy the control point 2
			Vertex control2 = this.offsetVertex2(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			if (dataStructure.getEdges(control2).isEmpty()) {
				control2.setCtrlVertex(true);
			}
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			// copy the start point
			Vertex start = this.offsetVertex2(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			this.verticesList.remove(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			// copy the end point
			Vertex end = this.offsetVertex2(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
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
	 * This method offsets the face.
	 * @param f the face to offset
	 * @return the new face
	 */
	private Face offsetFace(Face f) {
		for (int i = 0; i < f.getLoopList().size(); i++) {
			boolean isCircle = false;
			Edge e = new Edge();
			ArrayList<Edge> copiedEdgesForFaceList = new ArrayList<Edge>();

			// coping the edges (and vertices) of the face
			if (f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) { // if it's a circle
				isCircle = true;
				e = this.offsetEdge2(f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());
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
						e = this.offsetEdge2(edgesOfFaceList.get(j));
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

				if (isCircle) {
					Loop loop = new Loop();
					loop.setHalfEdgeList(heList);
					face.getLoopList().add(loop);
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
					dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
					dataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);
				
				} else {			
				
				EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
				opMF.addFace(heList);
				Face faceHole = dataStructure.getFacesList().getLast();			

				EulerOperatorKFMH opKFME = new EulerOperatorKFMH(dataStructure);
				opKFME.makeHole(face, faceHole);
				
				}
				
			}
		}

		return face;
	}

} // end
