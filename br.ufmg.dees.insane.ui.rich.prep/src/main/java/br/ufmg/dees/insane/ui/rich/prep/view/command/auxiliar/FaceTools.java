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

package br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar;

import java.awt.Point;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.GeometricTransformation;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * This class contains static methods used to form faces.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 25/05/2007
 * @version 23/07/2007
 */
public class FaceTools {
	
//  ****************************************************************************
    
    /** Returns the half edges that will be form the face.
     * @param edgeList: a list of face's edges.
     */
	public static LinkedList<HalfEdge> getHalfEdgesToFace(ArrayList<Edge> edgeList)
	{
		// ETAPA 1:
		// Monta uma lista com os vértices, na sequência em que as arestas
		// foram selecionadas. O primeiro vertice eh o vStart da primeira
		// aresta.
		Vertex vFirst = null;
		Vertex vLast = null;
		Vertex vi, vf;
		ArrayList<Vertex> vertexList = new ArrayList<Vertex>();
		
		vFirst = edgeList.get(0).getVStart();
		vLast  = edgeList.get(0).getVEnd();
		
		vertexList.add(vFirst);

		for (int i=1; i<edgeList.size(); i++)
		{
			vi = edgeList.get(i).getVStart();
			vf = edgeList.get(i).getVEnd();
			
			if (vi.equals(vLast))
			{
				if(!vertexList.contains(vLast))
				{
					vertexList.add(vLast);
				}
				vertexList.add(vf);
				vFirst = vi;
				vLast = vf;
			}
			else if (vf.equals(vLast))
			{
				if(!vertexList.contains(vLast))
				{					
					vertexList.add(vLast);
				}
				vertexList.add(vi);
				vFirst = vf;
				vLast = vi;
			}
			else if (vi.equals(vFirst))
			{
				if(!vertexList.contains(vFirst))
				{					
					vertexList.add(vFirst);
				}
				vertexList.add(vf);
				vFirst = vi;
				vLast = vf;
			}
			else if (vf.equals(vFirst))
			{
				if(!vertexList.contains(vFirst))
				{					
					vertexList.add(vFirst);	
				}
				vertexList.add(vi);
				vFirst = vf;
				vLast = vi;
			}
		}// for
		
		if (vertexList.size() < edgeList.size()+1)
		{
			vertexList.add(vertexList.get(0));
		}

		//......................................................................
		// ETAPA 2:
		// Monta a lista de half edges que irão compor o Loop da face.
		// É calculado o produto vetorial para verificar o sentido
		// que as arestas foram selecionadas (horário ou anti-horário).
		HalfEdge heL, heR;
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		LinkedList<HalfEdge> heListTemp = new LinkedList<HalfEdge>();
		Vertex vI, vF;
		Edge edge;
		Vertex v1, v2, v3;
		double deter;
		
		v1 = vertexList.get(0);
		v2 = vertexList.get(1);
		v3 = vertexList.get(2);
		
		deter = ComputationalGeometry.crossProduct(v1,v2,v3);
		
		
		for (int i=0; i<vertexList.size()-1; i++)
		{
			vI 	 = vertexList.get(i);
			vF   = vertexList.get(i+1);
			for (int j=0; j<edgeList.size(); j++)
			{
				edge = edgeList.get(j);
				heL = edge.getLeftHalfEdge();
				heR = edge.getRightHalfEdge();
				if ( edge.getVStart().equals(vI) && edge.getVEnd().equals(vF) || edge.getVStart().equals(vF) && edge.getVEnd().equals(vI) )
				{
					if (deter >= 0)
					{
						if (heL.getVertex().equals(vI))
						{ heListTemp.add(heL); }
						else
						{ heListTemp.add(heR); }
					}
					else
					{
						if (heL.getVertex().equals(vI))
							{ heListTemp.add(heR); }
						else
							{ heListTemp.add(heL); }	
					}
				}
			}// end for j
		}// end for i
		
		if (deter >= 0)
		{
			heList = heListTemp;
		}
		else
		{
			Iterator itr = heListTemp.descendingIterator();
			while(itr.hasNext())
			{
				heList.add((HalfEdge)itr.next());
			}
		}
	
		return heList;
	}
	
//	**************************************************************************** 
    
