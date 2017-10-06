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

package br.ufmg.dees.insane.assembler.meshfree;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ListIterator;

/**
 * A class representing an assembler for a smoothed meshfree method.
 * @author Lapo Gori 
 * @since september 2017
 *
 */
public class SmoothedMeshfreeAssembler extends MeshfreeAssembler {

  private static final long serialVersionUID = 1L;

  /**
   * Default constructor.
   */
  public SmoothedMeshfreeAssembler() {
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getApu()
   */
  @Override
  public IMatrix getApu() throws Exception {
    // TODO Auto-generated method stub
    return super.getApu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getAup()
   */
  @Override
  public IMatrix getAup() throws Exception {
    // TODO Auto-generated method stub
    return super.getAup();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getApp()
   */
  @Override
  public IMatrix getApp() throws Exception {
    // TODO Auto-generated method stub
    return super.getApp();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getAuu()
   */
  @Override
  public IMatrix getAuu() throws Exception {
    // TODO Auto-generated method stub
    return super.getAuu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getBpu()
   */
  @Override
  public IMatrix getBpu() throws Exception {
    // TODO Auto-generated method stub
    return super.getBpu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getBup()
   */
  @Override
  public IMatrix getBup() throws Exception {
    // TODO Auto-generated method stub
    return super.getBup();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getBpp()
   */
  @Override
  public IMatrix getBpp() throws Exception {
    // TODO Auto-generated method stub
    return super.getBpp();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getBuu()
   */
  @Override
  public IMatrix getBuu() throws Exception {
    // TODO Auto-generated method stub
    return super.getBuu();
  }

  @Override
  public IMatrix getCpu() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA < 0 && coeffB > 0) {
            kr.setElement((-coeffA) - 1, coeffB - 1, kr.getElement((-coeffA) - 1, coeffB - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
  }

  @Override
  public IMatrix getCup() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA > 0 && coeffB < 0) {
            kr.setElement(coeffA - 1, (-coeffB) - 1, kr.getElement(coeffA - 1, (-coeffB) - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
    
  }

  @Override
  public IMatrix getCpp() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA < 0 && coeffB < 0) {
            kr.setElement((-coeffA) - 1, (-coeffB) - 1, kr.getElement((-coeffA) - 1, (-coeffB) - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
  }

  @Override
  public IMatrix getCuu() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA > 0 && coeffB > 0) {
            kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    /*
     * Getting the contribution to the stiffness matrix of the nodal stiffness
     */
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    Node node;
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) 
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    
    return kr;
  }

  @Override
  public IMatrix getIncrementalCpu() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getIncrementalC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA < 0 && coeffB > 0) {
            kr.setElement((-coeffA) - 1, coeffB - 1, kr.getElement((-coeffA) - 1, coeffB - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
  }

  @Override
  public IMatrix getIncrementalCup() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getIncrementalC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA > 0 && coeffB < 0) {
            kr.setElement(coeffA - 1, (-coeffB) - 1, kr.getElement(coeffA - 1, (-coeffB) - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
  }

  @Override
  public IMatrix getIncrementalCpp() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getIncrementalC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA < 0 && coeffB < 0) {
            kr.setElement((-coeffA) - 1, (-coeffB) - 1, kr.getElement((-coeffA) - 1, (-coeffB) - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getIncrementalC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA > 0 && coeffB > 0) {
            kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    /*
     * Getting the contribution to the stiffness matrix of the nodal stiffness
     */
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    Node node;
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) 
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    
    return kr;
  }

  @Override
  public IMatrix getTotalCpu() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getTotalC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA < 0 && coeffB > 0) {
            kr.setElement((-coeffA) - 1, coeffB - 1, kr.getElement((-coeffA) - 1, coeffB - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
  }

  @Override
  public IMatrix getTotalCup() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getTotalC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA > 0 && coeffB < 0) {
            kr.setElement(coeffA - 1, (-coeffB) - 1, kr.getElement(coeffA - 1, (-coeffB) - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
  }

  @Override
  public IMatrix getTotalCpp() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getTotalC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA < 0 && coeffB < 0) {
            kr.setElement((-coeffA) - 1, (-coeffB) - 1, kr.getElement((-coeffA) - 1, (-coeffB) - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = smoothingDomain.getTotalC();
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations = this.getSupportDomainEquations(sd);
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
          int coeffB = redEquations[j];
          if (coeffA > 0 && coeffB > 0) {
            kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    /*
     * Getting the contribution to the stiffness matrix of the nodal stiffness
     */
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    Node node;
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) 
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    
    return kr;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getIncrementalApu()
   */
  @Override
  public IMatrix getIncrementalApu() throws Exception {
    // TODO Auto-generated method stub
    return super.getIncrementalApu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getIncrementalAup()
   */
  @Override
  public IMatrix getIncrementalAup() throws Exception {
    // TODO Auto-generated method stub
    return super.getIncrementalAup();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getIncrementalApp()
   */
  @Override
  public IMatrix getIncrementalApp() throws Exception {
    // TODO Auto-generated method stub
    return super.getIncrementalApp();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getIncrementalAuu()
   */
  @Override
  public IMatrix getIncrementalAuu() throws Exception {
    // TODO Auto-generated method stub
    return super.getIncrementalAuu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getTotalApu()
   */
  @Override
  public IMatrix getTotalApu() throws Exception {
    // TODO Auto-generated method stub
    return super.getTotalApu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getTotalAup()
   */
  @Override
  public IMatrix getTotalAup() throws Exception {
    // TODO Auto-generated method stub
    return super.getTotalAup();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getTotalApp()
   */
  @Override
  public IMatrix getTotalApp() throws Exception {
    // TODO Auto-generated method stub
    return super.getTotalApp();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getTotalAuu()
   */
  @Override
  public IMatrix getTotalAuu() throws Exception {
    // TODO Auto-generated method stub
    return super.getTotalAuu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getIncrementalBpu()
   */
  @Override
  public IMatrix getIncrementalBpu() throws Exception {
    // TODO Auto-generated method stub
    return super.getIncrementalBpu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getIncrementalBup()
   */
  @Override
  public IMatrix getIncrementalBup() throws Exception {
    // TODO Auto-generated method stub
    return super.getIncrementalBup();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getIncrementalBpp()
   */
  @Override
  public IMatrix getIncrementalBpp() throws Exception {
    // TODO Auto-generated method stub
    return super.getIncrementalBpp();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getIncrementalBuu()
   */
  @Override
  public IMatrix getIncrementalBuu() throws Exception {
    // TODO Auto-generated method stub
    return super.getIncrementalBuu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getTotalBpu()
   */
  @Override
  public IMatrix getTotalBpu() throws Exception {
    // TODO Auto-generated method stub
    return super.getTotalBpu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getTotalBup()
   */
  @Override
  public IMatrix getTotalBup() throws Exception {
    // TODO Auto-generated method stub
    return super.getTotalBup();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getTotalBpp()
   */
  @Override
  public IMatrix getTotalBpp() throws Exception {
    // TODO Auto-generated method stub
    return super.getTotalBpp();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getTotalBuu()
   */
  @Override
  public IMatrix getTotalBuu() throws Exception {
    // TODO Auto-generated method stub
    return super.getTotalBuu();
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler#getCupXp()
   */
  @Override
  protected IVector getCupXp() throws Exception {
    // TODO Auto-generated method stub
    return super.getCupXp();
  }

  @Override
  public IVector getFp() throws Exception {
    //Initialization of the vector of residual forces
    IVector efv = new IVector(this.getSizeOfXu());
    
    SmoothingDomain smoothingDomain;
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    while (smoothingDomains.hasNext()) {
      
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //The vector of residual force of this support domain
      IVector efvSmoothingDomain = smoothingDomain.getF();
      //The equations of the nodes of this support domain
      int[] redEquations = this.getSupportDomainEquations(sd);
      //Mapping the components to the global vector
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + efvSmoothingDomain.getElement(i));
        }
      } //End mapping
      
    } //End loop over the smoothing domains
    
    return efv;
  }



}
