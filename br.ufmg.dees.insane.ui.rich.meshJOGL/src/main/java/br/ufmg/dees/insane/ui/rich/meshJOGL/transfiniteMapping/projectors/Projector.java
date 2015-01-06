package br.ufmg.dees.insane.ui.rich.meshJOGL.transfiniteMapping.projectors;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author gabriel
 *
 */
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
