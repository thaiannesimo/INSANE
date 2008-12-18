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

package br.ufmg.dees.insane.ui.rich.geoJOGL.view.dialog;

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
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to draw a circle. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 19 nov 2008
 */
public class DrawCircleDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// fields
	private DecimalField fieldForRay1;
	private DecimalField fieldForRay2;
	private DecimalField fieldForCenterV;
	private DecimalField fieldForCenterX;
	private DecimalField fieldForCenterY;
	private DecimalField fieldForCenterZ;

	// labels
	private JLabel labelRay1;
	private JLabel labelRay2;
	private JLabel labelCenterV;
	private JLabel labelCenterX;
	private JLabel labelCenterY;
	private JLabel labelCenterZ;
	
	// radio buttons
	private JRadioButton centerByVertexRadioButton;
	private JRadioButton centerByCoordsRadioButton;
	private JRadioButton rightRadioButton;
	private JRadioButton leftRadioButton;
	private JRadioButton upRadioButton;
	private JRadioButton downRadioButton;
	
	// check box
	private JCheckBox fillPolyCheckBox;

	// buttons
	private JButton okCenterByVertexButton;
	private JButton okCenterByCoordsButton;
	private JButton closeButton;

	// panels
	private JPanel panelCenterDecision;
	private JPanel panelCenterByVertex;
	private JPanel panelCenterByCoords;
	private JPanel panelPointPosition;

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	private String vertexID;
	private IPoint3d center;
	private double ray;
	private double coordX;
	private double coordY;
	private double coordZ;
	private int pos;
	private Edge edge;
	private LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawCircleDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.dataStructure = ((GeoJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.state = (GeoJOGLViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		// ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp",
		// intFrame.getOwner().getLocale());
		initComponents();
	}

	// ************************************************************************************************************************************

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(270, 323);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Draw Circle");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel center decision
		panelCenterDecision = new JPanel();
		panelCenterDecision.setLayout(null);
		panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, "Center", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelCenterDecision.setBounds(5, 5, 251, 59);
		getContentPane().add(panelCenterDecision);
		
	// ************************************************************************************************************************************
		
		// center by vertex radio button
		centerByVertexRadioButton = new JRadioButton();
		centerByVertexRadioButton.setText("Use an existing vertex as center");
		centerByVertexRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		centerByVertexRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		centerByVertexRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (centerByVertexRadioButton.isSelected()) {
					centerByCoordsRadioButton.setSelected(false);
					panelCenterByCoords.setEnabled(false);
					labelCenterX.setEnabled(false);
					fieldForCenterX.setEnabled(false);
					labelCenterY.setEnabled(false);
					fieldForCenterY.setEnabled(false);
					labelCenterZ.setEnabled(false);
					fieldForCenterZ.setEnabled(false);
					labelRay2.setEnabled(false);
					fieldForRay2.setEnabled(false);
					okCenterByCoordsButton.setEnabled(false);
					
					centerByVertexRadioButton.setSelected(true);
					panelCenterByVertex.setEnabled(true);
					labelCenterV.setEnabled(true);
					fieldForCenterV.setEnabled(true);
					labelRay1.setEnabled(true);
					fieldForRay1.setEnabled(true);
					okCenterByVertexButton.setEnabled(true);
				} 
			}
		});
		centerByVertexRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelCenterDecision.add(centerByVertexRadioButton);
		centerByVertexRadioButton.setBounds(5, 15, 230, 20);
		
		// center by coords radio button
		centerByCoordsRadioButton = new JRadioButton();
		centerByCoordsRadioButton.setText("Create a new vertex to use as center");
		centerByCoordsRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		centerByCoordsRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		centerByCoordsRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (centerByCoordsRadioButton.isSelected()) {
					centerByCoordsRadioButton.setSelected(true);
					panelCenterByCoords.setEnabled(true);
					labelCenterX.setEnabled(true);
					fieldForCenterX.setEnabled(true);
					labelCenterY.setEnabled(true);
					fieldForCenterY.setEnabled(true);
					labelCenterZ.setEnabled(true);
					fieldForCenterZ.setEnabled(true);
					labelRay2.setEnabled(true);
					fieldForRay2.setEnabled(true);
					okCenterByCoordsButton.setEnabled(true);
					
					centerByVertexRadioButton.setSelected(false);
					panelCenterByVertex.setEnabled(false);
					labelCenterV.setEnabled(false);
					fieldForCenterV.setEnabled(false);
					labelRay1.setEnabled(false);
					fieldForRay1.setEnabled(false);
					okCenterByVertexButton.setEnabled(false);
				} 
			}
		});
		centerByCoordsRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelCenterDecision.add(centerByCoordsRadioButton);
		centerByCoordsRadioButton.setBounds(5, 34, 230, 20);
		
	// ************************************************************************************************************************************
		
		// panel center by vertex
		panelCenterByVertex = new JPanel();
		panelCenterByVertex.setLayout(null);
		panelCenterByVertex.setBorder(BorderFactory.createTitledBorder(null, "Existing Vertex", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelCenterByVertex.setBounds(5, 70, 124, 114);
		getContentPane().add(panelCenterByVertex);

		// vertex for center label
		labelCenterV = new JLabel();
		labelCenterV.setText("Vertex ID");
		labelCenterV.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByVertex.add(labelCenterV);
		labelCenterV.setBounds(10, 15, 65, 25);
		// vertex for center field
		fieldForCenterV = new DecimalField();
		fieldForCenterV.setText("0");
		fieldForCenterV.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByVertex.add(fieldForCenterV);
		fieldForCenterV.setBounds(65, 15, 50, 25);
		// ray label
		labelRay1 = new JLabel();
		labelRay1.setText("Ray Size");
		labelRay1.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByVertex.add(labelRay1);
		labelRay1.setBounds(10, 45, 65, 25);
		// ray field
		fieldForRay1 = new DecimalField();
		fieldForRay1.setText("0.0");
		fieldForRay1.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByVertex.add(fieldForRay1);
		fieldForRay1.setBounds(65, 45, 50, 25);

		// ok [center by vertex] button
		okCenterByVertexButton = new JButton();
		okCenterByVertexButton.setText("OK");
		okCenterByVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByVertex.add(okCenterByVertexButton);
		okCenterByVertexButton.setBounds(23, 80, 80, 25);
		okCenterByVertexButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				vertexID = fieldForCenterV.getText().trim();
				ray = Double.parseDouble(fieldForRay1.getText());

				for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vertexID.trim())) {
						center = dataStructure.getPlanarSubdivision().getVertexList().get(i).getCoords();
					}
				}

				if ((center != null) & (vertexID != null) & (ray != 0)) {
					for (double a = 0; a < 2 * Math.PI; a += 2 * Math.PI / 100) {
						double x = ray * Math.cos(a) + center.getX();
						double y = ray * Math.sin(a) + center.getY();
						
						IPoint3d point = new IPoint3d();
						point.setX(x);
						point.setY(y);
						point.setZ(center.getZ());
						
						pList.add(point);	
					}
					
					create();
					
					if (fillPolyCheckBox.isSelected()) {
						makeFace();
					}
					
					fieldForCenterV.setText("0");
					fieldForCenterV.repaint();
					fieldForRay1.setText("0.0");
					fieldForRay1.repaint();
					//panelCenterByVertex.repaint();
					
				}
			}
		});

	// ************************************************************************************************************************************
		
		// panel center by coords
		panelCenterByCoords = new JPanel();
		panelCenterByCoords.setLayout(null);
		panelCenterByCoords.setBorder(BorderFactory.createTitledBorder(null, "New Vertex", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelCenterByCoords.setBounds(132, 70, 124, 174);
		getContentPane().add(panelCenterByCoords);

		// coordinate X of center label
		labelCenterX = new JLabel();
		labelCenterX.setText("Coord X");
		labelCenterX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByCoords.add(labelCenterX);
		labelCenterX.setBounds(10, 15, 65, 25);
		// coordinate X of center field
		fieldForCenterX = new DecimalField();
		fieldForCenterX.setText("0.0");
		fieldForCenterX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByCoords.add(fieldForCenterX);
		fieldForCenterX.setBounds(65, 15, 50, 25);
		// coordinate Y of center label
		labelCenterY = new JLabel();
		labelCenterY.setText("Coord Y");
		labelCenterY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByCoords.add(labelCenterY);
		labelCenterY.setBounds(10, 45, 65, 25);
		// coordinate Y of center field
		fieldForCenterY = new DecimalField();
		fieldForCenterY.setText("0.0");
		fieldForCenterY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByCoords.add(fieldForCenterY);
		fieldForCenterY.setBounds(65, 45, 50, 25);
		// coordinate Z of center label
		labelCenterZ = new JLabel();
		labelCenterZ.setText("Coord Z");
		labelCenterZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByCoords.add(labelCenterZ);
		labelCenterZ.setBounds(10, 75, 65, 25);
		// coordinate Z of center field
		fieldForCenterZ = new DecimalField();
		fieldForCenterZ.setText("0.0");
		fieldForCenterZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByCoords.add(fieldForCenterZ);
		fieldForCenterZ.setBounds(65, 75, 50, 25);
		// ray label
		labelRay2 = new JLabel();
		labelRay2.setText("Ray Size");
		labelRay2.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByCoords.add(labelRay2);
		labelRay2.setBounds(10, 105, 65, 25);
		// ray field
		fieldForRay2 = new DecimalField();
		fieldForRay2.setText("0.0");
		fieldForRay2.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByCoords.add(fieldForRay2);
		fieldForRay2.setBounds(65, 105, 50, 25);
		
		// ok [center by coords] button
		okCenterByCoordsButton = new JButton();
		okCenterByCoordsButton.setText("OK");
		okCenterByCoordsButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByCoords.add(okCenterByCoordsButton);
		okCenterByCoordsButton.setBounds(23, 140, 80, 25);
		okCenterByCoordsButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				coordX = Double.parseDouble(fieldForCenterX.getText());
				coordY = Double.parseDouble(fieldForCenterY.getText());
				coordZ = Double.parseDouble(fieldForCenterZ.getText());
				ray = Double.parseDouble(fieldForRay2.getText());

				center = new IPoint3d(coordX, coordY, coordZ); 

				if ((center != null) & (ray != 0)) {
					EulerOperatorMV opMVc = new EulerOperatorMV(dataStructure);
					opMVc.addVertex(center);
					
					for (double a = 0; a < 2 * Math.PI; a += 2 * Math.PI / 100) {
						double x = ray * Math.cos(a) + center.getX();
						double y = ray * Math.sin(a) + center.getY();
						
						IPoint3d point = new IPoint3d();
						point.setX(x);
						point.setY(y);
						point.setZ(coordZ);
						
						pList.add(point);	
					}
					
					create();
					
					if (fillPolyCheckBox.isSelected()) {
						makeFace();
					}
					
					fieldForCenterX.setText("0.0");
					fieldForCenterX.repaint();
					fieldForCenterY.setText("0.0");
					fieldForCenterY.repaint();
					fieldForCenterZ.setText("0.0");
					fieldForCenterZ.repaint();
					fieldForRay2.setText("0.0");
					fieldForRay2.repaint();
					//panelCenterByCoords.repaint();
					
				} 
			}
		});

	// ************************************************************************************************************************************
		
		// panel point position
		panelPointPosition = new JPanel();
		panelPointPosition.setLayout(null);
		panelPointPosition.setBorder(BorderFactory.createTitledBorder(null, "Edge's Vertex Position", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelPointPosition.setBounds(5, 185, 124, 59);
		getContentPane().add(panelPointPosition);
		
	// ************************************************************************************************************************************
		
		// fill polygon check box
		fillPolyCheckBox = new JCheckBox();
		fillPolyCheckBox.setText("Fill circle (create face)");
		fillPolyCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(fillPolyCheckBox);
		fillPolyCheckBox.setBounds(10, 243, 250, 25);

	// ************************************************************************************************************************************
		
		// right position radio button
		rightRadioButton = new JRadioButton();
		rightRadioButton.setText("Right");
		rightRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		rightRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		rightRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (rightRadioButton.isSelected()) {
					pos = 0;
					leftRadioButton.setSelected(false);
					upRadioButton.setSelected(false);
					downRadioButton.setSelected(false);
				} 
			}
		});
		rightRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelPointPosition.add(rightRadioButton);
		rightRadioButton.setBounds(10, 13, 50, 20);
		
		// left position radio button
		leftRadioButton = new JRadioButton();
		leftRadioButton.setText("Left");
		leftRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		leftRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		leftRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (leftRadioButton.isSelected()) {
					pos = 50;
					rightRadioButton.setSelected(false);
					upRadioButton.setSelected(false);
					downRadioButton.setSelected(false);
				} 
			}
		});
		leftRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelPointPosition.add(leftRadioButton);
		leftRadioButton.setBounds(10, 32, 50, 20);
		
		// up position radio button
		upRadioButton = new JRadioButton();
		upRadioButton.setText("Up");
		upRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		upRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		upRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (upRadioButton.isSelected()) {
					pos = 25;
					leftRadioButton.setSelected(false);
					rightRadioButton.setSelected(false);
					downRadioButton.setSelected(false);
				} 
			}
		});
		upRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelPointPosition.add(upRadioButton);
		upRadioButton.setBounds(67, 13, 50, 20);
		
		// down position radio button
		downRadioButton = new JRadioButton();
		downRadioButton.setText("Down");
		downRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		downRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		downRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (downRadioButton.isSelected()) {
					pos = 75;
					leftRadioButton.setSelected(false);
					upRadioButton.setSelected(false);
					rightRadioButton.setSelected(false);
				} 
			}
		});
		downRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelPointPosition.add(downRadioButton);
		downRadioButton.setBounds(67, 32, 50, 20);
				
	// ************************************************************************************************************************************
		
		// initial position set on "down"
		downRadioButton.setSelected(true);
		pos = 75;
		
		// initial selection on "center by vertex"
		centerByCoordsRadioButton.setSelected(false);
		panelCenterByCoords.setEnabled(false);
		labelCenterX.setEnabled(false);
		fieldForCenterX.setEnabled(false);
		labelCenterY.setEnabled(false);
		fieldForCenterY.setEnabled(false);
		labelCenterZ.setEnabled(false);
		fieldForCenterZ.setEnabled(false);
		labelRay2.setEnabled(false);
		fieldForRay2.setEnabled(false);
		okCenterByCoordsButton.setEnabled(false);
		
		centerByVertexRadioButton.setSelected(true);
		panelCenterByVertex.setEnabled(true);
		labelCenterV.setEnabled(true);
		fieldForCenterV.setEnabled(true);
		labelRay1.setEnabled(true);
		fieldForRay1.setEnabled(true);
		okCenterByVertexButton.setEnabled(true);
		
	// ************************************************************************************************************************************
		
		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(87, 268, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});
		
	} // end of initComponents

	// ************************************************************************************************************************************
	
	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) { }

	// ************************************************************************************************************************************
	
	/**
	 * This method calculates and creates the new vertex for the edge and also the edge itself.
	 */
	private void create() {

		EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
		IPoint3d p = new IPoint3d();
		if (pos == 0) {
			p.setX(center.getX() + ray);
			p.setY(center.getY());
			p.setZ(center.getZ());
		}
		if (pos == 25) {
			p.setX(center.getX());
			p.setY(center.getY() + ray);
			p.setZ(center.getZ());
		}
		if (pos == 50) {
			p.setX(center.getX() - ray);
			p.setY(center.getY());
			p.setZ(center.getZ());
		}
		if (pos == 75) {
			p.setX(center.getX());
			p.setY(center.getX() - ray);
			p.setZ(center.getZ());
		}
		opMV.addVertex(p);

		Circle curve = new Circle(center, p);
		Vertex vertex = dataStructure.getVerticesList().getLast();
		
		EulerOperatorME opME = new EulerOperatorME(dataStructure);
		opME.addEdge(vertex, vertex, curve);
		
		this.edge = dataStructure.getEdgesList().getLast();
		
		((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
		((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
		((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
		((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
		((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();					
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
	
		pList.clear();

	}
	
	// ************************************************************************************************************************************
	
	/**
	 * This method makes a circular face using the circular shape.
	 */
	private void makeFace() {
		ArrayList<Edge> circleEdgesList = new ArrayList<Edge>();
		Circle auxCurve = (Circle) edge.getShapeCurve();
		int np = auxCurve.getAuxiliarPoints().length;
		for (int a = 0; a < (np - 1); a++) {
			IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
			IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
			Vertex v1 = new Vertex("", coord1);
			Vertex v2 = new Vertex("", coord2);
			Edge aux = new Edge(v1, v2);
			circleEdgesList.add(aux);
		}
		IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
		IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
		Vertex v1 = new Vertex("", coord1);
		Vertex v2 = new Vertex("", coord2);
		Edge aux = new Edge(v1, v2);
		circleEdgesList.add(aux);
		
		if (circleEdgesList.size() > 2) {
			
			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
			heList = dataStructure.getHalfEdgesToFace(circleEdgesList);
			
			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
			opMF.addFace(heList);
			
			dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setEdge(edge);
			dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setVertex(edge.getVStart());
			dataStructure.getFacesList().getLast().getLoopList().get(0).setHalfEdgeList(heList);
			
			if (opMF.getMessage() == null) {
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
			} else {
				JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
			}
		}
	}
	
	
} // end