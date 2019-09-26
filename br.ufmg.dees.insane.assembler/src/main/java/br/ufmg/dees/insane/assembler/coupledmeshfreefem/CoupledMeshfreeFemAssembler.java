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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.coupledmodel.CoupledMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class responsible to assembly the system of equations for coupled models 
 * that use meshfree and finite element methods.
 * 
 * @author Samir Silva Saliba
 * @since September 2019
 */

public class CoupledMeshfreeFemAssembler implements Assembler, Serializable {

  private static final long serialVersionUID = 1L;


  /**
   * The model associated to this assembler.
   */
  private CoupledMeshfreeFemModel model;

  /**
   * The size of the vector Xu. It is the same of the number of unknown degrees of freedom of the model.
   */
  private int sizeOfXu;

  /**
   * The size of the vector X. It is the same of the number of total degrees of freedom of the model.
   */
  private int sizeOfX;

  /**
   * The size of the vector Xp. It is the same of the number of prescribed degrees of freedom of the model.
   */
  private int sizeOfXp;

  /**
   * Indicates if the equation system is singular or not.
   */
  private boolean isSingular = false;

  @Override
  public Model getModel() {
    return this.model;
  }

  @Override
  public void setModel(Model model) {
    this.model = (CoupledMeshfreeFemModel) model;
  }

  @Override
  public int getSizeOfX() {
    return this.sizeOfX;
  }

  @Override
  public void setSizeOfX(int a) {
    this.sizeOfX = a;
  }

  @Override
  public int getSizeOfXu() {
    return this.sizeOfXu;
  }

  @Override
  public void setSizeOfXu(int a) {
    this.sizeOfXu = a;
  }

  @Override
  public int getSizeOfXp() {
    return this.sizeOfXp;
  }

  @Override
  public void setSizeOfXp(int a) {
    this.sizeOfXp = a;
  }

  @Override
  public void setSingular(boolean a) {
    this.isSingular = a;
  }

  @Override
  public boolean isSingular() {
    return this.isSingular;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getA()
   */
  @Override
  public IMatrix getA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getApu()
   */
  @Override
  public IMatrix getApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getAup()
   */
  @Override
  public IMatrix getAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getApp()
   */
  @Override
  public IMatrix getApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getAuu()
   */
  @Override
  public IMatrix getAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getB()
   */
  @Override
  public IMatrix getB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getBpu()
   */
  @Override
  public IMatrix getBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getBup()
   */
  @Override
  public IMatrix getBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getBpp()
   */
  @Override
  public IMatrix getBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getBuu()
   */
  @Override
  public IMatrix getBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getX() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setXu(IVector xu) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IVector getXu() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setXp() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IVector getXp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getDerivedX() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDerivedXu(IVector xu) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IVector getDerivedXu() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDerivedXp() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IVector getDerivedXp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getSecondDerivedX() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setSecondDerivedXu(IVector xu) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IVector getSecondDerivedXu() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setSecondDerivedXp() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IVector getSecondDerivedXp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getN() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getNp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setNu(IVector ru) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IVector getNu() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getE() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getEp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getEu() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getFp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void numberEquations() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void numberEquations(Node node) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void numberEquations(ArrayList<Node> nodesList) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void initEquations() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void init() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void init(Node node) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void init(ArrayList<Node> nodesList) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void assignInitialState() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void initLoading() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void addLoading(LoadCombination lc) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void addLoading(LoadCombination lc, double time) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void setLoading(LoadCase lcase) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void setLoading(LoadCase lcase, double time) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IVector setProportionalLoad() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector setProportionalLoad(double time) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector setConstantLoad() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector setConstantLoad(double time) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void update() throws Exception {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void clean() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void setIterationEnd() {
    // TODO Auto-generated method stub
    
  }
  
  

}
