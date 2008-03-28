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
 * A class to represents a LoftingToSerenT Mapping.
 * @author Brugiolo, Marcos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since January, 2005
 * @version 14/12/2007
 */
public class LoftingToSerenT extends Lofting {

	private Point2D[]	curve1, curve2;
	private boolean		linearDivisor;

// ****************************************************************************

	/**
	 * The default constructor.
	 * @param nppe The number of points by element.
	 * @param net The number of elements at transverse direction.
	 * @param ld The linear divisor.
	 * @param region The region.
	 */
	public LoftingToSerenT(int nppe, int net, boolean ld, RegionLofting region) {
		this.setNPointsPerElement(nppe);
		this.setTransverseCurvePoints(((nppe / 3 + 1) - 1) * net + 1);
		this.linearDivisor = ld;
		this.setRegion(region);
		this.setMapPlane(region.getWorkPlane(region.getBoundary1()));
		this.mapNodes();
		this.conectivite();
	}

// ****************************************************************************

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
		int nPointsElementSide = this.getNPointsPerElement() / 3 + 1;
		int nPoints1 = curve1.length;

		double a, b;
		for (int i = 0; i <= nPartsBetweenCurves; i++) {
			double v = (double) i / (nPartsBetweenCurves);
			for (int j = 0; j < nPoints1; j++) {
				if (i % (nPointsElementSide - 1) == 0 || j % (nPointsElementSide - 1) == 0 || j % (nPointsElementSide - 1) == (i % (nPointsElementSide - 1))) {
					lastNode++;
					a = (1.0 - v) * curve1[j].getX() + v * curve2[j].getX();
					b = (1.0 - v) * curve1[j].getY() + v * curve2[j].getY();

					IPoint3d p3d = this.makeNewMapPoint(a, b, this.getRegion().getFirstPoint());
					this.getMapPoints().add(p3d);
				}
			}
		}
	}

