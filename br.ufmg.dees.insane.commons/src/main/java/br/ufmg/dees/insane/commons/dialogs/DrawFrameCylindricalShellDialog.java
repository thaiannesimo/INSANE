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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to create frame cylindrical shells.
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 03/03/2011
 */

public class DrawFrameCylindricalShellDialog extends JDialog implements
ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelVCoordX;
	private JLabel labelVCoordY;
	private JLabel labelVCoordZ;
	private JLabel labelSize;
	private JLabel labelAngle;
	private JLabel labelRay;
	private JLabel labelSubHor;
	private JLabel labelSubVer;
	private JLabel warning;

	// fields
	private DecimalField fieldVCoordX;
	private DecimalField fieldVCoordY;
	private DecimalField fieldVCoordZ;
	private DecimalField fieldSize;
	private DecimalField fieldAngle;
	private DecimalField fieldRay;
	private DecimalField fieldSubHor;
	private DecimalField fieldSubVer;

	// buttons
	private JButton okButton;
	private JButton closeButton;

	// panels
	private JPanel panelVertex;
	private JPanel panelSubdivisions;
	private JPanel panelDim;

	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	private ResourceBundle bundle;

	private int subHor;
	private int subVer;
	private double x, y, z;
	private double size, angle, ray;

	/**
	 * The Constructor method for this class.
	 * 
	 * @param parent
	 *            the parent
	 * @param modal
	 *            the modal
	 */
	public DrawFrameCylindricalShellDialog(InternalInterface parent,
			boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView())
				.getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView())
				.getControllerJOGL()).getDataStructure();
		((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		this.bundle = ResourceBundle.getBundle(
				"br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame
				.getOwner().getLocale());
		initComponents();
	}

	// ****************************************************************************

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

		Dimension dim = new Dimension(320, 240);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgDFCYSTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel vertex
		panelVertex = new JPanel();
		panelVertex.setLayout(null);
		panelVertex.setBorder(BorderFactory.createTitledBorder(null,
				bundle.getString("dlgDFCYSVertex"),
				TitledBorder.DEFAULT_JUSTIFICATION,
				TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertex.setBounds(5, 5, 140, 100);
		getContentPane().add(panelVertex);

		// label vertex coordinate X
		labelVCoordX = new JLabel();
		labelVCoordX.setText(bundle.getString("dlgCoordX2"));
		labelVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(labelVCoordX);
		labelVCoordX.setBounds(10, 15, 65, 25);

		// field vertex coordinate X
		fieldVCoordX = new DecimalField();
		fieldVCoordX.setText("0.0");
		fieldVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(fieldVCoordX);
		fieldVCoordX.setBounds(80, 15, 50, 25);

		// label vertex coordinate Y
		labelVCoordY = new JLabel();
		labelVCoordY.setText(bundle.getString("dlgCoordY2"));
		labelVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(labelVCoordY);
		labelVCoordY.setBounds(10, 40, 65, 25);

		// field vertex coordinate Y
		fieldVCoordY = new DecimalField();
		fieldVCoordY.setText("0.0");
		fieldVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(fieldVCoordY);
		fieldVCoordY.setBounds(80, 40, 50, 25);

		// label vertex coordinate Z
		labelVCoordZ = new JLabel();
		labelVCoordZ.setText(bundle.getString("dlgCoordZ2"));
		labelVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(labelVCoordZ);
		labelVCoordZ.setBounds(10, 65, 65, 25);

		// field vertex coordinate Z
		fieldVCoordZ = new DecimalField();
		fieldVCoordZ.setText("0.0");
		fieldVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex.add(fieldVCoordZ);
		fieldVCoordZ.setBounds(80, 65, 50, 25);

		// panel dimensions
		panelDim = new JPanel();
		panelDim.setLayout(null);
		panelDim.setBorder(BorderFactory.createTitledBorder(null,
				bundle.getString("dlgDFCYSDim"),
				TitledBorder.DEFAULT_JUSTIFICATION,
				TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelDim.setBounds(150, 5, 160, 100);
		getContentPane().add(panelDim);

		// label size
		labelSize = new JLabel();
		labelSize.setText(bundle.getString("dlgDFCYSSize"));
		labelSize.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDim.add(labelSize);
		labelSize.setBounds(10, 15, 85, 25);

		// field size
		fieldSize = new DecimalField();
		fieldSize.setText("0.0");
		fieldSize.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDim.add(fieldSize);
		fieldSize.setBounds(100, 15, 50, 25);

		// label angle
		labelAngle = new JLabel();
		labelAngle.setText(bundle.getString("dlgDFCYSAngle"));
		labelAngle.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDim.add(labelAngle);
		labelAngle.setBounds(10, 40, 75, 25);

		// field angle
		fieldAngle = new DecimalField();
		fieldAngle.setText("0.0");
		fieldAngle.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDim.add(fieldAngle);
		fieldAngle.setBounds(100, 40, 50, 25);

		// label ray
		labelRay = new JLabel();
		labelRay.setText(bundle.getString("dlgDFCYSRay"));
		labelRay.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDim.add(labelRay);
		labelRay.setBounds(10, 65, 65, 25);

		// field ray
		fieldRay = new DecimalField();
		fieldRay.setText("0.0");
		fieldRay.setFont(new Font("Arial", Font.PLAIN, 11));
		panelDim.add(fieldRay);
		fieldRay.setBounds(100, 65, 50, 25);

		// panel subdivisions
		panelSubdivisions = new JPanel();
		panelSubdivisions.setLayout(null);
		panelSubdivisions.setBorder(BorderFactory.createTitledBorder(null,
				bundle.getString("dlgDFCYSSubdivisions"),
				TitledBorder.DEFAULT_JUSTIFICATION,
				TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelSubdivisions.setBounds(5, 105, 305, 50);
		getContentPane().add(panelSubdivisions);

		// label subdivisions (horizontal)
		labelSubHor = new JLabel();
		labelSubHor.setText(bundle.getString("dlgDFCYSSubHor"));
		labelSubHor.setFont(new Font("Arial", Font.PLAIN, 11));
		panelSubdivisions.add(labelSubHor);
		labelSubHor.setBounds(10, 17, 65, 25);

		// field subdivisions (horizontal)
		fieldSubHor = new DecimalField();
		fieldSubHor.setText("1");
		fieldSubHor.setFont(new Font("Arial", Font.PLAIN, 11));
		panelSubdivisions.add(fieldSubHor);
		fieldSubHor.setBounds(80, 17, 50, 25);

		// label subdivisions (vertical)
		labelSubVer = new JLabel();
		labelSubVer.setText(bundle.getString("dlgDFCYSSubVer"));
		labelSubVer.setFont(new Font("Arial", Font.PLAIN, 11));
		panelSubdivisions.add(labelSubVer);
		labelSubVer.setBounds(180, 17, 65, 25);

		// field subdivisions (vertical)
		fieldSubVer = new DecimalField();
		fieldSubVer.setText("1");
		fieldSubVer.setFont(new Font("Arial", Font.PLAIN, 11));
		panelSubdivisions.add(fieldSubVer);
		fieldSubVer.setBounds(245, 17, 50, 25);

		// ok button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(45, 163, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				boolean ac = false;

				try {
					x = Double.parseDouble(fieldVCoordX.getText());
					y = Double.parseDouble(fieldVCoordY.getText());
					z = Double.parseDouble(fieldVCoordZ.getText());
					size = Double.parseDouble(fieldSize.getText());
					ray = Double.parseDouble(fieldRay.getText());
					subHor = Integer.parseInt(fieldSubHor.getText());
					subVer = Integer.parseInt(fieldSubVer.getText());
					angle = Double.parseDouble(fieldAngle.getText());

					ac = true;
				} catch (NumberFormatException nfe) {
					ac = false;
				}

				while ((angle > 360) || (angle < -360)) {
					if (angle > 360) {
						angle = angle - 360;
					}
					if (angle < -360) {
						angle = angle + 360;
					}
				}

				if ((ac) & (size > 0) & (subHor >= 1) & (subVer >= 1)
						& (angle != 0)) {
					create();
					clearAll();
					repaintAll();
				} else {
					JOptionPane.showMessageDialog(
							intFrame,
							bundle.getString("dlgDFCYSError1")
							+ bundle.getString("dlgDFCYSError2")
							+ bundle.getString("dlgDFCYSError3"),
							bundle.getString("dlgDFCYSError"), 2);
				}

			}

		});
		getRootPane().setDefaultButton(okButton);

		// close button
		closeButton = new JButton();
		closeButton.setText(bundle.getString("dlgClose"));
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(190, 163, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				close();
			}
		});

		// warnings
		warning = new JLabel();
		warning.setText(bundle.getString("dlgDCYSWMsg"));
		warning.setFont(new Font("Arial", Font.ITALIC, 9));
		getContentPane().add(warning);
		warning.setBounds(5, 190, 300, 25);

	} // end of initComponents

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/**
	 * This method creates the shell.
	 */
	private void create() {
		// erases the geometry
		dataStructure.getPlanarSubdivision().getVertexList()
		.clear();
		dataStructure.getPlanarSubdivision().getEdgeList()
		.clear();
		dataStructure.getPlanarSubdivision().getFaceList()
		.clear();

		controller.getSelectedVerticesList().clear();
		controller.getSelectedEdgesList().clear();
		controller.getSelectedFacesList().clear();
		
		dataStructure.getPlanarSubdivision().setMaxNumOfVertices(0);
		dataStructure.getPlanarSubdivision().setMaxNumOfEdges(0);
		dataStructure.getPlanarSubdivision().setMaxNumOfFaces(0);

		// Creates the cylinder
		double dangle = (Math.toRadians(angle)) / subVer;
		double dy = 0;

		dy = size / subHor;

		EulerOperatorME opME = new EulerOperatorME(dataStructure);
		for (int i = 1; i <= subHor; i++) {
			for (int j = 1; j <= subVer; j++) {
				LinkedList<Vertex> vList = new LinkedList<Vertex>();
				IPoint3d P1 = new IPoint3d();
				IPoint3d P2 = new IPoint3d();
				IPoint3d P3 = new IPoint3d();
				IPoint3d P4 = new IPoint3d();

				// create the vertices
				P1 = new IPoint3d(x + dy * (i - 1), y + ray
						* Math.sin(dangle * (j - 1)), z + ray
						* Math.cos(dangle * (j - 1)));
				P3 = new IPoint3d(x + dy * (i), y + ray
						* Math.sin(dangle * (j)), z + ray
						* Math.cos(dangle * (j)));
				P2 = new IPoint3d(P1.getX(), P3.getY(), P3.getZ());
				P4 = new IPoint3d(P3.getX(), P1.getY(), P1.getZ());

				if (((angle == 360) || (angle == -360)) & (j == subVer)) {
					P2 = new IPoint3d(x + dy * (i - 1), y, z + ray);
					P3 = new IPoint3d(x + dy * (i), y, z + ray);
				}

				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);

				if ((j == 1) & (i == 1)) {
					if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
						EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
						opMVFS.addVertex(P1);
						vList.add(dataStructure.getVerticesList().getLast());
					} else {
						if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
							if ((dataStructure.getPlanarSubdivision().getFaceList()
									.getFirst().getId()) == null) {
								dataStructure.getPlanarSubdivision().getFaceList()
								.removeFirst();
							}
						}
					}
					if (dataStructure.verifyVertex(P1)) {
						opMV.addVertex(P1);
						vList.add(dataStructure.getVerticesList().getLast());
					}

					if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
						if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst()
								.getId()) == null) {
							dataStructure.getPlanarSubdivision().getFaceList()
							.removeFirst();
						}
					}

					opMV.addVertex(P2);
					vList.add(dataStructure.getVerticesList().getLast());

					opMV.addVertex(P3);
					vList.add(dataStructure.getVerticesList().getLast());

					opMV.addVertex(P4);
					vList.add(dataStructure.getVerticesList().getLast());

					opME.addEdge(vList.get(0), vList.get(1));
					opME.addEdge(vList.get(1), vList.get(2));
					opME.addEdge(vList.get(2), vList.get(3));
					opME.addEdge(vList.get(3), vList.get(0));				

				}

				if ((i == 1) & (j > 1)) {
					vList.add(dataStructure.getVertex(P1));

					if ((j == subVer) & ((angle == 360) || (angle == -360))){
						vList.add(dataStructure.getVertex(P2));
						vList.add(dataStructure.getVertex(P3));
						opME.addEdge(vList.get(0), vList.get(1));
					} else {
						opMV.addVertex(P2);
						vList.add(dataStructure.getVerticesList().getLast());
						opMV.addVertex(P3);
						vList.add(dataStructure.getVerticesList().getLast());
						opME.addEdge(vList.get(0), vList.get(1));
						opME.addEdge(vList.get(1), vList.get(2));
					}

					vList.add(dataStructure.getVertex(P4));
					opME.addEdge(vList.get(2), vList.get(3));
				}

				if ((i > 1) & (j == 1)) {
					vList.add(dataStructure.getVertex(P1));
					vList.add(dataStructure.getVertex(P2));
					opMV.addVertex(P3);
					vList.add(dataStructure.getVerticesList().getLast());
					opMV.addVertex(P4);
					vList.add(dataStructure.getVerticesList().getLast());

					opME.addEdge(vList.get(1), vList.get(2));
					opME.addEdge(vList.get(2), vList.get(3));
					opME.addEdge(vList.get(3), vList.get(0));	
				}

				if ((i > 1) & (j > 1)) {
					vList.add(dataStructure.getVertex(P1));
					vList.add(dataStructure.getVertex(P2));
					if ((j == subVer) & ((angle == 360) || (angle == -360))){
						vList.add(dataStructure.getVertex(P3));
					} else {
						opMV.addVertex(P3);
						vList.add(dataStructure.getVerticesList().getLast());
						opME.addEdge(vList.get(1), vList.get(2));
					}
					vList.add(dataStructure.getVertex(P4));
					opME.addEdge(vList.get(2), vList.get(3));
				}

			}
		}
		controller.setDataStructure(dataStructure);
		da.recompose();
		da.display();
	}// end of create

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub

	}

	/**
	 * Clears the initial variables.
	 */
	private void clearAll() {
		subHor = 0;
		subVer = 0;
		angle = 0;
		size = 0;
	}

	/**
	 * Clears and repaints all fields.
	 */
	private void repaintAll() {
		fieldVCoordX.setText("0.0");
		fieldVCoordY.setText("0.0");
		fieldVCoordZ.setText("0.0");
		fieldSize.setText("0.0");
		fieldRay.setText("0.0");
		fieldAngle.setText("0.0");

		fieldVCoordX.repaint();
		fieldVCoordY.repaint();
		fieldVCoordZ.repaint();
		fieldSize.repaint();
		fieldRay.repaint();
		fieldAngle.repaint();

		fieldSubHor.setText("1");
		fieldSubVer.setText("1");

		fieldSubHor.repaint();
		fieldSubVer.repaint();

		// da.recompose();
		// da.display();
	}
}
