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

package br.ufmg.dees.insane.geometry.surface3d;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * A class that defines a Vertex for a 3D surface geometry.
 * @author Kelson Wolff & Roque Pitangueira
 * @since October, 2017
 */
public class Vertex {
  
  /**
   * The label of this Vertex.
   */
  private int label;

  /**
   * The coordinates of this Vertex.
   */
  private IPoint3d coords;
  
  /**
   * The list of facets that share this Vertex.
   */
  private List<Facet> facetsIbelongTo;
  
  /**
   * The surface that owns this Vertex.
   */
  private Surface3d mySurface;
  
  /**
   * The boolean flag that indicates if this Vertex is on the tip border of the 3D surface.
   */
  private boolean isTipVertex;
  
  /**
   * The boolean flag that indicates if this Vertex is on the tail border of the 3D surface.
   */
  private boolean isTailVertex;
  
  /**
   * The boolean flag that indicates if this Vertex is inside of a 3D volume boundaries.
   */
  private boolean isInsideBoundaries;
  
  /**
   * The boolean flag that indicates if this Vertex will be kept inside boundaries after next propagation.
   */
  private boolean willBeKeptInsideBoundariesAfterNextPropagation;
  
  /**
   * The boolean flag that indicates if this Vertex is outside of a 3D volume boundaries.
   */
  private boolean isOutsideBoundaries;
  
  /**
   * The boolean flag that indicates if this Vertex is on a 3D volume boundary.
   */
  private boolean isOnBoundary;
  
  /**
   * The surface (or surfaces) normal vector.
   */
  private IVector normalVector;
  
  /**
   * The curve tangent vector.
   */
  private IVector tangentVector;
  
  /**
   * The conormal vector associated to the normal and tangent vectors.
   */
  private IVector conormalVector;
  
  /**
   * The crack deflection angle phi from Schöllmann criteria for 3D crack direction computation.
   */
  private double crackDeflectionAnglePhi;
  
  /**
   * The crack deflection angle psi from Schöllmann criteria for 3D crack direction computation.
   */
  private double crackDeflectionAnglePsi;
  
  /**
   * The vertical displacement computed from the crack deflection angle psi, from Schöllmann criteria for 3D crack direction computation.
   */
  private double verticalDisplacementW;
  
  /**
   * The average tangent direction computed between the tip edges belonging to a tip vertex.
   */
  private double averageTangentDirection;
  
  /**
   * The scaling factor computed for preventing self-intersection of the crack front during propagation.
   */
  private double scalingFactorBeta;
  
  /**
   * The advance vector dj computed at each tip vertex during crack propagation.
   */
  private IVector advanceVectorDj;
  
  /**
   * The averaged previous advance vector dj computed for all tip vertex.
   */
  private IVector averagedPreviousAdvanceVectorDj;
  
  /**
   * The label of the FEM Element that owns this vertex.
   */
  private String elementThatOwnsMe;
  
  /**
   * The Displacement Correlation Method's list of points aligned with this Vertex.
   */
  private List<IPoint3d> dcmPoints;
  
  /**
   * The prescribed crack front advance used for propagation's computation.
   */
  private double prescribedCrackFrontAdvance;
  
  /**
   * The standard crack front advance used for propagation's computation.
   */
  private double standardCrackFrontAdvance;
  
  
  /**
   * The default constructor of the Vertex class.
   */
  public Vertex() {
    this.coords = new IPoint3d();
    this.facetsIbelongTo = new ArrayList<Facet>();
    this.isTipVertex = false;
    this.isTailVertex = false;
    this.normalVector = new IVector(3);
    this.tangentVector = new IVector(3);
    this.conormalVector = new IVector(3);
    this.advanceVectorDj = new IVector(3);
    this.advanceVectorDj.zero();
    this.dcmPoints = new ArrayList<IPoint3d>();
  }

  /**
   * Returns the label of this Vertex.
   * @return the label
   */
  public int getLabel() {
    return label;
  }

  /**
   * Sets the label of this Vertex.
   * @param label the label to set
   */
  public void setLabel(int label) {
    this.label = label;
  }

  /**
   * Returns the coordinates of this Vertex.
   * @return the coords
   */
  public IPoint3d getCoords() {
    return coords;
  }

  /**
   * Sets the coordinates of this Vertex.
   * @param coords the coords to set
   */
  public void setCoords(IPoint3d coords) {
    this.coords = coords;
  }

