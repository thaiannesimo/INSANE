/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.assembler.coupledmeshfreefem;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.meshfree.SmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class responsible to assembly the system of equations for coupled models 
 * that use meshfree and finite element methods.
 * 
 * @author Samir Silva Saliba
 * @since October 2019
 */

public class CoupledSmoothedMeshfreeFemAssembler extends SmoothedMeshfreeAssembler {

  private static final long serialVersionUID = 1L;
  
  private FemAssembler femAssembler = new FemAssembler();

  @Override
  public IMatrix getC() throws Exception {
    IMatrix c = this.femAssembler.getC();
    c.add(super.getC());
    return c;
  }

  @Override
  public IMatrix getCpu() throws Exception {
    IMatrix cpu = this.femAssembler.getCpu();
    cpu.add(super.getCpu());
    return cpu;
  }
  
  @Override
  public IMatrix getCup() throws Exception {
    IMatrix cup = this.femAssembler.getCup();
    cup.add(super.getCup());
    return cup;
  }

  @Override
  public IMatrix getCpp() throws Exception {
    IMatrix cpp = this.femAssembler.getCpp();
    cpp.add(super.getCpp());
    return cpp;
  }
  
  @Override
  public IMatrix getCuu() throws Exception {
    IMatrix cuu = this.femAssembler.getCuu();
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
    IVector fp = this.femAssembler.getFp();
    fp.add(super.getFp());
    return fp;
  }
  
  @Override
  public IMatrix getIncrementalC() throws Exception {
    IMatrix incC = this.femAssembler.getIncrementalC();
    incC.add(super.getIncrementalC());
    return incC;
  }
  
  @Override
  public IMatrix getIncrementalCpu() throws Exception {
    IMatrix incCpu = this.femAssembler.getIncrementalCpu();
    incCpu.add(super.getIncrementalCpu());
    return incCpu;
  }

  @Override
  public IMatrix getIncrementalCup() throws Exception {
    IMatrix incCup = this.femAssembler.getIncrementalCup();
    incCup.add(super.getIncrementalCup());
    return incCup;
  }

  @Override
  public IMatrix getIncrementalCpp() throws Exception {
    IMatrix incCpp = this.femAssembler.getIncrementalCpp();
    incCpp.add(super.getIncrementalCpp());
    return incCpp;
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix incCuu = this.femAssembler.getIncrementalCuu();
    incCuu.add(super.getIncrementalCuu());
    return incCuu;
  }
  
  @Override
  public IMatrix getTotalC() throws Exception {
    IMatrix totalC = this.femAssembler.getTotalC();
    totalC.add(super.getTotalC());
    return totalC;
  }
  
  @Override
  public IMatrix getTotalCpu() throws Exception {
    IMatrix totalCpu = this.femAssembler.getTotalCpu();
    totalCpu.add(super.getTotalCpu());
    return totalCpu;
  }

  @Override
  public IMatrix getTotalCup() throws Exception {
    IMatrix totalCup = this.femAssembler.getTotalCup();
    totalCup.add(super.getTotalCup());
    return totalCup;
  }

  @Override
  public IMatrix getTotalCpp() throws Exception {
    IMatrix totalCpp = this.femAssembler.getTotalCpp();
    totalCpp.add(super.getTotalCpp());
    return totalCpp;
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    IMatrix totalCuu = this.femAssembler.getTotalCuu();
    totalCuu.add(super.getTotalCuu());
    return totalCuu;
  }
  
  @Override
  public void init() {
    super.init();
    this.femAssembler.setModel(this.getModel());
    this.femAssembler.setSizeOfX(this.getSizeOfX());
    this.femAssembler.setSizeOfXp(this.getSizeOfXp());
    this.femAssembler.setSizeOfXu(this.getSizeOfXu());
  }

  public FemAssembler getFemAssembler() {
    return femAssembler;
  }

  public void setFemAssembler(FemAssembler femAssembler) {
    this.femAssembler = femAssembler;
  }
}
