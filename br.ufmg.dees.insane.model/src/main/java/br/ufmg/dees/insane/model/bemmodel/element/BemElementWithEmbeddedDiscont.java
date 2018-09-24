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
import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMOliver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMSimoJu;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsdaLinearDisplacements;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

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
  
  /** A list of nodes for displacement jump evaluation. */
  private ArrayList<ElementNode> jumpEvaluationIncidences = new ArrayList<ElementNode>();
  
  //initial and final discontinuities points in natural coordinates
  //private ArrayList<IPoint3d> iniFinDiscPointsNatCoord = new ArrayList<>(); // inserted variable (Tiago 08-06-2018)
  
  //Two collocation points in cartesian coordinates
  //private ArrayList<IPoint3d> collPointsListCartCoord = new ArrayList<>(); // inserted variable (Tiago 28-05-2018)
  
  //Three collocation points in cartesian coordinates
  //private ArrayList<IPoint3d> collPointsListNatCoord = new ArrayList<>(); // inserted variable (Tiago 27-05-2018)
  
  //Five values: 1 in centroide an 4 in collocation points
  //private ArrayList<Double> mFunctionValues = new ArrayList<Double>();
  
  //private ArrayList<IVector> gradPhiVectorList = new ArrayList<IVector>();
  
  private IVector geometricGradientVector = new IVector(2);
  
  private ArrayList<IMatrix> mInterfaceEtList = new ArrayList<IMatrix>();
  
  // --------------------------------------------------------------------
  
  private IVector displJump = new IVector(8); 
  
  private double tolerance = 0.0001;

  private int maxIter = 1000; 
  
  private boolean conv = false;
  
  private IVector discontNormal = new IVector(2);
  
  private double discontBandwidth;
  
  private boolean discontActive = false;
  
  private final double zero = 1e-10;
  
  private IVector prevDiscontNormal = new IVector(2);
  
  // --------------------------------------------------------------------
  
  /** Set the list of nodes for displacement jump evaluation.
   *  @param jumpEvaluationIncidences A arrayList of ElementNodes. */
  public void setJumpEvaluationIncidences(ArrayList<ElementNode> jumpEvaluationIncidences) {
    this.jumpEvaluationIncidences = jumpEvaluationIncidences;
  }

  /** Get the list of nodes for displacement jump evaluation.
   *  @return jumpEvaluationIncidences A arrayList of ElementNodes. */
  public ArrayList<ElementNode> getJumpEvaluationIncidences() {
    return this.jumpEvaluationIncidences;
  }
  
  public void setMinterfaceEtList(ArrayList<IMatrix> mInterfaceEtList) {
    this.mInterfaceEtList = mInterfaceEtList;
  }

  public ArrayList<IMatrix> getMinterfaceEtList() {
    return this.mInterfaceEtList;
  }
  
  /** Set the convergence status for displacement jump evaluation.
   *  @param convergence A boolean. */
  public void setConvergence(boolean convergence) {
    conv = convergence;
  }

  /** Get the convergence status for displacement jump evaluation.
   *  @return conv A boolean. */
  public boolean getConvergence() {
    return conv;
  }
  
  /**
   * Set the discontActive status.
   * @param active A boolean.
   */
  public void setDiscontActiveStatus(boolean active) {
    discontActive = active;
  }

  /**
   * Get the discontActive status.
   * @return discontActive A boolean.
   */
  public boolean getDiscontActiveStatus() {
    return discontActive;
  }
  
  /** Set the normal vector to the discontinuity surface.
   *  @param normal An IVector. */
  public void setDiscontinuityNormalVector(IVector normal) {
    discontNormal.setSize(normal.getSize());
    discontNormal.set(normal);
  }

  /** Get the normal vector to the discontinuity surface.
   *  @return discontNormal An IVector. */
  public IVector getDiscontinuityNormalVector() {
    return discontNormal;
  }
  
  /** Set the discontinuity bandwidth where the dissipative effects are distributed.
   *  @param k A double. */
  public void setDiscontinuityBandwidth(double k) {
    discontBandwidth = k;
  }

  /** Get the discontinuity bandwidth where the dissipative effects are distributed.
   *  @return discontBandwidth A double. */
  public double getDiscontinuityBandwidth() {
    return discontBandwidth;
  }
  
  /** Set the previous normal vector to the discontinuity surface.
   *  @param normal An IVector. */
  public void setPrevDiscontinuityNormalVector(IVector normal) {
    prevDiscontNormal.setSize(normal.getSize());
    prevDiscontNormal.set(normal);
  }

  /** Get the previous normal vector to the discontinuity surface.
   *  @return prevDiscontNormal An IVector. */
  public IVector getPrevDiscontinuityNormalVector() {
    return prevDiscontNormal;
  }
  
  /** Set the displacement jump vector.
   *  @param ujump An IVector. */
  public void setDisplacementJumpVector(IVector ujump) {
    displJump.setSize(ujump.getSize());
    displJump.set(ujump);
  }

  /** Get the displacement jump vector.
   *  @return displJump An IVector. */
  public IVector getDisplacementJumpVector() {
    return displJump;
  }

  /** Set the geometric gradient vector.
   *  @param dphi An IVector. */
  public void setGeometricGradientVector(IVector dphi) {
    geometricGradientVector.setSize(dphi.getSize());
    geometricGradientVector.set(dphi);
  }

  /** Get the geometric gradient vector.
   *  @return geometricGradient An IVector. */
  public IVector getGeometricGradientVector() {
    return geometricGradientVector;
  }
  
  /** Set the tolerance for displacement jump evaluation.
   *  @param tol A double. */
  public void setTolerance(double tol) {
    tolerance = tol;
  }

  /** Get the tolerance for displacement jump evaluation.
   *  @return tolerance A double. */
  public double getTolerance() {
    return tolerance;
  }

  /** Set the maximum number of iterations for displacement jump evaluation.
   *  @param iter An integer. */
  public void setMaximumNumberOfIterations(int iter) {
    maxIter = iter;
  }

  /** Get the maximum number of iterations for displacement jump evaluation.
   *  @return maxIter An integer. */
  public int getMaximumNumberOfIterations() {
    return maxIter;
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
          new BemDegenerationForCsda();
      
      dgn.setOriginalLabel("BEMDegenerationForCSDA");
      Representation rep = new Representation(cm, am);
      dgn.setMaterial(mat);
      rep.setCartesianCoords(this.getIncidence().get(0).getNode().getPoint());
      dgn.setRepresentation(rep); 
      this.init(this.getInitialLocBandwidth(), dgn);

      ((BemNode) this.getIncidence().get(0).getNode()).setDgn(dgn);

    }

  }
  
  /** 
   * Initialization defining the parameter:
   * 
   * <p>k: localization bandwidth,
   * 
   * @param k a double.
   */
  public void init(double k, BemDegenerationForCsda dgn) { // inserted method 01-08-2018
    this.setGeometricGradientVector(new IVector(dgn.getRepresentation().getAnalysisModel().getDominion())); // modified 01-08-2018
    this.setDiscontinuityBandwidth(k);
    //this.setDisplacementJumpVector(new IVector(
    //    this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDisplacementJumpVector(new IVector(8)); // modified Tiago 11-06-2018
    this.setDiscontinuityNormalVector(new IVector(
        dgn.getRepresentation().getAnalysisModel().getDominion())); // modified 01-08-2018
    ((DamageLawExponentialForCsda) dgn.getMaterial().getDamageLaw()).setL(k); // modified 01-08-2018
    ((PrescribedDegeneration) dgn).init(); // modified 01-08-2018
  }

  /**
   * A method to track the discontinuity segment inside the element,
   * using a normal direction given by degeneration.
   * @param normal An IVector with the normal direction to the discontinuity surface
   * @throws Exception 
   */
  public void trackDiscontinuity() throws Exception { // modified 01-08-2018

    IPoint3d pinit = getEdgePoint(geomIncOfDiscontInitialEdge, initDiscontPos);

    try {
      setGeomIncAffectedByDispJump(pinit, discontNormal);
    } catch (Exception excep) {
      excep.printStackTrace();
    }

    setGeomIncOfDiscontFinalEdge();

    IPoint3d pfinal = getEdgeInterceptionPoint(pinit, discontNormal);

    setFinalDiscontPos(getEdgePoint1DCoord(geomIncOfDiscontFinalEdge, pfinal));
    
    fillJumpEvaluationIncidences(pinit, pfinal);

  }
  
  public void fillJumpEvaluationIncidences(IPoint3d pinit, IPoint3d  pfinal) throws Exception{

    double dx = (pfinal.getX() - pinit.getX()) / (this.getGeometricIncidences().size() + 1);
    double dy = (pfinal.getY() - pinit.getY()) / (this.getGeometricIncidences().size() + 1);

    for(int i=0; i<this.getGeometricIncidences().size(); i++){
      
     IPoint3d p = new IPoint3d(dx*(i+1) + pinit.getX(), dy*(i+1) + pinit.getY());      
     BemNode node = new BemNode(p);
     ElementNode elemNode = new ElementNode(node);
     this.jumpEvaluationIncidences.add(elemNode);
     
    }
    
  }
  
  /**
   * Initialize jump evaluation incidences
   * @param am AnalysisModel.
   * @param mat Material.
   * @param cm ConstitutiveModel.
   * @throws Exception 
   */
  public void initJumpEvaluationIncidences(Model model) throws Exception {
    
    AnalysisModel am = model.getGlobalAnalysisModel();
    ConstitutiveModel cm = model.getConstitutiveModelsList().get(0);
    
    for(ElementNode e : jumpEvaluationIncidences){
      
      if ((((BemNode) e.getNode()).getDgn()) == null) {
        
        Material mat = Material.createInstance(model.getMaterialsList().get(0).getLabel());
        mat.setMaterialValues(model.getMaterialsList().get(0).getMaterialValues());
        double gf = ((DamageLawExponentialForCsda) model
            .getMaterialsList().get(0).getDamageLaw()).getGf();
        double ro = ((DamageLawExponentialForCsda) model
            .getMaterialsList().get(0).getDamageLaw()).getRo();
        double kparam = ((DamageLawExponentialForCsda) model
            .getMaterialsList().get(0).getDamageLaw()).getK();
        double beta = ((DamageLawExponentialForCsda) model
            .getMaterialsList().get(0).getDamageLaw()).getBeta();
        boolean sd = ((DamageLawExponentialForCsda) model
            .getMaterialsList().get(0).getDamageLaw()).getDirectStrongDiscontRegime();
        mat.setDamageLaw(new DamageLawExponentialForCsda(gf, ro, kparam, beta, sd));

        BemDegenerationForCsda dgn = new BemDegenerationForCsda();
        
        dgn.setOriginalLabel("BEMDegenerationForCSDA");
        Representation rep = new Representation(cm, am);
        dgn.setMaterial(mat);
        rep.setCartesianCoords(e.getNode().getPoint());
        dgn.setRepresentation(rep);
        ((PrescribedDegeneration) dgn).init(); // modified 01-08-2018
        ((BemNode) e.getNode()).setDgn(dgn);   
        
      }
      
    }
    
  }
  
