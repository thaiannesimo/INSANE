/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * This command makes a new MeshModel using a copy of Planar Subdivision 
 * from the Geometric Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 17/09/2007
 */

public class NewMeshModelCommand implements Command {

	private InternalInterfacePrep intFrame;
	private InsaneInterface frame;
	private MeshPrepModel meshModel;

//	*****************************************************************************
	/**
	 * This constructor receives frame.
	 */
	public NewMeshModelCommand(InternalInterfacePrep parent)
	{
		this.intFrame = parent;
	}
				
//	*****************************************************************************

	/**
	 * Makes the model
	 */
	public void execute()
	{		
		this.frame = (InsaneInterface)intFrame.getOwner();
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
		GeoPrepModel geoModel = intFrame.getController().getModel();
		
		// makes a new MeshPrepModel
		meshModel = new MeshPrepModel();
		this.copyDataStructure(geoModel.getDataStructure());
		meshModel.setIsModified(false);
		int n_mdl = ModelList.meshModelList.size() + 1;
		meshModel.setName(geoModel.getName() + "@M" + n_mdl);


		// makes the Intenal Interface Mesh
		InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
		newIntFrame.setMeshModel(meshModel);
		newIntFrame.setTitle(bundle.getString("gIntFrameMesh") + meshModel.getName() + " - v1");
		newIntFrame.setName("v1");

		meshModel.addObserver(newIntFrame);
		frame.addInternalFrame(newIntFrame);
		ModelList.meshModelList.add(meshModel);
		frame.getStatusBar().addText(bundle.getString("cmdNew_msg1") + meshModel.getName() + bundle.getString("cmdNew_msg2"));
	}
	
//	****************************************************************************
	
	/** Makes a copy of the Planar Subdivision from de Geometric Model to fill
	 * the Mesh Planar Subdivision. */
	private void copyDataStructure(HalfEdgeDataStructure geoDataStructure)
	{
		// Getting the Planar Subdivision from de Geometric Model.
		PlanarSubdivision geoPlnSub = geoDataStructure.getPlanarSubdivision();

		// Initializing the Euler Operators
		HalfEdgeDataStructure meshDataStructure = meshModel.getDataStructure();

	
		// Copy the vertex.
		for (int i=0; i<geoPlnSub.getVertexList().size(); i++)
		{
			Vertex vert = geoPlnSub.getVertexList().get(i);
			Vertex newV = (Vertex)vert.clone();
			meshDataStructure.addVertexInPSList(newV);
		}
		
		
		// Copy the edges.
		for (int i=0; i<geoPlnSub.getEdgeList().size(); i++)
		{
			Edge oldEd = geoPlnSub.getEdgeList().get(i);
			
			Edge newEdge = new Edge();
			
			newEdge.setId(oldEd.getId());
            newEdge.setVStart(meshDataStructure.getVertex(oldEd.getVStart().getId()));
            newEdge.setVEnd(meshDataStructure.getVertex(oldEd.getVEnd().getId()));
            
            if (oldEd.getShapeCurve() != null)
        		{ newEdge.setShapeCurve(this.copyCurve(oldEd, newEdge)); }
            else
            	{ newEdge.setShapeCurve(null); }	

            HalfEdge heL = new HalfEdge();
            heL.setId("he" + newEdge.getId() + "L");
            heL.setEdge(newEdge);
            heL.setVertex(newEdge.getVStart());

            HalfEdge heR = new HalfEdge();
            heR.setId("he" + newEdge.getId() + "R");
            heR.setEdge(newEdge);
            heR.setVertex(newEdge.getVEnd());

            newEdge.setLeftHalfEdge(heL);
            newEdge.setRightHalfEdge(heR);
            
			meshDataStructure.addEdgeInPSList(newEdge);
		}
		
		
		// Copy the faces.
        LinkedList<HalfEdge> halfEdgesLoop;
        LinkedList<HalfEdge> newHalfEdgesList;
        LinkedList<Loop> newLoopList;
		
		for (int i=0; i<geoPlnSub.getFaceList().size(); i++)
		{
			Face oldFace = geoPlnSub.getFaceList().get(i);
			
			Face newFace = new Face();

            newLoopList = new LinkedList<Loop>();

            Iterator<Loop> itr_loop = oldFace.getLoopList().iterator();
            while(itr_loop.hasNext())
            {
                Loop loop = itr_loop.next();
                halfEdgesLoop = (LinkedList<HalfEdge>)loop.getHalfEdgeList();

                newHalfEdgesList = new LinkedList<HalfEdge>();

                for(int j=0; j < halfEdgesLoop.size(); j++)
                {
                    HalfEdge he = halfEdgesLoop.get(j);
                    Edge newEdge = meshDataStructure.getEdge(he.getEdge().getId());

                    int pos = he.getId().length() - 1;
                    if(he.getId().charAt(pos) == 'L')
                    {
                    	newHalfEdgesList.add(newEdge.getLeftHalfEdge());
                    }
                    else 
                    {
                        newHalfEdgesList.add(newEdge.getRightHalfEdge());
                    }
                }
                Loop newLoop = new Loop();
                newLoop.setHalfEdgeList(newHalfEdgesList);
                newLoop.setFace(newFace);
                newLoop.setId(loop.getId());

                newLoopList.add(newLoop);
            }
            
			newFace.setIndex(oldFace.getId());
            newFace.setLoopList(newLoopList);
            
			meshDataStructure.addFaceInPSList(newFace);
		}
		
	}
	
//	****************************************************************************
	
