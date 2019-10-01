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
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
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
  public static final String LN = "LN";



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
      IMatrix aux4 = mpt.getCm().mountCs(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
      aux4.setScale(mpt.getVolumeValue());
      aux.add(aux4);
    }
    return aux;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    this.getRepresentation().getConstitutiveVariables().put(CrossSection.GENERALIZED_STRAINS, v);
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      IVector strains = this.getMpInternalVariables(mpt.getLabel(), v);
      mpt.setConstitutiveVariables(OnePointConstModel.STRAINS, strains);
    }
    
    IMatrix aux = this.mountCs();
    IVector vec = aux.mul(v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, vec);
   
    this.atualizaLn();
    double newLn = (Double) this.getRepresentation().getConstitutiveVariables(CrossSection.LN);
    double prevLn = (Double) this.getRepresentation().getPreviousVariables(CrossSection.LN);
    if (newLn != prevLn) {
      this.atualizaCoordenadas();
    }
    
    return vec;
  }
  
  public ArrayList<MaterialPoint> percorreTracionados() {
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    ArrayList<MaterialPoint> mptTracao = new ArrayList<>();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      IVector strains = (IVector)mpt.getConstitutiveVariables(OnePointConstModel.STRAINS);
      if (strains.getElement(0) > 0) {
        mptTracao.add(mpt);
      }
    }
    return mptTracao;
  }
  
  public ArrayList<MaterialPoint> percorreComprimidos() {
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    ArrayList<MaterialPoint> mptCompressao = new ArrayList<>();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      IVector strains = (IVector)mpt.getConstitutiveVariables(OnePointConstModel.STRAINS);
      if (strains.getElement(0) < 0) {
        mptCompressao.add(mpt);
      }
    }
    return mptCompressao;
  }
  
  public void atualizaLn() {
    ArrayList<MaterialPoint> mpCompressao = this.percorreComprimidos();
    ArrayList<MaterialPoint> mpTracao = this.percorreTracionados();
    ArrayList<Double> distanceY = new ArrayList<>(); 
    double menorDistanceY = 0;
    MaterialPoint MpCompressao = new MaterialPoint(); 
    MaterialPoint MpTracao = new MaterialPoint(); 

    for (int i = 0; i < mpCompressao.size(); i++) {
      for (int j = 0; j < mpTracao.size(); j++) {
        IPoint3d pointCompressao = ((IPoint3d) mpCompressao.get(i).getConstitutiveVariables().get(OnePointConstModel.COORDS)); 
        IPoint3d pointTracao = ((IPoint3d) mpTracao.get(j).getConstitutiveVariables().get(OnePointConstModel.COORDS));
        if (pointCompressao.getY() != pointTracao.getY()) {
          distanceY.add(pointCompressao.distance(pointTracao));
        }
        if (distanceY.size() == 1) {
          menorDistanceY = distanceY.get(0);
          MpCompressao = mpCompressao.get(i);
          MpTracao = mpTracao.get(j);
        } else if (Math.abs(distanceY.get(distanceY.size() - 1)) < Math.abs(menorDistanceY)) {
          menorDistanceY = distanceY.get(distanceY.size() - 1);
          MpCompressao = mpCompressao.get(i);
          MpTracao = mpTracao.get(j);
        }
      }
    }
    
    double newln = 0;
    if (Math.abs(MpCompressao.getPoint().getY()) != Math.abs(MpTracao.getPoint().getY())) {
      double yMpCompressao = ((IPoint3d) MpCompressao.getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY();
      double yMpTracao = ((IPoint3d) MpTracao.getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY(); 
      if (yMpCompressao < 0 && yMpTracao < 0 && Math.abs(yMpCompressao) < Math.abs(yMpTracao)) {
        newln = - menorDistanceY / 2 + yMpCompressao;
      } else if (yMpCompressao < 0 && yMpTracao < 0 && Math.abs(yMpCompressao) > Math.abs(yMpTracao)) {
        newln = - menorDistanceY / 2 + yMpTracao;
      } else if (yMpCompressao > 0 && yMpTracao > 0 && Math.abs(yMpCompressao) < Math.abs(yMpTracao)){
        newln = menorDistanceY / 2 + yMpCompressao;
      } else if (yMpCompressao > 0 && yMpTracao > 0 && Math.abs(yMpCompressao) > Math.abs(yMpTracao)) {
        newln = menorDistanceY / 2 + yMpTracao;

      }
    }
    
    this.getRepresentation().getConstitutiveVariables().put(CrossSection.LN, newln);
  }
  
  public double[] calculaZ() {
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    ArrayList<Double> coordsZ = new ArrayList<>();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      coordsZ.add(mpt.getPoint().getZ());
    }
    double[] unicos = new double[coordsZ.size()];
    int qtd = 0;
    for (int i = 0; i < coordsZ.size(); i++) {
      boolean existe = false;
      for (int j = 0; j < qtd; j++) {
        if (unicos[j] == coordsZ.get(i)) {
          existe = true;
          break;
        }
      }
      if (!existe) {
        unicos[qtd] = coordsZ.get(i);
        qtd++;
      }
    }
    unicos = Arrays.copyOf(unicos, qtd);
    return unicos;
  }
  
  public void atualizaCoordenadas() {
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      double mptY = ((IPoint3d) mpt.getConstitutiveVariables().get(OnePointConstModel.COORDS)).getY();
      double newLn = ((Double) this.getRepresentation().getConstitutiveVariables().get(CrossSection.LN));
      double newcoord = mptY - newLn;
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
    this.getRepresentation().getPreviousVariables().put(CrossSection.LN, this.getRepresentation().getConstitutiveVariables().get(CrossSection.LN));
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
    this.getRepresentation().getConstitutiveVariables().put(CrossSection.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getPreviousVariables().put(CrossSection.LN, new Double(0.0));
    this.getRepresentation().getConstitutiveVariables().put(CrossSection.LN, new Double(0.0));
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