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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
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
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectEdgeCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectFaceCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetSelectVertexCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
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
 * A dialog to move an object.
 * @author Vilela, Carlos Henrique Belem
 * @since 05 mar 2009
 */
public class MoveObjectDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelV1ID;
	private JLabel labelV1CoordX;
	private JLabel labelV1CoordY;
	private JLabel labelV1CoordZ;
	private JLabel labelV2ID;
	private JLabel labelV2CoordX;
	private JLabel labelV2CoordY;
	private JLabel labelV2CoordZ;

	// fields
	private DecimalField fieldV1ID;
	private DecimalField fieldV1CoordX;
	private DecimalField fieldV1CoordY;
	private DecimalField fieldV1CoordZ;
	private DecimalField fieldV2ID;
	private DecimalField fieldV2CoordX;
	private DecimalField fieldV2CoordY;
	private DecimalField fieldV2CoordZ;

	// buttons
	private JButton verticesSelectButton;
	private JButton edgesSelectButton;
	private JButton facesSelectButton;
	private JButton getBasePointButton;
	private JButton getFinalPointButton;
	private JButton okButton;
	private JButton closeButton;

	// radio buttons
	private JRadioButton existingV1RadioButton;
	private JRadioButton newV1RadioButton;
	private JRadioButton getV1RadioButton;
	private JRadioButton existingV2RadioButton;
	private JRadioButton newV2RadioButton;
	private JRadioButton getV2RadioButton;

	// check boxes
	private JCheckBox createNewVertexBaseCheckBox;
	private JCheckBox createNewVertexFinalCheckBox;
	
	// panels 
	private JPanel panelVertices;
	private JPanel panelEdges;
	private JPanel panelFaces;
	private JPanel panelVertex1;
	private JPanel panelVertex2;
	
	// scroll panes
	private JScrollPane selectedVerticesScrollPane;
	private JScrollPane selectedEdgesScrollPane;
	private JScrollPane selectedFacesScrollPane;

	// lists
	private JList selectedVerticesList;
	private JList selectedEdgesList;
	private JList selectedFacesList;
	
	// label lists
	private String[] selectedVerticesLabelList;
	private String[] selectedEdgesLabelList;
	private String[] selectedFacesLabelList;
	
	// linked lists
//	private LinkedList<String> verticesIDsList = new LinkedList<String>();
//	private LinkedList<String> edgesIDsList = new LinkedList<String>();
//	private LinkedList<String> facesIDsList = new LinkedList<String>();
	
	// array lists
	private ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
	private ArrayList<Edge> edgesList = new ArrayList<Edge>();
	private ArrayList<Face> facesList = new ArrayList<Face>();
	private ArrayList<Edge> eListNewObject = new ArrayList<Edge>();
	
	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
//	private GeoJOGLViewState state;

	private String v1ID;
	private IPoint3d v1Coords;
	private Vertex v1;
	private String v2ID;
	private IPoint3d v2Coords;
	private Vertex v2;
	private int sizeV;
	private int sizeE;
	private int sizeF;
	private double deltaX;
	private double deltaY;
	private double deltaZ;
	private Face face;

// ***************************************************************************************************************************************** //		
	
	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public MoveObjectDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		// this.state = (GeoJOGLViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		// this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		initComponents();
	}

// ***************************************************************************************************************************************** //		

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(305, 458);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Move Objects");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);
		clearAll();

// ***************************************************************************************************************************************** //		
		
		// initializing all the variables
		panelVertices = new JPanel();
		verticesSelectButton = new JButton();
		panelEdges = new JPanel();
		edgesSelectButton = new JButton();
		panelFaces = new JPanel();
		facesSelectButton = new JButton();
		panelVertex1 = new JPanel();
		existingV1RadioButton = new JRadioButton();
		labelV1ID = new JLabel();
		fieldV1ID = new DecimalField();
		newV1RadioButton = new JRadioButton();
		labelV1CoordX = new JLabel();
		fieldV1CoordX = new DecimalField();
		labelV1CoordY = new JLabel();
		fieldV1CoordY = new DecimalField();
		labelV1CoordZ = new JLabel();
		fieldV1CoordZ = new DecimalField();
		createNewVertexBaseCheckBox = new JCheckBox();
		getV1RadioButton = new JRadioButton();
		getBasePointButton = new JButton();
		panelVertex2 = new JPanel();
		existingV2RadioButton = new JRadioButton();
		labelV2ID = new JLabel();
		fieldV2ID = new DecimalField();
		newV2RadioButton = new JRadioButton();
		labelV2CoordX = new JLabel();
		fieldV2CoordX = new DecimalField();
		labelV2CoordY = new JLabel();
		fieldV2CoordY = new DecimalField();
		labelV2CoordZ = new JLabel();
		fieldV2CoordZ = new DecimalField();
		createNewVertexFinalCheckBox = new JCheckBox();
		getV2RadioButton = new JRadioButton();
		getFinalPointButton = new JButton();
		
		verticesList = controller.getSelectedVerticesList();
		edgesList = controller.getSelectedEdgesList();
		facesList = controller.getSelectedFacesList();
		
