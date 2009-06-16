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
package br.ufmg.dees.insane.ui.rich.crossSection.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscretizationVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**This is the dialog box for the DiscretizeCrossSectionCommand. 
 * @author Débora Cordeiro
 * @since 2008 
 */
public class DiscretizeCrossSectionDialog extends JDialog {

	//Variables declaration
	private static final long serialVersionUID = 1L;
	private ResourceBundle bundle;

	//fields
	private TextField fieldForX;
	private TextField fieldForY;
	private TextField fieldForZ;
	//labels
	private JLabel labelX;
	private JLabel labelY;
	private JLabel labelZ;
	//buttons
	private JButton okButton;
	private JButton cancelButton;

	private JPanel panel;
	private InternalInterfaceCrossSection intFrame;
	private ViewStateJOGL state;
		

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DiscretizeCrossSectionDialog(InternalInterfaceCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (ViewStateJOGL) ((IViewJOGL) intFrame.getView()).getViewStateJOGL();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
		initComponents();
	}
	
	/**
	 * The method initializes this dialog.
	 */
	private void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		this.setSize(new Dimension(250, 190));
		this.setPreferredSize(new Dimension(250, 190));
		this.setMaximumSize(new Dimension(250, 190));
		this.setMinimumSize(new Dimension(250, 190));

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgDCSTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDCSPPanel"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 230, 115);
		getContentPane().add(panel);

