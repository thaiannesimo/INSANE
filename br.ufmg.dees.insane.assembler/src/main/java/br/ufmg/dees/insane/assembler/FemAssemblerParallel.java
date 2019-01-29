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

package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.assembler.datamanager.DataManager;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.Serializable;
import java.rmi.AccessException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

import insanemetis.MetisJni;


/**
 * A class representing an assembler FemModel equation Ax" + Bx' + Cx = R - F partitioned in the form. <br>
 * 
 * <p>| Auu | Aup | |X"u| | Buu | Bup | |X'u| | Cuu | Cup | |Xu| |Rp| |Fp| <br>
 * |-----|-----| |---| + |-----|-----| |---| + |-----|-----| |--| = |--| - |--| <br>
 * | Apu | App | |X"p| | Bpu | Bpp | |X'p| | Cpu | Cpp | |Xp| |Ru| |Fu| <br>
 * @author Roque Pitangueira, Marcos Fonseca, Samir Silva, Flavio Fonseca, Jamile Fuina, Guilherme Botelho
 * @since July 2005, last modified June 2015
 */
public class FemAssemblerParallel implements Assembler, Serializable {

  private static final long serialVersionUID = 1L;

  /** The FemModel of this Assembler. */
  private Model femmodel;
  private HashMap<Integer, ArrayList<Element>> rankElementList;
  private HashMap<Integer, ArrayList<Node>> rankNodeList;
  private DataManager dataManager = new DataManager();
  private int sizeOfXuLocal;
  private int sizeOfXpLocal;
  private int[] dnnz;
  private int[] onnz;
  private int nnz;
  private int[] ap;
  private int[] ai;
  private double[] ax;
  private boolean[] dofLocation;
  
  /**
   * The size of the vector Xu It is the same of the number of unknown degrees of freedom of the FemModel.
   */
  private int sizeOfXu;

  /**
   * The size of the vector X It is the same of the number of total degrees of freedom of the FemModel.
   */
  private int sizeOfX;

  /**
   * The size of the vector Xp It is the same of the number of prescribed degrees of freedom of the FemModel.
   */
  private int sizeOfXp;

  /** Indicates if the equation system is singular or not. */
  private boolean isSingular = false;

  @Override
  public Model getModel() {
    return this.femmodel;
  }
  
  @Override
  public void setModel(Model a) {
    this.femmodel = a;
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
    isSingular = a;
  }

  @Override
  public boolean isSingular() {
    return isSingular;
  }
  
  public DataManager getDataManager() {
    return this.dataManager;
  }
  
  
  