// ***************************************************************************************************************************************** //				
		
		// panel vertices to move
		panelVertices.setLayout(new GridLayout());
		panelVertices.setBorder(BorderFactory.createTitledBorder(null, "Vertices to Move", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertices.setBounds(5, 5, 95, 110);
		getContentPane().add(panelVertices);
		
		// selected vertices list
		sizeV = verticesList.size();
		if (sizeV != 0) {
			selectedVerticesLabelList = new String[sizeV];
			for (int i = 0; i < sizeV; i++) {
				selectedVerticesLabelList[i] = verticesList.get(i).getId();
			}	
		} else {
			selectedVerticesLabelList = new String[1];
			selectedVerticesLabelList[0] = "null";
		}
		selectedVerticesList = new JList(selectedVerticesLabelList);
		selectedVerticesList.setBackground(new Color(0, 0, 0));
		selectedVerticesList.setForeground(new Color(0, 255, 0));
		selectedVerticesList.setFont(new Font("Arial", Font.PLAIN, 11));
		selectedVerticesScrollPane = new JScrollPane();
		selectedVerticesScrollPane.setViewportView(selectedVerticesList);
		panelVertices.add(selectedVerticesScrollPane);
		
		// vertices select button
		verticesSelectButton.setText("Select");
		verticesSelectButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(verticesSelectButton);
		verticesSelectButton.setBounds(13, 120, 80, 25);
		verticesSelectButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				new SetSelectVertexCommand(intFrame).execute();
				
				verticesList = controller.getSelectedVerticesList();
				int size = verticesList.size();
				selectedVerticesLabelList = new String[size];
				for (int i = 0; i < size; i++) {
					selectedVerticesLabelList[i] = verticesList.get(i).getId();
				}
				selectedVerticesList = new JList(selectedVerticesLabelList);
				selectedVerticesList.setBackground(new Color(0, 0, 0));
				selectedVerticesList.setForeground(new Color(0, 255, 0));
				selectedVerticesList.setFont(new Font("Arial", Font.PLAIN, 11));
				selectedVerticesScrollPane.setViewportView(selectedVerticesList);
				selectedVerticesScrollPane.repaint();
			}
		});
		
		// panel edges to move
		panelEdges.setLayout(new GridLayout());
		panelEdges.setBorder(BorderFactory.createTitledBorder(null, "Edges to Move", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelEdges.setBounds(100, 5, 95, 110);
		getContentPane().add(panelEdges);
		
		// selected edges list
		sizeE = edgesList.size();
		if (sizeE != 0) {
			selectedEdgesLabelList = new String[sizeE];
			for (int i = 0; i < sizeE; i++) {
				selectedEdgesLabelList[i] = edgesList.get(i).getId();
			}	
		} else {
			selectedEdgesLabelList = new String[1];
			selectedEdgesLabelList[0] = "null";
		}
		selectedEdgesList = new JList(selectedEdgesLabelList);
		selectedEdgesList.setBackground(new Color(0, 0, 0));
		selectedEdgesList.setForeground(new Color(0, 255, 0));
		selectedEdgesList.setFont(new Font("Arial", Font.PLAIN, 11));
		selectedEdgesScrollPane = new JScrollPane();
		selectedEdgesScrollPane.setViewportView(selectedEdgesList);
		panelEdges.add(selectedEdgesScrollPane);
		
		// edges select button
		edgesSelectButton.setText("Select");
		edgesSelectButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(edgesSelectButton);
		edgesSelectButton.setBounds(107, 120, 80, 25);
		edgesSelectButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				new SetSelectEdgeCommand(intFrame).execute();
				
				edgesList = controller.getSelectedEdgesList();
				int size = edgesList.size();
				selectedEdgesLabelList = new String[size];
				for (int i = 0; i < size; i++) {
					selectedEdgesLabelList[i] = edgesList.get(i).getId();
				}
				selectedEdgesList = new JList(selectedEdgesLabelList);
				selectedEdgesList.setBackground(new Color(0, 0, 0));
				selectedEdgesList.setForeground(new Color(0, 255, 0));
				selectedEdgesList.setFont(new Font("Arial", Font.PLAIN, 11));
				selectedEdgesScrollPane.setViewportView(selectedEdgesList);
				selectedEdgesScrollPane.repaint();
			}
		});
		
		// panel vertices to move
		panelFaces.setLayout(new GridLayout());
		panelFaces.setBorder(BorderFactory.createTitledBorder(null, "Faces to Move", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelFaces.setBounds(195, 5, 95, 110);
		getContentPane().add(panelFaces);
		
		// selected edges list
		sizeF = facesList.size();
		if (sizeF != 0) {
			selectedFacesLabelList = new String[sizeF];
			for (int i = 0; i < sizeF; i++) {
				selectedFacesLabelList[i] = facesList.get(i).getId();
			}	
		} else {
			selectedFacesLabelList = new String[1];
			selectedFacesLabelList[0] = "null";
		}
		selectedFacesList = new JList(selectedFacesLabelList);
		selectedFacesList.setBackground(new Color(0, 0, 0));
		selectedFacesList.setForeground(new Color(0, 255, 0));
		selectedFacesList.setFont(new Font("Arial", Font.PLAIN, 11));
		selectedFacesScrollPane = new JScrollPane();
		selectedFacesScrollPane.setViewportView(selectedFacesList);
		panelFaces.add(selectedFacesScrollPane);
		
		// faces select button
		facesSelectButton.setText("Select");
		facesSelectButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(facesSelectButton);
		facesSelectButton.setBounds(202, 120, 80, 25);
		facesSelectButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				new SetSelectFaceCommand(intFrame).execute();
				
				facesList = controller.getSelectedFacesList();
				int size = edgesList.size();
				selectedFacesLabelList = new String[size];
				for (int i = 0; i < size; i++) {
					selectedFacesLabelList[i] = facesList.get(i).getId();
				}
				selectedFacesList = new JList(selectedFacesLabelList);
				selectedFacesList.setBackground(new Color(0, 0, 0));
				selectedFacesList.setForeground(new Color(0, 255, 0));
				selectedFacesList.setFont(new Font("Arial", Font.PLAIN, 11));
				selectedFacesScrollPane.setViewportView(selectedFacesList);
				selectedFacesScrollPane.repaint();
			}
		});

