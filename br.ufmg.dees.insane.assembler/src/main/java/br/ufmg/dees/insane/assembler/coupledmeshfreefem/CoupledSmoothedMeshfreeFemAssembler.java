package br.ufmg.dees.insane.assembler.coupledmeshfreefem;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.meshfree.SmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class CoupledSmoothedMeshfreeFemAssembler extends SmoothedMeshfreeAssembler {

  private static final long serialVersionUID = 1L;
  
  private FemAssembler fa = new FemAssembler();

  @Override
  public IMatrix getC() throws Exception {
    IMatrix c = this.fa.getC();
    c.add(super.getC());
    return c;
  }

  @Override
  public IMatrix getCpu() throws Exception {
    IMatrix cpu = this.fa.getCpu();
    cpu.add(super.getCpu());
    return cpu;
  }
  
  @Override
  public IMatrix getCup() throws Exception {
    IMatrix cup = this.fa.getCup();
    cup.add(super.getCup());
    return cup;
  }

  @Override
  public IMatrix getCpp() throws Exception {
    IMatrix cpp = this.fa.getCpp();
    cpp.add(super.getCpp());
    return cpp;
  }
  
  @Override
  public IMatrix getCuu() throws Exception {
    IMatrix cuu = this.fa.getCuu();
    cuu.add(super.getCuu());
    return cuu;
  }

/**
  @Override
  public IVector getX() {
    IVector x = this.fa.getX();
    x.add(super.getX());
    return x;
  }  

  @Override
  public IVector getXu() {
    IVector xu = this.fa.getXu();
    xu.add(super.getXu());
    return xu;
  }  
  
  @Override
  public IVector getXp() {
    IVector xp = this.fa.getXp();
    xp.add(super.getXp());
    return xp;
  }
 
  @Override
  public IVector getN() {
    IVector n = this.fa.getN();
    n.add(super.getN());
    return n;
  }
  
  @Override
  public IVector getNp() {
    IVector np = this.fa.getNp();
    np.add(super.getNp());
    return np;
  }
  
  @Override
  public IVector getNu() {
    IVector nu = this.fa.getNu();
    nu.add(super.getNu());
    return nu;
  }

  @Override
  public IVector getE() {
    IVector e = this.fa.getE();
    e.add(super.getE());
    return e;
  }
  
  @Override
  public IVector getEp() {
    IVector ep = this.fa.getEp();
    ep.add(super.getEp());
    return ep;
  }

  @Override
  public IVector getEu() {
    IVector eu = this.fa.getEu();
    eu.add(super.getEu());
    return eu;
  }
**/
  @Override
  public IVector getFp() throws Exception {
    IVector fp = this.fa.getFp();
    fp.add(super.getFp());
    return fp;
  }
  
  @Override
  public IMatrix getIncrementalC() throws Exception {
    IMatrix incC = this.fa.getIncrementalC();
    incC.add(super.getIncrementalC());
    return incC;
  }
  
  @Override
  public IMatrix getIncrementalCpu() throws Exception {
    IMatrix incCpu = this.fa.getIncrementalCpu();
    incCpu.add(super.getIncrementalCpu());
    return incCpu;
  }

  @Override
  public IMatrix getIncrementalCup() throws Exception {
    IMatrix incCup = this.fa.getIncrementalCup();
    incCup.add(super.getIncrementalCup());
    return incCup;
  }

  @Override
  public IMatrix getIncrementalCpp() throws Exception {
    IMatrix incCpp = this.fa.getIncrementalCpp();
    incCpp.add(super.getIncrementalCpp());
    return incCpp;
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix incCuu = this.fa.getIncrementalCuu();
    incCuu.add(super.getIncrementalCuu());
    return incCuu;
  }
  
  @Override
  public IMatrix getTotalC() throws Exception {
    IMatrix totalC = this.fa.getTotalC();
    totalC.add(super.getTotalC());
    return totalC;
  }
  
  @Override
  public IMatrix getTotalCpu() throws Exception {
    IMatrix totalCpu = this.fa.getTotalCpu();
    totalCpu.add(super.getTotalCpu());
    return totalCpu;
  }

  @Override
  public IMatrix getTotalCup() throws Exception {
    IMatrix totalCup = this.fa.getTotalCup();
    totalCup.add(super.getTotalCup());
    return totalCup;
  }

  @Override
  public IMatrix getTotalCpp() throws Exception {
    IMatrix totalCpp = this.fa.getTotalCpp();
    totalCpp.add(super.getTotalCpp());
    return totalCpp;
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    IMatrix totalCuu = this.fa.getTotalCuu();
    totalCuu.add(super.getTotalCuu());
    return totalCuu;
  }
  
  @Override
  public void init() {
    super.init();
    this.fa.setModel(this.getModel());
    this.fa.setSizeOfX(this.getSizeOfX());
    this.fa.setSizeOfXp(this.getSizeOfXp());
    this.fa.setSizeOfXu(this.getSizeOfXu());
  }
}
