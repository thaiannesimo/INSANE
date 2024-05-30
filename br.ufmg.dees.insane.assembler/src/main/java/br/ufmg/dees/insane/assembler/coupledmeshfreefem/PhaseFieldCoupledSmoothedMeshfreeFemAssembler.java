package br.ufmg.dees.insane.assembler.coupledmeshfreefem;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldSmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class responsible to assembly the system of equations for coupled models 
 * that use meshfree and finite element methods.
 * 
 * @author Larissa Novelli
 * @since October 2022
 */
public class PhaseFieldCoupledSmoothedMeshfreeFemAssembler extends PhaseFieldSmoothedMeshfreeAssembler {
  
  private static final long serialVersionUID = 1L;
  
  private PhaseFieldFemAssembler femAssembler = new PhaseFieldFemAssembler();
  
  @Override
  public IMatrix getCuu() throws Exception {
    IMatrix cuu = this.femAssembler.getCuu();
    cuu.add(super.getCuu());
    return cuu;
  }
  
  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix incCuu = this.femAssembler.getIncrementalCuu();
    incCuu.add(super.getIncrementalCuu());
    return incCuu;
  }
  
  @Override
  public IMatrix getTotalCuu() throws Exception {
    IMatrix totalCuu = this.femAssembler.getTotalCuu();
    totalCuu.add(super.getTotalCuu());
    return totalCuu;
  }
  
  @Override
  public IMatrix getPfIncrementalCuu() throws Exception {
    IMatrix incPfCuu = this.femAssembler.getPfIncrementalCuu();
    incPfCuu.add(super.getPfIncrementalCuu());
    return incPfCuu;
  }
  
  @Override
  public IVector getFp() throws Exception {
    IVector fp = this.femAssembler.getFp();
    fp.add(super.getFp());
    return fp;
  }
  
  @Override
  public IVector getPfFp() throws Exception {
    IVector pFfp = this.femAssembler.getPfFp();
    pFfp.add(super.getPfFp());
    return pFfp;
  }
  
  
  public IVector getPressureLoad() throws Exception {
    IVector pressureLoad = this.femAssembler.getPressureLoad();
    pressureLoad.add(super.getPressureLoad());
       
    //IVector pressureLoad = super.getPressureLoad();
    return pressureLoad;
  }
  
  @Override
  public void init() {
    super.init();
    this.femAssembler.setModel(this.getModel());
    this.femAssembler.setSizeOfX(this.getSizeOfX());
    this.femAssembler.setSizeOfXp(this.getSizeOfXp());
    this.femAssembler.setSizeOfXu(this.getSizeOfXu());
    this.femAssembler.setSizeOfXpfi(this.getSizeOfXpfi());
    this.femAssembler.setSizeOfXufi(this.getSizeOfXufi());
  }
  
  public FemAssembler getFemAssembler() {
    return femAssembler;
  }

  public void setFemAssembler(PhaseFieldFemAssembler femAssembler) {
    this.femAssembler = femAssembler;
  }
  

}
