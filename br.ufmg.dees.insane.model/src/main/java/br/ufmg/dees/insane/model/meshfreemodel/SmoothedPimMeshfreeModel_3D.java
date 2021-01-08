/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel;

import java.util.HashMap;

/**
 * The class SmoothedPimMeshfreeModel_3D represents a three-dimensional model 
 * based on the SPIM theory. It extends the class SmoothedPimMeshfreeModel in 
 * order to add and attribute capable to represent a three-dimensional domain 
 * topology. This attribute is an instance of the class TriangulationDataStructure3D, 
 * that is a wrapper for the CGAL 3D Triangulation package. 
 * 
 * @author Lapo Gori
 * @since january 2021
 *
 */
public class SmoothedPimMeshfreeModel_3D extends SmoothedPimMeshfreeModel {

	private HashMap<String, TriangulationDataStructure3D> domainTopologies;
	
	/**
	 * 
	 */
	public SmoothedPimMeshfreeModel_3D() {
		// TODO Auto-generated constructor stub
	}
	
	public void setDomainTopology(HashMap<String, TriangulationDataStructure3D> domainTopologies) {
		this.domainTopologies = domainTopologies;
	}
	
	public void addDomainTopology(String key, TriangulationDataStructure3D domain) {
		this.domainTopologies.put(key, domain);
	}
	
	public TriangulationDataStructure3D getDomainTopology(String key) {
		return this.domainTopologies.get(key);
	}

}
