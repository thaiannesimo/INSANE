package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.util.ArrayList;

/**
 * A class representing a Plane Surface Discontinuity.
 * @author Karla
 * @since October 2020
 * @see Insane GitLab GFEM_3D branch
 */
public class PlaneSurfaceDiscontinuityOnCentroid {
  
  private ArrayList<Node> vertices;
  private IVector normal;
  private String label;
  
  public PlaneSurfaceDiscontinuityOnCentroid() {
    
  }
  
  public PlaneSurfaceDiscontinuityOnCentroid(ArrayList<Node> vertices, IVector normal) {
    this.vertices = vertices;
    this.normal = normal;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public ArrayList<Node> getVertices() {
    return vertices;
  }

  public void setVertices(ArrayList<Node> vertices) {
    this.vertices = vertices;
  }
  
  public IVector getNormal() {
    return normal;
  }

  public void setNormal(IVector normal) {
    this.normal = normal;
  }

  public IPoint3d getCentroid() {
    
    double x = 0;
    double y = 0;
    double z = 0;
    
    for (int i = 0; i < vertices.size(); i++) {
      x += vertices.get(i).getX();
      y += vertices.get(i).getY();
      z += vertices.get(i).getZ();
    }
    
    x = x / vertices.size();
    y = y / vertices.size();
    z = z / vertices.size();
    
    IPoint3d centroide = new IPoint3d(x, y, z);
    
    return centroide;
  }
  
  public int pointAbove(IPoint3d planePoint, IPoint3d point) {
    int pointAbove = 0;
    
    double xPoint = point.getX();
    double yPoint = point.getY();
    double zPoint = point.getZ();
    
    double xPlane = planePoint.getX();
    double yPlane = planePoint.getY();
    double zPlane = planePoint.getZ();
    
    double distanciaX = (xPoint - xPlane);
    double distanciaY = (yPoint - yPlane);
    double distanciaZ = (zPoint - zPlane);
    
    IVector v = new IVector(3);
    v.setElement(0, distanciaX);
    v.setElement(1, distanciaY);
    v.setElement(2, distanciaZ);
    
    double tolerance = 1.0e-6;
    if (-tolerance <= v.dot(this.getNormal()) &&  v.dot(this.getNormal()) <= tolerance) {
      pointAbove = 1; // the point is on plane
    } else if (v.dot(this.getNormal()) > tolerance) {
      pointAbove = 1; // the point is above plane
    }
    
    
    /* double resultado = distanciaX*this.normal.getElement(0)+distanciaY*this.normal.getElement(1)+distanciaZ*this.normal.getElement(2);
   
    if(resultado>=0)
    {
      pointAbove = 1;
    }*/
    
    return pointAbove;
    
  }

}

