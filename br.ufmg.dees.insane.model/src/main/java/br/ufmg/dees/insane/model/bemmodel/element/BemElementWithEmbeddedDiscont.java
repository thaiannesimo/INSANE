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

package br.ufmg.dees.insane.model.bemmodel.element;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsdaLinearDisplacements;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * A class representing a BemElement with embedded strong discontinuity.
 * 
 * @author Rodrigo Peixoto
 * @since April 2015
 */
public class BemElementWithEmbeddedDiscont extends BemConstantElement {

  private static final long serialVersionUID = 1L;

  //private Shape BQ4;

  // --------------------------------------------------------------------

  /** The geometric incidences affected by displacement jump. */
  private ArrayList<ElementNode> geomIncAffectedByDispJump = new ArrayList<ElementNode>();

  /** The geometric incidences that define the edge where the discontinuity surface initiates. */
  private ArrayList<ElementNode> geomIncOfDiscontInitialEdge = new ArrayList<ElementNode>();

  /** The geometric incidences that define the edge where the discontinuity surface finishes. */
  private ArrayList<ElementNode> geomIncOfDiscontFinalEdge = new ArrayList<ElementNode>();

  /** 1D-coordinate that defines the initial position of the discontinuity:
   *  0 for the first edge node, 1 for final edge node.  */
  private double initDiscontPos;

  /** 1D-coordinate that defines the final position of the discontinuity:
   *  0 for the first edge node, 1 for final edge node.  */
  private double finalDiscontPos;
  
  //initial and final discontinuities points in cartesian coordinates
  private ArrayList<IPoint3d> iniFinDiscPointsCartCoord = new ArrayList<>(); // inserted variable (Tiago 28-05-2018) // OK
  
  //initial and final discontinuities points in natural coordinates
  private ArrayList<IPoint3d> iniFinDiscPointsNatCoord = new ArrayList<>(); // inserted variable (Tiago 08-06-2018)
  
  //Two collocation points in cartesian coordinates
  private ArrayList<IPoint3d> collPointsListCartCoord = new ArrayList<>(); // inserted variable (Tiago 28-05-2018)
  
  //Two collocation points in cartesian coordinates
  private ArrayList<IPoint3d> collPointsListCartCoordAux = new ArrayList<>(); // inserted variable (Tiago 28-05-2018)
  
  //Three collocation points in cartesian coordinates
  private ArrayList<IPoint3d> collPointsListNatCoord = new ArrayList<>(); // inserted variable (Tiago 27-05-2018)
  
  //Five values: 1 in centroide an 4 in collocation points
  private ArrayList<Double> mFunctionValues = new ArrayList<>();
  
  //private ArrayList<IPoint3d>
  private ArrayList<IPoint3d> fourCollocPointsNatCoord = new ArrayList<>(); 

  // --------------------------------------------------------------------
  
  public ArrayList<IPoint3d> getCollPointsListNatCoord(){
    return this.collPointsListNatCoord;
  }
  
  public ArrayList<IPoint3d> getCollPointsListCartCoord(){
    return this.collPointsListCartCoord;
  }
  
  public ArrayList<IPoint3d> getIniFinDiscPointsCartCoord(){
    return this.iniFinDiscPointsCartCoord;
  }
  
  public ArrayList<Double> getMfunctionValues(){
    return this.mFunctionValues;
  }
  
  public ArrayList<IPoint3d> getFourCollocPointsNatCoord(){
    return this.fourCollocPointsNatCoord;
  }
  
  // --------------------------------------------------------------------
  
  /**
   * A method to set the array of node elements affected by displacement jump,
   * given the initial point of the discontinuity surface and its normal orientation.
   * Until now, valid only for 2D elements.
   * @param pinit An IPoint3d, the initial point
   * @param normal An IVector the normal to the discontinuity surface
   */
  public void setGeomIncAffectedByDispJump(IPoint3d pinit, IVector normal) {

    geomIncAffectedByDispJump.clear();

    IVector tang = new IVector(this.getAnalysisModel().getDominion());
    tang.setElement(0, normal.getElement(1));
    tang.setElement(1, -1.0 * normal.getElement(0));

    IVector vectorInit = new IVector(this.getAnalysisModel().getDominion());
    vectorInit.setElement(0,
        geomIncOfDiscontInitialEdge.get(1).getNode().getPoint().getX() - pinit.getX());
    vectorInit.setElement(1,
        geomIncOfDiscontInitialEdge.get(1).getNode().getPoint().getY() - pinit.getY());
    vectorInit.scale(1.0 / vectorInit.norm());

    double thetaInit = Math.atan2(vectorInit.getElement(1), vectorInit.getElement(0));
    double thetaTang = Math.atan2(tang.getElement(1), tang.getElement(0));

    if (thetaTang == thetaInit || thetaTang == (thetaInit + Math.PI) 
        || thetaTang == (thetaInit - Math.PI)) {
      System.out.print("\n Discontinuity surface coincident with the initial element edge. \n\n");
      throw new UnsupportedOperationException();
    }

    if ((thetaInit <= 0.0 && thetaTang > thetaInit && thetaTang < (thetaInit + Math.PI))
        || (thetaInit > 0.0 && (thetaTang > thetaInit || thetaTang < (thetaInit - Math.PI)))) {

      // (* Tangent pointing inside the element. *)

      for (int i = 0; i < this.getGeometricIncidences().size(); i++) {

        ElementNode node = this.getGeometricIncidences().get(i);

        if (!geomIncOfDiscontInitialEdge.contains(node)) {

          IVector vectorAux = new IVector(this.getAnalysisModel().getDominion());
          vectorAux.setElement(0, 
              this.getGeometricIncidences().get(i).getNode().getX() - pinit.getX());
          vectorAux.setElement(1, 
              this.getGeometricIncidences().get(i).getNode().getY() - pinit.getY());
          vectorAux.scale(1.0 / vectorAux.norm());

          double thetaAux = Math.atan2(vectorAux.getElement(1), vectorAux.getElement(0));

          if (thetaAux == thetaTang) {
            System.out.print("\n Discontinuity surface intercepting an element node. \n\n");
            throw new UnsupportedOperationException();
          }

          if ((thetaInit <= 0.0 && thetaAux > thetaTang) 
              || (thetaInit > 0.0 && thetaTang > 0.0 
                  && (thetaAux > thetaTang || thetaAux < (thetaInit - Math.PI))) 
              || (thetaInit > 0.0 && thetaTang < 0.0 
                  && (thetaAux > thetaTang && thetaAux < (thetaInit - Math.PI)))) {
            geomIncAffectedByDispJump.add(node);
          }

        }

      }

      geomIncAffectedByDispJump.add(geomIncOfDiscontInitialEdge.get(0));

    } else if ((thetaInit <= 0.0 && (thetaTang < thetaInit || thetaTang > (thetaInit + Math.PI)))
        || (thetaInit > 0.0 && thetaTang < thetaInit && thetaTang > (thetaInit - Math.PI))) {

      // (* tangent pointing outside the element. *)

      for (int i = 0; i < this.getGeometricIncidences().size(); i++) {

        ElementNode node = this.getGeometricIncidences().get(i);

        if (!geomIncOfDiscontInitialEdge.contains(node)) {

          IVector vectorAux = new IVector(this.getAnalysisModel().getDominion());
          vectorAux.setElement(0, 
              this.getGeometricIncidences().get(i).getNode().getX() - pinit.getX());
          vectorAux.setElement(1, 
              this.getGeometricIncidences().get(i).getNode().getY() - pinit.getY());
          vectorAux.scale(1.0 / vectorAux.norm());

          double thetaAux = Math.atan2(vectorAux.getElement(1), vectorAux.getElement(0));

          double thetaTangNeg = Math.atan2(-1.0 * tang.getElement(1), -1.0 * tang.getElement(0));

          if (thetaAux == thetaTang) {
            System.out.print("\n Discontinuity surface intercepting an element node. \n\n");
            throw new UnsupportedOperationException();
          }

          if ((thetaInit <= 0.0 && thetaAux < thetaTangNeg)
              || (thetaInit > 0.0 && thetaTangNeg > 0.0 
                  && thetaAux < thetaTangNeg && thetaAux > thetaInit)
              || (thetaInit > 0.0 && thetaTangNeg < 0.0 
                  && (thetaAux < thetaTangNeg || thetaAux > thetaInit))) {
            geomIncAffectedByDispJump.add(node);
          }

        }

      }

      geomIncAffectedByDispJump.add(geomIncOfDiscontInitialEdge.get(1));

    } else {
      
      System.out.print(
          "\n Error during determining element side affected by displacment jump. \n\n");
      throw new UnsupportedOperationException();
      
    }

  }

  /** Set the geometric incidences affected by the displacement jump.
   *  @param affIncidences The ArrayList with the affected incidences. */
  public void setGeomIncAffectedByDispJump(ArrayList<ElementNode> affIncidences) {
    for (int i = 0; i < affIncidences.size(); i++) {
      geomIncAffectedByDispJump.add(i, affIncidences.get(i));
    }
  }

