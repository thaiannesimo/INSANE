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

package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.material.Concrete;
import br.ufmg.dees.insane.materialMedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialMedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialMedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialMedia.material.PseudoRankineDamage;
import br.ufmg.dees.insane.materialMedia.material.Steel;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarMicroplaneDamage;

import org.apache.axiom.om.OMElement;

import java.util.ArrayList;
import java.util.Iterator;

import javax.xml.namespace.QName;

/**
 * @author Samuel Silva Penna
 *
 */
public class FillHEDSFromMaterialsData {

  /**
   * This method fill the material list.
   * 
   * @param materialListElement tag.
   * @param ns namespace.
   * @param heModel data structure.
   * @throws Exception e.
   */
  @SuppressWarnings("unchecked")
  public static void fillMaterialsListFromFile(HalfEdgeDataStructure heModel, OMElement materialListElement, String ns)
      throws Exception {
    // todos os labels dos materiais existentes no modelo.
    ArrayList<String> materialsList = new ArrayList<String>();
    String label = "";

    try {
      String text;
      OMElement xmlElement;

      // Read "<MaterialList ...>"
      if (!(materialListElement == null)) {
        Iterator<OMElement> materialListIter = materialListElement.getChildElements();
        while (materialListIter.hasNext()) {
          OMElement materialNode = (OMElement) materialListIter.next();

          // read each Material
          if (!(materialNode == null) && (materialNode.getLocalName().trim().equals("Material"))) {
            label = materialNode.getAttributeValue(new QName(null, "label")).trim();
            materialsList.add(label);

            String mat = materialNode.getAttributeValue(new QName(null, "class")).trim();
            heModel.setValue("Material" + "-" + label, mat);

            // read Material elements
            // Read "<Elasticity ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.ELASTICITY, Double.parseDouble(text));
            }
            // Read "<Elasticity22 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity22"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.ELASTICITY22, Double.parseDouble(text));
            }
            // Read "<Elasticity33 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity33"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.ELASTICITY33, Double.parseDouble(text));
            }
            // Read "<Poisson ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.POISSON, Double.parseDouble(text));
            }
            // Read "<Poisson12 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson12"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.POISSON12, Double.parseDouble(text));
            }
            // Read "<Poisson13 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson13"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.POISSON13, Double.parseDouble(text));
            }
            // Read "<Poisson21 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson21"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.POISSON21, Double.parseDouble(text));
            }
            // Read "<Poisson23 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson23"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.POISSON23, Double.parseDouble(text));
            }
            // Read "<Poisson31 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson31"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.POISSON31, Double.parseDouble(text));
            }
            // Read "<Poisson32 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson32"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.POISSON32, Double.parseDouble(text));
            }
            // Read "<ThermalCoeff ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ThermalCoeff"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.THERMAL_COEFF, Double.parseDouble(text));
            }
            // Read "<Density ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Density"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.DENSITY, Double.parseDouble(text));
            }
            // Read "<DampingFactor ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DampingFactor"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.DAMPING_FACTOR, Double.parseDouble(text));
            }
            // Read "<Ec0 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ec0"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.E_C0, Double.parseDouble(text));
            }
            // Read "<Ecm ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ecm"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.E_CM, Double.parseDouble(text));
            }
            // Read "<Fcm ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fcm"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.F_CM, Double.parseDouble(text));
            }
            // Read "<Dc1 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dc1"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.D_C1, Double.parseDouble(text));
            }
            // Read "<Dcu ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dcu"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.D_CU, Double.parseDouble(text));
            }
            // Read "<ShearModulus ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.SHEAR_MODULUS, Double.parseDouble(text));
            }
            // Read "<ShearModulus ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus13"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.SHEAR_MODULUS13, Double.parseDouble(text));
            }
            // Read "<ShearModulus ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus23"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.SHEAR_MODULUS23, Double.parseDouble(text));
            }
            // Read "<ShearFactor ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearFactor"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Material.SHEAR_FACTOR, Double.parseDouble(text));
            }
            // Read "<Yielding ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Steel.YIELDING, Double.parseDouble(text));
            }
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ElastoPlasticMaterial.YIELDING, Double.parseDouble(text));
            }
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicromorphicMaterial.YIELDING, Double.parseDouble(text));
            }
            // Read "<HardeningModulus ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningModulus"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ElastoPlasticMaterial.HARDENING_MODULUS, Double.parseDouble(text));
            }
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningModulus"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicromorphicMaterial.HARDENING_MODULUS, Double.parseDouble(text));
            }
            // Read "<Fck ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fck"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.F_CK, Double.parseDouble(text));
            }
            // Read "<Fc ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fc"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.F_C, Double.parseDouble(text));
            }
            // Read "<Ft ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ft"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.F_T, Double.parseDouble(text));
            }
            // Read "<Ftr1 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ftr1"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.F_T_R1, Double.parseDouble(text));
            }
            // Read "<Ftr3 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ftr3"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.F_T_R3, Double.parseDouble(text));
            }
            // Read "<lcs ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "lcs"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.L_C_S, Double.parseDouble(text));
            }
            // Read "<alpha ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "alpha"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + FractureMechanicsBasedMaterials.ALPHA, Double.parseDouble(text));
            }
            // Read "<sp1 ...>" "TrilinearMaterial"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "sp1"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + FractureMechanicsBasedMaterials.SP1, Double.parseDouble(text));
            }
            // Read "<sp2 ...>" "TrilinearMaterial"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "sp2"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + FractureMechanicsBasedMaterials.SP2, Double.parseDouble(text));
            }
            // Read "<ec ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ec"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.E_C, Double.parseDouble(text));
            }
            // Read "<et ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "et"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.E_T, Double.parseDouble(text));
            }
            // Read "<E0 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "E0"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.E0, Double.parseDouble(text));
            }
            // Read "<Es ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Es"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.E_S, Double.parseDouble(text));
            }
            // Read "<SurfaceShape ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SurfaceShape"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + PseudoRankineDamage.SURFACE_SHAPE, Double.parseDouble(text));
            }
            // Read "<gf ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "gf"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.GF, Double.parseDouble(text));
            }
            // Read "<beta ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + Concrete.BETA, Double.parseDouble(text));
            }
            // Read "<Alpha ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Alpha"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicromorphicMaterial.ALPHA, Double.parseDouble(text));
            }
            // Read "<Eta ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Eta"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicromorphicMaterial.ETA, Double.parseDouble(text));
            }
            // Read "<LengthBending ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthBending"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicromorphicMaterial.LENGTH_BENDING, Double.parseDouble(text));
            }
            // Read "<LengthTorsion ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthTorsion"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicromorphicMaterial.LENGTH_TORSION, Double.parseDouble(text));
            }
            // Read "<a1 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a1"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.A1, Double.parseDouble(text));
            }
            // Read "<p1 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p1"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.P1, Double.parseDouble(text));
            }
            // Read "<a ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.A, Double.parseDouble(text));
            }
            // Read "<b ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "b"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.B, Double.parseDouble(text));
            }
            // Read "<p ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.P, Double.parseDouble(text));
            }
            // Read "<q ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "q"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.Q, Double.parseDouble(text));
            }
            // Read "<a2 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a2"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.A2, Double.parseDouble(text));
            }
            // Read "<p2 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p2"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.P2, Double.parseDouble(text));
            }
            // Read "<a3 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a3"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.A3, Double.parseDouble(text));
            }
            // Read "<p3 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p3"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.P3, Double.parseDouble(text));
            }
            // Read "<etaO ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "etaO"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.ETAO, Double.parseDouble(text));
            }
            // Read "<ka ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ka"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.KA, Double.parseDouble(text));
            }
            // Read "<a3O ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a30"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.A30, Double.parseDouble(text));
            }
            // Read "<alfa ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Alfa"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.ALFA, Double.parseDouble(text));
            }
            // Read "<beta ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Beta"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.BETA, Double.parseDouble(text));
            }
            // Read "<k0 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "K0"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.KO, Double.parseDouble(text));
            }
            // Read "<ratio ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ratio"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicroplaneMaterial.RATIO, Double.parseDouble(text));
            }
            // Read "<C ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "C"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicromorphicMaterial.C, Double.parseDouble(text));
            }
            // Read "<H ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "H"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicromorphicMaterial.H, Double.parseDouble(text));
            }
            // Read "<LengthTension ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthTension"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + MicromorphicMaterial.LENGTH_TENSION, Double.parseDouble(text));
            }
            // Read "<AlfaStrainMic ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaStrainMic"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + StretchPolarMicroplaneDamage.ALFA_STRAIN, Double.parseDouble(text));
            }
            // Read "<AlfaCurvature ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaCurvature"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + StretchPolarMicroplaneDamage.ALFA_CURVATURE, Double.parseDouble(text));
            }
            // Read "<AlfaMicroexpansionGrad ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaMicroexpansionGrad"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD,
                  Double.parseDouble(text));
            }
            // Read "<BetaStrainMic ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaStrainMic"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + StretchPolarMicroplaneDamage.BETA_STRAIN, Double.parseDouble(text));
            }
            // Read "<BetaCurvature ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaCurvature"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + StretchPolarMicroplaneDamage.BETA_CURVATURE, Double.parseDouble(text));
            }
            // Read "<BetaMicroexpansionGrad ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaMicroexpansionGrad"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD,
                  Double.parseDouble(text));
            }
            // Read "<k0StrainMic ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0StrainMic"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + StretchPolarMicroplaneDamage.KO_STRAIN, Double.parseDouble(text));
            }
            // Read "<k0Curvature ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Curvature"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + StretchPolarMicroplaneDamage.KO_CURVATURE, Double.parseDouble(text));
            }
            // Read "<k0MicroexpansionGrad ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0MicroexpansionGrad"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD,
                  Double.parseDouble(text));
            }
            // Read "<AlfaStrain ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaStrain"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + PolarMicroplaneDamage.ALFA_STRAIN, Double.parseDouble(text));
            }
            // Read "<AlfaCurvature ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaCurvature"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + PolarMicroplaneDamage.ALFA_CURVATURE, Double.parseDouble(text));
            }
            // Read "<BetaStrain ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaStrain"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + PolarMicroplaneDamage.BETA_STRAIN, Double.parseDouble(text));
            }
            // Read "<BetaCurvature ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaCurvature"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + PolarMicroplaneDamage.BETA_CURVATURE, Double.parseDouble(text));
            }
            // Read "<k0Strain ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Strain"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + PolarMicroplaneDamage.KO_STRAIN, Double.parseDouble(text));
            }
            // Read "<k0Curvature ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Curvature"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + PolarMicroplaneDamage.KO_CURVATURE, Double.parseDouble(text));
            }
            // Read "<LC ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LC"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + FractureMechanicsBasedMaterials.H, Double.parseDouble(text));
            }
            // Read "<Bth ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Bth"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + FractureMechanicsBasedMaterials.BTH, Double.parseDouble(text));
            }
            // Read "<KAPPA_0 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.KAPPA_0, Double.parseDouble(text));
            }
            // Read "<KAPPA_0_T ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0_T"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.KAPPA_0_T, Double.parseDouble(text));
            }
            // Read "<KAPPA_0_C ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0_C"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.KAPPA_0_C, Double.parseDouble(text));
            }

            // Read "<E2 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "E2"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + FractureMechanicsBasedMaterials.E2, Double.parseDouble(text));
            }
            // Read "<Kc ...>" used in materials FMBMCarreira
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KC"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + FractureMechanicsBasedMaterials.KC, Double.parseDouble(text));
            }
            // Read "<Kt ...>" used in materials FMBMCarreira
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KT"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + FractureMechanicsBasedMaterials.KT, Double.parseDouble(text));
            }
            // Read "<Betha ...>" used in materials DamageMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.BETHA, Double.parseDouble(text));
            }

            // Read "<Betha_T ...>" used in materials DamageMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha_T"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.BETHA_T, Double.parseDouble(text));
            }

            // Read "<Betha_C ...>" used in materials DamageMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha_C"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.BETHA_C, Double.parseDouble(text));
            }

            // Read "<Aph ...>" used in materials DamageMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.ALPHA, Double.parseDouble(text));
            }
            // Read "<Aph_T ...>" used in materials DamageMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph_T"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.ALPHA_T, Double.parseDouble(text));
            }
            // Read "<Aph_C ...>" used in materials DamageMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph_C"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.ALPHA_C, Double.parseDouble(text));
            }
            // Read "<KAPPA_0 ...>" used in materials DamageMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ExponentialDamage.KAPPA_0, Double.parseDouble(text));
            }
            // Read "<FractureEnergy ...>" used in materials
            // ConcreteCohesiveCrack
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "FractureEnergy"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ConcreteCohesiveCrack.FRACTURE_ENERGY, Double.parseDouble(text));
            }
            // Read "<TensileStrength ...>" used in materials
            // ConcreteCohesiveCrack
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "TensileStrength"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ConcreteCohesiveCrack.TENSILE_STRENGTH, Double.parseDouble(text));
            }
            // Read "<InitialCrackShearStiffness ...>" used in
            // materials
            // ConcreteCohesiveCrack
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "InitialCrackShearStiffness"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS,
                  Double.parseDouble(text));
            }
          } // end of read each Material
        } // end of while (materialListIter.hasNext())
        heModel.setValue("MaterialsList", materialsList);
      } // end of MaterialListElement
    } catch (Exception e) {
      System.out.println("Erro fill material");
    }
  }

}
