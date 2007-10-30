package br.ufmg.dees.insane.model.prep.mesh.material;

import java.io.Serializable;
import java.util.HashMap;

/** 
 * A class representing material BilinearDamage
 * @author Carvalho, Alda Carolina
 * @since 01/05/2007
 */

public class MeshBilinearDamage extends MeshConcrete implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a BilinearDamage Material and sets its type to "CarreiraIngraffea",
	 * its elasticity modulus to E, its poisson ratio to ni and its beta to beta.
	 */
	public MeshBilinearDamage(double E0,double Es, double nu, double fc,double ec, double ft,double gf,double b) {
		label = "BilinearDamage";
		this.materialValues = new HashMap<String, Double>(7);
		this.setMaterialValues(MeshConcrete.E0, E0);
		this.setMaterialValues(MeshConcrete.Es, Es);
		this.setMaterialValues(MeshMaterial.POISSON, nu);
		this.setMaterialValues(MeshConcrete.Fc,fc);
		this.setMaterialValues(MeshConcrete.Ft,ft);
		this.setMaterialValues(MeshConcrete.gf,gf);
		this.setMaterialValues(MeshConcrete.BETA,b);
	}
}