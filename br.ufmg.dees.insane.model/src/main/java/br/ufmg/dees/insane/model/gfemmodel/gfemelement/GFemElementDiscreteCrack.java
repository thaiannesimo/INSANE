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

package br.ufmg.dees.insane.model.gfemmodel.gfemelement;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeBorstMaterial;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.ListIterator;

/**
 * A class representing a generalized finite element method.
 * 
 * @author Samuel Silva Penna
 * @since March 2021
 */
public class GFemElementDiscreteCrack extends GFemElement {

  private static final long serialVersionUID = 1L;

  private ArrayList<Element> neighborhood = new ArrayList<Element>();

  private LinkedHashMap<String, ArrayList<Degeneration>> cracksIntegrationPoints = new LinkedHashMap<String, ArrayList<Degeneration>>();

  private ArrayList<Degeneration> crackTipIntegPoints = new ArrayList<Degeneration>();

  private ArrayList<DiscontinuityByGfem> listOfCracks = new ArrayList<DiscontinuityByGfem>();

  /** Check if this element has its numerical integration redefined. */
  private boolean isRedefined ;

  /** DiscontinuityType. */
  private String discontinuityType;

  /** Checker if this element is divided by a crack. */
  private boolean isSplit = false;

  /** Checker if the element is fully divided by a crack. */
  private boolean isFullyDivided = false;

  /** Checker if this element contains a crack tip. */
  private boolean isCrackTipInside = false;

  /**
   * Variable that stores the intersection point of a crack on an elements edge
   * for numerical integration redefinition.
   */

  private IPoint3d crackIntersection = new IPoint3d();

  /**
   * Promotes coupling with cohesive law through the considerations: actual ft =
   * ft * (1 - D); where D is the current damage at an element where the
   * nucleation or the propagation is accused.
   */

  private double currentDamageForCohesiveLaw = 0.0;

  /**
   * For transition of C-D models
   */

  private double criticalEquivalentStrain = 0.0;

  /**
   * Provisory implementation for enabling CMSD computation
   */

  public boolean isConverged = false;

  /** The Previous ConstitutiveModel of this Element in C-D models. */
  private ConstitutiveModel previousCm;

  /** The Previous Material of this Element in C-D models. */
  private Material previousMat;
  
  
  /**
   * Determines if an element contains a cohesive crack or a notch specially for a C-D model
   */
  private boolean isNotched = false;
  
  /**
   * Determines if an element already subdivided should be re-subdivided or not
   */
  private boolean proceedOnSubdivision = true;

  /**
   * Inits this element.
   */
  public void init() {
    super.init();
    this.initCrackTipDegeneration();
    this.isRedefined = false;
  }

