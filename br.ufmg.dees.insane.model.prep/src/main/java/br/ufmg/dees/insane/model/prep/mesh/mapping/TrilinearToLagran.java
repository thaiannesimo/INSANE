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
 * A class to represents a TrilinearToLagran Mapping.
 * @author Brugiolo, Marcos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since January, 2005
 * @version 20/12/2007
 */
public class TrilinearToLagran extends Trilinear {

	private Point2D[] curve1, curve2, curve3;
	
// *****************************************************************************

	/**
	 * The default constructor.
	 * @param nppe The number of points by element.
	 * @param region The region.
	 */
	public TrilinearToLagran(int nppe, RegionTrilinear region) {
		this.setNPointsPerElement(nppe);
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
		//String et = this.getElementType();
		
		int lastNode  = 0;
		
		RegionTrilinear rgTrilinear = (RegionTrilinear) this.getRegion();
		
		ArrayList<IPoint3d> pointsB1 = rgTrilinear.getBoundary1().getPoints();
		ArrayList<IPoint3d> pointsB2 = rgTrilinear.getBoundary2().getPoints();
		ArrayList<IPoint3d> pointsB3 = rgTrilinear.getBoundary3().getPoints();

		curve1 = new Point2D[pointsB1.size()];
		for (int i = 0; i < pointsB1.size(); i++) {
			IPoint3d p3d = pointsB1.get(i);
		    curve1[i] = this.getPointOnCurrentPlane(p3d);
		}
		
		curve2 = new Point2D[pointsB2.size()];
		for (int i = 0; i < pointsB2.size(); i++) {
			IPoint3d p3d = pointsB2.get(i);
			curve2[i] = this.getPointOnCurrentPlane(p3d);
		}
		
		curve3 = new Point2D[pointsB3.size()];
		for (int i = 0; i < pointsB3.size(); i++) {
			IPoint3d p3d = pointsB3.get(i);
			curve3[i] = this.getPointOnCurrentPlane(p3d);
		}

		int nPoints1 = curve1.length;
		int npes = this.getNPointsPerElement();
		for (int k = 1; k < npes; k++) {
			npes = npes - k;
		}
		
		double a, b;
		int i, ci, cj, ck;
		for (int j = 0; j < nPoints1; j++) {
			cj = nPoints1 - (j + 1);
			double v = (double) j / (nPoints1 - 1);
			for (int k = (nPoints1 - j - 1); k >= 0; k--) {
				i = nPoints1 - j - k - 1;
				lastNode++;
				double u = (double) i / (nPoints1 - 1);
				double w = (double) k / (nPoints1 - 1);
				ci = nPoints1 - (i + 1);
				cj = nPoints1 - (j + 1);
				ck = nPoints1 - (k + 1);
				a = (u / (1.0 - v) * curve2[j].getX() + w / (1.0 - v) * curve3[cj].getX() + w / (1.0 - u) * curve1[i].getX() + v / (1.0 - u) * curve2[ci].getX() + v / (1.0 - w) * curve3[k].getX() + u
						/ (1.0 - w) * curve1[ck].getX() - w * curve1[0].getX() - u * curve2[0].getX() - v * curve3[0].getX()) / 2.0;
				b = (u / (1.0 - v) * curve2[j].getY() + w / (1.0 - v) * curve3[cj].getY() + w / (1.0 - u) * curve1[i].getY() + v / (1.0 - u) * curve2[ci].getY() + v / (1.0 - w) * curve3[k].getY() + u
						/ (1.0 - w) * curve1[ck].getY() - w * curve1[0].getY() - u * curve2[0].getY() - v * curve3[0].getY()) / 2.0;
				if (j == (nPoints1 - 1)) {
					a = curve2[nPoints1 - 1].getX();
					b = curve2[nPoints1 - 1].getY();
				}
				if (i == (nPoints1 - 1)) {
					a = curve1[nPoints1 - 1].getX();
					b = curve1[nPoints1 - 1].getY();
				}
				if (k == (nPoints1 - 1)) {
					a = curve3[nPoints1 - 1].getX();
					b = curve3[nPoints1 - 1].getY();
				}
				
				IPoint3d p3d = this.makeNewMapPoint(a, b, this.getRegion().getFirstPoint());
				this.getMapPoints().add(p3d);
			}
		}
	}

// *****************************************************************************

