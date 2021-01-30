/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel;

import CGAL.Triangulation_3.Triangulation_3;
import CGAL.Triangulation_3.Triangulation_3_Cell_handle;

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

	/**
	 * Returns the cell handle associated to the informed index. The method is based on the 
	 * assumption that the method finite_cells() provides an iterator of the triangulation cells 
	 * as they appear in the input file. 
	 * @param cellIndex
	 * @return
	 */
	public Triangulation_3_Cell_handle getTetrahedron(int cellIndex) {
		int cellCounter = 1;
		for (Triangulation_3_Cell_handle cell : this.triangulation.finite_cells()) {
			if (cellIndex == cellCounter) {
				return cell;
			} else {
				cellCounter++;
			}
		}
		return null;
	}
	
	
	
}
