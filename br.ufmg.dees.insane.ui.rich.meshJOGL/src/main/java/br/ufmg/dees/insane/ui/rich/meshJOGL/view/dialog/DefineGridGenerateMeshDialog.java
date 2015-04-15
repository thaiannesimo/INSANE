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
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Date;
import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration.Boundary;
import br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration.SemiGrid;

/**
 * @author gabriel
 * 
 */
public class DefineGridGenerateMeshDialog extends JDialog implements ActionListener {


	/**
	 * @param parent 
	 * @param modal 
	 */
	public DefineGridGenerateMeshDialog(InternalInterfacePlaneMesh parent, boolean modal, double elementSize) {
		super(parent.getOwner(), modal);
		clearAll();
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.elementSize = elementSize;
		//this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		initComponents();
	}

	private static final long serialVersionUID = 1L;
	
	private double elementSize;

	// buttons
		private JRadioButton quad;
		private JRadioButton hex;
		private JButton okButton;
		private JButton closeButton;

		// panel
		private JPanel panelCenterDecision;


		private InternalInterfacePlaneMesh intFrame;
		private ControllerJOGL controller;
		private DrawingAreaJOGL da;
		//private ResourceBundle bundle;

		/**
		 * 
		 */
		public void initComponents() {
			Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
			this.setIconImage(ico);


			Dimension dim = new Dimension(300, 160);
			this.setSize(dim);
			this.setPreferredSize(dim);
			this.setMaximumSize(dim);
			this.setMinimumSize(dim);

			this.setResizable(false);
			this.setTitle("");
			this.setLocationRelativeTo(this.intFrame.getOwner());
			setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

			getContentPane().setLayout(null);

			// panel center decision
			panelCenterDecision = new JPanel();
			panelCenterDecision.setLayout(null);
			panelCenterDecision.setBorder(BorderFactory.createTitledBorder(null, "Refining algorithms", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
			panelCenterDecision.setBounds(5, 5, 275, 80);
			getContentPane().add(panelCenterDecision);

			// transfiniteMapping radio button
			quad = new JRadioButton();
			quad.setText("QUAD");
			quad.setFont(new Font("Arial", Font.PLAIN, 11));
			quad.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
			quad.addActionListener(new ActionListener() {

				public void actionPerformed(ActionEvent e) {
					if (quad.isSelected()) {
						quad.setSelected(true);
						hex.setSelected(false);							
					} else if (!hex.isSelected()) {
						quad.setSelected(true);
					}
				}
			});
			quad.setMargin(new Insets(0, 0, 0, 0));
			panelCenterDecision.add(quad);
			quad.setBounds(20, 20, 260, 20);

			// randomNodeGeneration radio button
			hex = new JRadioButton();
			hex.setText("HEX");
			hex.setFont(new Font("Arial", Font.PLAIN, 11));
			hex.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
			hex.setSelected(true);
			hex.addActionListener(new ActionListener() {

				public void actionPerformed(ActionEvent e) {
					if (hex.isSelected()) {
						hex.setSelected(true);							
						quad.setSelected(false);							
					} else if (!quad.isSelected()) {
						hex.setSelected(true);
					}
				}
			});
			hex.setMargin(new Insets(0, 0, 0, 0));
			panelCenterDecision.add(hex);
			hex.setBounds(20, 50, 260, 20);


			// ok button
			okButton = new JButton();
			okButton.setText("OK");
			okButton.setFont(new Font("Arial", Font.PLAIN, 11));
			getContentPane().add(okButton);
			okButton.setBounds(35, 90, 80, 25);		

			okButton.addActionListener(new ActionListener() {

				public void actionPerformed(ActionEvent event) {	

					intFrame.getView().getViewStateJOGL().getVertexVisualizable().setIsOn(false);
					controller.deSelectAll();
					
					double tStart = new Date().getTime();

					Boundary boundary = new Boundary(controller.getModel().getFacesList().getFirst(), controller.getModel());
					boundary.divideBoundary(elementSize);

					double tEnd = new Date().getTime();
					double executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("boundary: " + executionTime);

					tStart = new Date().getTime();

					SemiGrid nodes = new SemiGrid(elementSize, boundary, hex.isSelected());
					nodes.fillNodes();
					nodes.fillHEDS();
					
					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("cavendish: " + executionTime);

					tStart = new Date().getTime();
					
//					LinkedList<Vertex> inverted = new LinkedList<Vertex>();
//
//					int d = 0;
//					int r = nodes.getNewDataStructure().getVerticesList().size() - 1;
//
//					do {
//
//						nodes.getNewDataStructure().getVerticesList().get(d).setId("d" + inverted.size());
//						inverted.add(nodes.getNewDataStructure().getVerticesList().get(d));
//
//						if (d != r) {
//							
//							nodes.getNewDataStructure().getVerticesList().get(r).setId("r" + inverted.size());
//							inverted.add(nodes.getNewDataStructure().getVerticesList().get(r));
//
//						}
//
//						d++;
//						r += -1.0;
//
//					} while (r >= d);
					
					LinkedList<Vertex> inverted = new LinkedList<Vertex>();
					int i = nodes.getNewDataStructure().getVerticesList().size() - 1;
					do {
						inverted.add(nodes.getNewDataStructure().getVerticesList().get(i));
						i += -1;
					} while (i >= 0);
					
					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("invert: " + executionTime);

					tStart = new Date().getTime();

					double tol = elementSize * 0.000000001;
					Delaunay delaunay = new Delaunay(inverted);
					delaunay.setTolerance(tol);
					delaunay.compute();

					tEnd = new Date().getTime();
					executionTime = (tEnd - tStart) / 1000.0;
					System.out.println("delaunay: " + executionTime);

					tStart = new Date().getTime();

					for (int j = 0; j < delaunay.getTris().size(); j++) {
						if (!boundary.checkBoundary(delaunay.getTriBaricenter(j))) {
							delaunay.getTris().remove(j);
							j--;
						}
					}

					controller.setModel(delaunay.fillHalfEdge());


//
//					tEnd = new Date().getTime();
//					executionTime = (tEnd - tStart) / 1000.0;
//					System.out.println("invert: " + executionTime);
//
//					tStart = new Date().getTime();
//
//					Delaunay delaunay = new Delaunay(inverted);
//					delaunay.compute();
//
//					tEnd = new Date().getTime();
//					executionTime = (tEnd - tStart) / 1000.0;
//					System.out.println("delaunay: " + executionTime);
//
//					tStart = new Date().getTime();
//
//					for (int j = 0; j < delaunay.getTris().size(); j++) {
//						if (!boundary.checkBoundary(delaunay.getTriBaricenter(j))) {
//							delaunay.getTris().remove(j);
//							j--;
//						}
//					}
//					controller.setModel(delaunay.fillHalfEdge());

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
			});

			// close button
			closeButton = new JButton();
			closeButton.setText("Close");
			closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
			getContentPane().add(closeButton);
			closeButton.setBounds(180, 90, 80, 25);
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
			controller = null;
			da = null;
			//bundle = null;

		}

		/* 
		 * 
		 */
		public void actionPerformed(ActionEvent e) {
			// TODO Auto-generated method stub

		}

	}