	/** Returns a copy of the curve. */
	private Curve copyCurve(Edge oldEd, Edge newEdge)
	{
		Curve newCurve = null;
        Curve shapeCurve = oldEd.getShapeCurve();
    	
        IPoint3d p1 = newEdge.getVStart().getCoords();
    	IPoint3d p2 = newEdge.getVEnd().getCoords();
        
        if (shapeCurve instanceof QuadraticCurve)
        {
        	QuadraticCurve quadCurve = (QuadraticCurve)shapeCurve;
        	IPoint3d ctrl1 = (IPoint3d)quadCurve.getControlPoint().clone();
        	newCurve = new QuadraticCurve(p1, ctrl1, p2);
        }
        else if (shapeCurve instanceof CubicCurve)
        {
        	CubicCurve cubicCurve = (CubicCurve)shapeCurve;
        	IPoint3d ctrl1 = (IPoint3d)cubicCurve.getControlPoint1().clone();
        	IPoint3d ctrl2 = (IPoint3d)cubicCurve.getControlPoint2().clone();
        	newCurve = new CubicCurve(p1, ctrl1, ctrl2, p2);
        }
		else if (shapeCurve instanceof Arc)
		{
			Arc arcCurve = (Arc)shapeCurve;
			IPoint3d pcn = (IPoint3d)arcCurve.getCenter().clone();
			IPoint3d pax = (IPoint3d)arcCurve.getAuxiliarPoint().clone();
			newCurve = new Arc(pcn, p1, p2, pax);
		}
		else if (shapeCurve instanceof Circle)
		{
			Circle circle = (Circle)shapeCurve;
			IPoint3d pc = (IPoint3d)circle.getCenter().clone();
			newCurve = new Circle(pc, p1);
		}

		return newCurve;
	}

//	****************************************************************************

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

//	****************************************************************************

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

//	****************************************************************************	
	/**
	 * @param frame the frame to set
	 */
	public void setFrame(InsaneInterface frame)
	{
		this.frame = frame;
	}

//	*****************************************************************************
}


// Copy the edge list.

//OpEulerMVFS opMVFS = new OpEulerMVFS(meshDataStructure);
//OpEulerMEV opMEV = new OpEulerMEV(meshDataStructure);
//for (int i=0; i<geoPlnSub.getEdgeList().size(); i++)
//{
//	Edge edge = geoPlnSub.getEdgeList().get(i);
//	IPoint3d p1 = edge.getVStart().getCoords();
//	IPoint3d p2 = edge.getVEnd().getCoords();
//	
//	Vertex newV1 = opMVFS.makeVertex(p1);
//	Vertex newV2 = opMVFS.makeVertex(p2);
//	
//	opMEV.makeEdge(newV1, newV2, edge.getShapeCurve());
//}


// Making lists.
//LinkedList<Vertex> vertexList = new LinkedList<Vertex>();
//LinkedList<Edge> edgeList = new LinkedList<Edge>();
//LinkedList<Face> faceList = new LinkedList<Face>();

// Copy the vertex list.
//for (int i=0; i<oldPlnSub.getVertexList().size(); i++)
//{
//	Vertex oldV = oldPlnSub.getVertexList().get(i);
//	Vertex newV = (Vertex)oldV.clone();
//	vertexList.add(newV);
//}
//newPlnSub.setVertexList(vertexList);
//
//
//// Copy the edge list.
//for (int i=0; i<oldPlnSub.getEdgeList().size(); i++)
//{
//	Edge oldEd = oldPlnSub.getEdgeList().get(i);
//	Edge newEd = (Edge)oldEd.clone();
//	edgeList.add(newEd);
//}
//newPlnSub.setEdgeList(edgeList);


// Copy the face list.
//for (int i=0; i<oldPlnSub.getFaceList().size(); i++)
//{
//	Face oldFace = oldPlnSub.getFaceList().get(i);
//	Face newFace = (Face)oldFace.clone();
//	faceList.add(newFace);
//}
//newPlnSub.setFaceList(faceList);