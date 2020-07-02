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

package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.OnePointConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.NonLocalApproach;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfoCmNonLocalOnePoint;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * A class representing CrossSection Degeneration.
 * @author Marcos Fonseca
 * @since 31/05/2005
 */
public class CrossSection extends Degeneration implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The generalized strain of the CrossSection. */
  public static final String GENERALIZED_STRAINS = "GENERALIZED_STRAINS";
  public static final String NONLOCAL_GENERALIZED_STRAINS = "NONLOCAL_GENERALIZED_STRAINS";
  public static final String NEUTRAL_AXIS = "NEUTRAL_AXIS";
  public static final String TENSION_STRAINS = "TENSION_STRAINS";
  public static final String COMPRESSION_STRAINS = "COMPRESSION_STRAINS";

  @Override
  public IMatrix mountC() throws Exception {
    IMatrix aux = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      mpt.setConstitutiveVariables(OnePointConstModel.COORDS, mpt.getPoint());
      mpt.setConstitutiveVariables(OnePointConstModel.STRAINS,
          this.getMpInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(CrossSection.GENERALIZED_STRAINS)));
      IMatrix aux4 = mpt.getCm().mountC(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
      aux4.setScale(mpt.getVolumeValue());
      aux.add(aux4);
    } 
    return aux;
  }

  @Override
  public IMatrix mountCt() throws Exception {
    IMatrix aux = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      mpt.setConstitutiveVariables(OnePointConstModel.COORDS, mpt.getPoint());
      mpt.setConstitutiveVariables(OnePointConstModel.STRAINS,
          this.getMpInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(CrossSection.GENERALIZED_STRAINS)));
 
      IMatrix aux4 = mpt.getCm().mountCt(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
      aux4.setScale(mpt.getVolumeValue());
      aux.add(aux4);
    }
    return aux;
  }

  @Override
  public IMatrix mountCs() throws Exception {
    IMatrix aux = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      mpt.setConstitutiveVariables(OnePointConstModel.COORDS, mpt.getPoint());
      mpt.setConstitutiveVariables(OnePointConstModel.STRAINS,
          this.getMpInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(CrossSection.GENERALIZED_STRAINS)));
 
      IMatrix aux4 = mpt.getCm().mountCs(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
      aux4.setScale(mpt.getVolumeValue());
      aux.add(aux4);
    }
    return aux;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    ((SlfoCmNonLocalOnePoint)((UnifiedConstitutiveModel) this.getMaterialPoints().get(0).getCm()).getFilter()).updateNonLocalVariables(v,
        this.getMaterialPoints().get(0).getContinuousPointModel(), null, this.getRepresentation().getConstitutiveVariables(), this.getRepresentation().getPreviousVariables());
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      IVector strains = this.getMpInternalVariables(mpt.getLabel(),(IVector)this.getRepresentation().getConstitutiveVariables().get(CrossSection.NONLOCAL_GENERALIZED_STRAINS));
      // IVector strains = this.getMpInternalVariables(mpt.getLabel(),v);
      ((UnifiedConstitutiveModel) mpt.getCm()).getFilter().updateConstitutivesVariables(strains, mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
      mpt.setConstitutiveVariables(OnePointConstModel.STRAINS, strains);
    }
    
    IMatrix aux = this.mountCs();
    IVector vec = aux.mul(v);

    this.updateNeutralAxis();
    double newNa = (Double) this.getRepresentation().getConstitutiveVariables(CrossSection.NEUTRAL_AXIS);
    double previousNa = (Double) this.getRepresentation().getPreviousVariables(CrossSection.NEUTRAL_AXIS);
    if (newNa != previousNa) {
      this.updateCoordinates();
    }
    
    //ListIterator<MaterialPoint> mps1 = this.getMaterialPoints().listIterator();
    //while (mps1.hasNext()) {
    //  MaterialPoint mpt = mps1.next();
    //  IVector strains = this.getMpInternalVariables(mpt.getLabel(), v);
    //  mpt.setConstitutiveVariables(OnePointConstModel.STRAINS, strains);
    //}
    
    //IMatrix aux1 = this.mountCs();
    //IVector vec = aux1.mul(v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, vec);

    return vec;
  }
  
  public void checkAxialStrain() {
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    ArrayList<MaterialPoint> mptTension = new ArrayList<>();
    ArrayList<MaterialPoint> mptCompression = new ArrayList<>();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      IVector strains = (IVector)mpt.getConstitutiveVariables(OnePointConstModel.STRAINS);
      if (strains.getElement(0) > 0) {
        mptTension.add(mpt);
      } else if (strains.getElement(0) < 0) {
        mptCompression.add(mpt);
      }
    }
    this.getRepresentation().getConstitutiveVariables().put(CrossSection.TENSION_STRAINS, mptTension);
    this.getRepresentation().getConstitutiveVariables().put(CrossSection.COMPRESSION_STRAINS, mptCompression);
  }
     
  public void updateNeutralAxis() {
    this.checkAxialStrain();
    ArrayList<MaterialPoint> mpsCompression = ((ArrayList<MaterialPoint>) this.getRepresentation().getConstitutiveVariables().get(CrossSection.TENSION_STRAINS));
    ArrayList<MaterialPoint> mpsTension = ((ArrayList<MaterialPoint>) this.getRepresentation().getConstitutiveVariables().get(CrossSection.COMPRESSION_STRAINS));
    ArrayList<Double> distanceY = new ArrayList<>(); 
    double minorDistanceY = 0;
    MaterialPoint mpCompression = new MaterialPoint(); 
    MaterialPoint mpTension = new MaterialPoint(); 

    for (int i = 0; i < mpsCompression.size(); i++) {
      for (int j = 0; j < mpsTension.size(); j++) {
        IPoint3d pointCompression = ((IPoint3d) mpsCompression.get(i).getConstitutiveVariables().get(OnePointConstModel.COORDS)); 
        IPoint3d pointTension = ((IPoint3d) mpsTension.get(j).getConstitutiveVariables().get(OnePointConstModel.COORDS));
        if (pointCompression.getY() != pointTension.getY()) {
          distanceY.add(pointCompression.distance(pointTension));
        }
        if (distanceY.size() == 1) {
          minorDistanceY = distanceY.get(0);
          mpCompression = mpsCompression.get(i);
          mpTension = mpsTension.get(j);
        } else if (Math.abs(distanceY.get(distanceY.size() - 1)) < Math.abs(minorDistanceY)) {
          minorDistanceY = distanceY.get(distanceY.size() - 1);
          mpCompression = mpsCompression.get(i);
          mpTension = mpsTension.get(j);
        }
      }
    }
    
    double newNa = 0;
    if (mpsCompression.size() == 0) {
      double major = 0;
      for (int i = 0; i < mpsTension.size(); i++) {
        if (((IPoint3d) mpsTension.get(i).getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY() > major) {
          major = ((IPoint3d) mpsTension.get(i).getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY();
        }
      }
      newNa = major;
    } else if (mpsTension.size() == 0) {
      double minor = 0;
      for (int i = 0; i < mpsCompression.size(); i++) {
        if (((IPoint3d) mpsCompression.get(i).getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY() < minor) {
          minor = ((IPoint3d) mpsCompression.get(i).getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY();
        }
      }
      newNa = minor;
    } else if (Math.abs(mpCompression.getPoint().getY()) != Math.abs(mpTension.getPoint().getY())) {
      double ympCompression = ((IPoint3d) mpCompression.getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY();
      double ympTension = ((IPoint3d) mpTension.getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY(); 
      if (ympCompression < 0 && ympTension < 0 && Math.abs(ympCompression) < Math.abs(ympTension)) {
        newNa = - minorDistanceY / 2 + ympCompression;
      } else if (ympCompression < 0 && ympTension < 0 && Math.abs(ympCompression) > Math.abs(ympTension)) {
        newNa = - minorDistanceY / 2 + ympTension;
      } else if (ympCompression > 0 && ympTension > 0 && Math.abs(ympCompression) < Math.abs(ympTension)){
        newNa = minorDistanceY / 2 + ympCompression;
      } else if (ympCompression > 0 && ympTension > 0 && Math.abs(ympCompression) > Math.abs(ympTension)) {
        newNa = minorDistanceY / 2 + ympTension;
      }
    }
            
    this.getRepresentation().getConstitutiveVariables().put(CrossSection.NEUTRAL_AXIS, newNa);
  }
  
  
  public void updateCoordinates() {
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      double mptY = ((IPoint3d) mpt.getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY();
      double newNa = ((Double) this.getRepresentation().getConstitutiveVariables().get(CrossSection.NEUTRAL_AXIS));
      double newcoord = mptY - newNa;
      double[] newcoords = new double[3];
      newcoords[0] = mpt.getPoint().getX();
      newcoords[1] = newcoord;
      newcoords[2] = mpt.getPoint().getZ();
      IPoint3d newpoint = new IPoint3d(newcoords);
      mpt.setConstitutiveVariables(OnePointConstModel.COORDS, newpoint);
    }
  }
  
  @Override
  public void update() {
    this.getRepresentation().getPreviousVariables().put(CrossSection.GENERALIZED_STRAINS, this.getRepresentation().getConstitutiveVariables().get(CrossSection.GENERALIZED_STRAINS));
    this.getRepresentation().getPreviousVariables().put(CrossSection.NEUTRAL_AXIS, this.getRepresentation().getConstitutiveVariables().get(CrossSection.NEUTRAL_AXIS));
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mp = mps.next();
      mp.update();
    }
  }
  
  @Override
  public IVector getMpInternalVariables(String mplabel, IVector dgintvar, MaterialPoint mp) {
    IMatrix pointCoords = new IMatrix(3, 1);
    pointCoords.setElement(0, 0, ((IPoint3d) mp.getConstitutiveVariables().get(OnePointConstModel.COORDS)).getX());
    pointCoords.setElement(1, 0, ((IPoint3d) mp.getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY());
    pointCoords.setElement(2, 0, ((IPoint3d) mp.getConstitutiveVariables().get(OnePointConstModel.COORDS)).getZ());
    IMatrix aux2 = mp.getContinuousPointModel().getInternalVariableOperator(null, null, null, pointCoords);
    return aux2.mul(dgintvar);
  }

  @Override
  public void init() {
    this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(1));
    this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(1));
    this.getRepresentation().getPreviousVariables().put(CrossSection.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getPreviousVariables().put(CrossSection.NONLOCAL_GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getConstitutiveVariables().put(CrossSection.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getPreviousVariables().put(CrossSection.NEUTRAL_AXIS, new Double(0.0));
    this.getRepresentation().getConstitutiveVariables().put(CrossSection.NEUTRAL_AXIS, new Double(0.0));
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mp = mps.next();
      mp.init();
    }
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables()));

  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof TimoshenkoSpaceFrame || am instanceof EulerSpaceFrame) {
      return true;
    }
    return false;
  }

  @Override
  public HashMap<String, Double> getDegenerationValues() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDegenerationValues(String key, double d) {
    // TODO Auto-generated method stub
  }

}