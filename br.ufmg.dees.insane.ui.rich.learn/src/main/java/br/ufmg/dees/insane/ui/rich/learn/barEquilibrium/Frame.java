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

package br.ufmg.dees.insane.ui.rich.learn.barEquilibrium;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class for the calculus of a section's equilibrium.
 * @author Fernandez, Luiz Henrrique & Pitanguiera, Roque
 * @since 08/05/08
 */
public class Frame implements BarEquilibrium {

	private PointLoad initialLoads;
	private ArrayList<PointLoad> concentratedLoads;
	private ArrayList<ElementLineLoad> distributedLoads;
	
	/** {@inheritDoc} */
	public PointLoad getEquilibriumForces(double x) {
		double fxIL = initialLoads.getLoad(0);
		double fyIL = initialLoads.getLoad(1);
		double fzIL = initialLoads.getLoad(2);
		double mxIL = initialLoads.getLoad(3);
		double myIL = initialLoads.getLoad(4);
		double mzIL = initialLoads.getLoad(5);
		
		double fxCC = 0;
		double fyCC = 0;
		double fzCC = 0;
		double mxCC = 0;
		double myCC = 0;
		double mzCC = 0;
		for (int i = 0; i < concentratedLoads.size(); i++) {
			if (x <= initialLoads.getCoord().distance(concentratedLoads.get(i).getCoord())) {
				fxCC += concentratedLoads.get(i).getLoad(0);
				fyCC += concentratedLoads.get(i).getLoad(1);
				fzCC += concentratedLoads.get(i).getLoad(2);
				mxCC += concentratedLoads.get(i).getLoad(3);
				myCC += concentratedLoads.get(i).getLoad(4);
				mzCC += concentratedLoads.get(i).getLoad(5);
			}
		}
		
		double fxCD = 0;
		double fyCD = 0;
		double fzCD = 0;
		double mxCD = 0;
		double myCD = 0;
		double mzCD = 0;
		for (int i = 0; i < distributedLoads.size(); i++) {
			PointLoad fa = distributedLoads.get(i).getPointLoadsList().get(0);
			PointLoad fb = distributedLoads.get(i).getPointLoadsList().get(1);
			PointLoad load = new PointLoad();
			for (int j = 0; j < 6; j++) {
				double f = fa.getLoad(j) + (fb.getLoad(j) - fa.getLoad(j)) * ((x - initialLoads.getCoord().distance(fa.getCoord())) / (initialLoads.getCoord().distance(fb.getCoord()) - initialLoads.getCoord().distance(fa.getCoord())));
				load.setLoad(j, f);
			}
			fxCD += load.getLoad(0);
			fyCD += load.getLoad(1);
			fzCD += load.getLoad(2);
			mxCD += load.getLoad(3);
			myCD += load.getLoad(4);
			mzCD += load.getLoad(5);
		}
		
		double myZCC = 0;
		double mzYCC = 0;
		for (int i = 0; i < concentratedLoads.size(); i++) {
			double fy = concentratedLoads.get(i).getLoad(4);
			double fz = concentratedLoads.get(i).getLoad(5);
			myZCC += fz * (x - initialLoads.getCoord().distance(concentratedLoads.get(i).getCoord()));
			mzYCC += fy * (x - initialLoads.getCoord().distance(concentratedLoads.get(i).getCoord()));
		}
		
		double myZCD = 0;
		double mzYCD = 0;
		for (int i = 0; i < distributedLoads.size(); i++) {
			PointLoad fa = distributedLoads.get(i).getPointLoadsList().get(0);
			PointLoad fb = distributedLoads.get(i).getPointLoadsList().get(1);
			PointLoad load = new PointLoad();
			for (int j = 0; j < 2; j++) {
				double f = fa.getLoad(j + 4) * (initialLoads.getCoord().distance(fb.getCoord()) - initialLoads.getCoord().distance(fa.getCoord())) * (x - (initialLoads.getCoord().distance(fb.getCoord()) - initialLoads.getCoord().distance(fa.getCoord())) / 2) + (fb.getLoad(j + 4) - fa.getLoad(j + 4)) * ((initialLoads.getCoord().distance(fb.getCoord()) - initialLoads.getCoord().distance(fa.getCoord())) / 2) * (x - (initialLoads.getCoord().distance(fa.getCoord()) + (2 / 3) * (initialLoads.getCoord().distance(fb.getCoord()) - initialLoads.getCoord().distance(fa.getCoord()))));
				load.setLoad(j + 4, f);
			}
			myZCD += load.getLoad(4);
			mzYCD += load.getLoad(5);
		}
		
		double finalFx = -fxIL - fxCC - fxCD;
		double finalFy = -fyIL - fyCC - fyCD;
		double finalFz = -fzIL - fzCC - fzCD;
		double finalMx = -mxIL - mxCC - mxCD;
		double finalMy = -myIL - fzIL * x - myZCC - myCC - myCD - myZCD;
		double finalMz = -mzIL - fyIL * x - mzYCC - mzCC - mzCD - mzYCD;
		
		PointLoad sectionLoad = new PointLoad();
		sectionLoad.setLoad(0, finalFx);
		sectionLoad.setLoad(1, finalFy);
		sectionLoad.setLoad(2, finalFz);
		sectionLoad.setLoad(3, finalMx);
		sectionLoad.setLoad(4, finalMy);
		sectionLoad.setLoad(5, finalMz);
		
		return sectionLoad;
	}
	

		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
}
