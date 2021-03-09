package br.ufmg.dees.insane.parser.transcriptor.mesh;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity block from Gmsh .msh file
 * @author Rafael Bayao
 * @since 2020
 */
public class GmshEntityBlock {
  
  private int dimBlock;
  private int dimTag;
  private int entityDimension;
  
  private Set<Vertex> nodeEntity = new HashSet<>();

  private Set<Object> elementEntity = new HashSet<>();

  /**
   * @param blockDim
   * @param dimTag
   */
  public GmshEntityBlock(int dimBlock, int dimTag, int entityDimension) {
    this.dimBlock = dimBlock;
    this.dimTag = dimTag;
    this.entityDimension = entityDimension;
      
    }
  
  public GmshEntityBlock(int dimBlock, int dimTag) {
    this.dimBlock = dimBlock;
    this.dimTag = dimTag;
      
    }
  
  /**
   * @return the nodeEntities
   */
  public Set<Vertex> getNodeEntity() {
    return nodeEntity;
  }

  /**
   * @param nodeEntities the nodeEntities to set
   */
  public void addNodeEntity(Vertex nodeEntities) {
    this.nodeEntity.add(nodeEntities);
  }

  
  /**
   * @return the entityDimension
   */
  public int getEntityDimension() {
    return entityDimension;
  }


  /**
   * @param entityDimension the entityDimension to set
   */
  public void setEntityDimension(int entityDimension) {
    this.entityDimension = entityDimension;
  }


  /**
   * @return the blockDim
   */
  public int getDimBlock() {
    return dimBlock;
  }

  /**
   * @param blockDim the blockDim to set
   */
  public void setDimBlock(int blockDim) {
    this.dimBlock = blockDim;
  }

  /**
   * @return the dimTag
   */
  public int getDimTag() {
    return dimTag;
  }

  /**
   * @param dimTag the dimTag to set
   */
  public void setDimTag(int dimTag) {
    this.dimTag = dimTag;
  }
  
  /**
   * @return the entities
   */
  public Set<? extends Object> getElementEntity() {
    return elementEntity;
  }

  /**
   * @param entities the entities to set
   */
  public void addElementEntity(Object entity) {
    this.elementEntity.add(entity);
  }
  
  @Override
  public int hashCode() {
    return (Integer.valueOf(this.getDimTag()).hashCode() + Integer.valueOf(this.getDimBlock()).hashCode()) * 51;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    } else if (obj == null || this.getClass() != obj.getClass()) {
      return false;
    } else {
      return this.getElementEntity().equals(((GmshEntityBlock) obj).getElementEntity());
    }
  }
}
