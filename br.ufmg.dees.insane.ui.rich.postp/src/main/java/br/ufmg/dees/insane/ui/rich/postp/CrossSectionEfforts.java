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
package br.ufmg.dees.insane.ui.rich.postp;

import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotModel.ISequence;

/**
 * 
 * 
 * @author Debora Coelho Cordeiro &  Samuel Silva Penna
 * @since march 2010
 */
public final class CrossSectionEfforts {
	
	private Face face;
	private double localPosition;
	
	
	public CrossSectionEfforts(Face face, double lP) {
		this.face = face;
		this.localPosition = lP;
	}
	
	@SuppressWarnings("unchecked")
	public double[] getEfforts() {
		double dx = (Double) face.getValue("LOCAL_INC");
		// double length =
		// face.getLoopList().get(0).getHalfEdgeList().get(0).getEdge().getLength();
	//	int index = (int) Math.rint(localPosition / dx);
		int index = 1000;
		double[] efforts = new double[6];

		if (face.getValues().containsKey("DIAGRAM_Nx")) {
			efforts[0] = ((ISequence) face.getValue("DIAGRAM_Nx")).getPoint(index).getY();
		}
		if (face.getValues().containsKey("DIAGRAM_Vy")) {
			efforts[1] = ((ISequence) face.getValue("DIAGRAM_Vy")).getPoint(index).getY();
		}
		if (face.getValues().containsKey("DIAGRAM_Vz")) {
			efforts[2] = ((ISequence) face.getValue("DIAGRAM_Vz")).getPoint(index).getY();
		}
		if (face.getValues().containsKey("DIAGRAM_Tx")) {
			efforts[3] = ((ISequence) face.getValue("DIAGRAM_Tx")).getPoint(index).getY();
		}
		if (face.getValues().containsKey("DIAGRAM_My")) {
			efforts[4] = ((ISequence) face.getValue("DIAGRAM_My")).getPoint(index).getY();
		}
		if (face.getValues().containsKey("DIAGRAM_Mz")) {
			efforts[5] = ((ISequence) face.getValue("DIAGRAM_Mz")).getPoint(index).getY();
		}

		return efforts;
	}

} // end of this class
