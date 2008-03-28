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
 * A class to represents a BilinearToLagranT Mapping.
 * @author Brugiolo, Marcos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since January, 2005
 * @version 13/12/2007
 */
public class BilinearToLagranT extends Bilinear {

	private boolean	linearDivisor;
	private Point2D[]	curve1, curve2, curve3, curve4;

// *****************************************************************************

	/**
	 * The default constructor.
	 * @param nppe The number of points by element.
	 * @param region The region.
	 * @param ld The linear divisor.
	 */
	public BilinearToLagranT(int nppe, boolean ld, RegionBilinear region) {
		this.setNPointsPerElement(nppe);
		this.setRegion(region);
		this.setMapPlane(region.getWorkPlane(region.getBoundary1()));
		this.linearDivisor = ld;
		this.mapNodes();
		this.conectivite();
	}

// ****************************************************************************

	/**
	 * Makes the mapping points.
	 */
	private void mapNodes() {

		int aux1 = 0;
		int aux2 = this.getNPointsPerElement();
		while (aux2 > 0) {
			aux1++;
			aux2 = aux2 - aux1;
		}
		//int nPointsElementSide = aux1;

		int lastNode = 0;

		RegionBilinear rgBilinear = (RegionBilinear) this.getRegion();

		ArrayList<IPoint3d> pointsB1 = rgBilinear.getBoundary1().getPoints();
		ArrayList<IPoint3d> pointsB2 = rgBilinear.getBoundary2().getPoints();
		ArrayList<IPoint3d> pointsB3 = rgBilinear.getBoundary3().getPoints();
		ArrayList<IPoint3d> pointsB4 = rgBilinear.getBoundary4().getPoints();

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

		curve4 = new Point2D[pointsB4.size()];
		for (int i = 0; i < pointsB4.size(); i++) {
			IPoint3d p3d = pointsB4.get(i);
			curve4[i] = this.getPointOnCurrentPlane(p3d);
		}

		int nPoints1 = curve1.length;
		int nPoints2 = curve2.length;

		double a, b;
		int ci, cj;
		for (int i = 0; i < nPoints2; i++) {
			ci = nPoints2 - (i + 1);
			double v = (double) i / (nPoints2 - 1);
			for (int j = 0; j < nPoints1; j++) {
				cj = nPoints1 - (j + 1);
				lastNode++;
				double u = (double) j / (nPoints1 - 1);
				a = (1.0 - v) * curve1[j].getX() + v * curve3[cj].getX() + (1.0 - u) * curve4[ci].getX() + u * curve2[i].getX() - (1.0 - u) * (1.0 - v) * curve1[0].getX() - u * (1.0 - v)
						* curve1[nPoints1 - 1].getX() - (1.0 - u) * v * curve3[nPoints1 - 1].getX() - u * v * curve3[0].getX();
				b = (1.0 - v) * curve1[j].getY() + v * curve3[cj].getY() + (1.0 - u) * curve4[ci].getY() + u * curve2[i].getY() - (1.0 - u) * (1.0 - v) * curve1[0].getY() - u * (1.0 - v)
						* curve1[nPoints1 - 1].getY() - (1.0 - u) * v * curve3[nPoints1 - 1].getY() - u * v * curve3[0].getY();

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
		int nPoints2 = curve2.length;

		int aux1 = 0;
		int aux2 = this.getNPointsPerElement();
		while (aux2 > 0) {
			aux1++;
			aux2 = aux2 - aux1;
		}
		int nPointsElementSide = aux1;

		double xx, yy;
		double xx1 = 0;
		double yy1 = 0;
		double xx2 = 0;
		double yy2 = 0;
		int nElements1 = (nPoints1 - 1) / (nPointsElementSide - 1);
		int nElements2 = (nPoints2 - 1) / (nPointsElementSide - 1);
		//int nElements = nElements1 * nElements2;
		int element = 0;

		IPoint3d[] corner = new IPoint3d[4];
		IPoint3d[] conec = new IPoint3d[(int) (nPointsElementSide * ((nPointsElementSide + 1.0) / 2))];
		IPoint3d[] bound = new IPoint3d[3 * (nPointsElementSide - 1)];
		for (int i = 0; i < nElements2; i++) {
			for (int j = 0; j < nElements1; j++) {
				int no;
				corner[0] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * i + (nPointsElementSide - 1) * j + 1 - 1);
				corner[1] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * i + (nPointsElementSide - 1) * j + nPointsElementSide - 1);
				corner[2] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * (i + 1) + (nPointsElementSide - 1) * j + nPointsElementSide - 1);
				corner[3] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * (i + 1) + (nPointsElementSide - 1) * j + 1 - 1);
				double distance1 = corner[0].distance(corner[2]);
				double distance2 = corner[1].distance(corner[3]);
				// algoritimo para gerar o contorno do elemento no sentido
				// anti-horario
				if ((distance1 / distance2) < 1.01) {

					element++;
					no = -1;
					// lado inferior
					for (int k = 1; k <= nPointsElementSide; k++) {
						no++;
						bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * (i + 1) + (nPointsElementSide - 1) * j + k - 1);
					}
					xx1 = bound[no].getX();
					yy1 = bound[no].getY();
					// diagonal "\"
					for (int k = (nPointsElementSide - 2); k >= 0; k--) {
						no++;
						bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * i + (nPointsElementSide - 1) * j + 1 + (1 + nPoints1) * k - 1);
					}
					// lado esquerdo
					for (int k = 1; k <= (nPointsElementSide - 2); k++) {
						no++;
						bound[no] = this.getMapPoints().get((1 + (nPointsElementSide - 1) * i) * (nPoints1) + (nPointsElementSide - 1) * j + (nPoints1) * (k - 1) + 1 - 1);
					}

