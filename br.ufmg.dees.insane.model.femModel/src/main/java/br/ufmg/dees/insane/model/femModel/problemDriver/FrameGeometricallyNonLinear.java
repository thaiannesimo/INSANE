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
package br.ufmg.dees.insane.model.femModel.problemDriver;

import br.ufmg.dees.insane.analysisModel.FrameElmAnalysis;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
 * Problem driver for geometrically non-linear analysis of frame elements.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since November 2007
 */
public class FrameGeometricallyNonLinear extends Frame {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		FrameElement e1 = (FrameElement) e;

		//Cartesian coordinates matrix
		IPoint3d point1 = ((Node) e1.getIncidence().get(0)).getPoint();
		IPoint3d point2 = ((Node) e1.getIncidence().get(1)).getPoint();
		IMatrix cn = new IMatrix(3, 3);
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		//Nodal angles
		double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
		double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

		IMatrix t = e1.getAnalysisModel().getTransformationMatrix(null, cn);
		
		IMatrix k = this.localCorrectedGeoNonLinearStiffnessMatrix(e1);
		
		IMatrix r = ((FrameElmAnalysis) e1.getAnalysisModel()).nodalRotationMatrix(ang1, ang2);
		IMatrix aux1 = new IMatrix(r.getNumCol(), t.getNumCol());
		aux1.mulTransposeRight(r, t);
		IMatrix aux2 = new IMatrix(aux1.getNumCol(), k.getNumRow());
		aux2.mul(aux1, k);
		aux1.mul(aux2, t);
		aux2.mulTransposeRight(aux1, r);

		return (aux2);
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getF(Element e) throws Exception {
		return null;
	}

	/** 
	 * Returns the corrected local stiffness matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	 * This matrix is corrected to consider the liberations at the extremities of the FrameElement.
	 * @param elm The FrameElement whose corrected local stiffness matrix is desired.
	 * @return The corrected local stiffness matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	 */
	public IMatrix localCorrectedGeoNonLinearStiffnessMatrix(FrameElement elm) {
		FrameElmAnalysis anl = (FrameElmAnalysis) elm.getAnalysisModel();
		double[] prop = elm.getPropertiesArray();
		
		IMatrix mat = anl.getLocalGeoNonLinearStiffnessMatrix(prop);

		if (elm.hasLiberations()) {

			int ndf = elm.getAnalysisModel().getDOFLabels(1).get(0).getSize() * 2;

			IMatrix mat2 = new IMatrix(ndf, ndf);
			mat2.setZero();

			//Changing stiffness matrix because of liberations at extremity
			int l = -1;
			double kmj, klj, kll, kml;
			boolean[] liberations = elm.getLiberations();
			for (int i = 0; i < ndf; i++) {
				l++;
				if (liberations[i]) {
					kll = mat.getElement(l, l);
					for (int j = 0; j < ndf; j++) {
						for (int m = 0; m < ndf; m++) {
							kmj = mat.getElement(m, j);
							klj = mat.getElement(l, j);
							kml = mat.getElement(m, l);
							mat2.setElement(m, j, kmj - (klj / kll) * kml);
						}
					}
					mat.set(mat2);
				}
			}
		}
		return (mat);

	}
	
}
