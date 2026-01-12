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
  protected SurfaceDiscontinuityByGfem discontinuity;
  
  protected int polynomialEnrichmentDegree;
  protected ArrayList<Integer> enrichmentParametersX;
  protected ArrayList<Integer> enrichmentParametersY;
  protected ArrayList<Integer> enrichmentParametersZ;
  protected String label;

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
    this.enrichmentParametersX = parX;
    this.enrichmentParametersY = parY;
    this.enrichmentParametersZ = parZ;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameterX(java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameterX(ArrayList<Integer> parX) {
    this.enrichmentParametersX = parX;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameterY(java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameterY(ArrayList<Integer> parY) {
    this.enrichmentParametersY = parY;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameterZ(java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
    this.enrichmentParametersZ = parZ;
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
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
    
    double currentFctValue = (double) (pointIsAbove);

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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
    
    double currentFctValue = (double) (pointIsAbove);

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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    xDerivedMult.add(0.0);
    
    if (polynomialEnrichmentDegree >= 2) {
      IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      
      Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
      int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
      
      double currentFctValue = (double) (pointIsAbove);

      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);
      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      double multResult = 1.0;

      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { 
        double xDev;
        if (a == xi && enrichmentParametersX.get(contParameter) == 0) { // condition added in case of Q8 with a odd number of gp
          xDev = 0;
        } else {
          xDev = currentFctValue * ((enrichmentParametersX.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersX.get(contParameter))) * (Math.pow(((a - xi)), (enrichmentParametersX.get(contParameter) - 1))))
              * currentFctValue * (Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))) * currentFctValue * (Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter)));
        }
        multResult = multResult * xDev;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        xDerivedMult.add(multResult);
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
    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    xDerivedMult.add(0.0);
    
    if (polynomialEnrichmentDegree >= 2) {
      IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      
      Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
      int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
      
      double currentFctValue = (double) (pointIsAbove);

      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);
      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      double multResult = 1.0;

      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { 
        double xDev;
        if (a == xi && enrichmentParametersX.get(contParameter) == 0) { // condition added in case of Q8 with a odd number of gp
          xDev = 0;
        } else {
          xDev = currentFctValue * ((enrichmentParametersX.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersX.get(contParameter))) * (Math.pow(((a - xi)), (enrichmentParametersX.get(contParameter) - 1))))
              * currentFctValue * (Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))) * currentFctValue * (Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter)));
        }
        multResult = multResult * xDev;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        xDerivedMult.add(multResult);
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
      
      double multResult = 1.0;

      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { 
        double xDev;
        if (a == xi && enrichmentParametersX.get(contParameter) == 0) { // condition added in case of Q8 with a odd number of gp
          xDev = 0;
        } else {
          xDev = currentFctValue * ((enrichmentParametersX.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersX.get(contParameter))) * (Math.pow(((a - xi)), (enrichmentParametersX.get(contParameter) - 1))))
              * currentFctValue * (Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))) * currentFctValue * (Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter)));
        }
        multResult = multResult * xDev;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        xDerivedMult.add(multResult);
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
    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    yDerivedMult.add(0.0);
    
    if (polynomialEnrichmentDegree >= 2) {
      IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      
      Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
      int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
      
      double currentFctValue = (double) (pointIsAbove);
      
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);
      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) {
        double yDev;
        if (b == yi && enrichmentParametersY.get(contParameter) == 0) { // condition added in case
          // of Q8 with a odd number of gp
          yDev = 0;
        } else {
          yDev = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * enrichmentParametersY.get(contParameter) * (Math.pow((1 / h), enrichmentParametersY.get(contParameter)))
              * Math.pow(((b - yi)), (enrichmentParametersY.get(contParameter) - 1)) * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        }
        multResult = multResult * yDev;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) {
        yDerivedMult.add(multResult);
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
    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    yDerivedMult.add(0.0);
    
    if (polynomialEnrichmentDegree >= 2) {
      IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      
      Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
      int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);
      
      double currentFctValue = (double) (pointIsAbove);
      
      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);
      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) {
        double yDev;
        if (b == yi && enrichmentParametersY.get(contParameter) == 0) { // condition added in case
          // of Q8 with a odd number of gp
          yDev = 0;
        } else {
          yDev = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * enrichmentParametersY.get(contParameter) * (Math.pow((1 / h), enrichmentParametersY.get(contParameter)))
              * Math.pow(((b - yi)), (enrichmentParametersY.get(contParameter) - 1)) * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        }
        multResult = multResult * yDev;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) {
        yDerivedMult.add(multResult);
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) {
        double yDev;
        if (b == yi && enrichmentParametersY.get(contParameter) == 0) { // condition added in case
          // of Q8 with a odd number of gp
          yDev = 0;
        } else {
          yDev = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * enrichmentParametersY.get(contParameter) * (Math.pow((1 / h), enrichmentParametersY.get(contParameter)))
              * Math.pow(((b - yi)), (enrichmentParametersY.get(contParameter) - 1)) * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        }
        multResult = multResult * yDev;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) {
        yDerivedMult.add(multResult);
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
    ArrayList<Double> zDerivedMult = new ArrayList<Double>();

    zDerivedMult.add(0.0);
    
    if (polynomialEnrichmentDegree >= 2) {
      IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());

      Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
      int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);

      double currentFctValue = (double) (pointIsAbove);

      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);
      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);

      double multResult = 1.0;

      for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) {
        double zDev;
        if (c == zi && enrichmentParametersZ.get(contParameter) == 0) {
          zDev = 0;
        } else {
          zDev = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
              * currentFctValue * ((enrichmentParametersZ.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersZ.get(contParameter))) * (Math.pow(((c - zi)), (enrichmentParametersZ.get(contParameter) - 1))));
        }
        multResult = multResult * zDev;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) {
        zDerivedMult.add(multResult);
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
    ArrayList<Double> zDerivedMult = new ArrayList<Double>();

    zDerivedMult.add(0.0);
    
    if (polynomialEnrichmentDegree >= 2) {
      IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());

      Point_3 xCgal = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
      int pointIsAbove = discontinuity.getGeometryHandler().pointAbove(xCgal);

      double currentFctValue = (double) (pointIsAbove);

      double a = naturalCoordsInGlobalCoords.getElement(0);
      double b = naturalCoordsInGlobalCoords.getElement(1);
      double c = naturalCoordsInGlobalCoords.getElement(2);
      double xi = currentNode.getX();
      double yi = currentNode.getY();
      double zi = currentNode.getZ();

      PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
      double h = scf.getDoublePointValue(0);

      double multResult = 1.0;

      for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) {
        double zDev;
        if (c == zi && enrichmentParametersZ.get(contParameter) == 0) {
          zDev = 0;
        } else {
          zDev = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
              * currentFctValue * ((enrichmentParametersZ.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersZ.get(contParameter))) * (Math.pow(((c - zi)), (enrichmentParametersZ.get(contParameter) - 1))));
        }
        multResult = multResult * zDev;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) {
        zDerivedMult.add(multResult);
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

      double multResult = 1.0;

      for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) {
        double zDev;
        if (c == zi && enrichmentParametersZ.get(contParameter) == 0) {
          zDev = 0;
        } else {
          zDev = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
              * currentFctValue * ((enrichmentParametersZ.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersZ.get(contParameter))) * (Math.pow(((c - zi)), (enrichmentParametersZ.get(contParameter) - 1))));
        }
        multResult = multResult * zDev;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) {
        zDerivedMult.add(multResult);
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
    return enrichmentParametersX.size();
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
  /*public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuity(IVector naturalCoordsInGlobalCoords,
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
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { // percorre a coluna de enriquecimento
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multipliers.add(mult);
      }
    }

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  } */
  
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
      }
    }

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int elmLocalNumber) {
    // TODO Auto-generated method stub
    ArrayList<Double> multipliers = new ArrayList<Double>();
    
    int pointIsAbove = 1;
    
    Point_3 xNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    int nodePointIsAbove = discontinuity.getGeometryHandler().pointAbove(xNode);
    double pointValue = (double) pointIsAbove;
    double nodeValue = (double) nodePointIsAbove;
    double currentFctValue = pointValue - nodeValue;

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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
  /*public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTip(IVector naturalCoordsInGlobalCoords,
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
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { // percorre a coluna de enriquecimento
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multipliers.add(mult);
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  } */
  
  /**
   * Returns the shifted enrichment multipliers for a provided point located on the surface discontinuity.
   * @param naturalCoordsInGlobalCoords The natural coordinates of provided point in global coordinates
   * @param currentNode The current node
   * @param element The element that owns the provided point
   * @param elmLocalNumber The local number of the element that owns the provided point
   * @return The enrichment multipliers for a point located on the surface discontinuity.
   */
  @SuppressWarnings("unchecked")
  /* public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuityShifted(IVector naturalCoordsInGlobalCoords,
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
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { // percorre a coluna de enriquecimento
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multipliers.add(mult);
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  } */
  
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
      }
    }

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }

  @Override
  public int getAddedDofs() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    // TODO Auto-generated method stub
    return false;
  }
  
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
      }
    }
    
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalMul.add(multipliers);
    }
    return generalMul;
  }

  @Override
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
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
      
      double multResult = 1.0;
      
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        double mult = currentFctValue * Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * currentFctValue * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * currentFctValue * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
        multResult = multResult * mult;
      }
      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) {
        multipliers.add(multResult);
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
