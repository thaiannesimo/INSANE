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

package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing an emdedded layer.
 * @author Saulo Silvestre de castro
 * @since Mar�o 2013
 */
public class ReinforcedLayer extends Layer {

  private static final long serialVersionUID = 1L;

  /** The Integration Order of this Element. */
  private int[] integrationOrder;

  /** The ConstitutiveModel of bond model. */
  private ConstitutiveModel bondConstitutiveModel;

  /** The ConstitutiveModel of bond model. */
  private AnalysisModel bondAnalisysModel;

  /** The Degeneration list of this layer. */
  private final ArrayList<Degeneration> bondDegenerations = new ArrayList<Degeneration>();

  /** Construtor. */
  public ReinforcedLayer() {
    super();
    this.integrationOrder = new int[3];
  }

  /**
   * Add a degeneration to this Layer(cloned from model).
   * @param dg The Degeneration to clone.
   */
  public void addDegeneration(Degeneration dg) {

    if (dg instanceof PrescribedDegeneration) {
      try {
        this.getDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else if (dg instanceof UnifiedMicroplaneDegeneration) {
      UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
      try {
        dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationOzbolt) {
      MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
      try {
        dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
      MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
      try {
        dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicrostretch) {
      MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
      try {
        dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicropolar) {
      MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
      try {
        dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else {
      Degeneration dgn = new Thickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());

      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getDegenerations().add(dgn);
    }
  }

  /**
   * Returns the integrationOrder.
   * @return the integrationOrder
   */
  public int[] getIntegrationOrder() {
    return integrationOrder;
  }

  /**
   * Sets the integrationOrder.
   * @param integrationOrder the integrationOrder to set
   */
  public void setIntegrationOrder(int[] integrationOrder) {
    this.integrationOrder = integrationOrder;
  }

  /**
   * Sets the bond constitutiveModel.
   * @param bondConstitutiveModel The constitutiveModel to set.
   */
  public void setBondConstitutiveModel(ConstitutiveModel bondConstitutiveModel) {
    this.bondConstitutiveModel = bondConstitutiveModel;
  }

  /**
   * Sets the bond analysis.
   * @param bondAnalModel bondAnalModel
   */
  public void setBondAnalysisModel(AnalysisModel bondAnalModel) {
    bondAnalisysModel = bondAnalModel;
  }

  /**
   * Sets the bond analysis.
   * @return Analysis Model.
   */
  public AnalysisModel getBondAnalysisModel() {
    return bondAnalisysModel;
  }

  /**
   * Returns the bondConstitutiveModel.
   * @return the bondConstitutiveModel
   */
  public ConstitutiveModel getBondConstitutiveModel() {
    return bondConstitutiveModel;
  }

  /**
   * Returns the bondDegenerations.
   * @return the bondDegenerations
   */
  public ArrayList<Degeneration> getBondDegenerations() {
    return bondDegenerations;
  }

  /**
   * Add a degeneration to the bond Interface (cloned from model).
   * @param dg The Degeneration to clone.
   */
  public void addBondDegeneration(Degeneration dg) {

    if (dg instanceof PrescribedDegeneration) {
      try {
        this.getBondDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else if (dg instanceof UnifiedMicroplaneDegeneration) {
      UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
      try {
        dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBondDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationOzbolt) {
      MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
      try {
        dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBondDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
      MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
      try {
        dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBondDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicrostretch) {
      MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
      try {
        dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBondDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicropolar) {
      MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
      try {
        dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getBondDegenerations().add(dgn);
    } else {
      Degeneration dgn = new Thickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());

      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getBondDegenerations().add(dgn);

    }
  }

  /**
   * Method responsible for returning a vector with the directors cosines of any point of the embedded layer.
   * @param g coordenadas naturais do ponto onde se quer calcular os cossenos diretores
   * @return cosines
   */
  public IVector getDirectorsCosines(double[] g) {

    IVector layerCoor = this.getCartesianNodalCoordsVector();
    IMatrix aux = this.getShape().getDerivedShapeFunction(g, null);
    IMatrix derivedShape = new IMatrix(this.getDominion(), layerCoor.getSize());
    derivedShape.add(aux, 0, 0);
    derivedShape.add(aux, 1, this.getShape().getNumberOfNodes());
    if (this.getDominion() > 2) {
      derivedShape.add(aux, 2, this.getShape().getNumberOfNodes() * 2);
    }
    IVector cosines = new IVector(this.getDominion());
    cosines = derivedShape.mul(layerCoor);
    cosines.scale(this.getCoordTransformation(g));
    return cosines;
  }

  /**
   * Returns the embedded layer transformation.
   * @param g g
   * @return j jacobian transformation.
   */
  public double getCoordTransformation(double[] g) {

    IVector layerCoor = this.getCartesianNodalCoordsVector();
    IMatrix aux = this.getShape().getDerivedShapeFunction(g, null);
    IMatrix derivedShape = new IMatrix(this.getDominion(), layerCoor.getSize());
    derivedShape.add(aux, 0, 0);
    derivedShape.add(aux, 1, this.getShape().getNumberOfNodes());
    if (this.getDominion() > 2) {
      derivedShape.add(aux, 2, this.getShape().getNumberOfNodes() * 2);
    }
    IVector cosines = new IVector(this.getDominion());
    cosines = derivedShape.mul(layerCoor);
    double soma = 0;
    for (int i = 0; i < cosines.getSize(); i++) {
      soma = soma + Math.pow(cosines.getElement(i), 2);
    }
    double j = 1 / (Math.sqrt(soma));
    return j;

  }

  /**
   * Return the IVector containing the cartesian coordinates of a point in the embedded layer.
   * @param point The natural coordinates of the point.
   * @return The IVector containing the cartesian coordinates of a point.
   */
  public IVector getCartesianPointCoords(double[] point) {

    IMatrix n = new IMatrix(1, this.getShape().getNumberOfNodes());
    n.setRow(0, this.getShape().getShapeFunction(point, null));
    IMatrix cn = this.getCartesianNodalCoordsMatrix();
    n.mul(cn);
    return n.getRowInVectorForm(0);
  }

  /** initialize layer degeneration of this Layer. */
  public void initDegenerations() {

    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
      representation.setNaturalcoords(nc);
      representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i));
      representation.setAnalysisModel(this.getAnalysisModel());
      representation.setCm(this.getConstitutiveModel());
      (this.getDegenerations().get(k - 1)).setRepresentation(representation);
      (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
      k++;
    }
  }

  /** initialize bond degeneration of this Layer. */
  public void initBondDegenerations() {

    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
      representation.setNaturalcoords(nc);
      representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i));
      representation.setAnalysisModel(this.getBondAnalysisModel());
      representation.setCm(this.getBondConstitutiveModel());
      (this.getBondDegenerations().get(k - 1)).setRepresentation(representation);
      (this.getBondDegenerations().get(k - 1)).setLabel("IP-" + k);
      k++;
    }
  }

  /**
   * initialize the integration order of Embedded layer with the default integration order informed by the shape. If
   * another integration order was previously informed, as to reduce it, this method does nothing.
   */
  public void initIntegrationOrder() {

    if (integrationOrder == null) {
      integrationOrder = this.getShape().getDerivedIntegrationOrder();
    }
    if (integrationOrder[0] == 0) {
      int[] defaultIo = this.getShape().getDerivedIntegrationOrder();
      for (int i = 0; i < defaultIo.length; i++) {
        integrationOrder[i] = defaultIo[i];
      }
    }
  }

  /**
   * Updates all variables of this element based on the nodal variables state.
   */
  public void update() {

    ListIterator<Degeneration> mps = getDegenerations().listIterator();
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      degeneration.update();
    }
  }

  /** Method init the layer. */
  public void init() {

    this.initIntegrationOrder();

    // creating correct number of layer degenerations
    int dgNumber = this.integrationOrder[0];
    if (this.integrationOrder[1] != 0) {
      dgNumber = dgNumber * this.integrationOrder[1];
    }
    if (this.integrationOrder[2] != 0) {
      dgNumber = dgNumber * this.integrationOrder[2];
    }
    for (int i = 1; i < dgNumber; i++) {
      this.addDegeneration(this.getDegenerations().get(0));
      this.addBondDegeneration(this.getBondDegenerations().get(0));
    }

    this.initDegenerations();
    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    this.initBondDegenerations();
    ListIterator<Degeneration> bondDgs = this.getBondDegenerations().listIterator();
    while (bondDgs.hasNext()) {
      Degeneration bonddgn = bondDgs.next();
      bonddgn.init();
    }

  }

  /**
   * Return the nodal state variable of this layer.
   * @param gNOfDof gNOfDOF � o numero de graus de liberdade globlal do elemento
   * @return state variables array
   */
  public double[] getStateVariables(int gNOfDof) {

    double[] elmNodeStateVariables = new double[this.getIncidence().size()];
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      ElementNode node = nodes.next();
      StringPointValues dofLabels = node.getDofLables();
      int nDof = dofLabels.getSize();
      for (int i = 0; i < nDof; i++) {
        if (nDof == gNOfDof) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(node.getGlobalDofIndexes().getIntPointValue(i));
        } else {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
        }
        k++;
      }
      j = (j + nDof);
    }
    return (elmNodeStateVariables);
  }

}