// ****************************************************************************

	/**
	 * Makes the map element.
	 */
	private void conectivite() {
		int nPoints1 = curve1.length;
		int nPointsElementSide = this.getNPointsPerElement() / 3 + 1;
		int nPartsBetweenCurves = this.getTransverseCurvePoints() - 1;

		double xx, yy, xx1, yy1, xx2, yy2;
		int nElements1 = (nPoints1 - 1) / (nPointsElementSide - 1);
		int nElements2 = (this.getTransverseCurvePoints() - 1) / (nPointsElementSide - 1);
		//int nElements = nElements1 * nElements2;
		int element = 0;

		IPoint3d[] corner = new IPoint3d[4];
		IPoint3d[] conec = new IPoint3d[3 * (nPointsElementSide - 1)];
		for (int i = 0; i < nElements2; i++) {
			for (int j = 0; j < nElements1; j++) {
				int no;
				corner[0] = this.getMapPoints().get(i * (nPoints1 + (2 * nElements1 + 1) * (nPointsElementSide - 2)) + j * (nPointsElementSide - 1) + 1 - 1);
				corner[1] = this.getMapPoints().get(i * (nPoints1 + (2 * nElements1 + 1) * (nPointsElementSide - 2)) + j * (nPointsElementSide - 1) + nPointsElementSide - 1);
				corner[2] = this.getMapPoints().get((i + 1) * (nPoints1) + (i + 1) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + j * (nPointsElementSide - 1) + nPointsElementSide - 1);
				corner[3] = this.getMapPoints().get((i + 1) * (nPoints1) + (i + 1) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + j * (nPointsElementSide - 1) + 1 - 1);
				double distance1 = corner[0].distance(corner[2]);
				double distance2 = corner[1].distance(corner[3]);
				// algoritimo para gerar o contorno do elemento no sentido
				// anti-horario
				if ((distance1 / distance2) < 1.01) {
					element++;
					no = -1;
					// algoritimo para gerar elemento no sentido anti-horario
					// lado inferior
					for (int k = 1; k <= nPointsElementSide; k++) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + (i + 1) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + j * (nPointsElementSide - 1) + k - 1);
					}
					// diagonal "\"
					for (int k = (nPointsElementSide - 3); k >= 0; k--) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + (i) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + (2 * (j + 1)) + k * (2 * nElements1 + 1) - 1);
					}
					// vertice superior esquerdo
					no++;
					conec[no] = this.getMapPoints().get(i * (nPoints1 + (2 * nElements1 + 1) * (nPointsElementSide - 2)) + j * (nPointsElementSide - 1) + 1 - 1);
					xx1 = conec[no].getX();
					yy1 = conec[no].getY();
					// lado esquerdo
					for (int k = 1; k <= (nPointsElementSide - 2); k++) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + i * (2 * nElements1 + 1) * (nPointsElementSide - 2) + (k - 1) * (2 * nElements1 + 1) + (2 * j + 1) - 1);
					}

					MapElement mapElem = new MapElement(conec, conec, 'T', 'S');
					this.getMapElements().add(mapElem);

					element++;
					no = -1;
					// vertice inferior direito
					no++;
					conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + (i + 1) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + j * (nPointsElementSide - 1) + nPointsElementSide - 1);
					xx2 = conec[no].getX();
					yy2 = conec[no].getY();
					// lado direito
					for (int k = (nPointsElementSide - 2); k >= 1; k--) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + i * (nPointsElementSide - 2) * (2 * nElements1 + 1) + (k - 1) * (2 * nElements1 + 1) + (2 * j + 3) - 1);
					}
					// lado superior
					for (int k = nPointsElementSide; k > 0; k--) {
						no++;
						conec[no] = this.getMapPoints().get(i * (nPoints1 + (2 * nElements1 + 1) * (nPointsElementSide - 2)) + j * (nPointsElementSide - 1) + k - 1);
					}
					// diagonal "\"
					for (int k = 0; k <= (nPointsElementSide - 3); k++) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + (i) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + (2 * (j + 1)) + k * (2 * nElements1 + 1) - 1);

						if (linearDivisor) {
							double vv = (double) (k + 1) / (nPointsElementSide - 1);
							xx = (1.0 - vv) * xx1 + vv * xx2;
							yy = (1.0 - vv) * yy1 + vv * yy2;
							IPoint3d p3d = this.makeNewMapPoint(xx, yy, this.getRegion().getFirstPoint());
							conec[no] = p3d;
						}
					}

					mapElem = new MapElement(conec, conec, 'T', 'S');
					this.getMapElements().add(mapElem);

				} else {
					element++;
					no = -1;
					// algoritimo para gerar elemento no sentido anti-horario
					// lado superior
					for (int k = nPointsElementSide; k > 0; k--) {
						no++;
						conec[no] = this.getMapPoints().get(i * (nPoints1 + (2 * nElements1 + 1) * (nPointsElementSide - 2)) + j * (nPointsElementSide - 1) + k - 1);
					}
					// lado esquerdo
					for (int k = 1; k <= (nPointsElementSide - 2); k++) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + i * (2 * nElements1 + 1) * (nPointsElementSide - 2) + (k - 1) * (2 * nElements1 + 1) + (2 * j + 1) - 1);
					}
					// vertice inferior esquerdo
					no++;
					conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + (i + 1) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + j * (nPointsElementSide - 1) + 1 - 1);
					xx2 = conec[no].getX();
					yy2 = conec[no].getY();
					// diagonal "/"
					for (int k = (nPointsElementSide - 3); k >= 0; k--) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + (i) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + (2 * (j + 1)) + k * (2 * nElements1 + 1) - 1);
					}

					MapElement mapElem = new MapElement(conec, conec, 'T', 'S');
					this.getMapElements().add(mapElem);

					element++;
					no = -1;
					// lado inferior
					for (int k = 1; k <= nPointsElementSide; k++) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + (i + 1) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + j * (nPointsElementSide - 1) + k - 1);
					}
					// lado direito
					for (int k = (nPointsElementSide - 2); k >= 1; k--) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + i * (nPointsElementSide - 2) * (2 * nElements1 + 1) + (k - 1) * (2 * nElements1 + 1) + (2 * j + 3) - 1);
					}
					// vertice superior direito
					no++;
					conec[no] = this.getMapPoints().get(i * (nPoints1 + (2 * nElements1 + 1) * (nPointsElementSide - 2)) + j * (nPointsElementSide - 1) + nPointsElementSide - 1);
					xx1 = conec[no].getX();
					yy1 = conec[no].getY();
					// diagonal "/"
					for (int k = 0; k <= (nPointsElementSide - 3); k++) {
						no++;
						conec[no] = this.getMapPoints().get((i + 1) * (nPoints1) + (i) * (2 * nElements1 + 1) * (nPointsElementSide - 2) + (2 * (j + 1)) + k * (2 * nElements1 + 1) - 1);

						int ii = i * (nPointsElementSide - 1) + k + 1;
						int jj = j * (nPointsElementSide - 1) + nPointsElementSide - 1 - (k + 1);
						double vv = (double) ii / (nPartsBetweenCurves);
						xx = (1.0 - vv) * curve1[jj].getX() + vv * curve2[jj].getX();
						yy = (1.0 - vv) * curve1[jj].getY() + vv * curve2[jj].getY();
						if (linearDivisor) {
							vv = (double) (k + 1) / (nPointsElementSide - 1);
							xx = (1.0 - vv) * xx1 + vv * xx2;
							yy = (1.0 - vv) * yy1 + vv * yy2;
						}
						IPoint3d p3d = this.makeNewMapPoint(xx, yy, this.getRegion().getFirstPoint());
						conec[no] = p3d;
					}

					mapElem = new MapElement(conec, conec, 'T', 'S');
					this.getMapElements().add(mapElem);

				}
			}
		}
	}

// ****************************************************************************
}
