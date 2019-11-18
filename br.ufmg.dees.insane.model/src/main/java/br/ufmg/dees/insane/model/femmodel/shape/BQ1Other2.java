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
public class BQ1Other2 extends BQ4 implements SubElementable, Serializable {
  
  private double aCoefficient = 0.0;
  private double bCoefficient = 0.0;
  private double cCoefficient = 0.0;
  private IMatrix cartCoordsMatrix = null;
  
  private static final long serialVersionUID = 1L;
  
  public BQ1Other2(double aCoefficient, double bCoefficient, double cCoefficient, IMatrix cartCoordsMatrix) {
    this.aCoefficient = aCoefficient;
    this.bCoefficient = bCoefficient;
    this.cCoefficient = cCoefficient;
    this.cartCoordsMatrix = cartCoordsMatrix.transpose3();
  }
  
  public BQ1Other2() {

  }

  @Override
  public String getType() {
    return "BQ1Other2";
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    
    if(((aCoefficient == 0.0) && (bCoefficient == 0.0) && (cCoefficient == 0.0))
        || (cartCoordsMatrix == null)) {
      System.out.println("Valores Nulos!!!! \n Valores nulos!!!!!!");
      
    }
    
    double[] lb = new double[] { 1.0, 1.0, 1.0, 1.0 };
    
    double xi1 = g[0];
    double xi2 = g[1];

    double d1 = lb[0];
    double d2 = lb[1];
    double d3 = lb[2];
    double d4 = lb[3];

    double c = (d1 + d2) * (d3 + d4);

    IVector shapeFunction = new IVector(4);

    shapeFunction.setElement(0, (d2 - xi1) * (d4 - xi2) / c);
    shapeFunction.setElement(1, (d1 + xi1) * (d4 - xi2) / c);
    shapeFunction.setElement(2, (d1 + xi1) * (d3 + xi2) / c);
    shapeFunction.setElement(3, (d2 - xi1) * (d3 + xi2) / c);
    
    IVector cartCoord = cartCoordsMatrix.mul(shapeFunction);
    
    double e = (aCoefficient*cartCoord.getElement(0)) + (bCoefficient*cartCoord.getElement(1)) + cCoefficient;
    
    double m1 = (1-e)/2;
    double m2 = (1+e)/2;
    
    IVector n = new IVector(2);
    
    n.setElement(0, m1); 
    n.setElement(1, m2); 
    
//    if(e < -1.0){
//      n.setElement(0, 1.0); 
//      n.setElement(1, 0.0); 
//    } else if (e > 1.0){
//      n.setElement(0, 0.0); 
//      n.setElement(1, 1.0); 
//    } else {
//      n.setElement(0, m1); 
//      n.setElement(1, m2); 
//    }
//    
//  IVector n = new IVector(2);
//  
//  n.setElement(0, 0.5); 
//  n.setElement(1, 0.5); 

    return (n);

  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {

    return getShapeFunction(g, cN);

  }

  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinatesForLinearDispJumpElem(IPoint3d naturalCoord) {

    ArrayList<double[][]> elmsNaturalCoords = new ArrayList<double[][]>();

    IMatrix natCoords = getNaturalNodalCoords();

    double[] n1 = natCoords.getColumn(0).toDoubleArray();
    double[] n2 = natCoords.getColumn(1).toDoubleArray();
    double[] n3 = natCoords.getColumn(2).toDoubleArray();
    double[] n4 = natCoords.getColumn(3).toDoubleArray();

    double[] cp = { naturalCoord.getX(), naturalCoord.getY() };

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