	/**
	 * Makes the map element.
	 */
	private void conectivite() {
		int nPoints1 = curve1.length;
		int npes = this.getNPointsPerElement();
		for (int k = 1; k < npes; k++) {
			npes = npes - k;
		}
		int nPointsElementSide = npes;

		IPoint3d[] conec = new IPoint3d[this.getNPointsPerElement()];
		IPoint3d[] bound = new IPoint3d[3 * (nPointsElementSide - 1)];
		int nElements1 = (nPoints1 - 1) / (nPointsElementSide - 1);
		int nElements = nElements1;
		int element = 0;
		int pht = 0;
		int pha = 0;
		int pit = 0;
		int pia = 0;
		// algoritimo para gerar elemento no sentido anti-horario
		for (int i = 0; i < nElements1; i++) {
			pha = nElements * (nPointsElementSide - 1) + 1;
			int aux = pha;
			pia = 0;
			for (int k = 1; k <= (nPointsElementSide - 2); k++) {
				aux--;
				pia = pia + aux;
			}
			// triangulos na vertical "/\"
			for (int j = 0; j < nElements; j++) {
				element++;
				int no = -1;
				// lado direito "\"
				for (int k = (nPointsElementSide - 1); k >= 0; k--) {
					no++;
					bound[no] = this.getMapPoints().get(pht + pit + j * (nPointsElementSide - 1) + k + 1 - 1);
				}
				int aux1 = 0;
				int aux2 = 0;
				// lado esquerdo "/"
				for (int k = 2; k <= (nPointsElementSide - 1); k++) {
					aux1 = 0;
					aux2 = pha;
					for (int m = 2; m < k; m++) {
						aux2--;
						aux1 = aux1 + aux2;
					}
					no++;
					bound[no] = this.getMapPoints().get(pht + pit + pha + j * (nPointsElementSide - 1) + aux1 + 1 - 1);
				}
				// lado inferior "__"
				aux1 = 0;
				aux2 = pha;
				for (int k = (nPointsElementSide - 1); k > 0; k--) {
					aux2--;
					aux1 = aux1 + aux2;
				}
				//int aux3 = aux1;
				//int aux4 = aux2;
				for (int k = 1; k <= (nPointsElementSide - 1); k++) {
					no++;
					aux1 = aux1 - aux2;
					bound[no] = this.getMapPoints().get(pht + pit + pha + k + j * (nPointsElementSide - 1) + aux1 - 1);
					aux2++;
				}

				// algoritimo para gerar a conectividade do elemento
				no = -1;
				aux1 = 0;
				aux2 = pha;
				for (int m = nPointsElementSide; m > 0; m--) {
					int k;
					for (k = 0; k < m; k++) {
						no++;
						conec[no] = this.getMapPoints().get(pht + pit + j * (nPointsElementSide - 1) + k + 1 + aux1 - 1);
					}
					aux1 = aux1 + aux2;
					aux2--;
				}
				
				MapElement mapElem = new MapElement(conec, bound, 'T', 'L');
				this.getMapElements().add(mapElem);
			}
			// triangulos invertidos "\/"
			for (int j = 0; j < (nElements - 1); j++) {
				element++;
				int no = -1;

				// lado direito "/"
				int aux1 = 0;
				int aux2 = pha;
				for (int k = 0; k < nPointsElementSide; k++) {
					aux1 = aux1 + aux2;
					aux2--;
				}
				//int aux3 = aux1;
				//int aux4 = aux2;
				for (int k = (nPointsElementSide - 1); k >= 0; k--) {
					no++;
					aux2++;
					aux1 = aux1 - aux2;
					bound[no] = this.getMapPoints().get(pht + pit + (j + 1) * (nPointsElementSide - 1) + aux1 + 1 - 1);
				}
				// lado superior "--"
				for (int k = 0; k <= (nPointsElementSide - 3); k++) {
					aux1 = 0;
					aux2 = pha;
					for (int m = 0; m <= k; m++) {
						aux2--;
						aux1 = aux1 + aux2;
					}
					no++;
					bound[no] = this.getMapPoints().get(pht + pit + (j + 1) * (nPointsElementSide - 1) + 1 + aux1 - 1);
				}
				// lado esquerdo "\"
				for (int k = 1; k <= (nPointsElementSide - 1); k++) {
					no++;
					bound[no] = this.getMapPoints().get(pht + pit + pha + pia + j * (nPointsElementSide - 1) + k - 1);
				}

				// algoritimo para gerar a conectividade do elemento
				no = -1;
				aux1 = 0;
				aux2 = pha;
				for (int m = 1; m <= nPointsElementSide; m++) {
					int k;
					for (k = 0; k < m; k++) {
						no++;
						conec[no] = this.getMapPoints().get(pht + pit + (j + 1) * (nPointsElementSide - 1) + k + 1 + aux1 - 1);
					}
					aux2--;
					aux1 = aux1 + aux2;
				}
				MapElement mapElem = new MapElement(conec, bound, 'T', 'L');
				this.getMapElements().add(mapElem);
			}
			nElements--;
			pht = pht + pha;
			pit = pit + pia;
		}
	} // End of conectivite method

// *****************************************************************************
}
