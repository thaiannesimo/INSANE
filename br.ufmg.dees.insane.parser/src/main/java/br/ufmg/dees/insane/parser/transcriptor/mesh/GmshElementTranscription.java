package br.ufmg.dees.insane.parser.transcriptor.mesh;

public interface GmshElementTranscription {

  /**
   * @return the block
   */
  public GmshEntityBlock getBlock();

  /**
   * @param block the block to set
   */
  public void setBlock(GmshEntityBlock block);

  /**
   * @return the id
   */
  public Object getIdGmsh();

  /**
   * @param id the id to set
   */
  public void setIdGmsh(Object id);

  /**
   * @return the dimBlock
   */
  public int getDimBlock();

  /**
   * @param dimBlock the dimBlock to set
   */
  public void setDimBlock(int dimBlock);

  /**
   * @return the dimTag
   */
  public int getDimTag();

  /**
   * @param dimTag the dimTag to set
   */
  public void setDimTag(int dimTag);

  

}
