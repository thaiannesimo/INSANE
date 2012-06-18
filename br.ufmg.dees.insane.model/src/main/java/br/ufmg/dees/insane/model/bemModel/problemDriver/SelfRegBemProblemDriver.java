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

package br.ufmg.dees.insane.model.bemModel.problemDriver;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
import br.ufmg.dees.insane.model.bemModel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.BemStronglySingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.BemWeaklySingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**  A class defining a BEM problem driver for the Self Regular formulation.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */

public class SelfRegBemProblemDriver extends BemProblemDriver {

	/** */
	private static final long serialVersionUID = 1L;

	@Override
	public String getLabel() {
		return "SelfRegBemProblemDriver";
	}

	@Override
	public HashMap<String, IMatrix> getC(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		int d = be.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = be.containNode(cp);
		
		int io0 = 10;
//		if (singular){ io0 = 10;
//		} else { io0 = getIntegrationCriteria().getNumberOfGaussPoints(be, cp, 0); }

		if (d == 2) {
			coefficients.put(BemBoundaryElement.T, BemRegularIntegrator.integrate1D(FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL, be, cp, io0, fs));
			coefficients.put(BemBoundaryElement.SR_T, BemRegularIntegrator.integrate1D(FundamentalSolution.T, BemRegularIntegrator.KERNEL, be, cp, io0, fs));
			if (singular) {
				coefficients.put(BemBoundaryElement.U, BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U , be, cp, fs));
			} else {
				coefficients.put(BemBoundaryElement.U, BemRegularIntegrator.integrate1D(FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL, be, cp, io0, fs));
			}
		}
		if (d == 3) {
			coefficients.put(BemBoundaryElement.T, BemRegularIntegrator.integrate2D(FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL, be, cp, io0, fs));
			coefficients.put(BemBoundaryElement.SR_T, BemRegularIntegrator.integrate2D(FundamentalSolution.T, BemRegularIntegrator.KERNEL, be, cp, io0, fs));
			if (singular) {
				coefficients.put(BemBoundaryElement.U, BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U , be, cp, fs));
			} else {
				coefficients.put(BemBoundaryElement.U, BemRegularIntegrator.integrate2D(FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL, be, cp, io0, fs));
			}
		}
		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getImplicitC(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		int d = be.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = be.containNode(cp);

		if (d == 2) {
			coefficients.put(BemBoundaryElement.T, BemRegularIntegrator.integrate1D(FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.S, BemRegularIntegrator.integrate1D(FundamentalSolution.S, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.D, BemRegularIntegrator.integrate1D(FundamentalSolution.D, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.SR_T, BemRegularIntegrator.integrate1D(FundamentalSolution.T, BemRegularIntegrator.KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.SR_S, BemRegularIntegrator.integrate1D(FundamentalSolution.S, BemRegularIntegrator.KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.SR_COORDINATE_S, BemRegularIntegrator.integrate1D(FundamentalSolution.S, BemRegularIntegrator.COORDINATE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_NORMAL_D, BemRegularIntegrator.integrate1D(FundamentalSolution.D, BemRegularIntegrator.NORMAL_KERNEL, be, cp, 10, fs));
			if (singular) {
				coefficients.put(BemBoundaryElement.U, BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U , be, cp, fs));
			} else {
				coefficients.put(BemBoundaryElement.U, BemRegularIntegrator.integrate1D(FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			}
		}
		if (d == 3) {
			coefficients.put(BemBoundaryElement.T, BemRegularIntegrator.integrate2D(FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.S, BemRegularIntegrator.integrate2D(FundamentalSolution.S, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.D, BemRegularIntegrator.integrate2D(FundamentalSolution.D, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.SR_T, BemRegularIntegrator.integrate2D(FundamentalSolution.T, BemRegularIntegrator.KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.SR_S, BemRegularIntegrator.integrate2D(FundamentalSolution.S, BemRegularIntegrator.KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.SR_COORDINATE_S, BemRegularIntegrator.integrate2D(FundamentalSolution.S, BemRegularIntegrator.COORDINATE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_NORMAL_D, BemRegularIntegrator.integrate2D(FundamentalSolution.D, BemRegularIntegrator.NORMAL_KERNEL, be, cp, 10, fs));
			if (singular) {
				coefficients.put(BemBoundaryElement.U, BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U , be, cp, fs));
			} else {
				coefficients.put(BemBoundaryElement.U, BemRegularIntegrator.integrate2D(FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			}
		}
		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		int d = be.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			coefficients.put(BemBoundaryElement.SE, BemRegularIntegrator.integrate1D(FundamentalSolution.SE, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.DE, BemRegularIntegrator.integrate1D(FundamentalSolution.DE, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_SE, BemRegularIntegrator.integrate1D(FundamentalSolution.SE, BemRegularIntegrator.KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_COORDINATE_SE, BemRegularIntegrator.integrate1D(FundamentalSolution.SE, BemRegularIntegrator.COORDINATE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_NORMAL_DE, BemRegularIntegrator.integrate1D(FundamentalSolution.DE, BemRegularIntegrator.NORMAL_KERNEL, be, cp, 10, fs));
		}
		if (d == 3) {
			coefficients.put(BemBoundaryElement.SE, BemRegularIntegrator.integrate2D(FundamentalSolution.SE, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.DE, BemRegularIntegrator.integrate2D(FundamentalSolution.DE, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_SE, BemRegularIntegrator.integrate2D(FundamentalSolution.SE, BemRegularIntegrator.KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_COORDINATE_SE, BemRegularIntegrator.integrate2D(FundamentalSolution.SE, BemRegularIntegrator.COORDINATE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_NORMAL_DE, BemRegularIntegrator.integrate2D(FundamentalSolution.DE, BemRegularIntegrator.NORMAL_KERNEL, be, cp, 10, fs));
		}	

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		int d = be.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			coefficients.put(BemBoundaryElement.S, BemRegularIntegrator.integrate1D(FundamentalSolution.S, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.D, BemRegularIntegrator.integrate1D(FundamentalSolution.D, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_S, BemRegularIntegrator.integrate1D(FundamentalSolution.S, BemRegularIntegrator.KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_COORDINATE_S, BemRegularIntegrator.integrate1D(FundamentalSolution.S, BemRegularIntegrator.COORDINATE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_NORMAL_D, BemRegularIntegrator.integrate1D(FundamentalSolution.D, BemRegularIntegrator.NORMAL_KERNEL, be, cp, 10, fs));
		}
		if (d == 3) {
			coefficients.put(BemBoundaryElement.S, BemRegularIntegrator.integrate2D(FundamentalSolution.S, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.D, BemRegularIntegrator.integrate2D(FundamentalSolution.D, BemRegularIntegrator.SHAPE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_S, BemRegularIntegrator.integrate2D(FundamentalSolution.S, BemRegularIntegrator.KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_COORDINATE_S, BemRegularIntegrator.integrate2D(FundamentalSolution.S, BemRegularIntegrator.COORDINATE_KERNEL, be, cp, 10, fs));			
			coefficients.put(BemBoundaryElement.SR_NORMAL_D, BemRegularIntegrator.integrate2D(FundamentalSolution.D, BemRegularIntegrator.NORMAL_KERNEL, be, cp, 10, fs));
		}

		return coefficients;
	}

	@Override
	public HashMap<String, IMatrix> getC(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		int d = dc.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		if (d == 2) {
			if (singular) { coefficients.put(BemDomainCell.E, BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E , dc, cp, fs));
			} else { coefficients.put(BemDomainCell.E, BemRegularIntegrator.integrate2D(FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs));	}			
		}
		if (d == 3) {
			if (singular) { coefficients.put(BemDomainCell.E, BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E , dc, cp, fs));
			} else { coefficients.put(BemDomainCell.E, BemRegularIntegrator.integrate3D(FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs)); }			
		}

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getImplicitC(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		int d = dc.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		if (d == 2) {
			if (singular) {
				coefficients.put(BemDomainCell.E, BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E , dc, cp, fs));
				coefficients.put(BemDomainCell.W, BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, dc, cp, fs));
			} else {
				coefficients.put(BemDomainCell.E, BemRegularIntegrator.integrate2D(FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs));
				coefficients.put(BemDomainCell.W, BemRegularIntegrator.integrate2D(FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs));
			}			
		}
		if (d == 3) {
			if (singular) {
				coefficients.put(BemDomainCell.E, BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E , dc, cp, fs));
				coefficients.put(BemDomainCell.W, BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, dc, cp, fs));
			} else {
				coefficients.put(BemDomainCell.E, BemRegularIntegrator.integrate3D(FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs));
				coefficients.put(BemDomainCell.W, BemRegularIntegrator.integrate3D(FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs));
			}
		}

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		int d = dc.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		if (d == 2) {
			if (singular) { coefficients.put(BemDomainCell.WE, BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.WE , dc, cp, fs));
			} else { coefficients.put(BemDomainCell.WE, BemRegularIntegrator.integrate2D(FundamentalSolution.WE, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs));	}			
		}
		if (d == 3) {
			if (singular) { coefficients.put(BemDomainCell.WE, BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.WE , dc, cp, fs));
			} else { coefficients.put(BemDomainCell.WE, BemRegularIntegrator.integrate3D(FundamentalSolution.WE, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs));	}
		}

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		int d = dc.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();
		boolean singular = dc.containNode(cp);

		if (d == 2) {
			if (singular) { coefficients.put(BemDomainCell.W, BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, dc, cp, fs));
			} else { coefficients.put(BemDomainCell.W, BemRegularIntegrator.integrate2D(FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs)); }			
		}		
		if (d == 3) {
			if (singular) {	coefficients.put(BemDomainCell.W, BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, dc, cp, fs));
			} else { coefficients.put(BemDomainCell.W, BemRegularIntegrator.integrate3D(FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL, dc, cp, 10, fs)); }			
		}

		return coefficients;
	}


	/** {@inheritDoc} */
	@Override
	public String getStateVariableLabel() {
		return "Displacements";
	}

	/** {@inheritDoc} */
	@Override
	public String getDerivedStateVariableLabel() {
		return "Velocities";
	}

	/** {@inheritDoc} */
	@Override
	public String getSecondDerivedStateVariableLabel() {
		return "Accelerations";
	}

	/** {@inheritDoc} */
	@Override
	public String getDualVariableLabel() {
		return "Force";
	}

	/** {@inheritDoc} */
	@Override
	public String getUnknownDualVariableLabel() {
		return "Reactions";
	}

	/** {@inheritDoc} */
	@Override
	public String getInternalVariableLabel() {
		return "GeneralizedStrains";
	}

	/** {@inheritDoc} */
	@Override
	public String getInternalDualVariableLabel() {
		return "GeneralizedStresses";
	}

	/** {@inheritDoc} */
	@Override
	public String getMPInternalVariableLabel() {
		return "Strain";
	}

	/** {@inheritDoc} */
	@Override
	public String getMPInternalDualVariableLabel() {
		return "Stress";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientALabel() {
		return "Mass";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientBLabel() {
		return "Damping";
	}

	/** {@inheritDoc} */
	@Override
	public String getCoefficientCLabel() {
		return "Stiffness";
	}

	@Override
	public IMatrix getA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getE(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getF(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIncrementalA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIncrementalB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isCombinable(AnalysisModel a) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public IVector getRpm(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

}