		//labels
		// x
		labelX = new JLabel();
		labelX.setText(bundle.getString("dlgDCSLLabelX"));
		labelX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelX);
		labelX.setBounds(10, 20, 100, 25);
		// y
		labelY = new JLabel();
		labelY.setText(bundle.getString("dlgDCSLLabelY"));
		labelY.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelY);
		labelY.setBounds(10, 50, 100, 25);
		// z
		labelZ = new JLabel();
		labelZ.setText(bundle.getString("dlgDCSLLabelZ"));
		labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelZ);
		labelZ.setBounds(10, 80, 100, 25);

		//fields
		fieldForX = new TextField();
		fieldForX.setText("10");
		fieldForX.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForX);
		fieldForX.setBounds(110, 20, 50, 25);

		fieldForY = new TextField();
		fieldForY.setText("10");
		fieldForY.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForY);
		fieldForY.setBounds(110, 50, 50, 25);

		fieldForZ = new TextField();
		fieldForZ.setText("1");
		fieldForZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(fieldForZ);
		fieldForZ.setBounds(110, 80, 50, 25);

		// OK button
		okButton = new JButton();

		okButton.setText(bundle.getString("dlgDCSBtnOk"));
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(30, 130, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				ArrayList<MaterialPoint> materialPointList = new ArrayList<MaterialPoint>();
				
				HalfEdgeDataStructure dataStructure = new HalfEdgeDataStructure();
				
				ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();
				
				CrossSectionGeometricModel crossSection = ((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSection();
				
				pointList = crossSection.getPointsList();			
						
				double maxX = ((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).calculeMaxX(pointList);
				double minX = ((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).calculeMinX(pointList);

				double deltaX = Math.abs(maxX - minX);

				int divX = Integer.parseInt(fieldForX.getText());

				double dx = deltaX / divX;

				double maxY = ((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).calculeMaxY(pointList);
				double minY = ((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).calculeMinY(pointList);

				double deltaY = Math.abs(maxY - minY);

				int divY = Integer.parseInt(fieldForY.getText());

				double dy = deltaY / divY;

				double dz = 1.0;

				
				for (int g = 0; g < crossSection.getDataStructure().getFacesList().size(); g++) {
				Face f = crossSection.getDataStructure().getFacesList().get(g);
				
				HashMap<Integer, ArrayList<IPoint3d>> map = crossSection.getPointsFromLoop(f);
				
				ArrayList<GeneralPath> gPs = new ArrayList<GeneralPath>();
				
				//a general path for each loop
			
				for (int m = 0; m < f.getLoopList().size(); m++) {
					GeneralPath gp = new GeneralPath();
					gp.moveTo(map.get(m).get(0).getX(), map.get(m).get(0).getY());
					
					for (int p = 1; p < map.get(m).size(); p++) {
						IPoint3d auxp = map.get(m).get(p);
						gp.lineTo(auxp.getX(), auxp.getY());
					}
					
					gp.closePath();
					
					//adds the gp at the gp's list
					gPs.add(gp);
				}
				
				double z = crossSection.getDataStructure().getFacesList().get(g).getLoopList().getFirst().getHalfEdgeList().get(0).getVertex().getCoords().getZ();
				
				LinkedList<Vertex> vList = new LinkedList<Vertex>();
				int auxIDVertex = 1;
				for (int i = 0; i <= divX; i++) {
					for (int j = 0; j <= divY; j++) {
						vList.add(new Vertex("" + (auxIDVertex), new IPoint3d(minX + dx * i, minY + dy * j, z)));
						auxIDVertex++;
					}
				}
				
				LinkedList<Edge> eList = new LinkedList<Edge>();
				int auxIDEdge = 1;
				for (int i = 0; i <= divX; i++) {
					
					eList.add(new Edge("" + (auxIDEdge), vList.get(divY * i) , vList.get((1) + divY * i)));
					System.out.println("Edge: " + auxIDEdge + "vi: " + vList.get(divY * i).getId() + "vf: " + vList.get((1) + divY * i).getId());
					
					for (int j = 1; j < divY; j++) {
						
						eList.add(new Edge("" + (auxIDEdge), vList.get(j + divY * i) , vList.get((j + 1) + divY * i)));
						System.out.println("Edge: " + auxIDEdge + "vi: " + vList.get(j + divY * i).getId() + "vf: " + vList.get((j + 1) + divY * i).getId());
						auxIDEdge++;
						
					}
				}
				
				for (int j = 0; j <= divY; j++) {
					for (int i = 0; i < divX; i++) {
						eList.add(new Edge("" + (auxIDEdge), vList.get(i + divX * j) , vList.get((i + 1) + divX * j)));
						auxIDEdge++;
					}
				}
				
				
				LinkedList<Face> fList = new LinkedList<Face>();
				int aux = 0;
				int aux2 = 0;
				for (int i = 0; i < divX; i++) {
					for (int j = 0; j < divY; j++) {
						MaterialPoint matPointP = new MaterialPoint();
						IPoint3d p = new IPoint3d(minX + dx / 2 + i * dx, minY + dy / 2 + j * dy, z);
						matPointP.setPoint(p);
						matPointP.setVolume(dx, dy, dz);
						
						//if control is false, p is not part of the face;
						boolean control = false;
						if (gPs.get(0).contains(p.getX(), p.getY())) {
							control = true;
							
							//checks if p is at one of the holes
							if (gPs.size() > 1) {
								for (int k = 1; k < gPs.size(); k++) {
									if (gPs.get(k).contains(p.getX(), p.getY())) {
										control = false;										
									}									
								}	
							}
							
						}
						
						if (control) {
							LinkedList<HalfEdge> halfEdgeList = new LinkedList<HalfEdge>();
											
								Edge e1 = eList.get(((divX + 1) * divY + i + divX * i));
								Edge e2 = eList.get(j + divY * (i + 1));
								Edge e3 = eList.get(((divX + 1) * divY + i + divX * i) + divX);
								Edge e4 = eList.get(j + divY * i);
								
								System.out.println("Edge 1: v: " + e1.getRightHalfEdge().getVertex().getId());
								System.out.println("Edge 2: v: " + e2.getRightHalfEdge().getVertex().getId());
								System.out.println("Edge 3: v: " + e3.getLeftHalfEdge().getVertex().getId());
								System.out.println("Edge 4: v: " + e4.getLeftHalfEdge().getVertex().getId());						

								halfEdgeList.add(e1.getRightHalfEdge());
								halfEdgeList.add(e2.getRightHalfEdge());
								halfEdgeList.add(e3.getLeftHalfEdge());
								halfEdgeList.add(e4.getLeftHalfEdge());
								
								GeneralPath gp = new GeneralPath();
								gp.moveTo(e1.getRightHalfEdge().getVertex().getCoords().getX(), e1.getRightHalfEdge().getVertex().getCoords().getY());
								gp.lineTo(e2.getRightHalfEdge().getVertex().getCoords().getX(), e2.getRightHalfEdge().getVertex().getCoords().getY());
								gp.lineTo(e3.getLeftHalfEdge().getVertex().getCoords().getX(), e3.getLeftHalfEdge().getVertex().getCoords().getY());
								gp.lineTo(e4.getLeftHalfEdge().getVertex().getCoords().getX(), e4.getLeftHalfEdge().getVertex().getCoords().getY());
								gp.closePath();
								
								if (!gp.contains(p.getX(), p.getY())) {
									 e1 = eList.get(((divX + 1) * divY + i + divX * i) + 1);
									 e2 = eList.get(j + divY * (i + 1) + 1);
									 e3 = eList.get(((divX + 1) * divY + i + divX * i) + divX + 1);
									 e4 = eList.get(j + divY * i + 1);
																	 
									 	System.out.println("!!!!!!");
										System.out.println("Edge 1: v: " + e1.getRightHalfEdge().getVertex().getId());
										System.out.println("Edge 2: v: " + e2.getRightHalfEdge().getVertex().getId());
										System.out.println("Edge 3: v: " + e3.getLeftHalfEdge().getVertex().getId());
										System.out.println("Edge 4: v: " + e4.getLeftHalfEdge().getVertex().getId());						
										
									e1.getValues().put("isIn", true);
									e2.getValues().put("isIn", true);
									e3.getValues().put("isIn", true);
									e4.getValues().put("isIn", true);
									
									e1.getRightHalfEdge().getVertex().getValues().put("isIn", true);
									e2.getRightHalfEdge().getVertex().getValues().put("isIn", true);
									e3.getLeftHalfEdge().getVertex().getValues().put("isIn", true);
									e4.getLeftHalfEdge().getVertex().getValues().put("isIn", true);
									
									halfEdgeList.add(e1.getRightHalfEdge());
									halfEdgeList.add(e2.getRightHalfEdge());
									halfEdgeList.add(e3.getLeftHalfEdge());
									halfEdgeList.add(e4.getLeftHalfEdge());
								}
								
								
																								
						Loop loop = new Loop();
						loop.setHalfEdgeList(halfEdgeList);
						Face face = new Face("" + (aux2 + 1), loop);
						
						fList.add(face);
										
						materialPointList.add(matPointP);
						matPointP.setMaterial(((Material) crossSection.getDataStructure().getFacesList().get(g).getValue("material")));
							
						aux2++;
						}
						
						aux++;
					}
				}				
				
				
				for (int i = 0; i < fList.size(); i++) {
					fList.get(i).setValue("material", ((Material) crossSection.getDataStructure().getFacesList().get(g).getValue("material")));
				}
				
				dataStructure.getFacesList().addAll(fList);
				
				LinkedList<Edge> edgesList = new LinkedList<Edge>();
				
				for (int i = 0; i < eList.size(); i++) {
					if (eList.get(i).getValues().get("isIn") != null) {
						edgesList.add(eList.get(i));
					}
				}
				
				LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
				
				for (int i = 0; i < eList.size(); i++) {
					if (vList.get(i).getValues().get("isIn") != null) {
						verticesList.add(vList.get(i));
					}
				}
				
				
				dataStructure.setVerticesList(verticesList);
				dataStructure.setEdgesList(edgesList);
				
				}
				
				
// 1a mudança
//				for (int g = 0; g < crossSection.getDataStructure().getFacesList().size(); g++) {
//				Face f = crossSection.getDataStructure().getFacesList().get(g);
//				
//				HashMap<Integer, ArrayList<IPoint3d>> map = crossSection.getPointsFromLoop(f);
//				
//				ArrayList<GeneralPath> gPs = new ArrayList<GeneralPath>();
//				
//				//a general path for each loop
//			
//				for (int m = 0; m < f.getLoopList().size(); m++) {
//					GeneralPath gp = new GeneralPath();
//					gp.moveTo(map.get(m).get(0).getX(), map.get(m).get(0).getY());
//					
//					for (int p = 1; p < map.get(m).size(); p++) {
//						IPoint3d auxp = map.get(m).get(p);
//						gp.lineTo(auxp.getX(), auxp.getY());
//					}
//					
//					gp.closePath();
//					
//					//adds the gp at the gp's list
//					gPs.add(gp);
//				}
//				
//				double z = crossSection.getDataStructure().getFacesList().get(g).getLoopList().getFirst().getHalfEdgeList().get(0).getVertex().getCoords().getZ();
//				
//				LinkedList<Vertex> vList = new LinkedList<Vertex>();
//				int auxID = 1;
//				for (int i = 0; i <= divX; i++) {
//					for (int j = 0; j <= divY; j++) {
//						vList.add(new Vertex("" + (auxID), new IPoint3d(minX + dx * i, minY + dy * j, z)));
//						auxID++;
//					}
//				}
//				
//				LinkedList<Face> fList = new LinkedList<Face>();
//				int aux = 0;
//				int aux2 = 0;
//				for (int i = 0; i < divX; i++) {
//					for (int j = 0; j < divY; j++) {
//						MaterialPoint matPointP = new MaterialPoint();
//						IPoint3d p = new IPoint3d(minX + dx / 2 + i * dx, minY + dy / 2 + j * dy, z);
//						matPointP.setPoint(p);
//						matPointP.setVolume(dx, dy, dz);
//						
//						//if control is false, p is not part of the face;
//						boolean control = false;
//						if (gPs.get(0).contains(p.getX(), p.getY())) {
//							control = true;
//							
//							//checks if p is at one of the holes
//							if (gPs.size() > 1) {
//								for (int k = 1; k < gPs.size(); k++) {
//									if (gPs.get(k).contains(p.getX(), p.getY())) {
//										control = false;										
//									}									
//								}	
//							}
//							
//						}
//						
//						if (control) {
//							LinkedList<HalfEdge> halfEdgeList = new LinkedList<HalfEdge>();
//							if (j == (divY - 1)) {
//								int aux3 = aux++;
//								Edge e1 = new Edge(vList.get(aux3), vList.get(aux3 + divY + 1));
//								Edge e2 = new Edge(vList.get(aux3 + divY + 1), vList.get(aux3 + divY + 2));
//								Edge e3 = new Edge(vList.get(aux3 + divY + 2), vList.get(aux3 + 1));
//								Edge e4 = new Edge(vList.get(aux3 + 1), vList.get(aux3));
//								
//								System.out.println("aux3: " + aux3);
//								System.out.println("" + (aux2 + 1));
//								System.out.println("(divY - 1)");
//								System.out.println("Edge 1: vS: " + e1.getVStart().getId() + " vE: " + e1.getVEnd().getId());
//								System.out.println("Edge 2: vS: " + e2.getVStart().getId() + " vE: " + e2.getVEnd().getId());
//								System.out.println("Edge 3: vS: " + e3.getVStart().getId() + " vE: " + e3.getVEnd().getId());
//								System.out.println("Edge 4: vS: " + e4.getVStart().getId() + " vE: " + e4.getVEnd().getId());						
//
//								halfEdgeList.add(e1.getRightHalfEdge());
//								halfEdgeList.add(e2.getRightHalfEdge());
//								halfEdgeList.add(e3.getRightHalfEdge());
//								halfEdgeList.add(e4.getRightHalfEdge());
//							} else {
//								Edge e1 = new Edge(vList.get(aux), vList.get(aux + divY + 1));
//								Edge e2 = new Edge(vList.get(aux + divY + 1), vList.get(aux + divY + 2));
//								Edge e3 = new Edge(vList.get(aux + divY + 2), vList.get(aux + 1));
//								Edge e4 = new Edge(vList.get(aux + 1), vList.get(aux));
//								
//								System.out.println("aux: " + aux);
//								System.out.println("" + (aux2 + 1));
//								System.out.println("Edge 1: vS: " + e1.getVStart().getId() + " vE: " + e1.getVEnd().getId());
//								System.out.println("Edge 2: vS: " + e2.getVStart().getId() + " vE: " + e2.getVEnd().getId());
//								System.out.println("Edge 3: vS: " + e3.getVStart().getId() + " vE: " + e3.getVEnd().getId());
//								System.out.println("Edge 4: vS: " + e4.getVStart().getId() + " vE: " + e4.getVEnd().getId());						
//
//													
//								halfEdgeList.add(e1.getRightHalfEdge());
//								halfEdgeList.add(e2.getRightHalfEdge());
//								halfEdgeList.add(e3.getRightHalfEdge());
//								halfEdgeList.add(e4.getRightHalfEdge());
//							}
//										
//						Loop loop = new Loop();
//						loop.setHalfEdgeList(halfEdgeList);
//						Face face = new Face("" + (aux2 + 1), loop);
//						fList.add(face);
//										
//						materialPointList.add(matPointP);
//						matPointP.setMaterial(((Material) crossSection.getDataStructure().getFacesList().get(g).getValue("material")));
//							
//						aux2++;
//						}
//						
//						aux++;
//					}
//				}				
//				
//				
//				for (int i = 0; i < fList.size(); i++) {
//					fList.get(i).setValue("material", ((Material) crossSection.getDataStructure().getFacesList().get(g).getValue("material")));
//				}
//				
//				dataStructure.getFacesList().addAll(fList);
//											
//				//dS.setVerticesList(eList);
//				//dS.setEdgesList(edgesList);
//				
//				}

				
//antiga
//				for (int g = 0; g < crossSection.getDataStructure().getFacesList().size(); g++) {
//					
//					Face f = crossSection.getDataStructure().getFacesList().get(g);
//					double z = crossSection.getDataStructure().getFacesList().get(g).getLoopList().getFirst().getHalfEdgeList().get(0).getVertex().getCoords().getZ();
//					
//					HashMap<Integer, ArrayList<IPoint3d>> map = crossSection.getPointsFromLoop(f);
//					
//					ArrayList<GeneralPath> gPs = new ArrayList<GeneralPath>();
//					
//					//a general path for each loop
//				
//					for (int m = 0; m < f.getLoopList().size(); m++) {
//						GeneralPath gp = new GeneralPath();
//						gp.moveTo(map.get(m).get(0).getX(), map.get(m).get(0).getY());
//						
//						for (int p = 1; p < map.get(m).size(); p++) {
//							IPoint3d aux = map.get(m).get(p);
//							gp.lineTo(aux.getX(), aux.getY());
//						}
//						
//						gp.closePath();
//						
//						//adds the gp at the gp's list
//						gPs.add(gp);
//					}
//					EulerOperatorMV mv = new EulerOperatorMV(dataStructure);
//					EulerOperatorMF mf = new EulerOperatorMF(dataStructure);
//						for (int i = 0; i < divX; i++) {
//							for (int j = 0; j < divY; j++) {
//
//								MaterialPoint matPointP = new MaterialPoint();
//								IPoint3d p = new IPoint3d(minX + dx / 2 + i * dx, minY + dy / 2 + j * dy, z);
//								matPointP.setPoint(p);
//								matPointP.setVolume(dx, dy, dz);
//								
//								//if control is false, p is not part of the face;
//								boolean control = false;
//								if (gPs.get(0).contains(p.getX(), p.getY())) {
//									control = true;
//									
//									//checks if p is at one of the holes
//									if (gPs.size() > 1) {
//										for (int k = 1; k < gPs.size(); k++) {
//											if (gPs.get(k).contains(p.getX(), p.getY())) {
//												control = false;										
//											}									
//										}	
//									}
//									
//								}
//															
//								if (control) {
//
//									materialPointList.add(matPointP);
//									matPointP.setMaterial(((Material) crossSection.getDataStructure().getFacesList().get(g).getValue("material")));
//									
//									// 1 face for each material point
//									IPoint3d p1 = new IPoint3d(minX + (i + 1) * dx, minY + (j + 1) * dy, z);
//									IPoint3d p2 = new IPoint3d(minX + (i + 1) * dx, minY + j * dy, z);
//									IPoint3d p3 = new IPoint3d(minX + i * dx, minY + j * dy, z);
//									IPoint3d p4 = new IPoint3d(minX + i * dx, minY + (j + 1) * dy, z);
//																	
//									mv.addVertex(p1);
//									mv.addVertex(p2);
//									mv.addVertex(p3);
//									mv.addVertex(p4);
//								
//									LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
//									verticesList.add(dataStructure.getVertex(p1));
//									verticesList.add(dataStructure.getVertex(p2));
//									verticesList.add(dataStructure.getVertex(p3));
//									verticesList.add(dataStructure.getVertex(p4));
//									
////									verticesList.add(new Vertex("", p1));
////									verticesList.add(new Vertex("", p2));
////									verticesList.add(new Vertex("", p3));
////									verticesList.add(new Vertex("", p4));
//									
//									mf.addFaceByVertices(verticesList);
//									dataStructure.getFacesList().get(dataStructure.getFacesList().size() - 1).setValue("material", ((Material) crossSection.getDataStructure().getFacesList().get(g).getValue("material")));
//									
//							}
//						}
//						
//					}
//				}
										
				DiscreteCrossSectionModel dCS = new DiscreteCrossSectionModel();
				dCS.getDg().setMaterialPoints(materialPointList);
				dCS.setDiscreteDataStructure(dataStructure);
				dCS.getMap().put("Points", pointList);
				InternalInterfaceDiscreteCrossSection discreteIntFrame = new InternalInterfaceDiscreteCrossSection();
												
				((IViewJOGL) discreteIntFrame.getView()).getViewStateJOGL().setLimits(((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits());
						
				discreteIntFrame.setModel(dCS);
				//Setting the HashMap... 
				((DiscretizationVisualizable) ((DiscreteCrossSectionController) ((IViewJOGL) discreteIntFrame.getView()).getControllerJOGL()).getDiscretizationComposer().getVisualizable()).setColorBodyList(((FaceVisualizable) ((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().getVisualizable()).getColorBodyList());
				//Setting the line color...
				((DiscretizationVisualizable) ((DiscreteCrossSectionController) ((IViewJOGL) discreteIntFrame.getView()).getControllerJOGL()).getDiscretizationComposer().getVisualizable()).setColorLine(((EdgeVisualizable) ((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().getVisualizable()).getColor());
				
				((IViewJOGL) discreteIntFrame.getView()).getViewStateJOGL().setLimitsHasChanged(true);
				((IViewJOGL) discreteIntFrame.getView()).getDrawingAreaJOGL().recompose();
 				
				close();
				
				intFrame.getOwner().addInternalFrame(discreteIntFrame);
				
			}
		});

		// Cancel button
		cancelButton = new JButton();
		cancelButton.setText(bundle.getString("dlgDCSBtnCancel"));
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(cancelButton);
		cancelButton.setBounds(140, 130, 80, 25);
		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

	} //end of initComponents
	
	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/**
	 * @return the state
	 */
	public ViewStateJOGL getState() {
		return state;
	}

	/**
	 * @param state the state to set
	 */
	public void setState(ViewStateJOGL state) {
		this.state = state;
	}

}
