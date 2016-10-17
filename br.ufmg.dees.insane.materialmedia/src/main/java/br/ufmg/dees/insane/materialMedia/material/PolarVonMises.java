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

package br.ufmg.dees.insane.materialMedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.PolarVonMisesConstModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.UCMSingleLoadingFunction;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.SLFEPCMMicropolarVonMises;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Material's Polar Von Mises.
 * 
 * @author Jamile Fuina, Flavio Fonseca
 * @since 15/11/2005, last modified april 2015
 */
public class PolarVonMises extends ElastoPlasticMaterial implements MicromorphicMaterial {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Polar Von Mises Material and sets its type to "PolarVonMises".
   */
  public PolarVonMises() {
    super();
    this.setLabel("PolarVonMises");
    this.setMaterialValues(new HashMap<String, Double>(11));
  }

  /**
   * Constructs a Polar Von Mises Material and sets its label to
   * "PolarVonMises".
   * 
   * @param elast The modulus of elasticity.
   * @param hardening The hardening modulus.
   * @param ni The Poisson's ratio.
   * @param fy The yielding stress .
   * @param alpha The proportionality coefficient among strain and stress
   *          antisymmetric tensors.
   * @param eta The proportionality coefficient among strain and couple-stress
   *          antisymmetric tensors.
   * @param lf The characteristic length of the Material to the bending.
   * @param lt The characteristic length of the Material to the torsion.
   */
  public PolarVonMises(double elast, double hardening, double ni, double fy, double alpha, double eta, double lf,
      double lt) {
    super();
    this.setLabel("PolarVonMises");
    this.setMaterialValues(new HashMap<String, Double>(11));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, hardening);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(ElastoPlasticMaterial.YIELDING, fy);
    this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
    this.setMaterialValues(MicromorphicMaterial.ETA, eta);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, lf);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, lt);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt() {
    /*
     * Returns the 6 x 6 matrix of material values
     * 
     * | E v v Lt eta eta | | v E v eta Lt eta | | v v E eta eta Lf | | Lf alpha
     * alpha G 0 0 | | alpha Lf alpha 0 G 0 | | alpha alpha Lf 0 0 G |
     */

    double elasticity = 0.0;
    double poisson = 0.0;
    double shearModulus = 0.0;
    double bendingLength = 0.0;
    double alpha = 0.0;
    double torsionLength = 0.0;
    double eta = 0.0;

    if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
      elasticity = this.getMaterialValues(Material.ELASTICITY);
    }

    if (this.getMaterialValues().containsKey(Material.POISSON)) {
      poisson = this.getMaterialValues(Material.POISSON);
    }

    if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
      shearModulus = this.getMaterialValues(Material.SHEAR_MODULUS);
    } else {
      shearModulus = this.getShearModulus();
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_BENDING)) {
      bendingLength = this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING);
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.ALPHA)) {
      alpha = this.getMaterialValues(MicromorphicMaterial.ALPHA);
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TORSION)) {
      torsionLength = this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION);
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.ETA)) {
      eta = this.getMaterialValues(MicromorphicMaterial.ETA);
    }

    IMatrix pt = new IMatrix(6, 6);

    pt.setElement(0, 0, elasticity);
    pt.setElement(0, 1, poisson);
    pt.setElement(0, 2, poisson);
    pt.setElement(0, 3, bendingLength);
    pt.setElement(0, 4, eta);
    pt.setElement(0, 5, eta);

    pt.setElement(1, 0, poisson);
    pt.setElement(1, 1, elasticity);
    pt.setElement(1, 2, poisson);
    pt.setElement(1, 3, eta);
    pt.setElement(1, 4, torsionLength);
    pt.setElement(1, 5, eta);

    pt.setElement(2, 0, poisson);
    pt.setElement(2, 1, poisson);
    pt.setElement(2, 2, elasticity);
    pt.setElement(2, 3, eta);
    pt.setElement(2, 4, eta);
    pt.setElement(2, 5, torsionLength);

    pt.setElement(3, 0, bendingLength);
    pt.setElement(3, 1, alpha);
    pt.setElement(3, 2, alpha);
    pt.setElement(3, 3, shearModulus);

    pt.setElement(4, 0, alpha);
    pt.setElement(4, 1, bendingLength);
    pt.setElement(4, 2, alpha);
    pt.setElement(4, 4, shearModulus);

    pt.setElement(5, 0, alpha);
    pt.setElement(5, 1, alpha);
    pt.setElement(5, 2, bendingLength);
    pt.setElement(5, 5, shearModulus);

    return pt;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new PolarVonMisesConstModel());
    al.add(new UCMSingleLoadingFunction());
    return al;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
    if (a instanceof PolarVonMisesConstModel) {
      return true;
    } else if (a instanceof UCMSingleLoadingFunction) {
      if (((UCMSingleLoadingFunction) a).getFilter() instanceof SLFEPCMMicropolarVonMises) {
        return true;
      }
    }
    return false;
  }

  /** {@inheritDoc} */
  @Override
  public double getBulkModulus() {
    return 0;
  }
}
