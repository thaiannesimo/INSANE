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
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to input a point. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 21 out 2008
 */
public class DrawFaceDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;

	// label
	private JLabel labelEdgeID;
	private JLabel labelVertexID;
	
	// field
	private DecimalField fieldEdgeID;
	private DecimalField fieldVertexID;

	// radio buttons
	private JRadioButton faceByEdgesRadioButton;
	private JRadioButton faceByVerticesRadioButton;
	
	// buttons
	private JButton addEdgeButton;
	private JButton addVertexButton;
	private JButton clearEdgeButton;
	private JButton clearVertexButton;
	private JButton finishFaceEdgeButton;
	private JButton finishFaceVertexButton;
	private JButton closeButton;
	
	// panels
	private JPanel panelMethodDecision;
	private JPanel panelByEdges;
	private JPanel panelByVertices;
	private JPanel panelSelectedEdges;
	private JPanel panelSelectedVertices;
	
	// lists
	private JList selectedEdgesList;
	private JList selectedVerticesList;
	
	// scroll panes
	private JScrollPane selectedEdgesScrollPane;
	private JScrollPane selectedVerticesScrollPane;
	
	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	private String[] selectedEdgesLabelList;
	private String edgeID;
	private Edge edge;
	private LinkedList<String> edgesIDsList = new LinkedList<String>();
	private ArrayList<Edge> edgesList = new ArrayList<Edge>();
	
	private String[] selectedVerticesLabelList;
	private String vertexID;
	private Vertex vertex;
	private LinkedList<String> verticesIDsList = new LinkedList<String>();
	private LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
	
	private ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
	private ArrayList<Edge>	edgeSortedList = new ArrayList<Edge>();
	private boolean closedPolygon = false;
	private int cont = 0;
	
	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawFaceDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.dataStructure = ((GeoJOGLController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.state = (GeoJOGLViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		// ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp",
		// intFrame.getOwner().getLocale());
		initComponents();
	}

// *************************************************************************************************************************************

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(250, 400);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Draw Face");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel method decision
		panelMethodDecision = new JPanel();
		panelMethodDecision.setLayout(null);
		panelMethodDecision.setBorder(BorderFactory.createTitledBorder(null, "Method to create face", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelMethodDecision.setBounds(5, 5, 232, 38);
		getContentPane().add(panelMethodDecision);

// *************************************************************************************************************************************
		
		// panel by edges
		panelByEdges = new JPanel();
		panelByEdges.setLayout(null);
		panelByEdges.setBorder(BorderFactory.createTitledBorder(null, "Create by Edges", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelByEdges.setBounds(5, 45, 132, 145);
		getContentPane().add(panelByEdges);

		// label
		labelEdgeID = new JLabel();
		labelEdgeID.setText("Edge ID");
		labelEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByEdges.add(labelEdgeID);
		labelEdgeID.setBounds(10, 15, 65, 25);

		// field
		fieldEdgeID = new DecimalField();
		fieldEdgeID.setText("0");
		fieldEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByEdges.add(fieldEdgeID);
		fieldEdgeID.setBounds(75, 15, 50, 25);

		// add edge button
		addEdgeButton = new JButton();
		
		addEdgeButton.setText("+ Edge");
		addEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByEdges.add(addEdgeButton);
		addEdgeButton.setBounds(28, 50, 80, 25);
		addEdgeButton.addActionListener(new ActionListener() {
			
			public void actionPerformed(ActionEvent event) {

				edgeID = fieldEdgeID.getText().trim();
				edgesIDsList.add(edgeID);
						
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getEdgeList().get(i).getId().trim()).equals(edgeID.trim())) {
						edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
						edgesList.add(edge);
						fieldEdgeID.setText("0");
						fieldEdgeID.repaint();	
					} 
				}
				
				int size = edgesList.size();
				selectedEdgesLabelList = new String[size];
				for (int i = 0; i < size; i++) {
					selectedEdgesLabelList[i] = edgesList.get(i).getId();
				}
				selectedEdgesList = new JList(selectedEdgesLabelList);
				selectedEdgesList.setBackground(new Color(0, 0, 0));
				selectedEdgesList.setForeground(new Color(0, 255, 0));
				selectedEdgesList.setFont(new Font("Arial", Font.PLAIN, 11));
				//selectedEdgesList.repaint();
				selectedEdgesScrollPane.setViewportView(selectedEdgesList);
				selectedEdgesScrollPane.repaint();
				//panelSelectedEdges.repaint();
				
				clearEdgeButton.setEnabled(true);
				finishFaceEdgeButton.setEnabled(true);
			}
		});
		
		// clear button
		clearEdgeButton = new JButton();
		clearEdgeButton.setText("Clear");
		clearEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByEdges.add(clearEdgeButton);
		clearEdgeButton.setBounds(28, 80, 80, 25);
		clearEdgeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				clearEdgeButton.setEnabled(false);
				finishFaceEdgeButton.setEnabled(false);
				panelSelectedVertices.setEnabled(false);
				selectedVerticesList.setEnabled(false);
				selectedVerticesScrollPane.setEnabled(false);
			}
		});
		
		// finish button
		finishFaceEdgeButton = new JButton();

		finishFaceEdgeButton.setText("Finish!");
		finishFaceEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByEdges.add(finishFaceEdgeButton);
		finishFaceEdgeButton.setBounds(28, 110, 80, 25);
		finishFaceEdgeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				defineShape();
				clearAll();
				clearEdgeButton.setEnabled(false);
				panelSelectedVertices.setEnabled(false);
				selectedVerticesList.setEnabled(false);
				selectedVerticesScrollPane.setEnabled(false);
			}
		});
		finishFaceEdgeButton.setEnabled(false);

		// selected edges panel
		panelSelectedEdges = new JPanel();
		panelSelectedEdges.setLayout(new GridLayout());
		panelSelectedEdges.setBorder(BorderFactory.createTitledBorder(null, "Selected Edges", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelSelectedEdges.setBounds(137, 45, 100, 145);
		getContentPane().add(panelSelectedEdges);
		
		// selected edges list
		int size = edgesList.size();
		if (size != 0) {
			selectedEdgesLabelList = new String[size];
			for (int i = 0; i < size; i++) {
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
		
		panelSelectedEdges.add(selectedEdgesScrollPane);
		
// *************************************************************************************************************************************
		
		// panel by vertices
		panelByVertices = new JPanel();
		panelByVertices.setLayout(null);
		panelByVertices.setBorder(BorderFactory.createTitledBorder(null, "Create by Vertices", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelByVertices.setBounds(5, 190, 132, 145);
		getContentPane().add(panelByVertices);

		// label
		labelVertexID = new JLabel();
		labelVertexID.setText("Vertex ID");
		labelVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByVertices.add(labelVertexID);
		labelVertexID.setBounds(10, 15, 65, 25);

		// field
		fieldVertexID = new DecimalField();
		fieldVertexID.setText("0");
		fieldVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByVertices.add(fieldVertexID);
		fieldVertexID.setBounds(75, 15, 50, 25);

		// add vertex button
		addVertexButton = new JButton();
		
		addVertexButton.setText("+ Vertex");
		addVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByVertices.add(addVertexButton);
		addVertexButton.setBounds(28, 50, 80, 25);
		addVertexButton.addActionListener(new ActionListener() {
			
			public void actionPerformed(ActionEvent event) {
				
				vertexID = fieldVertexID.getText().trim();
				verticesIDsList.add(vertexID);
						
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vertexID.trim())) {
						vertex = dataStructure.getPlanarSubdivision().getVertexList().get(i);
						vertex = dataStructure.getVertex(vertexID.trim());
						verticesList.add(vertex);
						fieldVertexID.setText("0");
						fieldVertexID.repaint();	
					} 
				}
				
				int size = verticesList.size();
				selectedVerticesLabelList = new String[size];
				for (int i = 0; i < size; i++) {
					selectedVerticesLabelList[i] = verticesList.get(i).getId();
				}
				selectedVerticesList = new JList(selectedVerticesLabelList);
				selectedVerticesList.setBackground(new Color(0, 0, 0));
				selectedVerticesList.setForeground(new Color(0, 255, 0));
				selectedVerticesList.setFont(new Font("Arial", Font.PLAIN, 11));
				//selectedVerticesList.repaint();
				selectedVerticesScrollPane.setViewportView(selectedVerticesList);
				selectedVerticesScrollPane.repaint();
				//panelSelectedVertices.repaint();
				
				clearVertexButton.setEnabled(true);
				finishFaceVertexButton.setEnabled(true);
			}
		});
		
		// clear button
		clearVertexButton = new JButton();
		clearVertexButton.setText("Clear");
		clearVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByVertices.add(clearVertexButton);
		clearVertexButton.setBounds(28, 80, 80, 25);
		clearVertexButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				clearVertexButton.setEnabled(false);
				finishFaceVertexButton.setEnabled(false);
				panelSelectedEdges.setEnabled(false);
				selectedEdgesList.setEnabled(false);
				selectedEdgesScrollPane.setEnabled(false);
			}
		});
		
		// finish button
		finishFaceVertexButton = new JButton();

		finishFaceVertexButton.setText("Finish!");
		finishFaceVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelByVertices.add(finishFaceVertexButton);
		finishFaceVertexButton.setBounds(28, 110, 80, 25);
		finishFaceVertexButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				createByVertices();
				clearAll();
				clearVertexButton.setEnabled(false);
				panelSelectedEdges.setEnabled(false);
				selectedEdgesList.setEnabled(false);
				selectedEdgesScrollPane.setEnabled(false);
			}
		});
		finishFaceVertexButton.setEnabled(false);

		// selected vertices panel
		panelSelectedVertices = new JPanel();
		panelSelectedVertices.setLayout(new GridLayout());
		panelSelectedVertices.setBorder(BorderFactory.createTitledBorder(null, "Selected Vertices", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelSelectedVertices.setBounds(137, 190, 100, 145);
		getContentPane().add(panelSelectedVertices);
		
		// selected vertices list
		int size2 = verticesList.size();
		if (size2 != 0) {
			selectedVerticesLabelList = new String[size2];
			for (int i = 0; i < size2; i++) {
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
		
		panelSelectedVertices.add(selectedVerticesScrollPane);
		
// *************************************************************************************************************************************
		
		// face by edges radio button
		faceByEdgesRadioButton = new JRadioButton();
		faceByEdgesRadioButton.setText("By edges");
		faceByEdgesRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		faceByEdgesRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		faceByEdgesRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (faceByEdgesRadioButton.isSelected()) {
					faceByVerticesRadioButton.setSelected(false);
					panelByVertices.setEnabled(false);
					labelVertexID.setEnabled(false);
					fieldVertexID.setEnabled(false);
					addVertexButton.setEnabled(false);
					clearVertexButton.setEnabled(false);
					finishFaceVertexButton.setEnabled(false);
					panelSelectedVertices.setEnabled(false);
					selectedVerticesList.setEnabled(false);
					selectedVerticesScrollPane.setEnabled(false);
					
					panelByEdges.setEnabled(true);
					labelEdgeID.setEnabled(true);
					fieldEdgeID.setEnabled(true);
					addEdgeButton.setEnabled(true);
					clearEdgeButton.setEnabled(false);
					finishFaceEdgeButton.setEnabled(false);
					panelSelectedEdges.setEnabled(true);
					selectedEdgesList.setEnabled(true);
					selectedEdgesScrollPane.setEnabled(true);
				} 
			}
		});
		faceByEdgesRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelMethodDecision.add(faceByEdgesRadioButton);
		faceByEdgesRadioButton.setBounds(15, 15, 100, 20);
		
		// face by vertices radio button
		faceByVerticesRadioButton = new JRadioButton();
		faceByVerticesRadioButton.setText("By vertices");
		faceByVerticesRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		faceByVerticesRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		faceByVerticesRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (faceByVerticesRadioButton.isSelected()) {
					faceByEdgesRadioButton.setSelected(false);
					panelByEdges.setEnabled(false);
					labelEdgeID.setEnabled(false);
					fieldEdgeID.setEnabled(false);
					addEdgeButton.setEnabled(false);
					clearEdgeButton.setEnabled(false);
					finishFaceEdgeButton.setEnabled(false);
					panelSelectedEdges.setEnabled(false);
					selectedEdgesList.setEnabled(false);
					selectedEdgesScrollPane.setEnabled(false);
					
					panelByVertices.setEnabled(true);
					labelVertexID.setEnabled(true);
					fieldVertexID.setEnabled(true);
					addVertexButton.setEnabled(true);
					clearVertexButton.setEnabled(false);
					finishFaceVertexButton.setEnabled(false);
					panelSelectedVertices.setEnabled(true);
					selectedVerticesList.setEnabled(true);
					selectedVerticesScrollPane.setEnabled(true);
					
					JOptionPane.showMessageDialog(intFrame, "The vertices must be selected in the correct order! (cw or ccw)\n\n"
							+ "(the new polygon created uses only straight lines)", "Attention!", 2);
				} 
			}
		});
		faceByVerticesRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelMethodDecision.add(faceByVerticesRadioButton);
		faceByVerticesRadioButton.setBounds(130, 15, 90, 20);
		
		// initial selection on "by edges" method
		faceByVerticesRadioButton.setSelected(false);
		panelByVertices.setEnabled(false);
		labelVertexID.setEnabled(false);
		fieldVertexID.setEnabled(false);
		addVertexButton.setEnabled(false);
		clearVertexButton.setEnabled(false);
		finishFaceVertexButton.setEnabled(false);
		panelSelectedVertices.setEnabled(false);
		selectedVerticesList.setEnabled(false);
		selectedVerticesScrollPane.setEnabled(false);
		
		faceByEdgesRadioButton.setSelected(true);
		panelByEdges.setEnabled(true);
		labelEdgeID.setEnabled(true);
		fieldEdgeID.setEnabled(true);
		addEdgeButton.setEnabled(true);
		clearEdgeButton.setEnabled(false);
		finishFaceEdgeButton.setEnabled(false);
		panelSelectedEdges.setEnabled(true);
		selectedEdgesList.setEnabled(true);
		selectedEdgesScrollPane.setEnabled(true);
		