// ***************************************************************************************************************************************** //		
		
		// panel vertex 1
		panelVertex1.setLayout(null);
		panelVertex1.setBorder(BorderFactory.createTitledBorder(null, "Base Point", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertex1.setBounds(5, 150, 143, 243);
		getContentPane().add(panelVertex1);

		// use existing vertex 1 radio button
		existingV1RadioButton.setText("Use existing vertex");
		existingV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		existingV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		existingV1RadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (existingV1RadioButton.isSelected()) {
					labelV1ID.setEnabled(true);
					fieldV1ID.setEnabled(true);
					newV1RadioButton.setSelected(false);
					labelV1CoordX.setEnabled(false);
					fieldV1CoordX.setEnabled(false);
					labelV1CoordY.setEnabled(false);
					fieldV1CoordY.setEnabled(false);
					labelV1CoordZ.setEnabled(false);
					fieldV1CoordZ.setEnabled(false);
					createNewVertexBaseCheckBox.setEnabled(false);
					createNewVertexBaseCheckBox.setSelected(false);
					getV1RadioButton.setSelected(false);
					getBasePointButton.setEnabled(false);
				}
			}
		});
		existingV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex1.add(existingV1RadioButton);
		existingV1RadioButton.setBounds(5, 15, 130, 20);
		
		// label vertex 1 ID
		labelV1ID.setText("Vertex ID");
		labelV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(labelV1ID);
		labelV1ID.setBounds(10, 38, 65, 25);

		// field vertex 1 ID
		fieldV1ID.setText("0");
		fieldV1ID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(fieldV1ID);
		fieldV1ID.setBounds(80, 38, 50, 25);

		// create new vertex 1 radio button
		newV1RadioButton.setText("Use non-existing point");
		newV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		newV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		newV1RadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (newV1RadioButton.isSelected()) {
					existingV1RadioButton.setSelected(false);
					labelV1ID.setEnabled(false);
					fieldV1ID.setEnabled(false);
					labelV1CoordX.setEnabled(true);
					fieldV1CoordX.setEnabled(true);
					labelV1CoordY.setEnabled(true);
					fieldV1CoordY.setEnabled(true);
					labelV1CoordZ.setEnabled(true);
					fieldV1CoordZ.setEnabled(true);
					createNewVertexBaseCheckBox.setEnabled(true);
					getV1RadioButton.setSelected(false);
					getBasePointButton.setEnabled(false);
				}
			}
		});
		newV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex1.add(newV1RadioButton);
		newV1RadioButton.setBounds(5, 65, 130, 20);
		
		// label vertex 1 coordinate X
		labelV1CoordX.setText("Coordinate X");
		labelV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(labelV1CoordX);
		labelV1CoordX.setBounds(10, 85, 65, 25);

		// field vertex 1 coordinate X
		fieldV1CoordX.setText("0.0");
		fieldV1CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(fieldV1CoordX);
		fieldV1CoordX.setBounds(80, 85, 50, 25);

		// label vertex 1 coordinate Y
		labelV1CoordY.setText("Coordinate Y");
		labelV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(labelV1CoordY);
		labelV1CoordY.setBounds(10, 110, 65, 25);

		// field vertex 1 coordinate Y
		fieldV1CoordY.setText("0.0");
		fieldV1CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(fieldV1CoordY);
		fieldV1CoordY.setBounds(80, 110, 50, 25);

		// label vertex 1 coordinate Z
		labelV1CoordZ.setText("Coordinate Z");
		labelV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(labelV1CoordZ);
		labelV1CoordZ.setBounds(10, 135, 65, 25);

		// field vertex 1 coordinate Z
		fieldV1CoordZ.setText("0.0");
		fieldV1CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(fieldV1CoordZ);
		fieldV1CoordZ.setBounds(80, 135, 50, 25);
		
		// create new vertex on base point's position?
		createNewVertexBaseCheckBox.setText("Create new vertex");
		createNewVertexBaseCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(createNewVertexBaseCheckBox);
		createNewVertexBaseCheckBox.setBounds(10, 160, 120, 25);
		
		// get vertex 1 radio button
		getV1RadioButton.setText("Get point from view");
		getV1RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getV1RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		getV1RadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (getV1RadioButton.isSelected()) {
					existingV1RadioButton.setSelected(false);
					labelV1ID.setEnabled(false);
					fieldV1ID.setEnabled(false);
					newV1RadioButton.setSelected(false);
					labelV1CoordX.setEnabled(false);
					fieldV1CoordX.setEnabled(false);
					labelV1CoordY.setEnabled(false);
					fieldV1CoordY.setEnabled(false);
					labelV1CoordZ.setEnabled(false);
					fieldV1CoordZ.setEnabled(false);
					createNewVertexBaseCheckBox.setEnabled(false);
					createNewVertexBaseCheckBox.setSelected(false);
					getBasePointButton.setEnabled(true);
				}
			}
		});
		getV1RadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex1.add(getV1RadioButton);
		getV1RadioButton.setBounds(5, 185, 130, 20);

		// get base point button
		getBasePointButton.setText("Get Base Point");
		getBasePointButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(getBasePointButton);
		getBasePointButton.setBounds(10, 210, 123, 25);
		getBasePointButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) { v1Coords = da.getWorldPoint();	}
		});
	
