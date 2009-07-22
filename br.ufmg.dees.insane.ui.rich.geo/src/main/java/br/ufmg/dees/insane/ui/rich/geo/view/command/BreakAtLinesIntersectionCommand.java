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
package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This command breaks at intersection of two lines.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 05/03/2007
 * @version 17/01/2008
 */
public class BreakAtLinesIntersectionCommand implements Command, Cloneable {

	private final InternalInterfaceGeo	intFrame;
	private InsaneInterface				frame;
	private GeoPrepController			controller;
	private ArrayList<Object>			selected	= new ArrayList<Object>();
	private ArrayList<Edge>				newEdgeList;
	private HalfEdgeDataStructure		dataStructure;
	@SuppressWarnings("unused")
	private Edge						oldEdge, edge1, edge2;
	private Vertex						newVertex;
	private ResourceBundle				bundle;
	private int 						plane = 1; // XY

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public BreakAtLinesIntersectionCommand(InternalInterfaceGeo parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void execute() {
		String msg = "";
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.controller = (GeoPrepController) this.intFrame.getView().getController();
		this.dataStructure = (this.intFrame.getModel()).getDataStructure();
		this.selected = controller.getSelection();
		this.newEdgeList = new ArrayList<Edge>();
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

		if ((selected.size() == 2) && (selected.get(0) instanceof Edge) && (selected.get(1) instanceof Edge)) {
			edge1 = (Edge) selected.get(0);
			edge2 = (Edge) selected.get(1);

			if ((edge1.getShapeCurve() == null) && (edge2.getShapeCurve() == null)) {
				IPoint3d[] pointsOnPlane1 = getPointsOnEdgePlane(edge1);
				IPoint3d[] pointsOnPlane2 = getPointsOnEdgePlane(edge2);
				IPoint3d p3d = getIntersectionPoint(pointsOnPlane1, pointsOnPlane2);

				if (p3d != null) {
					OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
					newVertex = opMVFS.makeVertex(p3d);
					
					this.breakAtIntersection(edge1, newVertex);
					this.breakAtIntersection(edge2, newVertex);
		
					dataStructure.getEdgesList().remove(edge1);
					dataStructure.getEdgesList().remove(edge2);
					
					msg = bundle.getString("cmdBreak_msg3") + InquiryView.getCoordsStr(p3d);
					frame.getStatusBar().addText(msg);
					controller.renumElements();
					controller.getModel().update();
					
					frame.addToUndo((Command) this.clone());
					
					SelectClearCommand cmd = new SelectClearCommand(intFrame);
					cmd.execute();
				} else {
					msg = bundle.getString("cmdBreak_msg7");
					frame.getStatusBar().addText(msg);
				}
			} else {
				msg = bundle.getString("cmdBreak_msg5");
				frame.getStatusBar().addText(msg);
				JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			}
		} else {
			msg = bundle.getString("cmdBreak_msg0");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
	}
	

// ****************************************************************************

	/** 
	 * Break de edge at vertex intersection.
	 * @param edge The edge
	 * @param vn The the vertex
	 */
	private void breakAtIntersection(Edge edge, Vertex vn) {
		Vertex eV1, eV2;

		eV1 = edge.getVStart();
		eV2 = edge.getVEnd();

		OpEulerME opMEV = new OpEulerME(dataStructure);
		Edge newEdge1 = opMEV.makeEdge(eV1, vn);
		if (opMEV.isNewEdge()) {
			newEdgeList.add(newEdge1);
		}

		Edge newEdge2 = opMEV.makeEdge(vn, eV2);
		if (opMEV.isNewEdge()) {
			newEdgeList.add(newEdge2);
		}
	}
		
// ****************************************************************************

	/**
	 * Returns the edge's end points at the edge's plane.
	 * @param edge The edge
	 * @return endPoints
	 */
	private IPoint3d[] getPointsOnEdgePlane(Edge edge) {
		
		IPoint3d pS = edge.getVStart().getCoords();
		IPoint3d pE = edge.getVEnd().getCoords();
		IPoint3d p1 = null;
		IPoint3d p2 = null;
		
		double aDeltaX = pE.getX() - pS.getX();
		double aDeltaY = pE.getY() - pS.getY();
		double aDeltaZ = pE.getZ() - pS.getZ();
		
		if (aDeltaZ == 0) { // XY plane
			p1 = new IPoint3d(pS.getX(), pS.getY(), 0);
			p2 = new IPoint3d(pE.getX(), pE.getY(), 0);
			plane = 1;
		} else if (aDeltaY == 0) { // XZ plane
			p1 = new IPoint3d(pS.getX(), -pS.getZ(), 0);
			p2 = new IPoint3d(pE.getX(), -pE.getZ(), 0);
			plane = 2;
		} else if (aDeltaX == 0) { // YZ plane
			p1 = new IPoint3d(pS.getY(), pS.getZ(), 0);
			p2 = new IPoint3d(pE.getY(), pE.getZ(), 0);
			plane = 3;
		}
		
		IPoint3d[] endPoints = new IPoint3d[2];
		endPoints[0] = p1;
		endPoints[1] = p2;
		
		return endPoints;
	}
		
//		IPoint3d p0b = edgeB.getVStart().getCoords();
//		IPoint3d p1b = edgeB.getVEnd().getCoords();
//		
//		
//		double bDeltaX = p1b.getX() - p0b.getX();
//		double bDeltaY = p1b.getY() - p0b.getY();
//		double bDeltaZ = p1b.getZ() - p0b.getZ();
//
//		double t1 = (p0a.getX() - p0b.getX()) / (bDeltaX - aDeltaX);
//		double t2 = (p0a.getY() - p0b.getY()) / (bDeltaY - aDeltaY);
//		double t3 = (p0a.getZ() - p0b.getZ()) / (bDeltaZ - aDeltaZ);
//		
//		IPoint3d pInter = null;
//		if ((t1 == t2) && (t2 == t3)) {
//			double t = t1;
//			double x = p0a.getX() + aDeltaX * t;
//			double y = p0a.getY() + aDeltaY * t;
//			double z = p0a.getZ() + aDeltaZ * t;
//			pInter = new IPoint3d(x, y, z);
//		}


// ****************************************************************************

	/** 
	 * Returns the intersection point of two edges.
	 * @param endPoints1 The IPoint3d[]
	 * @param endPoints2 The IPoint3d[]
	 * @return Point2D
	 */
	private IPoint3d getIntersectionPoint(IPoint3d[] endPoints1, IPoint3d[] endPoints2) {
		double denom, numerA, numerB;
		double ua = 0.0;
		double ub = 0.0;
		IPoint3d p3d = null;
		IPoint3d pe1S = endPoints1[0];
		IPoint3d pe1E = endPoints1[1];
		IPoint3d pe2S = endPoints2[0];
		IPoint3d pe2E = endPoints2[1];
		
		if ((pe1S != null) && (pe1E != null) && (pe2S != null) && (pe2E != null)) {
			denom = ((pe2E.getY() - pe2S.getY()) * (pe1E.getX() - pe1S.getX())) - ((pe2E.getX() - pe2S.getX()) * (pe1E.getY() - pe1S.getY()));
			numerA = ((pe2E.getX() - pe2S.getX()) * (pe1S.getY() - pe2S.getY())) - ((pe2E.getY() - pe2S.getY()) * (pe1S.getX() - pe2S.getX()));
			numerB = ((pe1E.getX() - pe1S.getX()) * (pe1S.getY() - pe2S.getY())) - ((pe1E.getY() - pe1S.getY()) * (pe1S.getX() - pe2S.getX()));

			if (denom == 0.0) {
				// {"cmdBreak_msg1", "The selected edges are parallel."},
				String msg = bundle.getString("cmdBreak_msg1");
				frame.getStatusBar().addText(msg);
				JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
				return null;
			} else {
				ua = numerA / denom;
				ub = numerB / denom;
			}

			if ((ua == 0.0) || (ub == 0.0)) {
				// {"cmdBreak_msg2", "The selected edges are on the same position."},
				String msg = bundle.getString("cmdBreak_msg2");
				frame.getStatusBar().addText(msg);
				JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
				return null;
			} else {
				double c1 = pe1S.getX() + ua * (pe1E.getX() - pe1S.getX());
				double c2 = pe1S.getY() + ua * (pe1E.getY() - pe1S.getY());
				
				if (plane == 1) { // XY
					p3d = new IPoint3d(c1, c2, pe1S.getZ());
				} else if (plane == 2) { // XZ
					p3d = new IPoint3d(c1, pe1S.getY(), c2);
				} else if (plane == 3) { // YZ
					p3d = new IPoint3d(pe1S.getX(), c1, c2);
				}
			}
		} else {
			System.out.println("BreakAtLinesIntersectionCommand > ERROR: This should never happen!");
		}

		return p3d;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void undo() {
		dataStructure.getEdgesList().add(edge1);
		dataStructure.getEdgesList().add(edge2);
		
		for (int i = 0; i < newEdgeList.size(); i++) {
			dataStructure.getEdgesList().remove(newEdgeList.get(i));
		}

		dataStructure.getVerticesList().remove(newVertex);
		controller.renumElements();
		controller.getModel().update();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void redo() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Object clone() {
		try {
			BreakAtLinesIntersectionCommand cmd = (BreakAtLinesIntersectionCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// ****************************************************************************
}
