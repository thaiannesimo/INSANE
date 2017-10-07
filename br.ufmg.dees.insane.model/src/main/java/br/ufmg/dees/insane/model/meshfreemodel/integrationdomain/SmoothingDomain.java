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


package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a smoothing domain for smoothed PIM/RPIM 
 * methods. 
 * @author Lapo Gori
 * @since september 2017
 *
 */
public class SmoothingDomain extends IntegrationDomain {

  /**
   * The degeneration associated to this smoothing domain.
   */
  private Degeneration dg;

  /**
   * The node associated to this smoothing domain.
   */
  private MeshfreeNode node;

  /**
   * The analysis model associated to this smoothing domain.
   */
  private AnalysisModel analysisModel;

  /**
   * The constitutive model associated to this smoothing domain.
   */
  private ConstitutiveModel constitutiveModel;

  /**
   * The string for the map values associated to the area of the 
   * integration cell.
   */
  public static final String SMOOTHING_AREA = "SMOOTHING_AREA";

  /**
   * The string for the map values associated to the volume of the 
   * integration cell.
   */
  public static final String SMOOTHING_VOLUME = "SMOOTHING_VOLUME";

  /**
   * Default constructor.
   */
  public SmoothingDomain() {
    super();
  }

  /**
   * Creates a smoothing domain and set its label.
   * @param id the label of the smoothing domain
   */
  public SmoothingDomain(String id) {
    super(id);
  }

  /**
   * Mount the stiffness matrix of this smoothing domain.
   * @return the stiffness matrix of this smoothing domain
   * @throws Exception exception
   */
  public IMatrix getC() throws Exception {
    return ((SupportDomain) this.dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getProblemDriver().getC(this);
  }

  /**
   * Mount the incremental stiffness matrix of this smoothing domain.
   * @return the stiffness matrix of this smoothing domain
   * @throws Exception exception
   */
  public IMatrix getIncrementalC() throws Exception {
    return ((SupportDomain) this.dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getProblemDriver().getIncrementalC(this);
  }

  /**
   * Mount the secant stiffness matrix of this smoothing domain.
   * @return the stiffness matrix of this smoothing domain
   * @throws Exception exception
   */
  public IMatrix getTotalC() throws Exception {
    return ((SupportDomain) this.dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getProblemDriver().getTotalC(this);
  }

  /**
   * Returns the vector of internal force of this smoothing domain.
   * @return vector of internal forces
   * @throws Exception exception
   */
  public IVector getF() throws Exception {
    IVector f = ((SupportDomain) this.dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getProblemDriver().getF(this);
    return f;
  }
  
  @Override
  public void init() {
    super.init();
    this.initDegeneration();
  }

  /**
   * Initializes the degeneration of this smoothing domain. 
   */
  private void initDegeneration() {

    Representation representation = new Representation();
    representation.setCartesianCoords(this.node.getPoint());
    representation.setAnalysisModel(this.getAnalysisModel());
    representation.setCm(this.getConstitutiveModel());
    this.dg.setRepresentation(representation);
    this.dg.init();

  }

  /**
   * Returns the vector of internal variables at the smoothing domain degeneration.
   * @return the vector of internal variables of the smoothing domain
   */
  public IVector getPointInternalVariables() {

    SupportDomain sd = (SupportDomain) this.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
    IMatrix smoothedIntVarMatrix = (IMatrix) this.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR);
    IVector stateVar = sd.getStateVariables();
    IVector intVar = smoothedIntVarMatrix.mul(stateVar);
    return intVar;

  }
  
  /**
   * Returns a vector containing the dual internal variables evaluated at the 
   * degeneration associated to this smoothing domain.
   * @return a vector of dual internal variables
   * @throws Exception exception
   */
  public IVector getPointDualInternalVariables() throws Exception {
    return this.dg.mountDualInternalVariableVector(this.getPointInternalVariables());
  }

  /**
   * Return the degeneration.
   * @return the degeneration
   */
  public Degeneration getDg() {
    return dg;
  }

  /**
   * Set the degeneration.
   * @param dg the degeneration to set
   */
  public void setDg(Degeneration dg) {
    if (dg instanceof PrescribedDegeneration) {
      try {
        this.dg = (Degeneration) ((PrescribedDegeneration) dg).clone();
      } catch (CloneNotSupportedException exception) {
        // TODO Auto-generated catch block
        exception.printStackTrace();
      }
    }
  }

  /**
   * Returns the node associated to this smoothing domain.
   * @return the node associated to this smoothing domain
   */
  public MeshfreeNode getNode() {
    return node;
  }

  /**
   * Set the node associated to this smoothing domain.
   * @param node the node to set
   */
  public void setNode(MeshfreeNode node) {
    this.node = node;
  }

  /**
   * Returns the analysis model.
   * @return the analysis model
   */
  public AnalysisModel getAnalysisModel() {
    return analysisModel;
  }

  /**
   * Set the analysis model.
   * @param analysisModel the analysis model to set
   */
  public void setAnalysisModel(AnalysisModel analysisModel) {
    this.analysisModel = analysisModel;
  }

  /**
   * Returns the constitutive model.
   * @return the constitutive model
   */
  public ConstitutiveModel getConstitutiveModel() {
    return constitutiveModel;
  }

  /**
   * Set the constitutive model.
   * @param constitutiveModel the constitutive model to set
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }



}