// ***************************************************************************************************************************************** //
		
		// panel vertex 2
		panelVertex2.setLayout(null);
		panelVertex2.setBorder(BorderFactory.createTitledBorder(null, "Final Point", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertex2.setBounds(147, 150, 143, 243);
		getContentPane().add(panelVertex2);

		// use existing vertex 2 radio button
		existingV2RadioButton.setText("Use existing vertex");
		existingV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		existingV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		existingV2RadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (existingV2RadioButton.isSelected()) {
					labelV2ID.setEnabled(true);
					fieldV2ID.setEnabled(true);
					newV2RadioButton.setSelected(false);
					labelV2CoordX.setEnabled(false);
					fieldV2CoordX.setEnabled(false);
					labelV2CoordY.setEnabled(false);
					fieldV2CoordY.setEnabled(false);
					labelV2CoordZ.setEnabled(false);
					fieldV2CoordZ.setEnabled(false);
					createNewVertexFinalCheckBox.setEnabled(false);
					createNewVertexFinalCheckBox.setSelected(false);
					getV2RadioButton.setSelected(false);
					getFinalPointButton.setEnabled(false);
				}
			}
		});
		existingV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex2.add(existingV2RadioButton);
		existingV2RadioButton.setBounds(5, 15, 130, 20);
		
		// label vertex 2 ID
		labelV2ID.setText("Vertex ID");
		labelV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(labelV2ID);
		labelV2ID.setBounds(10, 38, 65, 25);

		// field vertex 2 ID
		fieldV2ID.setText("0");
		fieldV2ID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(fieldV2ID);
		fieldV2ID.setBounds(80, 38, 50, 25);

		// create new vertex 2 radio button
		newV2RadioButton.setText("Use non-existing point");
		newV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		newV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		newV2RadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (newV2RadioButton.isSelected()) {
					existingV2RadioButton.setSelected(false);
					labelV2ID.setEnabled(false);
					fieldV2ID.setEnabled(false);
					labelV2CoordX.setEnabled(true);
					fieldV2CoordX.setEnabled(true);
					labelV2CoordY.setEnabled(true);
					fieldV2CoordY.setEnabled(true);
					labelV2CoordZ.setEnabled(true);
					fieldV2CoordZ.setEnabled(true);
					createNewVertexFinalCheckBox.setEnabled(true);
					getV2RadioButton.setSelected(false);
					getFinalPointButton.setEnabled(false);
				}
			}
		});
		newV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex2.add(newV2RadioButton);
		newV2RadioButton.setBounds(5, 65, 130, 20);
		
		// label vertex 2 coordinate X
		labelV2CoordX.setText("Coordinate X");
		labelV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(labelV2CoordX);
		labelV2CoordX.setBounds(10, 85, 65, 25);

		// field vertex 2 coordinate X
		fieldV2CoordX.setText("0.0");
		fieldV2CoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(fieldV2CoordX);
		fieldV2CoordX.setBounds(80, 85, 50, 25);

		// label vertex 2 coordinate Y
		labelV2CoordY.setText("Coordinate Y");
		labelV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(labelV2CoordY);
		labelV2CoordY.setBounds(10, 110, 65, 25);

		// field vertex 2 coordinate Y
		fieldV2CoordY.setText("0.0");
		fieldV2CoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(fieldV2CoordY);
		fieldV2CoordY.setBounds(80, 110, 50, 25);

		// label vertex 2 coordinate Z
		labelV2CoordZ.setText("Coordinate Z");
		labelV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(labelV2CoordZ);
		labelV2CoordZ.setBounds(10, 135, 65, 25);

		// field vertex 2 coordinate Z
		fieldV2CoordZ.setText("0.0");
		fieldV2CoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(fieldV2CoordZ);
		fieldV2CoordZ.setBounds(80, 135, 50, 25);
		
		// create new vertex on final point's position?
		createNewVertexFinalCheckBox.setText("Create new vertex");
		createNewVertexFinalCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(createNewVertexFinalCheckBox);
		createNewVertexFinalCheckBox.setBounds(10, 160, 120, 25);
		
		// get vertex 2 radio button
		getV2RadioButton.setText("Get point from view");
		getV2RadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getV2RadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		getV2RadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (getV2RadioButton.isSelected()) {
					existingV2RadioButton.setSelected(false);
					labelV2ID.setEnabled(false);
					fieldV2ID.setEnabled(false);
					newV2RadioButton.setSelected(false);
					labelV2CoordX.setEnabled(false);
					fieldV2CoordX.setEnabled(false);
					labelV2CoordY.setEnabled(false);
					fieldV2CoordY.setEnabled(false);
					labelV2CoordZ.setEnabled(false);
					fieldV2CoordZ.setEnabled(false);
					createNewVertexFinalCheckBox.setEnabled(false);
					createNewVertexFinalCheckBox.setSelected(false);
					getFinalPointButton.setEnabled(true);
				}
			}
		});
		getV2RadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex2.add(getV2RadioButton);
		getV2RadioButton.setBounds(5, 185, 130, 20);

		// get final point button
		getFinalPointButton.setText("Get Final Point");
		getFinalPointButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(getFinalPointButton);
		getFinalPointButton.setBounds(10, 210, 123, 25);
		getFinalPointButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) { v2Coords = da.getWorldPoint();	}
		});

