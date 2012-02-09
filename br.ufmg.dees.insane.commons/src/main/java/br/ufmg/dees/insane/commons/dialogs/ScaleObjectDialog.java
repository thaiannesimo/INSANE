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
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * A dialog to scale an object.
 * @author Vilela, Carlos Henrique Belem
 * @since 09 mar 2009
 */
public class ScaleObjectDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelSx;
	private JLabel labelSy;
	private JLabel labelSz;
	private JLabel labelX;
	private JLabel labelY;
	private JLabel labelZ;

	// fields
	private DecimalField fieldSx;
	private DecimalField fieldSy;
	private DecimalField fieldSz;
	private DecimalField fieldX;
	private DecimalField fieldY;
	private DecimalField fieldZ;

	// buttons
	private JButton buttonOk;
	private JButton buttonCancel;

	// check boxes
	private JCheckBox checkBoxUniformScale;

	// panels
	private JPanel panelScaleFactor;
	private JPanel panelBasePoint;

	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	private ResourceBundle bundle;

	// array lists
	private ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
	private ArrayList<Edge> edgesList = new ArrayList<Edge>();
	private ArrayList<Vertex> alreadyMoveds = new ArrayList<Vertex>();

	private double sX = 1.0;
	private double sY = 1.0;
	private double sZ = 1.0;
	private double cX = 0.0;
	private double cY = 0.0;
	private double cZ = 0.0;

	// *****************************************************************************************************************************************

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public ScaleObjectDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		initComponents();
	}

	// *****************************************************************************************************************************************

	/**
	 * Initializes the components of the dialog.
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(250, 210);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgSOTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// *****************************************************************************************************************************************

		// initializing all the variables
		labelSx = new JLabel();
		labelSy = new JLabel();
		labelSz = new JLabel();
		labelX = new JLabel();
		labelY = new JLabel();
		labelZ = new JLabel();
		fieldSx = new DecimalField();
		fieldSy = new DecimalField();
		fieldSz = new DecimalField();
		fieldX = new DecimalField();
		fieldY = new DecimalField();
		fieldZ = new DecimalField();
		buttonOk = new JButton();
		buttonCancel = new JButton();
		checkBoxUniformScale = new JCheckBox();
		panelScaleFactor = new JPanel();
		panelBasePoint = new JPanel();

		verticesList = controller.getSelectedVerticesList();
		edgesList = controller.getSelectedEdgesList();

		// *****************************************************************************************************************************************

		// panel scale factor
		panelScaleFactor.setLayout(null);
		panelScaleFactor.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSOScaleFactor"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelScaleFactor.setBounds(5, 5, 230, 80);
		getContentPane().add(panelScaleFactor);

		// check box uniform scale
		checkBoxUniformScale.setText(bundle.getString("dlgSOUniform"));
		checkBoxUniformScale.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(checkBoxUniformScale);
		checkBoxUniformScale.setBounds(10, 15, 180, 25);
		checkBoxUniformScale.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				if (checkBoxUniformScale.isSelected()) {
					labelSy.setEnabled(false);
					fieldSy.setEnabled(false);
					fieldSy.setText(fieldSx.getText());
					fieldSy.repaint();
					labelSz.setEnabled(false);
					fieldSz.setEnabled(false);
					fieldSz.setText(fieldSx.getText());
					fieldSz.repaint();
					panelScaleFactor.repaint();
				} else {
					labelSy.setEnabled(true);
					fieldSy.setEnabled(true);
					fieldSy.setText(sY + "");
					fieldSy.repaint();
					labelSz.setEnabled(true);
					fieldSz.setEnabled(true);
					fieldSz.setText(sZ + "");
					fieldSz.repaint();
					panelScaleFactor.repaint();
				}
			}
		});

		// label Sx
		labelSx.setText("Sx =");
		labelSx.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(labelSx);
		labelSx.setBounds(10, 45, 40, 25);

		// field Sx
		fieldSx.setText("1.0");
		fieldSx.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(fieldSx);
		fieldSx.setBounds(40, 45, 30, 25);

		// label Sy
		labelSy.setText("Sy =");
		labelSy.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(labelSy);
		labelSy.setBounds(80, 45, 40, 25);

		// field Sy
		fieldSy.setText("1.0");
		fieldSy.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(fieldSy);
		fieldSy.setBounds(110, 45, 30, 25);

		// label Sz
		labelSz.setText("Sz =");
		labelSz.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(labelSz);
		labelSz.setBounds(150, 45, 40, 25);

		// field Sz
		fieldSz.setText("1.0");
		fieldSz.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(fieldSz);
		fieldSz.setBounds(180, 45, 30, 25);

		// *****************************************************************************************************************************************

		// panel base point
		panelBasePoint.setLayout(null);
		panelBasePoint.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCOPanelBase"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelBasePoint.setBounds(5, 90, 230, 50);
		getContentPane().add(panelBasePoint);

		// label X
		labelX.setText("X =");
		labelX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(labelX);
		labelX.setBounds(10, 15, 40, 25);

		// field X
		fieldX.setText("0.0");
		fieldX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(fieldX);
		fieldX.setBounds(40, 15, 30, 25);

		// label Y
		labelY.setText("Y =");
		labelY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(labelY);
		labelY.setBounds(80, 15, 40, 25);

		// field Y
		fieldY.setText("0.0");
		fieldY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(fieldY);
		fieldY.setBounds(110, 15, 30, 25);

		// label Z
		labelZ.setText("Z =");
		labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(labelZ);
		labelZ.setBounds(150, 15, 40, 25);

		// field Z
		fieldZ.setText("0.0");
		fieldZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(fieldZ);
		fieldZ.setBounds(180, 15, 30, 25);

		// *****************************************************************************************************************************************

		// button ok
		buttonOk = new JButton();
		buttonOk.setText("OK");
		buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonOk);
		buttonOk.setBounds(20, 150, 80, 25);
		buttonOk.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				boolean aux = false;
				try {
					// scale factors
					sX = Double.parseDouble(fieldSx.getText().trim());
					if (checkBoxUniformScale.isSelected()) {
						sY = sX;
						sZ = sX;
					} else {
						sY = Double.parseDouble(fieldSy.getText().trim());
						sZ = Double.parseDouble(fieldSz.getText().trim());
					}

					// base point
					cX = Double.parseDouble(fieldX.getText().trim());
					cY = Double.parseDouble(fieldY.getText().trim());
					cZ = Double.parseDouble(fieldZ.getText().trim());

					aux = true;
				} catch (NumberFormatException nfe) {
					aux = false;
				}

				if (aux) {
					if ((sX > 0) & (sY > 0) & (sZ > 0)) {
						// scaling
						for (int i = 0; i < edgesList.size(); i++) {
							scaleEdge(edgesList.get(i));
						}
						for (int i = 0; i < verticesList.size(); i++) {
							scaleVertex(verticesList.get(i));
						}
						for (int i = 0; i < alreadyMoveds.size(); i++) {
							alreadyMoveds.remove(i);
						}

						da.recompose();
						da.display();
						controller.deSelectAll();
						close();
					} else {
						JOptionPane.showMessageDialog(
								intFrame,
								bundle.getString("dlgSOError1")
								+ bundle.getString("dlgSOError2"),
								bundle.getString("dlgSOError"), 2);
					}
				} else {
					JOptionPane.showMessageDialog(
							intFrame,
							bundle.getString("dlgSOError1")
							+ bundle.getString("dlgSOError2"),
							bundle.getString("dlgSOError"), 2);
				}
			}
		});

		// close button
		buttonCancel = new JButton();
		buttonCancel.setText(bundle.getString("dlgClose"));
		buttonCancel.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonCancel);
		buttonCancel.setBounds(140, 150, 80, 25);
		buttonCancel.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

	} // end of initComponents

	// *****************************************************************************************************************************************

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
	 * This method moves the selected vertex to the new scaled position of the object.
	 * @param v the vertex to move
	 * @return the vertex moved
	 */
	private Vertex scaleVertex(Vertex v) {
		if (!alreadyMoveds.contains(v)) {
			alreadyMoveds.add(v);
			double deltaX = v.getCoords().getX() - cX;
			double deltaY = v.getCoords().getY() - cY;
			double deltaZ = v.getCoords().getZ() - cZ;

			double x = sX * deltaX;
			double y = sY * deltaY;
			double z = sZ * deltaZ;
			
			x = x + cX;
			y = y + cY;
			z = z + cZ;

			IPoint3d coords = new IPoint3d(x, y, z);

			v.setCoords(coords);
		}

		return v;
	}

	/**
	 * This method scales the selected edge.
	 * @param e the edge to scale
	 */
	private void scaleEdge(Edge e) {
		Curve curve = e.getShapeCurve();

		if (curve == null) {
			// move the start point
			scaleVertex(e.getVStart());
		
			// move the end point
			scaleVertex(e.getVEnd());
		
		} else if (curve instanceof Circle) {
			// move the center point
			Vertex center = this.scaleVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
			verticesList.remove((Vertex) center);
			((Circle) e.getShapeCurve()).setCenter(center.getCoords());
			// move the start point
			Vertex start = this.scaleVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
			verticesList.remove((Vertex) start);
			((Circle) e.getShapeCurve()).setPStart(start.getCoords());
			// redo the circle
			((Circle) e.getShapeCurve()).makeAuxiliarPoints();
		} else if (curve instanceof Arc) {
			// move the center point
			Vertex center = this.scaleVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
			verticesList.remove((Vertex) center);
			((Arc) e.getShapeCurve()).setCenter(center.getCoords());
			// move the start point
			Vertex start = this.scaleVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
			verticesList.remove((Vertex) start);
			((Arc) e.getShapeCurve()).setStart(start.getCoords());
			// move the end point
			Vertex end = this.scaleVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
			verticesList.remove((Vertex) end);
			((Arc) e.getShapeCurve()).setEnd(end.getCoords());
			// redo the arc
			((Arc) e.getShapeCurve()).makeAuxiliarPoints();
		} else if (curve instanceof QuadraticCurve) {
			// move the control point
			Vertex control = this.scaleVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
			verticesList.remove((Vertex) control);
			((QuadraticCurve) e.getShapeCurve()).setControlPoint((control.getCoords()));
			// move the start point
			Vertex start = this.scaleVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
			verticesList.remove((Vertex) start);
			((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
			// move the end point
			Vertex end = this.scaleVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
			verticesList.remove((Vertex) end);
			((QuadraticCurve) e.getShapeCurve()).setPEnd(end.getCoords());
			// redo the quadratic curve
			((QuadraticCurve) e.getShapeCurve()).discrete();
		} else if (curve instanceof CubicCurve) {
			// move the control point 1
			Vertex control = this.scaleVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
			verticesList.remove((Vertex) control);
			((CubicCurve) e.getShapeCurve()).setCtrl1(control.getCoords());
			// move the control point 2
			Vertex control2 = this.scaleVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
			verticesList.remove((Vertex) control2);
			((CubicCurve) e.getShapeCurve()).setCtrl2(control2.getCoords());
			// move the start point
			Vertex start = this.scaleVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
			verticesList.remove((Vertex) start);
			((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
			// move the end point
			Vertex end = this.scaleVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
			verticesList.remove((Vertex) end);
			((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
			// redo the cubic curve
			((CubicCurve) e.getShapeCurve()).discrete();
		}		
	}

} // end
