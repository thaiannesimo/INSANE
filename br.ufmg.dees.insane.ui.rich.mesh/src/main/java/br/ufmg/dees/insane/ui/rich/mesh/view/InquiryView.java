package br.ufmg.dees.insane.ui.rich.mesh.view;

import java.awt.Point;
import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.controller.PrepMeshController;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

public class InquiryView {
		
//  ****************************************************************************	
	
	/** Returns a string with the vertex coordinates. */
	public static String getCoordsStr(Vertex v, ResourceBundle bundle)
	{
		String strP3d = bundle.getString("cmdInquiry_msg1") + v.getId() + " ( " + v.getCoords().x + " , "
      		  + v.getCoords().y + " , " + v.getCoords().z + " )";
		return strP3d;
	}
	
//  ****************************************************************************	
	
	/** Returns a string with the edge's vertex coordinates. */
	public static String getEdgeInfo(Edge edge, ResourceBundle bundle)
	{
		String vS, vF, strEdge;
		double length;
		
		Vertex v1 = edge.getVStart();
		Vertex v2 = edge.getVEnd();
		vS = InquiryView.getCoordsStr(v1, bundle);
		vF = InquiryView.getCoordsStr(v2, bundle);
		length = v1.getCoords().distance(v2.getCoords());
		strEdge = bundle.getString("cmdInquiry_msg2") + edge.getId() +  
		          " [  " + vS + "  ,  " + vF + "  ]   " + bundle.getString("cmdInquiry_msg4") + length;
		return strEdge;
	}
	
//  ****************************************************************************	
	
	/** Returns a string with the face information. */
	public static String getFaceInfo(Face face, HalfEdgePrepModel modelHE, ResourceBundle bundle)
	{
		String msg;
		HalfEdge he;
		LinkedList<HalfEdge> heList = modelHE.getFaceHalfEdges(face);
		LinkedList<Loop> loopList = face.getLoopList();
		
		msg = bundle.getString("cmdInquiry_msg3") + face.getId();
		
    	for (int i=0; i<loopList.size(); i++)
    	{
    		msg += "  [  ";
        	for (int j=0; j<heList.size(); j++)
        	{
        		he = heList.get(j);
        		msg += "e" + he.getEdge().getId() + "  ";
        	}
        	msg += " |  ";
        	for (int j=0; j<heList.size(); j++)
        	{
        		he = heList.get(j);
        		msg += "v" + he.getVertex().getId() + "  ";
        	}
        	msg += "]";
    	}
    	
		return msg;
	}	
	
	
//  ****************************************************************************
	
	/** Transform a point 3d with the current transformation and returns 
	  * a point in the view.
	  */
	public static Point getPointTransformed(IView vs, IPoint3d p3d)
	{
    	double x, y;
    	MeshView view = (MeshView)vs;
    	PrepMeshController controller = (PrepMeshController)view.getController();
		DrawingArea da = view.getDrawingArea();
		IMatrix matPt = new IMatrix(1,4);
		IMatrix matTransf = controller.getCurrentTransform().getMatrix();
        matPt.setElement(0,0,p3d.x);
        matPt.setElement(0,1,p3d.y);
        matPt.setElement(0,2,p3d.z);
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
	public static IPoint3d getPoint3dTransformed(IView vs, IPoint3d p3d)
	{
    	double x, y, z;
    	MeshView view = (MeshView)vs;
    	PrepMeshController controller = (PrepMeshController)view.getController();
		IMatrix matPt = new IMatrix(1,4);
		IMatrix matTransf = controller.getCurrentTransform().getMatrix();
        matPt.setElement(0,0,p3d.x);
        matPt.setElement(0,1,p3d.y);
        matPt.setElement(0,2,p3d.z);
        matPt.setElement(0,3,1);
        matPt.mul(matTransf);  
        x = matPt.getElement(0,0);
        y = matPt.getElement(0,1);
        z = matPt.getElement(0,2);

        return  new IPoint3d(x,y,z); 
	}	
	
//  ****************************************************************************	
}// end of the class
