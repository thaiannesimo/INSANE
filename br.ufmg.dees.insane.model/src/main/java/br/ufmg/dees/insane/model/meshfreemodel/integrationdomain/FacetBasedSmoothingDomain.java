/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author lapo
 *
 */
public class FacetBasedSmoothingDomain extends SmoothingDomain {

	private String facet;
	private int firstTetrahedron;
	private int secondTetrahedron;
	
	public FacetBasedSmoothingDomain() {
		// TODO Auto-generated constructor stub
	}

	public FacetBasedSmoothingDomain(String id) {
		super(id);
		// TODO Auto-generated constructor stub
	}
	
	public void setFacet(String facet) {
		this.facet = facet;
	}
	
	public String getFacet() {
		return this.facet;
	}
	
	public void setFirstTetrahedron(int firstTetrahedron) {
		this.firstTetrahedron = firstTetrahedron;
	}
	
	public int getFirstTetrahedron() {
		return firstTetrahedron;
	}
	
	public void setSecondTetrahedron(int secondTetrahedron) {
		this.secondTetrahedron = secondTetrahedron;
	}
	
	public int getSecondTetrahedron() {
		return secondTetrahedron;
	}

	@Override
	  protected void initDegeneration() {
	  
	    Representation representation = new Representation();
	    //TODO see if it's necessary to define the following coordinates
	    representation.setCartesianCoords(new IPoint3d(0, 0, 0));
	    representation.setAnalysisModel(this.getAnalysisModel());
	    representation.setCm(this.getConstitutiveModel());
	    this.getDg().setRepresentation(representation);
	    this.getDg().init();
	  
	  }
	

}
