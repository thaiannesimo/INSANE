package br.ufmg.dees.insane.model.mesostructuremodel.setupper;

/**
 * The FEM is used to treat the random particle distribution.
 * Three cases are possible:
 * 
 * <p>(1) CONFORM MESH: After a specific routine had generated the particles,
 * another routine re-meshes the inputed model and establish a conform triangular
 * (and random) mesh within the domain. // TODO
 * 
 * <p>(2) NON-CONFORM MESH 1 (MULTI-PHASE ELEMENT APPROACH): On the initial 
 * inputed mesh, the particles geometries are superimposed and to each 
 * integration point a specific material is appointed, depending on where this 
 * point lies (whether it is inside a particle or whether it lies outside the 
 * particles). //TODO
 * 
 * <p>(3) NON-CONFORM MESH 2 (PIXEL/VOXEL APPROACH): On the initial inputed 
 * mesh, the particles geometries are superimposed and to each element cut by
 * the particle boundary and inside of it, a routine assigns the properties of
 * the particle. // TODO PRIMEIRO
 * 
 * @author Humberto Monteiro
 * 
 */
public class FemSetupper implements Setupable {
  
  /** The default constructor. */
  public FemSetupper() {
    
  }

  @Override
  public void setup() {
    // TODO Auto-generated method stub
    
  }

}
