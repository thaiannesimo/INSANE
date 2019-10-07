package datamanager;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.Model;

public class SharedModelThermoMecDataManager extends ThermoMechanicalDataManager {

  
  //This implementation works on a unique model for both physics
  private Model model;
  private Assembler assembler;
  public static final String MODEL = "MODEL";
  public static final String ASSEMBLER = "ASSEMBLER";
  

  public SharedModelThermoMecDataManager() {
    super();
    this.init(); 
  }
  
  protected void init() {
    this.model = null;
    this.thermalModel = this.model;
    this.mechanicalModel = this.model;
    
    this.assembler = null;
    this.thermalAssembler = this.assembler;
    this.mechanicalAssembler = this.assembler;
  }
  
  /**
   * Auxiliary method.
   * Once this implementation consider a unique model shared by 
   * both physics, the manipulation of this model is made by
   * this auxiliary method.
   * @return The model shared by both physics
   */
  private Model getModel() {
    return this.model;
  }
  
  /**
   * Auxiliary method.
   * Once this implementation consider a unique model shared by 
   * both physics, the manipulation of this model is made by
   * this auxiliary method.
   * @param model The Model shared by both physics
   */
  private void setModel(Model model) {
    this.model = model;
    this.thermalModel = this.model;
    this.mechanicalModel = this.model;
    super.addModel(MODEL, model);
  }

  /**
   * Auxiliary method.
   * Once this implementation consider a unique assembler shared by
   * both physics, the manipulation of this assembler is made by
   * this auxiliary method.
   * @return The assembler shared by both physics
   */
  private Assembler getAsembler() {
    return this.assembler;
  }
  
  /**
   * Auxiliary method.
   * Once this implementation consider a unique assembler shared by 
   * both physics, the manipulation of this assembler is made by
   * this auxiliary method.
   * @param assembler The assembler shared by both physics
   */
  private void setAssembler(Assembler assembler) {
    this.assembler = assembler;
    super.addAssembler(ASSEMBLER, assembler);
  }
  
  /**
   * Returns the model shared by both physics.
   * @return the model shared by both physics.
   */
  public Model getThermalModel() {
    return this.getModel();
  }  
  

  /**
   * Sets the shared model.
   * @param model the model to be shared by both physics
   */
  public void setThermalModel(Model model) {
    this.model = model;
    this.thermalModel = model;
    this.setModel(model);
  }
  
  /**
   * Returns the model shared by both physics.
   * @return the model shared by both physics.
   */
  public Model getMechanicalModel() {
    return this.getModel();
  } 

  /**
   * Sets the shared model.
   * @param model the model to be shared by both physics
   */
  public void setMechanicalModel(Model model) {
    this.model = model;
    this.mechanicalModel = model;
    this.setModel(model);    
  }
  
  /**
   * Returns the assembler shared by both physics.
   * @return the assembler shared by both physics.
   */
  public Assembler getThermalAssembler() {
    return this.getAsembler();
  }

  /**
   * Sets the shared assembler.
   * @param assembler the assembler to be shared by both physics
   */
  public void setThermalAssembler(Assembler assembler) {
    this.setAssembler(assembler);
  }

  /**
   * Returns the assembler shared by both physics.
   * @return the assembler shared by both physics.
   */
  public Assembler getMechanicalAssembler() {
    return this.getAsembler();
  }

  /**
   * Sets the shared assembler.
   * @param assembler the assembler to be shared by both physics
   */
  public void setMechanicalAssembler(Assembler assembler) {
    this.setAssembler(assembler);
  }  
  

}
