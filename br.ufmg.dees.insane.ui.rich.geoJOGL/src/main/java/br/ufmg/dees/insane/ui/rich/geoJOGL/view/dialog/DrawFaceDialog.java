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
import java.util.Iterator;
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
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.util.geometry.Arc;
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

	// ****************************************************************************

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

		//-----------------------------------------------------------------------------------------------------------------------
		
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
				selectedEdgesList.repaint();
				selectedEdgesScrollPane.setViewportView(selectedEdgesList);
				selectedEdgesScrollPane.repaint();
				panelSelectedEdges.repaint();
				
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
				panelSelectedVertices.setEnabled(false);
				selectedVerticesList.setEnabled(false);
				selectedVerticesScrollPane.setEnabled(false);
			}
		});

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
		
		//-----------------------------------------------------------------------------------------------------------------------
		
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
				selectedVerticesList.repaint();
				selectedVerticesScrollPane.setViewportView(selectedVerticesList);
				selectedVerticesScrollPane.repaint();
				panelSelectedVertices.repaint();
				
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
				panelSelectedEdges.setEnabled(false);
				selectedEdgesList.setEnabled(false);
				selectedEdgesScrollPane.setEnabled(false);
			}
		});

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
		
		//-----------------------------------------------------------------------------------------------------------------------
		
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
					clearEdgeButton.setEnabled(true);
					finishFaceEdgeButton.setEnabled(true);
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
					clearVertexButton.setEnabled(true);
					finishFaceVertexButton.setEnabled(true);
					panelSelectedVertices.setEnabled(true);
					selectedVerticesList.setEnabled(true);
					selectedVerticesScrollPane.setEnabled(true);
					
					JOptionPane.showMessageDialog(intFrame, "You must select the vertices in the correct order!", "Attention!", 2);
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
		clearEdgeButton.setEnabled(true);
		finishFaceEdgeButton.setEnabled(true);
		panelSelectedEdges.setEnabled(true);
		selectedEdgesList.setEnabled(true);
		selectedEdgesScrollPane.setEnabled(true);
		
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
	
	/**
	 * The method disposes thcreateByEdges();is dialog.
	 */
	private void close() {
		this.dispose();
	}
	
	/**
	 * Returns the half edges that will form the face.
	 * @param edgeList a list of the face's edges.
	 * @return heList
	 */
	public LinkedList<HalfEdge> getHalfEdgesToFace(ArrayList<Edge> edgeList) {
		
		// ----------------------------------------------------------------------
		// Step 1: put the edgeList in order.
		ArrayList<Edge> edgeSortedList = new ArrayList<Edge>();
		ArrayList<Vertex> vertexList = new ArrayList<Vertex>();

		Vertex vLast = edgeList.get(0).getVStart();
		vertexList.add(vLast);

		int maxLoop = edgeList.size();

		for (int i = 0; i < maxLoop; i++) {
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

		if (vertexList.size() < edgeList.size() + 1) {
			vertexList.add(vertexList.get(0));
		}

		// ----------------------------------------------------------------------
		// Step 2: make the half-edge list.
		HalfEdge heL, heR;
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		LinkedList<HalfEdge> heListTemp = new LinkedList<HalfEdge>();
		Vertex vI, vF;
		Edge edge;
		Vertex v1, v2, v3;
		double deter;

		v1 = vertexList.get(0);
		v2 = vertexList.get(1);
		v3 = vertexList.get(2);

		deter = ComputationalGeometry.crossProductAtVectorPlane(v1, v2, v3);

		for (int i = 0; i < vertexList.size() - 1; i++) {
			vI = vertexList.get(i);
			vF = vertexList.get(i + 1);
			for (int j = 0; j < edgeSortedList.size(); j++) {
				edge = edgeSortedList.get(j);
				heL = edge.getLeftHalfEdge();
				heR = edge.getRightHalfEdge();

				if (edge.getVStart().equals(vI) && edge.getVEnd().equals(vF) || edge.getVStart().equals(vF) && edge.getVEnd().equals(vI)) {
					if (deter >= 0) {
						if (heL.getVertex().equals(vI)) {
							heListTemp.add(heL);
						} else {
							heListTemp.add(heR);
						}
					} else {
						if (heL.getVertex().equals(vI)) {
							heListTemp.add(heR);
						} else {
							heListTemp.add(heL);
						}
					}
				}
			} // end for j
		} // end for i

		if (deter >= 0) {
			heList = heListTemp;
		} else {
			Iterator<HalfEdge> itr = heListTemp.descendingIterator();
			while (itr.hasNext()) {
				heList.add(itr.next());
			}
		}

		return heList;
	}

	/**
	 * Defines the shape of the face.
	 */
	private void defineShape() {
//		ArrayList<Edge> lineList = new ArrayList<Edge>();
//		ArrayList<Edge> arcList = new ArrayList<Edge>();

		boolean control = false;
		
		for (int i = 0; i < edgesList.size(); i++) {
			Curve shapeCurve = edgesList.get(i).getShapeCurve();
			if (edgesList.size() == 1) {
				if (shapeCurve instanceof Circle) {
					createCircle(edgesList.get(0));
				} else {
					JOptionPane.showMessageDialog(intFrame, "You must select at least 3 edges (or 1 circular edge) to compose a face!", "Ooops...", 1);
				}
			} else {
				control = true;
//				if (shapeCurve == null) {
//					lineList.add(edgesList.get(i));
//				}
//				if (shapeCurve instanceof Arc) {
//					arcList.add(edgesList.get(i));
//				}
			}
		}
		
//		if ((arcList.size() != 0) & (lineList.size() == 0)) {
//			for (int i = 0; i < arcList.size(); i++) {
//				createArc(arcList.get(i));
//			}
//		}
//		if ((arcList.size() == 0) & (lineList.size() != 0)) {
//			createByEdges(lineList);
//		}
//		if ((arcList.size() != 0) & (lineList.size() != 0)) {
//			createComposed(lineList, arcList);
//		}ArrayList<Edge> lineList = new ArrayList<Edge>();
		
		if (control) {
			create(edgesList);
		}
		
	}
	
//	/**
//	 * Creates the face using the list of edges.
//	 * @param eList the list of edges 
//	 */
//	private void createByEdges(ArrayList<Edge> eList) {
//		if (eList.size() > 2) {
//			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
//			heList = getHalfEdgesToFace(eList);
//			
//			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
//			opMF.addFace(heList);
//			if (opMF.getMessage() == null) {
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
//				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
//			} else {
//				JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
//			}
//		} else {
//			JOptionPane.showMessageDialog(intFrame, "You must select at least 3 edges to compose a face!", "Ooops...", 1);
//		}
//	}
	
	/**
	 * Creates the face using the list of vertices. 
	 */
	private void createByVertices() {
		if (verticesList.size() > 2) {
			edgesList.clear();
			Vertex v1 = null;
			Vertex v2 = null;
			Edge aux = null;

			for (int i = 0; i < (verticesList.size() - 1); i++) {
				v1 = verticesList.get(i);
				v2 = verticesList.get(i + 1);
				
				if ((v1 != v2) & (v1 != null) & (v2 != null)) {
					aux = new Edge(v1, v2);
					edgesList.add(aux);
					
					EulerOperatorME opME = new EulerOperatorME(dataStructure);
					opME.addEdge(v1, v2);
					
					if (opME.getMessage() == null) {
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
						((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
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
				aux = new Edge(v1, v2);
				edgesList.add(aux);
				
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				opME.addEdge(v1, v2);
				
				if (opME.getMessage() == null) {
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				} else {
					JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
				}
			}
			
//			createByEdges(edgesList);
			create(edgesList);
			
		} else {
			JOptionPane.showMessageDialog(intFrame, "You must select at least 3 vertices to compose a face!", "Ooops...", 1);
		}
	}
	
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
			heList = getHalfEdgesToFace(circleEdgesList);
			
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
	
//	/**
//	 * Creates a face with an arc.
//	 * @param edge the edge of the arc
//	 */
//	private void createArc(Edge edge) {
//		ArrayList<Edge> arcEdgesList = new ArrayList<Edge>();
//		Arc auxCurve = (Arc) edge.getShapeCurve();
//		int np = auxCurve.getAuxiliarPoints().length;
//		for (int a = 0; a < (np - 1); a++) {
//			IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
//			IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
//			Vertex v1 = new Vertex("", coord1);
//			Vertex v2 = new Vertex("", coord2);
//			Edge aux = new Edge(v1, v2);
//			arcEdgesList.add(aux);
//		}
//		Vertex vC = new Vertex("", auxCurve.getCenter());
//		Vertex vS = new Vertex("", auxCurve.getStart());
//		Vertex vE = new Vertex("", auxCurve.getEnd());
//		Edge edge1 = new Edge(vS, vC);
//		Edge edge2 = new Edge(vE, vC);
//		arcEdgesList.add(edge1);
//		arcEdgesList.add(edge2);
//		
//		if (arcEdgesList.size() > 2) {
//			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
//			heList = getHalfEdgesToFace(arcEdgesList);
//			
//			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
//			opMF.addFace(heList);
//			
////			dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setEdge(edge);
////			dataStructure.getFacesList().getLast().getLoopList().get(0).getHalfEdgeList().get(0).setVertex(edge.getVStart());
////			dataStructure.getFacesList().getLast().getLoopList().get(0).setHalfEdgeList(heList);
//			
//			if (opMF.getMessage() == null) {
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
//				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
//			} else {
//				JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
//			}
//		}
//	}
	
//	/**
//	 * Creates a face using straight lines and arcs.
//	 * @param eList the list of line edges
//	 * @param aList the list of arc edges
//	 */
//	private void createComposed(ArrayList<Edge> eList, ArrayList<Edge> aList) {
//		if ((eList.size() + aList.size()) > 2) {
//			for (int i = 0; i < aList.size(); i++) {
//				Arc auxCurve = (Arc) aList.get(i).getShapeCurve();
//				int np = auxCurve.getAuxiliarPoints().length;
//				for (int a = 0; a < (np - 1); a++) {
//					IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
//					IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
//					Vertex v1 = new Vertex("", coord1);
//					Vertex v2 = new Vertex("", coord2);
//					Edge aux = new Edge(v1, v2);
//					eList.add(aux);
//				}
//			}
//			
//			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
//			heList = getHalfEdgesToFace(eList);
//			
//			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
//			opMF.addFace(heList);
//			if (opMF.getMessage() == null) {
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
//				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
//				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
//			} else {
//				JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
//			}
//		} else {
//			JOptionPane.showMessageDialog(intFrame, "You must select at least 3 edges to compose a face!", "Ooops...", 1);
//		}
//	}
	
	/**
	 * Creates a non-circular face.
	 * @param eList the list of edges
	 */
	private void create(ArrayList<Edge> eList) {
		if (eList.size() > 2) {
			ArrayList<Edge> lineList = new ArrayList<Edge>();
			ArrayList<Edge> arcList = new ArrayList<Edge>();
			
			for (int i = 0; i < eList.size(); i++) {
				Curve shapeCurve = eList.get(i).getShapeCurve();
				if (shapeCurve == null) {
					lineList.add(eList.get(i));
				}
				if (shapeCurve instanceof Arc) {
					arcList.add(eList.get(i));
				}
			}
			
			for (int i = 0; i < arcList.size(); i++) {
				Arc auxCurve = (Arc) arcList.get(i).getShapeCurve();
				int np = auxCurve.getAuxiliarPoints().length;
				for (int a = 0; a < (np - 1); a++) {
					IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
					IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
					Vertex v1 = new Vertex("", coord1);
					Vertex v2 = new Vertex("", coord2);
					Edge aux = new Edge(v1, v2);
					lineList.add(aux);
				}
//				Vertex vC = new Vertex("", auxCurve.getCenter());
//				Vertex vS = new Vertex("", auxCurve.getStart());
//				Vertex vE = new Vertex("", auxCurve.getEnd());
//				Edge edge1 = new Edge(vS, vC);
//				Edge edge2 = new Edge(vE, vC);
//				lineList.add(edge1);
//				lineList.add(edge2);
			}
			
			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
//			heList = getHalfEdgesToFace(lineList);
			heList = getHalfEdgesToFace(eList);
			
			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
			opMF.addFace(heList);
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
			JOptionPane.showMessageDialog(intFrame, "You must select at least 3 edges to compose a face!", "Ooops...", 1);
		}
	}
	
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
	
	/**
	 * Repaints the lists, panels and scroll panes.
	 */
	private void repaintAll() {
		selectedEdgesList.repaint();
		selectedEdgesScrollPane.setViewportView(selectedEdgesList);
		selectedEdgesScrollPane.repaint();
		//panelByEdges.repaint();
		
		selectedVerticesList.repaint();
		selectedVerticesScrollPane.setViewportView(selectedVerticesList);
		selectedVerticesScrollPane.repaint();
		//panelByVertices.repaint();
	}
	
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

		updateLists();
		repaintAll();
	}
	
	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) { }

} // end