// ***************************************************************************************************************************************** //
		
		// ok button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(38, 400, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				if (existingV1RadioButton.isSelected()) {
					v1 = null;
					v1ID = fieldV1ID.getText().trim();
					v1 = dataStructure.getVertex(v1ID);
					v1Coords = v1.getCoords();
				}
				
				if (existingV2RadioButton.isSelected()) {
					v2 = null;
					v2ID = fieldV2ID.getText().trim();
					v2 = dataStructure.getVertex(v2ID);
					v2Coords = v2.getCoords();
				}
				
				if (newV1RadioButton.isSelected()) {
					double x1 = Double.parseDouble(fieldV1CoordX.getText());
					double y1 = Double.parseDouble(fieldV1CoordY.getText());
					double z1 = Double.parseDouble(fieldV1CoordZ.getText());
					
					v1Coords = new IPoint3d(x1, y1, z1);
					
					if (createNewVertexBaseCheckBox.isSelected()) {
						if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
							EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
							opMVFS.addVertex(v1Coords);
						} else {
							if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
								if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
									dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
								}
							}

							EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
							opMV.addVertex(v1Coords);
							if (opMV.getMessage() != null) {
								JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
								dataStructure.removeVertexList(v1);
							}
						}
					}
				}
				
				if (newV2RadioButton.isSelected()) {
					double x2 = Double.parseDouble(fieldV2CoordX.getText());
					double y2 = Double.parseDouble(fieldV2CoordY.getText());
					double z2 = Double.parseDouble(fieldV2CoordZ.getText());
					
					v2Coords = new IPoint3d(x2, y2, z2);
					
					if (createNewVertexFinalCheckBox.isSelected()) {
						if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
							EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
							opMVFS.addVertex(v2Coords);
						} else {
							if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
								if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
									dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
								}
							}

							EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
							opMV.addVertex(v2Coords);
							if (opMV.getMessage() != null) {
								JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
								dataStructure.removeVertexList(v2);
							}
						}
					}
				}

				deltaX = v2Coords.getX() - v1Coords.getX();
				deltaY = v2Coords.getY() - v1Coords.getY();
				deltaZ = v2Coords.getZ() - v1Coords.getZ();
				
				moveFaces(facesList);
				moveEdges(edgesList);
				moveVertices(verticesList);
				
				da.repaint();
				controller.deSelectAll();
				clearAll();
				repaintAll();

			}
		});

		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(182, 400, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				close();
			}
		});
				
