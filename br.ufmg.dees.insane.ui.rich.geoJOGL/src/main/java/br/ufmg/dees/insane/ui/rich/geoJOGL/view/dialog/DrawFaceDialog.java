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
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

/**
 * A dialog to input a point. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 21 out 2008
 */
public class DrawFaceDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// field
	private DecimalField fieldForEdgeId;

	// label
	private JLabel labelEdgeId;

	// buttons
	private JButton finishFaceButton;
	private JButton closeButton;
	private JButton addEdgeButton;

	// panels
	private JPanel panel;
	private JPanel panelSelectedEdges;
	
	//list
	private JList selectedEdgesList;
	
	//scroll pane
	private JScrollPane selectedEdgesScrollPane;

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	private String[] selectedEdgesLabelList;
	private String edgeId;
	private Edge edge;
	private LinkedList<String> edgesIdsList = new LinkedList<String>();
	private ArrayList<Edge> edgesList = new ArrayList<Edge>();

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawFaceDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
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

		this.setSize(new Dimension(250, 180));
		this.setPreferredSize(new Dimension(250, 180));
		this.setMaximumSize(new Dimension(250, 180));
		this.setMinimumSize(new Dimension(250, 180));

		this.setResizable(false);
		this.setTitle("Draw Face");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// main panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "Edges IDs", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 132, 145);
		getContentPane().add(panel);

		// label
		labelEdgeId = new JLabel();
		labelEdgeId.setText("Edge ID");
		labelEdgeId.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelEdgeId);
		labelEdgeId.setBounds(10, 15, 65, 25);

		// field
		fieldForEdgeId = new DecimalField();
		fieldForEdgeId.setText("0");
		fieldForEdgeId.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForEdgeId);
		fieldForEdgeId.setBounds(75, 15, 50, 25);

		// add edge button
		addEdgeButton = new JButton();
		
		addEdgeButton.setText("+ Edge");
		addEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(addEdgeButton);
		addEdgeButton.setBounds(28, 50, 80, 25);
		addEdgeButton.addActionListener(new ActionListener() {
			
			public void actionPerformed(ActionEvent event) {
				
				//int eIdNum = (int) (Double.parseDouble(fieldForEdgeId.getText()));
				edgeId = fieldForEdgeId.getText().trim();
				edgesIdsList.add(edgeId);
						
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getEdgeList().get(i).getId().trim()).equals(edgeId.trim())) {
						edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
						edgesList.add(edge);
						fieldForEdgeId.setText("0");
						fieldForEdgeId.repaint();	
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
		
		
		// finish button
		finishFaceButton = new JButton();

		finishFaceButton.setText("Finish!");
		finishFaceButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(finishFaceButton);
		finishFaceButton.setBounds(28, 80, 80, 25);
		finishFaceButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				if (edgesList.size() > 2) {
					LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
					heList = getHalfEdgesToFace(edgesList);
										
					EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
					opMF.addFace(heList);
					if (opMF.getMessage() == null) {
						((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
						((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
						((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
						((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
						((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
						((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
						((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
						((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
					} else {
						JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
					}
				} else {
					JOptionPane.showMessageDialog(intFrame, "You must select at least 3 edges to compose a face!", "Ooops...", 1);
				}
				
				edgesList.clear();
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

		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(closeButton);
		closeButton.setBounds(28, 110, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				edgesList.clear();
				close();
			}
		});
		
		// selected edges panel
		panelSelectedEdges = new JPanel();
		panelSelectedEdges.setLayout(new GridLayout());
		panelSelectedEdges.setBorder(BorderFactory.createTitledBorder(null, "Selected Edges", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelSelectedEdges.setBounds(137, 5, 100, 145);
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
		

		// panel.updateUI();

	} // end of initComponents

	
	/**
	 * Returns the half edges that will be form the face.
	 * @param edgeList a list of face's edges.
	 * @return heList
	 */
	public LinkedList<HalfEdge> getHalfEdgesToFace(ArrayList<Edge> edgeList) {
		
		// ----------------------------------------------------------------------
		// Step 1: put in order the edgeList.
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

		 //System.out.println("--------------------------------------------------");
		 //System.out.print("Face created. ");
		if (deter >= 0) {
			 //System.out.println("Deter >= 0 ");
			heList = heListTemp;
		} else {
			 //System.out.println("Deter < 0 ");
			Iterator<HalfEdge> itr = heListTemp.descendingIterator();
			while (itr.hasNext()) {
				heList.add(itr.next());
			}
		}

//	 System.out.print("Half-Edges: ");
//	 for (int i = 0; i < heList.size(); i++) {
//		 System.out.print(" | " + heList.get(i).getId() + "(" 
//				 + heList.get(i).getVertex().getId() + ")");
//	 }
//	 System.out.println();

		return heList;
	}

// ****************************************************************************

	
	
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

} // end
