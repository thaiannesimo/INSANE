package br.ufmg.dees.insane.ui.rich.prep.view;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

public class InquiryView {
		
//  ****************************************************************************	
	
	/** Returns a string with the vertex coordinates. */
	public static String getVertexInfo(Vertex v, ResourceBundle bundle)
	{
		String strP3d = bundle.getString("cmdInquiry_msg1") + v.getId() + " ( " + v.getCoords().getX() + " , "
      		  + v.getCoords().getY() + " , " + v.getCoords().getZ() + " )";
		return strP3d;
	}
	
//  ****************************************************************************	
	
	/** Returns a string with the coordinates of a 3d point. */
	public static String getCoordsStr(IPoint3d p3d)
	{
		String strP3d = "(" + p3d.getX() + " , " + p3d.getY() + " , " + p3d.getZ() + ")";
		return strP3d;
	}	
	
//  ****************************************************************************	
	
	/** Returns a string with the edge's vertex coordinates. */
	public static String getEdgeInfo(Edge edge, ResourceBundle bundle)
	{
		String vS, vF;
		String strEdge = "";
		String details = "";
		double length;
		
		Vertex v1 = edge.getVStart();
		Vertex v2 = edge.getVEnd();
		vS = InquiryView.getVertexInfo(v1, bundle);
		vF = InquiryView.getVertexInfo(v2, bundle);
		
		if (edge.getShapeCurve() instanceof QuadraticCurve)
		{
			//QuadraticCurve quadCurve = (QuadraticCurve)edge.getShapeCurve();
			details = bundle.getString("cmdInquiry_msg10");

		}
		else if (edge.getShapeCurve() instanceof CubicCurve)
		{
			//CubicCurve cubCurve = (CubicCurve)edge.getShapeCurve();
			details = bundle.getString("cmdInquiry_msg11");

		}
		else if (edge.getShapeCurve() instanceof Arc)
		{
			Arc arcCurve = (Arc)edge.getShapeCurve();
			details = bundle.getString("cmdInquiry_msg13") + 
			          bundle.getString("cmdInquiry_msg15") + InquiryView.getCoordsStr(arcCurve.getCenter()) + 
				      bundle.getString("cmdInquiry_msg7") + arcCurve.getRadius() + 
				      bundle.getString("cmdInquiry_msg8") + arcCurve.getAngStart() +
			          bundle.getString("cmdInquiry_msg9") + (arcCurve.getAngStart() + arcCurve.getAngArc());

		}
		else if (edge.getShapeCurve() instanceof Circle)
		{
			Circle circle = (Circle)edge.getShapeCurve();
			details =  bundle.getString("cmdInquiry_msg12") +
	                   bundle.getString("cmdInquiry_msg15") + InquiryView.getCoordsStr(circle.getCenter()) + 
				       bundle.getString("cmdInquiry_msg7") + circle.getRadius();

		}
		else
		{
			length = v1.getCoords().distance(v2.getCoords());
			details = bundle.getString("cmdInquiry_msg14") + bundle.getString("cmdInquiry_msg4") + length;

		}
		strEdge = bundle.getString("cmdInquiry_msg2") + edge.getId() +  
        " [  " + vS + "  ,  " + vF + "  ]   " + details;
		
		return strEdge;
	}
	
//  ****************************************************************************	
	
	/** Returns a string with the face information.
	 * @param face The face selected.
	 * @param dataStructure The HalfEdgeDataStructure.
	 * @param bundle The bundle.
	 * @return message.
	 */
	public static String getFaceInfo(Face face, HalfEdgeDataStructure dataStructure, ResourceBundle bundle)
	{
		LinkedList<HalfEdge> heList = dataStructure.getHalfEdgesFace(face);
		
		String msg = bundle.getString("cmdInquiry_msg3") + face.getId();

		ArrayList<String> incidence = new ArrayList<String>();
		if (face.getValues().containsKey("INCIDENCE")) {
			incidence = (ArrayList<String>) face.getValue("INCIDENCE");	
	    	msg += "  [  ";
	        for (int j = 0; j < incidence.size(); j++) {
	        	if (j >= heList.size()) {
	        		msg += " |  ";
	        	}
	        	msg += "v" + incidence.get(j) + "  ";
	        }
	        msg += "]";	
		} else {
			HalfEdge he;
			LinkedList<Loop> loopList = face.getLoopList();
			
	    	for (int i = 0; i < loopList.size(); i++) {
	    		msg += "  [  ";
	        	for (int j = 0; j < heList.size(); j++) {
	        		he = heList.get(j);
	        		msg += "e" + he.getEdge().getId() + "  ";
	        	}
	        	msg += " |  ";
	        	for (int j = 0; j < heList.size(); j++) {
	        		he = heList.get(j);
	        		msg += "v" + he.getVertex().getId() + "  ";
	        	}
	        	msg += "]";
	    	}
		}

		return msg;
	}	
	
//  ****************************************************************************	
	
	/** 
	 * Returns a string with the face information. 
	 * @param boundary The boundary to be investigate.
	 * @param bundle the current ResourceBundle.
	 * @return msg A message with information about the boundary.
	 */
	public static String getBondaryInfo(Boundary boundary, ResourceBundle bundle) {
		
		int nPoints = boundary.getVertexBoundary().size();
		String msg = "This boundary has " + nPoints + " vertex: | ";
		
		ArrayList<Vertex> vertexBondary = boundary.getVertexBoundary();
		
		for (int i = 0; i < vertexBondary.size(); i++) {
			msg += vertexBondary.get(i).getId() + " | ";
		}
		return msg;
	}
	
//  ****************************************************************************
	
	/** Transform a point 3d with the current transformation and returns 
	  * a point in the view.
	  */
	public static Point getPointTransformed(IView view, IPoint3d p3d)
	{
    	double x, y;
		DrawingArea da = view.getDrawingArea();
		IMatrix matPt = new IMatrix(1,4);
		
		IMatrix matTransf = ((PrepViewState)view.getViewState()).getGeoTransform().getMatrix();
		
        matPt.setElement(0,0,p3d.getX());
        matPt.setElement(0,1,p3d.getY());
        matPt.setElement(0,2,p3d.getZ());
        matPt.setElement(0,3,1);
        matPt.mul(matTransf);  
        x = matPt.getElement(0,0);
        y = matPt.getElement(0,1);
        return da.getViewPoint(x,y); 
	}
	
//  ****************************************************************************
	
	/** Transform a Point3d with the current transformation.
	 * @return Point3d.  
	  */
	public static IPoint3d getPoint3dTransformed(IView view, IPoint3d p3d)
	{
    	double x, y, z;
		IMatrix matPt = new IMatrix(1,4);
		
		IMatrix matTransf = ((PrepViewState)view.getViewState()).getGeoTransform().getMatrix();

        matPt.setElement(0,0,p3d.getX());
        matPt.setElement(0,1,p3d.getY());
        matPt.setElement(0,2,p3d.getZ());
        matPt.setElement(0,3,1);
        matPt.mul(matTransf);  
        x = matPt.getElement(0,0);
        y = matPt.getElement(0,1);
        z = matPt.getElement(0,2);

        return  new IPoint3d(x,y,z); 
	}	
	
//  ****************************************************************************	
}// end of the class
