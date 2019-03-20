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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a shape function for quadrilateral constant elements.
 */
public class BQ1OtherLinear extends BQ4 implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;
  
  private double a;
  private double b;
  private double c;
  
  public BQ1OtherLinear(IPoint3d p1, IPoint3d p2) {
    a = -((2*p1.getX()) - (2*p2.getX()))/(Math.pow(p1.getX(), 2) - (2*p1.getX()*p2.getX()) + Math.pow(p2.getX(), 2) + Math.pow(p1.getY(), 2) - (2*p1.getY()*p2.getY()) + Math.pow(p2.getY(), 2));
    b = -((2*p1.getY()) - (2*p2.getY()))/(Math.pow(p1.getX(), 2) - (2*p1.getX()*p2.getX()) + Math.pow(p2.getX(), 2) + Math.pow(p1.getY(), 2) - (2*p1.getY()*p2.getY()) + Math.pow(p2.getY(), 2));
    c = (Math.pow(p1.getX(), 2) - Math.pow(p2.getX(), 2) + Math.pow(p1.getY(), 2) - Math.pow(p2.getY(), 2))/(Math.pow(p1.getX(), 2) - (2*p1.getX()*p2.getX()) + Math.pow(p2.getX(), 2) + Math.pow(p1.getY(), 2) - (2*p1.getY()*p2.getY()) + Math.pow(p2.getY(), 2));
  }

  @Override
  public String getType() {
    return "BQ1OtherLinear";
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    
/*    double m1 = (0.25)*(1-g[0])*(1-g[1]);
    double m2 = (0.25)*(1+g[0])*(1-g[1]);
    double m3 = (0.25)*(1+g[0])*(1+g[1]);
    double m4 = (0.25)*(1-g[0])*(1+g[1]);
    
    double x = (m1*cN.getElement(0, 0)) + (m2*cN.getElement(1, 0)) + (m3*cN.getElement(2, 0)) + (m4*cN.getElement(3, 0));
    double y = (m1*cN.getElement(0, 1)) + (m2*cN.getElement(1, 1)) + (m3*cN.getElement(2, 1)) + (m4*cN.getElement(3, 1));*/
    
    double e = (a*g[0]) + (b*g[1]) + c;
    
    double m1aux = (1-e)/2;
    double m2aux = (1+e)/2;

    IVector n = new IVector(2);

    n.setElement(0, m1aux);
    n.setElement(1, m2aux);
    
    return (n);

  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {

    return getShapeFunction(g, cN);

  }

  @Override
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinatesForConstElem() {

    ArrayList<double[][]> elmsNaturalCoords = new ArrayList<double[][]>();

    IMatrix natCoords = getNaturalNodalCoords();

    double[] n1 = natCoords.getColumn(0).toDoubleArray();
    double[] n2 = natCoords.getColumn(1).toDoubleArray();
    double[] n3 = natCoords.getColumn(2).toDoubleArray();
    double[] n4 = natCoords.getColumn(3).toDoubleArray();

    double[] cp = { 0.0, 0.0 };

    elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
    elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });

    return elmsNaturalCoords;

  }

  @Override
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinatesForConstElem() {

    ArrayList<double[][]> oBoundary = new ArrayList<double[][]>();

    ListIterator<double[][]> elIterator = getSubElementsNodesNaturalCoordinatesForConstElem().listIterator();
    while (elIterator.hasNext()) {
      double[][] elmNaturalCoords = elIterator.next();
      oBoundary.add(new double[][] { elmNaturalCoords[2], elmNaturalCoords[3] });
    }

    return oBoundary;

  }

  @Override
  public int getNumberOfNodes() {
    return 2;
  }

}
