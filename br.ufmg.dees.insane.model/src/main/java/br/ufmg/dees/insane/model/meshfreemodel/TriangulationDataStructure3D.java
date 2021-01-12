/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel;

import CGAL.Triangulation_3.Triangulation_3;

/**
 * @author lapo
 *
 */
public class TriangulationDataStructure3D {
	
	private Triangulation_3 triangulation;

	public TriangulationDataStructure3D() {
		
	}

	public TriangulationDataStructure3D(Triangulation_3 triangulation) {
		this.triangulation = triangulation;
	}
	
	public Triangulation_3 getCgalTriangulation() {
		return this.triangulation;
	}
	
	
	
}
