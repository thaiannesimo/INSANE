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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * A dialog to offset an object.
 * @author Vilela, Carlos Henrique Belem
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
	// private GeoJOGLViewState state;

	// array lists
	private ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
	private ArrayList<Edge> edgesList = new ArrayList<Edge>();
	private ArrayList<Face> facesList = new ArrayList<Face>();

	private int axis = 3; // (1)X / (2)Y / (3)Z
	private int numberOfCopies;
	private double distance;
	private Vertex v1;
	private Vertex v2;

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
		// this.state = (GeoJOGLViewState) ((IViewJOGL)
		// this.intFrame.getView()).getViewStateJOGL();
		// this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		JOptionPane.showMessageDialog(intFrame, "This method (still) doesn't work for edges and faces.\n\n(this will be fixed soon)", "Sorry!", 2);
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
		panelAxis.setBorder(BorderFactory.createTitledBorder(null, "Axis", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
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
				}
			}
		});
		radioButtonZ.setMargin(new Insets(0, 0, 0, 0));
		panelAxis.add(radioButtonZ);
		radioButtonZ.setBounds(160, 20, 60, 20);

// *****************************************************************************************************************************************

		// panel details
		panelDetails.setLayout(null);
		panelDetails.setBorder(BorderFactory.createTitledBorder(null, "Details", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelDetails.setBounds(5, 60, 230, 80);
		getContentPane().add(panelDetails);

		// label number of copies
		labelNumber.setText("Number of copies");
		labelNumber.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(labelNumber);
		labelNumber.setBounds(30, 15, 220, 25);

		// field number of copies
		fieldNumber.setText("1");
		fieldNumber.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(fieldNumber);
		fieldNumber.setBounds(115, 15, 40, 25);
		
		// label number of copies
		labelDistance.setText("Distance (+/-)");
		labelDistance.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(labelDistance);
		labelDistance.setBounds(30, 45, 220, 25);

		// field number of copies
		fieldDistance.setText("-3.0");
		fieldDistance.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(fieldDistance);
		fieldDistance.setBounds(115, 45, 40, 25);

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

				//offsetFaces(facesList);
				offsetEdges(edgesList);
				for (int i = 0; i < verticesList.size(); i++) {
					offsetVertex(verticesList.get(i));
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
		// TODO Auto-generated method stub

	}

	/**
	 * This method is to offset the selected vertex.
	 * @param v the vertex to offset
	 * @return the new vertex
	 */
	private LinkedList<Vertex> offsetVertex(Vertex v) {
		LinkedList<Vertex> vertices = new LinkedList<Vertex>();
		for (int j = 0; j < numberOfCopies; j++) {
			IPoint3d coords = v.getCoords();
			
			double x = coords.getX();
			double y = coords.getY();
			double z = coords.getZ();
			
			switch(axis) {
				case (1) : // axis X
					{ x += (j + 1) * distance; break; }
				case (2) : // axis Y
					{ y += (j + 1) * distance; break; }
				case (3) : // axis Z
					{ z += (j + 1) * distance; break; }
			}
			
			IPoint3d p = new IPoint3d(x, y, z);
			
			EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
			opMV.addVertex(p);
			vertices.add(dataStructure.getVertex(p));
		}
		return vertices;
	}
	
	/**
	 * This method is to offset the selected edges.
	 */
	private void offsetEdges(ArrayList<Edge> eList) {

		for (int i = 0; i < eList.size(); i++) {
			for (int j = 0; j < numberOfCopies; j++) {
				Vertex start = null;
				Vertex end = null;
				Vertex center = null;
				Vertex control1 = null;
				Vertex control2 = null;
				
				EulerOperatorME opME = new EulerOperatorME(dataStructure);

				// copy start and end points
				start = (this.offsetVertex(eList.get(i).getVStart())).get(numberOfCopies);
				if (verticesList.contains((Vertex) eList.get(i).getVStart())) {
					this.verticesList.remove((Vertex) eList.get(i).getVStart());
				}
				end = (this.offsetVertex(eList.get(i).getVEnd())).get(numberOfCopies);
				if (verticesList.contains((Vertex) eList.get(i).getVEnd())) {
					this.verticesList.remove((Vertex) eList.get(i).getVEnd());
				}
				
				// get the curve of the edge (if it exists)
				Curve curve = eList.get(i).getShapeCurve();
				Curve newCurve = null;
				
				if (curve == null) {
					
				} else if (curve instanceof Circle) {
					// copy the center of the circle
					center = this.offsetVertex(dataStructure.getVertex(((Circle) eList.get(i).getShapeCurve()).getCenter())).get(0);
					if (verticesList.contains((Vertex) dataStructure.getVertex(((Circle) eList.get(i).getShapeCurve()).getCenter()))) {
						this.verticesList.remove((Vertex) dataStructure.getVertex(((Circle) eList.get(i).getShapeCurve()).getCenter()));
					}
					// set the new curve
					newCurve = new Circle(center, );
				} else if (curve instanceof Arc) {
					// copy the center of the arc
					IPoint3d center = ((Arc) eList.get(i).getShapeCurve()).getCenter();
						
					double xC = center.getX() + deltaX;
					double yC = center.getY() + deltaY;
					double zC = center.getZ() + deltaZ;
						
					IPoint3d pC = new IPoint3d(xC, yC, zC);
					opMV.addVertex(pC);
					this.verticesList.remove((Vertex) dataStructure.getVertex(((Arc) eList.get(i).getShapeCurve()).getCenter()));
					
					Vertex vC = dataStructure.getVertex(pC);
					vC.setCtrlVertex(true);
						
					// copy the edge with the curve 'Arc'
					Vertex v3 = new Vertex("", new IPoint3d(v1.getCoords().getX() + 10, v1.getCoords().getY(), v1.getCoords().getZ()));
					Arc arc = new Arc(vC.getCoords(), v1.getCoords(), v2.getCoords(), v3.getCoords());
					arc.setNParts(((Arc) eList.get(i).getShapeCurve()).getNParts());
					opME.addEdge(v1, v2, arc);
					edge = dataStructure.getEdgesList().getLast();
				} else if (curve instanceof QuadraticCurve) {
					// copy the control point of the quadratic curve
					IPoint3d control = ((QuadraticCurve) eList.get(i).getShapeCurve()).getControlPoint();
						
					double xC = control.getX() + deltaX;
					double yC = control.getY() + deltaY;
					double zC = control.getZ() + deltaZ;
						
					IPoint3d pC = new IPoint3d(xC, yC, zC);
					opMV.addVertex(pC);
					this.verticesList.remove((Vertex) dataStructure.getVertex(((QuadraticCurve) eList.get(i).getShapeCurve()).getControlPoint()));
					Vertex vC = dataStructure.getVertex(pC);
					vC.setCtrlVertex(true);
						
					// copy the edge with the curve 'QuadraticCurve'
					QuadraticCurve quad = new QuadraticCurve(v1.getCoords(), vC.getCoords(), v2.getCoords());
					opME.addEdge(v1, v2, quad);
					edge = dataStructure.getEdgesList().getLast();
				} else if (curve instanceof CubicCurve) {
					// copy the control point 1 of the cubic curve
					IPoint3d control = ((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint1();
						
					double xC = control.getX() + deltaX;
					double yC = control.getY() + deltaY;
					double zC = control.getZ() + deltaZ;
					
					IPoint3d pC = new IPoint3d(xC, yC, zC);
					opMV.addVertex(pC);
					this.verticesList.remove((Vertex) dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint1()));
						
					Vertex vC = dataStructure.getVertex(pC);
					vC.setCtrlVertex(true);
						
					// copy the control point 2 of the cubic curve
					IPoint3d control2 = ((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint2();
					
					double xC2 = control2.getX() + deltaX;
					double yC2 = control2.getY() + deltaY;
					double zC2 = control2.getZ() + deltaZ;
						
					IPoint3d pC2 = new IPoint3d(xC2, yC2, zC2);
					opMV.addVertex(pC2);
					this.verticesList.remove((Vertex) dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint2()));
						
					Vertex vC2 = dataStructure.getVertex(pC2);
					vC2.setCtrlVertex(true);
						
					// copy the edge with the curve 'CubicCurve'
					CubicCurve cubic = new CubicCurve(v1.getCoords(), vC.getCoords(), vC2.getCoords(), v2.getCoords());
					opME.addEdge(v1, v2, cubic);
					edge = dataStructure.getEdgesList().getLast();
				}
				
				// make the edge
				int size = dataStructure.getVerticesList().size();
				for (int k = 0; k < numberOfCopies; k++) {
					v1 = dataStructure.getVerticesList().get(size - (k + 1));
					v2 = dataStructure.getVerticesList().get(size - (k + 1 + numberOfCopies));
					opME.addEdge(v1, v2, newCurve);
				}
			}
		}
	}
	
} // end