  /** Get the geometric incidences affected by the displacement jump.
   *  @return geomIncAffectedByDispJump The ArrayList with the affected incidences. */
  public ArrayList<ElementNode> getGeomIncAffectedByDispJump() {
    return geomIncAffectedByDispJump;
  }

  /** Set the geometric incidences that define the initial element edge
   *  crossed by the discontinuity surface.
   *  @param initIncidences The ArrayList with the incidences. */
  public void setGeomIncOfDiscontInitialEdge(ArrayList<ElementNode> initIncidences) {
    for (int i = 0; i < initIncidences.size(); i++) {
      geomIncOfDiscontInitialEdge.add(i, initIncidences.get(i));
    }
  }

  /** Get the geometric incidences that define the initial element edge
   *  crossed by the discontinuity surface.
   *  @return geomIncOfDiscontInitialEdge The ArrayList with the incidences. */
  public ArrayList<ElementNode> getGeomIncOfDiscontInitialEdge() {
    return geomIncOfDiscontInitialEdge;
  }
  
  /**
   * A method to set geomIncOfDiscontFinalEdge,
   * the array of element nodes defining the element's edge
   * which is intercepted by the final point of the discontinuity segment, after the definition of
   * the element nodes affected by displacement jump.
   */
  private void setGeomIncOfDiscontFinalEdge() {

    for (int i = 0; i < this.getGeometricIncidences().size(); i++) {

      int jj = i + 1;
      if (i == (this.getGeometricIncidences().size() - 1)) {
        jj = 0;
      }

      if (!geomIncOfDiscontInitialEdge.contains(this.getGeometricIncidences().get(i))
          || !geomIncOfDiscontInitialEdge.contains(this.getGeometricIncidences().get(jj))) {

        int count = 0;
        if (geomIncAffectedByDispJump.contains(this.getGeometricIncidences().get(i))) {
          count++;
        }
        if (geomIncAffectedByDispJump.contains(this.getGeometricIncidences().get(jj))) {
          count++;
        }
        if (count == 1) {
          ArrayList<ElementNode> finalEdge = new ArrayList<ElementNode>();
          finalEdge.add(this.getGeometricIncidences().get(i));
          finalEdge.add(this.getGeometricIncidences().get(jj));
          setGeomIncOfDiscontFinalEdge(finalEdge);
        }

      }

    }

  }

  /** Set the geometric incidences that define the final element edge
   * crossed by the discontinuity surface.
   *  @param finalIncidences The ArrayList with the incidences. */
  public void setGeomIncOfDiscontFinalEdge(ArrayList<ElementNode> finalIncidences) {
    for (int i = 0; i < finalIncidences.size(); i++) {
      geomIncOfDiscontFinalEdge.add(i, finalIncidences.get(i));
    }
  }

  /** Get the geometric incidences that define the final element edge
   *  crossed by the discontinuity surface.
   *  @return geomIncOfDiscontFinalEdge The ArrayList with the incidences. */
  public ArrayList<ElementNode> getGeomIncOfDiscontFinalEdge() {
    return geomIncOfDiscontFinalEdge;
  }

  /** Set the 1D-coordinate for the initial discontinuity position.
   *  @param pos A double with the coordinate. */
  public void setInitDiscontPos(double pos) {
    initDiscontPos = pos;
  }

  /** Get the 1D-coordinate for the initial discontinuity position.
   *  @return initDiscontPos The double with the coordinate. */
  public double getInitDiscontPos() {
    return initDiscontPos;
  }

  /** Set the 1D-coordinate for the final discontinuity position.
   *  @param pos A double with the coordinate. */
  public void setFinalDiscontPos(double pos) {
    finalDiscontPos = pos;
  }

  /** Get the 1D-coordinate for the final discontinuity position.
   *  @return finalDiscontPos The double with the coordinate. */
  public double getFinalDiscontPos() {
    return finalDiscontPos;
  }

  /**
   * Initialize a cell with embedded discontinuity.
   * @param am AnalysisModel.
   * @param mat Material.
   * @param cm ConstitutiveModel.
   */
  public void init(AnalysisModel am, Material mat, ConstitutiveModel cm) {

    super.init();

    if (((BemNode) this.getIncidence().get(0).getNode()).getDgn() == null) {

      BemDegenerationForCsda dgn = 
          new  BemDegenerationForCsda(); // modified variable (Tiago 22-05-2018)
      
      dgn.setOriginalLabel("BEMDegenerationForCSDA");
      Representation rep = new Representation(cm, am);
      dgn.setMaterial(mat);
      rep.setCartesianCoords(this.getIncidence().get(0).getNode().getPoint());
      dgn.setRepresentation(rep);
      dgn.init(this.getInitialLocBandwidth());

      ((BemNode) this.getIncidence().get(0).getNode()).setDgn(dgn);

    }

  }

  /**
   * A method to track the discontinuity segment inside the element,
   * using a normal direction given by degeneration.
   * @param normal An IVector with the normal direction to the discontinuity surface
   */
  public void trackDiscontinuity(IVector normal) {

    IPoint3d pinit = getEdgePoint(geomIncOfDiscontInitialEdge, initDiscontPos);
    this.iniFinDiscPointsCartCoord.add(pinit); // inserted variable (Tiago)

    try {
      setGeomIncAffectedByDispJump(pinit, normal);
    } catch (Exception excep) {
      excep.printStackTrace();
    }

    setGeomIncOfDiscontFinalEdge();

    IPoint3d pfinal = getEdgeInterceptionPoint(pinit, normal);
    this.iniFinDiscPointsCartCoord.add(pfinal); // inserted variable (Tiago)

    setFinalDiscontPos(getEdgePoint1DCoord(geomIncOfDiscontFinalEdge, pfinal));

  }

  /**
   * A method to get the gradient of function Phi,
   * which limits the jump displacements effects inside this element.
   * @return gradPhi the IVector with gradient components.
   */
  public ArrayList<IVector> getGradPhiVector() {
    
    //-----------------------------------------------------------------------------------------------------------------------
    // 3 collocation points and 5 M function values
    //this.calcCollPointsCartCoord(); // Ok 2 collocation points
    //this.calcCollPointsNatCoord(); // Ok 3 points
    //this.calcMfunctionValues(); // 5 values
    //-----------------------------------------------------------------------------------------------------------------------
    
    //-----------------------------------------------------------------------------------------------------------------------
    // 5 collocation points and 5 M function values
    //this.calcCollPointsCartCoord();
    //this.calcMfunctionValues();
    //-----------------------------------------------------------------------------------------------------------------------
    
    //-----------------------------------------------------------------------------------------------------------------------
    //5 different collocation points and 5 M function values
    //this.calcCollPointsCartCoordFourDifferentPoints();
    //this.calcMfunctionValuesFourDifferentCollocationPoints();
    //-----------------------------------------------------------------------------------------------------------------------
    
    //-----------------------------------------------------------------------------------------------------------------------
    //null n Value and nodal points evaluation
    this.collPointsListNatCoord.add(new IPoint3d(-0.99,-0.99));
    this.collPointsListNatCoord.add(new IPoint3d(+0.99,-0.99));
    this.collPointsListNatCoord.add(new IPoint3d(+0.99,+0.99));
    this.collPointsListNatCoord.add(new IPoint3d(-0.99,+0.99));
    this.collPointsListNatCoord.add(new IPoint3d(0.0,0.0));
    //-----------------------------------------------------------------------------------------------------------------------
    
    double mFunctionValue;
    
    for(IPoint3d mFunctionPoint : this.collPointsListNatCoord){
      mFunctionValue = this.calcMfunction(mFunctionPoint);
      this.mFunctionValues.add(mFunctionValue);
    }

    
    //-----------------------------------------------------------------------------------------------------------------------
    
    ArrayList<IVector> gradPhiList = new ArrayList<IVector>(); // Ok

    IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix(); // Ok
    
    for (IPoint3d collPointNatCoord : this.collPointsListNatCoord) {
      
      IVector gradPhi = new IVector(this.getAnalysisModel().getDominion()); // Ok

      IMatrix matrixDerivShape = this.getGeometricShape()
          .getDerivedShapeFunction(new double[] {collPointNatCoord.getX(), collPointNatCoord.getY(), 0.0}, matrixNodalCartCoords);
      
      IMatrix matrixDxDeta = new IMatrix(matrixDerivShape.getNumRow(),
          matrixNodalCartCoords.getNumCol()); // Ok
      matrixDxDeta.mul(matrixDerivShape, matrixNodalCartCoords);  // Ok

      IVector vectorDphiDeta = new IVector(this.getAnalysisModel().getDominion()); // Ok
      for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
        for (int j = 0; j < geomIncAffectedByDispJump.size(); j++) {
          if (((BemNode) this.getGeometricIncidences().get(i).getNode())
              .coincides((BemNode) geomIncAffectedByDispJump.get(j).getNode())) {
            vectorDphiDeta.add(matrixDerivShape.getColumn(i));
          }
        }
      } 
      
      IMatrix matrixInvDxDeta = new IMatrix(matrixDxDeta.inverse());

      gradPhi.set(matrixInvDxDeta.mul(vectorDphiDeta));
      
      gradPhiList.add(gradPhi);
      
    }
   
