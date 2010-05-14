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
package br.ufmg.dees.insane.materialMedia.constitutiveModel.filter;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a unified constitutive model filter. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class IsotropicConstitutiveModelFilter extends ConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Constructs this Constitutive Model. */
	public IsotropicConstitutiveModelFilter() {

	}

	public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		if (am instanceof PlaneStress) {
			return getEPTSecantTensor(mat);
		}
		if (am instanceof PlaneStrain) {
			return getEPDSecantTensor(mat);
		}
		if (am instanceof Axisymmetric) {
			return getAxisymmetricSecantTensor(mat);
		}
		if (am instanceof Solid) {
			return getSolidSecantTensor(mat);
		}
		return null;
	}

	public IMatrix getReducedTensor(Tensor tensor, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		if (am instanceof PlaneStress) {
			return getEPTReducedTensor(tensor, mat);
		}
		if (am instanceof PlaneStrain) {
			return getEPDReducedTensor(tensor, mat);
		}
		if (am instanceof Axisymmetric) {
			return getAxisymmetricReducedTensor(tensor, mat);
		}
		if (am instanceof Solid) {
			return getSolidReducedTensor(tensor, mat);
		}
		return null;
	}
	
	private Tensor getEPTSecantTensor(Material mat) {
		Tensor s = new Tensor(4);

		IMatrix e = mat.getPs();

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);

		double gxy = e.getElement(3, 3);

		double k = 1.0 / (1.0 - vxy * vyx);

		s.setElement(0, 0, k * ex);
		s.setElement(1, 1, k * vxy * ex);
		s.setElement(3, 3, k * vyx * ey);
		s.setElement(4, 4, k * ey);
		s.setElement(0, 4, gxy);

		return s;
	}
	
	private IMatrix getEPTReducedTensor(Tensor tensor, Material mat) {
		IMatrix s = new IMatrix(3,3);
		s.setZero();
		
		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(1, 1));
		s.setElement(1, 0, tensor.getElement(3, 3));
		s.setElement(1, 1, tensor.getElement(4, 4));
		s.setElement(2, 2, tensor.getElement(0, 4));
		
		return s;
	}

	private Tensor getEPDSecantTensor(Material mat) {
		Tensor s = new Tensor(4);

		IMatrix e = mat.getPs();

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);

		double gxy = e.getElement(3, 3);

		double ax = 1.0 - vyz * vzy;
		double ay = vxy + vxz * vzy;

		double bx = vyx + vyz * vzx;
		double by = 1.0 - vxz * vzx;

		double k = 1.0 / (ax * by - ay * bx);

		s.setElement(0, 0, k * ax * ex);
		s.setElement(1, 1, k * ay * ex);

		s.setElement(3, 3, k * bx * ey);
		s.setElement(4, 4, k * by * ey);

		s.setElement(0, 4, gxy);

		return s;
	}
	
	private IMatrix getEPDReducedTensor(Tensor tensor, Material mat) {
		IMatrix s = new IMatrix(3,3);
		s.setZero();
		
		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(1, 1));
		s.setElement(1, 0, tensor.getElement(3, 3));
		s.setElement(1, 1, tensor.getElement(4, 4));
		s.setElement(2, 2, tensor.getElement(0, 4));
		
		return s;
	}

	private Tensor getAxisymmetricSecantTensor(Material mat) {
		Tensor s = new Tensor(4);

		IMatrix e = mat.getPs();

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);
		double ez = e.getElement(2, 2);

		double gxy = e.getElement(3, 3);

		double ax = 1.0 - vyz * vzy;
		double ay = vxy + vxz * vzy;
		double az = vxz + vyz * vxy;

		double bx = vyx + vyz * vzx;
		double by = 1.0 - vxz * vzx;
		double bz = vyz + vxz * vyx;

		double cx = vzx + vyx * vzy;
		double cy = vzy + vxy * vzx;
		double cz = 1.0 - vxy * vyx;

		double k = 1.0 / (ax * by - ay * bx);

		s.setElement(0, 0, k * ax * ex);
		s.setElement(1, 1, k * ay * ex);
		s.setElement(2, 2, k * az * ex);

		s.setElement(3, 3, k * bx * ey);
		s.setElement(4, 4, k * by * ey);
		s.setElement(5, 5, k * bz * ey);

		s.setElement(6, 6, k * cx * ez);
		s.setElement(7, 7, k * cy * ez);
		s.setElement(8, 8, k * cz * ez);

		s.setElement(0, 4, gxy);

		return s;
	}
	
	private IMatrix getAxisymmetricReducedTensor(Tensor tensor, Material mat) {
		IMatrix s = new IMatrix(4,4);
		s.setZero();
		
		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(1, 1));
		s.setElement(0, 2, tensor.getElement(2, 2));
		
		s.setElement(1, 0, tensor.getElement(3, 3));
		s.setElement(1, 1, tensor.getElement(4, 4));
		s.setElement(1, 2, tensor.getElement(5, 5));
		
		s.setElement(2, 0, tensor.getElement(6, 6));
		s.setElement(2, 1, tensor.getElement(7, 7));
		s.setElement(2, 2, tensor.getElement(8, 8));
		
		s.setElement(3, 3, tensor.getElement(0, 4));
		
		return s;
	}

	private Tensor getSolidSecantTensor(Material mat) {
		Tensor s = new Tensor(4);

		IMatrix e = mat.getPs();

		double ex = e.getElement(0, 0);
		double vxy = e.getElement(0, 1);
		double vxz = e.getElement(0, 2);

		double vyx = e.getElement(1, 0);
		double ey = e.getElement(1, 1);
		double vyz = e.getElement(1, 2);

		double vzx = e.getElement(2, 0);
		double vzy = e.getElement(2, 1);
		double ez = e.getElement(2, 2);

		double gxy = e.getElement(3, 3);
		double gxz = e.getElement(4, 4);
		double gyz = e.getElement(5, 5);

		double delta = (1.0 - vxy * vyx - vyz * vzy - vzx * vxz - 2 * vxy * vyz * vzx) / (ex * ey * ez);

		s.setElement(0, 0, (1 - vyz * vzy) / (ey * ez * delta));
		s.setElement(1, 1, (vyx + -vzx * vyz) / (ey * ez * delta));
		s.setElement(2, 2, (vzx + -vyx * vzy) / (ey * ez * delta));

		s.setElement(3, 3, (vxy + vxz * vzy) / (ez * ex * delta));
		s.setElement(4, 4, (1 - vzx * vxz) / (ez * ex * delta));
		s.setElement(5, 5, (vzy + vzx * vxy) / (ez * ex * delta));

		s.setElement(6, 6, (vxz + vxy * vyz) / (ex * ey * delta));
		s.setElement(7, 7, (vyz + vxz * vyx) / (ex * ey * delta));
		s.setElement(8, 8, (1 - vxy * vyx) / (ex * ey * delta));

		s.setElement(0, 4, gxy);
		s.setElement(0, 8, gxz);
		s.setElement(4, 8, gyz);

		return s;
	}
	
	private IMatrix getSolidReducedTensor(Tensor tensor, Material mat) {
		IMatrix s = new IMatrix(6,6);
		s.setZero();
		
		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(1, 1));
		s.setElement(0, 2, tensor.getElement(2, 2));
		
		s.setElement(1, 0, tensor.getElement(3, 3));
		s.setElement(1, 1, tensor.getElement(4, 4));
		s.setElement(1, 2, tensor.getElement(5, 5));
		
		s.setElement(2, 0, tensor.getElement(6, 6));
		s.setElement(2, 1, tensor.getElement(7, 7));
		s.setElement(2, 2, tensor.getElement(8, 8));
		
		s.setElement(3, 3, tensor.getElement(0, 4));
		s.setElement(4, 4, tensor.getElement(0, 8));
		s.setElement(5, 5, tensor.getElement(4, 8));
		
		return s;
	}
	
}