  @Override
  public void update() {
    super.update();
    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(cracksIntegrationPoints.keySet());
    for (int i = 0; i < keys.size(); i++) {
      ListIterator<Degeneration> mps = cracksIntegrationPoints.get(keys.get(i)).listIterator();
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        degeneration.update();
      }
    }
    // if ((this.getLabel().equals("1778")) && isConverged) {
//    if ((this.getLabel().equals("885")) && isConverged) {
      // if ((this.getLabel().equals("1811")) && isConverged) {
      // if ((this.getLabel().equals("703")) && isConverged) {
      // if ((this.getLabel().equals("228")) && isConverged) {
//       if ((this.getLabel().equals("491")) && isConverged) {
//      IPoint3d p1 = new IPoint3d(660.999999, 0.0, 0.0);
//      IPoint3d p2 = new IPoint3d(661.000001, 0.0, 0.0);
//      IMatrix statesVariable1 = this.getStateVariableAtAnElementPoint(p1);
//      IMatrix statesVariable2 = this.getStateVariableAtAnElementPoint(p2);
//      double cMSD = statesVariable1.getElement(1, 1) - statesVariable2.getElement(1, 1);
//      IConsole.println("CMSD is " + cMSD);
//      isConverged = false;
//    }
  }

  /**
   * Returns the cracksIntegrationPoints.
   * 
   * @return the cracksIntegrationPoints
   */
  public LinkedHashMap<String, ArrayList<Degeneration>> getCracksIntegrationPoints() {
    return cracksIntegrationPoints;
  }

  /**
   * Checks, by singularity of acoustical tensor, if the strain localization
   * phenomenon occurs in any Gauss point. Note: If the medium is linear
   * isotropic (ConcreteCohesiveCrack), checks by tensile strength.
   * 
   * @return True if the strain localization phenomenon occurs in any Gauss
   * point.
   */
  public boolean checksStrainLocalization() {
    ListIterator<Degeneration> mps = getDegenerations().listIterator();
    if (this.getDegenerations().get(0).getMaterial() instanceof ConcreteCohesiveCrack) {
      double ft = this.getDegenerations().get(0).getMaterial().getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
      // double ft = 3.4;
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        IVector stress = null;
        try {
          stress = (IVector) degeneration.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
        } catch (Exception e) {
          e.printStackTrace();
        }
        IMatrix stressTensor = this.getAnalysisModel().getActiveDualInternalVariablesTensor(stress);
        IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(stressTensor);
        IMatrix eigenvalues = ievd.getD();
        for (int i = 0; i < eigenvalues.getNumRow(); i++) {
          if (eigenvalues.getElement(i, i) >= (ft - 1.0e-6)) {
            return true;
          }
        }
      }
      return false;
    } else if (this.getDegenerations().get(0).getMaterial() instanceof DamageableMaterial || (this.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))) {
      double dcrit = 0.5;
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        double damage = (double) degeneration.getRepresentation().getConstitutiveVariables("SDAMAGE");
        if (damage > dcrit) {
          this.currentDamageForCohesiveLaw = dcrit;
          degeneration.getRepresentation().getConstitutiveVariables("EQUIVALENT_STRAIN");
          this.criticalEquivalentStrain = ((DamageableMaterial) degeneration.getMaterial()).getDamageLaw().getEpsCrBisection(dcrit);
          // this.criticalEquivalentStrain = 0.000302015548072136;
          if (!(this.getDegenerations().get(0).getMaterial() instanceof ConcreteCohesiveCrack)) {
            this.changeElmMaterialForCohesivePropagation();
          }
          return true;
        }
      }
      return false;

    } else {
      while (mps.hasNext()) {

        Degeneration degeneration = mps.next();
        try {
          if (getAnalysisModel().checksStrainLocalization(degeneration.mountCt())) {
            return true;
          }
        } catch (Exception e) {
          e.printStackTrace();
          return false;
        }
      }
      return false;
    }
  }

  /**
   * Checks, by singularity of acoustical tensor, if the strain localization
   * phenomenon occurs in any Gauss point. Note: If the medium is linear
   * isotropic (ConcreteCohesiveCrack), checks by tensile strength.
   * 
   * @param degenerations ArrayList of degenerations where the localization
   * phenomenon should be investigated
   * 
   * @return True if the strain localization phenomenon occurs in any Gauss
   * point.
   */
  public boolean checksStrainLocalization(ArrayList<Degeneration> degenerations) {
    ListIterator<Degeneration> mps = degenerations.listIterator();
    if (degenerations.get(0).getMaterial() instanceof ConcreteCohesiveCrack && !(degenerations.get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))) {
      // double ft = 3.4;
      double ft = degenerations.get(0).getMaterial().getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        IVector stress = null;
        try {
          stress = (IVector) degeneration.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
        } catch (Exception e) {
          e.printStackTrace();
        }
        IMatrix stressTensor = this.getAnalysisModel().getActiveDualInternalVariablesTensor(stress);
        stressTensor.trim(this.getAnalysisModel().getNumberOfDualInternalVariables() - 1, this.getAnalysisModel().getNumberOfDualInternalVariables() - 1);
        IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(stressTensor);
        IMatrix eigenvalues = ievd.getD();
        for (int i = 0; i < eigenvalues.getNumRow(); i++) {
          if (eigenvalues.getElement(i, i) >= (ft - 1.0e-6)) {
            return true;
          }
        }
      }
      return false;
    } else if (this.getDegenerations().get(0).getMaterial() instanceof DamageableMaterial || (degenerations.get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))) {

      // int cont = 0;
      double dcrit = 0.5;
      // Degeneration dgAux = new PrescribedDegeneration();
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        double damage = (double) degeneration.getRepresentation().getConstitutiveVariables("SDAMAGE");
        if (damage > dcrit) {
          this.currentDamageForCohesiveLaw = dcrit;
          degeneration.getRepresentation().getConstitutiveVariables("EQUIVALENT_STRAIN");
          if (!(this.getDegenerations().get(0).getMaterial() instanceof ConcreteCohesiveCrack)) {
            this.criticalEquivalentStrain = ((DamageableMaterial) this.getDegenerations().get(0).getMaterial()).getDamageLaw().getEpsCrBisection(dcrit);
            this.changeElmMaterialForCohesivePropagation();
          }
          return true;
        }
      }
      return false;

    } else

    {
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        try {
          if (getAnalysisModel().checksStrainLocalization(degeneration.mountCt())) {
            return true;
          }
        } catch (Exception e) {
          e.printStackTrace();
          return false;
        }
      }
      return false;
    }
  }

  /**
   * Mounts states variables operator matrix for representing the jump produced
   * by the crack in a cohesive model of a 2-D problem. This method is limited
   * to one cohesive enrichment per node (i. e. it is not possible to use, par
   * example, trigonometric and Heaviside enrichment functions simultaneously
   * for the same node). It does not treat, as well, fracture crossing.
   * 
   * @param crackNaturalCoords integration point on crack
   * @param keys arrayList containing the keys for crack enrichment
   * @param i integer used to determine position in the loop of arrayList keys
   * @return nCrack states variables operator matrix representing the jump on
   * crack
   * @by Thaianne Oliveira
   */

  public IMatrix getStatesVariablesOperatorOnCrack(double[] crackNaturalCoords, String key) {
    IMatrix nCrack = new IMatrix(2, this.getNumberOfDegreesOfFreedom());
    IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
    IVector naturalCoordsInGlobalCoords = this.getCartesianPointCoords(crackNaturalCoords);
    IVector shapeFunction = ((EnrichedShape) this.getShape()).getOriginalShape().getShapeFunction(crackNaturalCoords, cartesianNodalCoordsMatrix);
    PointValues dofLabels;
    ArrayList<EnrichmentType> enrichmentArray;
    EnrichmentType enrich;
    ArrayList<Double> jumpFunction = new ArrayList<Double>();
    String aux = this.getListOfCracks().get(0).getReferenceCrackLabel();
    if (key.contains(aux)) {
      key = aux;
    }
    int column = 0;
    for (int j = 0; j < this.getIncidence().size(); j++) {
      dofLabels = this.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
      enrichmentArray = this.getIncidence().get(j).getNode().getArrayNodeValues(Node.ENRICHMENT_TYPE);
      int contEnrichArray = enrichmentArray.size();
      ArrayList<Double> finalJumpFunction = new ArrayList<Double>();
      for (int n = 0; n < contEnrichArray; n++) {
        enrich = enrichmentArray.get(n);
        if (enrich.isThisACohesiveCrackEnrichment()) {
          jumpFunction = enrich.getJumpAtEnrichmentFunctionOnCrack(naturalCoordsInGlobalCoords, this.getIncidence().get(j));
          for (int l = 0; l < jumpFunction.size(); l++) {
            finalJumpFunction.add(jumpFunction.get(l));
          }
        }
      }
      finalJumpFunction.trimToSize();
      int m = 0;
      for (int k = 0; k < dofLabels.getSize(); k++) {
        if (dofLabels.getStringPointValue(k).contains("-" + key + "-")) {
          if (k % 2 == 0) {
            nCrack.setElement(0, column, shapeFunction.getElement(j) * finalJumpFunction.get(m));
          } else {
            nCrack.setElement(1, column, shapeFunction.getElement(j) * finalJumpFunction.get(m));
          }
          m++;
        }
        column++;
      }
    }
    return nCrack;
  }

  /**
   * Returns the normal and tangential displacements associated with separation
   * of the surfaces of the crack in analysis at provided point. Note: The
   * normal and tangential displacements are computed in a local system
   * coordinates relative to normal and tangential direction, respectively, of
   * the crack surface.
   * 
   * @param p The provided point, in local coordinates of this element, located
   * at crack line domain.
   * @param crackLabel The label of the crack in analysis.
   *
   * @return The normal and tangential displacements associated with separation
   * of the surfaces of the analyzed crack at provided point.
   * 
   */

  public IVector getCrackOpening(double[] p, String crackLabel) {
    IMatrix cN = this.getCartesianNodalCoordsMatrix();
    IMatrix nCrack = this.getStatesVariablesOperatorOnCrack(p, crackLabel);

    IVector crackDisplacements = new IVector(nCrack.getNumCol());

    int dominion = this.getAnalysisModel().getDominion();
    PointValues dofLabels;
    PointValues degreesOfFreedom;

    int k = 0;
    for (int i = 0; i < this.getIncidence().size(); i++) {
      dofLabels = this.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS);
      degreesOfFreedom = this.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE);
      for (int j = 0; j < dofLabels.getSize(); j++) {
        crackDisplacements.setElement(k, degreesOfFreedom.getDoublePointValue(j));
        k++;
      }
    }

    IVector globalDisplacements = nCrack.mul(crackDisplacements);
    IPoint3d pIni = (IPoint3d) this.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
    IPoint3d pFin = (IPoint3d) this.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

    IMatrix l = DiscontinuityByGfem.getLocalCrackMatrixTransformation(pIni, pFin, dominion);

    IVector localDisplacements = l.mul(globalDisplacements);

    return localDisplacements;
  }

  /**
   * Returns the normal and tangential displacements associated with separation
   * of the surfaces of the crack in analysis at provided point. Note: The
   * normal and tangential displacements are computed in a local system
   * coordinates relative to normal and tangential direction, respectively, of
   * the crack surface.
   * 
   * @param p The provided point, in local coordinates of this element, located
   * at crack line domain.
   * @param crackLabel The label of the crack in analysis.
   * @return The normal and tangential displacements associated with separation
   * of the surfaces of the analyzed crack at provided point.
   */

  public IVector getCrackOpening(double[] p, String crackLabel, String discontinuityType) {
    IMatrix cN = this.getCartesianNodalCoordsMatrix();
    IMatrix localDerivates = ((EnrichedShape) this.getShape()).getOriginalShape().getDerivedShapeFunction(p, cN);
    IVector shape = ((EnrichedShape) this.getShape()).getOriginalShape().getShapeFunction(p, cN);
    IMatrix n = this.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);

    IVector crackDofs = new IVector(n.getNumCol());

    int dominion = this.getAnalysisModel().getDominion();

    PointValues dofLabels;
    PointValues degreesOfFreedom;
    for (int i = 0; i < this.getIncidence().size(); i++) {
      dofLabels = this.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS);
      degreesOfFreedom = this.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE);
      int k = 0;
      for (int j = 0; j < dofLabels.getSize(); j++) {
        if (dofLabels.getStringPointValue(j).contains("-" + crackLabel + "-")) {
          crackDofs.setElement(dominion * i + k, degreesOfFreedom.getDoublePointValue(j));
          k++;
        }
      }
    }

    final IVector globalDisplacements = n.mul(crackDofs);
    IPoint3d pIni = null;
    IPoint3d pFin = null;
    if (discontinuityType.equals("DiscontinuityByGFEM")) {
      pIni = (IPoint3d) this.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) this.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
    } else if (discontinuityType.equals("crackgrowthByGFEM")) {
      pIni = (IPoint3d) this.getElementValues(crackLabel + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) this.getElementValues(crackLabel + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT);
    }

    IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
    double scale = 1.0 / crackOrientation.norm();
    crackOrientation.scale(scale);

    // The transformation matrix of the global system (XYZ) to the crack local
    // system (normal x tangential).
    IMatrix l = new IMatrix(dominion, dominion);
    if (dominion == 2) {
      double cos = crackOrientation.getElement(1);
      double sin = -crackOrientation.getElement(0);
      l.setElement(0, 0, cos);
      l.setElement(0, 1, sin);
      l.setElement(1, 0, -sin);
      l.setElement(1, 1, cos);
    } else {
      throw new UnsupportedOperationException("Operation not supported");
    }

    IVector localDisplacements = l.mul(globalDisplacements);

    return localDisplacements;
  }

  /**
   * To be erased
   */

  public void initCrackTipDegeneration() {
    if (!this.listOfCracks.isEmpty()) {
      int size = this.listOfCracks.size();
      ArrayList<IPoint3d> crackTip = new ArrayList<IPoint3d>();
      if (this.listOfCracks.get(size - 1).isThisTheFirstCrackSegment()) {
        crackTip.add(this.listOfCracks.get(size - 1).getFirstPoint());
      }
      if (this.listOfCracks.get(size - 1).isThisTheLastCrackSegment()) {
        crackTip.add(this.listOfCracks.get(size - 1).getLastPoint());
      }
      ListIterator<IPoint3d> crackTipPoints = crackTip.listIterator();
      while (crackTipPoints.hasNext()) {
        IPoint3d crackT = crackTipPoints.next();
        Representation representation = new Representation();
        INaturalCoords nc = this.getNaturalCoords2(crackT);
        representation.setNaturalcoords(nc);
        representation.setWeight(1.0);
        representation.setAnalysisModel(this.getAnalysisModel());
        representation.setCm(this.getDegenerations().get(0).getRepresentation().getCm());
        PrescribedDegeneration pdg = new PrescribedDegeneration();
        pdg.setLabel(this.listOfCracks.get(size - 1).getLabel() + "-IP-CrackTip");
        pdg.setMaterial(this.getDegenerations().get(0).getMaterial());
        double t = ((PrescribedDegeneration) this.getDegenerations().get(0)).getThickness();
        pdg.setThickness(t);
        pdg.setRepresentation(representation);
        pdg.init();
        this.crackTipIntegPoints.add(pdg);
      }
    }
  }

  // Rever

  public void initCrackTipDegenerationForBuildCrack(IPoint3d crackTip, String crackLabel) {

    Representation representation = new Representation();
    INaturalCoords nc = this.getNaturalCoords2(crackTip);
    representation.setNaturalcoords(nc);
    representation.setWeight(1.0);
    representation.setAnalysisModel(this.getAnalysisModel());
    representation.setCm(this.getDegenerations().get(0).getRepresentation().getCm());
    PrescribedDegeneration pdg = new PrescribedDegeneration();
    pdg.setLabel(crackLabel + "-IP-CrackTip");
    pdg.setMaterial(this.getDegenerations().get(0).getMaterial());
    double t = ((PrescribedDegeneration) this.getDegenerations().get(0)).getThickness();
    pdg.setThickness(t);
    pdg.setRepresentation(representation);
    pdg.init();
    this.crackTipIntegPoints.add(pdg);
  }

  // Rever

  public void initCrackTipDegenerationForUpdate(IPoint3d crackTip, String crackLabel) {

    Representation representation = new Representation();
    INaturalCoords nc = this.getNaturalCoords2(crackTip);
    representation.setNaturalcoords(nc);
    representation.setWeight(1.0);
    representation.setAnalysisModel(this.getAnalysisModel());
    representation.setCm(this.getDegenerations().get(0).getRepresentation().getCm());
    PrescribedDegeneration pdg = new PrescribedDegeneration();
    pdg.setLabel(crackLabel + "-IP-CrackTip");
    pdg.setMaterial(this.getDegenerations().get(0).getMaterial());
    double t = ((PrescribedDegeneration) this.getDegenerations().get(0)).getThickness();
    pdg.setThickness(t);
    pdg.setRepresentation(representation);
    pdg.init();
    ArrayList<Degeneration> crackTipIntegPointAux = new ArrayList<Degeneration>();
    crackTipIntegPointAux.add(pdg);
    this.setCrackTipIntegPoints(crackTipIntegPointAux);
  }

  /**
   * This method computes the state variable vector at a given point inside an
   * element (u = Nu_i). Suitable for 2D only
   * @param coords point coords
   * @return displacement matrix containing the states variables (in the
   * principal diagonal)
   * @throws Exception
   */

  public IMatrix getStateVariableAtAnElementPoint(IPoint3d coords) {
    int problemDimension = this.getAnalysisModel().getDominion();
    IMatrix u = new IMatrix(this.getNumberOfDegreesOfFreedom() / problemDimension, problemDimension);
    int row = 0;
    for (int i = 0; i < this.getIncidence().size(); i++) {
      Node currentNode = this.getIncidence().get(i);
      ArrayList<Double> displacements = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
      for (int j = 0; j < currentNode.getNumberOfDegreesOfFreedom(); j++) {
        if (j % 2 == 0) {
          u.setElement(row, 0, displacements.get(j));
        } else {
          u.setElement(row, 1, displacements.get(j));
          row++;
        }
      }
    }
    IPoint3d naturalCoords = this.getNaturalCoords(coords);
    double[] nC = { naturalCoords.getX(), naturalCoords.getY(), naturalCoords.getZ() };
    EnrichedShape shape = (EnrichedShape) this.getShape();
    IMatrix shapeFunction = shape.getShapeFunction(nC, this);
    IMatrix displacement = shapeFunction.mul2(u);
    return displacement;
  }

  @Override
  public double getElmCoefficient() {
    if (this.isRedefined) {
      return 1.0;
    } else {
      return super.getElmCoefficient();
    }
  }

  /**
   * This method changes the material and the constitutive model of all elements
   * degenerations in a element where a crack is nucleated (from a non-linear
   * constituive model to a Linear Elastic Constitutive Model). The main goal is
   * to simulate the transition from diffusive fracture to discrete fracture.
   */

  public void changeElmMaterialForCohesivePropagation() {
    double gf = 0.08;
    double ft = 2.0;
    double dinit = 0.0;
    double e = 0.0;
    if (this.getDegenerations().get(0).getMaterial().materialValuesContainsKey(Material.ELASTICITY)) {
      e = this.getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
    } else if (this.getDegenerations().get(0).getMaterial().materialValuesContainsKey(Material.E0)) {
      e = this.getDegenerations().get(0).getMaterial().getMaterialValues(Material.E0);
    }
    double v = this.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");

    ft = ft * (1 - this.currentDamageForCohesiveLaw);
    // gf = gf * (1 - this.currentDamageForCohesiveLaw);
    e = e * (1 - this.currentDamageForCohesiveLaw);

    Material mat = new ConcreteCohesiveCrack();
    mat.setLabel("crackedElmMat" + this.getLabel());
    mat.setMaterialValues(Material.ELASTICITY, e);
    mat.setMaterialValues(Material.POISSON, v);
    mat.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, gf);
    mat.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, ft);
    mat.setMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, dinit);

    this.previousCm = this.getConstitutiveModel();
    this.previousMat = this.getDegenerations().get(0).getMaterial();

    double tDamage = (((DamageableMaterial) this.previousMat).getDamageLaw()).getInelasticModulus(this.criticalEquivalentStrain);

    ConstitutiveModel cm = new LinearElasticConstModel();
    this.setConstitutiveModel(cm);

    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      ((PrescribedDegeneration) dgn).setMaterial(mat);
      dgn.getRepresentation().setCm(cm);
      dgn.getRepresentation().getConstitutiveVariables().put("SDAMAGE", this.currentDamageForCohesiveLaw);
      dgn.getRepresentation().getConstitutiveVariables().put("EQUIVALENT_STRAIN", this.criticalEquivalentStrain);
      dgn.getRepresentation().getConstitutiveVariables().put("KAPPA", this.criticalEquivalentStrain);
      dgn.getRepresentation().getConstitutiveVariables().put("TDAMAGE", tDamage);
    }
  }
  
  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in all element nodes. This method places all
   * Extrapolated Internal Variables at each node in one column of output matrix.
   * @param key The key of the internal values of the element (ex: strains -> Key = IVAR, stresses -> Key = DIVAR).
   * @param nRow number of values
   * @param nCols number of integration points
   * @param isNormalized indicates if the extrapolated values are normalized
   * @param supValue superior value of normalization
   * @param infValue inferior value of normalization
   * @return nodalInternalVar The Extrapolated Internal Variables in all element nodes.
   */
  
  @Override
  public IMatrix getExtrapolatedValues(String key, int nRow, int nCols, boolean isNormalized, double supValue, double infValue) {
    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
    IMatrix allValues = new IMatrix(nRow, nCols);
    for (int i = 0; i < nCols; i++) {
      Degeneration dg = (super.getElm().getDegenerations().get(i));
      coords.add(dg.getRepresentation().getNaturalcoords());
      IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
      // IVector iv = getPointInternalVariables(dg);
      for (int j = 0; j < iv.getSize(); j++) {
        allValues.setElement(j, i, iv.getElement(j));
      }
    }

    IMatrix values = new IMatrix(nRow, super.getElm().getIncidence().size());
    for (int i = 0; i < allValues.getNumRow(); i++) {
      ArrayList<Double> a = allValues.getRow(i);
      IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
      IVector extrapolated = new IVector(nodeNatCoords.getNumCol());
      if (this.isRedefined()) {
        extrapolated = extrapolatesToNodes(coords, a, this.isRedefined);
      } else {
        extrapolated = extrapolatesToNodes(coords, a);
      }
      if (isNormalized) {
        double[] normalizing = new double[extrapolated.getSize()];
        for (int cont = 0; cont < extrapolated.getSize(); cont++) {
          double value = extrapolated.getElement(cont);
          if (value > supValue) {
            value = supValue;
          }
          if (value < infValue) {
            value = infValue;
          }
          normalizing[cont] = value;
        }
        extrapolated = new IVector(normalizing);
      }
      values.setRow(i, extrapolated);
    }
      
    return values;
  }
  
  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
    return super.getElm().extrapolatesToNodes(a, d);
  }
  
  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d, boolean isRedefined) {
    return super.getElm().extrapolatesToNodes(a, d, isRedefined);
  }

  public String getDiscontinuityType() {
    return discontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    this.discontinuityType = discontinuityType;
  }

  public ArrayList<Element> getNeighborhood() {
    return neighborhood;
  }

  public void setNeighborhood(ArrayList<Element> neighborhood) {
    this.neighborhood = neighborhood;
  }

  public ArrayList<DiscontinuityByGfem> getListOfCracks() {
    return listOfCracks;
  }

  public void setListOfCracks(ArrayList<DiscontinuityByGfem> listOfCracks) {
    this.listOfCracks = listOfCracks;
  }

  public ArrayList<Degeneration> getCrackTipIntegPoints() {
    return crackTipIntegPoints;
  }

  public void setCrackTipIntegPoints(ArrayList<Degeneration> crackTipIntegPoints) {
    this.crackTipIntegPoints = crackTipIntegPoints;
  }

  /**
   * Returns if is Split.
   * 
   * @return the isSplit
   */
  public boolean isSplit() {
    return isSplit;
  }

  /**
   * Sets if is Split.
   * 
   * @param isSplit the isSplit to set
   */
  public void setSplit(boolean isSplit) {
    this.isSplit = isSplit;
  }

  /**
   * @return the isCrackTipInside
   */
  public boolean isCrackTipInside() {
    return isCrackTipInside;
  }

  /**
   * @param isSplit the isCrackTipInside to set
   */
  public void setCrackTipInside(boolean isCrackTipInside) {
    this.isCrackTipInside = isCrackTipInside;
  }

  /**
   * @return isFullyDivided
   */
  public boolean isFullyDivided() {
    return isFullyDivided;
  }

  /**
   * @param isFullyDivided the isFullyDivided to set
   */
  public void setFullyDivided(boolean isFullyDivided) {
    this.isFullyDivided = isFullyDivided;
  }

  /**
   * To avoid errors in CrackGrowthByGfem Needs to be corrected
   * @param label
   */

  public void setDiscontTypeLabel(String label) {
    // TODO Auto-generated method stub

  }

  /**
   * Return true if the element had his numerical integration redefined or false
   * otherwise. Utilized for numerical integration strategies associated with
   * elements that are cut by a crack.
   * 
   * @return the isRedefined
   */
  public boolean isRedefined() {
    return isRedefined;
  }

  /**
   * Sets true if the element had his numerical integration redefined or false
   * otherwise. Utilized for numerical integration strategies associated with
   * elements that are cut by a crack.
   * 
   * @param isRedefined the isRedefined to set
   */
  public void setRedefined(boolean isRedefined) {
    this.isRedefined = isRedefined;
  }

  /**
   * Gets the crack intersection point on propagation
   * @return crack intersection point
   */

  public IPoint3d getCrackIntersection() {
    return crackIntersection;
  }

  /**
   * @param crackIntersection crack intersection point to set
   */

  public void setCrackIntersection(IPoint3d crackIntersection) {
    this.crackIntersection = crackIntersection;
  }

  public boolean isConverged() {
    return isConverged;
  }

  public void setConverged(boolean isConverged) {
    this.isConverged = isConverged;
  }

  public double getCurrentDamageForCohesiveLaw() {
    return currentDamageForCohesiveLaw;
  }

  public void setCurrentDamageForCohesiveLaw(double currentDamageForCohesiveLaw) {
    this.currentDamageForCohesiveLaw = currentDamageForCohesiveLaw;
  }

  public double getCriticalEquivalentStrain() {
    return criticalEquivalentStrain;
  }

  public void setCriticalEquivalentStrain(double criticalEquivalentStrain) {
    this.criticalEquivalentStrain = criticalEquivalentStrain;
  }

  /**
   * Returns the previous ConstitutiveModel in C-D models of this Element.
   * @return The PreviousConstitutiveModelof this Element.
   */

  public ConstitutiveModel getPreviousCm() {
    return previousCm;
  }

  /**
   * Sets the PreviousConstitutiveModel of this Element in C-D models.
   * @param previousCm The PreviousConstitutiveModel of this Element.
   */

  public void setPreviousCm(ConstitutiveModel previousCm) {
    this.previousCm = previousCm;
  }

  /**
   * Returns the previous Material in C-D models of this Element.
   * @return The Material of this Element.
   */

  public Material getPreviousMat() {
    return previousMat;
  }

  /**
   * Sets the the previous Material of this Element in C-D models.
   * @param previousMat The previous Material of this Element.
   */

  public void setPreviousMat(Material previousMat) {
    this.previousMat = previousMat;
  }

  public boolean isNotched() {
    return isNotched;
  }

  public void setNotched(boolean isNotched) {
    this.isNotched = isNotched;
  }

  public boolean isProceedOnSubdivision() {
    return proceedOnSubdivision;
  }

  public void setProceedOnSubdivision(boolean proceedOnSubdivision) {
    this.proceedOnSubdivision = proceedOnSubdivision;
  }
  
  
  
  

}