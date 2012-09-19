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
package br.ufmg.dees.insane.analysisModel;

import java.io.Serializable;


/** 
 * A class representing analysis model referring to the elements of Reissner-Mindlin Plane Shell.
 * @author Flavio Ajeje, Roque Pitangueira
 * @since 03/07/2008, last modified July 2008
 */
public class ReissnerMindlinPlaneShell extends PlaneShell implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 
	 * Constructs a new ReissnerMindlinPlaneShell.
	 */	
	public ReissnerMindlinPlaneShell() {
		super.setPlateAnalysisModel(new ReissnerMindlinPlate());
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "ReissnerMindlinPlaneShell";
	}
	
//	/** {@inheritDoc} */
//	@Override
//	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
//
//		
//		double t = gps.getThickness();
//		s.setElement(0, s.getElement(0) * t);
//		s.setElement(1, s.getElement(1) * t);
//		s.setElement(2, s.getElement(2) * t);
//		//s.setElement(6, s.getElement(6) * t);
//		//s.setElement(7, s.getElement(7) * t);
//		
//		double cf = t * t * t / 12;
//		s.setElement(3, s.getElement(3) * cf);
//		s.setElement(4, s.getElement(4) * cf);
//		s.setElement(5, s.getElement(5) * cf);		
//
//		
//		return s;
//
//	}

	
	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"GeneralizedStress_Nxx", "GeneralizedStress_Nyy", "GeneralizedStress_Nxy", "GeneralizedStress_Mxx", "GeneralizedStress_Myy", "GeneralizedStress_Mxy", "GeneralizedStress_Qxz", "GeneralizedStress_Qyz"};
		return dLabels;
	}

}