// *************************************************************************************************************************************
		
		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(80, 340, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				close();
			}
		});
		
		// panel.updateUI();

	} // end of initComponents

// *************************************************************************************************************************************
	
	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

// *************************************************************************************************************************************
	
	/**
	 * Defines the shape of the face.
	 */
	private void defineShape() {
		
		boolean control = false;
		
		for (int i = 0; i < edgesList.size(); i++) {
			Curve shapeCurve = edgesList.get(i).getShapeCurve();
			if (edgesList.size() == 1) {
				if (shapeCurve instanceof Circle) {
					createCircle(edgesList.get(0));
				} else {
					JOptionPane.showMessageDialog(intFrame, "You must select a closed polygon to compose a face!", "Ooops...", 1);
				}
			} else {
				putEdgesInOrder(edgesList);
				control = true;
			}
		}
		
		if (control) {
			create(edgesList);
		}
		
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Creates the face using the list of vertices. 
	 */
	private void createByVertices() {
		if (verticesList.size() > 2) {
			edgesList.clear();
			Vertex v1 = null;
			Vertex v2 = null;

			for (int i = 0; i < (verticesList.size() - 1); i++) {
				v1 = verticesList.get(i);
				v2 = verticesList.get(i + 1);
				
				if ((v1 != v2) & (v1 != null) & (v2 != null)) {
					EulerOperatorME opME = new EulerOperatorME(dataStructure);
					opME.addEdge(v1, v2);
				
					Edge edge = dataStructure.getEdgesList().getLast();
					edgesList.add(edge);
					
//					for (int a = 0; a < dataStructure.getEdgesList().size(); a++) {
//						if (((dataStructure.getEdgesList().get(a).getVStart() == v1) & (dataStructure.getEdgesList().get(a).getVEnd() == v2))
//								|| ((dataStructure.getEdgesList().get(a).getVStart() == v2) & (dataStructure.getEdgesList().get(a).getVEnd() == v1))) {
//							Edge edge = dataStructure.getEdgesList().get(a);
//							edgesList.add(edge);
//						}
//					}
					
					if (opME.getMessage() == null) {
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
					} else {
						JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
					}
				}
			}
			
			v1 = verticesList.getFirst();
			v2 = verticesList.getLast();
			
			if ((v1 != v2) & (v1 != null) & (v2 != null)) {
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				opME.addEdge(v1, v2);
				
				Edge edge = dataStructure.getEdgesList().getLast();
				edgesList.add(edge);
				
//				for (int a = 0; a < dataStructure.getEdgesList().size(); a++) {
//					if (((dataStructure.getEdgesList().get(a).getVStart() == v1) & (dataStructure.getEdgesList().get(a).getVEnd() == v2))
//							|| ((dataStructure.getEdgesList().get(a).getVStart() == v2) & (dataStructure.getEdgesList().get(a).getVEnd() == v1))) {
//						Edge edge = dataStructure.getEdgesList().get(a);
//						edgesList.add(edge);
//					}
//				}
				
				if (opME.getMessage() == null) {
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				} else {
					JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
				}
			}
			
			create(edgesList);
			
		} else {
			JOptionPane.showMessageDialog(intFrame, "You must select at least 3 vertices to compose a face!", "Ooops...", 1);
		}
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Creates a circular face.
	 * @param edge the circular edge
	 */
	private void createCircle(Edge edge) {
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
	
// *************************************************************************************************************************************
	
	/**
	 * Creates a non-circular face.
	 * @param eList the list of edges
	 */
	private void create(ArrayList<Edge> eList) {
		if (closedPolygon) {
			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
			heList = dataStructure.getHalfEdgesToFace(eList);
			
			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
			opMF.addFace(heList);

//			dataStructure.getFacesList().getLast().getLoopList().get(0).setHalfEdgeList(heList);
			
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
		} else {
			JOptionPane.showMessageDialog(intFrame, "You must select a closed polygon to create a face!", "Ooops...", 1);
		}
	}
	
// *************************************************************************************************************************************
	
	/**
	 * This method updates the vertices and edges lists.
	 */
	private void updateLists() {
		// edges list
		int sizeE = edgesList.size();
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

		// vertices list
		int sizeV = verticesList.size();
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
	
	}	
	
// *************************************************************************************************************************************
	
	/**
	 * Repaints the lists, panels and scroll panes.
	 */
	private void repaintAll() {
		//selectedEdgesList.repaint();
		selectedEdgesScrollPane.setViewportView(selectedEdgesList);
		selectedEdgesScrollPane.repaint();
		//panelByEdges.repaint();
		
		//selectedVerticesList.repaint();
		selectedVerticesScrollPane.setViewportView(selectedVerticesList);
		selectedVerticesScrollPane.repaint();
		//panelByVertices.repaint();
	}
	
// *************************************************************************************************************************************
	
	/**
	 * Clears, updates and repaints the lists and fields.
	 */
	private void clearAll() {
		edge = null;
		fieldEdgeID.setText("0");
		fieldEdgeID.repaint();
		edgesList.clear();
				
		vertex = null;
		fieldVertexID.setText("0");
		fieldVertexID.repaint();
		verticesList.clear();
		
		closedPolygon = false;

		updateLists();
		repaintAll();
	}
	
// *************************************************************************************************************************************

	/** 
	 * It puts in order the selected edges (clockwise or counter-clockwise).
	 * @param edgeList the list of edges 
	 */
	private void putEdgesInOrder(ArrayList<Edge> edgeList) {
		// ----------------------------------------------------------------------
		// Puts in order the edgeList.

		Vertex vLast = edgeList.get(0).getVStart();
		vertexList.add(vLast);

		int maxLoop = edgeList.size();

		for (int i = 0; i < maxLoop; i++) {
			cont = i + 1;
			for (int j = 0; j < edgeList.size(); j++) {
				Edge ed = edgeList.get(j);

				if ((ed.getVStart().equals(vLast)) || (ed.getVEnd().equals(vLast))) {
					if (ed.getVStart().equals(vLast)) {
						vLast = ed.getVEnd();
					} else {
						vLast = ed.getVStart();
					}
					if (!edgeSortedList.contains(ed)) {
						edgeSortedList.add(ed);
					}
					if (!vertexList.contains(vLast)) {
						vertexList.add(vLast);
					}
				}
			}
			if (edgeSortedList.size() == edgeList.size()) {
				maxLoop = i + 1;
			}
		}

		// ----------------------------------------------------------------------
		this.closedPolygon = false;

		if (edgeSortedList.size() == 2) {
			// Verify if the edges form a closed polygon.
			Edge edFirst = edgeSortedList.get(0);
			Edge edLast = edgeSortedList.get(1);

			Vertex edFirstVi = edFirst.getVStart();
			Vertex edFirstVf = edFirst.getVEnd();
			Vertex edLastVi = edLast.getVStart();
			Vertex edLastVf = edLast.getVEnd();

			if (((edLastVi.equals(edFirstVf)) && (edLastVf.equals(edFirstVi))) || ((edLastVf.equals(edFirstVf)) && (edLastVi.equals(edFirstVi)))) {
					closedPolygon = true;
			} else {
				closedPolygon = false;
			}

			// make the list of vertex
			if (vertexList.size() < edgeList.size() + 1) {
				vertexList.add(vertexList.get(0));
			}
		}
		
		if (edgeSortedList.size() >= 3) {
			// Verify if the edges form a closed polygon.
			Edge edFirst = edgeSortedList.get(0);
			Edge edLast = edgeSortedList.get(edgeSortedList.size() - 1);
			Edge edLast2 = edgeSortedList.get(edgeSortedList.size() - 2);

			Vertex edFirstVi = edFirst.getVStart();
			Vertex edFirstVf = edFirst.getVEnd();
			Vertex edLastVi = edLast.getVStart();
			Vertex edLastVf = edLast.getVEnd();
			Vertex edLast2Vi = edLast2.getVStart();
			Vertex edLast2Vf = edLast2.getVEnd();

			if ((edLastVi.equals(edFirstVi)) || (edLastVf.equals(edFirstVi)) || (edLastVi.equals(edFirstVf)) || (edLastVf.equals(edFirstVf))) {
				if ((edLastVi.equals(edLast2Vi)) || (edLastVf.equals(edLast2Vi)) || (edLastVi.equals(edLast2Vf)) || (edLastVf.equals(edLast2Vf))) {
					closedPolygon = true;
				} else {
					closedPolygon = false;
				}
			} else {
				closedPolygon = false;
			}

			// make the list of vertex
			if (vertexList.size() < edgeList.size() + 1) {
				vertexList.add(vertexList.get(0));
			}
		}

	}
	
// *************************************************************************************************************************************
	
	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) { }

} // end
