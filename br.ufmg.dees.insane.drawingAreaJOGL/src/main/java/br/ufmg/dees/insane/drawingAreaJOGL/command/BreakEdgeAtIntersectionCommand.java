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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A command to break edges (at 2 edges' intersection).
 * @author Vilela, Carlos Henrique Belem & Silveira, Marco Túlio
 * @since 27 abr 2009
 * @last 2 march 2011
 */
public class BreakEdgeAtIntersectionCommand implements Command {

	private InternalInterface		intFrame;
	private ControllerJOGL			controller;
	private DrawingAreaJOGL			da;
	private ResourceBundle			bundle;
	private HalfEdgeDataStructure	dataStructure;
	private static final double errorTol = 0.001/*000*/;

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public BreakEdgeAtIntersectionCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getLocale());
		this.dataStructure = controller.getDataStructure();
	}

	/**
	 * The execute method.<br>
	 */
	public void execute() {
		boolean v = controller.getSelectedVerticesList().size() == 0;
		boolean e = controller.getSelectedEdgesList().size() == 2;
		boolean f = controller.getSelectedFacesList().size() == 0;
		
		da.removeAllCommands();

		if (v && e && f) {
			// getting the original edges and its faces (if they exist)
			Edge edge1 = controller.getSelectedEdgesList().get(0);
			Edge edge2 = controller.getSelectedEdgesList().get(1);
			ArrayList<Face> facesListE1 = dataStructure.getFacesWithTheEdge(edge1);
			ArrayList<Face> facesListE2 = dataStructure.getFacesWithTheEdge(edge2);
			
			if (intersects(edge1, edge2)) {
				// making the intersection point
				IPoint3d p = getIntersection(edge1, edge2);
				EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
				opMV.addVertex(p);
				Vertex vertex = dataStructure.getVertex(p);
				
				// removing the original edges
				EulerOperatorKE opKE = new EulerOperatorKE(dataStructure);
				opKE.removeEdge(dataStructure.getPlanarSubdivision(), edge1.getId());
				opKE.removeEdge(dataStructure.getPlanarSubdivision(), edge2.getId());
				
				// creating the new edges
				EulerOperatorME opME = new EulerOperatorME(dataStructure);
				opME.addEdge(edge1.getVStart(), vertex);
				Edge e1 = dataStructure.getEdgesList().getLast();
				opME.addEdge(vertex, edge1.getVEnd());
				Edge e2 = dataStructure.getEdgesList().getLast();
				opME.addEdge(edge2.getVStart(), vertex);
				Edge e3 = dataStructure.getEdgesList().getLast();
				opME.addEdge(vertex, edge2.getVEnd());
				Edge e4 = dataStructure.getEdgesList().getLast();
				
				// recreating the faces that use the broken edge 1 (if they exist)
				for (int j = 0; j < facesListE1.size(); j++) {
					
					// getting the original edges, without the divided edge
					ArrayList<Edge> eList = new ArrayList<Edge>();
					String id = facesListE1.get(j).getId();
					for (int k = 0; k < facesListE1.get(j).getLoopList().size(); k++) {
						for (int l = 0; l < facesListE1.get(j).getLoopList().get(k).getHalfEdgeList().size(); l++) {
							Edge edgeOld = facesListE1.get(j).getLoopList().get(k).getHalfEdgeList().get(l).getEdge();
							double edgeOldID = Double.parseDouble(edgeOld.getId().trim());
							double edgeID = Double.parseDouble(edge1.getId().trim());
							if (edgeOldID != edgeID) {
								eList.add(edgeOld);
							}
						}
					}

					// adding the new edges
					eList.add(e1);
					eList.add(e2);
					
					// recreating the old face
					LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
					heList = dataStructure.getHalfEdgesToFace(eList);
					EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
					opMF.addFace(heList);
					dataStructure.getFacesList().getLast().setIndex(id);
					
				} // end of "for j"
				
				// recreating the faces that use the broken edge 2 (if they exist)
				for (int j = 0; j < facesListE2.size(); j++) {
					
					// getting the original edges, without the divided edge
					ArrayList<Edge> eList = new ArrayList<Edge>();
					String id = facesListE2.get(j).getId();
					for (int k = 0; k < facesListE2.get(j).getLoopList().size(); k++) {
						for (int l = 0; l < facesListE2.get(j).getLoopList().get(k).getHalfEdgeList().size(); l++) {
							Edge edgeOld = facesListE2.get(j).getLoopList().get(k).getHalfEdgeList().get(l).getEdge();
							double edgeOldID = Double.parseDouble(edgeOld.getId().trim());
							double edgeID = Double.parseDouble(edge2.getId().trim());
							if (edgeOldID != edgeID) {
								eList.add(edgeOld);
							}
						}
					}

					// adding the new edges
					eList.add(e3);
					eList.add(e4);
					
					// recreating the old face
					LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
					heList = dataStructure.getHalfEdgesToFace(eList);
					EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
					opMF.addFace(heList);
					dataStructure.getFacesList().getLast().setIndex(id);
					
				} // end of "for j"
				
				da.recompose();
				da.display();
				controller.deSelectAll();
				
			} else {
				JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdBEAIMsg1"), "Ooops...", 1);
			}
		} else {
			JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdBEAIMsg2"), "Ooops...", 1);
		}

		da.setRightClickedCommand(new CancelCommandJOGL(intFrame));
		da.setCursor();
		da.setShape(null);
		da.setMovedCommand(new DoesNothingCommand());
	}

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

	/** Impossible to redo - not implemented. */
	public void redo() {
	}
	
	/** A method that checks if there is an intersection point of the two given edges.
	 * @param e1 the first edge
	 * @param e2 the second edge
	 * @return the result
	 */
	public boolean intersects(Edge e1, Edge e2) {
		boolean control = false;
		
		IPoint3d vS1 = e1.getVStart().getCoords();
		IPoint3d vE1 = e1.getVEnd().getCoords();
		IPoint3d vS2 = e2.getVStart().getCoords();
		IPoint3d vE2 = e2.getVEnd().getCoords();
		
		double[] r1 = new double[3];
		r1[0] = vE1.getX() - vS1.getX();
		r1[1] = vE1.getY() - vS1.getY();
		r1[2] = vE1.getZ() - vS1.getZ();
		IVector vec1 = new IVector(r1);
		
		double[] r2 = new double[3];
		r2[0] = vE2.getX() - vS2.getX();
		r2[1] = vE2.getY() - vS2.getY();
		r2[2] = vE2.getZ() - vS2.getZ();
		IVector vec2 = new IVector(r2);

		if (Math.abs(vec1.dot(vec2)) != (vec1.norm() * vec2.norm())) {
			control = true;
		}
		
		return control;
	}
	
	/** A method to get the intersection point of two edges.
	 * @param e1 the first edge
	 * @param e2 the second edge
	 * @return the intersection point
	 */
	public IPoint3d getIntersection(Edge e1, Edge e2) {
		double x = 0.0;
		double y = 0.0;
		double z = 0.0;
		
		IPoint3d vS1 = e1.getVStart().getCoords();
		IPoint3d vE1 = e1.getVEnd().getCoords();
		
		IPoint3d vS2 = e2.getVStart().getCoords();
		IPoint3d vE2 = e2.getVEnd().getCoords();
		
		double r1 = vE1.getX() - vS1.getX();
		double r2 = vE1.getY() - vS1.getY();
		double r3 = vE1.getZ() - vS1.getZ();
		
		double vec1 = Math.sqrt((Math.pow(r1, 2) + Math.pow(r2, 2) + Math.pow(r3, 2)));
		
//		System.out.println("r1 = " + r1);
//		System.out.println("r2 = " + r2);
//		System.out.println("r3 = " + r3);
		
		double r4 = vE2.getX() - vS2.getX();
		double r5 = vE2.getY() - vS2.getY();
		double r6 = vE2.getZ() - vS2.getZ();
		
		double vec2 = Math.sqrt((Math.pow(r4, 2) + Math.pow(r5, 2) + Math.pow(r6, 2)));
		
//		System.out.println("r4 = " + r4);
//		System.out.println("r5 = " + r5);
//		System.out.println("r6 = " + r6);
		
	/*	double t1 = 0.0;
		double t2 = 0.0;
		double t3 = 0.0;
		
		if (r1 != r4) {
			t1 = (vE2.getX() - vE1.getX()) / (r1 - r4);
		}
		
		if (r2 != r5) {
			t2 = (vE2.getY() - vE1.getY()) / (r2 - r5);
		}
		
		if (r3 != r6) {
			t3 = (vE2.getZ() - vE1.getZ()) / (r3 - r6);
		}*/
		
//		System.out.println("t1 = " + t1);
//		System.out.println("t2 = " + t2);
//		System.out.println("t3 = " + t3);
		
		/*if (0.0 <= Math.abs(t1) && Math.abs(t1) <= 1.0) {
			if (r1 != 0.0) {
				x = r1 * t1 + vE1.getX();
			} else if (r4 != 0.0) {
				x = r4 * t1 + vE1.getX();
			}
		}
		
		if (0.0 <= Math.abs(t2) && Math.abs(t2) <= 1.0) {
			if (r2 != 0.0) {
				y = r2 * t2 + vE1.getY();
			} else if (r5 != 0.0) {
				y = r5 * t2 + vE1.getY();
			}
		}
		
		if (0.0 <= Math.abs(t3) && Math.abs(t3) <= 1.0) {
			if (r3 != 0.0) {
				z = r3 * t3 + vE1.getZ();
			} else if (r6 != 0.0) {
				z = r6 * t3 + vE1.getZ();
			}
		}*/
		
		//XY
		double hxy2 = vec2*((vS2.getY()-vS1.getY())*r1 - (vS2.getX()-vS1.getX())*r2)/(r4*r2-r5*r1);
		double hxy1 = ((vS2.getX()-vS1.getX())*vec1/r1) + (r4*vec1*hxy2/(r1*vec2));
		
		double z1 = vS1.getZ() + hxy1*r3/vec1;
		double z2 = vS2.getZ() + hxy2*r6/vec2;
		
		//XZ
		
		double hxz2 = vec2*((vS2.getZ()-vS1.getZ())*r1 - (vS2.getX()-vS1.getX())*r3)/(r4*r3-r6*r1);
		double hxz1 = ((vS2.getX()-vS1.getX())*vec1/r1) + (r4*vec1*hxz2/(r1*vec2));
		
		double y1 = vS1.getY() + hxz1*r2/vec1;
		double y2 = vS2.getY() + hxz2*r5/vec2;
		
		//YZ
		
		double hyz2 = vec2*((vS2.getZ()-vS1.getZ())*r2 - (vS2.getY()-vS1.getY())*r3)/(r5*r3-r6*r2);
		double hyz1 = ((vS2.getY()-vS1.getY())*vec1/r2) + (r5*vec1*hyz2/(r2*vec2));
		
		double x1 = vS1.getX() + hyz1*r1/vec1;
		double x2 = vS2.getX() + hyz2*r4/vec2;
		
		if (Math.abs(Math.abs(z1) - Math.abs(z2)) < errorTol && (0 <= hxy1 && hxy1<= vec1) && (0 <= hxy2 && hxy2<= vec2)){
			x = vS1.getX() + hxy1*r1/vec1;
			y = vS1.getY() + hxy1*r2/vec1;	
			z = z1;

		}else if (Math.abs(Math.abs(y1) - Math.abs(y2)) < errorTol && (0 <= hxz1 && hxz1<= vec1) && (0 <= hxz2 && hxz2<= vec2)){ 

			x = vS1.getX() + hxz1*r1/vec1;
			y = y1;	
			z = vS1.getZ() + hxz1*r3/vec1;

		}else if (Math.abs(Math.abs(x1) - Math.abs(x2)) < errorTol && (0 <= hyz1 && hyz1<= vec1) && (0 <= hyz2 && hyz2<= vec2)){ 

			x = x1;
			y = vS1.getY() + hyz1*r2/vec1;	
			z = vS1.getZ() + hyz1*r3/vec1;

		}else{

			x = (((vS1.getY()-vS2.getY())*r4*r1) - (vS1.getX()*r2*r4) + (vS2.getX()*r5*r1))/(r5*r1-r2*r4);
			y = (vS1.getY()-(vS1.getX()*r2/r1))+(r2/r1)*x;

		}
		
//		System.out.println("x = " + x);
//		System.out.println("y = " + y);
//		System.out.println("z = " + z);
		
		IPoint3d point = new IPoint3d(x, y, z);
		
		return point;
	}

} // end of this class
