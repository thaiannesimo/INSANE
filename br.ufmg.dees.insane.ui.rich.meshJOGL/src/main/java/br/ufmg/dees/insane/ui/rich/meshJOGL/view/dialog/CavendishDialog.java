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
package br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.Date;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.RemoveEdge;
import br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration.Boundary;
import br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration.Cavendish;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author gabriel
 * 
 */
public class CavendishDialog extends JDialog implements ActionListener {


	/**
	 * @param parent
	 * @param modal
	 */
	public CavendishDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		clearAll();
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		initComponents();
	}

	private static final long serialVersionUID = 1L;

	// labels
	private JLabel label1;
	private JLabel label2;

	// fields
	private DecimalField fieldElementSize;

	// buttons
	private JButton okButton;
	private JButton closeButton;

	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	private ResourceBundle bundle;
	private double elementSize;

	/**
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(300, 175);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Random Node Generation");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// label 1
		label1 = new JLabel();
		label1.setText("Average element size: ");
		label1.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label1);
		label1.setBounds(20, 30, 150, 25);

		//		// label 2
		//		label2 = new JLabel();
		//		label2.setText(bundle.getString("dlgIsoMapping_msg2"));
		//		label2.setFont(new Font("Arial", Font.PLAIN, 11));
		//		getContentPane().add(label2);
		//		label2.setBounds(225, 30, 50, 25);

		// field number of divisions
		fieldElementSize = new DecimalField();
		fieldElementSize.setText("0");
		fieldElementSize.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(fieldElementSize);
		fieldElementSize.setBounds(120, 55, 100, 25);
		fieldElementSize.addFocusListener(new FocusListener() {

			public void focusGained(FocusEvent e) {
				fieldElementSize.setSelectionStart(0);
				fieldElementSize.setSelectionEnd(fieldElementSize.getText().length());
			}

			public void focusLost(FocusEvent e) {
				// TODO Auto-generated method stub
			}

		});

		// ok button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(35, 105, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				boolean ok = true;
				try {
					elementSize = Double.parseDouble(fieldElementSize.getText());
				} catch (Exception e) {
					elementSize = 0;
					ok = false;
				}

				if (ok) {


					double tStart = new Date().getTime();
					
					Boundary boundary = new Boundary(controller.getModel().getFacesList().getFirst(), controller.getModel());					
					boundary.divideBoundary(elementSize);
					
					double tEnd = new Date().getTime();
					double executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("boundary: " + executionTime);
					
					tStart = new Date().getTime();

					Cavendish cavendish = new Cavendish(elementSize, boundary);
					cavendish.fillNodes();
					cavendish.fillHEDS();
					
					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("cavendish: " + executionTime);
					
					tStart = new Date().getTime();
					
					LinkedList<Vertex> inverted = new LinkedList<Vertex>();
					int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
					do {
						inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
						i += -1;
					} while (i >= 0);
					
					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("invert: " + executionTime);
					
					tStart = new Date().getTime();
					
					Delaunay delaunay = new Delaunay(inverted);
					delaunay.compute();					
					
					
					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("delaunay: " + executionTime);
					
					tStart = new Date().getTime();

					
//					for (int j = 0; j < controller.getModel().getEdgesList().size(); j++) {
//						double x = (controller.getModel().getEdgesList().get(j).getVStart().getCoords().getX() + controller.getModel().getEdgesList().get(j).getVEnd().getCoords().getX()) / 2;
//						double y = (controller.getModel().getEdgesList().get(j).getVStart().getCoords().getY() + controller.getModel().getEdgesList().get(j).getVEnd().getCoords().getY()) / 2;
//						IPoint3d aux = new IPoint3d(x, y);
//						if (!aux.isPointInPolygon(boundary.getNewNodes())) {							
//							RemoveEdge opKE = new RemoveEdge(controller.getModel());
//							opKE.removeEdge(controller.getModel().getEdgesList().get(j).getId());
//						}
//					}
					
					for (int j = 0; j < delaunay.getTris().size(); j++) {
						if (!delaunay.getTriBaricenter(j).isPointInPolygon(boundary.getNewNodes())) {
							delaunay.getTris().remove(j);
						}
					}					
					controller.setModel(delaunay.fillHalfEdge());

//					for (int j = 0; j < controller.getModel().getFacesList().size(); j++) {				
//						
//						
//						IPoint3d aux;
//						
//						Edge edge1 = controller.getModel().getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(0).getEdge();
//						Edge edge2 = controller.getModel().getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(1).getEdge();
//						Edge edge3 = controller.getModel().getFacesList().get(j).getLoopList().getFirst().getHalfEdgeList().get(2).getEdge();
//						
//						aux = new IPoint3d((edge1.getVStart().getCoords().getX() + edge1.getVEnd().getCoords().getX()) / 2,
//								(edge1.getVStart().getCoords().getY() + edge1.getVEnd().getCoords().getY()) / 2,
//								(edge1.getVStart().getCoords().getY() + edge1.getVEnd().getCoords().getY()) / 2);
//						
//						if (!aux.isPointInPolygon(boundary.getNewNodes())) {
//							RemoveEdge opKE = new RemoveEdge(controller.getModel());
//							opKE.removeEdge(edge1.getId());
//						}
//						
//						aux = new IPoint3d((edge2.getVStart().getCoords().getX() + edge2.getVEnd().getCoords().getX()) / 2,
//								(edge2.getVStart().getCoords().getY() + edge2.getVEnd().getCoords().getY()) / 2,
//								(edge2.getVStart().getCoords().getY() + edge2.getVEnd().getCoords().getY()) / 2);
//						
//						if (!aux.isPointInPolygon(boundary.getNewNodes())) {
//							RemoveEdge opKE = new RemoveEdge(controller.getModel());
//							opKE.removeEdge(edge2.getId());
//						}
//						
//						aux = new IPoint3d((edge3.getVStart().getCoords().getX() + edge3.getVEnd().getCoords().getX()) / 2,
//								(edge3.getVStart().getCoords().getY() + edge3.getVEnd().getCoords().getY()) / 2,
//								(edge3.getVStart().getCoords().getY() + edge3.getVEnd().getCoords().getY()) / 2);
//						
//						if (!aux.isPointInPolygon(boundary.getNewNodes())) {
//							RemoveEdge opKE = new RemoveEdge(controller.getModel());
//							opKE.removeEdge(edge3.getId());
//						}
//					}

					
					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("remove: " + executionTime);
					
					intFrame.getView().getViewStateJOGL().getEdgeVisualizable().setMarkOn(false);
					controller.deSelectAll();
					da.recompose();
					da.display();
					clearAll();
					close();
				}

			}
		});

		// close button
		closeButton = new JButton();
		closeButton.setText(bundle.getString("dlgClose"));
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(180, 105, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				close();
			}
		});

	}

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/**
	 * Clears the initial variables.
	 */
	private void clearAll() {
		intFrame = null;
		dataStructure = null;
		controller = null;
		da = null;
		bundle = null;
		elementSize = 0;

	}

	/* 
	 * 
	 */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub

	}

}
