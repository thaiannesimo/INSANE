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

import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointLeukart;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelLeukart;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelLeukartSimo;
import br.ufmg.dees.insane.materialmedia.material.Leukart;
import br.ufmg.dees.insane.materialmedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * MicroplaneDegenerationLeukartSimo.
 * @author Jamile Fuina 10/09/2008
 */
public class MicroplaneDegenerationLeukartSimo extends MicroplaneDegenerationLeukart {

  private static final long serialVersionUID = 1L;

  /**
   * The constructor.
   */
  public MicroplaneDegenerationLeukartSimo() {
    this.setMicroplaneCm(new MicroplaneConstModelLeukartSimo());
    this.setMicroplanePm(new MicroplanePointLeukart());
  }

  @Override
  public IVector getMpInternalVariables(String mplabel, IVector dgintvar) {
    IVector mpintvar = new IVector(4);
    MicroplaneMaterialPoint mp = (MicroplaneMaterialPoint) this.getMaterialPoint(mplabel);
    IVector normal = mp.getNormal();
    Tensor v = ((MicroplanePointLeukart) mp.getContinuousPointModel()).getVolInternalVariableOperator();
    IMatrix aux = this.getRepresentation().getAnalysisModel().getInternalVariablesTensor(dgintvar, mp.getMaterial().getPt());
    Tensor e = ((MicroplanePointLeukart) mp.getContinuousPointModel()).toTensor(aux);
    Tensor ev = v.ijdotij(e);
    Tensor dev = ((MicroplanePointLeukart) mp.getContinuousPointModel()).getDevInternalVariableOperator(normal);
    Tensor ed = dev.ijkdotij(e);
    mpintvar.setElement(0, ((MicroplanePointLeukart) mp.getContinuousPointModel()).toMatrix(ev).getElement(0, 0));
    mpintvar.setElement(1, ((MicroplanePointLeukart) mp.getContinuousPointModel()).toMatrix(ed).getElement(0, 0));
    mpintvar.setElement(2, ((MicroplanePointLeukart) mp.getContinuousPointModel()).toMatrix(ed).getElement(1, 0));
    mpintvar.setElement(3, ((MicroplanePointLeukart) mp.getContinuousPointModel()).toMatrix(ed).getElement(2, 0));
    mp.setConstitutiveVariables(MicroplaneConstModelLeukart.STRAINS, mpintvar);
    double aux1 = 3.0 * ((Leukart) mp.getMaterial()).getEvo() * ev.getElement(0, 0) * ev.getElement(0, 0);
    Tensor aux2 = (ed.idoti(ed)).scale(3.0 * ((Leukart) mp.getMaterial()).getEdo());
    double aux3 = Math.sqrt(aux1 + aux2.getElement(0, 0));
    mp.setConstitutiveVariables(MicroplaneConstModelLeukart.EQUIVALENTSTRAIN, aux3);
    return mpintvar;
  }

  @Override
  public Object clone() throws CloneNotSupportedException {
    MicroplaneDegenerationLeukart mpdg = new MicroplaneDegenerationLeukartSimo();
    mpdg.setLabel(this.getLabel());
    mpdg.setOriginalLabel(this.getOriginalLabel());
    mpdg.setRepresentation(this.getRepresentation());
    mpdg.setMaterial(this.getMaterial());
    mpdg.setNumMaxMicroplanes(this.getNumMaxMicroplanes());
    mpdg.setRadius(this.getRadius());
    mpdg.setThickness(this.getThickness());
    return mpdg;
  }

  @Override
  public IMatrix mountA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

}