  /**
   * Returns the facets that share this Vertex.
   * @return the facetsIbelongTo
   */
  public List<Facet> getFacetsIbelongTo() {
    return facetsIbelongTo;
  }

  /**
   * Sets the facets that share this Vertex.
   * @param facetsIbelongTo the facetsIbelongTo to set
   */
  public void setFacetsIbelongTo(List<Facet> facetsIbelongTo) {
    this.facetsIbelongTo = facetsIbelongTo;
  }
  
  /**
   * Returns the surface that owns this Vertex.
   * @return the mySurface
   */
  public Surface3d getMySurface() {
    return mySurface;
  }

  /**
   * Sets the surface that owns this Vertex.
   * @param mySurface the mySurface to set
   */
  public void setMySurface(Surface3d mySurface) {
    this.mySurface = mySurface;
  }

  /**
   * Adds a facet to the facets list that share this Vertex.
   * @param facet The facet to add.
   */
  public void addFacetIbelongTo(Facet facet) {
    this.facetsIbelongTo.add(facet);
  }

  /**
   * Returns true if this Vertex is on the tip border of the 3D surface and false if it isn't.
   * @return the isTipVertex
   */
  public boolean isTipVertex() {
    return isTipVertex;
  }

  /**
   * Sets true if this Vertex is on the tip border of the 3D surface and false if it isn't.
   * @param isTipVertex the isTipVertex to set
   */
  public void setTipVertex(boolean isTipVertex) {
    this.isTipVertex = isTipVertex;
  }

  /**
   * Returns true if this Vertex is on the tail border of the 3D surface and false if it isn't.
   * @return the isTailVertex
   */
  public boolean isTailVertex() {
    return isTailVertex;
  }

  /**
   * Sets true if this Vertex is on the tail border of the 3D surface and false if it isn't.
   * @param isTailVertex the isTailVertex to set
   */
  public void setTailVertex(boolean isTailVertex) {
    this.isTailVertex = isTailVertex;
  }

  /**
   * Returns true if this Vertex is inside of a 3D volume boundaries and false if it isn't.
   * @return true if this Vertex is inside of a 3D volume boundaries and false if it isn't.
   */
  public boolean isInsideBoundaries() {
    return isInsideBoundaries;
  }

  /**
   * Sets true if this Vertex is inside of a 3D volume boundaries and false if it isn't.
   * @param isInsideBoundaries the isInsideBoundaries to set
   */
  public void setInsideBoundaries(boolean isInsideBoundaries) {
    this.isInsideBoundaries = isInsideBoundaries;
  }

  /**
   * Returns true if this Vertex is outside of a 3D volume boundaries and false if it isn't.
   * @return true if this Vertex is outside of a 3D volume boundaries and false if it isn't.
   */
  public boolean isOutsideBoundaries() {
    return isOutsideBoundaries;
  }

  /**
   * Sets true if this Vertex is outside of a 3D volume boundaries and false if it isn't.
   * @param isOutsideBoundaries the isOutsideBoundaries to set
   */
  public void setOutsideBoundaries(boolean isOutsideBoundaries) {
    this.isOutsideBoundaries = isOutsideBoundaries;
  }

  /**
   * Returns true if this Vertex is on a 3D volume boundary and false if it isn't.
   * @return true if this Vertex is on a 3D volume boundary and false if it isn't.
   */
  public boolean isOnBoundary() {
    return isOnBoundary;
  }

  /**
   * Sets true if this Vertex is on a 3D volume boundary and false if it isn't.
   * @param isOnBoundary the isOnBoundary to set
   */
  public void setOnBoundary(boolean isOnBoundary) {
    this.isOnBoundary = isOnBoundary;
  }

  /**
   * Returns the surface normal vector.
   * @return the normalVector
   */
  public IVector getNormalVector() {
    return normalVector;
  }

  /**
   * Sets the surface normal vector.
   * @param normalVector the normalVector to set
   */
  public void setNormalVector(IVector normalVector) {
    this.normalVector = normalVector;
  }

  /**
   * Return the curve tangent vector.
   * @return the tangentVector
   */
  public IVector getTangentVector() {
    return tangentVector;
  }

  /**
   * Sets the curve tangent vector.
   * @param tangentVector the tangentVector to set
   */
  public void setTangentVector(IVector tangentVector) {
    this.tangentVector = tangentVector;
  }

