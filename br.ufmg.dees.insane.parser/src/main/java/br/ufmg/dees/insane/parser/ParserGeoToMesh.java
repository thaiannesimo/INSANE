/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */
package br.ufmg.dees.insane.parser;

import java.util.Iterator;
import java.util.LinkedList;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * This class represents a parser between GeoPrepModel and MeshPrepModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 31/10/2007
 * @version 31/10/2007
 */
public class ParserGeoToMesh {

//  ****************************************************************************	
	
	/** The default constructor. */
	public ParserGeoToMesh() {
	}
	
//  ****************************************************************************
	
	/** Returns a copy of GeoMeshModel's Planar Subdivision. */
	public HalfEdgeDataStructure copyDataStructure(GeoPrepModel geoModel)
	{
		// Making a new HalfEdge Data Structure
		HalfEdgeDataStructure newDataStructure = new HalfEdgeDataStructure();
		
		// Getting the Planar Subdivision from the Geometric Model.
		HalfEdgeDataStructure geoDataStructure = geoModel.getDataStructure();
		PlanarSubdivision geoPlnSub = geoDataStructure.getPlanarSubdivision();


		// Copying the vertex.
		for (int i=0; i<geoPlnSub.getVertexList().size(); i++)
		{
			Vertex vert = geoPlnSub.getVertexList().get(i);
			Vertex newV = new Vertex();
			newV.setId(vert.getId());
			newV.setCoords(vert.getCoords());
			
			// Adding each newV to the newPlanarSubdivision
			newDataStructure.addVertexInPSList(newV);
		}
		
		
		
		// Copying the edges.
		for (int i=0; i<geoPlnSub.getEdgeList().size(); i++)
		{
			Edge oldEd = geoPlnSub.getEdgeList().get(i);
			
			Edge newEdge = new Edge();
			
			newEdge.setId(oldEd.getId());
            newEdge.setVStart(newDataStructure.getVertex(oldEd.getVStart().getId()));
            newEdge.setVEnd(newDataStructure.getVertex(oldEd.getVEnd().getId()));
            
            if (oldEd.getShapeCurve() != null)
        	{ 
            	newEdge.setShapeCurve(copyCurve(oldEd, newEdge));
            }
            else
            { 
            	newEdge.setShapeCurve(null);
            }	

            // Making new HalfEdges
            HalfEdge heL = new HalfEdge();
            heL.setId("he" + newEdge.getId() + "L");
            heL.setEdge(newEdge);
            heL.setVertex(newEdge.getVStart());

            HalfEdge heR = new HalfEdge();
            heR.setId("he" + newEdge.getId() + "R");
            heR.setEdge(newEdge);
            heR.setVertex(newEdge.getVEnd());

            // Setting the each new HalfEdge to the new Edge
            newEdge.setLeftHalfEdge(heL);
            newEdge.setRightHalfEdge(heR);
            
            // Adding this edge to the newPlanarSubdivision
    		newDataStructure.addEdgeInPSList(newEdge);
            
    		//..................................................................
    		// Making a new face
            int nf = i+1;
    		Face newFace = new Face();
    		newFace.setIndex("E" + nf);
    		
    		
    		// Making a new loop
    		Loop newLoop = new Loop();
    		newLoop.setId("L0-E" + nf);
    		newLoop.setFace(newFace);
    		
    		
    		// Setting the newLoop to each HalfEdge
    		heL.setLoop(newLoop);
    		heR.setLoop(newLoop);
    		
    		
    		// Making a HalfEdge List
    		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    		heList.add(heL);
    		heList.add(heR);
    		
    		
    		// Setting HalfEdge List to the newLoop
    		newLoop.setHalfEdgeList(heList);
    		
    		// Making a loopList
    		LinkedList<Loop> loopList = new LinkedList<Loop>();
    		loopList.add(newLoop);
    		
    		// Setting the loopList to the newFace
    		newFace.setLoopList(loopList);
    		newFace.setValue("ELEMTYPE", "L2");    			

			// Adding this face to the newPlanarSubdivision
    		newDataStructure.addFaceInPSList(newFace);
		}
		
		
		// Copying the faces.
        LinkedList<HalfEdge> halfEdgesOldLoop;
        LinkedList<HalfEdge> newHalfEdgesList;
        LinkedList<Loop> newLoopList;
		
		for (int i=0; i<geoPlnSub.getFaceList().size(); i++)
		{
			Face oldFace = geoPlnSub.getFaceList().get(i);

			Face newFace = new Face();

            newLoopList = new LinkedList<Loop>();

            int nLoop = 0;
            Iterator<Loop> itr_loop = oldFace.getLoopList().iterator();
            while(itr_loop.hasNext())
            {
                Loop oldLoop = itr_loop.next();
                halfEdgesOldLoop = (LinkedList<HalfEdge>)oldLoop.getHalfEdgeList();

                newHalfEdgesList = new LinkedList<HalfEdge>();

                // Making the newHalfEdgesList
                for(int j=0; j < halfEdgesOldLoop.size(); j++)
                {
                	HalfEdge oldHe = halfEdgesOldLoop.get(j);
                	Edge newEdge = newDataStructure.getEdge(oldHe.getEdge().getId());

                	int pos = oldHe.getId().length() - 1;
                	if(oldHe.getId().charAt(pos) == 'L')
                	{
                		newHalfEdgesList.add(newEdge.getLeftHalfEdge());
                	}
                	else 
                	{
                		newHalfEdgesList.add(newEdge.getRightHalfEdge());
                	}
                }
                // Making the new loop
                Loop newLoop = new Loop();
                newLoop.setHalfEdgeList(newHalfEdgesList);
                newLoop.setFace(newFace);
                
                newLoop.setId("");

                // Setting the newLoop to each halfEdge
                for(int k=0; k < newHalfEdgesList.size(); k++)
                {
                	HalfEdge he = newHalfEdgesList.get(k);
                	he.setLoop(newLoop);
                }

                newLoopList.add(newLoop);
                
                nLoop++;
            }// end while
            
            
            // Setting the newLoopList to the newFace
            int nf = newDataStructure.getPlanarSubdivision().getFaceList().size();
			newFace.setIndex("E" + (nf+1));
            newFace.setLoopList(newLoopList);
            newFace.setValue("ELEMTYPE", "CLOSED");
            
            // Renaming the loops.
            for(int m=0; m < newLoopList.size(); m++)
            {
            	Loop lp = newLoopList.get(m);
            	lp.setId("L" + m + "-" + newFace.getId());
            }
            
            // Adding each newface to the newPlanarSubdivision
            newDataStructure.addFaceInPSList(newFace);
		}
		
		return newDataStructure;
	}


//  ****************************************************************************	
	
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
	
//  ****************************************************************************	
}