					// algoritimo para gerar a conectividade do elemento
					no = -1;
					for (int m = 1; m <= nPointsElementSide; m++) {
						for (int n = 1; n <= m; n++) {
							no++;
							conec[no] = this.getMapPoints().get(i * (nPointsElementSide - 1) * nPoints1 + j * (nPointsElementSide - 1) + (m - 1) * nPoints1 + (n - 1) + 1 - 1);
						}
					}

					// Making element.
					MapElement mapElem = new MapElement(conec, bound, 'T', 'L');
					this.getMapElements().add(mapElem);

					element++;
					no = -1;
					// lado superior
					for (int k = nPointsElementSide; k > 0; k--) {
						no++;
						bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * i + (nPointsElementSide - 1) * j + k - 1);
					}
					xx2 = bound[no].getX();
					yy2 = bound[no].getY();
					// diagonal "\"
					for (int k = 1; k <= (nPointsElementSide - 1); k++) {
						no++;
						bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * i + (nPointsElementSide - 1) * j + 1 + (1 + nPoints1) * k - 1);

						if (linearDivisor) {
							double vv = (double) (k) / (nPointsElementSide - 1);
							xx = (1.0 - vv) * xx2 + vv * xx1;
							yy = (1.0 - vv) * yy2 + vv * yy1;
							IPoint3d p3d = this.makeNewMapPoint(xx, yy, this.getRegion().getFirstPoint());
							bound[no] = p3d;
						}
					}
					// lado direito
					for (int k = (nPointsElementSide - 2); k >= 1; k--) {
						no++;
						bound[no] = this.getMapPoints().get((1 + (nPointsElementSide - 1) * i) * (nPoints1) + (nPointsElementSide - 1) * (j + 1) + (nPoints1) * (k - 1) + 1 - 1);
					}

					// algoritimo para gerar a conectividade do elemento
					no = -1;
					for (int m = nPointsElementSide; m >= 1; m--) {
						for (int n = m; n <= nPointsElementSide; n++) {
							no++;
							conec[no] = this.getMapPoints().get(i * (nPointsElementSide - 1) * nPoints1 + j * (nPointsElementSide - 1) + (m - 1) * nPoints1 + (n - 1) + 1 - 1);
						}
					}
					// Making element.
					mapElem = new MapElement(conec, bound, 'T', 'L');
					this.getMapElements().add(mapElem);

				} else {

					element++;
					no = -1;
					// lado superior
					for (int k = nPointsElementSide; k > 0; k--) {
						no++;
						bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * i + (nPointsElementSide - 1) * j + k - 1);
						if (k == nPointsElementSide) {
							xx1 = bound[no].getX();
							yy1 = bound[no].getY();
						}
					}
					// lado esquerdo
					for (int k = 1; k <= (nPointsElementSide - 2); k++) {
						no++;
						bound[no] = this.getMapPoints().get((1 + (nPointsElementSide - 1) * i) * (nPoints1) + (nPointsElementSide - 1) * j + (nPoints1) * (k - 1) + 1 - 1);
					}
					// diagonal "/"
					for (int k = (nPointsElementSide - 1); k > 0; k--) {
						no++;
						bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * i + (nPointsElementSide - 1) * (j + 1) + 1 + (nPoints1 - 1) * k - 1);
					}

					// algoritimo para gerar a conectividade do elemento
					no = -1;
					for (int m = nPointsElementSide; m >= 1; m--) {
						for (int n = 1; n <= m; n++) {
							no++;
							conec[no] = this.getMapPoints().get(i * (nPointsElementSide - 1) * nPoints1 + j * (nPointsElementSide - 1) + (nPointsElementSide - m) * nPoints1 + (n - 1) + 1 - 1);
						}
					}

					// Making element.
					MapElement mapElem = new MapElement(conec, bound, 'T', 'L');
					this.getMapElements().add(mapElem);

					element++;
					no = -1;
					// lado inferior
					for (int k = 1; k <= nPointsElementSide; k++) {
						no++;
						bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * (i + 1) + (nPointsElementSide - 1) * j + k - 1);
						if (k == 1) {
							xx2 = bound[no].getX();
							yy2 = bound[no].getY();
						}
					}
					// lado direito
					for (int k = (nPointsElementSide - 2); k >= 1; k--) {
						no++;
						bound[no] = this.getMapPoints().get((1 + (nPointsElementSide - 1) * i) * (nPoints1) + (nPointsElementSide - 1) * (j + 1) + (nPoints1) * (k - 1) + 1 - 1);
					}
					// diagonal "/"
					for (int k = 0; k <= (nPointsElementSide - 2); k++) {
						no++;
						bound[no] = this.getMapPoints().get((nPoints1) * (nPointsElementSide - 1) * i + (nPointsElementSide - 1) * j + nPointsElementSide + (nPoints1 - 1) * k - 1);

						if (linearDivisor && (k > 0)) {
							double vv = (double) k / (nPointsElementSide - 1);
							xx = (1.0 - vv) * xx1 + vv * xx2;
							yy = (1.0 - vv) * yy1 + vv * yy2;
							IPoint3d p3d = this.makeNewMapPoint(xx, yy, this.getRegion().getFirstPoint());
							bound[no] = p3d;
						}
					}

					// algoritimo para gerar a conectividade do elemento
					no = -1;
					for (int m = 1; m <= nPointsElementSide; m++) {
						for (int n = 1; n <= m; n++) {
							no++;
							conec[no] = this.getMapPoints().get(i * (nPointsElementSide - 1) * nPoints1 + j * (nPointsElementSide - 1) + (m - 1) * nPoints1 + (nPointsElementSide - m) + n - 1);
						}
					}

					// Making element.
					mapElem = new MapElement(conec, bound, 'T', 'L');
					this.getMapElements().add(mapElem);
				}
			}
		}
	}

// ****************************************************************************
}