  /**
   * Returns the conormal vector associated to the normal and tangent vectors.
   * @return the conormalVector
   */
  public IVector getConormalVector() {
    return conormalVector;
  }

  /**
   * Sets the conormal vector associated to the normal and tangent vectors.
   * @param conormalVector the conormalVector to set
   */
  public void setConormalVector(IVector conormalVector) {
    this.conormalVector = conormalVector;
  }

  /**
   * Returns the crack deflection angle phi from Schöllmann criteria for 3D crack direction computation.
   * @return the crackDeflectionAnglePhi
   */
  public double getCrackDeflectionAnglePhi() {
    return crackDeflectionAnglePhi;
  }

  /**
   * Sets the crack deflection angle phi from Schöllmann criteria for 3D crack direction computation.
   * @param crackDeflectionAnglePhi the crackDeflectionAnglePhi to set
   */
  public void setCrackDeflectionAnglePhi(double crackDeflectionAnglePhi) {
    this.crackDeflectionAnglePhi = crackDeflectionAnglePhi;
  }

  /**
   * Returns the crack deflection angle psi from Schöllmann criteria for 3D crack direction computation.
   * @return the crackDeflectionAnglePsi
   */
  public double getCrackDeflectionAnglePsi() {
    return crackDeflectionAnglePsi;
  }

  /**
   * Sets the crack deflection angle psi from Schöllmann criteria for 3D crack direction computation.
   * @param crackDeflectionAnglePsi the crackDeflectionAnglePsi to set
   */
  public void setCrackDeflectionAnglePsi(double crackDeflectionAnglePsi) {
    this.crackDeflectionAnglePsi = crackDeflectionAnglePsi;
  }

  /**
   * Returns the vertical displacement computed from the crack deflection angle psi, from Schöllmann criteria for 3D crack direction computation.
   * @return the vertical displacement w
   */
  public double getVerticalDisplacementW() {
    return verticalDisplacementW;
  }

  /**
   * Sets the vertical displacement computed from the crack deflection angle psi, from Schöllmann criteria for 3D crack direction computation.
   * @param verticalDisplacementW the vertical displacement w to set
   */
  public void setVerticalDisplacementW(double verticalDisplacementW) {
    this.verticalDisplacementW = verticalDisplacementW;
  }

  /**
   * Returns the average tangent direction computed between the tip edges belonging to a tip vertex.
   * @return the average tangent direction
   */
  public double getAverageTangentDirection() {
    return averageTangentDirection;
  }

  /**
   * Sets the average tangent direction computed between the tip edges belonging to a tip vertex.
   * @param averageTangentDirection the average tangent direction to set
   */
  public void setAverageTangentDirection(double averageTangentDirection) {
    this.averageTangentDirection = averageTangentDirection;
  }

  /**
   * Returns the scaling factor computed for preventing self-intersection of the crack front during propagation.
   * @return the scaling factor Beta
   */
  public double getScalingFactorBeta() {
    return scalingFactorBeta;
  }

  /**
   * Sets the scaling factor computed for preventing self-intersection of the crack front during propagation.
   * @param scalingFactorBeta the scaling factor Beta to set
   */
  public void setScalingFactorBeta(double scalingFactorBeta) {
    this.scalingFactorBeta = scalingFactorBeta;
  }
  
  /**
   * Returns the prescribed crack front advance computed for a vertex located at the tip of the surface discontinuity.
   * @return the prescribed crack front advance
   */
  public double getPrescribedCrackFrontAdvance() {
    return this.prescribedCrackFrontAdvance;
  }
  
  /**
   * Returns the prescribed crack front advance computed for a vertex located at the tip of the surface discontinuity.
   * This value is computed as the averaged squared root area of the facets that share the tip vertex.
   * @return the prescribed crack front advance
   */
  public double getStandardCrackFrontAdvance() {
      return this.standardCrackFrontAdvance;
  }

  /**
   * Set the prescribed crack front advance used for propagation's computation.
   * @param prescribedCrackFrontAdvance the prescribedCrackFrontAdvance to set
   */
  public void setPrescribedCrackFrontAdvance(double prescribedCrackFrontAdvance) {
    this.prescribedCrackFrontAdvance = prescribedCrackFrontAdvance;
  }
  
