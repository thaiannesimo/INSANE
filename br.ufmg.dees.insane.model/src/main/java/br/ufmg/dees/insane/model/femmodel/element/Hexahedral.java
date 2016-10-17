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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.degeneration.Solid;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation3D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.List;

/**
 * A class representing a hexahedral parametric element.
 * 
 * @author Marcelo Lucas, Roque Pitangueira, Anderson Renato Vobornik Wolenski
 * @since September 2004
 * @version 18/09/2012, last modified September 2012
 */
public class Hexahedral extends ParametricElement {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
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
    } else if (dg instanceof MicroplaneDegenerationLeukart) {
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
    } else {
      Degeneration dgn = new Solid();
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

  /** {@inheritDoc} */
  @Override
  public void initDegenerations() {
    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      for (int j = 0; j < (this.getIntegrationOrder()[1]); j++) {
        for (int m = 0; m < (this.getIntegrationOrder()[2]); m++) {
          Representation representation = new Representation();
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
          nc.setCsi2(ip.getCoord(this.getIntegrationOrder()[0] - 1, j));
          nc.setCsi3(ip.getCoord(this.getIntegrationOrder()[0] - 1, m));
          representation.setNaturalcoords(nc);
          representation.setWeight(
              ip.getWeight(this.getIntegrationOrder()[0] - 1, i) * ip.getWeight(this.getIntegrationOrder()[0] - 1, j)
                  * ip.getWeight(this.getIntegrationOrder()[0] - 1, m));
          representation.setAnalysisModel(this.getAnalysisModel());
          representation.setCm(this.getConstitutiveModel());
          (this.getDegenerations().get(k - 1)).setRepresentation(representation);
          (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
          k++;
        }
      }
    }
  }

  /** {@inheritDoc} */
  @Override
  public double getElmCoefficient() {
    return (1.0);
  }

  /** {@inheritDoc} */
  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
    LagrangeanExtrapolation3D extra = new LagrangeanExtrapolation3D(natCoords, value);
    IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
    IVector values = new IVector(nodeNatCoords.getNumCol());
    for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
      IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), nodeNatCoords.getElement(1, i),
          nodeNatCoords.getElement(2, i));
      values.setElement(i, extra.extrapolateTo(p));
    }
    return values;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof br.ufmg.dees.insane.analysismodel.Solid) {
      return true;
    }
    return false;
  }

  @Override
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub

  }

}
