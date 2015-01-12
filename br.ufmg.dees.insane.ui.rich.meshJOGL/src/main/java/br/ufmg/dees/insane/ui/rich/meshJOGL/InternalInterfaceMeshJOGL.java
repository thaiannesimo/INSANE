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
package br.ufmg.dees.insane.ui.rich.meshJOGL;

import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.FramedDynamicLinearModalAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticGeometricallyNonLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.FramedStaticPhisicallyNonLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticPhysicallyNonLinearAnalysis;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticPhysicallyNonLinearAnalysisByIsotropicDamage;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticPhysicallyNonLinearAnalysisBySmearedCracking;
import br.ufmg.dees.insane.parser.combinations.PlateStaticLinearAnalysis;

/**
 * This class makes an Intenalframe for a Desktop, adapted for OpenGL.
 * @author Pitangueira, Roque & Vilela, Carlos
 * @since 21/05/2010
 */
public abstract class InternalInterfaceMeshJOGL extends InsaneInternalInterface implements InternalFrameListener {

	/**
	 * The default serial version ID.
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * A method to return an instance of the InternalInterfaceMeshJOGL according to the Combinable type.
	 * @param combinable The Combinable instance
	 * @return the InternalInterfaceMeshJOGL instance
	 */
	public static InternalInterfaceMeshJOGL createInstance(Combinable combinable) {
		InternalInterfaceMeshJOGL in = null;
		
		if (combinable instanceof FramedStaticLinearAnalysis) {
			in =  new InternalInterfaceFramedStaticLinearMesh();
		} else if (combinable instanceof FramedStaticPhisicallyNonLinearAnalysis) {
			in =  new InternalInterfaceUnidimensionalMesh();
		} else if (combinable instanceof FramedDynamicLinearModalAnalysis) {
			in =  new InternalInterfaceUnidimensionalMesh();
		} else if (combinable instanceof FramedStaticGeometricallyNonLinearAnalysis) {
			in =  new InternalInterfaceUnidimensionalMesh();
		} else if (combinable instanceof PlaneStaticLinearAnalysis) {
			in =  new InternalInterfacePlaneMesh();
		} else if (combinable instanceof PlateStaticLinearAnalysis) {
			in =  new InternalInterfacePlaneMesh();			
		} else if (combinable instanceof PlaneStaticPhysicallyNonLinearAnalysisBySmearedCracking) {
			in = new InternalInterfacePlaneMesh();
		} else if (combinable instanceof PlaneStaticPhysicallyNonLinearAnalysisByIsotropicDamage) {
			in = new InternalInterfacePlaneMesh();
		} else if (combinable instanceof PlaneStaticPhysicallyNonLinearAnalysis) {
			in = new InternalInterfacePlaneMesh();
		}
		
		return in;
	}

	/**
	 * Sets the Mesh Model to this Internal Interface.
	 * @param dataStructure the half-edge data structure
	 */
	public abstract void setMeshModel(HalfEdgeDataStructure dataStructure);

	/**
	 * @param x coord x
	 * @param y coord y
	 */
	public void setCoord(String x, String y) {
		InsaneInterface owner = ((InsaneInterface) this.getOwner());
		owner.setCoord("", "", "");
	}

	/**
	 * sets Defaults.
	 */
	public abstract void setDefault();	
}
