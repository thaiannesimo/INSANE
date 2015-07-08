package br.ufmg.dees.insane.model.mesh.transfiniteMapping.projectors;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

public abstract class Projector {

	/**
	 * 
	 */
	public Projector() {
	}
	
	/**
	 * @param u 
	 * @param v 
	 * @return node 
	 */
	public IPoint3d project(int u, int v) {
		IPoint3d node = new IPoint3d();
		return node;
	}
	

}