  /**
   * Set the standard crack front advance used for propagation's computation.
   * @param standardCrackFrontAdvance the standardCrackFrontAdvance to set
   */
  public void setStandardCrackFrontAdvance(double standardCrackFrontAdvance) {
    this.standardCrackFrontAdvance = standardCrackFrontAdvance;
  }

  /**
   * Returns the advance vector dj computed at each tip vertex during crack propagation.
   * @return the advance vector dj
   */
  public IVector getAdvanceVectorDj() {
    return advanceVectorDj;
  }

  /**
   * Sets the advance vector dj computed at each tip vertex during crack propagation.
   * @param advanceVectorDj the advance vector dj to set
   */
  public void setAdvanceVectorDj(IVector advanceVectorDj) {
    this.advanceVectorDj = advanceVectorDj;
  }
  
  /**
   * Returns the averaged previous advance vector dj computed for all tip vertex during crack propagation.
   * @return the averaged previous advance vector dj
   */
  public IVector getAveragedPreviousAdvanceVectorDj() {
    return averagedPreviousAdvanceVectorDj;
  }

  /**
   * Sets the averaged previous advance vector dj computed for all tip vertex during crack propagation.
   * @param advanceVectorDj the advance vector dj to set
   */
  public void setAveragedPreviousAdvanceVectorDj(IVector advanceVectorDj) {
    this.averagedPreviousAdvanceVectorDj = advanceVectorDj;
  }

  /**
   * Returns the label of the FEM Element that owns this vertex.
   * @return the label of the element that owns this vertex
   */
  public String getElementThatOwnsMe() {
    return elementThatOwnsMe;
  }

  /**
   * Sets the label of the FEM Element that owns this vertex.
   * @param elementThatOwnsMe the label of the element that owns this vertex to set
   */
  public void setElementThatOwnsMe(String elementThatOwnsMe) {
    this.elementThatOwnsMe = elementThatOwnsMe;
  }

  /**
   * Returns the Displacement Correlation Method's list of points aligned with this Vertex.
   * @return the Displacement Correlation Method's list of points aligned with this Vertex.
   */
  public List<IPoint3d> getDcmPoints() {
    return dcmPoints;
  }

  /**
   * Sets the Displacement Correlation Method's list of points aligned with this Vertex.
   * @param dcmPoints the dcmPoints to set
   */
  public void setDcmPoints(List<IPoint3d> dcmPoints) {
    this.dcmPoints = dcmPoints;
  }
  
  /**
   * Adds the provided point to the Displacement Correlation Method's list of points aligned with this Vertex.
   * @param point the provided point to be added to Displacement Correlation Method's list
   */
  public void addDcmPoints(IPoint3d point) {
    if (!this.dcmPoints.contains(point)) {
      this.dcmPoints.add(point);
    }
  }
  
  /**
   * Clear the Displacement Correlation Method's list of points aligned with this Vertex. 
   */
  public void clearDcmPoints() {
    this.dcmPoints.clear();
  }
  
  /**
   * Verifies if the provided vertex has the same coordinates of this vertex.
   * @param providedVertex the provided vertex
   * @return true if the provided vertex has the same coordinates of this vertex and false otherwise.
   */
  public boolean hasSameCoordinates (Vertex providedVertex) {
    boolean result = false;
    double epsilon = 0.0001;
    double x0 = this.getCoords().getX();
    double y0 = this.getCoords().getY();
    double z0 = this.getCoords().getZ();
    double x = providedVertex.getCoords().getX();
    double y = providedVertex.getCoords().getY();
    double z = providedVertex.getCoords().getZ();
    if (Math.abs(x0 - x) < epsilon && Math.abs(y0 - y) < epsilon && Math.abs(z0 - z) < epsilon) {
      result = true;
    } 
    return result;
  }

  /**
   * Set true if this Vertex will be kept inside boundaries after next propagation.
   * @param willBeKeptInside the willBeKeptInsideBoundariesAfterNextPropagation to set
   */
  public void setWillBeKeptInsideBoundariesAfterNextPropagation(boolean willBeKeptInside) {
    this.willBeKeptInsideBoundariesAfterNextPropagation = willBeKeptInside;
  }
  
  /**
   * Return true if this Vertex will be kept inside boundaries after next propagation and false if it isn't.
   */
  public boolean willBeKeptInsideBoundariesAfterNextPropagation() {
    return this.willBeKeptInsideBoundariesAfterNextPropagation;
  }
 
}
