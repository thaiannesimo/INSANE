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
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

/**
 * A dialog to list the number of vertices, edges and faces in the planar subdivision. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 05 nov 2008
 */
public class RemoveObjectsDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelVertexID;
	private JLabel labelEdgeID;
	private JLabel labelFaceID;

	// fields
	private DecimalField fieldVertexID;
	private DecimalField fieldEdgeID;
	private DecimalField fieldFaceID;
	
	// buttons
	private JButton removeVertexButton;
	private JButton removeEdgeButton;
	private JButton removeFaceButton;
	private JButton removeAllButton;
	private JButton closeButton;

	// panels
	private JPanel panelVertex;
	private JPanel panelEdge;
	private JPanel panelFace;
	
	private Vertex vertex;
	private Edge edge;
	private Face face;

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public RemoveObjectsDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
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

		Dimension dim = new Dimension(399, 165);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Remove Objects");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// vertex panel
		panelVertex = new JPanel();
		panelVertex.setLayout(null);
		panelVertex.setBorder(BorderFactory.createTitledBorder(null, "Vertex", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertex.setBounds(5, 5, 123, 80);
		getContentPane().add(panelVertex);

		// vertex ID label
		labelVertexID = new JLabel();
		labelVertexID.setText("Vertex ID");
		labelVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(labelVertexID);
		labelVertexID.setBounds(10, 15, 120, 25);

		// vertex ID field
		fieldVertexID = new DecimalField();
		fieldVertexID.setText("0");
		fieldVertexID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(fieldVertexID);
		fieldVertexID.setBounds(60, 15, 50, 25);

		// remove vertex button
		removeVertexButton = new JButton();
		removeVertexButton.setText("Rem Vertex");
		removeVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(removeVertexButton);
		removeVertexButton.setBounds(10, 45, 100, 25);
		removeVertexButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				int vertexIDNum = (int) (Double.parseDouble(fieldVertexID.getText()));
				String vertexID = (String) (vertexIDNum + "");
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vertexID.trim())) {
						vertex = dataStructure.getPlanarSubdivision().getVertexList().get(i);
					} 
				}

				EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
				opKV.removeVertex(dataStructure.getPlanarSubdivision(), vertex.getId());
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				
				vertex = null;
				
				fieldVertexID.setText("0");
				fieldVertexID.repaint();
				panelVertex.repaint();
				
			}
		});

		// edge panel
		panelEdge = new JPanel();
		panelEdge.setLayout(null);
		panelEdge.setBorder(BorderFactory.createTitledBorder(null, "Edge", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelEdge.setBounds(133, 5, 123, 80);
		getContentPane().add(panelEdge);

		// edge ID label
		labelEdgeID = new JLabel();
		labelEdgeID.setText("Edge ID");
		labelEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelEdge.add(labelEdgeID);
		labelEdgeID.setBounds(10, 15, 120, 25);

		// edge ID field
		fieldEdgeID = new DecimalField();
		fieldEdgeID.setText("0");
		fieldEdgeID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelEdge.add(fieldEdgeID);
		fieldEdgeID.setBounds(60, 15, 50, 25);

		// remove edge button
		removeEdgeButton = new JButton();
		removeEdgeButton.setText("Remove Edge");
		removeEdgeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelEdge.add(removeEdgeButton);
		removeEdgeButton.setBounds(10, 45, 100, 25);
		removeEdgeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				int edgeIDNum = (int) (Double.parseDouble(fieldEdgeID.getText()));
				String edgeID = (String) (edgeIDNum + "");
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getEdgeList().get(i).getId().trim()).equals(edgeID.trim())) {
						edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
					} 
				}

				EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);
				opKE.removeEdge(dataStructure.getPlanarSubdivision(), edge.getId());
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				
				edge = null;
				
				fieldEdgeID.setText("0");
				fieldEdgeID.repaint();
				panelEdge.repaint();
				
			}
		});
		
		// face panel
		panelFace = new JPanel();
		panelFace.setLayout(null);
		panelFace.setBorder(BorderFactory.createTitledBorder(null, "Face", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelFace.setBounds(263, 5, 123, 80);
		getContentPane().add(panelFace);

		// face ID label
		labelFaceID = new JLabel();
		labelFaceID.setText("Face ID");
		labelFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelFace.add(labelFaceID);
		labelFaceID.setBounds(10, 15, 120, 25);

		// face ID field
		fieldFaceID = new DecimalField();
		fieldFaceID.setText("0");
		fieldFaceID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelFace.add(fieldFaceID);
		fieldFaceID.setBounds(60, 15, 50, 25);

		// remove face button
		removeFaceButton = new JButton();
		removeFaceButton.setText("Remove Face");
		removeFaceButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelFace.add(removeFaceButton);
		removeFaceButton.setBounds(10, 45, 100, 25);
		removeFaceButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				int faceIDNum = (int) (Double.parseDouble(fieldFaceID.getText()));
				String faceID = (String) (faceIDNum + "");
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getFaceList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getFaceList().get(i).getId().trim()).equals(faceID.trim())) {
						face = dataStructure.getPlanarSubdivision().getFaceList().get(i);
					} 
				}

				EulerOperatorKF opKF = new EulerOperatorKF(dataStructure);
				opKF.removeFace(dataStructure.getPlanarSubdivision(), face.getId());
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				
				face = null;
				
				fieldFaceID.setText("0");
				fieldFaceID.repaint();
				panelFace.repaint();
				
			}
		});
		
		// remove all button
		removeAllButton = new JButton();
		removeAllButton.setText("Remove All Objects");
		removeAllButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(removeAllButton);
		removeAllButton.setBounds(10, 100, 150, 25);
		removeAllButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				while (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
					for (int i = 0; i < dataStructure.getPlanarSubdivision().getFaceList().size(); i++) {
						face = dataStructure.getPlanarSubdivision().getFaceList().get(i);
						EulerOperatorKF opKF = new EulerOperatorKF(dataStructure);
						opKF.removeFace(dataStructure.getPlanarSubdivision(), face.getId());
					}
				}
				
				while (dataStructure.getPlanarSubdivision().getEdgeList().size() != 0) {
					for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
						edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
						EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);
						opKE.removeEdge(dataStructure.getPlanarSubdivision(), edge.getId());
					}
				}
				
				while (dataStructure.getPlanarSubdivision().getVertexList().size() != 0) {
					for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
						vertex = dataStructure.getPlanarSubdivision().getVertexList().get(i);
						EulerOperatorKV opKV = new EulerOperatorKV(dataStructure);
						opKV.removeVertex(dataStructure.getPlanarSubdivision(), vertex.getId());
					}
				}
				
				((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				
				dataStructure.getPlanarSubdivision().setMaxNumOfVertices(0);
				dataStructure.getPlanarSubdivision().setMaxNumOfEdges(0);
				dataStructure.getPlanarSubdivision().setMaxNumOfFaces(0);
				
			}
		});
		
		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(299, 100, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

		// panel.updateUI();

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

} // end