//--------------------------------------------------------------------

 // (* Methods to evaluate the displacement jump. *)

 /**
  * A method to evaluates the displacement jump components using Newton's iterative method.
  * @param e An IVector with the current regular part of strain.
  * @throws Exception An exception can be thrown.
  */
 public void updateDisplacementJump(IVector e) throws Exception {

   int j = 0;
   IVector duJump = new IVector(displJump.getSize());
   this.setConvergence(false);

   do {
     j++;
     if (j > maxIter) {
       System.out.print("\n Non-convergence during displacement jump evaluation. \n\n");
       break;
     }

     IVector f = this.getResidualDiscontEquilibriumVector(e);
     
     f.scale(-1.0);
     IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
     double det = dfdu.determinantLU(); 
     if (Math.abs(det) < 1e-6) {
     System.out.print("Matrix singular!!! ..............................");

     }

     //System.out.println(dfdu.determinantLU()); 
     duJump.set(new LinearEquationSystems().croutSolver(dfdu, f));
     displJump.add(duJump);

     if (displJump.norm() > zero) {
       if ((duJump.norm() / displJump.norm()) < tolerance) {
         this.setConvergence(true);
       }
     } else {
       if ((duJump.norm() / zero) < tolerance) {
         this.setConvergence(true);
       }
     }
   } while (!conv);

 }
 
 /**
  * A method to evaluates the residual equilibrium vector in the discontinuity surface.
  * @param regStrain An IVector with the regular and continuous part of the strain.
  * @return resDiscontEqVector An IVector with the residual vector.
  * @throws Exception An Exception can be thrown.
  */
 public IVector getResidualDiscontEquilibriumVector(IVector regStrain) throws Exception { // Verified in 27/06/2018
   
   Representation repr = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getRepresentation();
   
   AnalysisModel am = repr.getAnalysisModel(); 
   
   IMatrix matrixNc = ((BemAnalysisModel) am)
       .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); 
   
   IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
   
   mbNcT.transpose(); 
   
   //-----------------------------------------------------------------------------------

   IVector aVectorTotal = new IVector(8);
   
   IMatrix cMatrixTotal = new IMatrix(8,8);
   
   IVector stressTotal = new IVector(12);

   IMatrix mbNctTotal = new IMatrix(8,12);
   
   //-----------------------------------------------------------------------------------
   
   for(int i=0; i<jumpEvaluationIncidences.size(); i++){
     
     ElementNode elementNode = jumpEvaluationIncidences.get(i);
     
     this.setShape(new BQ4());
     
     IPoint3d incidencePoint = this.getNaturalCoords(elementNode.getNode().getPoint());
     
     this.setShape(new BQ1());
     
     IMatrix matrixEo = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel().
         getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());
     
     IVector graPhiVector = this.getGradPhiVector(incidencePoint);
     
     IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
         .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
     
     double mFunctionValue = this.calcMfunction(incidencePoint);
     
     //-----------------------------------------------------------------------------------
     
     IMatrix mMatrix = this.calcMmatrix(incidencePoint);
   
     IMatrix mGradMatrix = this.calcMgradMatrix(incidencePoint);
   
     IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(incidencePoint);
     
     //----------------------------------------------------------------------------------- aKvector
     
     IMatrix aKvectorAux1 = mbNcT.mul2(matrixEo);
     
     IVector aKvector = aKvectorAux1.mul(regStrain);

     //----------------------------------------------------------------------------------- aKmatrix
   
     IMatrix aKmatrixAux1 = mbNcT.mul2(matrixEo);
     
     IMatrix aKmatrixAux2 = aKmatrixAux1.mul2(gradPhiMatrix);
     
     IMatrix aKmatrix = aKmatrixAux2.mul2(mMatrix);
     
     //----------------------------------------------------------------------------------- bKmatrix

     IMatrix bKmatrixAux1 = mbNcT.mul2(matrixEo);
     
     IMatrix bKmatrixAux2 = bKmatrixAux1.mul2(natCoordGradMatrix);
     
     IMatrix bKmatrixAux3 = bKmatrixAux2.mul2(mGradMatrix);
     
     IMatrix bKmatrix = bKmatrixAux3.scale2(mFunctionValue);
     
     //----------------------------------------------------------------------------------- cKmatrix
     
     IMatrix cKmatrixAux1 = aKmatrix.scale2(-1.0);

     IMatrix cKmatrix = bKmatrix.add2(cKmatrixAux1);
   
     //----------------------------------------------------------------------------------- interfaceStress
   
     IVector interfaceStrain = new IVector(regStrain);
     
     IMatrix InterfaceStrainAux11 = gradPhiMatrix.mul2(mMatrix);
     
     IVector InterfaceStrainAux12 = InterfaceStrainAux11.mul(displJump);
     
     IVector InterfaceStrainAux1 = InterfaceStrainAux12.scale2(-1.0);
     
   
     IMatrix InterfaceStrainAux21 = natCoordGradMatrix.mul2(mGradMatrix);
     
     IVector InterfaceStrainAux22 = InterfaceStrainAux21.mul(displJump);
     
     IVector InterfaceStrainAux2 = InterfaceStrainAux22.scale2(mFunctionValue);
     
     
     IMatrix InterfaceStrainAux31 = matrixNc.mul2(mMatrix);
     
     IVector InterfaceStrainAux32 = InterfaceStrainAux31.mul(displJump);
     
     IVector InterfaceStrainAux3 = InterfaceStrainAux32.scale2(1/discontBandwidth);


     interfaceStrain.add(InterfaceStrainAux1);
     
     interfaceStrain.add(InterfaceStrainAux2);
     
     interfaceStrain.add(InterfaceStrainAux3);
     
     
     IVector interfaceStress = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getCm().mountDualInternalVariableVector(interfaceStrain, 
       ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel(),
       ((BemNode) elementNode.getNode()).getDgn().getMaterial(), 
       ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getConstitutiveVariables(), 
       ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getPreviousVariables());
   
     interfaceStress = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel().
       modifyDualInternalVariablesVector(interfaceStress,
       ((BemNode) elementNode.getNode()).getDgn().getGeometricProperties());
   
   //-----------------------------------------------------------------------------------
   
     aVectorTotal.setElement(2*i, aKvector.getElement(0));
     aVectorTotal.setElement((2*i)+1, aKvector.getElement(1));
   
     for(int j=0; j<8; j++){
       cMatrixTotal.setElement(2*i, j, cKmatrix.getElement(0, j));
       cMatrixTotal.setElement((2*i)+1, j, cKmatrix.getElement(1, j));
     }
   
     stressTotal.setElement(3*i,     interfaceStress.getElement(0));
     stressTotal.setElement((3*i)+1, interfaceStress.getElement(1));
     stressTotal.setElement((3*i)+2, interfaceStress.getElement(2));
   
     mbNctTotal.setElement(2*i,      3*i,    mbNcT.getElement(0, 0));
     mbNctTotal.setElement(2*i,     (3*i)+1, mbNcT.getElement(0, 1));
     mbNctTotal.setElement(2*i,     (3*i)+2, mbNcT.getElement(0, 2));
     mbNctTotal.setElement((2*i)+1,  3*i,    mbNcT.getElement(1, 0));
     mbNctTotal.setElement((2*i)+1, (3*i)+1, mbNcT.getElement(1, 1));
     mbNctTotal.setElement((2*i)+1, (3*i)+2, mbNcT.getElement(1, 2));

   }
   
   IVector resDiscontEqVector = new IVector(aVectorTotal);
   
   IVector resDiscontEqVectorAux1 = cMatrixTotal.mul(displJump);
   
   IVector resDiscontEqVectorAux21 = mbNctTotal.mul(stressTotal);
   
   IVector resDiscontEqVectorAux2 =  resDiscontEqVectorAux21.scale2(-1.0);
   
   resDiscontEqVector.add(resDiscontEqVectorAux1);
   
   resDiscontEqVector.add(resDiscontEqVectorAux2);

   return resDiscontEqVector;

 }
 
 /**
  * A method to evaluates the tangential operator for linearization of the
  * discontinuity surface equilibrium equation, used in Newton's method.
  * @return An IMatrix.
  * @throws Exception An Exception can be thrown.
  */
 public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception { // Verified in 27/06/2018
   
   Representation repr = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getRepresentation(); 
   
   AnalysisModel am = repr.getAnalysisModel(); 
   
   IMatrix matrixNc = ((BemAnalysisModel) am)
       .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); 
   
   IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
   
   mbNcT.transpose();
   
   //-----------------------------------------------------------------------------------
   
   IMatrix cMatrixTotal = new IMatrix(8,8);

   IMatrix mbNctTotal = new IMatrix(8,12);
   
   IMatrix residualDerivedStressTotal = new IMatrix(12,8);
   
   IMatrix derivedStressTotal = new IMatrix(12,12);
   
   //-----------------------------------------------------------------------------------
   
   for(int i=0; i<jumpEvaluationIncidences.size(); i++){
     
     ElementNode elementNode = jumpEvaluationIncidences.get(i);
     
     this.setShape(new BQ4());
     
     IPoint3d incidencePoint = this.getNaturalCoords(elementNode.getNode().getPoint());
     
     this.setShape(new BQ1());
     
     IVector graPhiVector = this.getGradPhiVector(incidencePoint);
     
     IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
         .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
     
     IMatrix matrixEo = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel().
         getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());

     double mFunctionValue = this.calcMfunction(incidencePoint);

     //-----------------------------------------------------------------------------------
     
     IMatrix mMatrix = this.calcMmatrix(incidencePoint);
   
     IMatrix mGradMatrix = this.calcMgradMatrix(incidencePoint);
   
     IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(incidencePoint);
   
     //----------------------------------------------------------------------------------- aKmatrix
     
     IMatrix aKmatrixAux1 = mbNcT.mul2(matrixEo);
     
     IMatrix aKmatrixAux2 = aKmatrixAux1.mul2(gradPhiMatrix);
     
     IMatrix aKmatrix = aKmatrixAux2.mul2(mMatrix);
     
     //----------------------------------------------------------------------------------- bKmatrix

     IMatrix bKmatrixAux1 = mbNcT.mul2(matrixEo);
     
     IMatrix bKmatrixAux2 = bKmatrixAux1.mul2(natCoordGradMatrix);
     
     IMatrix bKmatrixAux3 = bKmatrixAux2.mul2(mGradMatrix);
     
     IMatrix bKmatrix = bKmatrixAux3.scale2(mFunctionValue);
     
     //----------------------------------------------------------------------------------- cKmatrix
     
     IMatrix cKmatrixAux1 = aKmatrix.scale2(-1.0);

     IMatrix cKmatrix = bKmatrix.add2(cKmatrixAux1);
   
    //-----------------------------------------------------------------------------------
   
     for(int j=0; j<8; j++){
       cMatrixTotal.setElement(2*i, j, cKmatrix.getElement(0, j));
       cMatrixTotal.setElement((2*i)+1, j, cKmatrix.getElement(1, j));
     }
   
     //-----------------------------------------------------------------------------------
     
     IMatrix residualDerivedStressAux11 = natCoordGradMatrix.mul2(mGradMatrix);
     
     IMatrix residualDerivedStressAux1 = residualDerivedStressAux11.scale2(mFunctionValue);
   

     IMatrix residualDerivedStressAux21 = matrixNc.mul2(mMatrix);
     
     IMatrix residualDerivedStressAux2 = residualDerivedStressAux21.scale2(1/discontBandwidth);
     

     IMatrix residualDerivedStressAux31 = gradPhiMatrix.mul2(mMatrix);
     
     IMatrix residualDerivedStressAux3 = residualDerivedStressAux31.scale2(-1.0);
     
   
     IMatrix residualDerivedStress = new IMatrix(residualDerivedStressAux1);
     
     residualDerivedStress.add(residualDerivedStressAux2);
     
     residualDerivedStress.add(residualDerivedStressAux3);
   
   //------------------------------------------------------------------------------- 
   
     for(int j=0; j<8; j++){
       residualDerivedStressTotal.setElement(3*i, j,     residualDerivedStress.getElement(0, j));
       residualDerivedStressTotal.setElement((3*i)+1, j, residualDerivedStress.getElement(1, j));
       residualDerivedStressTotal.setElement((3*i)+2, j, residualDerivedStress.getElement(2, j));
     }
   
   //------------------------------------------------------------------------------- 
     IMatrix matrixInterfaceEt = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getCm()
         .mountCt(((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel(), 
                  ((BemNode) elementNode.getNode()).getDgn().getMaterial(),   
                  ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getConstitutiveVariables()); 
   
     matrixInterfaceEt = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel()
         .modifyDualInternalVariablesOperator(matrixInterfaceEt, ((BemNode) elementNode.getNode()).getDgn().getGeometricProperties());

     derivedStressTotal.setElement(3*i, 3*i,     matrixInterfaceEt.getElement(0, 0)); 
     derivedStressTotal.setElement(3*i, (3*i)+1, matrixInterfaceEt.getElement(0, 1));
     derivedStressTotal.setElement(3*i, (3*i)+2, matrixInterfaceEt.getElement(0, 2));
     derivedStressTotal.setElement((3*i)+1, 3*i,     matrixInterfaceEt.getElement(1, 0));
     derivedStressTotal.setElement((3*i)+1, (3*i)+1, matrixInterfaceEt.getElement(1, 1));
     derivedStressTotal.setElement((3*i)+1, (3*i)+2, matrixInterfaceEt.getElement(1, 2));
     derivedStressTotal.setElement((3*i)+2, 3*i,     matrixInterfaceEt.getElement(2, 0));
     derivedStressTotal.setElement((3*i)+2, (3*i)+1, matrixInterfaceEt.getElement(2, 1));
     derivedStressTotal.setElement((3*i)+2, (3*i)+2, matrixInterfaceEt.getElement(2, 2));
   
   //------------------------------------------------------------------------------- 
   
     mbNctTotal.setElement(2*i,      3*i,    mbNcT.getElement(0, 0));
     mbNctTotal.setElement(2*i,     (3*i)+1, mbNcT.getElement(0, 1));
     mbNctTotal.setElement(2*i,     (3*i)+2, mbNcT.getElement(0, 2));
     mbNctTotal.setElement((2*i)+1,  3*i,    mbNcT.getElement(1, 0));
     mbNctTotal.setElement((2*i)+1, (3*i)+1, mbNcT.getElement(1, 1));
     mbNctTotal.setElement((2*i)+1, (3*i)+2, mbNcT.getElement(1, 2));
   
     }
   
   IMatrix tangOpFinal = new IMatrix(cMatrixTotal);
   
   IMatrix tangOpFinalAux11 = mbNctTotal.mul2(derivedStressTotal);
   
   IMatrix tangOpFinalAux12 = tangOpFinalAux11.mul2(residualDerivedStressTotal);
   
   IMatrix tangOpFinalAux1 = tangOpFinalAux12.scale2(-1.0);
   
   tangOpFinal.add(tangOpFinalAux1);
   
   return tangOpFinal;

 }
 
 public void updateDualInternalVariable(IVector strain) throws Exception { // Verified 28/06/2018
     
   for(ElementNode elementNode : jumpEvaluationIncidences){
     
     Representation repr = ((BemNode) elementNode.getNode()).getDgn().getRepresentation();
     AnalysisModel am = repr.getAnalysisModel();
     IMatrix matrixEo = am.getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());
     this.setShape(new BQ4());
     IPoint3d jumpEvaluationPoint = this.getNaturalCoords(((BemNode) elementNode.getNode()).getPoint());
     this.setShape(new BQ1());
     IVector gradPhiVector = this.getGradPhiVector(jumpEvaluationPoint);
     
     //-----------------------------------------------------------------------------------------------------
     
     IMatrix mdPhi = ((BemAnalysisModel) am)
         .getSymmetricPartOfAGradientVectorAsMatrix(gradPhiVector); 
     
     //-----------------------------------------------------------------------------------------------------
     IMatrix mMatrix = this.calcMmatrix(jumpEvaluationPoint);
   
     IMatrix mGradMatrix = this.calcMgradMatrix(jumpEvaluationPoint);
   
     IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(jumpEvaluationPoint);
   
     double mFunction = this.calcMfunction(jumpEvaluationPoint);
   
     //-----------------------------------------------------------------------------------------------------
     
     IMatrix phiStrainAux = mdPhi.mul2(mMatrix);
     
     phiStrainAux.add((natCoordGradMatrix.mul2(mGradMatrix)).scale2(-mFunction));
     
     IVector phiStrain = phiStrainAux.mul(displJump);
     
     //-----------------------------------------------------------------------------------------------------
     
     IVector regStrain = new IVector(strain); 
     
     regStrain.add(phiStrain.scale2(-1.0));
  
     IVector stress = matrixEo.mul(regStrain);
     
     stress = am.modifyDualInternalVariablesVector(stress, ((BemNode) elementNode.getNode()).getDgn().getGeometricProperties());
     repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
     repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);
     
   }

 }
 
 /**
  * A method that verifies if the discontinuity initiation condition was achieved.
  * If true, the discontinuity is activated.
  * @throws Exception An Exception can be thrown.
  */
 public void checkAndActivateDiscontinuity() throws Exception {

   Representation repr = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getRepresentation(); 
   AnalysisModel am = repr.getAnalysisModel();

   if (repr.getCm() instanceof UnifiedConstitutiveModel) {
     if (((UnifiedConstitutiveModel) repr.getCm())
         .getFilter() instanceof IsotropicConstitutiveModelFilter) {

       double dam = (Double) repr
           .getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE);

       if (dam != 0.0) {

         double ddamagedr = (Double) repr
             .getConstitutiveVariables(IsotropicConstitutiveModelFilter.TDAMAGE);
         
         double r = (Double) repr.getConstitutiveVariables(IsotropicConstitutiveModelFilter.KAPPA);
         IVector strain = (IVector) repr.getConstitutiveVariables().get(Degeneration.IVAR);
         IVector stress = (IVector) repr.getConstitutiveVariables().get(Degeneration.DIVAR);

         if (((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial() // modified 01-08-2017
             .getDamageLaw()).getDirectStrongDiscontRegime()) {

           IMatrix aux = am.getActiveDualInternalVariablesTensor(stress);
           IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
           IMatrix eigenvectors = new IMatrix(ievd.getV());
           IMatrix eigenvalues = new IMatrix(ievd.getD());

           int maxEingevaluePos = 0;
           if (eigenvalues.getElement(0, 0) < eigenvalues.getElement(1, 1)) {
             maxEingevaluePos = 1;
           }

           IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
           firstPrincipalDir.setSize(am.getDominion());
           firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

           this.setDiscontActiveStatus(true);
           this.evaluateDiscontNormalOrientation(firstPrincipalDir, 0.0);
           this.updateBandwidthFromInelasticLaw();

         } else {

           if (((UnifiedConstitutiveModel) repr.getCm()).getFilter() instanceof SLFICMOliver) {

             IMatrix aux = am.getActiveInternalVariablesTensor(strain);
             IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
             IMatrix eigenvalues = new IMatrix(ievd.getD());

             // e1 > e2: principal strains.
             int maxEingevaluePos = 0;
             double e1 = 0.0;
             double e2 = 0.0;
             if (eigenvalues.getElement(0, 0) > eigenvalues.getElement(1, 1)) {
               e1 = eigenvalues.getElement(0, 0);
               e2 = eigenvalues.getElement(1, 1);
             } else {
               maxEingevaluePos = 1;
               e1 = eigenvalues.getElement(1, 1);
               e2 = eigenvalues.getElement(0, 0);
             }

             // e1p = <e1>, e2p = <e2>.
             double e1p = 0.0;
             if (e1 > 0.0) {
               e1p = e1;
             }
             double e2p = 0.0;
             if (e2 > 0.0) {
               e2p = e2;
             }
             
             IMatrix eigenvectors = new IMatrix(ievd.getV());

             IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
             firstPrincipalDir.setSize(am.getDominion());
             firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

             double sin2Theta = -1.0 * ((e2 * (e1p - e2p)) 
                 + (e2p * (e1 - e2))) / (2.0 * (e1 - e2) * (e1p - e2p));
             double theta = 0.0;
             if (sin2Theta > 1.0) {
               theta = 1.0;
             } else if (sin2Theta >= 0.0 && sin2Theta <= 1.0) {
               double sinTheta = Math.sqrt(sin2Theta);
               theta = Math.asin(sinTheta);
               if (prevDiscontNormal.norm() > 1e-3) {
                 double alpha = Math
                     .atan2(prevDiscontNormal.getElement(1), prevDiscontNormal.getElement(0));
                 if (alpha > 0.5 * Math.PI && alpha < Math.PI) {
                   theta = Math.PI - theta;
                 }
                 if (alpha < 0.0 && alpha > -0.5 * Math.PI) {
                   theta = -1.0 * theta;
                 }
                 if (alpha < -0.5 * Math.PI && alpha > -1.0 * Math.PI) {
                   theta = theta - Math.PI;
                 }
               }
             }

             double ett = (e1 - e2) * Math.sin(theta) * Math.sin(theta) + e2;

             double ettp = (e1p - e2p) * Math.sin(theta) * Math.sin(theta) + e2p;

             double gamma = 0.0;
             if (am instanceof BemPlaneStress) {
               gamma = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getMaterialValues(Material.ELASTICITY); // modified 01-08-2018
             } else if (am instanceof BemPlaneStrain) {
               double nu = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getMaterialValues(Material.POISSON); // modified 01-08-2018
               gamma = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getMaterialValues(Material.ELASTICITY) / (1.0 - nu * nu); // modified 01-08-2018
             }
             
             double h = 1.0 - dam - (r * ddamagedr);

             double hcrit = (1.0 - dam) * (1.0 - (r * r / (r * r - gamma * ett * ettp)));

             if (hcrit >= h) {
               // Bifurcation condition achieved.
               ((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial() // modified 01-08-2018
                   .getDamageLaw()).setBifurcation(hcrit, r);
               this.setDiscontActiveStatus(true);
               this.evaluateDiscontNormalOrientation(firstPrincipalDir, theta);
               this.updateBandwidthFromInelasticLaw();
             }

           }

           if (((UnifiedConstitutiveModel) repr.getCm()).getFilter() instanceof SLFICMSimoJu) {

             IMatrix aux = am.getActiveInternalVariablesTensor(strain);
             IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
             IMatrix eigenvectors = new IMatrix(ievd.getV());
             IMatrix eigenvalues = new IMatrix(ievd.getD());

             int maxEingevaluePos = 0;
             double e1 = 0.0;
             double e2 = 0.0;
             if (eigenvalues.getElement(0, 0) > eigenvalues.getElement(1, 1)) {
               e1 = eigenvalues.getElement(0, 0);
               e2 = eigenvalues.getElement(1, 1);
             } else {
               maxEingevaluePos = 1;
               e1 = eigenvalues.getElement(1, 1);
               e2 = eigenvalues.getElement(0, 0);
             }

             IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
             firstPrincipalDir.setSize(am.getDominion());
             firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

             double sin2Theta = -1.0 * e2 / (e1 - e2);
             double theta = 0.0;
             if (sin2Theta > 1.0) {
               theta = 1.0;
             } else if (sin2Theta >= 0.0 && sin2Theta <= 1.0) {
               double sinTheta = Math.sqrt(sin2Theta);
               theta = Math.asin(sinTheta);
               if (prevDiscontNormal.norm() > 1e-3) {
                 double alpha = Math
                     .atan2(prevDiscontNormal.getElement(1), prevDiscontNormal.getElement(0));
                 if (alpha > 0.5 * Math.PI && alpha < Math.PI) {
                   theta = Math.PI - theta;
                 }
                 if (alpha < 0.0 && alpha > -0.5 * Math.PI) {
                   theta = -1.0 * theta;
                 }
                 if (alpha < -0.5 * Math.PI && alpha > -1.0 * Math.PI) {
                   theta = theta - Math.PI;
                 }
               }
             }

             double ett = (e1 - e2) * Math.sin(theta) * Math.sin(theta) + e2;

             double gamma = 0.0;
             if (am instanceof BemPlaneStress) {
               gamma = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getMaterialValues(Material.ELASTICITY); // modified 01-08-2018
             } else if (am instanceof BemPlaneStrain) {
               double nu = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getMaterialValues(Material.POISSON); // modified 01-08-2018 
               gamma = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getMaterialValues(Material.ELASTICITY) / (1.0 - nu * nu); // modified 01-08-2018
             }
             
             double h = 1.0 - dam - (r * ddamagedr);

             double hcrit = (1.0 - dam) * (1.0 - (r * r / (r * r - gamma * ett * ett)));

             if (hcrit >= h) {
               // Bifurcation condition achieved.
               ((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial() // modified 01-08-2018
                   .getDamageLaw()).setBifurcation(hcrit, r);
               this.setDiscontActiveStatus(true);
               this.evaluateDiscontNormalOrientation(firstPrincipalDir, theta);
               this.updateBandwidthFromInelasticLaw();
             }

           }

         }

       }

     }
   }

 }
 
 /**
  * A method to evaluate the normal vector to the discontinuity surface.
  * @param firstPrincipalStrainDir An IVector with the
  *        first principal strain direction at the bifurcation time.
  * @param theta A double with the angle (in rad) between the
  *        first principal strain direction and the normal vector
  */
 public void evaluateDiscontNormalOrientation(IVector firstPrincipalStrainDir, double theta) {

   Representation repr = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getRepresentation();
   AnalysisModel am = repr.getAnalysisModel();

   double n1 = (firstPrincipalStrainDir.getElement(0) * Math.cos(theta)) 
       - (firstPrincipalStrainDir.getElement(1) * Math.sin(theta));
   
   double n2 = (firstPrincipalStrainDir.getElement(1) * Math.cos(theta)) 
       + (firstPrincipalStrainDir.getElement(0) * Math.sin(theta));
   
   IVector normal = new IVector(am.getDominion());
   normal.setElement(0, n1);
   normal.setElement(1, n2);

   normal.scale(1.0 / normal.norm());

   this.setDiscontinuityNormalVector(normal);

 }
 
 /**
  * A method to update the bandwidth from the inelastic law.
  */
 public void updateBandwidthFromInelasticLaw() {

   Material mat = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial();

   if (mat instanceof SimoJuMaterial
       && mat.getDamageLaw() instanceof DamageLawExponentialForCsda) {
     
     this.setDiscontinuityBandwidth(((DamageLawExponentialForCsda) mat.getDamageLaw()).getH());
     
   }

 }
 
 public IMatrix calcMmatrix(IPoint3d pNatCoord){ // Verified 20/06/2018
   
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
   
   return mMatrix;
   
 }
 
 public IMatrix calcMgradMatrix(IPoint3d pNatCoord){ // Verified 20/06/2018
   
   double dM1dE, dM1dN, dM2dE, dM2dN, 
          dM3dE, dM3dN, dM4dE, dM4dN, e, n;
   
   e = pNatCoord.getX();
   n = pNatCoord.getY();
   
   dM1dE = (0.25)*(-1+n);
   dM1dN = (0.25)*(-1+e);   
   
   dM2dE = (0.25)*(1-n);
   dM2dN = (0.25)*(-1-e);
   
   dM3dE = (0.25)*(1+n);
   dM3dN = (0.25)*(1+e);
 
   dM4dE = (0.25)*(-1-n);
   dM4dN = (0.25)*(1-e);
   
   IMatrix mGradMatrix = new IMatrix(4,8);
   
   mGradMatrix.setElement(0, 0, dM1dE);
   mGradMatrix.setElement(1, 1, dM1dE);
   mGradMatrix.setElement(0, 2, dM2dE);
   mGradMatrix.setElement(1, 3, dM2dE);
   mGradMatrix.setElement(0, 4, dM3dE);
   mGradMatrix.setElement(1, 5, dM3dE);
   mGradMatrix.setElement(0, 6, dM4dE);
   mGradMatrix.setElement(1, 7, dM4dE);
   mGradMatrix.setElement(2, 0, dM1dN);
   mGradMatrix.setElement(3, 1, dM1dN);
   mGradMatrix.setElement(2, 2, dM2dN);
   mGradMatrix.setElement(3, 3, dM2dN);
   mGradMatrix.setElement(2, 4, dM3dN);
   mGradMatrix.setElement(3, 5, dM3dN);
   mGradMatrix.setElement(2, 6, dM4dN);
   mGradMatrix.setElement(3, 7, dM4dN);
   
   return mGradMatrix;
   
 }
 
 public IMatrix calcNatCoordGradMatrix(IPoint3d pNatCoord){ // Verified 20/06/2018
   
   double dM1dE, dM1dN, dM2dE, dM2dN, 
   dM3dE, dM3dN, dM4dE, dM4dN, e, n;
   
   e = pNatCoord.getX();
   n = pNatCoord.getY();
   
   dM1dE = (0.25)*(-1+n);
   dM1dN = (0.25)*(-1+e);
   
   dM2dE = (0.25)*(1-n);
   dM2dN = (0.25)*(-1-e);
   
   dM3dE = (0.25)*(1+n);
   dM3dN = (0.25)*(1+e);
   
   dM4dE = (0.25)*(-1-n);
   dM4dN = (0.25)*(1-e);
   
   IMatrix shapeFunctionMatrix = new IMatrix(2,4);
   
   shapeFunctionMatrix.setElement(0, 0, dM1dE);
   shapeFunctionMatrix.setElement(0, 1, dM2dE);
   shapeFunctionMatrix.setElement(0, 2, dM3dE);
   shapeFunctionMatrix.setElement(0, 3, dM4dE);
   shapeFunctionMatrix.setElement(1, 0, dM1dN);
   shapeFunctionMatrix.setElement(1, 1, dM2dN);
   shapeFunctionMatrix.setElement(1, 2, dM3dN);
   shapeFunctionMatrix.setElement(1, 3, dM4dN);
   
   IMatrix jacobian = shapeFunctionMatrix.mul2(this.getCartesianNodalCoordsMatrix());
   IMatrix invJacobian = jacobian.inverse();
   
   double dEdX, dEdY, dNdX, dNdY;
   
   dEdX = invJacobian.getElement(0, 0);
   dEdY = invJacobian.getElement(1, 0);
   dNdX = invJacobian.getElement(0, 1);
   dNdY = invJacobian.getElement(1, 1);
   
   IMatrix natCoordGrad = new IMatrix(3,4);
   
   natCoordGrad.setElement(0, 0, dEdX);
   natCoordGrad.setElement(2, 1, (0.5)*dEdX);
   natCoordGrad.setElement(0, 2, dNdX);
   natCoordGrad.setElement(2, 3, (0.5)*dNdX);
   natCoordGrad.setElement(1, 1, dEdY);
   natCoordGrad.setElement(2, 0, (0.5)*dEdY);
   natCoordGrad.setElement(1, 3, dNdY);
   natCoordGrad.setElement(2, 2, (0.5)*dNdY);

   return natCoordGrad;
   
 }

 /**
  * A method to get the gradient of function Phi,
  * which limits the jump displacements effects inside this element.
  * @return gradPhi the IVector with gradient components.
  */
 public IVector getGradPhiVector(IPoint3d pNatCoord) {

   IVector gradPhi = new IVector(this.getAnalysisModel().getDominion());

   IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
   IMatrix matrixDerivShape = this.getGeometricShape()
       .getDerivedShapeFunction(new double[] {pNatCoord.getX(), pNatCoord.getY(), 0.0}, matrixNodalCartCoords);
   IMatrix matrixDxDeta = new IMatrix(matrixDerivShape.getNumRow(),
       matrixNodalCartCoords.getNumCol());
   matrixDxDeta.mul(matrixDerivShape, matrixNodalCartCoords);

   IVector vectorDphiDeta = new IVector(this.getAnalysisModel().getDominion());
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

   return gradPhi;

 }
  
  // inserted method (Tiago 24-05-2018)
  
  //public void calcCollPointsCartCoord(){
    
    //IPoint3d initialDiscontPoint = this.iniFinDiscPointsCartCoord.get(0);
    
   // IPoint3d finalDiscontPoint = this.iniFinDiscPointsCartCoord.get(1);
    
   // IPoint3d initialCollPoint = new IPoint3d(); 
    
   // IPoint3d finalCollPoint = new IPoint3d(); 
    
    //initialCollPoint.setX(((finalDiscontPoint.getX() 
    //    - initialDiscontPoint.getX()) / 3) + initialDiscontPoint.getX());
    //initialCollPoint.setY(((finalDiscontPoint.getY() 
    //    - initialDiscontPoint.getY()) / 3) + initialDiscontPoint.getY());
    
    //finalCollPoint.setX((((finalDiscontPoint.getX()
    //    - initialDiscontPoint.getX()) / 3)*2) + initialDiscontPoint.getX());
    
    //finalCollPoint.setY((((finalDiscontPoint.getY()
     //   - initialDiscontPoint.getY()) / 3)*2) + initialDiscontPoint.getY());
    
   // this.collPointsListCartCoord.add(initialCollPoint);
   // this.collPointsListCartCoord.add(finalCollPoint);
    
    //this.collPointsListCartCoordAux.add(initialCollPoint);
    //this.collPointsListCartCoordAux.add(finalCollPoint);
    
 // } 
  
 // public void calcCollPointsNaturalCoordinates(){
    
    //this.setShape(new BQ4());
    
    //this.collPointsListNatCoord.add(this.getNaturalCoords(this.collPointsListCartCoord.get(0)));
    //this.collPointsListNatCoord.add(this.getNaturalCoords(this.collPointsListCartCoord.get(1)));
   // this.collPointsListNatCoord.add(this.getNaturalCoords(this.collPointsListCartCoord.get(2)));
   // this.collPointsListNatCoord.add(this.getNaturalCoords(this.collPointsListCartCoord.get(3)));
   // this.collPointsListNatCoord.add(new IPoint3d(0.0,0.0));
    
    //this.setShape(new BQ1());
    
  //}
   
  // inserted method (Tiago 25-05-2018)
  
  //public void calcCollPointsNatCoord(){
    
   // IPoint3d p;
  //  this.setShape(new BQ4());
    
  //  for(IPoint3d collPointCartCoord : this.collPointsListCartCoord){
   //   p = new IPoint3d();
   //   p = this.getNaturalCoords(collPointCartCoord);
   //   this.collPointsListNatCoord.add(p);
   // }
    
  //  this.collPointsListNatCoord.add(new IPoint3d(0.0,0.0));
   // this.setShape(new BQ1());
    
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
     
 // }
  
  //public void calcCollPointsNatCoordOther(){
    
   // IPoint3d p;
   // this.setShape(new BQ4());
    
   // for(IPoint3d collPointCartCoord : this.collPointsListCartCoord){
   //   p = new IPoint3d();
   //   p = this.getNaturalCoords(collPointCartCoord);
   //   this.collPointsListNatCoord.add(p);
   // }
    
    //this.collPointsListNatCoord.add(new IPoint3d(0.0,0.0));
    //this.setShape(new BQ1());
    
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
     
  //}
  
  
 // public double getNatCoordXiForNonSquareCell(double x, double y){
    
    //double x1, x2, x3, x4, y1, y2, y3, y4; 
    
    //double xi = 0;
    
    //double aux1, aux2, aux3;
    
    //IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    
    //x1 = matrixNodalCartCoords.getElement(0, 0);
    //x2 = matrixNodalCartCoords.getElement(1, 0);
   // x3 = matrixNodalCartCoords.getElement(2, 0);
    //x4 = matrixNodalCartCoords.getElement(3, 0);
    
    //y1 = matrixNodalCartCoords.getElement(0, 1);
    //y2 = matrixNodalCartCoords.getElement(1, 1);
   // y3 = matrixNodalCartCoords.getElement(2, 1);
   // y4 = matrixNodalCartCoords.getElement(3, 1);


    //aux1 = (x1*y3 - x3*y1 - x1*y4 - x2*y3 + x3*y2 + x4*y1 + x2*y4 - x4*y2);
    //aux2 = Math.sqrt(Math.pow(x,2)*Math.pow(y1,2) - 2*Math.pow(x,2)*y1*y2 + 2*Math.pow(x,2)*y1*y3 - 2*Math.pow(x,2)*y1*y4 + Math.pow(x,2)*Math.pow(y2,2) - 2*Math.pow(x,2)*y2*y3 + 2*Math.pow(x,2)*y2*y4 + 
      //     Math.pow(x,2)*Math.pow(y3,2) - 2*Math.pow(x,2)*y3*y4 + Math.pow(x,2)*Math.pow(y4,2) - 2*x*x1*y*y1 + 2*x*x1*y*y2 - 2*x*x1*y*y3 + 2*x*x1*y*y4 + 
      //     2*x*x1*y1*y3 + 2*x*x1*y2*y3 - 4*x*x1*y2*y4 - 2*x*x1*Math.pow(y3,2) + 2*x*x1*y3*y4 + 2*x*x2*y*y1 - 2*x*x2*y*y2 + 
      //     2*x*x2*y*y3 - 2*x*x2*y*y4 - 4*x*x2*y1*y3 + 2*x*x2*y1*y4 + 2*x*x2*y2*y4 + 2*x*x2*y3*y4 - 2*x*x2*Math.pow(y4,2) - 
      //     2*x*x3*y*y1 + 2*x*x3*y*y2 - 2*x*x3*y*y3 + 2*x*x3*y*y4 - 2*x*x3*Math.pow(y1,2) + 2*x*x3*y1*y2 + 2*x*x3*y1*y3 + 
      //     2*x*x3*y1*y4 - 4*x*x3*y2*y4 + 2*x*x4*y*y1 - 2*x*x4*y*y2 + 2*x*x4*y*y3 - 2*x*x4*y*y4 + 2*x*x4*y1*y2 - 
      //     4*x*x4*y1*y3 - 2*x*x4*Math.pow(y2,2) + 2*x*x4*y2*y3 + 2*x*x4*y2*y4 + Math.pow(x1,2)*Math.pow(y,2) - 2*Math.pow(x1,2)*y*y3 + Math.pow(x1,2)*Math.pow(y3,2) - 
      //     2*x1*x2*Math.pow(y,2) + 2*x1*x2*y*y3 + 2*x1*x2*y*y4 - 2*x1*x2*y3*y4 + 2*x1*x3*Math.pow(y,2) + 2*x1*x3*y*y1 - 4*x1*x3*y*y2 + 
      //     2*x1*x3*y*y3 - 4*x1*x3*y*y4 - 2*x1*x3*y1*y3 + 4*x1*x3*y2*y4 - 2*x1*x4*Math.pow(y,2) + 2*x1*x4*y*y2 + 2*x1*x4*y*y3 - 
       //    2*x1*x4*y2*y3 + Math.pow(x2,2)*Math.pow(y,2) - 2*Math.pow(x2,2)*y*y4 + Math.pow(x2,2)*Math.pow(y4,2) - 2*x2*x3*Math.pow(y,2) + 2*x2*x3*y*y1 + 2*x2*x3*y*y4 - 
       ////    2*x2*x3*y1*y4 + 2*x2*x4*Math.pow(y,2) - 4*x2*x4*y*y1 + 2*x2*x4*y*y2 - 4*x2*x4*y*y3 + 2*x2*x4*y*y4 + 4*x2*x4*y1*y3 - 
       //    2*x2*x4*y2*y4 + Math.pow(x3,2)*Math.pow(y,2) - 2*Math.pow(x3,2)*y*y1 + Math.pow(x3,2)*Math.pow(y1,2) - 2*x3*x4*Math.pow(y,2) + 2*x3*x4*y*y1 + 2*x3*x4*y*y2 - 
       //    2*x3*x4*y1*y2 + Math.pow(x4,2)*Math.pow(y,2) - 2*Math.pow(x4,2)*y*y2 + Math.pow(x4,2)*Math.pow(y2,2));
   // aux3 = x*y1 - x1*y - x*y2 + x2*y + x*y3 - x3*y - x*y4 + x4*y + x1*y4 - x2*y3 + x3*y2 - x4*y1;
 
   // xi = -(aux3+aux2)/aux1;
    
   // return xi;
    
 // }
  
  //public double getNatCoordEtaForNonSquareCell(double x, double y){
    
    //double eta, x1, x2, x3, x4, y1, y2, y3, y4; 
    
    //double aux1, aux2, aux3, aux4;
    
    //IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    
   // x1 = matrixNodalCartCoords.getElement(0, 0);
   // x2 = matrixNodalCartCoords.getElement(1, 0);
   // x3 = matrixNodalCartCoords.getElement(2, 0);
   /// x4 = matrixNodalCartCoords.getElement(3, 0);
    
    //y1 = matrixNodalCartCoords.getElement(0, 1);
    //y2 = matrixNodalCartCoords.getElement(1, 1);
    //y3 = matrixNodalCartCoords.getElement(2, 1);
    //y4 = matrixNodalCartCoords.getElement(3, 1);
    
    //aux1 = (2*x*y1 - 2*x1*y - 2*x*y2 + 2*x2*y + 2*x*y3 + x1*y2 - x2*y1 - 2*x3*y - 
    //        2*x*y4 + 2*x4*y + x1*y4 - x2*y3 + x3*y2 - x4*y1 + x3*y4 - x4*y3)/(x1*y2 - 
    //        x2*y1 - x1*y3 + x3*y1 + x2*y4 - x4*y2 - x3*y4 + x4*y3);
        
   // aux2 = x*y1 - x1*y - x*y2 + x2*y + x*y3 - x3*y - x*y4 + x4*y + x1*y4 - x2*y3 + x3*y2 - x4*y1;
    
    //aux3 = Math.sqrt(Math.pow(x,2)*Math.pow(y1,2) - 2*Math.pow(x,2)*y1*y2 + 
      //   2*Math.pow(x,2)*y1*y3 - 2*Math.pow(x,2)*y1*y4 + Math.pow(x,2)*Math.pow(y2,2) - 
      //   2*Math.pow(x,2)*y2*y3 + 2*Math.pow(x,2)*y2*y4 + Math.pow(x,2)*Math.pow(y3,2) - 
      //   2*Math.pow(x,2)*y3*y4 + Math.pow(x,2)*Math.pow(y4,2) - 2*x*x1*y*y1 + 2*x*x1*y*y2 - 
      //   2*x*x1*y*y3 + 2*x*x1*y*y4 + 2*x*x1*y1*y3 + 2*x*x1*y2*y3 - 4*x*x1*y2*y4 - 2*x*x1*Math.pow(y3,2) + 
      //   2*x*x1*y3*y4 + 2*x*x2*y*y1 - 2*x*x2*y*y2 + 2*x*x2*y*y3 - 2*x*x2*y*y4 - 4*x*x2*y1*y3 + 2*x*x2*y1*y4 + 
      //   2*x*x2*y2*y4 + 2*x*x2*y3*y4 - 2*x*x2*Math.pow(y4,2) - 2*x*x3*y*y1 + 2*x*x3*y*y2 - 2*x*x3*y*y3 + 
      //   2*x*x3*y*y4 - 2*x*x3*Math.pow(y1,2) + 2*x*x3*y1*y2 + 2*x*x3*y1*y3 + 2*x*x3*y1*y4 - 4*x*x3*y2*y4 + 
      //   2*x*x4*y*y1 - 2*x*x4*y*y2 + 2*x*x4*y*y3 - 2*x*x4*y*y4 + 2*x*x4*y1*y2 - 4*x*x4*y1*y3 - 
      //   2*x*x4*Math.pow(y2,2) + 2*x*x4*y2*y3 + 2*x*x4*y2*y4 + Math.pow(x1,2)*Math.pow(y,2) - 
      //   2*Math.pow(x1,2)*y*y3 + Math.pow(x1,2)*Math.pow(y3,2) - 2*x1*x2*Math.pow(y,2) + 2*x1*x2*y*y3 + 
      //   2*x1*x2*y*y4 - 2*x1*x2*y3*y4 + 2*x1*x3*Math.pow(y,2) + 2*x1*x3*y*y1 - 4*x1*x3*y*y2 + 
       //  2*x1*x3*y*y3 - 4*x1*x3*y*y4 - 2*x1*x3*y1*y3 + 4*x1*x3*y2*y4 - 2*x1*x4*Math.pow(y,2) + 
       //  2*x1*x4*y*y2 + 2*x1*x4*y*y3 - 2*x1*x4*y2*y3 + Math.pow(x2,2)*Math.pow(y,2) - 
       //  2*Math.pow(x2,2)*y*y4 + Math.pow(x2,2)*Math.pow(y4,2) - 2*x2*x3*Math.pow(y,2) + 2*x2*x3*y*y1 + 2*x2*x3*y*y4 - 
       //  2*x2*x3*y1*y4 + 2*x2*x4*Math.pow(y,2) - 4*x2*x4*y*y1 + 2*x2*x4*y*y2 - 4*x2*x4*y*y3 + 
       //  2*x2*x4*y*y4 + 4*x2*x4*y1*y3 - 2*x2*x4*y2*y4 + Math.pow(x3,2)*Math.pow(y,2) - 
       //  2*Math.pow(x3,2)*y*y1 + Math.pow(x3,2)*Math.pow(y1,2) - 2*x3*x4*Math.pow(y,2) + 
       //  2*x3*x4*y*y1 + 2*x3*x4*y*y2 - 2*x3*x4*y1*y2 + Math.pow(x4,2)*Math.pow(y,2) - 
       //  2*Math.pow(x4,2)*y*y2 + Math.pow(x4,2)*Math.pow(y2,2));
    
    //aux4 = (x1*y2 - x2*y1 - x1*y3 + x3*y1 + x2*y4 - x4*y2 - x3*y4 + x4*y3);
    
    //eta = aux1 - ((aux2+aux3)/aux4);
    
    //return eta;
    
  //}
  
// public void calcMfunctionValues(){
   
  // double lambda = 0.1;
   
  // IPoint3d p1 = new IPoint3d(-1.0+lambda,-1.0+lambda);
  // IPoint3d p2 = new IPoint3d(+1.0-lambda,-1.0+lambda);
   //IPoint3d p3 = new IPoint3d(+1.0-lambda,+1.0-lambda);
   //IPoint3d p4 = new IPoint3d(-1.0+lambda,+1.0-lambda);
   //IPoint3d centroid = new IPoint3d(0.0, 0.0);
   
  // this.mFunctionValues.add(this.calcMfunction(p1));
  // this.mFunctionValues.add(this.calcMfunction(p2));
  // this.mFunctionValues.add(this.calcMfunction(p3));
  // this.mFunctionValues.add(this.calcMfunction(p4));
 //  this.mFunctionValues.add(this.calcMfunction(centroid));
           
 // }
 
 //public void calcMfunctionValuesFourDifferentCollocationPoints(){
   
  // IPoint3d p;
   
  // this.setShape(new BQ4()); 
   
   //for(IPoint3d collPointCartCoord : this.collPointsListCartCoord){
   //  p = this.getNaturalCoords(collPointCartCoord);
   //  this.collPointsListNatCoord.add(p);
   //}
   
  // this.collPointsListNatCoord.add(new IPoint3d(0.0, 0.0));
   
   //------------------------------------------------------------------------------------------------------------
   
  // ArrayList<IPoint3d> mFunctionPointsCartCoord = this.calcMfunctionPointsCartCoord(); // 4 points
   
  // double mFunctionValue = 0.0;
   
  // IPoint3d pNatCoord;
   
   //for(IPoint3d mFunctionPoint : mFunctionPointsCartCoord){
   //  pNatCoord = this.getNaturalCoords(mFunctionPoint);
   //  this.collPointsListNatCoord.add(pNatCoord); //------
   //  mFunctionValue = this.calcMfunction(pNatCoord);
   //  this.mFunctionValues.add(mFunctionValue);
   //}
   
   //this.collPointsListNatCoord.add(new IPoint3d(0.0, 0.0));
   
   //IPoint3d centroidePoint = new IPoint3d(0.0,0.0);
   
   //double mCentroide = this.calcMfunction(centroidePoint);
   
   //this.mFunctionValues.add(mCentroide);
   
   //this.setShape(new BQ1());
         
 //}
 
 //public void calcMfunctionValuesOther(){
   
  // ArrayList<IPoint3d> mFunctionPointsCartCoord = this.calcMfunctionPointsCartCoord(); // 4 points
   
   //this.collPointsListCartCoord = this.calcMfunctionPointsCartCoord();

   //ArrayList<IPoint3d> mFunctionPointsNatCoord = new ArrayList<>();
   
  // IPoint3d pNatCoord;
   
   //this.setShape(new BQ4());
   
   //for(IPoint3d collPointCartCoord : mFunctionPointsCartCoord){
   //  pNatCoord = new IPoint3d();
   //  pNatCoord = this.getNaturalCoords(collPointCartCoord);
   //  this.collPointsListNatCoord.add(pNatCoord);
     //mFunctionPointsNatCoord.add(pNatCoord);
  // }
   
   //this.collPointsListNatCoord.add(new IPoint3d(0.0, 0.0));
   
   //this.setShape(new BQ1());
   
  // double mFunctionValue = 0.0;
   
  // for(IPoint3d p : this.collPointsListNatCoord){
     
     //mFunctionValue = this.calcMfunction(p);
     
     //this.mFunctionValues.add(mFunctionValue);
     
   //}
             
 //}
 
 
 // public ArrayList<IPoint3d> calcMfunctionPointsNatCoord(){
    
   // ArrayList<IPoint3d> mFunctionPoints = new ArrayList<>();
   //// double lengthFactor;
  //  double discLength;
    
  //  IPoint3d pInitialDisc, pFinalDisc, pInitialColloc, pFinalColloc;
    
   // if(this.checkIfSquareCell() == true){
   //   pInitialDisc = this.iniFinDiscPointsNatCoord.get(0);
   //   pFinalDisc = this.iniFinDiscPointsNatCoord.get(1);
   //   pInitialColloc = this.collPointsListNatCoord.get(0);
   //   pFinalColloc = this.collPointsListNatCoord.get(1);
   // }else{
   //   pInitialDisc = this.iniFinDiscPointsCartCoord.get(0);
   //   pFinalDisc = this.iniFinDiscPointsCartCoord.get(1);
   //   pInitialColloc = this.collPointsListCartCoord.get(0);
   //   pFinalColloc = this.collPointsListCartCoord.get(1);
   // }
    
   // discLength = Math.sqrt(Math.pow(pFinalDisc.getX() - pInitialDisc.getX(), 2) + 
   //     Math.pow(pFinalDisc.getY() - pInitialDisc.getY(), 2));
   // lengthFactor = discLength/100;
     
   // double x1r, y1r, x2r, y2r;
    //double x1, x2, x3, x4, y1, y2, y3, y4;
    //double x, y;
     
    //x1r = pFinalDisc.getX() - pInitialColloc.getX();
    //y1r = pFinalDisc.getY() - pInitialColloc.getY();
    //x2r = pFinalDisc.getX() - pFinalColloc.getX();
    //y2r = pFinalDisc.getY() - pFinalColloc.getY();
     
   // x1 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x1r, 2)/Math.pow(y1r, 2)))) + pInitialColloc.getX();
   // y1 = (-(x1r/y1r)*(x1-pInitialColloc.getX()))+pInitialColloc.getY();
   // IPoint3d p1 = new IPoint3d(x1,y1);
   // mFunctionPoints.add(p1);
     
   // x2 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x1r, 2)/Math.pow(y1r, 2)))) + pInitialColloc.getX();
   // y2 = (-(x1r/y1r)*(x2-pInitialColloc.getX()))+pInitialColloc.getY();
    //IPoint3d p2 = new IPoint3d(x2,y2);
   // mFunctionPoints.add(p2);
    
    //x3 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x2r, 2)/Math.pow(y2r, 2)))) + pFinalColloc.getX();
    //y3 = (-(x2r/y2r)*(x3-pFinalColloc.getX()))+pFinalColloc.getY();
    //IPoint3d p3 = new IPoint3d(x3,y3);
   // mFunctionPoints.add(p3);
     
   // x4 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x2r, 2)/Math.pow(y2r, 2)))) + pFinalColloc.getX();
    //y4 = (-(x2r/y2r)*(x4-pFinalColloc.getX()))+pFinalColloc.getY();
   // IPoint3d p4 = new IPoint3d(x4,y4);
   // mFunctionPoints.add(p4);

    // if(this.checkIfSquareCell() == false){
       
     //  double e, n;
     //  ArrayList<IPoint3d> aux = new ArrayList<>();
       
      // for(IPoint3d p : mFunctionPoints){
      //   e = this.getNatCoordXiForNonSquareCell(p.getX(), p.getY());
      //   n = this.getNatCoordEtaForNonSquareCell(p.getX(), p.getY());
       //  aux.add(new IPoint3d(e,n));
      // }
       
       //aux.add(new IPoint3d(0.0,0.0));
       //return aux;
       
     //}else{
     //  mFunctionPoints.add(new IPoint3d(0.0, 0.0));
     //  return mFunctionPoints;
     //}
     
 // }
  
 // public ArrayList<IPoint3d> calcMfunctionPointsCartCoord(){
    
  //  ArrayList<IPoint3d> mFunctionPoints = new ArrayList<>();
  //  double lengthFactor;
  //  double discLength;
    
  //  IPoint3d pInitialDisc, pFinalDisc;
   // IPoint3d pFirstColloc, pSecondColloc, pThirdColloc, pFourthColloc;

   // pInitialDisc = this.iniFinDiscPointsCartCoord.get(0);
   // pFinalDisc = this.iniFinDiscPointsCartCoord.get(1);
    
   // pFirstColloc = this.collPointsListCartCoord.get(0);
   // pSecondColloc = this.collPointsListCartCoord.get(1);
   // pThirdColloc = this.collPointsListCartCoord.get(2);
  //  pFourthColloc = this.collPointsListCartCoord.get(3);

    //discLength = Math.sqrt(Math.pow(pFinalDisc.getX() - pInitialDisc.getX(), 2) + Math.pow(pFinalDisc.getY() - pInitialDisc.getY(), 2));
    //lengthFactor = discLength/50;
    //double lengthFactor1 = discLength/20;
    //double lengthFactor2 = discLength/100;
    //double lengthFactor3 = discLength/500;
    //double lengthFactor4 = discLength/2000;
     
    //double x1r, y1r, x2r, y2r, x3r, y3r, x4r, y4r;
    //double x1, x2, x3, x4, y1, y2, y3, y4;
   // double xAux, yAux;
     
   // x1r = pFinalDisc.getX() - pFirstColloc.getX();
    //y1r = pFinalDisc.getY() - pFirstColloc.getY();
    
    //x2r = pFinalDisc.getX() - pSecondColloc.getX();
    //y2r = pFinalDisc.getY() - pSecondColloc.getY();
    
    //x3r = pFinalDisc.getX() - pThirdColloc.getX();
   // y3r = pFinalDisc.getY() - pThirdColloc.getY();
    
   // x4r = pFinalDisc.getX() - pFourthColloc.getX();
   // y4r = pFinalDisc.getY() - pFourthColloc.getY();
    
   // x1 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x1r, 2)/Math.pow(y1r, 2)))) + pFirstColloc.getX();
   // y1 = (-(x1r/y1r)*(x1-pFirstColloc.getX()))+pFirstColloc.getY();
    
   // x2 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x2r, 2)/Math.pow(y2r, 2)))) + pSecondColloc.getX();
   // y2 = (-(x2r/y2r)*(x2-pSecondColloc.getX()))+pSecondColloc.getY();
    
   // x3 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x3r, 2)/Math.pow(y3r, 2)))) + pThirdColloc.getX();
   // y3 = (-(x3r/y3r)*(x3-pThirdColloc.getX()))+pThirdColloc.getY();

   // x4 = Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x4r, 2)/Math.pow(y4r, 2)))) + pFourthColloc.getX();
   // y4 = (-(x4r/y4r)*(x4-pFourthColloc.getX()))+pFourthColloc.getY();
    
   // xAux = x1 - pFirstColloc.getX();
   // yAux = y1 - pFirstColloc.getY();
    
   // if(((xAux*y1r)-(yAux*x1r)) < 0){
   //   x1 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x1r, 2)/Math.pow(y1r, 2)))) + pFirstColloc.getX();
   //   y1 = (-(x1r/y1r)*(x1-pFirstColloc.getX()))+pFirstColloc.getY(); 
   // }
    
   // xAux = x2 - pSecondColloc.getX();
   // yAux = y2 - pSecondColloc.getY();
    
  //  if(((xAux*y2r)-(yAux*x2r)) > 0){
   //   x2 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x2r, 2)/Math.pow(y2r, 2)))) + pSecondColloc.getX();
   //   y2 = (-(x2r/y2r)*(x2-pSecondColloc.getX()))+pSecondColloc.getY();
   // } 
    
   // xAux = x3 - pThirdColloc.getX();
   // yAux = y3 - pThirdColloc.getY();
    
   // if(((xAux*y3r)-(yAux*x3r)) < 0){
   //   x3 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x3r, 2)/Math.pow(y3r, 2)))) + pThirdColloc.getX();
   //   y3 = (-(x3r/y3r)*(x3-pThirdColloc.getX()))+pThirdColloc.getY();
   // }
    
   // xAux = x4 - pFourthColloc.getX();
   // yAux = y4 - pFourthColloc.getY();
    
   // if(((xAux*y4r)-(yAux*x4r)) > 0){
   //   x4 = -Math.sqrt(Math.pow(lengthFactor, 2)/(1+(Math.pow(x4r, 2)/Math.pow(y4r, 2)))) + pFourthColloc.getX();
  //    y4 = (-(x4r/y4r)*(x4-pFourthColloc.getX()))+pFourthColloc.getY();
  //  }
    
   // IPoint3d p1 = new IPoint3d(x1,y1);
   // mFunctionPoints.add(p1);
    
   // IPoint3d p2 = new IPoint3d(x2,y2);
   // mFunctionPoints.add(p2);
    
   // IPoint3d p3 = new IPoint3d(x3,y3);
   // mFunctionPoints.add(p3);
    
   // IPoint3d p4 = new IPoint3d(x4,y4);
   // mFunctionPoints.add(p4);

   // return mFunctionPoints;
     
 // }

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
    
    double mFunction;
    double phiFunction = 0.0;
    
    for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
      for (int j = 0; j < geomIncAffectedByDispJump.size(); j++) {
        if (((BemNode) this.getGeometricIncidences().get(i).getNode())
            .coincides((BemNode) geomIncAffectedByDispJump.get(j).getNode())) {
          if(i == 0){
            phiFunction = phiFunction + (0.25*(1-pNatCoord.getX())*(1-pNatCoord.getY()));
          }else if(i == 1){
            phiFunction = phiFunction + (0.25*(1+pNatCoord.getX())*(1-pNatCoord.getY()));
          }else if(i == 2){
            phiFunction = phiFunction + (0.25*(1+pNatCoord.getX())*(1+pNatCoord.getY()));
          }else if(i == 3){
            phiFunction = phiFunction + (0.25*(1-pNatCoord.getX())*(1+pNatCoord.getY()));
          }
        }
      }
    } 
    
    mFunction = 0.5 - phiFunction;

    return mFunction;
    
  }
  
  
  //public double calcMfunction(IPoint3d pNatCoord){
    
   // IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    
   // IPoint3d cartCoordPoint = this.calcCartesianCoord(pNatCoord);

    //double x, y, xdi, ydi, xdf, ydf, xd, yd;
    //double mFunction = 0;

   // xdi = this.iniFinDiscPointsCartCoord.get(0).getX();
   // ydi = this.iniFinDiscPointsCartCoord.get(0).getY();
    
   // xdf = this.iniFinDiscPointsCartCoord.get(1).getX();
   // ydf = this.iniFinDiscPointsCartCoord.get(1).getY();
    
   // x = cartCoordPoint.getX() - xdi; 
   // y = cartCoordPoint.getY() - ydi;
   // xd = xdf - xdi;
   // yd = ydf - ydi;

   // double verifyPoinPosition = (x*yd) - (y*xd);
    
   // double xNodalCartCoord, yNodalCartCoord, dAux;
    
   // for(int i=0; i<4; i++){
      
     // xNodalCartCoord = matrixNodalCartCoords.getElement(i, 0) - xdi;
     // yNodalCartCoord = matrixNodalCartCoords.getElement(i, 1) - ydi;
       
     //dAux = (xNodalCartCoord*yd) - (yNodalCartCoord*xd);
     
    // if(dAux > 0){
       
      // if(i == 0){
      //   mFunction = mFunction + (0.25*(1-pNatCoord.getX())*(1-pNatCoord.getY()));
      // }else if(i == 1){
      //   mFunction = mFunction + (0.25*(1+pNatCoord.getX())*(1-pNatCoord.getY()));
      // }else if(i == 2){
      //   mFunction = mFunction + (0.25*(1+pNatCoord.getX())*(1+pNatCoord.getY()));
       //}else if(i == 3){
       //  mFunction = mFunction + (0.25*(1-pNatCoord.getX())*(1+pNatCoord.getY()));
       //}
       
   //  }
     
   // }
    
   // if(verifyPoinPosition > 0){
   //   mFunction = mFunction - 1; 
   // }
    
   // return mFunction;
    
 // }
  
  
 // public void calcNatCoordDiscontPoints(){
    
   // IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    
   // Double x1, x2, x3, x4, y1, y2, y3, y4;
    
   // x1 = matrixNodalCartCoords.getElement(0, 0);
   // x2 = matrixNodalCartCoords.getElement(1, 0);
  //  x3 = matrixNodalCartCoords.getElement(2, 0);
    //x4 = matrixNodalCartCoords.getElement(3, 0);
    //y1 = matrixNodalCartCoords.getElement(0, 1);
   // y2 = matrixNodalCartCoords.getElement(1, 1);
   // y3 = matrixNodalCartCoords.getElement(2, 1);
   // y4 = matrixNodalCartCoords.getElement(3, 1);
    
   // Double xi = this.geomIncOfDiscontInitialEdge.get(0).getNode().getPoint().getX();
   // Double yi = this.geomIncOfDiscontInitialEdge.get(0).getNode().getPoint().getY();
    
   // Double xf = this.geomIncOfDiscontFinalEdge.get(0).getNode().getPoint().getX();
   // Double yf = this.geomIncOfDiscontFinalEdge.get(0).getNode().getPoint().getY();
    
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
    
    //System.out.println(this.geomIncOfDiscontInitialEdge.get(0).getLabel());
    //System.out.println(this.geomIncOfDiscontInitialEdge.get(1).getLabel());
    
   // System.out.println(this.geomIncOfDiscontFinalEdge.get(0).getLabel());
   // System.out.println(this.geomIncOfDiscontFinalEdge.get(1).getLabel());
    
    //this.geomIncOfDiscontInitialEdge.get(0).getLabel().equals("1");
   // IPoint3d pi = new IPoint3d();
   // IPoint3d pf = new IPoint3d();
    
  //  if(xi.equals(x1) && yi.equals(y1)){
     //  pi.setY(-1.0);
    //   pi.setX((this.initDiscontPos-0.5)*2);
   // }else if(xi.equals(x2) && yi.equals(y2)){
     //  pi.setX(+1.0);
    //   pi.setY((this.initDiscontPos-0.5)*2); 
   // }else if(xi.equals(x3) && yi.equals(y3)){
   //    pi.setY(+1.0);
   //   pi.setX((this.initDiscontPos-0.5)*-2); 
  //  }else if(xi.equals(x4) && yi.equals(y4)){
     //  pi.setX(-1.0); 
     //  pi.setY((this.initDiscontPos-0.5)*-2);
    /////}
    
    //------------------------------------------------------------------------------------------------------------------
    
    //if(xf.equals(x1) && yf.equals(y1)){
     ///   pf.setY(-1.0);
    //    pf.setX((this.finalDiscontPos-0.5)*2); 
    // }else if(xf.equals(x2) && yf.equals(y2)){
    //    pf.setX(+1.0);
    //    pf.setY((this.finalDiscontPos-0.5)*2); 
    // }else if(xf.equals(x3) && yf.equals(y3)){
    //    pf.setY(+1.0);
   //     pf.setX((this.finalDiscontPos-0.5)*-2); 
   //  }else if(xf.equals(x4) && yf.equals(y4)){
   //     pf.setX(-1.0); 
   //     pf.setY((this.finalDiscontPos-0.5)*-2); 
   //  }
    
   // this.iniFinDiscPointsNatCoord.add(pi);
   // this.iniFinDiscPointsNatCoord.add(pf);
    
  //}
  
 // public void calcCollocPointsForSquareCell(){
    
  //  IPoint3d p1 = new IPoint3d();
  //  IPoint3d p2 = new IPoint3d();
  //  IPoint3d pi = this.iniFinDiscPointsNatCoord.get(0);
  //  IPoint3d pf = this.iniFinDiscPointsNatCoord.get(1);
    
   // double x1, x2, y1, y2;
    
  //  x1 = ((pf.getX()-pi.getX())/3)+pi.getX();
  //  y1 = ((pf.getY()-pi.getY())/3)+pi.getY();
  //  x2 = (((pf.getX()-pi.getX())/3)*2)+pi.getX();
  //  y2 = (((pf.getY()-pi.getY())/3)*2)+pi.getY();
    
   // p1.setX(x1);
   // p1.setY(y1);
   // p2.setX(x2);
   // p2.setY(y2);

   // this.collPointsListNatCoord.add(p1);
   // this.collPointsListNatCoord.add(p2);
 
//  }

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

