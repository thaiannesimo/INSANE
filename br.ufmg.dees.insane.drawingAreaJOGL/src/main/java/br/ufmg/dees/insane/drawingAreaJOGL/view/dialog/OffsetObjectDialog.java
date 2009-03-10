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
//	private ArrayList<Face> facesList = new ArrayList<Face>();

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
		JOptionPane.showMessageDialog(intFrame, "This command works only for points and individual straight lines.\n\n(this will be fixed soon)", "Sorry!", 2);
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
//		facesList = controller.getSelectedFacesList();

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
			
			EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
			opMV.addVertex(p);
			vertices.add(dataStructure.getVertex(p));
		}
		return vertices;
	}
	
	/**
	 * This method is to offset the selected edges.
	 * @param eList the list of edges to rotate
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
				start = (this.offsetVertex(eList.get(i).getVStart())).get(j);
				if (verticesList.contains((Vertex) eList.get(i).getVStart())) {
					this.verticesList.remove((Vertex) eList.get(i).getVStart());
				}
				end = (this.offsetVertex(eList.get(i).getVEnd())).get(j);
				if (verticesList.contains((Vertex) eList.get(i).getVEnd())) {
					this.verticesList.remove((Vertex) eList.get(i).getVEnd());
				}
				
				// get the curve of the edge (if it exists)
				Curve curve = eList.get(i).getShapeCurve();
				Curve newCurve = null;
				
				if (curve == null) {
					
				} else if (curve instanceof Circle) {
					// copy the center of the circle
					center = this.offsetVertex(dataStructure.getVertex(((Circle) eList.get(i).getShapeCurve()).getCenter())).getFirst();
					if (verticesList.contains((Vertex) dataStructure.getVertex(((Circle) eList.get(i).getShapeCurve()).getCenter()))) {
						this.verticesList.remove((Vertex) dataStructure.getVertex(((Circle) eList.get(i).getShapeCurve()).getCenter()));
					}
					dataStructure.getVertex(center.getCoords()).setCtrlVertex(true);
					// set the new curve
					newCurve = new Circle(center.getCoords(), start.getCoords());
				} else if (curve instanceof Arc) {
					// copy the center of the arc
					center = this.offsetVertex(dataStructure.getVertex(((Arc) eList.get(i).getShapeCurve()).getCenter())).getFirst();
					if (verticesList.contains((Vertex) dataStructure.getVertex(((Arc) eList.get(i).getShapeCurve()).getCenter()))) {
						this.verticesList.remove((Vertex) dataStructure.getVertex(((Arc) eList.get(i).getShapeCurve()).getCenter()));
					}
					dataStructure.getVertex(center.getCoords()).setCtrlVertex(true);
					// set the new curve
					Vertex aux = new Vertex("", new IPoint3d(start.getCoords().getX() + 10, start.getCoords().getY(), start.getCoords().getZ()));
					newCurve = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), aux.getCoords());
				} else if (curve instanceof QuadraticCurve) {
					// copy the control point of the quadratic curve
					control1 = this.offsetVertex(dataStructure.getVertex(((QuadraticCurve) eList.get(i).getShapeCurve()).getControlPoint())).getFirst();
					if (verticesList.contains((Vertex) dataStructure.getVertex(((QuadraticCurve) eList.get(i).getShapeCurve()).getControlPoint()))) {
						this.verticesList.remove((Vertex) dataStructure.getVertex(((QuadraticCurve) eList.get(i).getShapeCurve()).getControlPoint()));
					}
					dataStructure.getVertex(control1.getCoords()).setCtrlVertex(true);
					// set the new curve
					newCurve = new QuadraticCurve(start.getCoords(), control1.getCoords(), end.getCoords());
				} else if (curve instanceof CubicCurve) {
					// copy the control point 1 of the quadratic curve
					control1 = this.offsetVertex(dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint1())).getFirst();
					if (verticesList.contains((Vertex) dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint1()))) {
						this.verticesList.remove((Vertex) dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint1()));
					}
					dataStructure.getVertex(control1.getCoords()).setCtrlVertex(true);
					// copy the control point 2 of the quadratic curve
					control2 = this.offsetVertex(dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint2())).getFirst();
					if (verticesList.contains((Vertex) dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint2()))) {
						this.verticesList.remove((Vertex) dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint2()));
					}
					dataStructure.getVertex(control2.getCoords()).setCtrlVertex(true);
					// set the new curve
					newCurve = new CubicCurve(start.getCoords(), control1.getCoords(), control2.getCoords(), end.getCoords());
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
