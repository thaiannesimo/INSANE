/**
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

package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import CGAL.Kernel.Point_3;
import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Vector;

/**
 * A class representing a sign enrichment.
 * @author Kelson Wolff & Roque Pitangueira
 * @since May 2017
 * @see Insane GitLab GFEM_3D branch
 */
public class SignEnrichment3D extends EnrichmentType {
  
  /** The surface discontinuity associated to this sign enrichment. */
  private SurfaceDiscontinuityByGfem discontinuity;
  
  private int polynomialEnrichmentDegree;

  /**
   * The default constructor of the class SignEnrichment3D.
   */
  public SignEnrichment3D() {
    // TODO Auto-generated constructor stub
  }
  
  /**
   * Sets the provided polynomial enrichment degree.
   * @param polynomialEnrichmentDegree the polynomialEnrichmentDegree to set
   */
  public void setPolynomialEnrichmentDegree(int polynomialEnrichmentDegree) {
    this.polynomialEnrichmentDegree = polynomialEnrichmentDegree;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameters(java.util.ArrayList, java.util.ArrayList, java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameterX(java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameterX(ArrayList<Integer> parX) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameterY(java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameterY(ArrayList<Integer> parY) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameterZ(java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement, br.ufmg.dees.insane.analysismodel.AnalysisModel)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode,
      Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /**
   * Returns the enrichment multipliers for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The enrichment multipliers for a point located on the surface discontinuity.
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
    
    double currentFctValue = 0.0;
    
    ListIterator<Integer> iter = ((Vector<Integer>) element.getElementValues("mSignEnrichedVertexIds")).listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      if (currentNodeId == elmLocalNumber) {
        currentFctValue = (double) (pointIsAbove);
        break;
      }
    }

    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /**
   * Returns the enrichment multipliers for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity
   * @return The enrichment multipliers for a point located on the surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber, int pointIsAbove) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    //IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    //Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    //int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
    
    double currentFctValue = 0.0;
    
    ListIterator<Integer> iter = ((Vector<Integer>) element.getElementValues("mSignEnrichedVertexIds")).listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      if (currentNodeId == elmLocalNumber) {
        currentFctValue = (double) (pointIsAbove);
        break;
      }
    }

    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /**
   * Returns the enrichment multipliers shifted for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The enrichment multipliers shifted for a point located on the surface discontinuity.
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
    
    double currentFctValue = 0.0;
    
    ListIterator<Integer> iter = ((Vector<Integer>) element.getElementValues("mSignEnrichedVertexIds")).listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      if (currentNodeId == elmLocalNumber) {
        currentFctValue = (double) (pointIsAbove - ((Vector<Integer>)element.getElementValues("mPointIsAbove")).get(currentNodeId));
        break;
      }
    }

    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /**
   * Returns the enrichment multipliers shifted for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity
   * @return The enrichment multipliers shifted for a point located on the surface discontinuity.
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber, int pointIsAbove) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    //IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    //Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    //int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
    
    double currentFctValue = 0.0;
    
    ListIterator<Integer> iter = ((Vector<Integer>) element.getElementValues("mSignEnrichedVertexIds")).listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      if (currentNodeId == elmLocalNumber) {
        currentFctValue = (double) (pointIsAbove - ((Vector<Integer>)element.getElementValues("mPointIsAbove")).get(currentNodeId));
        break;
      }
    }

    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /**
   * Returns the x derived enrichment multipliers for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The x derived enrichment multipliers for a point located on the surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    xDerivedMult.add(0.0);
    
    if (polynomialEnrichmentDegree >= 2) {
      IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      
      Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
      int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
      
      double currentFctValue = 0.0;
      
      @SuppressWarnings("unchecked")
      ListIterator<Integer> iter = ((Vector<Integer>) element.getElementValues("mSignEnrichedVertexIds")).listIterator();
      while (iter.hasNext()) {
        int currentNodeId = iter.next();
        if (currentNodeId == elmLocalNumber) {
          currentFctValue = (double) (pointIsAbove);
          break;
        }
      }

      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);
      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;
      
      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double xDev1 = currentFctValue * exponent * (1 / h) * Math.pow((a - xi) / h, (exponent - 1));
        double xDev2 = 0;
        double xDev3 = 0;
        xDerivedMult.add(xDev1);
        xDerivedMult.add(xDev2);
        xDerivedMult.add(xDev3);
        exponent++;
      }
    }

    ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalXDerivedMult.add(xDerivedMult);
    }

    return generalXDerivedMult;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /**
   * Returns the y derived enrichment multipliers for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The y derived enrichment multipliers for a point located on the surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    yDerivedMult.add(0.0);
    
    if (polynomialEnrichmentDegree >= 2) {
      IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      
      Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
      int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
      
      double currentFctValue = 0.0;
      
      @SuppressWarnings("unchecked")
      ListIterator<Integer> iter = ((Vector<Integer>) element.getElementValues("mSignEnrichedVertexIds")).listIterator();
      while (iter.hasNext()) {
        int currentNodeId = iter.next();
        if (currentNodeId == elmLocalNumber) {
          currentFctValue = (double) (pointIsAbove);
          break;
        }
      }
      
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);
      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double yDev1 = 0;
        double yDev2 = currentFctValue * exponent * (1 / h) * Math.pow((b - yi) / h, (exponent - 1));
        double yDev3 = 0;
        yDerivedMult.add(yDev1);
        yDerivedMult.add(yDev2);
        yDerivedMult.add(yDev3);
        exponent++;
      }
    }  
    
    ArrayList<ArrayList<Double>> generalYDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalYDerivedMult.add(yDerivedMult);
    }

    return generalYDerivedMult;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /**
   * Returns the z derived enrichment multipliers for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The z derived enrichment multipliers for a point located on the surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    ArrayList<Double> zDerivedMult = new ArrayList<Double>();

    zDerivedMult.add(0.0);
    
    if (polynomialEnrichmentDegree >= 2) {
      IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());

      Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
      int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);

      double currentFctValue = 0.0;

      @SuppressWarnings("unchecked")
      ListIterator<Integer> iter = ((Vector<Integer>) element.getElementValues("mSignEnrichedVertexIds")).listIterator();
      while (iter.hasNext()) {
        int currentNodeId = iter.next();
        if (currentNodeId == elmLocalNumber) {
          currentFctValue = (double) (pointIsAbove);
          break;
        }
      }

      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);
      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);

      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double zDev1 = 0;
        double zDev2 = 0;
        double zDev3 = currentFctValue * exponent * (1 / h) * Math.pow((c - zi) / h, (exponent - 1));
        zDerivedMult.add(zDev1);
        zDerivedMult.add(zDev2);
        zDerivedMult.add(zDev3);
        exponent++;
      }
    }

    ArrayList<ArrayList<Double>> generalZDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalZDerivedMult.add(zDerivedMult);
    }

    return generalZDerivedMult;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setLabel(java.lang.String)
   */
  @Override
  public void setLabel(String label) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getLabel()
   */
  @Override
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getNumberOfParameters()
   */
  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getOriginalShape()
   */
  @Override
  public Shape getOriginalShape() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setOriginalShape(br.ufmg.dees.insane.model.femmodel.shape.Shape)
   */
  @Override
  public void setOriginalShape(Shape originalShape) {
    // TODO Auto-generated method stub

  }

  /**
   * Sets the surface discontinuity associated to this sign enrichment.
   * @param discontinuity the surface discontinuity to set
   */
  public void setDiscontinuity(SurfaceDiscontinuityByGfem discontinuity) {
    this.discontinuity = discontinuity;
  }
  
  /**
   * Returns the enrichment multipliers for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The enrichment multipliers for a point located on the surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuity(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    double currentFctValue = 1.0;

    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
    }

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /**
   * Returns the enrichment multipliers for a provided point located on the cohesive surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The enrichment multipliers for a point located on the cohesive surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    double currentFctValue = 1.0;

    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      if (h < 0) {
        System.out.println(" SCALING FACTOR NEGATIVE!!!= " + h);
      }
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        //multipliers.add(0.0);
        //multipliers.add(0.0);
        //multipliers.add(0.0);
        exponent++;
      }
    }

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /**
   * Returns the enrichment multipliers for a provided point located on the cohesive surface discontinuity tip.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The enrichment multipliers for a point located on the cohesive surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTip(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
    
    double currentFctValue = 0.0;
    
    @SuppressWarnings("unchecked")
    ListIterator<Integer> iter = ((Vector<Integer>) element.getElementValues("mSignEnrichedVertexIds")).listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      if (currentNodeId == elmLocalNumber) {
        currentFctValue = (double) (pointIsAbove);
        break;
      }
    }

    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /**
   * Returns the shifted enrichment multipliers for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The enrichment multipliers for a point located on the surface discontinuity.
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuityShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    int pointIsAbove = 1;
    
    double currentFctValue = 0.0;
    
    ListIterator<Integer> iter = ((Vector<Integer>) element.getElementValues("mSignEnrichedVertexIds")).listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      if (currentNodeId == elmLocalNumber) {
        currentFctValue = (double) (pointIsAbove - ((Vector<Integer>)element.getElementValues("mPointIsAbove")).get(currentNodeId));
        break;
      }
    }

    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /**
   * Returns the enrichment multipliers for a provided point located on/above the cohesive surface discontinuity tip.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The enrichment multipliers for a point located on the cohesive surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipAbove(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    double currentFctValue = 1.0;
    
    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /**
   * Returns the enrichment multipliers for a provided point located on/below the cohesive surface discontinuity tip.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The enrichment multipliers for a point located on the cohesive surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipBelow(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    double currentFctValue = 0.0;
    
    multipliers.add(currentFctValue);
    
    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  /**
   * Returns the enrichment multipliers for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity
   * @return The enrichment multipliers for a point located on the surface discontinuity.
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersForCohesiveCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber, int pointIsAbove) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();

    double currentFctValue = (double) pointIsAbove ;

    multipliers.add(currentFctValue);

    if (polynomialEnrichmentDegree >= 2) {
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);

      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      if (h < 0) {
        System.out.println(" SCALING FACTOR NEGATIVE!!!= " + h);
      }

      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = currentFctValue * Math.pow(((a - xi) / h), exponent);
        double mult2 = currentFctValue * Math.pow(((b - yi) / h), exponent);
        double mult3 = currentFctValue * Math.pow(((c - zi) / h), exponent); 
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3); 
        //multipliers.add(0.0);
        //multipliers.add(0.0);
        //multipliers.add(0.0);
        exponent++;
      }
    }

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }

}
