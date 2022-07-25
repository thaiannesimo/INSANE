/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.MzcKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.analysismodel.XigaAnalysisModel;
import br.ufmg.dees.insane.analysismodel.XigaPlaneStrain;
import br.ufmg.dees.insane.analysismodel.XigaPlaneStress;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.IgaAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.assembler.XigaAssembler;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralIga;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.igamodel.model.IgaModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.shape.EnrichedShapeXiga;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observer;

/**
 * A class representing a Linear Solver.
 * 
 * @author Jamile Fuina, Roque Pitangueira, Flavio Fonseca, Felipe Felix,
 *         Alexandre Lopes
 * @since July 2005, last modified August 2010
 */
public class SteadyState extends Solution implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private final LinearEquationSystems sel = new LinearEquationSystems();
  private Assembler assembler;
  private LoadCombination loadCombination;
  private ValueCombination restraintCombination;

  @Override
  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override
  public void setAssembler(Assembler asb) {
    this.assembler = asb;
    asb.init();
  }

  /**
   * Returns keys.
   * 
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = "Not Supported";
    return keys;
  }

  @Override
  public void execute() throws Exception {
    if (assembler.getSizeOfXu() != 0) {
      sel.setBVector(new IVector(assembler.getSizeOfXu()));
      assembler.addLoading(loadCombination);
      // karla doutorado
      if (assembler instanceof IgaAssembler) {
        ((IgaAssembler) assembler).addRestraints(((IgaModel) assembler.getModel()).getRestraints());
      }

      // karla doutorado

      if ((assembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
        ((GFemAssembler) assembler).addRestraints(restraintCombination);
      }
      IVector v = assembler.getNp();
      sel.addToBVector(v);
      sel.addToBVector(assembler.getEp());
      sel.addToBVector(this.getCupXp());

      if (this.assembler.getModel() instanceof MfreeModel || this.assembler.getModel() instanceof HpCloudModel) {
        if (!this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
          IVector f = null;
          if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
            f = ((MfreeAssembler) this.assembler).getQlm();
          } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
            f = ((MfreeAssembler) this.assembler).getRpm();
          } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
            f = ((MfreeAssembler) this.assembler).getRNm();
            f.add(((MfreeAssembler) this.assembler).getRNmComplementary());
          }
          sel.addToBVector(f);
        }
      }

      if (this.assembler.getModel() instanceof IgaModel) {
        if (!this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
          IVector f = null;
          if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
            f = null;
          } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
            f = ((IgaAssembler) this.assembler).getRpm();
          } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
            f = ((IgaAssembler) this.assembler).getRpm();
            f.add(((IgaAssembler) this.assembler).getRNmComplementary());
          }
          sel.addToBVector(f);
        }
      }

      long startTime = System.currentTimeMillis();
      IMatrix cuu = assembler.getCuu();
      // //GMF
      // System.out.println("Cuu");
      // System.out.println(cuu);
      long endTime = System.currentTimeMillis();
      System.out.printf("\nAssembling CUU(%6d x %6d) took %d ms\n", cuu.getNumRow(), cuu.getNumRow(), (endTime - startTime));
      sel.setAMatrix(cuu);

      // Choice of the solver:
      String solverName = new String();
      if (this.getSolverType() == 1) { // Babuska Method with Pre-Conditioned
                                       // Conjugate Gradients
        sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());
        solverName = "babuskaSolverWithPCCGDiag";
      } else if (this.getSolverType() == 2) { // Babuska Method with Crout
        sel.babuskaSolverWithCrout(cuu, sel.getBVector());
        solverName = "babuskaSolverWithCrout";

      } else if (this.getSolverType() == 3) { // Babuska Method with Cholesky
        sel.babuskaSolverWithCholesky(cuu, sel.getBVector());
        solverName = "babuskaSolverWithCholesky";

      } else if (this.getSolverType() == 4) { // Babuska Method with with
                                              // Pre-Conditioned Conjugate
                                              // Gradients and Cholesky
        sel.babuskaSolverWithPccgCholInc(cuu, sel.getBVector());
        solverName = "babuskaSolverWithPCCGCholInc";

      } else if (this.getSolverType() == 5) { // Cholesky Method
        sel.choleskySolver(cuu, sel.getBVector());
        solverName = "Cholesky";

      } else if (this.getSolverType() == 6) { // Crout Method
        sel.croutSolver(cuu, sel.getBVector());
        solverName = "Crout";

      } else if (this.getSolverType() == 7) { // Pre-Conditioned Conjugate
                                              // Gradients Method
        sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());
        solverName = "preconditionedConjugateGradientsSolver";

      } else if (this.getSolverType() == 9) { // LDL^T Skyline
        sel.setXVector(((SkylineMatrix) cuu).ldltSolver(sel.getBVector(), 3));
        solverName = "LDL^T Skyline";

      } else if (this.getSolverType() == 100) { // Flame
        double[] w = new double[sel.getBVector().getSize()];
        w = ((FlameMatrix) cuu).flameSolve(sel.getBVector().getVector(), w, sel.getBVector().getSize(), 1);
        sel.setXVector(new IVector(w));
        solverName = "Flame";

      } else if (this.getSolverType() == 200) { // SuiteSparse
        double[] w = new double[sel.getBVector().getSize()];
        w = ((SparseMatrix) cuu).sparseSolver2(sel.getBVector().getVector(), w);
        sel.setXVector(new IVector(w));
        solverName = "SuiteSparse/umfpack";

      } else if (this.getSolverType() == 201) { // SuiteSparse + Babuska
        double[] w = new double[sel.getBVector().getSize()];
        w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
        sel.setXVector(new IVector(w));
        solverName = "SuiteSparse/umfpack (Babuska)";

      } else {
        sel.croutSolver(cuu, sel.getBVector());
        solverName = "Default (Crout)";
      }
      System.out.println("\nSolver type: " + solverName);
      sel.setAMatrix(cuu);

      IVector xuEn = sel.getXVector();
      assembler.setXu(sel.getXVector());

      sel.setAMatrix(assembler.getCpu());
      sel.setXVector(assembler.getXu());
      sel.solverB();
      sel.subFromBVector(assembler.getEu());
      sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      sel.subFromBVector(assembler.getNu());

      assembler.setNu(sel.getBVector());
      // assembler.setXp();
      // assembler.update();

      if (this.assembler.getModel() instanceof GFemModel || this.assembler.getModel() instanceof MfreeModel) {
        IVector desl = null;
        IVector desl1 = null;
        if (this.assembler.getModel() instanceof HpCloudModel) {
          desl = xuEn;
          IConsole.println("Displacement parameter = [" + xuEn + "]");
          desl1 = assembler.getX();
          IConsole.println("Displacement = [" + desl1 + "]");
        } else {
          desl = assembler.getX();
        }
        IVector forc = assembler.getE();
        // IConsole.println("Force = [" + forc + "]");

        forc.add(assembler.getN());
        double strainEnergy = (desl.dot(forc)) / 2;
        int ngl = forc.getSize();
        System.out.println("\nStrain Energy = " + strainEnergy);
        System.out.println("Degrees of freedom = " + ngl);

        double strainEnergy2 = 0.0;
        // IMatrix originalDerivedShapeFunction = new IMatrix();
        /*
         * for (int i = 0; i <
         * this.getAssembler().getModel().getElementsList().size(); i++) {
         * Element aux =
         * this.getAssembler().getModel().getElementsList().get(i);
         * ListIterator<Degeneration> gns =
         * aux.getDegenerations().listIterator(); PlaneStress analysisModel =
         * (PlaneStress) aux.getAnalysisModel(); IMatrix
         * cartesianNodalCoordsMatrix =
         * aux.getLocalCartesianNodalCoordsMatrix(); Shape shape = (Shape)
         * aux.getShape(); double strainEnergyElement = 0; while (gns.hasNext())
         * { Degeneration degeneration = gns.next(); double[] naturalCoords =
         * degeneration.getRepresentation().getNaturalcoords().toDouble();
         * originalDerivedShapeFunction =
         * shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
         * cartesianNodalCoordsMatrix); double integrationFactor =
         * analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
         * degeneration.getGeometricProperties()); double weight =
         * degeneration.getRepresentation().getWeight(); double jac =
         * analysisModel.getJacobianTransformation(originalDerivedShapeFunction,
         * cartesianNodalCoordsMatrix); double coeff = aux.getElmCoefficient();
         * IVector stresses = aux.getPointDualInternalVariables(naturalCoords);
         * IVector strains = aux.getPointInternalVariables(naturalCoords);
         * double u = stresses.getElement(0) * strains.getElement(0) +
         * stresses.getElement(1) * strains.getElement(1) +
         * stresses.getElement(2) * strains.getElement(2); u = u * 0.5 * jac *
         * weight * coeff * integrationFactor; strainEnergy2 += u;
         * strainEnergyElement += u; } // System.out.println(
         * strainEnergyElement); }
         */
        System.out.println("Strain Energy new = " + strainEnergy2);
      }

      // Inicio Karla doutorado

      IVector desl = assembler.getX();

      System.out.println("Deslocamentos:" + desl);

      IVector forc = assembler.getE();

      System.out.println("Forcas:" + forc);

      // IConsole.println("Force = [" + forc + "]");

      forc.add(assembler.getN());
      double strainEnergy = (desl.dot(forc)) / 2;
      int ngl = forc.getSize();
      System.out.println("\nStrain Energy = " + strainEnergy);
      System.out.println("Degrees of freedom = " + ngl);

      if (assembler instanceof IgaAssembler) {
        if (assembler instanceof XigaAssembler) {

          double strainEnergy2 = 0.0;
          IMatrix originalDerivedShapeFunction = new IMatrix();
          for (int i = 0; i < this.getAssembler().getModel().getElementsList().size(); i++) {
            Element aux = this.getAssembler().getModel().getElementsList().get(i);

            if (((XigaElement) aux).elementValuesContainsKey(XigaElement.STEP_GL)) {
              // if (((XigaElement)
              // aux).getElementValues(XigaElement.STEP_GL).equals("3")) {

              PlaneStress analysisModel = (PlaneStress) aux.getAnalysisModel();
              IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
              Shape shape = (Shape) aux.getShape();
              double strainEnergyElement = 0;

              ListIterator<XigaElement> le = ((ArrayList<XigaElement>) aux.getElementValues("LOCAL_ELEMENTS")).listIterator();
              while (le.hasNext()) {
                XigaElement sonElement = le.next();
                ListIterator<Degeneration> gns = sonElement.getDegenerations().listIterator();
                shape = (Shape) sonElement.getShape();
                while (gns.hasNext()) {

                  Degeneration degeneration = gns.next();

                  double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

                  originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, sonElement.getCartesianNodalCoordsMatrix(), sonElement.getParametricElm().getcE(),
                      sonElement.getParametricElm().getWeightElement());

                  double weight = degeneration.getRepresentation().getWeight();
                  double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, sonElement.getCartesianNodalCoordsMatrix());
                  double coeff = sonElement.getElmCoefficient();
                  double integrationFactor = analysisModel.getIntegrationFactor(null, sonElement.getCartesianNodalCoordsMatrix(), degeneration.getGeometricProperties());

                  double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();
                  IVector stresses = sonElement.getPointDualInternalVariables(naturalCoordsSon);
                  IVector strains = sonElement.getPointInternalVariables(naturalCoordsSon);
                  double u = stresses.getElement(0) * strains.getElement(0) + stresses.getElement(1) * strains.getElement(1) + stresses.getElement(2) * strains.getElement(2);
                  u = u * 0.5 * jac * weight * coeff * integrationFactor;
                  strainEnergy2 += u;
                  strainEnergyElement += u;

                }

              }

            } else {

              ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
              PlaneStress analysisModel = (PlaneStress) aux.getAnalysisModel();
              IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
              Shape shape = (Shape) aux.getShape();
              double strainEnergyElement = 0;
              while (gns.hasNext()) {
                Degeneration degeneration = gns.next();
                double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
                originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, aux.getParametricElm().getcE(),
                    aux.getParametricElm().getWeightElement());
                double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
                double weight = degeneration.getRepresentation().getWeight();
                double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
                double coeff = aux.getElmCoefficient();
                IVector stresses = aux.getPointDualInternalVariables(naturalCoords);
                IVector strains = aux.getPointInternalVariables(naturalCoords);
                double u = stresses.getElement(0) * strains.getElement(0) + stresses.getElement(1) * strains.getElement(1) + stresses.getElement(2) * strains.getElement(2);
                u = u * 0.5 * jac * weight * coeff * integrationFactor;
                strainEnergy2 += u;
                strainEnergyElement += u;
              }
              // System.out.println( strainEnergyElement);
            }
          }
          System.out.println("Strain Energy new = " + strainEnergy2);
        }

        else {
          double strainEnergy2 = 0.0;
          IMatrix originalDerivedShapeFunction = new IMatrix();
          for (int i = 0; i < this.getAssembler().getModel().getElementsList().size(); i++) {
            QuadrilateralIga aux = (QuadrilateralIga) this.getAssembler().getModel().getElementsList().get(i);
            ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
            PlaneStrain analysisModel = (PlaneStrain) aux.getAnalysisModel();
            IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
            Shape shape = (Shape) aux.getShape();
            double strainEnergyElement = 0;
            while (gns.hasNext()) {
              Degeneration degeneration = gns.next();
              double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
              originalDerivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, aux.getcE(), aux.getWeightElement());
              double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
              double weight = degeneration.getRepresentation().getWeight();
              double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
              double coeff = aux.getElmCoefficient();
              IVector stresses = aux.getPointDualInternalVariables(naturalCoords);
              IVector strains = aux.getPointInternalVariables(naturalCoords);
              double u = stresses.getElement(0) * strains.getElement(0) + stresses.getElement(1) * strains.getElement(1) + stresses.getElement(2) * strains.getElement(2);
              u = u * 0.5 * jac * weight * coeff * integrationFactor;
              strainEnergy2 += u;
              strainEnergyElement += u;
            }
            // System.out.println( strainEnergyElement);
          }
          System.out.println("Strain Energy new = " + strainEnergy2);
        }
      } else {
        double strainEnergy2 = 0.0;
        /*
         * IMatrix originalDerivedShapeFunction = new IMatrix(); for (int i = 0;
         * i < this.getAssembler().getModel().getElementsList().size(); i++) {
         * Element aux =
         * this.getAssembler().getModel().getElementsList().get(i);
         * ListIterator<Degeneration> gns =
         * aux.getDegenerations().listIterator(); PlaneStress analysisModel =
         * (PlaneStress) aux.getAnalysisModel(); IMatrix
         * cartesianNodalCoordsMatrix =
         * aux.getLocalCartesianNodalCoordsMatrix(); Shape shape = (Shape)
         * aux.getShape(); double strainEnergyElement = 0; while (gns.hasNext())
         * { Degeneration degeneration = gns.next(); double[] naturalCoords =
         * degeneration.getRepresentation().getNaturalcoords().toDouble();
         * originalDerivedShapeFunction =
         * shape.getDerivedShapeFunction(naturalCoords,
         * cartesianNodalCoordsMatrix); double integrationFactor =
         * analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
         * degeneration.getGeometricProperties()); double weight =
         * degeneration.getRepresentation().getWeight(); double jac =
         * analysisModel.getJacobianTransformation(originalDerivedShapeFunction,
         * cartesianNodalCoordsMatrix); double coeff = aux.getElmCoefficient();
         * IVector stresses = aux.getPointDualInternalVariables(naturalCoords);
         * IVector strains = aux.getPointInternalVariables(naturalCoords);
         * double u = stresses.getElement(0) * strains.getElement(0) +
         * stresses.getElement(1) * strains.getElement(1) +
         * stresses.getElement(2) * strains.getElement(2); u = u * 0.5 * jac *
         * weight * coeff * integrationFactor; strainEnergy2 += u;
         * strainEnergyElement += u; } // System.out.println(
         * strainEnergyElement); }
         */
        System.out.println("Strain Energy new = " + strainEnergy2);
      }
      
      /*this.calculateDisplacement();
      this.calculateSIF();
      this.calculateStress();*/

      if (assembler instanceof XigaAssembler) {
        XigaElement aux = (XigaElement) this.getAssembler().getModel().getElementsList().get(0);

        if (((XigaElement) aux).elementValuesContainsKey(XigaElement.STEP_GL)) {

          int step = ((Integer) ((XigaElement) aux).getElementValues("STEP_GL"));

          if (step == 3) {

            this.calculateDisplacementGL();
            this.calculateSIF();
            this.calculateStressGL();

          }
        }
      } else if (assembler instanceof GFemAssembler) {
        GFemElement aux = (GFemElement) this.getAssembler().getModel().getElementsList().get(0);

        if (((GFemElement) aux).elementValuesContainsKey(XigaElement.STEP_GL)) {

          int step = ((Integer) ((GFemElement) aux).getElementValues("STEP_GL"));

          if (step == 3) {

            //this.calculateDisplacementGL();
            this.calculateSIF();
            //this.calculateStressGL();

          }
        }
      }

      // Fim Karla doutorado

    } else {

      assembler.addLoading(loadCombination);

      sel.setBVector(new IVector(assembler.getSizeOfXp()));

      sel.subFromBVector(assembler.getEu());
      sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      sel.subFromBVector(assembler.getNu());

      assembler.setNu(sel.getBVector());
      assembler.setXp();
      assembler.update();
    }
  }

  /**
   * Returns the Cup*Xp of this Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * 
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private IVector getCupXp() throws Exception {
    IMatrix cup = assembler.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, assembler.getXp());
    fed.negate();
    return (fed);
  }

  /**
   * Returns the Cpp*Xp of this Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   * 
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  private IVector getCppXp() throws Exception {
    IMatrix cpp = assembler.getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, assembler.getXp());
    return (fed);
  }

  @Override
  public void addObserver(Observer arg0) {
    super.addObserver(arg0); // HM
  }

  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public ValueCombination getRestraintCombination() {
    return restraintCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination lc) {
    this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
    this.loadCombination = lc;
  }

  @Override
  public void setRestraintCombination(ValueCombination lc) {
    ((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
    this.restraintCombination = lc;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
        || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
        || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
  }

  /**
   * Returns the sel.
   * 
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }

  /**
   * giveMeDisplacement.
   * 
   * @param b global coordinate
   * @param e1 is the element that b lies on it
   * @return Ivector.
   */
  public IVector giveMeDisplacement(double[] b, GFemElement e1) {
    double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
    double[] nodalDisplacementOnDouble = e1.getStateVariables();
    IVector despilacement = null;
    IMatrix shapeFunction = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
    IMatrix cN = e1.getLocalCartesianNodalCoordsMatrix();
    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    IMatrix shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
    int problemDimension = cN.getNumCol();
    //
    if (problemDimension == 2) {
      if (e1.getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
        IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
        despilacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
        //
      } else {
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }
        IMatrix shapeF = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
        despilacement = shapeF.mulDiagonal(nodalDisplacement);
      }
    } else if (problemDimension == 3) {
      IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
      despilacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    }
    return despilacement;
  }

  //Karla doutorado
  public void calculateDisplacement() {
    System.out.println("Deslocamentos");

    for (int i = 0; i < 2; i++) {
      double[] b = { 0, 0, 0 };

      if (i == 0) {
        b[0] = 10;
        b[1] = 10.001;
        b[2] = 0;
      } else {
        b[0] = 10;
        b[1] = 9.999;
        b[2] = 0;
      }

      if (assembler instanceof XigaAssembler) {

        XigaElement aux;
        if (i == 0) {
          aux = (XigaElement) assembler.getModel().getElementsList().get(35);
        } else {
          aux = (XigaElement) assembler.getModel().getElementsList().get(35);

        }
        IMatrix nFinal = new IMatrix(3, aux.getNumberOfDegreesOfFreedom() / 3);

        double[] natCoordInGlobalElement = aux.getNaturalCoords(new IPoint3d(b[0], b[1], b[2])).getCoords();

        nFinal = ((EnrichedShapeXiga) aux.getShape()).getShapeFunction(natCoordInGlobalElement, aux);

        IVector dis = new IVector(aux.getStateVariables());

        int tamanho = dis.getSize() / 2;

        IMatrix dis2 = new IMatrix(2, tamanho);
        for (int k = 0; k < tamanho; k++) {

          dis2.setElement(0, k, dis.getElement(2 * k));
          dis2.setElement(1, k, dis.getElement(2 * k + 1));
          // dis2.setElement(2, k, dis.getElement(3*k+2));

        }

        IVector nEmX = nFinal.getRowInVectorForm(0);
        IVector deslocU = dis2.getRowInVectorForm(0);
        double nXdU = nEmX.dot(deslocU);

        IVector nEmY = nFinal.getRowInVectorForm(1);
        IVector deslocV = dis2.getRowInVectorForm(1);
        double nYdV = nEmY.dot(deslocV);

        // IVector nEmZ = nFinal.getRowInVectorForm(2);
        // IVector deslocW = dis2.getRowInVectorForm(2);
        // double nZdW = nEmZ.dot(deslocW);

        IVector result = new IVector(2);

        result.setElement(0, nXdU);
        result.setElement(1, nYdV);
        // result.setElement(2, nZdW);

        System.out.println((i + 1) + ": " + result);
      } else if (assembler instanceof GFemAssembler) {
        if (i == 0) {
          b[0] = 10;
          b[1] = 10.001;
          b[2] = 0;
        } else {
          b[0] = 10;
          b[1] = 9.999;
          b[2] = 0;
        }
        GFemElement aux;
        if (i == 0) {
          aux = (GFemElement) assembler.getModel().getElementsList().get(35);
        } else {
          aux = (GFemElement) assembler.getModel().getElementsList().get(35);

        }
        IMatrix nFinal = new IMatrix(3, aux.getNumberOfDegreesOfFreedom() / 3);

        double[] natCoordInGlobalElement = aux.getNaturalCoords(new IPoint3d(b[0], b[1], b[2])).getCoords();

        nFinal = ((EnrichedShape) aux.getShape()).getShapeFunction(natCoordInGlobalElement, aux);

        IVector dis = new IVector(aux.getStateVariables());

        int tamanho = dis.getSize() / 2;

        IMatrix dis2 = new IMatrix(2, tamanho);
        for (int k = 0; k < tamanho; k++) {

          dis2.setElement(0, k, dis.getElement(2 * k));
          dis2.setElement(1, k, dis.getElement(2 * k + 1));
          // dis2.setElement(2, k, dis.getElement(3*k+2));

        }

        IVector nEmX = nFinal.getRowInVectorForm(0);
        IVector deslocU = dis2.getRowInVectorForm(0);
        double nXdU = nEmX.dot(deslocU);

        IVector nEmY = nFinal.getRowInVectorForm(1);
        IVector deslocV = dis2.getRowInVectorForm(1);
        double nYdV = nEmY.dot(deslocV);

        // IVector nEmZ = nFinal.getRowInVectorForm(2);
        // IVector deslocW = dis2.getRowInVectorForm(2);
        // double nZdW = nEmZ.dot(deslocW);

        IVector result = new IVector(2);

        result.setElement(0, nXdU);
        result.setElement(1, nYdV);
        // result.setElement(2, nZdW);

        System.out.println((i + 1) + ": " + result);
      }

    }
  }
  
  public void calculateDisplacementGL() {
    System.out.println("Deslocamentos");

    for (int i = 0; i < 2; i++) {
      double[] b = { 0, 0, 0 };

      if (i == 0) {
        b[0] = 10;
        b[1] = 10.001;
        b[2] = 0;
      } else {
        b[0] = 10;
        b[1] = 9.999;
        b[2] = 0;
      }

      if (assembler instanceof XigaAssembler) {

        XigaElement aux = new XigaElement();
        XigaElement father = new XigaElement();
        if (i == 0) {
          father = (XigaElement) assembler.getModel().getElementsList().get(35);
          ListIterator<Element> novoLe = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();

          while (novoLe.hasNext()) {

            Element aux3 = novoLe.next();

            if (aux3.getLabel().equals("E45")) {
              aux = (XigaElement) aux3;
            }
          }
        } else {
          father = (XigaElement) assembler.getModel().getElementsList().get(35);
          ListIterator<Element> novoLe = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
          while (novoLe.hasNext()) {
            Element aux3 = novoLe.next();

            if (aux3.getLabel().equals("E45")) {

              aux = (XigaElement) aux3;

            }
          }
        }
        IMatrix nFinal = new IMatrix(3, father.getNumberOfDegreesOfFreedom() / 3);

        double[] natCoordInGlobalElement = aux.getNaturalCoords(new IPoint3d(b[0], b[1], b[2])).getCoords();

        nFinal = ((EnrichedShapeXiga) father.getShape()).getShapeFunction(natCoordInGlobalElement, aux);

        IVector dis = new IVector(father.getStateVariables());

        int tamanho = dis.getSize() / 2;

        IMatrix dis2 = new IMatrix(2, tamanho);
        for (int k = 0; k < tamanho; k++) {

          dis2.setElement(0, k, dis.getElement(2 * k));
          dis2.setElement(1, k, dis.getElement(2 * k + 1));
          // dis2.setElement(2, k, dis.getElement(3*k+2));

        }

        IVector nEmX = nFinal.getRowInVectorForm(0);
        IVector deslocU = dis2.getRowInVectorForm(0);
        double nXdU = nEmX.dot(deslocU);

        IVector nEmY = nFinal.getRowInVectorForm(1);
        IVector deslocV = dis2.getRowInVectorForm(1);
        double nYdV = nEmY.dot(deslocV);

        // IVector nEmZ = nFinal.getRowInVectorForm(2);
        // IVector deslocW = dis2.getRowInVectorForm(2);
        // double nZdW = nEmZ.dot(deslocW);

        IVector result = new IVector(2);

        result.setElement(0, nXdU);
        result.setElement(1, nYdV);
        // result.setElement(2, nZdW);

        System.out.println((i + 1) + ": " + result);
      } else if (assembler instanceof GFemAssembler) {

        GFemElement aux = new GFemElement();
        GFemElement father = new GFemElement();
        if (i == 0) {
          father = (GFemElement) assembler.getModel().getElementsList().get(35);
          ListIterator<Element> novoLe = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();

          while (novoLe.hasNext()) {

            Element aux3 = novoLe.next();

            if (aux3.getLabel().equals("47")) {
              aux = (GFemElement) aux3;
            }
          }
        } else {
          father = (GFemElement) assembler.getModel().getElementsList().get(35);
          ListIterator<Element> novoLe = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
          while (novoLe.hasNext()) {
            Element aux3 = novoLe.next();

            if (aux3.getLabel().equals("47")) {

              aux = (GFemElement) aux3;

            }
          }
        }
        IMatrix nFinal = new IMatrix(3, father.getNumberOfDegreesOfFreedom() / 3);

        double[] natCoordInGlobalElement = aux.getNaturalCoords(new IPoint3d(b[0], b[1], b[2])).getCoords();

        nFinal = ((EnrichedShape) father.getShape()).getShapeFunction(natCoordInGlobalElement, aux);

        IVector dis = new IVector(father.getStateVariables());

        int tamanho = dis.getSize() / 2;

        IMatrix dis2 = new IMatrix(2, tamanho);
        for (int k = 0; k < tamanho; k++) {

          dis2.setElement(0, k, dis.getElement(2 * k));
          dis2.setElement(1, k, dis.getElement(2 * k + 1));
          // dis2.setElement(2, k, dis.getElement(3*k+2));

        }

        IVector nEmX = nFinal.getRowInVectorForm(0);
        IVector deslocU = dis2.getRowInVectorForm(0);
        double nXdU = nEmX.dot(deslocU);

        IVector nEmY = nFinal.getRowInVectorForm(1);
        IVector deslocV = dis2.getRowInVectorForm(1);
        double nYdV = nEmY.dot(deslocV);

        // IVector nEmZ = nFinal.getRowInVectorForm(2);
        // IVector deslocW = dis2.getRowInVectorForm(2);
        // double nZdW = nEmZ.dot(deslocW);

        IVector result = new IVector(2);

        result.setElement(0, nXdU);
        result.setElement(1, nYdV);
        // result.setElement(2, nZdW);

        System.out.println((i + 1) + ": " + result);
      }

    }

  }

  public void calculateSIF() {
    System.out.println("KI");

    // SIF by JIntegral
    IPoint3d crackTipPoint = new IPoint3d();
    crackTipPoint.setX(8.0);
    crackTipPoint.setY(10.0);
    crackTipPoint.setZ(0);
     double integRadius = 1.1489;
    //double integRadius = 1.3;
    NewLefmCrackGrowthByGfem sif = new NewLefmCrackGrowthByGfem();
    sif.setFractureMode(4);
    sif.setIntegralRadiusMultiplier(integRadius);
    sif.setModel(this.assembler.getModel());
    sif.getCrackPropagationStatus(crackTipPoint, 3.141592, 2);
    // endTime = System.currentTimeMillis();
    // System.out.println("Computation of SIFs took " + (endTime - startTime) +
    // "ms");
  }

  public void calculateStressGL() throws Exception {
    System.out.println("Tensao:");

    if (this.getAssembler() instanceof XigaAssembler) {

      ArrayList<double[]> a = new ArrayList<double[]>();

      double[] a1 = { 7.99944, 10 };
      //double[] a2 = { 7.999, 10 };
      //double[] a3 = { 7.995, 10 };
      //double[] a4 = { 7.99, 10 };
      //double[] a5 = { 7.95, 10 };

      a.add(a1);
      //a.add(a2);
      //a.add(a3);
      //a.add(a4);
      //a.add(a5);

      XigaElement father = new XigaElement();
      XigaElement aux1 = new XigaElement();

      father = (XigaElement) this.getAssembler().getModel().getElementsList().get(34);
      ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {
        Element aux = le.next();

        if (aux.getLabel().equals("E42")) {

          aux1 = (XigaElement) aux;

        }
      }

      for (int i = 0; i < a.size(); i++) {

        double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(i)[0], a.get(i)[1])).getCoords();

        IMatrix matrixFinalB = new IMatrix(3, father.getNumberOfDegreesOfFreedom());
        IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
        t.setIdentity();
        IMatrix c = father.getCartesianNodalCoordsMatrix();
        IVector displ = new IVector(father.getStateVariables());

        IMatrix matrixB;
        IMatrix dG = ((EnrichedShapeXiga) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
        IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
        IMatrix n2 = ((EnrichedShapeXiga) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
        matrixB = ((XigaAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
        matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

        matrixFinalB.add(matrixB);

        IMatrix matrixC = father.getDegenerations().get(0).mountC();

        matrixFinalB = matrixC.mul2(matrixFinalB);

        IVector strain = matrixFinalB.mul(t.mul(displ));

        System.out.println((i + 1) + ": " + strain);

      }

    } else {

      ArrayList<double[]> a = new ArrayList<double[]>();

      double[] a1 = { 7.99944, 10 };
      //double[] a2 = { 7.999, 10 };
      //double[] a3 = { 7.995, 10 };
      //double[] a4 = { 7.99, 10 };
      //double[] a5 = { 7.95, 10 };

      a.add(a1);
      //a.add(a2);
      //a.add(a3);
      //a.add(a4);
      //a.add(a5);

      GFemElement father = new GFemElement();
      GFemElement aux1 = new GFemElement();

      father = (GFemElement) this.getAssembler().getModel().getElementsList().get(34);
      ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {
        Element aux = le.next();

        if (aux.getLabel().equals("29")) {

          aux1 = (GFemElement) aux;

        }
      }

      for (int i = 0; i < a.size(); i++) {

        double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(i)[0], a.get(i)[1])).getCoords();

        IMatrix matrixFinalB = new IMatrix(3, father.getNumberOfDegreesOfFreedom());
        IMatrix t = new IMatrix(father.getNumberOfDegreesOfFreedom(), father.getNumberOfDegreesOfFreedom());
        t.setIdentity();
        IMatrix c = father.getCartesianNodalCoordsMatrix();
        IVector displ = new IVector(father.getStateVariables());

        IMatrix matrixB;
        IMatrix dG = ((EnrichedShape) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
        IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
        IMatrix n2 = ((EnrichedShape) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
        matrixB = ((GFemAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
        matrixB = father.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

        matrixFinalB.add(matrixB);

        IMatrix matrixC = father.getDegenerations().get(0).mountC();

        matrixFinalB = matrixC.mul2(matrixFinalB);

        IVector strain = matrixFinalB.mul(t.mul(displ));

        System.out.println((i + 1) + ": " + strain);

      }

    }
  }

  public void calculateStress() throws Exception {
    System.out.println("Tensao:");

    ArrayList<double[]> a = new ArrayList<double[]>();

    double[] a1 = { 7.99944, 10, 0 };
    // double[] a2 = {3.999,0,0};
    // double[] a3 = {3.995,0,0};
    // double[] a4 = {3.99,0,0};
    // double[] a5 = {3.95,0,0};

    a.add(a1);
    // a.add(a2);
    // a.add(a3);
    // a.add(a4);
    // a.add(a5);

    if (assembler instanceof XigaAssembler) {
      for (int iteracao = 0; iteracao < 2; iteracao++) {

        XigaElement aux1 = new XigaElement();

        if (iteracao == 0) {
          aux1 = (XigaElement) assembler.getModel().getElementsList().get(34);
        } else {
          aux1 = (XigaElement) assembler.getModel().getElementsList().get(34);
        }

        for (int i = 0; i < a.size(); i++) {

          double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(i)[0], a.get(i)[1], a.get(i)[2])).getCoords();

          IMatrix matrixFinalB = new IMatrix(3, aux1.getNumberOfDegreesOfFreedom());
          IMatrix t = new IMatrix(aux1.getNumberOfDegreesOfFreedom(), aux1.getNumberOfDegreesOfFreedom());
          t.setIdentity();
          IMatrix c = aux1.getCartesianNodalCoordsMatrix();
          IVector displ = new IVector(aux1.getStateVariables());

          IMatrix matrixB;
          IMatrix dG = ((EnrichedShapeXiga) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
          IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
          IMatrix n2 = ((EnrichedShapeXiga) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
          matrixB = ((XigaAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
          matrixB = aux1.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

          matrixFinalB.add(matrixB);

          IMatrix matrixC = aux1.getDegenerations().get(0).mountC();

          matrixFinalB = matrixC.mul2(matrixFinalB);

          IVector strain = matrixFinalB.mul(t.mul(displ));

          System.out.println((i + 1) + ": " + strain);
        }
      }
    } else if (assembler instanceof GFemAssembler) {
      
      a.clear();

      double[] a11 = { 7.99944, 10, 0 };
      // double[] a2 = {3.999,0,0};
      // double[] a3 = {3.995,0,0};
      // double[] a4 = {3.99,0,0};
      // double[] a5 = {3.95,0,0};

      a.add(a11);
      for (int iteracao = 0; iteracao < 2; iteracao++) {

        GFemElement aux1 = new GFemElement();

        if (iteracao == 0) {
          aux1 = (GFemElement) assembler.getModel().getElementsList().get(34);
        } else {
          aux1 = (GFemElement) assembler.getModel().getElementsList().get(34);
        }

        for (int i = 0; i < a.size(); i++) {

          double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(i)[0], a.get(i)[1], a.get(i)[2])).getCoords();

          IMatrix matrixFinalB = new IMatrix(3, aux1.getNumberOfDegreesOfFreedom());
          IMatrix t = new IMatrix(aux1.getNumberOfDegreesOfFreedom(), aux1.getNumberOfDegreesOfFreedom());
          t.setIdentity();
          IMatrix c = aux1.getCartesianNodalCoordsMatrix();
          IVector displ = new IVector(aux1.getStateVariables());

          IMatrix matrixB;
          IMatrix dG = ((EnrichedShape) aux1.getShape()).getDerivedShapeFunction(natCoordInGlobalElement1, aux1);
          IMatrix d2 = aux1.getShape().getSecondDerivedShapeFunction(natCoordInGlobalElement1, c);
          IMatrix n2 = ((EnrichedShape) aux1.getShape()).getShapeFunction(natCoordInGlobalElement1, aux1);
          matrixB = ((GFemAnalysisModel) aux1.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n2, c);
          matrixB = aux1.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

          matrixFinalB.add(matrixB);

          IMatrix matrixC = aux1.getDegenerations().get(0).mountC();

          matrixFinalB = matrixC.mul2(matrixFinalB);

          IVector strain = matrixFinalB.mul(t.mul(displ));

          System.out.println((i + 1) + ": " + strain);
        }
      }
    }
  }
  //Karla doutorado
}