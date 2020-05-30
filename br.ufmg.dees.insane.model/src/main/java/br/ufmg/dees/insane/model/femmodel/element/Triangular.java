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
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialmedia.degeneration.PlaneShellThickness;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.util.extrapolation.TriangularLagrangeanExtrapolation2D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.List;

/**
 * A class representing a triangular parametric element.
 * @author Marcelo Lucas, Roque Pitangueira, Anderson Renato Vobornik Wolenski
 * @since June 2004
 * @version 18/09/2012, last modified September 2012
 */
public class Triangular extends ParametricElement {

  private static final long serialVersionUID = 1L;

  @Override
  public void addDegeneration(Degeneration dg) {
    if (dg instanceof GlobalLocalDegeneration) {
      try {
        this.getDegenerations().add((GlobalLocalDegeneration) (((GlobalLocalDegeneration) dg).clone1()));
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else if (dg instanceof PrescribedDegeneration) {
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
    } else if (dg instanceof Thickness) {
      Degeneration dgn;
      dgn = new Thickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());
      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof PlaneShellThickness) {
      Degeneration dgn;
      dgn = new PlaneShellThickness();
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

  @Override
  public void initDegenerations() {
    int k = 1;
    IntegrationPoint ip = new AreaGaussPoint();

    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, (3 * i)));
      nc.setCsi2(ip.getCoord(this.getIntegrationOrder()[0] - 1, (3 * i + 1)));
      representation.setNaturalcoords(nc);
      //Setting the cartesian coordinates of the integration point
      representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble()).getVector()));
      representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i));
      representation.setAnalysisModel(this.getAnalysisModel());
      representation.setCm(this.getConstitutiveModel());
      (this.getDegenerations().get(k - 1)).setRepresentation(representation);
      (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
      k++;
    }
  }

  @Override
  public double getElmCoefficient() {
    return 0.5;
  }

  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
    TriangularLagrangeanExtrapolation2D extra = new TriangularLagrangeanExtrapolation2D(natCoords, value);
    IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
    IVector values = new IVector(nodeNatCoords.getNumCol());
    for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
      IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), nodeNatCoords.getElement(1, i));
      values.setElement(i, extra.extrapolateTo(p));
    }
    return values;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Plane || am instanceof PolarPlane || am instanceof KirchhoffPlate || am instanceof ReissnerMindlinPlate) {
      return true;
    }
    return false;
  }

  @Override
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub
  }
  
  @Override
  public INaturalCoords getNaturalCoords2(IPoint3d point) {
    /* Likewise super.getNaturalCoords2(IPoint3d), this is a workaround to 
     * translate IPoint3d to INaturalCoords and to get the natural coordinates
     * of the point (following Insane order), which are not fully determined by the 
     * nonlinear algorithm of super.getNaturalCoords(IPoint3d) .
     */
    INaturalCoords naturalCoords = new INaturalCoords();
    IPoint3d naturalCoordsInPoint3d = super.getNaturalCoords(point);
    naturalCoords.setCsi1(1 - naturalCoordsInPoint3d.getX() - naturalCoordsInPoint3d.getY());
    naturalCoords.setCsi2(naturalCoordsInPoint3d.getX());
    naturalCoords.setCsi3(naturalCoordsInPoint3d.getY());
    return naturalCoords;
  }

}