    return gradPhiList;

  }
  
  // inserted method (Tiago 24-05-2018)
  
  public void calcCollPointsCartCoord(){
    
    IPoint3d initialDiscontPoint = this.iniFinDiscPointsCartCoord.get(0);
    
    IPoint3d finalDiscontPoint = this.iniFinDiscPointsCartCoord.get(1);
    
    IPoint3d initialCollPoint = new IPoint3d(); 
    
    IPoint3d finalCollPoint = new IPoint3d(); 
    
    initialCollPoint.setX(((finalDiscontPoint.getX() 
        - initialDiscontPoint.getX()) / 3) + initialDiscontPoint.getX());
    initialCollPoint.setY(((finalDiscontPoint.getY() 
        - initialDiscontPoint.getY()) / 3) + initialDiscontPoint.getY());
    
    finalCollPoint.setX((((finalDiscontPoint.getX()
        - initialDiscontPoint.getX()) / 3)*2) + initialDiscontPoint.getX());
    
    finalCollPoint.setY((((finalDiscontPoint.getY()
        - initialDiscontPoint.getY()) / 3)*2) + initialDiscontPoint.getY());
    
    this.collPointsListCartCoord.add(initialCollPoint);
    this.collPointsListCartCoord.add(finalCollPoint);
    
    //this.collPointsListCartCoordAux.add(initialCollPoint);
    //this.collPointsListCartCoordAux.add(finalCollPoint);
    
  } 
  
  public void calcCollPointsCartCoordFourDifferentPoints(){
    
    IPoint3d initialDiscontPoint = this.iniFinDiscPointsCartCoord.get(0);
    IPoint3d finalDiscontPoint = this.iniFinDiscPointsCartCoord.get(1);
    
    IPoint3d firstCollPoint = new IPoint3d(); 
    IPoint3d secondCollPoint = new IPoint3d(); 
    IPoint3d thirdCollPoint = new IPoint3d(); 
    IPoint3d fourthCollPoint = new IPoint3d(); 
    
    firstCollPoint.setX(((finalDiscontPoint.getX() 
        - initialDiscontPoint.getX()) / 5) + initialDiscontPoint.getX());
    firstCollPoint.setY(((finalDiscontPoint.getY() 
        - initialDiscontPoint.getY()) / 5) + initialDiscontPoint.getY());
    
    secondCollPoint.setX((((finalDiscontPoint.getX()
        - initialDiscontPoint.getX()) / 5)*2) + initialDiscontPoint.getX());
    secondCollPoint.setY((((finalDiscontPoint.getY()
        - initialDiscontPoint.getY()) / 5)*2) + initialDiscontPoint.getY());
    
    thirdCollPoint.setX((((finalDiscontPoint.getX()
        - initialDiscontPoint.getX()) / 5)*3) + initialDiscontPoint.getX());
    thirdCollPoint.setY((((finalDiscontPoint.getY()
        - initialDiscontPoint.getY()) / 5)*3) + initialDiscontPoint.getY());
    
    fourthCollPoint.setX((((finalDiscontPoint.getX()
        - initialDiscontPoint.getX()) / 5)*4) + initialDiscontPoint.getX());
    fourthCollPoint.setY((((finalDiscontPoint.getY()
        - initialDiscontPoint.getY()) / 5)*4) + initialDiscontPoint.getY());
    
    this.collPointsListCartCoord.add(firstCollPoint);
    this.collPointsListCartCoord.add(secondCollPoint);
    this.collPointsListCartCoord.add(thirdCollPoint);
    this.collPointsListCartCoord.add(fourthCollPoint);
    
  } 
   
  // inserted method (Tiago 25-05-2018)
  
  public void calcCollPointsNatCoord(){
    
    IPoint3d p;
    this.setShape(new BQ4());
    
    for(IPoint3d collPointCartCoord : this.collPointsListCartCoord){
      p = new IPoint3d();
      p = this.getNaturalCoords(collPointCartCoord);
      this.collPointsListNatCoord.add(p);
    }
    
    this.collPointsListNatCoord.add(new IPoint3d(0.0,0.0));
    this.setShape(new BQ1());
    
    //if(this.checkIfSquareCell() == true){
    //  this.calcNatCoordDiscontPoints(); 
    //  this.calcCollocPointsForSquareCell();
      //this.calcCollocPointsForSquareCellNew();
      //this.calcCollocPointsForSquareCellNew2();
   // }else{
      
     // for(IPoint3d collPointCartCoord : this.collPointsListCartCoord){
     //   p = new IPoint3d();
      //  x = collPointCartCoord.getX();
      //  y = collPointCartCoord.getY();
      //  xi = this.getNatCoordXiForNonSquareCell(x, y);
      //  eta = this.getNatCoordEtaForNonSquareCell(x, y);
      //  p.setX(xi);
      //  p.setY(eta);
     //   this.setShape(new BQ4());
     //   System.out.println(this.getShape().getType());
     //   p = this.getNaturalCoords(collPointCartCoord);
      //  this.setShape(new BQ1());
      //  this.collPointsListNatCoord.add(p);
      //}
      
      
      
    //}
     
  }
  
  public void calcCollPointsNatCoordOther(){
    
    IPoint3d p;
    this.setShape(new BQ4());
    
    for(IPoint3d collPointCartCoord : this.collPointsListCartCoord){
      p = new IPoint3d();
      p = this.getNaturalCoords(collPointCartCoord);
      this.collPointsListNatCoord.add(p);
    }
    
    this.collPointsListNatCoord.add(new IPoint3d(0.0,0.0));
    this.setShape(new BQ1());
    
    //if(this.checkIfSquareCell() == true){
    //  this.calcNatCoordDiscontPoints(); 
    //  this.calcCollocPointsForSquareCell();
      //this.calcCollocPointsForSquareCellNew();
      //this.calcCollocPointsForSquareCellNew2();
   // }else{
      
     // for(IPoint3d collPointCartCoord : this.collPointsListCartCoord){
     //   p = new IPoint3d();
      //  x = collPointCartCoord.getX();
      //  y = collPointCartCoord.getY();
      //  xi = this.getNatCoordXiForNonSquareCell(x, y);
      //  eta = this.getNatCoordEtaForNonSquareCell(x, y);
      //  p.setX(xi);
      //  p.setY(eta);
     //   this.setShape(new BQ4());
     //   System.out.println(this.getShape().getType());
     //   p = this.getNaturalCoords(collPointCartCoord);
      //  this.setShape(new BQ1());
      //  this.collPointsListNatCoord.add(p);
      //}
      
      
      
    //}
     
  }
  
  
  public double getNatCoordXiForNonSquareCell(double x, double y){
    
    double x1, x2, x3, x4, y1, y2, y3, y4; 
    
    double xi = 0;
    
    double aux1, aux2, aux3;
    
    IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    
    x1 = matrixNodalCartCoords.getElement(0, 0);
    x2 = matrixNodalCartCoords.getElement(1, 0);
    x3 = matrixNodalCartCoords.getElement(2, 0);
    x4 = matrixNodalCartCoords.getElement(3, 0);
    
    y1 = matrixNodalCartCoords.getElement(0, 1);
    y2 = matrixNodalCartCoords.getElement(1, 1);
    y3 = matrixNodalCartCoords.getElement(2, 1);
    y4 = matrixNodalCartCoords.getElement(3, 1);


    aux1 = (x1*y3 - x3*y1 - x1*y4 - x2*y3 + x3*y2 + x4*y1 + x2*y4 - x4*y2);
    aux2 = Math.sqrt(Math.pow(x,2)*Math.pow(y1,2) - 2*Math.pow(x,2)*y1*y2 + 2*Math.pow(x,2)*y1*y3 - 2*Math.pow(x,2)*y1*y4 + Math.pow(x,2)*Math.pow(y2,2) - 2*Math.pow(x,2)*y2*y3 + 2*Math.pow(x,2)*y2*y4 + 
           Math.pow(x,2)*Math.pow(y3,2) - 2*Math.pow(x,2)*y3*y4 + Math.pow(x,2)*Math.pow(y4,2) - 2*x*x1*y*y1 + 2*x*x1*y*y2 - 2*x*x1*y*y3 + 2*x*x1*y*y4 + 
           2*x*x1*y1*y3 + 2*x*x1*y2*y3 - 4*x*x1*y2*y4 - 2*x*x1*Math.pow(y3,2) + 2*x*x1*y3*y4 + 2*x*x2*y*y1 - 2*x*x2*y*y2 + 
           2*x*x2*y*y3 - 2*x*x2*y*y4 - 4*x*x2*y1*y3 + 2*x*x2*y1*y4 + 2*x*x2*y2*y4 + 2*x*x2*y3*y4 - 2*x*x2*Math.pow(y4,2) - 
           2*x*x3*y*y1 + 2*x*x3*y*y2 - 2*x*x3*y*y3 + 2*x*x3*y*y4 - 2*x*x3*Math.pow(y1,2) + 2*x*x3*y1*y2 + 2*x*x3*y1*y3 + 
           2*x*x3*y1*y4 - 4*x*x3*y2*y4 + 2*x*x4*y*y1 - 2*x*x4*y*y2 + 2*x*x4*y*y3 - 2*x*x4*y*y4 + 2*x*x4*y1*y2 - 
           4*x*x4*y1*y3 - 2*x*x4*Math.pow(y2,2) + 2*x*x4*y2*y3 + 2*x*x4*y2*y4 + Math.pow(x1,2)*Math.pow(y,2) - 2*Math.pow(x1,2)*y*y3 + Math.pow(x1,2)*Math.pow(y3,2) - 
           2*x1*x2*Math.pow(y,2) + 2*x1*x2*y*y3 + 2*x1*x2*y*y4 - 2*x1*x2*y3*y4 + 2*x1*x3*Math.pow(y,2) + 2*x1*x3*y*y1 - 4*x1*x3*y*y2 + 
           2*x1*x3*y*y3 - 4*x1*x3*y*y4 - 2*x1*x3*y1*y3 + 4*x1*x3*y2*y4 - 2*x1*x4*Math.pow(y,2) + 2*x1*x4*y*y2 + 2*x1*x4*y*y3 - 
           2*x1*x4*y2*y3 + Math.pow(x2,2)*Math.pow(y,2) - 2*Math.pow(x2,2)*y*y4 + Math.pow(x2,2)*Math.pow(y4,2) - 2*x2*x3*Math.pow(y,2) + 2*x2*x3*y*y1 + 2*x2*x3*y*y4 - 
           2*x2*x3*y1*y4 + 2*x2*x4*Math.pow(y,2) - 4*x2*x4*y*y1 + 2*x2*x4*y*y2 - 4*x2*x4*y*y3 + 2*x2*x4*y*y4 + 4*x2*x4*y1*y3 - 
           2*x2*x4*y2*y4 + Math.pow(x3,2)*Math.pow(y,2) - 2*Math.pow(x3,2)*y*y1 + Math.pow(x3,2)*Math.pow(y1,2) - 2*x3*x4*Math.pow(y,2) + 2*x3*x4*y*y1 + 2*x3*x4*y*y2 - 
           2*x3*x4*y1*y2 + Math.pow(x4,2)*Math.pow(y,2) - 2*Math.pow(x4,2)*y*y2 + Math.pow(x4,2)*Math.pow(y2,2));
    aux3 = x*y1 - x1*y - x*y2 + x2*y + x*y3 - x3*y - x*y4 + x4*y + x1*y4 - x2*y3 + x3*y2 - x4*y1;
 
    xi = -(aux3+aux2)/aux1;
    
    return xi;
    
  }
  
  public double getNatCoordEtaForNonSquareCell(double x, double y){
    
    double eta, x1, x2, x3, x4, y1, y2, y3, y4; 
    
    double aux1, aux2, aux3, aux4;
    
    IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    
    x1 = matrixNodalCartCoords.getElement(0, 0);
    x2 = matrixNodalCartCoords.getElement(1, 0);
    x3 = matrixNodalCartCoords.getElement(2, 0);
    x4 = matrixNodalCartCoords.getElement(3, 0);
    
    y1 = matrixNodalCartCoords.getElement(0, 1);
    y2 = matrixNodalCartCoords.getElement(1, 1);
    y3 = matrixNodalCartCoords.getElement(2, 1);
    y4 = matrixNodalCartCoords.getElement(3, 1);
    
    aux1 = (2*x*y1 - 2*x1*y - 2*x*y2 + 2*x2*y + 2*x*y3 + x1*y2 - x2*y1 - 2*x3*y - 
            2*x*y4 + 2*x4*y + x1*y4 - x2*y3 + x3*y2 - x4*y1 + x3*y4 - x4*y3)/(x1*y2 - 
            x2*y1 - x1*y3 + x3*y1 + x2*y4 - x4*y2 - x3*y4 + x4*y3);
        
    aux2 = x*y1 - x1*y - x*y2 + x2*y + x*y3 - x3*y - x*y4 + x4*y + x1*y4 - x2*y3 + x3*y2 - x4*y1;
    
    aux3 = Math.sqrt(Math.pow(x,2)*Math.pow(y1,2) - 2*Math.pow(x,2)*y1*y2 + 
         2*Math.pow(x,2)*y1*y3 - 2*Math.pow(x,2)*y1*y4 + Math.pow(x,2)*Math.pow(y2,2) - 
         2*Math.pow(x,2)*y2*y3 + 2*Math.pow(x,2)*y2*y4 + Math.pow(x,2)*Math.pow(y3,2) - 
         2*Math.pow(x,2)*y3*y4 + Math.pow(x,2)*Math.pow(y4,2) - 2*x*x1*y*y1 + 2*x*x1*y*y2 - 
         2*x*x1*y*y3 + 2*x*x1*y*y4 + 2*x*x1*y1*y3 + 2*x*x1*y2*y3 - 4*x*x1*y2*y4 - 2*x*x1*Math.pow(y3,2) + 
         2*x*x1*y3*y4 + 2*x*x2*y*y1 - 2*x*x2*y*y2 + 2*x*x2*y*y3 - 2*x*x2*y*y4 - 4*x*x2*y1*y3 + 2*x*x2*y1*y4 + 
         2*x*x2*y2*y4 + 2*x*x2*y3*y4 - 2*x*x2*Math.pow(y4,2) - 2*x*x3*y*y1 + 2*x*x3*y*y2 - 2*x*x3*y*y3 + 
         2*x*x3*y*y4 - 2*x*x3*Math.pow(y1,2) + 2*x*x3*y1*y2 + 2*x*x3*y1*y3 + 2*x*x3*y1*y4 - 4*x*x3*y2*y4 + 
         2*x*x4*y*y1 - 2*x*x4*y*y2 + 2*x*x4*y*y3 - 2*x*x4*y*y4 + 2*x*x4*y1*y2 - 4*x*x4*y1*y3 - 
         2*x*x4*Math.pow(y2,2) + 2*x*x4*y2*y3 + 2*x*x4*y2*y4 + Math.pow(x1,2)*Math.pow(y,2) - 
         2*Math.pow(x1,2)*y*y3 + Math.pow(x1,2)*Math.pow(y3,2) - 2*x1*x2*Math.pow(y,2) + 2*x1*x2*y*y3 + 
         2*x1*x2*y*y4 - 2*x1*x2*y3*y4 + 2*x1*x3*Math.pow(y,2) + 2*x1*x3*y*y1 - 4*x1*x3*y*y2 + 
         2*x1*x3*y*y3 - 4*x1*x3*y*y4 - 2*x1*x3*y1*y3 + 4*x1*x3*y2*y4 - 2*x1*x4*Math.pow(y,2) + 
         2*x1*x4*y*y2 + 2*x1*x4*y*y3 - 2*x1*x4*y2*y3 + Math.pow(x2,2)*Math.pow(y,2) - 
         2*Math.pow(x2,2)*y*y4 + Math.pow(x2,2)*Math.pow(y4,2) - 2*x2*x3*Math.pow(y,2) + 2*x2*x3*y*y1 + 2*x2*x3*y*y4 - 
         2*x2*x3*y1*y4 + 2*x2*x4*Math.pow(y,2) - 4*x2*x4*y*y1 + 2*x2*x4*y*y2 - 4*x2*x4*y*y3 + 
         2*x2*x4*y*y4 + 4*x2*x4*y1*y3 - 2*x2*x4*y2*y4 + Math.pow(x3,2)*Math.pow(y,2) - 
         2*Math.pow(x3,2)*y*y1 + Math.pow(x3,2)*Math.pow(y1,2) - 2*x3*x4*Math.pow(y,2) + 
         2*x3*x4*y*y1 + 2*x3*x4*y*y2 - 2*x3*x4*y1*y2 + Math.pow(x4,2)*Math.pow(y,2) - 
         2*Math.pow(x4,2)*y*y2 + Math.pow(x4,2)*Math.pow(y2,2));
    
    aux4 = (x1*y2 - x2*y1 - x1*y3 + x3*y1 + x2*y4 - x4*y2 - x3*y4 + x4*y3);
    
    eta = aux1 - ((aux2+aux3)/aux4);
    
    return eta;
    
  }
  
 public void calcMfunctionValues(){
  
    ArrayList<IPoint3d> mFunctionPointsCartCoord = this.calcMfunctionPointsCartCoord(); // 4 points
    
    //this.collPointsListCartCoord = this.calcMfunctionPointsCartCoord();

    //ArrayList<IPoint3d> mFunctionPointsNatCoord = new ArrayList<>();
    
    IPoint3d pNatCoord;
    
    this.setShape(new BQ4());
    
    for(IPoint3d collPointCartCoord : mFunctionPointsCartCoord){
      pNatCoord = new IPoint3d();
      pNatCoord = this.getNaturalCoords(collPointCartCoord);
      this.collPointsListNatCoord.add(pNatCoord);
      //mFunctionPointsNatCoord.add(pNatCoord);
    }
    
    this.collPointsListNatCoord.add(new IPoint3d(0.0, 0.0));
    
    this.setShape(new BQ1());
    
    double mFunctionValue = 0.0;
    
    for(IPoint3d p : this.collPointsListNatCoord){
      
      mFunctionValue = this.calcMfunction(p);
      
      this.mFunctionValues.add(mFunctionValue);
      
    }
              
  }
 
 public void calcMfunctionValuesFourDifferentCollocationPoints(){
   
  // IPoint3d p;
   
   this.setShape(new BQ4()); 
   
   //for(IPoint3d collPointCartCoord : this.collPointsListCartCoord){
   //  p = this.getNaturalCoords(collPointCartCoord);
   //  this.collPointsListNatCoord.add(p);
   //}
   
  // this.collPointsListNatCoord.add(new IPoint3d(0.0, 0.0));
   
   //------------------------------------------------------------------------------------------------------------
   
   ArrayList<IPoint3d> mFunctionPointsCartCoord = this.calcMfunctionPointsCartCoord(); // 4 points
   
   double mFunctionValue = 0.0;
   
   IPoint3d pNatCoord;
   
   for(IPoint3d mFunctionPoint : mFunctionPointsCartCoord){
     pNatCoord = this.getNaturalCoords(mFunctionPoint);
     this.collPointsListNatCoord.add(pNatCoord); //------
     mFunctionValue = this.calcMfunction(pNatCoord);
     this.mFunctionValues.add(mFunctionValue);
   }
   
   this.collPointsListNatCoord.add(new IPoint3d(0.0, 0.0));
   
   IPoint3d centroidePoint = new IPoint3d(0.0,0.0);
   
   double mCentroide = this.calcMfunction(centroidePoint);
   
   this.mFunctionValues.add(mCentroide);
   
   this.setShape(new BQ1());
         
 }
 
 public void calcMfunctionValuesOther(){
   
   ArrayList<IPoint3d> mFunctionPointsCartCoord = this.calcMfunctionPointsCartCoord(); // 4 points
   
   //this.collPointsListCartCoord = this.calcMfunctionPointsCartCoord();

   //ArrayList<IPoint3d> mFunctionPointsNatCoord = new ArrayList<>();
   
   IPoint3d pNatCoord;
   
   this.setShape(new BQ4());
   
   for(IPoint3d collPointCartCoord : mFunctionPointsCartCoord){
     pNatCoord = new IPoint3d();
     pNatCoord = this.getNaturalCoords(collPointCartCoord);
     this.collPointsListNatCoord.add(pNatCoord);
     //mFunctionPointsNatCoord.add(pNatCoord);
   }
   
   this.collPointsListNatCoord.add(new IPoint3d(0.0, 0.0));
   
   this.setShape(new BQ1());
   
   double mFunctionValue = 0.0;
   
   for(IPoint3d p : this.collPointsListNatCoord){
     
     mFunctionValue = this.calcMfunction(p);
     
     this.mFunctionValues.add(mFunctionValue);
     
   }
             
 }
 
 
  public ArrayList<IPoint3d> calcMfunctionPointsNatCoord(){
    
    ArrayList<IPoint3d> mFunctionPoints = new ArrayList<>();
    double lengthFactor;
    double discLength;
    
    IPoint3d pInitialDisc, pFinalDisc, pInitialColloc, pFinalColloc;
    
    if(this.checkIfSquareCell() == true){
      pInitialDisc = this.iniFinDiscPointsNatCoord.get(0);
      pFinalDisc = this.iniFinDiscPointsNatCoord.get(1);
      pInitialColloc = this.collPointsListNatCoord.get(0);
      pFinalColloc = this.collPointsListNatCoord.get(1);
    }else{
      pInitialDisc = this.iniFinDiscPointsCartCoord.get(0);
      pFinalDisc = this.iniFinDiscPointsCartCoord.get(1);
      pInitialColloc = this.collPointsListCartCoord.get(0);
      pFinalColloc = this.collPointsListCartCoord.get(1);
    }
    
    discLength = Math.sqrt(Math.pow(pFinalDisc.getX() - pInitialDisc.getX(), 2) + 
        Math.pow(pFinalDisc.getY() - pInitialDisc.getY(), 2));
    lengthFactor = discLength/100;
     
    double x1r, y1r, x2r, y2r;
    double x1, x2, x3, x4, y1, y2, y3, y4;
    double x, y;
     
    x1r = pFinalDisc.getX() - pInitialColloc.getX();
    y1r = pFinalDisc.getY() - pInitialColloc.getY();
    x2r = pFinalDisc.getX() - pFinalColloc.getX();
    y2r = pFinalDisc.getY() - pFinalColloc.getY();
     
    x1 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x1r, 2)/Math.pow(y1r, 2)))) + pInitialColloc.getX();
    y1 = (-(x1r/y1r)*(x1-pInitialColloc.getX()))+pInitialColloc.getY();
    IPoint3d p1 = new IPoint3d(x1,y1);
    mFunctionPoints.add(p1);
     
    x2 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x1r, 2)/Math.pow(y1r, 2)))) + pInitialColloc.getX();
    y2 = (-(x1r/y1r)*(x2-pInitialColloc.getX()))+pInitialColloc.getY();
    IPoint3d p2 = new IPoint3d(x2,y2);
    mFunctionPoints.add(p2);
    
    x3 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x2r, 2)/Math.pow(y2r, 2)))) + pFinalColloc.getX();
    y3 = (-(x2r/y2r)*(x3-pFinalColloc.getX()))+pFinalColloc.getY();
    IPoint3d p3 = new IPoint3d(x3,y3);
    mFunctionPoints.add(p3);
     
    x4 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x2r, 2)/Math.pow(y2r, 2)))) + pFinalColloc.getX();
    y4 = (-(x2r/y2r)*(x4-pFinalColloc.getX()))+pFinalColloc.getY();
    IPoint3d p4 = new IPoint3d(x4,y4);
    mFunctionPoints.add(p4);

     if(this.checkIfSquareCell() == false){
       
       double e, n;
       ArrayList<IPoint3d> aux = new ArrayList<>();
       
       for(IPoint3d p : mFunctionPoints){
         e = this.getNatCoordXiForNonSquareCell(p.getX(), p.getY());
         n = this.getNatCoordEtaForNonSquareCell(p.getX(), p.getY());
         aux.add(new IPoint3d(e,n));
       }
       
       aux.add(new IPoint3d(0.0,0.0));
       return aux;
       
     }else{
       mFunctionPoints.add(new IPoint3d(0.0, 0.0));
       return mFunctionPoints;
     }
     
  }
  
  public ArrayList<IPoint3d> calcMfunctionPointsCartCoord(){
    
    ArrayList<IPoint3d> mFunctionPoints = new ArrayList<>();
    double lengthFactor;
    double discLength;
    
    IPoint3d pInitialDisc, pFinalDisc;
    IPoint3d pFirstColloc, pSecondColloc, pThirdColloc, pFourthColloc;

    pInitialDisc = this.iniFinDiscPointsCartCoord.get(0);
    pFinalDisc = this.iniFinDiscPointsCartCoord.get(1);
    
    pFirstColloc = this.collPointsListCartCoord.get(0);
    pSecondColloc = this.collPointsListCartCoord.get(1);
    pThirdColloc = this.collPointsListCartCoord.get(2);
    pFourthColloc = this.collPointsListCartCoord.get(3);

    discLength = Math.sqrt(Math.pow(pFinalDisc.getX() - pInitialDisc.getX(), 2) + Math.pow(pFinalDisc.getY() - pInitialDisc.getY(), 2));
    lengthFactor = discLength/50;
    //double lengthFactor1 = discLength/20;
    //double lengthFactor2 = discLength/100;
    //double lengthFactor3 = discLength/500;
    //double lengthFactor4 = discLength/2000;
     
    double x1r, y1r, x2r, y2r, x3r, y3r, x4r, y4r;
    double x1, x2, x3, x4, y1, y2, y3, y4;
    double xAux, yAux;
     
    x1r = pFinalDisc.getX() - pFirstColloc.getX();
    y1r = pFinalDisc.getY() - pFirstColloc.getY();
    
    x2r = pFinalDisc.getX() - pSecondColloc.getX();
    y2r = pFinalDisc.getY() - pSecondColloc.getY();
    
    x3r = pFinalDisc.getX() - pThirdColloc.getX();
    y3r = pFinalDisc.getY() - pThirdColloc.getY();
    
    x4r = pFinalDisc.getX() - pFourthColloc.getX();
    y4r = pFinalDisc.getY() - pFourthColloc.getY();
    
    x1 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x1r, 2)/Math.pow(y1r, 2)))) + pFirstColloc.getX();
    y1 = (-(x1r/y1r)*(x1-pFirstColloc.getX()))+pFirstColloc.getY();
    
    x2 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x2r, 2)/Math.pow(y2r, 2)))) + pSecondColloc.getX();
    y2 = (-(x2r/y2r)*(x2-pSecondColloc.getX()))+pSecondColloc.getY();
    
    x3 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x3r, 2)/Math.pow(y3r, 2)))) + pThirdColloc.getX();
    y3 = (-(x3r/y3r)*(x3-pThirdColloc.getX()))+pThirdColloc.getY();

    x4 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x4r, 2)/Math.pow(y4r, 2)))) + pFourthColloc.getX();
    y4 = (-(x4r/y4r)*(x4-pFourthColloc.getX()))+pFourthColloc.getY();
    
    xAux = x1 - pFirstColloc.getX();
    yAux = y1 - pFirstColloc.getY();
    
    if(((xAux*y1r)-(yAux*x1r)) < 0){
      x1 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x1r, 2)/Math.pow(y1r, 2)))) + pFirstColloc.getX();
      y1 = (-(x1r/y1r)*(x1-pFirstColloc.getX()))+pFirstColloc.getY(); 
    }
    
    xAux = x2 - pSecondColloc.getX();
    yAux = y2 - pSecondColloc.getY();
    
    if(((xAux*y2r)-(yAux*x2r)) > 0){
      x2 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x2r, 2)/Math.pow(y2r, 2)))) + pSecondColloc.getX();
      y2 = (-(x2r/y2r)*(x2-pSecondColloc.getX()))+pSecondColloc.getY();
    } 
    
    xAux = x3 - pThirdColloc.getX();
    yAux = y3 - pThirdColloc.getY();
    
    if(((xAux*y3r)-(yAux*x3r)) < 0){
      x3 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x3r, 2)/Math.pow(y3r, 2)))) + pThirdColloc.getX();
      y3 = (-(x3r/y3r)*(x3-pThirdColloc.getX()))+pThirdColloc.getY();
    }
    
    xAux = x4 - pFourthColloc.getX();
    yAux = y4 - pFourthColloc.getY();
    
    if(((xAux*y4r)-(yAux*x4r)) > 0){
      x4 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x4r, 2)/Math.pow(y4r, 2)))) + pFourthColloc.getX();
      y4 = (-(x4r/y4r)*(x4-pFourthColloc.getX()))+pFourthColloc.getY();
    }
    
    IPoint3d p1 = new IPoint3d(x1,y1);
    mFunctionPoints.add(p1);
    
    IPoint3d p2 = new IPoint3d(x2,y2);
    mFunctionPoints.add(p2);
    
    IPoint3d p3 = new IPoint3d(x3,y3);
    mFunctionPoints.add(p3);
    
    IPoint3d p4 = new IPoint3d(x4,y4);
    mFunctionPoints.add(p4);

    return mFunctionPoints;
     
  }
  
  public ArrayList<IPoint3d> calcMfunctionPointsNatCoordNew(){
    
    ArrayList<IPoint3d> mFunctionPoints = new ArrayList<>();
    double lengthFactor;
    double discLength;
    
    IPoint3d pInitialDisc, pFinalDisc, pc1, pc2, pc3, pc4;
    
    if(this.checkIfSquareCell() == true){
      pInitialDisc = this.iniFinDiscPointsNatCoord.get(0);
      pFinalDisc = this.iniFinDiscPointsNatCoord.get(1);
      pc1 = this.collPointsListNatCoord.get(0);
      pc2 = this.collPointsListNatCoord.get(1);
      pc3 = this.collPointsListNatCoord.get(2);
      pc4 = this.collPointsListNatCoord.get(3);
    }else{
      pInitialDisc = this.iniFinDiscPointsCartCoord.get(0);
      pFinalDisc = this.iniFinDiscPointsCartCoord.get(1);
      pc1 = this.collPointsListCartCoord.get(0);
      pc2 = this.collPointsListCartCoord.get(1);
      pc3 = this.collPointsListCartCoord.get(2);
      pc4 = this.collPointsListCartCoord.get(3);
    }
    
    discLength = Math.sqrt(Math.pow(pFinalDisc.getX() - pInitialDisc.getX(), 2) + 
        Math.pow(pFinalDisc.getY() - pInitialDisc.getY(), 2));
    lengthFactor = discLength/10;
     
    double x1r, y1r, x2r, y2r, x3r, y3r, x4r, y4r;
    double x1, x2, x3, x4, y1, y2, y3, y4;
    double x, y;
     
    x1r = pFinalDisc.getX() - pc1.getX();
    y1r = pFinalDisc.getY() - pc1.getY();
    
    x2r = pFinalDisc.getX() - pc2.getX();
    y2r = pFinalDisc.getY() - pc2.getY();
    
    x3r = pFinalDisc.getX() - pc3.getX();
    y3r = pFinalDisc.getY() - pc3.getY();
    
    x4r = pFinalDisc.getX() - pc4.getX();
    y4r = pFinalDisc.getY() - pc4.getY();
     
    x1 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x1r, 2)/Math.pow(y1r, 2)))) + pc1.getX();
    y1 = (-(x1r/y1r)*(x1-pc1.getX()))+pc1.getY();
    IPoint3d p1 = new IPoint3d(x1,y1);
    mFunctionPoints.add(p1);
     
    x2 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x2r, 2)/Math.pow(y2r, 2)))) + pc2.getX();
    y2 = (-(x2r/y2r)*(x2-pc2.getX()))+pc2.getY();
    IPoint3d p2 = new IPoint3d(x2,y2);
    mFunctionPoints.add(p2);
    
    x3 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x3r, 2)/Math.pow(y3r, 2)))) + pc3.getX();
    y3 = (-(x3r/y3r)*(x3-pc3.getX()))+pc3.getY();
    IPoint3d p3 = new IPoint3d(x3,y3);
    mFunctionPoints.add(p3);
     
    x4 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x4r, 2)/Math.pow(y4r, 2)))) + pc4.getX();
    y4 = (-(x4r/y4r)*(x4-pc4.getX()))+pc4.getY();
    IPoint3d p4 = new IPoint3d(x4,y4);
    mFunctionPoints.add(p4);

     if(this.checkIfSquareCell() == false){
       
       double e, n;
       ArrayList<IPoint3d> aux = new ArrayList<>();
       
       for(IPoint3d p : mFunctionPoints){
         e = this.getNatCoordXiForNonSquareCell(p.getX(), p.getY());
         n = this.getNatCoordEtaForNonSquareCell(p.getX(), p.getY());
         aux.add(new IPoint3d(e,n));
       }
       
       aux.add(new IPoint3d(0.0,0.0));
       return aux;
       
     }else{
       mFunctionPoints.add(new IPoint3d(0.0, 0.0));
       return mFunctionPoints;
     }
     
  }
  
  public ArrayList<IPoint3d> calcMfunctionPointsNatCoordNew2(){
    
    ArrayList<IPoint3d> mFunctionPoints = this.collPointsListCartCoord;

     if(this.checkIfSquareCell() == false){
       
       double e, n;
       ArrayList<IPoint3d> aux = new ArrayList<>();
       
       for(IPoint3d p : mFunctionPoints){
         e = this.getNatCoordXiForNonSquareCell(p.getX(), p.getY());
         n = this.getNatCoordEtaForNonSquareCell(p.getX(), p.getY());
         aux.add(new IPoint3d(e,n));
       }
       
       aux.add(new IPoint3d(0.0,0.0));
       return aux;
       
     }else{
       mFunctionPoints = this.collPointsListNatCoord;
       mFunctionPoints.add(new IPoint3d(0.0,0.0));
       return mFunctionPoints;
     }
     
  }
  
  
  public IPoint3d calcCartesianCoord(IPoint3d pNatCoord){
    
    IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    
    double m1, m2, m3, m4, e, n;
    
    e = pNatCoord.getX();
    n = pNatCoord.getY();
    
    m1 = (0.25)*(1-e)*(1-n);
    m2 = (0.25)*(1+e)*(1-n);
    m3 = (0.25)*(1+e)*(1+n);
    m4 = (0.25)*(1-e)*(1+n);
    
    IMatrix mMatrix = new IMatrix(2,8);
    
    mMatrix.setElement(0, 0, m1);
    mMatrix.setElement(1, 1, m1);
    mMatrix.setElement(0, 2, m2);
    mMatrix.setElement(1, 3, m2);
    mMatrix.setElement(0, 4, m3);
    mMatrix.setElement(1, 5, m3);   
    mMatrix.setElement(0, 6, m4);
    mMatrix.setElement(1, 7, m4);
    
    IVector nodalCoordVector = new IVector(8);
    
    nodalCoordVector.setElement(0, matrixNodalCartCoords.getElement(0, 0));
    nodalCoordVector.setElement(1, matrixNodalCartCoords.getElement(0, 1));
    nodalCoordVector.setElement(2, matrixNodalCartCoords.getElement(1, 0));
    nodalCoordVector.setElement(3, matrixNodalCartCoords.getElement(1, 1));
    nodalCoordVector.setElement(4, matrixNodalCartCoords.getElement(2, 0));
    nodalCoordVector.setElement(5, matrixNodalCartCoords.getElement(2, 1));
    nodalCoordVector.setElement(6, matrixNodalCartCoords.getElement(3, 0));
    nodalCoordVector.setElement(7, matrixNodalCartCoords.getElement(3, 1));
    
    IVector cartCoord = mMatrix.mul(nodalCoordVector);
    
    IPoint3d cartPoint = new IPoint3d(cartCoord.getElement(0),cartCoord.getElement(1));
    
    return cartPoint;
     
  }
  
  
  public double calcMfunction(IPoint3d pNatCoord){
    
    IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    
    IPoint3d cartCoordPoint = this.calcCartesianCoord(pNatCoord);

    double x, y, xdi, ydi, xdf, ydf, xd, yd;
    double mFunction = 0;

    xdi = this.iniFinDiscPointsCartCoord.get(0).getX();
    ydi = this.iniFinDiscPointsCartCoord.get(0).getY();
    
    xdf = this.iniFinDiscPointsCartCoord.get(1).getX();
    ydf = this.iniFinDiscPointsCartCoord.get(1).getY();
    
    x = cartCoordPoint.getX() - xdi; 
    y = cartCoordPoint.getY() - ydi;
    xd = xdf - xdi;
    yd = ydf - ydi;

    double verifyPoinPosition = (x*yd) - (y*xd);
    
    double xNodalCartCoord, yNodalCartCoord, dAux;
    
    for(int i=0; i<4; i++){
      
      xNodalCartCoord = matrixNodalCartCoords.getElement(i, 0) - xdi;
      yNodalCartCoord = matrixNodalCartCoords.getElement(i, 1) - ydi;
       
     dAux = (xNodalCartCoord*yd) - (yNodalCartCoord*xd);
     
     if(dAux > 0){
       
       if(i == 0){
         mFunction = mFunction + (0.25*(1-pNatCoord.getX())*(1-pNatCoord.getY()));
       }else if(i == 1){
         mFunction = mFunction + (0.25*(1+pNatCoord.getX())*(1-pNatCoord.getY()));
       }else if(i == 2){
         mFunction = mFunction + (0.25*(1+pNatCoord.getX())*(1+pNatCoord.getY()));
       }else if(i == 3){
         mFunction = mFunction + (0.25*(1-pNatCoord.getX())*(1+pNatCoord.getY()));
       }
       
     }
     
    }
    
    if(verifyPoinPosition > 0){
      mFunction = mFunction - 1; 
    }
    
    return mFunction;
    
  }
  
  public boolean checkIfSquareCell(){
    
    IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    boolean equalSides = false;
    boolean squareCell = false;
    double d;
    double xi, xf, yi, yf;
    ArrayList<Double> distance = new ArrayList<>();
    
    for(int i=0; i<matrixNodalCartCoords.getNumRow(); i++){

      if(i==0){
        xi = matrixNodalCartCoords.getElement(3, 0);
        yi = matrixNodalCartCoords.getElement(3, 1);
        xf = matrixNodalCartCoords.getElement(i, 0);
        yf = matrixNodalCartCoords.getElement(i, 1);
      }else{
        xi = matrixNodalCartCoords.getElement(i-1, 0);
        yi = matrixNodalCartCoords.getElement(i-1, 1);
        xf = matrixNodalCartCoords.getElement(i, 0);
        yf = matrixNodalCartCoords.getElement(i, 1);
      }
      
      d = Math.sqrt(Math.pow(xf-xi, 2)+Math.pow(yf-yi, 2));
      
      distance.add(d);
      
    }
    
    if(distance.get(0).equals(distance.get(1)) && distance.get(2).equals(distance.get(3))){
      if(distance.get(0).equals(distance.get(3))){
        equalSides = true;
      }
    }
    
    double x1, x2, x4, y1, y2, y4;
    
    x1 = matrixNodalCartCoords.getElement(0, 0);
    y1 = matrixNodalCartCoords.getElement(0, 1);
    x2 = matrixNodalCartCoords.getElement(1, 0);
    y2 = matrixNodalCartCoords.getElement(1, 1);
    x4 = matrixNodalCartCoords.getElement(3, 0);
    y4 = matrixNodalCartCoords.getElement(3, 1);
    
    double isOrtogonal = ((x2-x1)*(x4-x1))+((y2-y1)*(y4-y1));
    
    if(equalSides == true && isOrtogonal == 0.0){
      squareCell = true;
    }
    
    return squareCell;
  }
  
  public void calcNatCoordDiscontPoints(){
    
    IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    
    Double x1, x2, x3, x4, y1, y2, y3, y4;
    
    x1 = matrixNodalCartCoords.getElement(0, 0);
    x2 = matrixNodalCartCoords.getElement(1, 0);
    x3 = matrixNodalCartCoords.getElement(2, 0);
    x4 = matrixNodalCartCoords.getElement(3, 0);
    y1 = matrixNodalCartCoords.getElement(0, 1);
    y2 = matrixNodalCartCoords.getElement(1, 1);
    y3 = matrixNodalCartCoords.getElement(2, 1);
    y4 = matrixNodalCartCoords.getElement(3, 1);
    
    Double xi = this.geomIncOfDiscontInitialEdge.get(0).getNode().getPoint().getX();
    Double yi = this.geomIncOfDiscontInitialEdge.get(0).getNode().getPoint().getY();
    
    Double xf = this.geomIncOfDiscontFinalEdge.get(0).getNode().getPoint().getX();
    Double yf = this.geomIncOfDiscontFinalEdge.get(0).getNode().getPoint().getY();
    
    //BigDecimal initialEdgeX = new BigDecimal("this.geomIncOfDiscontInitialEdge.get(0).getNode().getPoint().getX()");
    //BigDecimal initialEdgeY = new BigDecimal("this.geomIncOfDiscontInitialEdge.get(0).getNode().getPoint().getY()");
    
    //BigDecimal x1 = new BigDecimal("x1Aux");
    //BigDecimal x2 = new BigDecimal("x2Aux");
    //BigDecimal x3 = new BigDecimal("x3Aux");
    //BigDecimal x4 = new BigDecimal("x4Aux");
    //BigDecimal y1 = new BigDecimal("y1Aux");
    //BigDecimal y2 = new BigDecimal("y2Aux");
    //BigDecimal y3 = new BigDecimal("y3Aux");
    //BigDecimal y4 = new BigDecimal("y4Aux");
    
    System.out.println(this.geomIncOfDiscontInitialEdge.get(0).getLabel());
    System.out.println(this.geomIncOfDiscontInitialEdge.get(1).getLabel());
    
    System.out.println(this.geomIncOfDiscontFinalEdge.get(0).getLabel());
    System.out.println(this.geomIncOfDiscontFinalEdge.get(1).getLabel());
    
    //this.geomIncOfDiscontInitialEdge.get(0).getLabel().equals("1");
    IPoint3d pi = new IPoint3d();
    IPoint3d pf = new IPoint3d();
    
    if(xi.equals(x1) && yi.equals(y1)){
       pi.setY(-1.0);
       pi.setX((this.initDiscontPos-0.5)*2);
    }else if(xi.equals(x2) && yi.equals(y2)){
       pi.setX(+1.0);
       pi.setY((this.initDiscontPos-0.5)*2); 
    }else if(xi.equals(x3) && yi.equals(y3)){
       pi.setY(+1.0);
       pi.setX((this.initDiscontPos-0.5)*-2); 
    }else if(xi.equals(x4) && yi.equals(y4)){
       pi.setX(-1.0); 
       pi.setY((this.initDiscontPos-0.5)*-2);
    }
    
    //------------------------------------------------------------------------------------------------------------------
    
    if(xf.equals(x1) && yf.equals(y1)){
        pf.setY(-1.0);
        pf.setX((this.finalDiscontPos-0.5)*2); 
     }else if(xf.equals(x2) && yf.equals(y2)){
        pf.setX(+1.0);
        pf.setY((this.finalDiscontPos-0.5)*2); 
     }else if(xf.equals(x3) && yf.equals(y3)){
        pf.setY(+1.0);
        pf.setX((this.finalDiscontPos-0.5)*-2); 
     }else if(xf.equals(x4) && yf.equals(y4)){
        pf.setX(-1.0); 
        pf.setY((this.finalDiscontPos-0.5)*-2); 
     }
    
    this.iniFinDiscPointsNatCoord.add(pi);
    this.iniFinDiscPointsNatCoord.add(pf);
    
  }
  
  public void calcCollocPointsForSquareCell(){
    
    IPoint3d p1 = new IPoint3d();
    IPoint3d p2 = new IPoint3d();
    IPoint3d pi = this.iniFinDiscPointsNatCoord.get(0);
    IPoint3d pf = this.iniFinDiscPointsNatCoord.get(1);
    
    double x1, x2, y1, y2;
    
    x1 = ((pf.getX()-pi.getX())/3)+pi.getX();
    y1 = ((pf.getY()-pi.getY())/3)+pi.getY();
    x2 = (((pf.getX()-pi.getX())/3)*2)+pi.getX();
    y2 = (((pf.getY()-pi.getY())/3)*2)+pi.getY();
    
    p1.setX(x1);
    p1.setY(y1);
    p2.setX(x2);
    p2.setY(y2);

    this.collPointsListNatCoord.add(p1);
    this.collPointsListNatCoord.add(p2);
 
  }
  
  public void calcCollocPointsForSquareCellNew(){
    
    IPoint3d p1 = new IPoint3d();
    IPoint3d p2 = new IPoint3d();
    IPoint3d p3 = new IPoint3d();
    IPoint3d p4 = new IPoint3d();
    IPoint3d pi = this.iniFinDiscPointsNatCoord.get(0);
    IPoint3d pf = this.iniFinDiscPointsNatCoord.get(1);
    
    double x1, y1, x2, y2, x3, y3, x4, y4;
    
    x1 = ((pf.getX()-pi.getX())/5)+pi.getX();
    y1 = ((pf.getY()-pi.getY())/5)+pi.getY();
    p1.setX(x1);
    p1.setY(y1);
    
    x2 = (((pf.getX()-pi.getX())/5)*2)+pi.getX();
    y2 = (((pf.getY()-pi.getY())/5)*2)+pi.getY();
    p2.setX(x2);
    p2.setY(y2);
    
    x3 = (((pf.getX()-pi.getX())/5)*3)+pi.getX();
    y3 = (((pf.getY()-pi.getY())/5)*3)+pi.getY();
    p3.setX(x3);
    p3.setY(y3);
    
    x4 = (((pf.getX()-pi.getX())/5)*4)+pi.getX();
    y4 = (((pf.getY()-pi.getY())/5)*4)+pi.getY();
    p4.setX(x4);
    p4.setY(y4);

    this.collPointsListNatCoord.add(p1);
    this.collPointsListNatCoord.add(p2);
    this.collPointsListNatCoord.add(p3);
    this.collPointsListNatCoord.add(p4);
 
  }
  
  public void calcCollocPointsForSquareCellNew2(){
    
    
    double x1, y1, x2, y2, x3, y3, x4, y4;
    
    x1 = -1.0;
    y1 = -1.0;
        
    x2 = 1.0;
    y2 = -1.0;
    
    x3 = 1.0;
    y3 = 1.0;
    
    x4 = -1.0;
    y4 = 1.0;
    
    IPoint3d p1 = new IPoint3d(); 
    IPoint3d p2 = new IPoint3d(); 
    IPoint3d p3 = new IPoint3d(); 
    IPoint3d p4 = new IPoint3d(); 
    
    p1.setX(((x3 - x1) / 3) + x1);
    p1.setY(((y3 - y1) / 3) + y1);
    
    p3.setX((((x3 - x1) / 3)*2) + x1);
    p3.setY((((y3 - y1) / 3)*2) + y1);
    
    p2.setX(((x4 - x2) / 3) + x2);
    p2.setY(((y4 - y2) / 3) + y2);
    
    p4.setX((((x4 - x2) / 3)*2) + x2);
    p4.setY((((y4 - y2) / 3)*2) + y2);

    this.collPointsListNatCoord.add(p1);
    this.collPointsListNatCoord.add(p2);
    this.collPointsListNatCoord.add(p3);
    this.collPointsListNatCoord.add(p4);
 
  }

  /**
   * A method to return a cartesian point of an element edge
   * given the edge's incidences and the 1D-coordinate, between 0 and 1.
   * @param edgeNodes An array of element nodes, defining the edge.
   * @param position A double with the 1D-coordinate.
   * @return A IPoint3d.
   */
  private IPoint3d getEdgePoint(ArrayList<ElementNode> edgeNodes, double position) {

    double[] p1 = edgeNodes.get(0).getPoint().getCoords();
    double[] p2 = edgeNodes.get(edgeNodes.size() - 1).getPoint().getCoords();
    for (int i = 0; i < p1.length; i++) {
      p1[i] = p1[i] + (position * (p2[i] - p1[i]));
    }
    return new IPoint3d(p1);

  }

  /**
   * A method to return an edge element 1D-coordinate (a double between 0 and 1),
   * corresponding to a given a cartesian point.
   * The edge's incidences may also be given as a parameter.
   * @param edgeNodes An array of element nodes, defining the edge.
   * @param point The reference point.
   * @return A double with the 1D-coordinate.
   */
  private double getEdgePoint1DCoord(ArrayList<ElementNode> edgeNodes, IPoint3d point) {

    double edgeLength = edgeNodes.get(0).getPoint()
        .distance(edgeNodes.get(edgeNodes.size() - 1).getPoint());
    double d1 = point.distance(edgeNodes.get(0).getPoint());
    double d2 = point.distance(edgeNodes.get(edgeNodes.size() - 1).getPoint());

    if (d1 + d2 - edgeLength < 0.001 * edgeLength) {
      return (d1 / edgeLength);
    } else {
      System.out.print("\n Error during evaluating an element edge 1D-coordinate: "
          + "the given point is not on the edge. \n\n");
      throw new UnsupportedOperationException();
    }

  }

  /**
   * A method to determine the intersection between the discontinuity surface
   * and the final element edge, i.e.,
   * the ending point of the discontinuity segment inside the element.
   * Note: it is necessary that the array with the geometric incidences defining the final edge,
   * geomIncOfDiscontFinalEdge, have been filled.
   * @param dip An IPoint3d with initial point of the discontinuity segment inside the element.
   * @param vNormal An IVector with the normal direction to the discontinuity surface.
   * @return An IPoint with final point of the discontinuity segment inside the element.
   */
  private IPoint3d getEdgeInterceptionPoint(IPoint3d dip, IVector normal) {

    double zero = +1.e-10;

    IPoint3d dp = new IPoint3d(dip.getX() + normal.getElement(1), 
        dip.getY() - normal.getElement(0));
    IPoint3d ep1 = geomIncOfDiscontFinalEdge.get(0).getNode().getPoint();
    IPoint3d ep2 = geomIncOfDiscontFinalEdge.get(1).getNode().getPoint();
   
    if (Math.abs(dip.getX() - dp.getX()) > zero && Math.abs(ep1.getX() - ep2.getX()) > zero) {

      double da = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
      double db = dip.getY() - (da * dip.getX());

      double ea = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
      double eb = ep1.getY() - (ea * ep1.getX());

      double coordX = (eb - db) / (da - ea);
      double coordY = (da * coordX) + db;

      return new IPoint3d(coordX, coordY);

    } else if (Math.abs(dip.getX() - dp.getX()) <= zero) {

      double ea = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
      double eb = ep1.getY() - (ea * ep1.getX());

      return new IPoint3d(dip.getX(), (ea * dip.getX()) + eb);

    } else if (Math.abs(ep1.getX() - ep2.getX()) <= zero) {

      double da = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
      double db = dip.getY() - (da * dip.getX());

      return new IPoint3d(ep1.getX(), (da * ep1.getX()) + db);

    } else {

      System.out.print("\n Error during evaluating interception of discontinuity line "
          + "and the final element edge: both paralell to Y-axis. \n\n");
      throw new UnsupportedOperationException();

    }

  }

  /**
   * A method to return the discontinuity direction based on initial 
   * and final points of the discontinuity segment.
   * @return An IVector.
   */
  public IVector getDiscontinuityDirection() {
    IPoint3d pinit = getEdgePoint(geomIncOfDiscontInitialEdge, initDiscontPos);
    IPoint3d pfinal = getEdgePoint(geomIncOfDiscontFinalEdge, finalDiscontPos);
    IVector dir = new IVector(3);
    for (int i = 0; i < dir.getSize(); i++) {
      dir.setElement(i, pfinal.getCoords()[i] - pinit.getCoords()[i]);
    }
    return dir;
  }

  /**
   * A method to return a point, in global coordinates, of the element's edge
   * intercepted by the final  point of the discontinuity segment.
   * @param pos A double The relative position.
   * @return An IPoint3d.
   */
  public IPoint3d getFinalDiscontPoint(double pos) {
    IPoint3d point = getEdgePoint(geomIncOfDiscontFinalEdge, pos);
    return point;
  }

  /**
   * A method to return the final discontinuity edge size.
   * @return A double.
   */
  public double getFinalDiscontinuityEdgeLength() {
    double length = geomIncOfDiscontFinalEdge.get(0).getPoint()
        .distance(geomIncOfDiscontFinalEdge.get(1).getPoint());
    return length;
  }

  /**
   * A method to return define an initial value for localization bandwidth.
   * @return A double.
   */
  public double getInitialLocBandwidth() {
    return (this.getElementMeanLengthOfSides());
  }

}

