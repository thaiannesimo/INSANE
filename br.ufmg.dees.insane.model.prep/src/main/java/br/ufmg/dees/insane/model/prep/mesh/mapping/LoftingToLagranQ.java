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
package br.ufmg.dees.insane.model.prep.mesh.mapping;

import java.awt.geom.Point2D;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class to represents a LoftingToLagranQ Mapping.
 * @author Brugiolo, Marcos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since January, 2005
 * @version 14/12/2007
 */
public class LoftingToLagranQ extends Lofting {

	private Point2D[]	curve1, curve2;

// ****************************************************************************

	/**
	 * The default constructor.
	 * @param nppe The number of points by element.
	 * @param net The number of elements at transverse direction.
	 * @param region The region.
	 */
	public LoftingToLagranQ(int nppe, int net, RegionLofting region) {
		this.setNPointsPerElement(nppe);
		this.setTransverseCurvePoints((((int) Math.sqrt(nppe)) - 1) * net + 1);
		this.setRegion(region);
		this.setMapPlane(region.getWorkPlane(region.getBoundary1()));
		this.mapNodes();
		this.conectivite();
	}

// *****************************************************************************

	/**
	 * Makes the mapping points.
	 */
	private void mapNodes() {
		int lastNode = 0;

		RegionLofting rgLofting = (RegionLofting) this.getRegion();

		ArrayList<IPoint3d> pointsB1 = rgLofting.getBoundary1().getPoints();
		ArrayList<IPoint3d> pointsB2 = rgLofting.getBoundary2().getPoints();

		curve1 = new Point2D[pointsB1.size()];
		for (int i = 0; i < pointsB1.size(); i++) {
			IPoint3d p3d = pointsB1.get(i);
			curve1[i] = this.getPointOnCurrentPlane(p3d);
		}

		int np = pointsB2.size();
		curve2 = new Point2D[np];
		for (int i = 0; i < np; i++) {
			IPoint3d p3d = pointsB2.get((np - 1) - i);
			curve2[i] = this.getPointOnCurrentPlane(p3d);
		}

		int nPartsBetweenCurves = this.getTransverseCurvePoints() - 1;
		int nPoints1 = curve1.length;

		double a, b;
		for (int i = 0; i <= nPartsBetweenCurves; i++) {
			double v = (double) i / (nPartsBetweenCurves);
			for (int j = 0; j < nPoints1; j++) {
				lastNode++;
				a = (1.0 - v) * curve1[j].getX() + v * curve2[j].getX();
				b = (1.0 - v) * curve1[j].getY() + v * curve2[j].getY();

				IPoint3d p3d = this.makeNewMapPoint(a, b, this.getRegion().getFirstPoint());
				this.getMapPoints().add(p3d);
			}
		}
	}

// ****************************************************************************

	/**
	 * Makes the map element.
	 */
	private void conectivite() {
		int nPoints1 = curve1.length;
		int nPointsElementSide = (int) Math.sqrt(this.getNPointsPerElement());

		int nElements1 = (nPoints1 - 1) / (nPointsElementSide - 1);
		int nElements2 = (this.getTransverseCurvePoints() - 1) / (nPointsElementSide - 1);
		int element = 0;

		IPoint3d[] conec = new IPoint3d[nPointsElementSide * nPointsElementSide];
		IPoint3d[] bound = new IPoint3d[4 * (nPointsElementSide - 1)];
		for (int i = 0; i < nElements2; i++) {
			for (int j = 0; j < nElements1; j++) {
				element++;
				int no = -1;
				// algoritimo para gerar o contorno do elemento no sentido
				// anti-horario
				// lado superior
				for (int k = nPointsElementSide; k > 0; k--) {
					no++;
					bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * i + (nPointsElementSide - 1) * j + k - 1);
				}
				// lado esquerdo
				for (int k = 1; k <= (nPointsElementSide - 2); k++) {
					no++;
					bound[no] = this.getMapPoints().get((1 + (nPointsElementSide - 1) * i) * (nPoints1) + (nPointsElementSide - 1) * j + (nPoints1) * (k - 1) + 1 - 1);
				}
				// lado inferior
				for (int k = 1; k <= nPointsElementSide; k++) {
					no++;
					bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * (i + 1) + (nPointsElementSide - 1) * j + k - 1);
				}
				// lado direito
				for (int k = (nPointsElementSide - 2); k >= 1; k--) {
					no++;
					bound[no] = this.getMapPoints().get((1 + (nPointsElementSide - 1) * i) * (nPoints1) + (nPointsElementSide - 1) * (j + 1) + (nPoints1) * (k - 1) + 1 - 1);
				}
				no = -1;
				// algoritimo para gerar a conectividade do elemento
				for (int m = 0; m < nPointsElementSide; m++) {
					for (int n = 0; n < nPointsElementSide; n++) {
						no++;
						conec[no] = this.getMapPoints().get(i * (nPointsElementSide - 1) * nPoints1 + j * (nPointsElementSide - 1) + m * nPoints1 + n + 1 - 1);
					}
				}

				MapElement mapElem = new MapElement(conec, bound, 'Q', 'L');
				this.getMapElements().add(mapElem);
			}
		}
	}

// ****************************************************************************
}
