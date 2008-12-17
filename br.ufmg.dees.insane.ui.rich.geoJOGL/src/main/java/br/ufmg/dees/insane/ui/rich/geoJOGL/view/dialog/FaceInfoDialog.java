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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to list information about the faces. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 19 nov 2008
 */
public class FaceInfoDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// field
	private DecimalField fieldFaceID;

	// label
	private JLabel labelFaceID;

	// buttons
	private JButton getInfoButton;
	private JButton clearButton;
	private JButton closeButton;
	
	// panels
	private JPanel panel;
	private JPanel panelVertices;
	private JPanel panelEdges;
	
	//lists
	private JList vList;
	private JList eList;
	
	//scroll panes
	private JScrollPane verticesScrollPane;
	private JScrollPane edgesScrollPane;
	
//	private IPoint3d zero = new IPoint3d();
//	private Vertex vertex = new Vertex(null, zero);
//	private Edge edge = new Edge(vertex, vertex);
	private Face face = new Face();
	private String[] verticesLabelList;
	private String[] edgesLabelList;
//	private String vertexID;
//	private String edgeID;
//	private LinkedList<String> verticesIDsList = new LinkedList<String>();
//	private LinkedList<String> edgesIDsList = new LinkedList<String>();
	private LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
	private LinkedList<Edge> edgesList = new LinkedList<Edge>();
	
	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public FaceInfoDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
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

		Dimension dim = new Dimension(337, 180);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Face Info");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// main panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "Face", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 118, 145);
		getContentPane().add(panel);

		// label
		labelFaceID = new JLabel();
		labelFaceID.setText("Face ID");
		labelFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelFaceID);
		labelFaceID.setBounds(12, 15, 55, 25);

		// field
		fieldFaceID = new DecimalField();
		fieldFaceID.setText("0");
		fieldFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldFaceID);
		fieldFaceID.setBounds(65, 15, 44, 25);
		
		// get info button
		getInfoButton = new JButton();
		getInfoButton.setText("Get Info");
		getInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(getInfoButton);
		getInfoButton.setBounds(10, 50, 98, 25);
		getInfoButton.addActionListener(new ActionListener() {
			
			public void actionPerformed(ActionEvent event) {
				face = null;
				int faceIDNum = (int) (Double.parseDouble(fieldFaceID.getText()));
				String faceID = (String) (faceIDNum + "");
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getFaceList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getFaceList().get(i).getId().trim()).equals(faceID.trim())) {
						face = dataStructure.getPlanarSubdivision().getFaceList().get(i);
					} 
				}
				
				if (face != null) {
					//JOptionPane.showMessageDialog(intFrame, "This face doesn't exist!", "Ooops...", 0);
					//verticesList = dataStructure.getVerticesFace(face);
					verticesList = dataStructure.getVerticesFace(dataStructure.getFace(face.getId()));
					edgesList = dataStructure.getEdgesFromLoop(face.getLoopList().get(0));
					updateLists();
					repaintAll();
				} else {
					verticesList.clear();
					edgesList.clear();
					updateLists();
					repaintAll();
				}
				
				clearButton.setEnabled(true);
				getInfoButton.setEnabled(false);
				fieldFaceID.setEnabled(false);
			}
		});
		
		// clear button
		clearButton = new JButton();
		clearButton.setText("Clear!");
		clearButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(clearButton);
		clearButton.setBounds(10, 80, 98, 25);
		clearButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				face = null;
				fieldFaceID.setEnabled(true);
				fieldFaceID.setText("0");
				fieldFaceID.repaint();
				verticesList.clear();
				edgesList.clear();
				updateLists();
				repaintAll();
				getInfoButton.setEnabled(true);
				clearButton.setEnabled(false);
			}
		});
		clearButton.setEnabled(false);

		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(closeButton);
		closeButton.setBounds(10, 110, 98, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				verticesList.clear();
				edgesList.clear();
				close();
			}
		});

		// vertices panel
		panelVertices = new JPanel();
		panelVertices.setLayout(new GridLayout());
		panelVertices.setBorder(BorderFactory.createTitledBorder(null, "Vertices", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertices.setBounds(123, 5, 100, 145);
		getContentPane().add(panelVertices);
		
		// edges panel
		panelEdges = new JPanel();
		panelEdges.setLayout(new GridLayout());
		panelEdges.setBorder(BorderFactory.createTitledBorder(null, "Edges", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelEdges.setBounds(223, 5, 100, 145);
		getContentPane().add(panelEdges);
		
		// lists
		updateLists();
		verticesScrollPane = new JScrollPane();
		panelVertices.add(verticesScrollPane);
		edgesScrollPane = new JScrollPane();
		panelEdges.add(edgesScrollPane);
		repaintAll();

		// panel.updateUI();

	} // end of initComponents

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/**
	 * This method updates the vertices and edges lists.
	 */
	public void updateLists() {
	// vertices list
	int sizeV = verticesList.size();
	if (sizeV != 0) {
		verticesLabelList = new String[sizeV];
		for (int i = 0; i < sizeV; i++) {
			verticesLabelList[i] = verticesList.get(i).getId();
		}	
	} else {
		verticesLabelList = new String[1];
		verticesLabelList[0] = "null";
	}

	vList = new JList(verticesLabelList);
	vList.setBackground(new Color(0, 0, 0));
	vList.setForeground(new Color(0, 255, 0));
	vList.setFont(new Font("Arial", Font.PLAIN, 11));

	// edges list
	int sizeE = edgesList.size();
	if (sizeE != 0) {
		edgesLabelList = new String[sizeE];
		for (int i = 0; i < sizeE; i++) {
			edgesLabelList[i] = edgesList.get(i).getId();
		}	
	} else {
		edgesLabelList = new String[1];
		edgesLabelList[0] = "null";
	}

	eList = new JList(edgesLabelList);
	eList.setBackground(new Color(0, 0, 0));
	eList.setForeground(new Color(0, 255, 0));
	eList.setFont(new Font("Arial", Font.PLAIN, 11));

	}
	
	/**
	 * Repaints the lists, panels and scroll panes.
	 */
	public void repaintAll() {
		vList.repaint();
		verticesScrollPane.setViewportView(vList);
		verticesScrollPane.repaint();
		panelVertices.repaint();
	
		eList.repaint();
		edgesScrollPane.setViewportView(eList);
		edgesScrollPane.repaint();
		panelEdges.repaint();

	}
	
	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) { }
	
} // end