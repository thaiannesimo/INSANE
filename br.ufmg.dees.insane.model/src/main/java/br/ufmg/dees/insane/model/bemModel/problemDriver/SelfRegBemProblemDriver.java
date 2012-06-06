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

		boolean singular = be.containNode(cp);
		int d = be.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			coefficients.put(BemBoundaryElement.mTij, BemRegularIntegrator.integrateShapeFundSol1D("Tij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mTijSR, BemRegularIntegrator.integrateFundSol1D("Tij", be, cp, 10, fs));

			if (singular) {	coefficients.put(BemBoundaryElement.mUij, BemWeaklySingularIntegrator.integrateShapeFundSol1D("Uij" , be, cp, fs));
			} else { coefficients.put(BemBoundaryElement.mUij, BemRegularIntegrator.integrateShapeFundSol1D("Uij" , be, cp, 10, fs)); }

		}
		if (d == 3) {
			coefficients.put(BemBoundaryElement.mTij, BemRegularIntegrator.integrateShapeFundSol2D("Tij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mTijSR, BemRegularIntegrator.integrateFundSol2D("Tij", be, cp, 10, fs));

			if (singular) {	coefficients.put(BemBoundaryElement.mUij, BemWeaklySingularIntegrator.integrateShapeFundSol2D("Uij" , be, cp, fs));
			} else { coefficients.put(BemBoundaryElement.mUij, BemRegularIntegrator.integrateShapeFundSol2D("Uij" , be, cp, 10, fs)); }

		}

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getImplicitC(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		boolean singular = be.containNode(cp);
		int d = be.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			coefficients.put(BemBoundaryElement.mTij, BemRegularIntegrator.integrateShapeFundSol1D("Tij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mTijSR, BemRegularIntegrator.integrateFundSol1D("Tij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mSij, BemRegularIntegrator.integrateShapeFundSol1D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mSijSR, BemRegularIntegrator.integrateFundSol1D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mxSijSR, BemRegularIntegrator.integrateCoordinateFundSol1D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mDij, BemRegularIntegrator.integrateShapeFundSol1D("Dkij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mnDijSR, BemRegularIntegrator.integrateNormalFundSol1D("Dkij" , be, cp, 10, fs));

			if (singular) {	coefficients.put(BemBoundaryElement.mUij, BemWeaklySingularIntegrator.integrateShapeFundSol1D("Uij" , be, cp, fs));
			} else { coefficients.put(BemBoundaryElement.mUij, BemRegularIntegrator.integrateShapeFundSol1D("Uij" , be, cp, 10, fs)); }

		}
		if (d == 3) {
			coefficients.put(BemBoundaryElement.mTij, BemRegularIntegrator.integrateShapeFundSol2D("Tij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mTijSR, BemRegularIntegrator.integrateFundSol2D("Tij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mSij, BemRegularIntegrator.integrateShapeFundSol2D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mSijSR, BemRegularIntegrator.integrateFundSol2D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mxSijSR, BemRegularIntegrator.integrateCoordinateFundSol2D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mDij, BemRegularIntegrator.integrateShapeFundSol2D("Dkij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mnDijSR, BemRegularIntegrator.integrateNormalFundSol2D("Dkij" , be, cp, 10, fs));

			if (singular) {	coefficients.put(BemBoundaryElement.mUij, BemWeaklySingularIntegrator.integrateShapeFundSol2D("Uij" , be, cp, fs));
			} else { coefficients.put(BemBoundaryElement.mUij, BemRegularIntegrator.integrateShapeFundSol2D("Uij" , be, cp, 10, fs)); }

		}

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		int d = be.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			coefficients.put(BemBoundaryElement.mSeij, BemRegularIntegrator.integrateShapeFundSol1D("Sekij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mSeijSR, BemRegularIntegrator.integrateFundSol1D("Sekij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mxSeijSR, BemRegularIntegrator.integrateCoordinateFundSol1D("Sekij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mDeij, BemRegularIntegrator.integrateShapeFundSol1D("Dekij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mnDeijSR, BemRegularIntegrator.integrateNormalFundSol1D("Dekij" , be, cp, 10, fs));
		}
		if (d == 3) {
			coefficients.put(BemBoundaryElement.mSeij, BemRegularIntegrator.integrateShapeFundSol2D("Sekij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mSeijSR, BemRegularIntegrator.integrateFundSol2D("Sekij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mxSeijSR, BemRegularIntegrator.integrateCoordinateFundSol2D("Sekij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mDeij, BemRegularIntegrator.integrateShapeFundSol2D("Dekij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mnDeijSR, BemRegularIntegrator.integrateNormalFundSol2D("Dekij" , be, cp, 10, fs));
		}	

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemBoundaryElement be, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		int d = be.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			coefficients.put(BemBoundaryElement.mSij, BemRegularIntegrator.integrateShapeFundSol1D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mSijSR, BemRegularIntegrator.integrateFundSol1D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mxSijSR, BemRegularIntegrator.integrateCoordinateFundSol1D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mDij, BemRegularIntegrator.integrateShapeFundSol1D("Dkij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mnDijSR, BemRegularIntegrator.integrateNormalFundSol1D("Dkij" , be, cp, 10, fs));
		}
		if (d == 3) {
			coefficients.put(BemBoundaryElement.mSij, BemRegularIntegrator.integrateShapeFundSol2D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mSijSR, BemRegularIntegrator.integrateFundSol2D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mxSijSR, BemRegularIntegrator.integrateCoordinateFundSol2D("Skij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mDij, BemRegularIntegrator.integrateShapeFundSol2D("Dkij", be, cp, 10, fs));
			coefficients.put(BemBoundaryElement.mnDijSR, BemRegularIntegrator.integrateNormalFundSol2D("Dkij" , be, cp, 10, fs));
		}

		return coefficients;
	}

	@Override
	public HashMap<String, IMatrix> getC(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		boolean singular = dc.containNode(cp);
		int d = dc.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			if (singular) { coefficients.put(BemDomainCell.mEijk, BemWeaklySingularIntegrator.integrateShapeFundSol2D("Eijk" , dc, cp, fs));
			} else { coefficients.put(BemDomainCell.mEijk, BemRegularIntegrator.integrateShapeFundSol2D("Eijk" , dc, cp, 10, fs));	}			
		}
		if (d == 3) {
			if (singular) { coefficients.put(BemDomainCell.mEijk, BemWeaklySingularIntegrator.integrateShapeFundSol3D("Eijk" , dc, cp, fs));
			} else { coefficients.put(BemDomainCell.mEijk, BemRegularIntegrator.integrateShapeFundSol3D("Eijk" , dc, cp, 10, fs)); }			
		}

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getImplicitC(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		boolean singular = dc.containNode(cp);
		int d = dc.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			if (singular) {
				coefficients.put(BemDomainCell.mEijk, BemWeaklySingularIntegrator.integrateShapeFundSol2D("Eijk" , dc, cp, fs));
				coefficients.put(BemDomainCell.mWijkl, BemStronglySingularIntegrator.integrateShapeFundSol2D("Wijkl", dc, cp, fs));
			} else {
				coefficients.put(BemDomainCell.mEijk, BemRegularIntegrator.integrateShapeFundSol2D("Eijk" , dc, cp, 10, fs));
				coefficients.put(BemDomainCell.mWijkl, BemRegularIntegrator.integrateShapeFundSol2D("Wijkl" , dc, cp, 10, fs));
			}			
		}
		if (d == 3) {
			if (singular) {
				coefficients.put(BemDomainCell.mEijk, BemWeaklySingularIntegrator.integrateShapeFundSol3D("Eijk" , dc, cp, fs));
				coefficients.put(BemDomainCell.mWijkl, BemStronglySingularIntegrator.integrateShapeFundSol3D("Wijkl", dc, cp, fs));
			} else {
				coefficients.put(BemDomainCell.mEijk, BemRegularIntegrator.integrateShapeFundSol3D("Eijk" , dc, cp, 10, fs));
				coefficients.put(BemDomainCell.mWijkl, BemRegularIntegrator.integrateShapeFundSol3D("Wijkl" , dc, cp, 10, fs));
			}
		}

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		boolean singular = dc.containNode(cp);
		int d = dc.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			if (singular) { coefficients.put(BemDomainCell.mWeijkl, BemStronglySingularIntegrator.integrateShapeFundSol2D("Weijkl" , dc, cp, fs));
			} else { coefficients.put(BemDomainCell.mWeijkl, BemRegularIntegrator.integrateShapeFundSol2D("Weijkl" , dc, cp, 10, fs));	}			
		}
		if (d == 3) {
			if (singular) { coefficients.put(BemDomainCell.mWeijkl, BemStronglySingularIntegrator.integrateShapeFundSol3D("Weijkl" , dc, cp, fs));
			} else { coefficients.put(BemDomainCell.mWeijkl, BemRegularIntegrator.integrateShapeFundSol3D("Weijkl" , dc, cp, 10, fs));	}
		}

		return coefficients;

	}

	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemDomainCell dc, BemNode cp) {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		boolean singular = dc.containNode(cp);
		int d = dc.getAnalysisModel().getDominion();
		FundamentalSolution fs = getFundamentalSolution();

		if (d == 2) {
			if (singular) { coefficients.put(BemDomainCell.mWijkl, BemStronglySingularIntegrator.integrateShapeFundSol2D("Wijkl", dc, cp, fs));
			} else { coefficients.put(BemDomainCell.mWijkl, BemRegularIntegrator.integrateShapeFundSol2D("Wijkl", dc, cp, 10, fs)); }			
		}		
		if (d == 3) {
			if (singular) {	coefficients.put(BemDomainCell.mWijkl, BemStronglySingularIntegrator.integrateShapeFundSol3D("Wijkl", dc, cp, fs));
			} else { coefficients.put(BemDomainCell.mWijkl, BemRegularIntegrator.integrateShapeFundSol3D("Wijkl", dc, cp, 10, fs)); }			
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
