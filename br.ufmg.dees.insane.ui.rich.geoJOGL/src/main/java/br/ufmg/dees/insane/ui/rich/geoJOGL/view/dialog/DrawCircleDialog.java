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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to draw a circle. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 19 nov 2008
 */
public class DrawCircleDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// fields
	private DecimalField fieldForRay;
	private DecimalField fieldForCenterV;
	private DecimalField fieldForCenterX;
	private DecimalField fieldForCenterY;
	private DecimalField fieldForCenterZ;

	// labels
	private JLabel labelRay;
	private JLabel labelCenterV;
	private JLabel labelCenterX;
	private JLabel labelCenterY;
	private JLabel labelCenterZ;

	// buttons
	private JButton okCenterByVertexButton;
	private JButton okCenterByCoordsButton;
	private JButton closeButton;

	// panels
	private JPanel panelCenterByVertex;
	private JPanel panelCenterByCoords;

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	private String vertexID;
	private IPoint3d center;
	private double ray;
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

	// ****************************************************************************

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setSize(new Dimension(300, 180));
		this.setPreferredSize(new Dimension(150, 180));
		this.setMaximumSize(new Dimension(150, 180));
		this.setMinimumSize(new Dimension(150, 180));

		this.setResizable(false);
		this.setTitle("Draw Circle");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel center by vertex
		panelCenterByVertex = new JPanel();
		panelCenterByVertex.setLayout(null);
		panelCenterByVertex.setBorder(BorderFactory.createTitledBorder(null, "Center By Vertex", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelCenterByVertex.setBounds(5, 5, 130, 120);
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
		fieldForCenterV.setBounds(75, 15, 50, 25);
		// ray label
		labelRay = new JLabel();
		labelRay.setText("Ray Size");
		labelRay.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByVertex.add(labelRay);
		labelRay.setBounds(10, 45, 65, 25);
		// ray field
		fieldForRay = new DecimalField();
		fieldForRay.setText("0.0");
		fieldForRay.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByVertex.add(fieldForRay);
		fieldForRay.setBounds(75, 45, 50, 25);

		// ok center by vertex button
		okCenterByVertexButton = new JButton();
		okCenterByVertexButton.setText("OK");
		okCenterByVertexButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelCenterByVertex.add(okCenterByVertexButton);
		okCenterByVertexButton.setBounds(15, 80, 80, 25);
		okCenterByVertexButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				vertexID = fieldForCenterV.getText().trim();
				ray = Double.parseDouble(fieldForRay.getText());

				for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vertexID.trim())) {
						center = dataStructure.getPlanarSubdivision().getVertexList().get(i).getCoords();
					}
				}

				if (center != null) {
					for (double a = 0; a < 2 * Math.PI; a += 2 * Math.PI / 100) {
						double x = ray * Math.cos(a) + center.getX();
						double y = ray * Math.sin(a) + center.getY();
						
						IPoint3d point = new IPoint3d();
						point.setX(x);
						point.setY(y);
						point.setZ(0.0);
						
						pList.add(point);	
					}
					
//					EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
//					opMV.addVertex(pList.get(50));
//					Vertex vertex = dataStructure.getPlanarSubdivision().getVertexList().getLast();
//					Circle circle = new Circle(center, vertex.getCoords());
//					Edge auxEdge = new Edge(vertex, vertex);
//					auxEdge.setId((dataStructure.getPlanarSubdivision().getMaxNumOfEdges() + 1) + "");
//					auxEdge.setShapeCurve(circle);
//					auxEdge.getShapeCurve().setNParts(100);
//					dataStructure.getPlanarSubdivision().getEdgeList().add(auxEdge);
//					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
//					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
//					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
//					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
//					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
//					((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
					
					HalfEdgeDataStructure auxDS = new HalfEdgeDataStructure();
					
					EulerOperatorMV opMV = new EulerOperatorMV(auxDS);
					for (int i = 0; i < pList.size(); i++) {
						opMV.addVertex(pList.get(i));
					}
					
					EulerOperatorME opME = new EulerOperatorME(auxDS);
					for (int i = 0; i < (auxDS.getPlanarSubdivision().getVertexList().size() - 1); i++) {
						Vertex auxV1 = auxDS.getPlanarSubdivision().getVertexList().get(i);
						Vertex auxV2 = auxDS.getPlanarSubdivision().getVertexList().get(i + 1);
						opME.addEdge(auxV1, auxV2);
					}
					opME.addEdge(auxDS.getPlanarSubdivision().getVertexList().getFirst(), auxDS.getPlanarSubdivision().getVertexList().getLast());
					
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(auxDS);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(auxDS);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(auxDS);
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
					((GeoJOGLController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
					((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	

				} 
			}
		});

		// panel center by coords
		panelCenterByCoords = new JPanel();
		panelCenterByCoords.setLayout(null);
		panelCenterByCoords.setBorder(BorderFactory.createTitledBorder(null, "Center By Vertex", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelCenterByCoords.setBounds(155, 5, 130, 120);
		getContentPane().add(panelCenterByCoords);

		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(125, 120, 80, 25);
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
