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
import java.util.List;

import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A class to represents a LoftingToSerenQ Mapping.
 * @author Brugiolo, Marcos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since January, 2005
 * @version 14/12/2007
 */
public class LoftingToSerenQ extends Lofting {
	
	private Point2D[] curve1, curve2;
	
//  ****************************************************************************
	
	/** 
	 * The default constructor. 
	 * @param nppe The number of points by element.
	 * @param net The number of elements at transverse direction.
	 * @param region The region.
	 */
	public LoftingToSerenQ(int nppe, int net, RegionLofting region) {
		this.setNPointsPerElement(nppe);
		this.setTransverseCurvePoints(((nppe / 4 + 1) - 1) * net + 1);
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
		int lastNode  = 0;
		
		RegionLofting rgLofting = (RegionLofting) this.getRegion();
		
		ArrayList<IPoint3d> pointsB1 = rgLofting.getBoundary1().getPoints();
		ArrayList<IPoint3d> pointsB2 = rgLofting.getBoundary2().getPoints();
	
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
		
		//String et = this.elementType;
		
		int nPartsBetweenCurves = this.getTransverseCurvePoints() - 1;
		int nPointsElementSide  = this.getNPointsPerElement() / 4 + 1;
		
		int nPoints1 = curve1.length;
		
		double a, b;
		for (int i = 0; i <= nPartsBetweenCurves; i++) {
			double v = (double) i / (nPartsBetweenCurves);
			for (int j = 0; j < nPoints1; j++) {
				if (i % (nPointsElementSide - 1)  == 0 || j % (nPointsElementSide - 1) == 0) {
					lastNode++;
					a = (1.0 - v) * curve1[j].getX() + v * curve2[j].getX();
					b = (1.0 - v) * curve1[j].getY() + v * curve2[j].getY();
					
					IPoint3d p3d = this.makeNewMapPoint(a, b, this.getRegion().getFirstPoint());
					this.getMapPoints().add(p3d);
				}
			}
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Makes the map element.
	 */	
	private void conectivite() {
		int nPoints1 = curve1.length;
		int nPointsElementSide = this.getNPointsPerElement() / 4 + 1;
		int nElements1 = (nPoints1 - 1) / (nPointsElementSide - 1);
		int nElements2 = (this.getTransverseCurvePoints() - 1) / (nPointsElementSide - 1);
		int element = 0;

		IPoint3d[] conec = new IPoint3d[4 * (nPointsElementSide - 1)];
		for (int i = 0; i < nElements2; i++) {
			for (int j = 0; j < nElements1; j++) {
				element++;
				int no = -1;
				//	algoritimo para gerar elemento no sentido anti-horario
				// lado superior
				for (int k = nPointsElementSide; k > 0; k--) {
					no++;
					conec[no] = this.getMapPoints().get( i*(nPoints1+(nElements1+1)*(nPointsElementSide-2)) + j*(nPointsElementSide-1) + k - 1 );
				}
				// lado esquerdo
				for (int k = 1; k <= (nPointsElementSide-2); k++) {
					no++;
					conec[no] = this.getMapPoints().get( (i+1)*(nPoints1) + i*(nElements1+1)*(nPointsElementSide-2) + (k-1)*(nElements1+1) + (j+1) - 1 );
				}
				// lado inferior
				for (int k = 1; k <= nPointsElementSide; k++) {
					no++;
					conec[no] = this.getMapPoints().get( (i+1)*(nPoints1) + (i+1)*(nElements1+1)*(nPointsElementSide-2) + j*(nPointsElementSide-1) + k - 1 );
				}
				// lado direito
				for (int k = (nPointsElementSide-2); k >= 1; k--) {
					no++;
					conec[no] = this.getMapPoints().get( (i+1)*(nPoints1) + i*(nPointsElementSide-2)*(nElements1+1) + (k-1)*(nElements1+1) + (j+2) - 1 );
				}
				
				MapElement mapElem = new MapElement(conec, conec, 'Q', 'S');
				this.getElements().add(mapElem);
			}
		}
	}
	
//  ****************************************************************************
}
