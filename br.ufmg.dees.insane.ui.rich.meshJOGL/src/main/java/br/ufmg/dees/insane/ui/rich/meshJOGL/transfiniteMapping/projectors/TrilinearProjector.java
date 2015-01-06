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

package br.ufmg.dees.insane.ui.rich.meshJOGL.transfiniteMapping.projectors;

import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author gabriel
 *
 */
public class TrilinearProjector extends Projector {

	private IPoint3d[] psi;
	private IPoint3d[] csi;
	private IPoint3d[] eta;
	private int d;

	/**
	 * @param c1 
	 * @param c2 
	 * @param c3 
	 * @param d 
	 */
	public TrilinearProjector(Curve c1, Curve c2, Curve c3, int d) {
		super();
		c1.setNParts(d);
		c2.setNParts(d);
		c3.setNParts(d);
		this.d = d;
		this.psi = c1.getDiscrete();
		this.csi = c2.getDiscrete();
		this.eta = c3.getDiscrete();

	}

	/** {@inheritDoc} */
	@Override
	public IPoint3d project(int i, int j) {
		int k = d - i - j;
		double u = ((double) i) / d;
		double v = ((double) j) / d;
		double w = ((double) k) / d;
		
		double x, y, z;
		
		if (u == 1) {
			
			x = csi[0].getX();
			y = csi[0].getY();
			z = csi[0].getZ();

			} else if (v == 1) {

				x = eta[0].getX();
				y = eta[0].getY();
				z = eta[0].getZ();

		} else if (w == 1){

			x = psi[0].getX();
			y = psi[0].getY();
			z = psi[0].getZ();

		} else{
		
		x = 0.5 * (	(u / (1 - v)) * csi[j].getX() + (v / (1 - u)) * csi[d - i].getX() + 
					(v / (1 - w)) * eta[k].getX() + (w / (1 - v)) * eta[d - j].getX() + 
					(w / (1 - u)) * psi[i].getX() + (u / (1 - w)) * psi[d - k].getX() -
					(u) * csi[0].getX() - (v) * eta[0].getX() - (w) * psi[0].getX() );
		
		y = 0.5 * (	(u / (1 - v)) * csi[j].getY() + (v / (1 - u)) * csi[d - i].getY() + 
					(v / (1 - w)) * eta[k].getY() + (w / (1 - v)) * eta[d - j].getY() + 
					(w / (1 - u)) * psi[i].getY() + (u / (1 - w)) * psi[d - k].getY() -
					(u) * csi[0].getY() - (v) * eta[0].getY() - (w) * psi[0].getY() );

		
		z = 0.5 * (	(u / (1 - v)) * csi[j].getZ() + (v / (1 - u)) * csi[d - i].getZ() + 
					(v / (1 - w)) * eta[k].getZ() + (w / (1 - v)) * eta[d - j].getZ() + 
					(w / (1 - u)) * psi[i].getZ() + (u / (1 - w)) * psi[d - k].getZ() -
					(u) * csi[0].getZ() - (v) * eta[0].getZ() - (w) * psi[0].getZ() );
		}
		IPoint3d node = new IPoint3d(x, y, z);		
		return node;
	}

}