  @Override
  public IMatrix getC() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix cuu = this.getCuu();
    for (int i = 0; i < cuu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cuu.getNumCol(); j++) {
        k.setElement(row, col, cuu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cup = this.getCup();
    row = 0;
    for (int i = 0; i < cup.getNumRow(); i++) {
      col = cuu.getNumCol();
      for (int j = 0; j < cup.getNumCol(); j++) {
        k.setElement(row, col, cup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpu = this.getCpu();
    row = cuu.getNumRow();
    for (int i = 0; i < cpu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cpu.getNumCol(); j++) {
        k.setElement(row, col, cpu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpp = this.getCpp();
    row = cuu.getNumRow();
    for (int i = 0; i < cpp.getNumRow(); i++) {
      col = cuu.getNumCol();
      for (int j = 0; j < cpp.getNumCol(); j++) {
        k.setElement(row, col, cpp.getElement(i, j));
        col++;
      }
      row++;
    }
    return (k);
  }

  @Override
  public IMatrix getCpu() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b > 0) {
            k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getCup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getCpp() throws Exception {
    
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b < 0) {
            k.setElement((-a) - 1, (-b) - 1, k.getElement((-a) - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }


  @Override
  public IMatrix getCuu() throws Exception {   
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IVector getX() {
    IVector aux = new IVector(this.getSizeOfX());
    aux.zero();
    int cont = 0;
    IVector xu = this.getXu();
    for (int i = 0; i < this.getSizeOfXu(); i++) {
      aux.setElement(cont, xu.getElement(i));
      cont++;
    }
    IVector xp = this.getXp();
    for (int i = 0; i < this.getSizeOfXp(); i++) {
      aux.setElement(cont, xp.getElement(i));
      cont++;
    }
    return (aux);
  }

  @Override
  public void setXu(IVector xu) {
    Node node;
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }
    }
  }

  @Override
  public IVector getXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    // int j = 0;
    int k;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (k > 0) {
            aux.setElement(k - 1, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
            // if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            // aux.setElement(j,
            // node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
            // j++;
          }
        }
      }
    }
    return (aux);
  }

  @Override
  public void setXp() {
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE) && node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          double value = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i) + node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i);
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).setPointValueAsDouble(i, value);
        }
      }
    }
  }

  @Override
  public IVector getXp() {
    IVector pdv = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      // Storing nodes' equivalent DualVariable vector to model's prescribed X
      // vector
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (a < 0) {
          if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
            pdv.setElement(-a - 1, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
          } else {
            pdv.setElement(-a - 1, 0.0);
          }
        }
      }
    }
    return (pdv);
  }

  @Override
  public IVector getN() {
    IVector n = new IVector(this.getSizeOfX());
    n.zero();

    IVector np = this.getNp();
    for (int i = 0; i < np.getSize(); i++) {
      n.setElement(i, np.getElement(i));
    }
    IVector nu = this.getNu();
    int cont = 0;
    for (int i = np.getSize(); i < n.getSize(); i++) {
      n.setElement(i - 1, nu.getElement(cont));
      cont++;
    }
    return (n);
  }

  @Override
  public IVector getNp() {
    ListIterator<Node> nodes = this.getDataManager().getNodeList().listIterator();
    IVector pr = new IVector(this.getDataManager().xuLocal + this.getDataManager().xuNonLocal);
   
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if ((int) node.getNodeValuesObject(Node.RANK) == this.dataManager.rank) {
        if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
              pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                  pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
            }
          }      
        }
      }
        
    }
    return (pr);
  }

  @Override
  public void setNu(IVector ru) {
    Node node;
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, ru.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1));
        } else if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C) && node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i) != 0) {
          double force = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i) * node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i);
          node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, -force);
        } else {
          node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, 0.0);
        }
      }
    }
  }

  @Override
  public IVector getNu() {
    if (this.getSizeOfXp() == 0) {
      IVector pr0 = new IVector(1);
      pr0.zero();
      return pr0;
    }
    IVector pr = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            pr.setElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1,
                pr.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return (pr);
  }

  @Override
  public IVector getE() {
    IVector e = new IVector(this.getSizeOfX());
    e.zero();
    IVector ep = this.getEp();
    for (int i = 0; i < ep.getSize(); i++) {
      e.setElement(i, ep.getElement(i));
    }
    IVector eu = this.getEu();
    int cont = 0;
    for (int i = ep.getSize(); i < e.getSize(); i++) {
      e.setElement(i, eu.getElement(cont));
      cont++;
    }
    return (e);
  }

  @Override
  public IVector getEp() {
    IVector efv = new IVector(this.getDataManager().xuLocal + this.getDataManager().xuNonLocal);
    
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();   
      int[] redEquations = this.getElementEquations(element);
      boolean[] localEquations = this.readLocalEquations(element);
      IVector e = element.getE();
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0 && localEquations[i]) {
          efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
        }
      }
    }
    return (efv);
  }

  @Override
  public IVector getEu() {
    if (this.getSizeOfXp() == 0) {
      IVector refv0 = new IVector(1);
      refv0.zero();
      return refv0;
    }
    IVector refv = new IVector(this.getSizeOfXp());
    refv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IVector e = element.getE();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < e.getSize(); i++) {
        int a = redEquations[i];
        if (a < 0) {
          refv.setElement((-a) - 1, refv.getElement((-a) - 1) + e.getElement(i));
        }
      }
    }
    return (refv);
  }

  @Override
  public IVector getFp() throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      IVector efvLocal = element.getF();
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + efvLocal.getElement(i));
        }
      }
    }
    return (efv);
  }

  @Override
  public IMatrix getIncrementalCpu() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b > 0) {
            k.setElement(-a - 1, b - 1, k.getElement(-a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }

    return (k);
  }

  @Override
  public IMatrix getIncrementalCup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, -b - 1, k.getElement(a - 1, -b - 1) + c.getElement(i, j));
          }
        }
      }
    }

    return (k);
  }

  @Override
  public IMatrix getIncrementalCpp() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b < 0) {
            k.setElement(-a - 1, -b - 1, k.getElement(-a - 1, -b - 1) + c.getElement(i, j));
          }
        }
      }
    }

    return (k);
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IMatrix getTotalCpu() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b > 0) {
            k.setElement(-a - 1, b - 1, k.getElement(-a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }

    return (k);
  }

  @Override
  public IMatrix getTotalCup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, -b - 1, k.getElement(a - 1, -b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getTotalCpp() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b < 0) {
            k.setElement(-a - 1, -b - 1, k.getElement(-a - 1, -b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public void numberEquations() {

    /*
     * The method has been modified in order to allow the use of Multi Freedom Constraints with the master-slave method.
     * Limitations: <ul> <li>The method is here limited to linear and homogenoeous constraints of the kind U2x=U4x,
     * U3y=U10y etc.; <li>No external restraint is assigned to the slave dofs; <li>???? Works only (at the moment) for
     * quasi-static analisys, where only the matrix C is assembled </ul> The vector X of nodal values is decomposed as U
     * = (Uc Um Us Up), where Uc are unconstrained dofs, Um master dofs, Us slave dofs, and Up constrained (prescribed)
     * dofs, with the following expression for the system equation <br> <br> | Kcc Kcm Kcs Kcp | |Uc| |Fc| <br> | Kmc
     * Kmm Kms Kmp | |Um| = |Fm| <br> | Ksc Ksm Kss Ksp | |Us| |Fs| <br> | Kpc Kpm Kps Kpp | |Up| |Fu| <br> Eliminating
     * the slave dofs, the system is expressed as <br> <br> |Kuu Kup | |Uu| = |Fp| <br> |Kpu Kpp | |Up| |Fu| <br> or
     */
    this.initEquations();

    for(int k = 0; k < this.rankNodeList.size(); k++) {
      ArrayList<Node> listNodes = this.rankNodeList.get(k);
      for (Node node: listNodes) {
     // Loop over the dofs of each node
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          // Unconstrained dof
          if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
            /*
             * Check if the dof is slave. If so, it is not numbered. Its number is assigned outside the first loop over
             * the nodes, when all the other dofs have already been defined.
             */
            // TODO slave dofs are assumed to be externally unconstrained
            if (!node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF) || node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i).equals("false")) { // No master-slave
              this.setSizeOfXu(this.getSizeOfXu() + 1);
              node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
              this.setSizeOfX(this.getSizeOfX() + 1);
            }
            // Constrained dof
          } else {
            this.setSizeOfXp(this.getSizeOfXp() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
            this.setSizeOfX(this.getSizeOfX() + 1);
          }
        }
      }
    }

//    /*
//     * Slave dofs numbering. To each slave dof, the number of the correspondent master dof is assigned
//     */
//   for (Node node: )
//      node = listNodes.get(k);
//      // Loop over the dofs of the selected node
//      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
//        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) == 0 && node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)) {
//          String masterLabel = node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i);
//          int masterEq = this.getModel().getNode(masterLabel).getNodeValues(Node.EQUATIONS).getIntPointValue(i);
//          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, masterEq);
//        }
//      }
//    }
  }
  
  public void numberEquationsParallel() {
    IntPointValues newEquations;
    IntPointValues oldEquations;
    int rankOwner;
    int eq;
    this.dataManager.xuLocal = 0;
    this.dataManager.xuNonLocal = 0;
    this.dataManager.sizeOfXu = 0;
    
    //Initializing Elements
    for (Element e: this.dataManager.getElementList()) {
      e.init();
    }

    //Renumbering Nodes
    for(Node n : this.dataManager.getNodeList()) {
      newEquations = new IntPointValues();
      oldEquations = (IntPointValues) n.getNodeValues("OLD_EQUATIONS");
      rankOwner = (int) n.getNodeValuesObject("RANK");
      for (int i = 0; i < n.getNumberOfDegreesOfFreedom(); i++) {
        eq = oldEquations.getIntPointValue(i);
        if (eq > 0 && rankOwner == this.dataManager.rank) {
          newEquations.addPointValue(++this.sizeOfXu);
          this.dataManager.xuLocal++;
        } else if (eq > 0 && rankOwner != this.dataManager.rank) {
          newEquations.addPointValue(++this.sizeOfXu);
          this.dataManager.xuNonLocal++;
        } else {
          newEquations.addPointValue(--this.sizeOfXp);
        }
      }
      n.setNodeValues(Node.EQUATIONS, newEquations); 
    }
    this.dataManager.mapEquations(this.dataManager.rank);
  }

  @Override
  public void numberEquations(Node node) {
    this.setSizeOfXu(0);
    for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
      if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
        this.setSizeOfXu(this.getSizeOfXu() + 1);
        node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
      } else {
        this.setSizeOfXp(this.getSizeOfXp() + 1);
        node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
      }
    }
  }

  @Override
  public void numberEquations(ArrayList<Node> nodesList) {
    initEquations();
    Node node;
    ListIterator<Node> nodes = nodesList.listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
          this.setSizeOfXu(this.getSizeOfXu() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
        } else {
          this.setSizeOfXp(this.getSizeOfXp() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
        }
      }
    }

    ListIterator<Node> nodesModel = femmodel.getNodesList().listIterator();
    while (nodesModel.hasNext()) {
      node = nodesModel.next();
      if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(0) == 0) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
            this.setSizeOfXu(this.getSizeOfXu() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
          } else {
            this.setSizeOfXp(this.getSizeOfXp() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
          }
        }
      }
    }
  }

  @Override
  public void initEquations() {
    this.setSizeOfX(0);
    this.setSizeOfXu(0);
    this.setSizeOfXp(0);
    Node node;
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      IntPointValues ipv = new IntPointValues();
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        ipv.addPointValue(0);
      }
      node.setNodeValues(Node.EQUATIONS, ipv);
    }
  }
  
  private int[] callMetis(int cores) {
    System.setProperty("java.library.path", "/home/gabriela/git/insane/br.ufmg.dees.insane.util/src/resources/br/ufmg/dees/insane/util/libies_linux");
    System.out.println(System.getProperty("java.library.path"));
    int i = 0;
    int nElm = femmodel.getElementsList().size();
    int[] eptr = new int[nElm];
    ArrayList<Integer> eincList = new ArrayList<Integer>();  
    Iterator<Element> iterElm = this.femmodel.getElementsList().iterator();
    while (iterElm.hasNext()) {
      eptr[i] = eincList.size();
      Element e = iterElm.next();
      Iterator<ElementNode> iterNode = e.getIncidence().iterator();
      while (iterNode.hasNext()) {
        ElementNode n = iterNode.next();
        eincList.add(Integer.parseInt(n.getLabel()));
      }
      i++;
    }
    int[] einc = new int[eincList.size()];
    einc = eincList.stream().mapToInt(j -> j).toArray();
   
    int status;
    int[] epart = new int[femmodel.getElementsList().size()];
    int[] npart = new int[femmodel.getNodesList().size()];
    int[] nn = {femmodel.getNodesList().size()};
   
    System.out.println("*** Loading default x64 Metis class ***");
    System.loadLibrary("MetisJni");
    
    status = MetisJni.partMeshDual(eptr, einc, nn, epart, npart, cores);
    
    return npart;
  }

  @Override
  public void init() {
    int cores = Runtime.getRuntime().availableProcessors();
    int[] npart = this.callMetis(cores);
    this.readRankNodes(npart, cores);
    this.readRankElements();
    this.numberEquations();
    
    try {
      this.dataManager.writeData(this.femmodel, this.rankNodeList, this.rankElementList, this.sizeOfXu);
      this.dataManager.readData(this.dataManager.getData().get(1));
    } catch (IOException e) {
      e.printStackTrace();
    }    
  }  

  @Override
  public void init(Node node) {
    this.femmodel.init();
    this.numberEquations(node);
    this.initLoading();
  }

  @Override
  public void init(ArrayList<Node> nodesList) {
    this.femmodel.init();
    this.numberEquations(nodesList);
    this.initLoading();
  }

  @Override
  public void update() throws Exception {
    this.femmodel.update();
  }

  @Override
  public void clean() {
    this.femmodel.clean();
  }

  /**
   * Numbers the equations of an Element.
   * 
   * <p><b><i>Method numberNodeEquations() must have been previously called.</i></b>
   * 
   * <p>Positive numbers are related to possible displacements.<br>
   * Negative numbers are related to restraints to that displacement.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
   * @see #numberNodeEquations
   * @param e The element
   * @return The element's equations
   */
  protected int[] getElementEquations(Element e) {
    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      int nDof = node.getDofLables().getSize();
      for (int j = 0; j < nDof; j++) {
        if (nDof == this.getModel().getGlobalAnalysisModel().getNumberOfDof(1)) {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
        } else {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
        }
      }
      i += nDof;
    }
    return equations;
  }
  
  private boolean[] readLocalEquations(Element e) {
    boolean[] localEquations = new boolean[e.getNumberOfDegreesOfFreedom()];
    int i = 0;
    ElementNode node;
    int nodeRank;
    int nDof;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    while(nodes.hasNext()) {
      node = nodes.next();
      nodeRank = (int) node.getNode().getNodeValuesObject("RANK");
      nDof = node.getDofLables().getSize();
      for (int j = 0; j < nDof; j++) {
        if(nodeRank == this.dataManager.rank) {
          localEquations[i] = true;
        } else {
          localEquations[i] = false;
        }
        i++;
      }
    }
    return localEquations;
  }

  @Override
  public void addLoading(LoadCombination lc) {
    this.addLoading(lc, 0.0);
  }

  @Override
  public void addLoading(LoadCombination lc, double time) {
    this.initLoading();
    Iterator<LoadCase> iterator = lc.getLoadCasesList().iterator();
    while (iterator.hasNext()) {
      LoadCase lcase = iterator.next();
      // Setting nodal loads
      HashMap<Node, PointValues> lmap = this.dataManager.getLoading(lcase.getLabel()).getNodalValues();
      Set<Node> keys = lmap.keySet();
      Iterator<Node> iter = keys.iterator();
      while (iter.hasNext()) {
        Node node = iter.next();
        DoublePointValues dpv = new DoublePointValues((DoublePointValues) lmap.get(node));
        dpv.scale(lcase.getValue(time));
        node.addNodeValues(Node.DUAL_VARIABLE, dpv);
      }
      // Setting initial equivalent nodal loads
      ArrayList<InitialEquivalentNodalLoad> iniEqList = this.dataManager.getLoading(lcase.getLabel()).getIniEqNodalLoad();
      Iterator<InitialEquivalentNodalLoad> iniEqIter = iniEqList.iterator();
      while (iniEqIter.hasNext()) {
        InitialEquivalentNodalLoad ienl = iniEqIter.next();
        Element elm = ienl.getElement();
        ElementNode elmNode = elm.getNode(ienl.getNodeLabel());
        DoublePointValues dpv = new DoublePointValues(ienl.getLoads());
        dpv.scale(lcase.getValue(time));
        elmNode.getElementNodeValues().put(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE, dpv);
      }
      // Setting element point loads
      HashMap<Element, ArrayList<PointLoad>> plmap = this.dataManager.getLoading(lcase.getLabel()).getElmPointLoads();
      Set<Element> elmKeys = plmap.keySet();
      Iterator<Element> elmIter = elmKeys.iterator();
      while (elmIter.hasNext()) {
        Element elm = elmIter.next();
        ArrayList<PointLoad> plList = plmap.get(elm);
        ListIterator<PointLoad> plIter = plList.listIterator();
        while (plIter.hasNext()) {
          PointLoad pl = new PointLoad(plIter.next());
          pl.scale(lcase.getValue(time));
        }
        elm.getElementValues().put(Element.POINT_DUAL_VARIABLE, plList);
      }
      // Setting element line loads
      HashMap<Element, ArrayList<ElementLoad>> elmap = this.dataManager.getLoading(lcase.getLabel()).getElmLineLoads();
      Set<Element> elmLineKeys = elmap.keySet();
      Iterator<Element> elmLineIter = elmLineKeys.iterator();
      while (elmLineIter.hasNext()) {
        Element elm = elmLineIter.next();
        ArrayList<ElementLoad> elList = elmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementLineLoad el = new ElementLineLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elLineList.add(el);
        }
        elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
      }
      // Setting element area loads
      HashMap<Element, ArrayList<ElementLoad>> eamap = this.dataManager.getLoading(lcase.getLabel()).getElmAreaLoads();
      Set<Element> elmAreaKeys = eamap.keySet();
      Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
      while (elmAreaIter.hasNext()) {
        Element elm = elmAreaIter.next();
        ArrayList<ElementLoad> elList = eamap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elAreaList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementAreaLoad el = new ElementAreaLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elAreaList.add(el);
        }
        elm.getElementValues().put(Element.AREA_DUAL_VARIABLE, elAreaList);
      }
      // Setting element volume loads
      HashMap<Element, ArrayList<ElementLoad>> evmap = this.dataManager.getLoading(lcase.getLabel()).getElmVolumeLoads();
      Set<Element> elmVolumeKeys = evmap.keySet();
      Iterator<Element> elmVolumeIter = elmVolumeKeys.iterator();
      while (elmVolumeIter.hasNext()) {
        Element elm = elmVolumeIter.next();
        ArrayList<ElementLoad> elList = evmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elVolumeList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementVolumeLoad el = new ElementVolumeLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elVolumeList.add(el);
        }
        elm.getElementValues().put(Element.VOLUME_DUAL_VARIABLE, elVolumeList);
      }

      // Setting element line initial internal variable loads
      HashMap<Element, ArrayList<ElementLoad>> eliivlmap = this.dataManager.getLoading(lcase.getLabel()).getElmLineIniIntVarLoads();
      Set<Element> elmLineIniIntVarKeys = eliivlmap.keySet();
      Iterator<Element> elmLineIniIntVarIter = elmLineIniIntVarKeys.iterator();
      while (elmLineIniIntVarIter.hasNext()) {
        Element elm = elmLineIniIntVarIter.next();
        ArrayList<ElementLoad> elList = eliivlmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elLineIniIntVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementLineInitialStrainLoad el = new ElementLineInitialStrainLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elLineIniIntVarList.add(el);
        }
        elm.getElementValues().put(Element.LINE_INITIAL_INTERNAL_VARIABLE, elLineIniIntVarList);
      }

      // Setting element area initial internal variable loads
      HashMap<Element, ArrayList<ElementLoad>> eaiivlmap = this.dataManager.getLoading(lcase.getLabel()).getElmAreaIniIntVarLoads();
      Set<Element> elmAreaIniIntVarKeys = eaiivlmap.keySet();
      Iterator<Element> elmAreaIniIntVarIter = elmAreaIniIntVarKeys.iterator();
      while (elmAreaIniIntVarIter.hasNext()) {
        Element elm = elmAreaIniIntVarIter.next();
        ArrayList<ElementLoad> elList = eaiivlmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elAreaIniIntVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementAreaInitialStrainLoad el = new ElementAreaInitialStrainLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elAreaIniIntVarList.add(el);
        }
        elm.getElementValues().put(Element.AREA_INITIAL_INTERNAL_VARIABLE, elAreaIniIntVarList);
      }

      // Setting element line initial internal variable loads
      HashMap<Element, ArrayList<ElementLoad>> eviivlmap = this.dataManager.getLoading(lcase.getLabel()).getElmVolumeIniIntVarLoads();
      Set<Element> elmVolumeIniIntVarKeys = eviivlmap.keySet();
      Iterator<Element> elmVolumeIniIntVarIter = elmVolumeIniIntVarKeys.iterator();
      while (elmVolumeIniIntVarIter.hasNext()) {
        Element elm = elmVolumeIniIntVarIter.next();
        ArrayList<ElementLoad> elList = eviivlmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elVolumeIniIntVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementVolumeInitialStrainLoad el = new ElementVolumeInitialStrainLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elVolumeIniIntVarList.add(el);
        }
        elm.getElementValues().put(Element.VOLUME_INITIAL_INTERNAL_VARIABLE, elVolumeIniIntVarList);
      }

      // Setting line element temperature variation loads
      HashMap<Element, ArrayList<ElementLoad>> eltvmap = this.dataManager.getLoading(lcase.getLabel()).getElmLineTempVarLoads();
      Set<Element> elmLineTempVarKeys = eltvmap.keySet();
      Iterator<Element> elmLineTempVarIter = elmLineTempVarKeys.iterator();
      while (elmLineTempVarIter.hasNext()) {
        Element elm = elmLineTempVarIter.next();
        ArrayList<ElementLoad> elList = eltvmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elLineTempVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementLineTemperatureVariationLoad el = new ElementLineTemperatureVariationLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elLineTempVarList.add(el);
        }
        elm.getElementValues().put(Element.LINE_TEMPERATURE_VARIATION, elLineTempVarList);
      }

      // Setting area element temperature variation loads
      HashMap<Element, ArrayList<ElementLoad>> eatvmap = this.dataManager.getLoading(lcase.getLabel()).getElmAreaTempVarLoads();
      Set<Element> elmAreaTempVarKeys = eatvmap.keySet();
      Iterator<Element> elmAreaTempVarIter = elmAreaTempVarKeys.iterator();
      while (elmAreaTempVarIter.hasNext()) {
        Element elm = elmAreaTempVarIter.next();
        ArrayList<ElementLoad> elList = eatvmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elAreaTempVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementAreaTemperatureVariationLoad el = new ElementAreaTemperatureVariationLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elAreaTempVarList.add(el);
        }
        elm.getElementValues().put(Element.AREA_TEMPERATURE_VARIATION, elAreaTempVarList);
      }

      // Setting volume element temperature variation loads
      HashMap<Element, ArrayList<ElementLoad>> evtvmap = this.dataManager.getLoading(lcase.getLabel()).getElmVolumeTempVarLoads();
      Set<Element> elmVolumeTempVarKeys = evtvmap.keySet();
      Iterator<Element> elmVolumeTempVarIter = elmVolumeTempVarKeys.iterator();
      while (elmVolumeTempVarIter.hasNext()) {
        Element elm = elmVolumeTempVarIter.next();
        ArrayList<ElementLoad> elList = evtvmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elVolumeTempVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementVolumeTemperatureVariationLoad el = new ElementVolumeTemperatureVariationLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elVolumeTempVarList.add(el);
        }
        elm.getElementValues().put(Element.VOLUME_TEMPERATURE_VARIATION, elVolumeTempVarList);
      }

      // Setting thermal loads
      HashMap<Element, DoublePointValues> tlmap = this.dataManager.getLoading(lcase.getLabel()).getThermalLoads();
      Set<Element> tlKeys = tlmap.keySet();
      Iterator<Element> tlIter = tlKeys.iterator();
      while (tlIter.hasNext()) {
        Element elm = tlIter.next();
        DoublePointValues dpv = new DoublePointValues(tlmap.get(elm));
        dpv.scale(lcase.getValue(time));
        elm.getElementValues().put(Element.TEMPERATURE_VARIATION, dpv);
      }

    }
  }

  @Override
  public void setLoading(LoadCase lcase) {
    this.setLoading(lcase, 0.0);
  }

  @Override
  public void setLoading(LoadCase lcase, double time) {
    this.initLoading();
    // Setting nodal loads
    HashMap<Node, PointValues> lmap = this.getModel().getLoading(lcase.getLabel()).getNodalValues();
    Set<Node> keys = lmap.keySet();
    Iterator<Node> iter = keys.iterator();
    while (iter.hasNext()) {
      Node node = iter.next();
      DoublePointValues dpv = new DoublePointValues((DoublePointValues) lmap.get(node));
      dpv.scale(lcase.getValue(time));
      node.initNodeValues(Node.DUAL_VARIABLE, dpv);
    }
    // Setting initial equivalent nodal loads
    ArrayList<InitialEquivalentNodalLoad> iniEqList = this.getModel().getLoading(lcase.getLabel()).getIniEqNodalLoad();
    Iterator<InitialEquivalentNodalLoad> iniEqIter = iniEqList.iterator();
    while (iniEqIter.hasNext()) {
      InitialEquivalentNodalLoad ienl = iniEqIter.next();
      Element elm = ienl.getElement();
      ElementNode elmNode = elm.getNode(ienl.getNodeLabel());
      DoublePointValues dpv = new DoublePointValues(ienl.getLoads());
      dpv.scale(lcase.getValue(time));
      elmNode.getElementNodeValues().put(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE, dpv);
    }
    // Setting element point loads
    HashMap<Element, ArrayList<PointLoad>> plmap = this.getModel().getLoading(lcase.getLabel()).getElmPointLoads();
    Set<Element> elmKeys = plmap.keySet();
    Iterator<Element> elmIter = elmKeys.iterator();
    while (elmIter.hasNext()) {
      Element elm = elmIter.next();
      ArrayList<PointLoad> plList = plmap.get(elm);
      ListIterator<PointLoad> plIter = plList.listIterator();
      while (plIter.hasNext()) {
        PointLoad pl = new PointLoad(plIter.next());
        pl.scale(lcase.getValue(time));
      }
      elm.getElementValues().put(Element.POINT_DUAL_VARIABLE, plList);
    }
    // Setting element line loads
    HashMap<Element, ArrayList<ElementLoad>> elmap = this.getModel().getLoading(lcase.getLabel()).getElmLineLoads();
    Set<Element> elmLineKeys = elmap.keySet();
    Iterator<Element> elmLineIter = elmLineKeys.iterator();
    while (elmLineIter.hasNext()) {
      Element elm = elmLineIter.next();
      ArrayList<ElementLoad> elList = elmap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementLineLoad el = new ElementLineLoad(elIter.next());
        // el.setShape(this.getLineLoadFunction(el.getNumberOfLoads()));
        el.scale(lcase.getValue(time));
        elLineList.add(el);
      }
      elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
    }
    // Setting element area loads
    HashMap<Element, ArrayList<ElementLoad>> eamap = this.getModel().getLoading(lcase.getLabel()).getElmAreaLoads();
    Set<Element> elmAreaKeys = eamap.keySet();
    Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
    while (elmAreaIter.hasNext()) {
      Element elm = elmAreaIter.next();
      ArrayList<ElementLoad> elList = eamap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elAreaList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementAreaLoad el = new ElementAreaLoad(elIter.next());
        // el.setShape(this.getAreaLoadFunction(el.getNumberOfLoads()));
        el.scale(lcase.getValue(time));
        elAreaList.add(el);
      }
      elm.getElementValues().put(Element.AREA_DUAL_VARIABLE, elAreaList);
    }
    // Setting element volume loads
    HashMap<Element, ArrayList<ElementLoad>> evmap = this.getModel().getLoading(lcase.getLabel()).getElmVolumeLoads();
    Set<Element> elmVolumeKeys = evmap.keySet();
    Iterator<Element> elmVolumeIter = elmVolumeKeys.iterator();
    while (elmVolumeIter.hasNext()) {
      Element elm = elmVolumeIter.next();
      ArrayList<ElementLoad> elList = evmap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elVolumeList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementVolumeLoad el = new ElementVolumeLoad(elIter.next());
        // el.setShape(this.getVolumeLoadFunction(el.getNumberOfLoads()));
        el.scale(lcase.getValue(time));
        elVolumeList.add(el);
      }
      elm.getElementValues().put(Element.VOLUME_DUAL_VARIABLE, elVolumeList);
    }

    // Setting line element initial internal variable loads
    HashMap<Element, ArrayList<ElementLoad>> eliivlmap = this.getModel().getLoading(lcase.getLabel()).getElmLineIniIntVarLoads();
    Set<Element> elmLineIniIntVarKeys = eliivlmap.keySet();
    Iterator<Element> elmLineIniIntVarIter = elmLineIniIntVarKeys.iterator();
    while (elmLineIniIntVarIter.hasNext()) {
      Element elm = elmLineIniIntVarIter.next();
      ArrayList<ElementLoad> elList = eliivlmap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elLineIniIntVarList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementLineInitialStrainLoad el = new ElementLineInitialStrainLoad(elIter.next());
        el.scale(lcase.getValue(time));
        elLineIniIntVarList.add(el);
      }
      elm.getElementValues().put(Element.LINE_INITIAL_INTERNAL_VARIABLE, elLineIniIntVarList);
    }

    // Setting area element initial internal variable loads
    HashMap<Element, ArrayList<ElementLoad>> eaiivlmap = this.getModel().getLoading(lcase.getLabel()).getElmAreaIniIntVarLoads();
    Set<Element> elmAreaIniIntVarKeys = eaiivlmap.keySet();
    Iterator<Element> elmAreaIniIntVarIter = elmAreaIniIntVarKeys.iterator();
    while (elmAreaIniIntVarIter.hasNext()) {
      Element elm = elmAreaIniIntVarIter.next();
      ArrayList<ElementLoad> elList = eaiivlmap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elAreaIniIntVarList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementAreaInitialStrainLoad el = new ElementAreaInitialStrainLoad(elIter.next());
        el.scale(lcase.getValue(time));
        elAreaIniIntVarList.add(el);
      }
      elm.getElementValues().put(Element.AREA_INITIAL_INTERNAL_VARIABLE, elAreaIniIntVarList);
    }

    // Setting volume element initial internal variable loads
    HashMap<Element, ArrayList<ElementLoad>> eviivlmap = this.getModel().getLoading(lcase.getLabel()).getElmVolumeIniIntVarLoads();
    Set<Element> elmVolumeIniIntVarKeys = eviivlmap.keySet();
    Iterator<Element> elmVolumeIniIntVarIter = elmVolumeIniIntVarKeys.iterator();
    while (elmVolumeIniIntVarIter.hasNext()) {
      Element elm = elmVolumeIniIntVarIter.next();
      ArrayList<ElementLoad> elList = eviivlmap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elVolumeIniIntVarList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementVolumeInitialStrainLoad el = new ElementVolumeInitialStrainLoad(elIter.next());
        el.scale(lcase.getValue(time));
        elVolumeIniIntVarList.add(el);
      }
      elm.getElementValues().put(Element.VOLUME_INITIAL_INTERNAL_VARIABLE, elVolumeIniIntVarList);
    }

    // Setting element line temperature variation loads
    HashMap<Element, ArrayList<ElementLoad>> eltvmap = this.getModel().getLoading(lcase.getLabel()).getElmLineTempVarLoads();
    Set<Element> elmLineTempVarKeys = eltvmap.keySet();
    Iterator<Element> elmLineTempVarIter = elmLineTempVarKeys.iterator();
    while (elmLineTempVarIter.hasNext()) {
      Element elm = elmLineTempVarIter.next();
      ArrayList<ElementLoad> elList = eltvmap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elLineTempVarList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementLineTemperatureVariationLoad el = new ElementLineTemperatureVariationLoad(elIter.next());
        el.scale(lcase.getValue(time));
        elLineTempVarList.add(el);
      }
      elm.getElementValues().put(Element.LINE_TEMPERATURE_VARIATION, elLineTempVarList);
    }

    // Setting element area temperature variation loads
    HashMap<Element, ArrayList<ElementLoad>> eatvmap = this.getModel().getLoading(lcase.getLabel()).getElmAreaTempVarLoads();
    Set<Element> elmAreaTempVarKeys = eatvmap.keySet();
    Iterator<Element> elmAreaTempVarIter = elmAreaTempVarKeys.iterator();
    while (elmAreaTempVarIter.hasNext()) {
      Element elm = elmAreaTempVarIter.next();
      ArrayList<ElementLoad> elList = eatvmap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elAreaTempVarList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementAreaTemperatureVariationLoad el = new ElementAreaTemperatureVariationLoad(elIter.next());
        el.scale(lcase.getValue(time));
        elAreaTempVarList.add(el);
      }
      elm.getElementValues().put(Element.AREA_TEMPERATURE_VARIATION, elAreaTempVarList);
    }

    // Setting element volume temperature variation loads
    HashMap<Element, ArrayList<ElementLoad>> evtvmap = this.getModel().getLoading(lcase.getLabel()).getElmVolumeTempVarLoads();
    Set<Element> elmVolumeTempVarKeys = evtvmap.keySet();
    Iterator<Element> elmVolumeTempVarIter = elmVolumeTempVarKeys.iterator();
    while (elmVolumeTempVarIter.hasNext()) {
      Element elm = elmVolumeTempVarIter.next();
      ArrayList<ElementLoad> elList = evtvmap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elVolumeTempVarList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementVolumeTemperatureVariationLoad el = new ElementVolumeTemperatureVariationLoad(elIter.next());
        el.scale(lcase.getValue(time));
        elVolumeTempVarList.add(el);
      }
      elm.getElementValues().put(Element.VOLUME_TEMPERATURE_VARIATION, elVolumeTempVarList);
    }

    // Setting thermal loads
    HashMap<Element, DoublePointValues> tlmap = this.getModel().getLoading(lcase.getLabel()).getThermalLoads();
    Set<Element> tlKeys = tlmap.keySet();
    Iterator<Element> tlIter = tlKeys.iterator();
    while (tlIter.hasNext()) {
      Element elm = tlIter.next();
      DoublePointValues dpv = new DoublePointValues(tlmap.get(elm));
      dpv.scale(lcase.getValue(time));
      elm.getElementValues().put(Element.TEMPERATURE_VARIATION, dpv);
    }

  }

  @Override
  public void initLoading() {
    for (Node node : this.dataManager.getNodeList()) {
      DoublePointValues dualVar = new DoublePointValues();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        dualVar.addPointValue(0.0);
      }
      node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
    }
    for(Element elm : this.dataManager.getElementList()) {
      elm.getElementValues().remove(Element.POINT_DUAL_VARIABLE);
      elm.getElementValues().remove(Element.LINE_DUAL_VARIABLE);
      elm.getElementValues().remove(Element.AREA_DUAL_VARIABLE);
      elm.getElementValues().remove(Element.VOLUME_DUAL_VARIABLE);
      elm.getElementValues().remove(Element.LINE_INITIAL_INTERNAL_VARIABLE);
      elm.getElementValues().remove(Element.AREA_INITIAL_INTERNAL_VARIABLE);
      elm.getElementValues().remove(Element.VOLUME_INITIAL_INTERNAL_VARIABLE);
      elm.getElementValues().remove(Element.LINE_TEMPERATURE_VARIATION);
      elm.getElementValues().remove(Element.AREA_TEMPERATURE_VARIATION);
      elm.getElementValues().remove(Element.VOLUME_TEMPERATURE_VARIATION);
      elm.getElementValues().remove(Element.TEMPERATURE_VARIATION);
      Iterator<ElementNode> iteratorElmNode = elm.getIncidence().iterator();
      while (iteratorElmNode.hasNext()) {
        ElementNode elmNode = iteratorElmNode.next();
        elmNode.getElementNodeValues().remove(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE);
      }
    }
  }

  @Override
  public void assignInitialState() {
    Iterator<Node> iteratorNode = this.getModel().getNodesList().iterator();
    while (iteratorNode.hasNext()) {
      Node node = iteratorNode.next();
      node.assignInitialState();
    }
    Iterator<Element> iteratorElm = this.getModel().getElementsList().iterator();
    while (iteratorElm.hasNext()) {
      Element elm = iteratorElm.next();
      elm.assignInitialState();
    }
  }

  /**
   * Returns the Cup*Xp of this Assembler FemModel.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service -
   *           substitution of system.exit)
   */
  protected IVector getCupXp() throws Exception {
    IMatrix cup = this.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, this.getXp());
    fed.negate();
    return (fed);
  }

  @Override
  public IVector setProportionalLoad() throws Exception {
    return this.setProportionalLoad(0.0);
  }

  @Override
  public IVector setProportionalLoad(double time) throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    LoadCombination lcomb = this.getModel().getLoadCombinationsList().get(0);
    Iterator<LoadCase> ite = lcomb.getLoadCasesList().iterator();
    while (ite.hasNext()) {
      LoadCase lcase = ite.next();
      if (lcase.isIncremental()) {
        this.setLoading(lcase, time);
        efv = this.getEp();
        IVector aux = new IVector(this.getSizeOfXu());
        aux.sub(this.getNp(), this.getCupXp());
        efv.add(aux);
      }
    }
    return efv;
  }

  @Override
  public IVector setConstantLoad() throws Exception {
    return this.setConstantLoad(0.0);
  }

  @Override
  public IVector setConstantLoad(double time) throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    LoadCombination lcomb = this.getModel().getLoadCombinationsList().get(0);
    Iterator<LoadCase> ite = lcomb.getLoadCasesList().iterator();
    while (ite.hasNext()) {
      LoadCase lcase = ite.next();
      if (!lcase.isIncremental()) {
        this.setLoading(lcase, time);
        efv = this.getEp();
        IVector aux = new IVector(this.getSizeOfXu());
        aux.sub(this.getNp(), this.getCupXp());
        efv.add(aux);
      }
    }
    return efv;
  }

  @Override
  public IMatrix getA() throws Exception {
    IMatrix a = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix auu = this.getAuu();
    for (int i = 0; i < auu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < auu.getNumCol(); j++) {
        a.setElement(row, col, auu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix aup = this.getAup();
    row = 0;
    for (int i = 0; i < aup.getNumRow(); i++) {
      col = auu.getNumCol() - 1;
      for (int j = 0; j < aup.getNumCol(); j++) {
        a.setElement(row, col, aup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix apu = this.getApu();
    for (int i = 0; i < apu.getNumRow(); i++) {
      col = 0;
      row = auu.getNumRow() - 1;
      for (int j = 0; j < apu.getNumCol(); j++) {
        a.setElement(row, col, apu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix app = this.getApp();
    for (int i = 0; i < app.getNumRow(); i++) {
      row = auu.getNumRow() - 1;
      col = auu.getNumCol() - 1;
      for (int j = 0; j < app.getNumCol(); j++) {
        a.setElement(row, col, app.getElement(i, j));
        col++;
      }
      row++;
    }
    return (a);
  }

  @Override
  public IMatrix getApp() throws Exception {
    IMatrix mat = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix elmA = element.getA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b < 0) {
            mat.setElement((-a) - 1, (-b) - 1, mat.getElement((-a) - 1, (-b) - 1) + elmA.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal mass to model's damping matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    int pos = 0;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            mat.setElement(pos, pos, mat.getElement(pos, pos) + node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i));
            pos++;
          }
        }
      }
    }

    return (mat);
  }

  @Override
  public IMatrix getApu() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b > 0) {
            k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getAup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getAuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal mass to model's mass matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IMatrix getB() throws Exception {
    IMatrix b = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix buu = this.getBuu();
    for (int i = 0; i < buu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < buu.getNumCol(); j++) {
        b.setElement(row, col, buu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix bup = this.getBup();
    row = 0;
    for (int i = 0; i < bup.getNumRow(); i++) {
      col = buu.getNumCol() - 1;
      for (int j = 0; j < bup.getNumCol(); j++) {
        b.setElement(row, col, bup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix bpu = this.getBpu();
    for (int i = 0; i < bpu.getNumRow(); i++) {
      col = 0;
      row = buu.getNumRow() - 1;
      for (int j = 0; j < bpu.getNumCol(); j++) {
        b.setElement(row, col, bpu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix bpp = this.getBpp();
    for (int i = 0; i < bpp.getNumRow(); i++) {
      row = buu.getNumRow() - 1;
      col = buu.getNumCol() - 1;
      for (int j = 0; j < bpp.getNumCol(); j++) {
        b.setElement(row, col, bpp.getElement(i, j));
        col++;
      }
      row++;
    }
    return (b);
  }

  @Override
  public IMatrix getBpp() throws Exception {
    IMatrix mat = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix elmB = element.getB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b < 0) {
            mat.setElement((-a) - 1, (-b) - 1, mat.getElement((-a) - 1, (-b) - 1) + elmB.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal damping to model's damping matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    int pos = 0;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            mat.setElement(pos, pos, mat.getElement(pos, pos) + node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i));
            pos++;
          }
        }
      }
    }
    return (mat);
  }

  @Override
  public IMatrix getBpu() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b > 0) {
            k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getBup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getBuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal damping to model's damping matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IVector getDerivedX() {
    IVector aux = new IVector(this.getSizeOfX());
    aux.zero();
    int cont = 0;
    IVector xu = this.getDerivedXu();
    for (int i = 0; i < this.getSizeOfXu(); i++) {
      aux.setElement(cont, xu.getElement(i));
      cont++;
    }
    IVector xp = this.getDerivedXp();
    for (int i = 0; i < this.getSizeOfXp(); i++) {
      aux.setElement(cont, xp.getElement(i));
      cont++;
    }
    return (aux);
  }

  @Override
  public IVector getDerivedXp() {
    IVector pdv = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      // Storing nodes' equivalent DualVariable vector to model's prescribed X
      // vector
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (a < 0) {
          if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
            pdv.setElement(-a - 1, node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i));
          } else {
            pdv.setElement(-a - 1, 0.0);
          }
        }
      }
    }
    return (pdv);
  }

  @Override
  public IVector getDerivedXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            aux.setElement(j, node.getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue(i));
            j++;
          }
        }
      }
    }
    return (aux);
  }

  @Override
  public IVector getSecondDerivedX() {
    IVector aux = new IVector(this.getSizeOfX());
    aux.zero();

    int cont = 0;

    IVector xu = this.getSecondDerivedXu();
    for (int i = 0; i < this.getSizeOfXu(); i++) {
      aux.setElement(cont, xu.getElement(i));
      cont++;
    }

    IVector xp = this.getSecondDerivedXp();
    for (int i = 0; i < this.getSizeOfXp(); i++) {
      aux.setElement(cont, xp.getElement(i));
      cont++;
    }
    return (aux);
  }

  @Override
  public IVector getSecondDerivedXp() {
    IVector pdv = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      // Storing nodes' equivalent DualVariable vector to model's prescribed X
      // vector
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (a < 0) {
          pdv.setElement(-a - 1, 0.0);
        }
      }
    }
    return (pdv);
  }

  @Override
  public IVector getSecondDerivedXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            aux.setElement(j, node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).getDoublePointValue(i));
            j++;
          }
        }
      }
    }
    return (aux);
  }

  @Override
  public void setDerivedXp() {
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE) && node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          double value = node.getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue(i) + node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i);
          ((DoublePointValues) node.getNodeValues(Node.DERIVED_STATE_VARIABLE)).setPointValueAsDouble(i, value);
        }
      }
    }
  }

  @Override
  public void setDerivedXu(IVector xu) {
    Node node;
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }
    }
  }

  @Override
  public void setSecondDerivedXp() {
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          ((DoublePointValues) node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).setPointValueAsDouble(i, node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).getDoublePointValue(i));
        }
      }
    }
  }

  @Override
  public void setSecondDerivedXu(IVector xu) {
    Node node;
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }
    }
  }

  @Override
  public IMatrix getIncrementalApp() throws Exception {
    IMatrix mat = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix elmA = element.getIncrementalA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b < 0) {
            mat.setElement((-a) - 1, (-b) - 1, mat.getElement((-a) - 1, (-b) - 1) + elmA.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal mass to model's damping matrix
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    int pos = 0;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            mat.setElement(pos, pos, mat.getElement(pos, pos) + node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i));
            pos++;
          }
        }
      }
    }

    return (mat);
  }

  @Override
  public IMatrix getIncrementalApu() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b > 0) {
            k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getIncrementalAup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getIncrementalAuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal mass to model's mass matrix
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IMatrix getIncrementalBpp() throws Exception {
    IMatrix mat = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix elmB = element.getIncrementalB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b < 0) {
            mat.setElement((-a) - 1, (-b) - 1, mat.getElement((-a) - 1, (-b) - 1) + elmB.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal damping to model's damping matrix
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    int pos = 0;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            mat.setElement(pos, pos, mat.getElement(pos, pos) + node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i));
            pos++;
          }
        }
      }
    }

    return (mat);

  }

  @Override
  public IMatrix getIncrementalBpu() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b > 0) {
            k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getIncrementalBup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getIncrementalBuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal damping to model's damping matrix
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IMatrix getTotalApp() throws Exception {
    IMatrix mat = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix elmA = element.getTotalA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b < 0) {
            mat.setElement((-a) - 1, (-b) - 1, mat.getElement((-a) - 1, (-b) - 1) + elmA.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal mass to model's damping matrix
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    int pos = 0;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            mat.setElement(pos, pos, mat.getElement(pos, pos) + node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i));
            pos++;
          }
        }
      }
    }

    return (mat);
  }

  @Override
  public IMatrix getTotalApu() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b > 0) {
            k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getTotalAup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getTotalAuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalA();
      // Adding elements' mass matrix to model's mass matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal mass to model's mass matrix
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IMatrix getTotalBpp() throws Exception {
    IMatrix mat = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix elmB = element.getTotalB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b < 0) {
            mat.setElement((-a) - 1, (-b) - 1, mat.getElement((-a) - 1, (-b) - 1) + elmB.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal damping to model's damping matrix
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    int pos = 0;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            mat.setElement(pos, pos, mat.getElement(pos, pos) + node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i));
            pos++;
          }
        }
      }
    }
    return (mat);

  }

  @Override
  public IMatrix getTotalBpu() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a < 0 && b > 0) {
            k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public IMatrix getTotalBup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override

  public IMatrix getTotalBuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalB();
      // Adding elements' damping matrix to model's damping matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal damping to model's damping matrix
    ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IMatrix getIncrementalA() throws Exception {
    IMatrix a = new IMatrix(this.getSizeOfX(), this.getSizeOfX());

    int row = 0;
    int col = 0;

    IMatrix auu = this.getIncrementalAuu();
    for (int i = 0; i < auu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < auu.getNumCol(); j++) {
        a.setElement(row, col, auu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix aup = this.getIncrementalAup();
    row = 0;
    for (int i = 0; i < aup.getNumRow(); i++) {
      col = auu.getNumCol() - 1;
      for (int j = 0; j < aup.getNumCol(); j++) {
        a.setElement(row, col, aup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix apu = this.getIncrementalApu();
    for (int i = 0; i < apu.getNumRow(); i++) {
      col = 0;
      row = auu.getNumRow() - 1;
      for (int j = 0; j < apu.getNumCol(); j++) {
        a.setElement(row, col, apu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix app = this.getIncrementalApp();
    for (int i = 0; i < app.getNumRow(); i++) {
      row = auu.getNumRow() - 1;
      col = auu.getNumCol() - 1;
      for (int j = 0; j < app.getNumCol(); j++) {
        a.setElement(row, col, app.getElement(i, j));
        col++;
      }
      row++;
    }
    return (a);
  }

  @Override
  public IMatrix getIncrementalB() throws Exception {
    IMatrix b = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix buu = this.getIncrementalBuu();
    for (int i = 0; i < buu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < buu.getNumCol(); j++) {
        b.setElement(row, col, buu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix bup = this.getIncrementalBup();
    row = 0;
    for (int i = 0; i < bup.getNumRow(); i++) {
      col = buu.getNumCol() - 1;
      for (int j = 0; j < bup.getNumCol(); j++) {
        b.setElement(row, col, bup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix bpu = this.getIncrementalBpu();
    for (int i = 0; i < bpu.getNumRow(); i++) {
      col = 0;
      row = buu.getNumRow() - 1;
      for (int j = 0; j < bpu.getNumCol(); j++) {
        b.setElement(row, col, bpu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix bpp = this.getIncrementalBpp();
    for (int i = 0; i < bpp.getNumRow(); i++) {
      row = buu.getNumRow() - 1;
      col = buu.getNumCol() - 1;
      for (int j = 0; j < bpp.getNumCol(); j++) {
        b.setElement(row, col, bpp.getElement(i, j));
        col++;
      }
      row++;
    }
    return (b);
  }

  @Override
  public IMatrix getIncrementalC() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix cuu = this.getIncrementalCuu();
    for (int i = 0; i < cuu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cuu.getNumCol(); j++) {
        k.setElement(row, col, cuu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cup = this.getIncrementalCup();
    row = 0;
    for (int i = 0; i < cup.getNumRow(); i++) {
      col = cuu.getNumCol() - 1;
      for (int j = 0; j < cup.getNumCol(); j++) {
        k.setElement(row, col, cup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpu = this.getIncrementalCpu();
    for (int i = 0; i < cpu.getNumRow(); i++) {
      col = 0;
      row = cuu.getNumRow() - 1;
      for (int j = 0; j < cpu.getNumCol(); j++) {
        k.setElement(row, col, cpu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpp = this.getIncrementalCpp();
    for (int i = 0; i < cpp.getNumRow(); i++) {
      row = cuu.getNumRow() - 1;
      col = cuu.getNumCol() - 1;
      for (int j = 0; j < cpp.getNumCol(); j++) {
        k.setElement(row, col, cpp.getElement(i, j));
        col++;
      }
      row++;
    }
    return (k);
  }

  @Override
  public IMatrix getTotalA() throws Exception {
    IMatrix a = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix auu = this.getTotalAuu();
    for (int i = 0; i < auu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < auu.getNumCol(); j++) {
        a.setElement(row, col, auu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix aup = this.getTotalAup();
    row = 0;
    for (int i = 0; i < aup.getNumRow(); i++) {
      col = auu.getNumCol() - 1;
      for (int j = 0; j < aup.getNumCol(); j++) {
        a.setElement(row, col, aup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix apu = this.getTotalApu();
    for (int i = 0; i < apu.getNumRow(); i++) {
      col = 0;
      row = auu.getNumRow() - 1;
      for (int j = 0; j < apu.getNumCol(); j++) {
        a.setElement(row, col, apu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix app = this.getTotalApp();
    for (int i = 0; i < app.getNumRow(); i++) {
      row = auu.getNumRow() - 1;
      col = auu.getNumCol() - 1;
      for (int j = 0; j < app.getNumCol(); j++) {
        a.setElement(row, col, app.getElement(i, j));
        col++;
      }
      row++;
    }
    return (a);
  }

  @Override
  public IMatrix getTotalB() throws Exception {
    IMatrix b = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix buu = this.getTotalBuu();
    for (int i = 0; i < buu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < buu.getNumCol(); j++) {
        b.setElement(row, col, buu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix bup = this.getTotalBup();
    row = 0;
    for (int i = 0; i < bup.getNumRow(); i++) {
      col = buu.getNumCol() - 1;
      for (int j = 0; j < bup.getNumCol(); j++) {
        b.setElement(row, col, bup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix bpu = this.getTotalBpu();
    for (int i = 0; i < bpu.getNumRow(); i++) {
      col = 0;
      row = buu.getNumRow() - 1;
      for (int j = 0; j < bpu.getNumCol(); j++) {
        b.setElement(row, col, bpu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix bpp = this.getTotalBpp();
    for (int i = 0; i < bpp.getNumRow(); i++) {
      row = buu.getNumRow() - 1;
      col = buu.getNumCol() - 1;
      for (int j = 0; j < bpp.getNumCol(); j++) {
        b.setElement(row, col, bpp.getElement(i, j));
        col++;
      }
      row++;
    }
    return (b);
  }

  @Override
  public IMatrix getTotalC() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfX(), this.getSizeOfX());

    int row = 0;
    int col = 0;

    IMatrix cuu = this.getTotalCuu();
    for (int i = 0; i < cuu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cuu.getNumCol(); j++) {
        k.setElement(row, col, cuu.getElement(i, j));
        col++;
      }
      row++;
    }

    IMatrix cup = this.getTotalCup();
    row = 0;
    for (int i = 0; i < cup.getNumRow(); i++) {
      col = cuu.getNumCol() - 1;
      for (int j = 0; j < cup.getNumCol(); j++) {
        k.setElement(row, col, cup.getElement(i, j));
        col++;
      }
      row++;
    }

    IMatrix cpu = this.getTotalCpu();
    for (int i = 0; i < cpu.getNumRow(); i++) {
      col = 0;
      row = cuu.getNumRow() - 1;
      for (int j = 0; j < cpu.getNumCol(); j++) {
        k.setElement(row, col, cpu.getElement(i, j));
        col++;
      }
      row++;
    }

    IMatrix cpp = this.getTotalCpp();
    for (int i = 0; i < cpp.getNumRow(); i++) {
      row = cuu.getNumRow() - 1;
      col = cuu.getNumCol() - 1;
      for (int j = 0; j < cpp.getNumCol(); j++) {
        k.setElement(row, col, cpp.getElement(i, j));
        col++;
      }
      row++;
    }
    return (k);
  }

  @Override
  public void setIterationEnd() {
    ListIterator<Element> elements = femmodel.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      element.setIterationEnd();
    }
  }
  
  /**Generates arrays for JNI.
   * @return array that contains the eptr and einc
   */
  public Object[] createMetisArrays() {
    int i = 0;
    int nElm = femmodel.getElementsList().size();
    int[] eptr = new int[nElm];
    ArrayList<Integer> eincList = new ArrayList<Integer>();  
    Iterator<Element> iterElm = this.femmodel.getElementsList().iterator();
    while (iterElm.hasNext()) {
      eptr[i] = eincList.size();
      Element e = iterElm.next();
      Iterator<ElementNode> iterNode = e.getIncidence().iterator();
      while (iterNode.hasNext()) {
        ElementNode n = iterNode.next();
        eincList.add(Integer.parseInt(n.getLabel()));
      }
      i++;
    }
    int[] einc = new int[eincList.size()];
    einc = eincList.stream().mapToInt(j -> j).toArray();
    return new Object[]{eptr, einc};
  }
  
  /**Generates file for Metis routine of mesh partitioning.
   * @param eptr elements pointer
   * @param eind elements incidence
   * @throws FileNotFoundException exception in caso of file not found
   */
  public void writeMetis(int[] eptr, int [] eind) throws FileNotFoundException {
    File fold = new File("/home/gabriela/Documents/mesh");
    fold.delete();
    File fnew = new File("/home/gabriela/Documents/mesh");
    PrintWriter pW = null;
    try {
      pW = new PrintWriter(fnew);
      pW.println(eptr.length);
      int[] newPtr = new int[eptr.length + 1];
      System.arraycopy(eptr, 0, newPtr, 0, eptr.length);
      newPtr[newPtr.length - 1] = eind.length;
      int size =  newPtr.length;
      for (int i = 0; i < size - 1; i++) {
        StringBuilder ln = new StringBuilder();
        for (int j = newPtr[i]; j < newPtr[i + 1]; j++) {
          ln.append(eind[j] + " ");
        }
        pW.println(ln);
      }
    } finally {
      pW.close();
    }
  }
  

  /**
   * @param cores number of processors
   */
  public void readMetisElements(int cores) {
    rankElementList = new HashMap<Integer, ArrayList<Element>>(cores);
    rankNodeList = new HashMap<Integer, ArrayList<Node>>(cores);
    ArrayList<Element> elements = this.femmodel.getElementsList();
    
    //Creating keys according to the number of processes
    for (int i = 0; i < cores; i++) {
      ArrayList<Element> rankElements = new ArrayList<Element>();
      rankElementList.put(i, rankElements);
      ArrayList<Node> rankNodes = new ArrayList<Node>();
      this.rankNodeList.put(i, rankNodes);
    }
    
    //Reading Metis results and filling the HashMap
    FileReader fnew = null;
    try {
      fnew = new FileReader("/home/gabriela/Documents/mesh.epart." + cores);
      @SuppressWarnings("resource")
      BufferedReader in = new BufferedReader(fnew);
      String ln = null;
      int i = 0;
      int rank;
      do {
        ln = in.readLine();
        if (ln != null) {
          rank = Integer.parseInt(ln);
          ArrayList<Element> rankElements = rankElementList.get(rank);
          rankElements.add(elements.get(i));
          for (int a = 0;a < elements.get(i).getVertices().size(); a++) {
            Node n = elements.get(i).getVertices().get(a).getNode(); 
            if (n.nodeValuesContainsKey("rank")) {
              ArrayList<Integer> listRanks = (ArrayList<Integer>) n.getNodeValuesObject("rank");
              if (!listRanks.contains(rank)) {
                listRanks.add(rank);
                ArrayList<Node> rankNode = this.rankNodeList.get(rank);
                rankNode.add(n);
              }
            } else {
              ArrayList<Integer> listRanks = new ArrayList<Integer>();
              listRanks.add(rank);
              n.setNodeValues("rank", listRanks);
              ArrayList<Node> rankNode = this.rankNodeList.get(rank);
              rankNode.add(n);
            }
          }
          i++;
        }
      } while (ln != null);
      
      
      //Deleting HashMap's keys without values (processes not needed)
      for (int j = 0; j < rankElementList.size(); j++) { 
        if (rankElementList.containsKey(j)) {
          if (rankElementList.get(j).isEmpty()) {
            rankElementList.remove(j);
            for (int k = j + 1; k < cores; k++) {
              if (rankElementList.containsKey(k)) {
                rankElementList.put(k - 1, rankElementList.get(k));
                rankElementList.remove(k);
              }
            }
            j = -1;
          }       
        }
      }
    } catch (FileNotFoundException e) {
      e.printStackTrace();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
  
  public void readRankNodes(int[] npart, int cores) {    
    int nodeNumber = 1;
    this.rankNodeList = new HashMap<Integer, ArrayList<Node>>();
    
    //Creating keys according to the number of processes
    for (int i = 0; i < cores; i++) {
      ArrayList<Node> rankNodes = new ArrayList<Node>();
      this.rankNodeList.put(i, rankNodes);
    }
    
    //Filling list of nodes by rank
    for (int rank : npart) {
      Node n = femmodel.getNode(Integer.toString(nodeNumber));
      this.rankNodeList.get(rank).add(n);
      n.setNodeValues(Node.RANK, rank);
      TreeSet<Integer> nodeRankControl = new TreeSet<Integer>();
      nodeRankControl.add(rank);
      n.setNodeValues(Node.RANK_CONTROL, nodeRankControl);
      nodeNumber++;
    }

    //Deleting HashMap's keys without values (processes not needed)
    for (int j = 0; j < rankNodeList.size(); j++) { 
      if (rankNodeList.containsKey(j)) {
        if (rankNodeList.get(j).isEmpty()) {
          rankNodeList.remove(j);
          for (int k = j + 1; k < cores; k++) {
            if (rankNodeList.containsKey(k)) {
              rankNodeList.put(k - 1, rankNodeList.get(k));
              rankNodeList.remove(k);
            }
          }
          j = -1;
        }       
      }
    }
    this.dataManager.setNumProcesses(this.rankNodeList.size());
  }
  
  /**
   * @param cores
   */
  public void readMetisNodes2(int cores) {    
    int rank;
    FileReader fnew = null;
    this.rankNodeList = new HashMap<Integer, ArrayList<Node>>();
    
    //Creating keys according to the number of processes
    for (int i = 0; i < cores; i++) {
      ArrayList<Node> rankNodes = new ArrayList<Node>();
      this.rankNodeList.put(i, rankNodes);
    }
    
    //Reading File Resulting from Metis
    try {
      fnew = new FileReader("/home/gabriela/Documents/mesh.npart." + cores);
      @SuppressWarnings("resource")
      BufferedReader in = new BufferedReader(fnew);
      String ln = null;
      int i = 1;
      do {
        ln = in.readLine();
        if (ln != null) {
          rank = Integer.parseInt(ln);
          Node n = femmodel.getNode(Integer.toString(i));
          this.rankNodeList.get(rank).add(n);
          n.setNodeValues(Node.RANK, rank);
          TreeSet<Integer> nodeRankControl = new TreeSet<Integer>();
          nodeRankControl.add(rank);
          n.setNodeValues(Node.RANK_CONTROL, nodeRankControl);
          i++;
        }
      } while (ln != null);
    } catch (FileNotFoundException e) {
      e.printStackTrace();
    } catch (IOException e) {
      e.printStackTrace();
    }
    //Deleting HashMap's keys without values (processes not needed)
    for (int j = 0; j < rankNodeList.size(); j++) { 
      if (rankNodeList.containsKey(j)) {
        if (rankNodeList.get(j).isEmpty()) {
          rankNodeList.remove(j);
          for (int k = j + 1; k < cores; k++) {
            if (rankNodeList.containsKey(k)) {
              rankNodeList.put(k - 1, rankNodeList.get(k));
              rankNodeList.remove(k);
            }
          }
          j = -1;
        }       
      }
    }
    this.dataManager.setNumProcesses(this.rankNodeList.size());
  }
  
  /**Start Metis routine for mesh partitioning.
   */
  public void startProcBuilder(int cores) {
    try {
      ProcessBuilder pb = new ProcessBuilder();
      Map<String, String> env = pb.environment();
      env.put("LD_LIBRARY_PATH", "$LD_LIBRARY_PATH:/home/gabriela/metis/lib");
      pb.command("mpmetis","/home/gabriela/Documents/mesh","" + cores)
        .redirectErrorStream(true);
      Process p = pb.start();
      inheritIO(p.getInputStream(), System.out);
      inheritIO(p.getErrorStream(), System.err);
      p.waitFor();
    } catch (Exception e) {
      String err = "Erro de Leitura de Dados.\n" + e.getMessage();
      System.out.println(err);
    }   
  }
  
  public void readRankElements() {
    int countElement = 0;
    this.rankElementList = new HashMap<Integer, ArrayList<Element>>();
    int size = this.dataManager.getNumProcesses();
    
    //
    for (int i = 0; i < size; i++) {
      this.rankElementList.put(i, new ArrayList<Element>());
    }
    
    for (Element e: this.femmodel.getElementsList()) {
      TreeSet<Integer> elementRankControl = new TreeSet<Integer>();
      for(ElementNode elementNode: e.getIncidence()) {
        Node n = elementNode.getNode();
        int rank = (int) n.getNodeValuesObject("RANK");
        if(elementRankControl.add(rank)) {
          ArrayList<Element> elementList = rankElementList.get(rank);
          elementList.add(e);
        }
      }
      for(ElementNode elementNode: e.getIncidence()) {
        Node n = elementNode.getNode();
        TreeSet<Integer> nodeRankControl = (TreeSet<Integer>) n.getNodeValuesObject(Node.RANK_CONTROL);
        for(int elementRank : elementRankControl) {
          if(nodeRankControl.add(elementRank)) {
            rankNodeList.get(elementRank).add(n);
          }
        }
      }
      countElement++;
    }
  }
  
  public void setSparseDs(int rank) {
    // Auxiliary variables
    int n = this.dataManager.xuLocal; // number of equations
    int[] elmEqs; // Element's equation numbers
    int nd; // Number of equations
    int a;
    int b; // auxiliary variables holding equations numbers
    this.nnz = 0; // Number of non zeros
    dnnz  = new int[this.sizeOfXuLocal];
    onnz = new int[this.sizeOfXuLocal];
    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over elements' DOF's
    for (Element e : this.dataManager.getElementList()) {
      elmEqs = this.getElementEquations(e);
      nd = elmEqs.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = elmEqs[i];
        for (int j = 0; j < nd; j++) {
          b = elmEqs[j];
          if (a > 0 && b > 0 && dofLocation[a - 1]) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown b (or vice-versa)
              nnz++; // counts only if it's a new coupling
              this.setPetscMatrix(a, b);
            }
          }
        }
      }
    }
    
    this.ap = new int[this.sizeOfXuLocal + 1]; // Row pointers of the sparse data structure
    this.ai = new int[nnz]; // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        ai[count] = graph.get(i).pollFirst();
        count++;
      }
      ap[i + 1] = count;
    }

    this.ax = new double[this.nnz];
    
    double ratio = (n + 1.0) * 4.0 + nnz * 12.0;
    ratio = ratio / (n * n * 8.0) * 100.0;
    System.out.printf("\n\n T O T A L   S Y S T E M   D A T A\n\n");
    System.out.printf("     NUMBER OF NODES . . . . . . . . . . . . . . . . (N) = ");
    System.out.printf("%6d\n\n", this.dataManager.getNodeList().size());
    System.out.printf("     NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) = ");
    System.out.printf("%6d\n\n", n);
    System.out.printf("     FULL STORAGE. . . . . . . . . . . . . . (NEQ x NEQ) = ");
    System.out.printf("%6d\n\n", (n * n));
    System.out.printf("     NUMBER OF NON ZERO MATRIX ELEMENTS  . . . . . (NNZ) = ");
    System.out.printf("%6d\n\n", nnz);
    System.out.printf("     STORAGE RATIO . . . . . . . . . . . . . . . . . (%%) = ");
    System.out.printf("%6.1f\n\n", ratio);

  }
  
  private void setPetscMatrix(int a, int b) {
    if(dofLocation[b-1]) {
      this.dnnz[a-1]++;
    } else {
      this.onnz[a-1]++;
    }
  }
  
  /**Routine to get 
   * @param src
   * @param dest
   */
  private static void inheritIO(final InputStream src, final PrintStream dest) {
    new Thread(new Runnable() {
      public void run() {
        @SuppressWarnings("resource")
        Scanner sc = new Scanner(src);
        while (sc.hasNextLine()) {
          dest.println(sc.nextLine());
        }
      }
    }).start();
  }


}