    /** Return the point of the face's center. */
	public static Point getCenterFace(IView view, Face face)
	{
		Point centerFace = null;
		Loop loop = new Loop();
		loop = face.getLoopList().get(0);
		DrawingArea da = view.getDrawingArea();
		GeoPrepModel model = ((PrepGeoController)view.getController()).getModel();
		GeometricTransformation transform = ((PrepViewState)view.getViewState()).getGeoTransformViewState().getGeoTransform();
		
		if (model.getDataStructure().getFaceHalfEdges(face).size() > 1)
		{
			LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
			verticesList = model.getDataStructure().getVertexFromLoop(loop);
			double x=0;
			double y=0;
			double z=0;
			for(int i=0;i<verticesList.size();i++)
			{
				IMatrix matPt = new IMatrix(4,4);
				IMatrix matTransf = transform.getMatrix();
				matPt.setElement(0,0,((Vertex)verticesList.get(i)).getCoords().x);
				matPt.setElement(0,1,((Vertex)verticesList.get(i)).getCoords().y);
				matPt.setElement(0,2,((Vertex)verticesList.get(i)).getCoords().z);
				matPt.setElement(0,3,1);
				matPt.mul(matTransf);
				x+= matPt.getElement(0,0);
				y+= matPt.getElement(0,1);
				z+= matPt.getElement(0,2);
			}

			centerFace = da.getViewPoint(x/verticesList.size(),y/verticesList.size());
		}
		else
		{
			Edge edge = model.getDataStructure().getFaceEdges(face).get(0);
			Point pc = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getCenter());
			Point ps = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getPStart());
			centerFace = new Point( ((pc.x + ps.x)/ 2), ((pc.y + ps.y)/ 2) );
		}
		
		return centerFace;
	}
	
//  ****************************************************************************    
	
    /** Returns the list of polygons of a face. */
    public static ArrayList<Polygon> getFacePolygons(PrepView view, Face face)
	{
    	ArrayList<Polygon> polygonList = new ArrayList<Polygon>();
		LinkedList<Vertex> verticesLoop;
		GeoPrepModel model = ((PrepGeoController)view.getController()).getModel(); 
		Point p;
		Vertex v;
		Loop loop;
		Polygon shape;
		
		Iterator itr1 = face.getLoopList().iterator();
		while(itr1.hasNext())
		{
			loop = new Loop();
			loop =(Loop)itr1.next();

			
			if (loop.getHalfEdgeList().size() >= 3)
			{
				shape = new Polygon();
				verticesLoop = model.getDataStructure().getVertexFromLoop(loop);
				for(int j=0; j<verticesLoop.size(); j++)
				{
					v = verticesLoop.get(j);
					p = InquiryView.getPointTransformed(view, v.getCoords());
					shape.addPoint(p.x, p.y);
				}
				polygonList.add(shape);
			}
			else
			{
				Edge edge = loop.getHalfEdgeList().get(0).getEdge();
				Point pc = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getCenter());
				Point ps = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getPStart());

		    	int w = Math.abs(ps.x -pc.x) * 2;
		    	int h = w;

		    	shape = new Polygon();
				shape.addPoint(pc.x - w/2, pc.y - h/2);
				shape.addPoint(pc.x - w/2, pc.y + h/2);
				shape.addPoint(pc.x + w/2, pc.y + h/2);
				shape.addPoint(pc.x + w/2, pc.y - h/2);

				polygonList.add(shape);
			}
		}
		
		return polygonList;	
	}
    
//  ****************************************************************************    
	
