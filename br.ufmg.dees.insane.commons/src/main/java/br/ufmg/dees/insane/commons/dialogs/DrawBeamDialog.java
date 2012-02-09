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

package br.ufmg.dees.insane.commons.dialogs;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.view.jogl.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to create beams.
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 26/12/2011
 */

public class DrawBeamDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelVCoordX;
	private JLabel labelVCoordY;
	private JLabel labelVCoordZ;
	private JLabel labelLength;
	private JLabel labelSubdivisions;
	private JLabel warning;

	// fields
	private DecimalField fieldVCoordX;
	private DecimalField fieldVCoordY;
	private DecimalField fieldVCoordZ;
	private DecimalField fieldLength;
	private DecimalField fieldSubdivisions;

	// buttons
	private JButton okButton;
	private JButton closeButton;

	// panels
	private JPanel panelVertex;
	private JPanel panelDetails;

	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	private ViewStateJOGL state;
	private ResourceBundle bundle;

	private IPoint3d vCoords;
	private Vertex v;
	private double x;
	private double y;
	private double z;
	private double l;
	private int sub;

	/**
	 * The Constructor method for this class.
	 * 
	 * @param parent
	 *            the parent
	 * @param modal
	 *            the modal
	 */
	public DrawBeamDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView())
				.getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView())
				.getControllerJOGL()).getDataStructure();
		this.state = ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		this.bundle = ResourceBundle.getBundle(
				"br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame
				.getOwner().getLocale());
		initComponents();
	}

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit
				.getDefaultToolkit()
				.getImage(
						ClassLoader
						.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(465, 137);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgDBeamTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel vertex
		panelVertex = new JPanel();
		panelVertex.setLayout(null);
		panelVertex.setBorder(BorderFactory.createTitledBorder(null,
				bundle.getString("dlgDBVertex"),
				TitledBorder.DEFAULT_JUSTIFICATION,
				TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertex.setBounds(5, 5, 150, 100);
		getContentPane().add(panelVertex);

		// label vertex 1 coordinate X
		labelVCoordX = new JLabel();
		labelVCoordX.setText(bundle.getString("dlgCoordX2"));
		labelVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(labelVCoordX);
		labelVCoordX.setBounds(10, 15, 75, 25);

		// field vertex 1 coordinate X
		fieldVCoordX = new DecimalField();
		fieldVCoordX.setText("0.0");
		fieldVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(fieldVCoordX);
		fieldVCoordX.setBounds(90, 15, 50, 25);

		// label vertex coordinate Y
		labelVCoordY = new JLabel();
		labelVCoordY.setText(bundle.getString("dlgCoordY2"));
		labelVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(labelVCoordY);
		labelVCoordY.setBounds(10, 40, 75, 25);

		// field vertex coordinate Y
		fieldVCoordY = new DecimalField();
		fieldVCoordY.setText("0.0");
		fieldVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(fieldVCoordY);
		fieldVCoordY.setBounds(90, 40, 50, 25);

		// label vertex coordinate Z
		labelVCoordZ = new JLabel();
		labelVCoordZ.setText(bundle.getString("dlgCoordZ2"));
		labelVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(labelVCoordZ);
		labelVCoordZ.setBounds(10, 65, 75, 25);

		// field vertex coordinate Z
		fieldVCoordZ = new DecimalField();
		fieldVCoordZ.setText("0.0");
		if (state.isZLocked()) {
			fieldVCoordZ.setText("" + state.getZ());
		}
		fieldVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(fieldVCoordZ);
		fieldVCoordZ.setBounds(90, 65, 50, 25);

		// panel details
		panelDetails = new JPanel();
		panelDetails.setLayout(null);
		panelDetails.setBorder(BorderFactory.createTitledBorder(null,
				bundle.getString("dlgDBPanelDetails"),
				TitledBorder.DEFAULT_JUSTIFICATION,
				TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelDetails.setBounds(160, 5, 300, 50);
		getContentPane().add(panelDetails);

		// label length
		labelLength = new JLabel();
		labelLength.setText(bundle.getString("dlgDBLength"));
		labelLength.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(labelLength);
		labelLength.setBounds(10, 15, 80, 25);

		// field length
		fieldLength = new DecimalField();
		fieldLength.setText("0.0");
		fieldLength.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(fieldLength);
		fieldLength.setBounds(95, 15, 50, 25);

		// label sub
		labelSubdivisions = new JLabel();
		labelSubdivisions.setText(bundle.getString("dlgDBSub"));
		labelSubdivisions.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(labelSubdivisions);
		labelSubdivisions.setBounds(155, 15, 80, 25);

		// field sub
		fieldSubdivisions = new DecimalField();
		fieldSubdivisions.setText("1");
		fieldSubdivisions.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDetails.add(fieldSubdivisions);
		fieldSubdivisions.setBounds(235, 15, 50, 25);

		// ok button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(200, 60, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				if (state.isZLocked()) {
					z = state.getZ();
				}

				try {
					x = Double.parseDouble(fieldVCoordX.getText());
					y = Double.parseDouble(fieldVCoordY.getText());
					z = Double.parseDouble(fieldVCoordZ.getText());
					vCoords = new IPoint3d(x, y, z);
				} catch (NumberFormatException nfe) {
					x = 0;
					y = 0;
					z = 0;
					vCoords = null;
				}

				try {
					l = Double.parseDouble(fieldLength.getText());
					sub = Integer.parseInt(fieldSubdivisions.getText());
				} catch (NumberFormatException nfe) {
					l = 0;
					sub = 0;
				}

				if ((vCoords != null) & (l > 0) & (sub > 0)) {
					dataStructure.getPlanarSubdivision().getEdgeList()
					.clear();
					dataStructure.getPlanarSubdivision().getVertexList()
					.clear();

					if (dataStructure.getPlanarSubdivision().getFaceList()
							.size() != 0) {
						if ((dataStructure.getPlanarSubdivision().getFaceList()
								.getFirst().getId()) == null) {
							dataStructure.getPlanarSubdivision().getFaceList()
							.removeFirst();
						}
						dataStructure.getPlanarSubdivision().getEdgeList()
						.clear();
						dataStructure.getPlanarSubdivision().getVertexList()
						.clear();
					} else {
						EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(
								dataStructure);
						opMVFS.addVertex(vCoords);
					}

					if (dataStructure.verifyVertex(vCoords)) {
						EulerOperatorMV opMV = new EulerOperatorMV(
								dataStructure);
						opMV.addVertex(vCoords);
						v = dataStructure.getVerticesList().getLast();
					} else {
						v = dataStructure.getVertex(vCoords);
					}

					if (dataStructure.getPlanarSubdivision().getFaceList()
							.size() != 0) {
						if ((dataStructure.getPlanarSubdivision().getFaceList()
								.getFirst().getId()) == null) {
							dataStructure.getPlanarSubdivision().getFaceList()
							.removeFirst();
						}
					}

					create();
					clearAll();
					repaintAll();
				} else {
					JOptionPane.showMessageDialog(
							intFrame,
							bundle.getString("dlgDBError1")
							+ bundle.getString("dlgDBError2")
							+ bundle.getString("dlgDBError3"),
							bundle.getString("dlgDBError"), 2);
				}

			}
		});
		getRootPane().setDefaultButton(okButton);

		// close button
		closeButton = new JButton();
		closeButton.setText(bundle.getString("dlgClose"));
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(315, 60, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				close();
			}
		});

		// warnings
		warning = new JLabel();
		warning.setText(bundle.getString("dlgDBWMsg"));
		warning.setFont(new Font("Arial", Font.ITALIC, 9));
		getContentPane().add(warning);
		warning.setBounds(165, 85, 300, 25);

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
	 * This method creates the new frame wall.
	 */
	private void create() {
		if ((v != null) & (l > 0) & (sub > 0)) {

			double dx = (l/sub);

			for (int j = 1; j <= sub; j++) {

				// Creates the vertices of the rectangles
				LinkedList<Vertex> vList = new LinkedList<Vertex>();
				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				IPoint3d P1, P2;
				Vertex A1, A2;

				P1 = new IPoint3d(x + (dx) * (j - 1), y, z);
				P2 = new IPoint3d(P1.getX() + dx, y, z);

				if ((j == 1)) {
					opMV.addVertex(P1);
					A1 = dataStructure.getVerticesList().getLast();
					vList.add(A1);

					opMV.addVertex(P2);
					A2 = dataStructure.getVerticesList().getLast();
					vList.add(A2);
				}

				if ((j > 1)) {
					A1 = dataStructure.getVertex(P1);
					vList.add(A1);

					opMV.addVertex(P2);
					A2 = dataStructure.getVerticesList().getLast();
					vList.add(A2);
				}

				// Create the edges of the rectangles
				opME.addEdge(vList.get(0), vList.get(1));
			}
			controller.setDataStructure(dataStructure);
			da.recompose();
			da.display();
		}
	}

	/**
	 * Clears and repaints all fields.
	 */
	private void repaintAll() {
		fieldVCoordX.setText("0.0");
		fieldVCoordY.setText("0.0");
		fieldVCoordZ.setText("0.0");

		fieldVCoordX.repaint();
		fieldVCoordY.repaint();
		fieldVCoordZ.repaint();

		fieldSubdivisions.setText("1");

		fieldSubdivisions.repaint();

		fieldLength.setText("0.0");

		fieldLength.repaint();

		da.recompose();
		da.display();
	}

	/**
	 * Clears the initial variables.
	 */
	private void clearAll() {
		vCoords = null;
		v = null;
	}

} // end of this class

