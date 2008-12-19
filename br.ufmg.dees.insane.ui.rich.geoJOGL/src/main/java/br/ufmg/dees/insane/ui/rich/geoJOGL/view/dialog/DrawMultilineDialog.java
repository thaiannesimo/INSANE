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
import java.util.ArrayList;
import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to input a multiline. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 03 dez 2008
 */
public class DrawMultilineDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	
	// fields
	private DecimalField fieldForX;
	private DecimalField fieldForY;
	private DecimalField fieldForZ;
	
	// labels
	private JLabel labelX;
	private JLabel labelY;
	private JLabel labelZ;
	
	// buttons
	private JButton addVertexButton;
	private JButton closePolyButton;
	private JButton makeFaceButton;
	private JButton closeButton;
	
	// panel
	private JPanel panel;

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
//	private GeoJOGLViewState state;

	private IPoint3d coords;
	private IPoint3d coordsFirst;
	private int counter;
	private ArrayList<Edge> eList = new ArrayList<Edge>();
	
	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawMultilineDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		// this.controller = (GeoJOGLPrepController)
		// (this.intFrame.getViewGL().getControllerJOGL());
//		this.state = (GeoJOGLViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		// this.da = this.intFrame.getViewGL().getDrawingAreaJOGL();
		// this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp",
		// intFrame.getOwner().getLocale());
		initComponents();
	}

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(170, 280);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Draw Multiline");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "Vertex Coordinates", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 148, 240);
		getContentPane().add(panel);
		
		// labels
		// X
		labelX = new JLabel();
		labelX.setText("X");
		labelX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelX);
		labelX.setBounds(35, 18, 30, 25);
		// Y
		labelY = new JLabel();
		labelY.setText("Y");
		labelY.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelY);
		labelY.setBounds(35, 48, 30, 25);
		// Z
		labelZ = new JLabel();
		labelZ.setText("Z");
		labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelZ);
		labelZ.setBounds(35, 78, 30, 25);

		// fields
		// X
		fieldForX = new DecimalField();
		fieldForX.setText("0.0");
		fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForX);
		fieldForX.setBounds(65, 18, 50, 25);
		// Y
		fieldForY = new DecimalField();
		fieldForY.setText("0.0");
		fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForY);
		fieldForY.setBounds(65, 48, 50, 25);
		// Z
		fieldForZ = new DecimalField();
		fieldForZ.setText("0.0");
		fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForZ);
		fieldForZ.setBounds(65, 78, 50, 25);

		// add vertex button
		addVertexButton = new JButton();

		addVertexButton.setText("Add Vertex");
		addVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(addVertexButton);
		addVertexButton.setBounds(25, 115, 100, 25);
		addVertexButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				counter++;
				
				double x = Double.parseDouble(fieldForX.getText());
				double y = Double.parseDouble(fieldForY.getText());
				double z = Double.parseDouble(fieldForZ.getText());

				coords = new IPoint3d(x, y, z);
				
				if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
					EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
					opMVFS.addVertex(coords);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
					((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
					((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				} else {
					if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
						if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
							dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
						}	
					}
					
					EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
					opMV.addVertex(coords);
					if (opMV.getMessage() == null) {
						((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
						((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
						((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
					} else {
						JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
					}
				}
				
				fieldForX.setText("0.0");
				fieldForY.setText("0.0");
				fieldForZ.setText("0.0");
				fieldForX.repaint();
				fieldForY.repaint();
				fieldForZ.repaint();
				
				if (counter == 1) {
					coordsFirst = coords;
				}
				
				if (counter > 1) {
					makeEdges();
				}
				
				if (counter > 2) {
					closePolyButton.setEnabled(true);
				}
				
			}
		});

		// close polygon button
		closePolyButton = new JButton();
		closePolyButton.setText("Close Poly");
		closePolyButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(closePolyButton);
		closePolyButton.setBounds(25, 145, 100, 25);
		closePolyButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				Vertex v1 = dataStructure.getVertex(coordsFirst);
				Vertex v2 = dataStructure.getVerticesList().getLast();
				closePoly(v1, v2);
				addVertexButton.setEnabled(false);
				closePolyButton.setEnabled(false);
				//makeFaceButton.setEnabled(true);
			}
		});
		closePolyButton.setEnabled(false);
		
		// make face button
		makeFaceButton = new JButton();
		makeFaceButton.setText("Make Face");
		makeFaceButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(makeFaceButton);
		makeFaceButton.setBounds(25, 175, 100, 25);
		makeFaceButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				makeFace(eList);
				counter = 0;
				eList.clear();
				addVertexButton.setEnabled(true);
				makeFaceButton.setEnabled(false);
			}
		});
		makeFaceButton.setEnabled(false);
		
		// cancel button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(closeButton);
		closeButton.setBounds(25, 205, 100, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

	} // end of initComponents

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) { }
	
	/**
	 * Draws the edges between the created vertices. 
	 */
	private void makeEdges() {
		int size = dataStructure.getVerticesList().size();
		Vertex v1 = dataStructure.getVerticesList().get(size - 1);
		Vertex v2 = dataStructure.getVerticesList().get(size - 2);

		if ((v1 != v2) & (v1 != null) & (v2 != null)) {
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(v1, v2);
			
			Edge edge = dataStructure.getEdgesList().getLast();
			eList.add(edge);
			
//			for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
//				if (((dataStructure.getEdgesList().get(i).getVStart() == v1) & (dataStructure.getEdgesList().get(i).getVEnd() == v2))
//						|| ((dataStructure.getEdgesList().get(i).getVStart() == v2) & (dataStructure.getEdgesList().get(i).getVEnd() == v1))) {
//					Edge edge = dataStructure.getEdgesList().get(i);
//					eList.add(edge);
//				}
//			}
				
			if (opME.getMessage() == null) {
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
			} else {
				JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
			}
		}
	}
	
	/**
	 * Draws the edges between the selected vertices.
	 * @param v1 the vertex 1
	 * @param v2 the vertex 2 
	 */
	private void closePoly(Vertex v1, Vertex v2) {
		if ((v1 != v2) & (v1 != null) & (v2 != null)) {
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(v1, v2);

			Edge edge = dataStructure.getEdgesList().getLast();
			eList.add(edge);
			
//			for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
//				if (((dataStructure.getEdgesList().get(i).getVStart() == v1) & (dataStructure.getEdgesList().get(i).getVEnd() == v2))
//						|| ((dataStructure.getEdgesList().get(i).getVStart() == v2) & (dataStructure.getEdgesList().get(i).getVEnd() == v1))) {
//					Edge edge = dataStructure.getEdgesList().get(i);
//					eList.add(edge);
//				}
//			}
			
			if (opME.getMessage() == null) {
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
			} else {
				JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
			}
		}
	}
	
	/**
	 * Makes a face using the created edges.
	 * @param eList the list of edges
	 */
	private void makeFace(ArrayList<Edge> eList) {
		if (eList.size() > 2) {
			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
			heList = dataStructure.getHalfEdgesToFace(eList);
			
			EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
			opMF.addFace(heList);
			
			dataStructure.getFacesList().getLast().getLoopList().get(0).setHalfEdgeList(heList);
			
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
			
			heList.clear();
		} else {
			JOptionPane.showMessageDialog(intFrame, "There must be at least 3 edges to compose a face!", "Ooops...", 1);
		}
		
	}

} // end
