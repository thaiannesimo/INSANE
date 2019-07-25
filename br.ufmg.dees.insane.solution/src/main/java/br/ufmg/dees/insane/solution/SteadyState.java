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
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.computeInteractionIntegral;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.stressMethod;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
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

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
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
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = "Not Supported";
    return keys;
  }

  @Override

  public void update(Observable o, Object arg) {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(this);
  }

  @Override
  public void execute() throws Exception {
    if (assembler.getSizeOfXu() != 0) {
      sel.setBVector(new IVector(assembler.getSizeOfXu()));
      assembler.addLoading(loadCombination);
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

      long startTime = System.currentTimeMillis();
      IMatrix cuu = assembler.getCuu();
      
    /*  PrintWriter out = new PrintWriter(new FileWriter("C:\\Users\\karli\\saida.txt"));
      for(int r=0;r<cuu.getNumRow();r++)
      {
        for (int c=0; c<cuu.getNumCol(); c++)
        {
          out.printf("%10.1f", cuu.getElement(r, c));
        }
        out.println();
      }
      out.close();*/
   
      long endTime = System.currentTimeMillis();
      System.out.printf("\nAssembling CUU(%6d x %6d) took %d ms\n", cuu.getNumRow(), cuu.getNumRow(),
          (endTime - startTime));
      sel.setAMatrix(cuu);

      // Choice of the solver:
      startTime = System.currentTimeMillis();
      String solverName = new String();
      if (this.getSolverType() == 1) { // Babuska Method with Pre-Conditioned
                                       // Conjugate Gradients
        sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());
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
        sel.babuskaSolverWithPCCGCholInc(cuu, sel.getBVector());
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

      endTime = System.currentTimeMillis();
      System.out.println("\nSolver type: " + solverName + " took " + (endTime - startTime) + "ms");
     
  //  System.out.println(((SparseMatrix) cuu).getConditionNumber());
      
      IVector xuEn = sel.getXVector();
      assembler.setXu(sel.getXVector());

      // TEMPORARY. It will be discarded after October 2016. // rps
      if (assembler instanceof MfreeAssembler) {
        ((MfreeAssembler) assembler).setXuMd();
        ((MfreeAssembler) assembler).setXuMb();
        // ((MfreeAssembler) assembler).setXu1(sel.getXVector()); // put into
        // the velocity field the mls parameters
      }
      // TEMPORARY. It will be discarded after October 2016. // rps

      // System.out.println("Displacement is:\n" + sel.getXVector());

      //sel.setAMatrix(assembler.getCpu());
      sel.setXVector(assembler.getXu());
      //sel.solverB();
      //sel.subFromBVector(assembler.getEu());
      //sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      //sel.subFromBVector(assembler.getNu());

      //assembler.setNu(sel.getBVector());
      //assembler.setXp();
      //assembler.update();

      // IVector desl = assembler.getX();
      // IVector forc = assembler.getE();
      // double strainEnergy = (desl.dot(forc)) / 2;
      // System.out.println("Strain Energy = " + strainEnergy);

      if (this.assembler.getModel() instanceof GFemModel || this.assembler.getModel() instanceof MfreeModel) {
        IVector desl = null;
        IVector desl1 = null;
        if (this.assembler.getModel() instanceof HpCloudModel) {
          desl = xuEn;
          IConsole.println("Displacement parameter = [" + xuEn + "]");
          // System.out.println("Displacement parameter = [" + xuEn + "]");
          desl1 = assembler.getX();
          IConsole.println("Displacement = [" + desl1 + "]");
          // System.out.println("Displacement = [" + desl1 + "]");
        } else {
          desl = assembler.getX();
          // IConsole.println("Displacement = [" + desl + "]");
          // System.out.println("Displacement = [" + desl + "]");
        }
        IVector forc = assembler.getE();
        IConsole.println("Force = [" + forc + "]");
        // System.out.println("Force = [" + forc + "]");

        forc.add(assembler.getN());
        double strainEnergy = (desl.dot(forc)) / 2;
        int nGL = forc.getSize();
        System.out.println("Strain Energy = " + strainEnergy);
        System.out.println("Degrees of freedom = " + nGL);
        // System.out.println(" Strain Energy = " + strainEnergy);
        // System.out.println("Degrees of freedom = " + nGL);
       
/*        System.out.println("Deslocamentos:");
        for (int i=0;i<desl.getSize();i++)
        {
          System.out.println("Grau de liberdade " + (i+1) +": "+desl.getElement(i));
        }*/
        
      }
      IVector desl = assembler.getX();
      
     
     /* for (int k=0; k<desl.getSize();k++) {
      System.out.println((k+1) + ":  " +desl.getElement(k));
      }*/
      
      IVector forc = assembler.getE();
      double strainEnergy = (desl.dot(forc)) / 2;
      System.out.println("Strain Energy = " + strainEnergy);
      
      //Calculo Tensao e deslocamento:
      
/*      System.out.println("Tens�o:");
      
      ArrayList <double[]> a = new ArrayList <double[]>();
      
      double[] a1 = {3.9995,0,0};
      double[] a2 = {3.999,0,0};
      double[] a3 = {3.995,0,0};
      double[] a4 = {3.99,0,0};
      double[] a5 = {3.95,0,0};
      
      a.add(a1);
      a.add(a2);
      a.add(a3);
      a.add(a4);
      a.add(a5);
      
      for(int iteracao = 0; iteracao < 2; iteracao++)
      {
//      	GFemElement father = new GFemElement();
      	GFemElement aux1 = new GFemElement();
      	
      	if(iteracao == 0)
      	{
      		aux1 = (GFemElement) assembler.getModel().getElementsList().get(21);
      		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
          	while (le.hasNext()) {
      			Element aux = le.next();
      			
      			if (aux.getIncidence().get(0).getX() >= 3 && aux.getIncidence().get(1).getX() <= 4)
      			{
      				if(aux.getIncidence().get(0).getY() >= -1 && aux.getIncidence().get(3).getY() <= 0)
      				{
      					if(aux.getIncidence().get(0).getZ() >= 0 && aux.getIncidence().get(4).getZ() <= 1)
      					{
      						aux1 = (GFemElement) aux;
      					}
      				}
      			}
          	}
      	}
      	else 
      	{
      		aux1 = (GFemElement) assembler.getModel().getElementsList().get(26);
      		ListIterator<Element> le = ((ArrayList<Element>) father.getElementValues("LOCAL_ELEMENTS")).listIterator();
          	while (le.hasNext()) {
      			Element aux = le.next();
      			
      			if (aux.getIncidence().get(0).getX() >= 3 && aux.getIncidence().get(1).getX() <= 4)
      			{
      				if(aux.getIncidence().get(0).getY() >= 0 && aux.getIncidence().get(3).getY() <= 1)
      				{
      					if(aux.getIncidence().get(0).getZ() >= 0 && aux.getIncidence().get(4).getZ() <= 1)
      					{
      						aux1 = (GFemElement) aux;
      					}
      				}
      			}
          	}
      	}
      	
      	for(int i = 0; i < a.size(); i++)
          {

          	double[] natCoordInGlobalElement1 = aux1.getNaturalCoords(new IPoint3d(a.get(i)[0], a.get(i)[1], a.get(i)[2])).getCoords();
          	
          	IMatrix matrixFinalB = new IMatrix(6, aux1.getNumberOfDegreesOfFreedom());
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
              
              System.out.println((i +1) +": "+strain);
          }
      }      
	    
	    System.out.println("Deslocamentos");
	    
	    for(int i = 0; i < 2; i++)
	    {
	    	double[] b = {0,0,0};
	    	
	    	if(i == 0)
	    	{
	    		b[0] = 5;
	    		b[1] = 0.001;
	    		b[2] = 0;
	    	}
	    	else
	    	{
	    		b[0] = 5;
	    		b[1] = -0.001;
	    		b[2] = 0;
	    	}
		    
		   // GFemElement father2 = new GFemElement(); 
		    GFemElement aux = new GFemElement();
		    
		    if(i == 0)
		    {
		    	aux = (GFemElement) assembler.getModel().getElementsList().get(25); 
		    	
			    ListIterator<Element> novoLe = ((ArrayList<Element>) father2.getElementValues("LOCAL_ELEMENTS")).listIterator();
		    	while (novoLe.hasNext()) {
					Element aux3 = novoLe.next();
					
					if (aux3.getIncidence().get(0).getX() >= 4 && aux3.getIncidence().get(1).getX() <= 5)
					{
						if(aux3.getIncidence().get(0).getY() >= -1 && aux3.getIncidence().get(3).getY() <= 0)
						{
							if(aux3.getIncidence().get(0).getZ() >= 0 && aux3.getIncidence().get(4).getZ() <= 1)
							{
								aux = (GFemElement) aux3;
							}
						}
					}
		    	}
		    }
		    else
		    {
		    	aux = (GFemElement) assembler.getModel().getElementsList().get(20); 
		    	
		        ListIterator<Element> novoLe = ((ArrayList<Element>) father2.getElementValues("LOCAL_ELEMENTS")).listIterator();
		    	while (novoLe.hasNext()) {
					Element aux3 = novoLe.next();
					
					if (aux3.getIncidence().get(0).getX() >= 4 && aux3.getIncidence().get(1).getX() <= 5)
					{
						if(aux3.getIncidence().get(0).getY() >= 0 && aux3.getIncidence().get(3).getY() <= 1)
						{
							if(aux3.getIncidence().get(0).getZ() >= 0 && aux3.getIncidence().get(4).getZ() <= 1)
							{
								aux = (GFemElement) aux3;
							}
						}
					}
		    	}
		    }
		    	    
		    IMatrix nFinal = new IMatrix(3,aux.getNumberOfDegreesOfFreedom()/3);

		    double[] natCoordInGlobalElement = aux.getNaturalCoords(new IPoint3d(b[0], b[1], b[2])).getCoords();
		    
		    nFinal = ((EnrichedShape) aux.getShape()).getShapeFunction(natCoordInGlobalElement, aux);
		    
		    IVector dis = new IVector(aux.getStateVariables());
		    
		    int tamanho = dis.getSize()/3;
		    
		    IMatrix dis2 = new IMatrix(3,tamanho);
		    for(int k =0; k< tamanho; k++)
		    {

		    			dis2.setElement(0, k, dis.getElement(3*k));
		    			dis2.setElement(1, k, dis.getElement(3*k+1));
		    			dis2.setElement(2, k, dis.getElement(3*k+2));

		    }
		    
		    IVector nEmX = nFinal.getRowInVectorForm(0);
		    IVector deslocU = dis2.getRowInVectorForm(0);
		    double nXdU = nEmX.dot(deslocU);
		    
		    IVector nEmY = nFinal.getRowInVectorForm(1);
		    IVector deslocV = dis2.getRowInVectorForm(1);
		    double nYdV = nEmY.dot(deslocV);
		    
		    IVector nEmZ = nFinal.getRowInVectorForm(2);
		    IVector deslocW = dis2.getRowInVectorForm(2);
		    double nZdW = nEmZ.dot(deslocW);

		    IVector result = new IVector(3);
		    
		    result.setElement(0, nXdU);
		    result.setElement(1, nYdV);
		    result.setElement(2, nZdW);
		    
		    System.out.println((i +1) +": "+result);
	    }
      */
	    
       
//      computeInteractionIntegral interacIntegral;
//      double thetaCrack = 3.14159265359;
//      IPoint3d crackTipPoint = new IPoint3d(8.5, 0.5, 0.0);
//      double integRadius = 2.0;
//      int[] fractureModes = {1, 2};
//      interacIntegral = new computeInteractionIntegral(crackTipPoint, thetaCrack, integRadius, fractureModes, this.assembler.getModel());
//      System.out.println("mode I SIF = " + interacIntegral.getInteractionIntegral().get(0));
//      System.out.println("mode II SIF = " + interacIntegral.getInteractionIntegral().get(1));
////      System.out.println("mode III SIF = " + interacIntegral.getInteractionIntegralPlate().get(2));
//      
//      stressMethod stressMeth;
//      ArrayList<Element> listOfCrackTipElements = new ArrayList<Element>();
//      listOfCrackTipElements.add(assembler.getModel().getElement("E92"));
//      stressMeth = new stressMethod(crackTipPoint, thetaCrack, listOfCrackTipElements, this.assembler.getModel(), 0, 0.5);
//      System.out.println("\nmodeI SIF is, stress method " + stressMeth.getKI());
//      System.out.println("modeII SIF is, stress method " + stressMeth.getKII());
//      System.out.println("modeIII SIF is, stress method " + stressMeth.getKiiiPlate());
      
//        System.out.println("\n\nGlobal stresses\n================");
//		GFemElement eGlobal = ((GFemElement) assembler.getModel().getElement("E1431"));
//		
//		double[] b = {5.2, 20, 0};
//		double[] a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//		IVector abc = eGlobal.getPointDualInternalVariables(a);
//		System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//		b[0] = 5.15;
//		a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//		abc = eGlobal.getPointDualInternalVariables(a);
//		System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//		b[0] = 5.05;
//		eGlobal = ((GFemElement) assembler.getModel().getElement("E1438"));
//		a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//		abc = eGlobal.getPointDualInternalVariables(a);
//		System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//		b[0] = 5.02;
//		a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//		abc = eGlobal.getPointDualInternalVariables(a);
//		System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//		b[0] = 5.01;
//		a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//		abc = eGlobal.getPointDualInternalVariables(a);
//		System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//		b[0] = 5.005;
//		a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//		abc = eGlobal.getPointDualInternalVariables(a);
//		System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//		b[0] = 5.001;
//		a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//		abc = eGlobal.getPointDualInternalVariables(a);
//		System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//		b[0] = 5.0005;
//		a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//		abc = eGlobal.getPointDualInternalVariables(a);
//		System.out.println("Stress, x = " + b[0] + " is:---> " + abc);
//		b[0] = 5.0001;
//		a = eGlobal.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
//		abc = eGlobal.getPointDualInternalVariables(a);
//		System.out.println("Stress, x = " + b[0] + " is:---> " + abc);

    } else {

      assembler.addLoading(loadCombination);

      sel.setBVector(new IVector(assembler.getSizeOfXp()));

      // sel.setAMatrix(assembler.getCpu());
      // sel.setXVector(assembler.getXu());
      // sel.solverB();
      sel.subFromBVector(assembler.getEu());
      sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      sel.subFromBVector(assembler.getNu());

      assembler.setNu(sel.getBVector());
      assembler.setXp();
      assembler.update();
      // }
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
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate
        || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
        || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D
        || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
        || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss
        || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss
        || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
  }

  /**
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }

  // b is global coordinate and e1 is the element that b lies on it.
  /**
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

}