// ***************************************************************************************************************************************** //
		
		// initial selection on "existing vertices"
		newV1RadioButton.setSelected(false);
		labelV1CoordX.setEnabled(false);
		fieldV1CoordX.setEnabled(false);
		labelV1CoordY.setEnabled(false);
		fieldV1CoordY.setEnabled(false);
		labelV1CoordZ.setEnabled(false);
		fieldV1CoordZ.setEnabled(false);
		createNewVertexBaseCheckBox.setEnabled(false);
		createNewVertexBaseCheckBox.setSelected(false);
		existingV1RadioButton.setSelected(true);
		labelV1ID.setEnabled(true);
		fieldV1ID.setEnabled(true);
		getV1RadioButton.setSelected(false);
		getBasePointButton.setEnabled(false);

		newV2RadioButton.setSelected(false);
		labelV2CoordX.setEnabled(false);
		fieldV2CoordX.setEnabled(false);
		labelV2CoordY.setEnabled(false);
		fieldV2CoordY.setEnabled(false);
		labelV2CoordZ.setEnabled(false);
		fieldV2CoordZ.setEnabled(false);
		createNewVertexFinalCheckBox.setEnabled(false);
		createNewVertexFinalCheckBox.setSelected(false);
		existingV2RadioButton.setSelected(true);
		labelV2ID.setEnabled(true);
		fieldV2ID.setEnabled(true);
		getV2RadioButton.setSelected(false);
		getFinalPointButton.setEnabled(false);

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
	 * This method moves the vertices.
	 * @param vList the list of vertices to move
	 */
	private void moveVertices(ArrayList<Vertex> vList) {

		if ((v1Coords != v2Coords) & (v1Coords != null) & (v2Coords != null)) {
			for (int i = 0; i < vList.size(); i++) {
				String id = vList.get(i).getId();
				IPoint3d v = vList.get(i).getCoords();
				
				double x = v.getX() + deltaX;
				double y = v.getY() + deltaY;
				double z = v.getZ() + deltaZ;
				
				IPoint3d p = new IPoint3d(x, y, z);
				
				EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
				opKV.removeVertex(dataStructure.getPlanarSubdivision(), id);
				
				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
				opMV.addVertex(p);
				dataStructure.getVertex(p).setId(id);
			}
		}
	}
	
	/**
	 * This method moves the edges.
	 * @param eList the list of edges to move
	 */
	private void moveEdges(ArrayList<Edge> eList) {

		if ((v1Coords != v2Coords) & (v1Coords != null) & (v2Coords != null)) {
			for (int i = 0; i < eList.size(); i++) {
				String id = eList.get(i).getId();
				
				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
				EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);

				IPoint3d vS = eList.get(i).getVStart().getCoords();
				String idvS = dataStructure.getVertex(vS).getId();
				double xS = vS.getX() + deltaX;
				double yS = vS.getY() + deltaY;
				double zS = vS.getZ() + deltaZ;
				IPoint3d pS = new IPoint3d(xS, yS, zS);
				opMV.addVertex(pS);
				this.verticesList.remove((Vertex) eList.get(i).getVStart());
				Vertex v1 = dataStructure.getVertex(pS);
				
				IPoint3d vE = eList.get(i).getVEnd().getCoords();
				String idvE = dataStructure.getVertex(vE).getId();
				double xE = vE.getX() + deltaX;
				double yE = vE.getY() + deltaY;
				double zE = vE.getZ() + deltaZ;
				IPoint3d pE = new IPoint3d(xE, yE, zE);
				opMV.addVertex(pE);
				this.verticesList.remove((Vertex) eList.get(i).getVEnd());
				Vertex v2 = dataStructure.getVertex(pE);
				
				Edge edge = null;
				Curve curve = eList.get(i).getShapeCurve();
				
				if (curve == null) {
					opKE.removeEdge(dataStructure.getPlanarSubdivision(), id);
					opME.addEdge(v1, v2);
					dataStructure.getEdgesList().getLast().setId(id);
					edge = dataStructure.getEdgesList().getLast();
				} else if (curve instanceof Circle) {
					IPoint3d center = ((Circle) eList.get(i).getShapeCurve()).getCenter();
					String idCenter = dataStructure.getVertex(center).getId();
					double xC = center.getX() + deltaX;
					double yC = center.getY() + deltaY;
					double zC = center.getZ() + deltaZ;
					IPoint3d pC = new IPoint3d(xC, yC, zC);
					opKV.removeVertex(dataStructure.getPlanarSubdivision(), idCenter);
					opMV.addVertex(pC);
					this.verticesList.remove((Vertex) dataStructure.getVertex(((Circle) eList.get(i).getShapeCurve()).getCenter()));
					dataStructure.getVertex(pC).setId(idCenter);
					Vertex vC = dataStructure.getVertex(pC);
					vC.setCtrlVertex(true);
					Circle circle = new Circle(vC.getCoords(), v1.getCoords());
					opKE.removeEdge(dataStructure.getPlanarSubdivision(), id);
					opME.addEdge(v1, v2, circle);
					dataStructure.getEdgesList().getLast().setId(id);
					edge = dataStructure.getEdgesList().getLast();
				} else if (curve instanceof Arc) {
					IPoint3d center = ((Arc) eList.get(i).getShapeCurve()).getCenter();
					String idCenter = dataStructure.getVertex(center).getId();
					double xC = center.getX() + deltaX;
					double yC = center.getY() + deltaY;
					double zC = center.getZ() + deltaZ;
					IPoint3d pC = new IPoint3d(xC, yC, zC);
					opKV.removeVertex(dataStructure.getPlanarSubdivision(), idCenter);
					opMV.addVertex(pC);
					this.verticesList.remove((Vertex) dataStructure.getVertex(((Arc) eList.get(i).getShapeCurve()).getCenter()));
					dataStructure.getVertex(pC).setId(idCenter);
					Vertex vC = dataStructure.getVertex(pC);
					vC.setCtrlVertex(true);
					Vertex v3 = new Vertex("", new IPoint3d(v1.getCoords().getX() + 10, v1.getCoords().getY(), v1.getCoords().getZ()));
					Arc arc = new Arc(vC.getCoords(), v1.getCoords(), v2.getCoords(), v3.getCoords());
					arc.setNParts(((Arc) eList.get(i).getShapeCurve()).getNParts());
					opKE.removeEdge(dataStructure.getPlanarSubdivision(), id);
					opME.addEdge(v1, v2, arc);
					dataStructure.getEdgesList().getLast().setId(id);
					edge = dataStructure.getEdgesList().getLast();
				} else if (curve instanceof QuadraticCurve) {
					IPoint3d control = ((QuadraticCurve) eList.get(i).getShapeCurve()).getControlPoint();
					String idControl = dataStructure.getVertex(control).getId();
					double xC = control.getX() + deltaX;
					double yC = control.getY() + deltaY;
					double zC = control.getZ() + deltaZ;
					IPoint3d pC = new IPoint3d(xC, yC, zC);
					opKV.removeVertex(dataStructure.getPlanarSubdivision(), idControl);
					opMV.addVertex(pC);
					this.verticesList.remove((Vertex) dataStructure.getVertex(((QuadraticCurve) eList.get(i).getShapeCurve()).getControlPoint()));
					dataStructure.getVertex(pC).setId(idControl);
					Vertex vC = dataStructure.getVertex(pC);
					vC.setCtrlVertex(true);
					QuadraticCurve quad = new QuadraticCurve(v1.getCoords(), vC.getCoords(), v2.getCoords());
					opKE.removeEdge(dataStructure.getPlanarSubdivision(), id);
					opME.addEdge(v1, v2, quad);
					dataStructure.getEdgesList().getLast().setId(id);
					edge = dataStructure.getEdgesList().getLast();
				} else if (curve instanceof CubicCurve) {
					IPoint3d control = ((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint1();
					String idControl = dataStructure.getVertex(control).getId();
					double xC = control.getX() + deltaX;
					double yC = control.getY() + deltaY;
					double zC = control.getZ() + deltaZ;
					IPoint3d pC = new IPoint3d(xC, yC, zC);
					opKV.removeVertex(dataStructure.getPlanarSubdivision(), idControl);
					opMV.addVertex(pC);
					this.verticesList.remove((Vertex) dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint1()));
					dataStructure.getVertex(pC).setId(idControl);
					Vertex vC = dataStructure.getVertex(pC);
					vC.setCtrlVertex(true);
					IPoint3d control2 = ((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint2();
					String idControl2 = dataStructure.getVertex(control2).getId();
					double xC2 = control2.getX() + deltaX;
					double yC2 = control2.getY() + deltaY;
					double zC2 = control2.getZ() + deltaZ;
					IPoint3d pC2 = new IPoint3d(xC2, yC2, zC2);
					opKV.removeVertex(dataStructure.getPlanarSubdivision(), idControl2);
					opMV.addVertex(pC2);
					this.verticesList.remove((Vertex) dataStructure.getVertex(((CubicCurve) eList.get(i).getShapeCurve()).getControlPoint2()));
					dataStructure.getVertex(pC).setId(idControl2);
					Vertex vC2 = dataStructure.getVertex(pC2);
					vC2.setCtrlVertex(true);
					CubicCurve cubic = new CubicCurve(v1.getCoords(), vC.getCoords(), vC2.getCoords(), v2.getCoords());
					opKE.removeEdge(dataStructure.getPlanarSubdivision(), id);
					opME.addEdge(v1, v2, cubic);
					dataStructure.getEdgesList().getLast().setId(id);
					edge = dataStructure.getEdgesList().getLast();
				}
				if (dataStructure.getEdges(dataStructure.getVertex(idvS)).isEmpty()) {
					opKV.removeVertex(dataStructure.getPlanarSubdivision(), idvS);
					dataStructure.getVertex(pS).setId(idvS);
				}
				if (dataStructure.getEdges(dataStructure.getVertex(idvE)).isEmpty()) {
					opKV.removeVertex(dataStructure.getPlanarSubdivision(), idvE);
					dataStructure.getVertex(pE).setId(idvE);
				}
				eListNewObject.add(edge);
			}
		}
	}
	
	/**
	 * This method moves the faces.
	 * @param fList the list of faces to move
	 */
	private void moveFaces(ArrayList<Face> fList) {

		if ((v1Coords != v2Coords) & (v1Coords != null) & (v2Coords != null)) {
			for (int i = 0; i < fList.size(); i++) {
				String id = fList.get(i).getId();
				EulerOperatorKF opKF = new EulerOperatorKF(dataStructure);
				
				LinkedList<Edge> eList = dataStructure.getEdgesFromLoop(fList.get(i).getLoopList().get(0));
				ArrayList<Edge> eList2 = new ArrayList<Edge>();
				for (int k = 0; k < eList.size(); k++) {
					eList2.add(eList.get(k));
				}
				this.moveEdges(eList2);
				this.edgesList.removeAll((ArrayList<Edge>) eList2);
				
				EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
				if (eListNewObject.get(0).getShapeCurve() instanceof Circle) {
					ArrayList<Edge> circleEdgesList = new ArrayList<Edge>();
					Circle auxCurve = (Circle) eListNewObject.get(0).getShapeCurve();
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
					
					LinkedList<HalfEdge> heList = dataStructure.getHalfEdgesToFace(circleEdgesList);
					opKF.removeFace(dataStructure.getPlanarSubdivision(), id);
					opMF.addFace(heList);
					dataStructure.getFacesList().getLast().setIndex(id);
					face = dataStructure.getFacesList().getLast();
					
					//dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setEdge(eListNewObject.get(0));
					//dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setVertex(eListNewObject.get(0).getVStart());
					//dataStructure.getFacesList().getLast().getLoopList().get(0).setHalfEdgeList(heList);
				} else {
					LinkedList<HalfEdge> heList = dataStructure.getHalfEdgesToFace(eListNewObject);
					opKF.removeFace(dataStructure.getPlanarSubdivision(), id);
					opMF.addFace(heList);
					dataStructure.getFacesList().getLast().setIndex(id);
					face = dataStructure.getFacesList().getLast();
				}
				
				for (int j = 1; j < fList.get(i).getLoopList().size(); j++) {
					eListNewObject = new ArrayList<Edge>();
					LinkedList<Edge> eHoleList = dataStructure.getEdgesFromLoop(fList.get(i).getLoopList().get(j));
					ArrayList<Edge> eHoleList2 = new ArrayList<Edge>();
					for (int k = 0; k < eHoleList.size(); k++) {
						eHoleList2.add(eHoleList.get(k));
					}

					this.moveEdges(eHoleList2);
					this.edgesList.removeAll((ArrayList<Edge>) eHoleList2);
					
					LinkedList<HalfEdge> heList = dataStructure.getHalfEdgesToFace(eListNewObject);
					Loop loop = new Loop();
					loop.setHalfEdgeList(heList);
					face.getLoopList().add(j, loop);
				}
			}
		}
	}

	/**
	 * Clears and repaints all fields.
	 */
	private void repaintAll() {
		fieldV1CoordX.setText("0.0");
		fieldV1CoordY.setText("0.0");
		fieldV1CoordZ.setText("0.0");
		fieldV1ID.setText("0");
		fieldV2CoordX.setText("0.0");
		fieldV2CoordY.setText("0.0");
		fieldV2CoordZ.setText("0.0");
		fieldV2ID.setText("0");

		fieldV1CoordX.repaint();
		fieldV1CoordY.repaint();
		fieldV1CoordZ.repaint();
		fieldV1ID.repaint();
		fieldV2CoordX.repaint();
		fieldV2CoordY.repaint();
		fieldV2CoordZ.repaint();
		fieldV2ID.repaint();
	}
	
	/**
	 * Clears the initial variables. 
	 */
	private void clearAll() {
		v1Coords = null;
		v2Coords = null;
		v1 = null;
		v2 = null;
		verticesList = new ArrayList<Vertex>();
		edgesList = new ArrayList<Edge>();
		facesList = new ArrayList<Face>();
		eListNewObject = new ArrayList<Edge>();
	}

} // end