//    /** Returns the circular polygon that forms a face. */
//    public static ArrayList<Polygon> getFaceCircularPolygon(Edge edge, PrepView view)
//	{
//    	ArrayList<Polygon> polygonList = new ArrayList<Polygon>();
//		
//		Point pc = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getCenter());
//		Point ps = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getPStart());
//
//    	int w = Math.abs(ps.x -pc.x) * 2;
//    	int h = w;
//
//    	Polygon shape = new Polygon();
//		shape.addPoint(pc.x - w/2, pc.y - h/2);
//		shape.addPoint(pc.x - w/2, pc.y + h/2);
//		shape.addPoint(pc.x + w/2, pc.y + h/2);
//		shape.addPoint(pc.x + w/2, pc.y - h/2);
//
//		polygonList.add(shape);
//
//		return polygonList;	
//	}    
    
    
//  ****************************************************************************    
	
    /** Returns the list of paths that forms a face. */
    public static ArrayList<GeneralPath> getFacePaths(PrepView view, Face face)
	{
    	ArrayList<GeneralPath> pathsList = new ArrayList<GeneralPath>();
		LinkedList<HalfEdge> halfEdgesLoop = new LinkedList<HalfEdge>();
		
		Loop loop;
		Edge edge;
		GeneralPath gPath;
		int heNext;
		
		Iterator itr1 = face.getLoopList().iterator();
		while(itr1.hasNext())
		{
			loop =(Loop)itr1.next();
			halfEdgesLoop = (LinkedList<HalfEdge>)loop.getHalfEdgeList();
	
			Point p0 = InquiryView.getPointTransformed(view,halfEdgesLoop.get(0).getVertex().getCoords());
			
			gPath = new GeneralPath();
			gPath.moveTo((float)p0.x, (float)p0.y);
			
            //==================================================================
			// Retirtar depois
			
			//DrawingArea da = view.getDrawingArea();
			//Point pp = null;
			//Point2D corr = null;
            //==================================================================

			for(int j=0; j<halfEdgesLoop.size(); j++)
			{
				//====================================================
				// retirar depois
				//corr = gPath.getCurrentPoint();
				//pp = new Point((int)corr.getX(), (int)corr.getY());
				//===================================================
				
				edge = halfEdgesLoop.get(j).getEdge();
				
				if (j == halfEdgesLoop.size()-1) { heNext = 0; } else { heNext = j+1; }
				Vertex nextV = halfEdgesLoop.get(heNext).getVertex();

				if (edge.getShapeCurve() instanceof QuadraticCurve) 
				{ 
					//System.out.println("gPath current= " + da.getWorldPoint(pp) + "  edge current: " + edge.getId() + "(quadratic) next vertex: " + nextV.getId());
					QuadraticCurve curve = (QuadraticCurve)edge.getShapeCurve();
					Point p1 = InquiryView.getPointTransformed(view,curve.getControlPoint());
					Point p2 = InquiryView.getPointTransformed(view,nextV.getCoords());
					gPath.quadTo((float)p1.x, (float)p1.y, (float)p2.x, (float)p2.y);
				}
				else if (edge.getShapeCurve() instanceof CubicCurve)
				{
					//System.out.println("gPath current= " + da.getWorldPoint(pp) + "  edge current: " + edge.getId() + "(cubic) next vertex: " + nextV.getId());
					CubicCurve curve = (CubicCurve)edge.getShapeCurve();
					Point p1 = InquiryView.getPointTransformed(view,curve.getControlPoint1());
					Point p2 = InquiryView.getPointTransformed(view,curve.getControlPoint2());
					Point p3 = InquiryView.getPointTransformed(view,nextV.getCoords());
					
					if (nextV.equals(edge.getRightHalfEdge().getVertex()))
					{ gPath.curveTo((float)p1.x, (float)p1.y, (float)p2.x, (float)p2.y, (float)p3.x, (float)p3.y); }
					else
					{ gPath.curveTo((float)p2.x, (float)p2.y, (float)p1.x, (float)p1.y, (float)p3.x, (float)p3.y); }
				}
				else if (edge.getShapeCurve() instanceof Arc)
				{
					//System.out.println("gPath current= " + da.getWorldPoint(pp) + "  edge current: " + edge.getId() + "(arc) next vertex: " + nextV.getId());
					Arc arcCurve = (Arc)edge.getShapeCurve();
					Point pc = InquiryView.getPointTransformed(view,arcCurve.getCenter());
					Point ps = InquiryView.getPointTransformed(view, arcCurve.getStart());
					Point pe = InquiryView.getPointTransformed(view, arcCurve.getEnd());
					Point ax = InquiryView.getPointTransformed(view, arcCurve.getAuxiliarPoint());
					
					Shape arcShape = ArcTools.getPreviousArcShape(pc, ps, pe, ax);
					gPath.append(arcShape, false);
				}
				else if (edge.getShapeCurve() instanceof Circle)
				{
					//System.out.println("gPath current= " + da.getWorldPoint(pp) + "  edge current: " + edge.getId() + "(circle) next vertex: " + nextV.getId());
					Point pc = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getCenter());
					Point ps = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getPStart());
			        double a = Math.pow((ps.getX() - pc.getX()),2);
			        double b = Math.pow((ps.getY() - pc.getY()),2);
			        double w = Math.sqrt(a+b) * 2;
			        double h = w;
			    	double x = pc.getX() - w/2;
			    	double y = pc.getY() - h/2;
					Shape circleShape = new Ellipse2D.Double(x,y,w,h);
					gPath.append(circleShape, false);
				}
				else
				{
					//System.out.println("gPath current= " + da.getWorldPoint(pp) + "  edge current: " + edge.getId() + "(line) next vertex: " + nextV.getId());
					Point p2 = InquiryView.getPointTransformed(view,nextV.getCoords());
					gPath.lineTo((float)p2.x, (float)p2.y);
				}  
			}
			pathsList.add(gPath);
			
			//corr = gPath.getCurrentPoint();
			//pp = new Point((int)corr.getX(), (int)corr.getY());
			//System.out.println("gPath current= " + da.getWorldPoint(pp));
			//System.out.println("--------------------------------------------");
		}

		return pathsList;	
	}
    
//  ****************************************************************************    
	
//    /** Returns the circular path that forms a face. */
//    public static ArrayList<GeneralPath> getFaceCircularPath(Edge edge, PrepView view)
//	{
//    	ArrayList<GeneralPath> pathsList = new ArrayList<GeneralPath>();
//		GeneralPath gPath;
//		
//		Point pc = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getCenter());
//		Point ps = InquiryView.getPointTransformed(view,((Circle)edge.getShapeCurve()).getPStart());
//
//        double a = Math.pow((ps.getX() - pc.getX()),2);
//        double b = Math.pow((ps.getY() - pc.getY()),2);
//        double w = Math.sqrt(a+b) * 2;
//        double h = w;
//    	double x = pc.getX() - w/2;
//    	double y = pc.getY() - h/2;
//    	
//		Shape circleShape = new Ellipse2D.Double(x,y,w,h);
//		
//		gPath = new GeneralPath();
//		gPath.append(circleShape, false);
//
//		pathsList.add(gPath);
//
//		return pathsList;	
//	} 
        
    
//	****************************************************************************  
}
