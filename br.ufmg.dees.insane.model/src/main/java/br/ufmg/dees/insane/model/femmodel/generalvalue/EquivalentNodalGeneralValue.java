/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.femmodel.generalvalue;

import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.GFemSolid;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Hexahedral;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class to obtain the equivalent nodal values associated with a dual value prescribed in an
 * element.
 * 
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since May 2011
 * @see Element
 * @see ElementValue
 */
public abstract class EquivalentNodalGeneralValue {

  private Element element;
  private ElementValue elmValue;

  /**
   * The Constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param value The dual value prescribed in the element
   */
  public EquivalentNodalGeneralValue(Element element, ElementValue value) {
    this.element = element;
    this.elmValue = value;
  }

  /**
   * Obtains the equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  public IVector getEquivalentNodalValues() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();

    IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) this.elmValue.getShape())
        .getIntegrationPointsNaturalCoords();
    IVector integrationPointsWeights = ((NaturalCoordsShape) this.elmValue.getShape()).getIntegrationPointsWeights();

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural coordinates in the
                                                                   // parent element system

      IMatrix n = this.getStateVariableFunctionMatrix(rst);

      IVector value = this.getValueVector(naturalCoords); // Value vector as an interpolation of the
                                                          // value function

      double j = this.getTransformationFactor(naturalCoords); // The transformation factor between
                                                              // global and value natural system

      if (element.getAnalysisModel() instanceof Axisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }
      n.transpose();
      IVector feqi = n.mul(value);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    return feq;
  }

  /**
   * Obtains the equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  public IVector getGFemEquivalentNodalValues() {

    IVector feq;
    if (((GFemElement) this.element).isStep3()) {
      feq = new IVector(((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom());
    } else {
      feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    }

    // IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
          ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
          cont++;
        }
      }
      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
          cont++;
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      IntegrationPoint ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
      }
      ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
            ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
            ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
            cont++;
          }
        }
      }

      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
            cont++;
          }
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      IntegrationPoint ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
        ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
      }

      ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural coordinates in the
                                                                   // parent element system

      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

      double j = this.getTransformationFactor(naturalCoords); // The transformation factor between
                                                              // global and value natural system

      if (element.getAnalysisModel() instanceof Axisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }
      if (this.element instanceof Tetrahedral) {
        j = j / 6;
      }

      IVector value = this.getValueVector(naturalCoords); // Value vector as an interpolation of the
                                                          // value function

      n.transpose();
      IVector feqi = n.mul(value);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    return feq;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IVector getGFemEquivalentNodalValuesFromElement() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    /*   if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }*/ //comentado pelo da karla
    
    //Novo Karla incio 
    
    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStress)) {
		nrowns = 1;
		ncol = iO;
	}
	
	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStrain)) {
		nrowns = 1;
		ncol = iO;
	}
	
	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemSolid)) {
		nrowns = 2;
		ncol = iO * iO;
	}
	//Novo Karla fim

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    /*
    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      // if (boundaryInfo.size()==4){
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
      // }
      // if (boundaryInfo.size()==3){
      // IntegrationPoint ip = new AreaGaussPoint();
      // for (int m = 0; m < (iO); m++) {
      // ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      // }
      //
      // for (int m = 0; m < (iO); m++) {
      // weight.setElement(m, ip.getWeight(iO - 1, m));
      // }
      // }
    }*/
    
  //Novo Karla incio 
	
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStress)) {
  			IntegrationPoint ip = new GaussPoint();
  			for (int m = 0; m < (iO); m++) {
  				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
  			}

  			for (int m = 0; m < (iO); m++) {
  				weight.setElement(m, ip.getWeight(iO - 1, m));
  			}
  		}
  		
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStrain)) {
  			IntegrationPoint ip = new GaussPoint();
  			for (int m = 0; m < (iO); m++) {
  				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
  			}

  			for (int m = 0; m < (iO); m++) {
  				weight.setElement(m, ip.getWeight(iO - 1, m));
  			}
  		}
  		
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemSolid)) {
  			IntegrationPoint ip = new GaussPoint();
  			int cont = 0;
  			for (int m = 0; m < (iO); m++) {
  				for (int q = 0; q < (iO); q++) {
  					ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
  					ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
  					cont++;
  				}
  			}
  			cont = 0;
  			for (int m = 0; m < (iO); m++) {
  				for (int q = 0; q < (iO); q++) {
  					weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
  					cont++;
  				}
  			}
  		}
  		
  		//Novo Karla fim

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
          ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
          cont++;
        }
      }
      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
          cont++;
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      IntegrationPoint ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
      }
      ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
            ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
            ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
            cont++;
          }
        }
      }

      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
            cont++;
          }
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      IntegrationPoint ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
        ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
      }

      ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element)
        .getElementValues("BOUNDARY_INFORMATION"));

    // if quadrilateral (boundaryInfo with 4 values)
    if (boundaryInfo.size() == 4) {
      if (boundaryInfo.get(0) == 3) {
        // first edge
        IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq1.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = -1;

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);

          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), cN);
          // double j = this.getTransformationFactor(naturalCoords);
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq1.add(feqi);
        }
        // System.out.println("face1");
        // System.out.println(feq1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IVector feq2 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq2.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = 1;
          rst[1] = naturalCoords[0];

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq2.add(feqi);
        }
        // System.out.println("face2");
        // System.out.println(feq2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IVector feq3 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq3.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = 1;

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq3.add(feqi);
        }
        // System.out.println("face3");
        // System.out.println(feq3);
      }

      if (boundaryInfo.get(3) == 3) {
        // forth edge
        IVector feq4 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq4.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = -1;
          rst[1] = naturalCoords[0];

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando vari�vel no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          double j = Math.abs(p3.distance(p0) / 2);

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq4.add(feqi);
        }
        // System.out.println("face4");
        // System.out.println(feq4);
      }
    }
    // end if quadrilateral (boundaryInfo with 4 values)

    // if triangular (boundaryInfo with 3 values)
    if (boundaryInfo.size() == 3) {
      if (boundaryInfo.get(0) == 3) {
        // first edge
        IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq1.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em
          // coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);

          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), cN);
          // double j = this.getTransformationFactor(naturalCoords);
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq1.add(feqi);
        }
        // System.out.println("face1");
        // System.out.println(feq1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IVector feq2 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq2.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq2.add(feqi);
        }
        // System.out.println("face2");
        // System.out.println(feq2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IVector feq3 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq3.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          // A-transforma coordenadas locais do elemento local em
          // coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(0).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq3.add(feqi);
        }
        // System.out.println("face3");
        // System.out.println(feq3);
      }

    }
    // end if triangular (boundaryInfo with 4 values)
    
  //Novo Karla
	
  		// if hexaedral (boundaryInfo with 6 values)
  		if (boundaryInfo.size() == 6) {
  			if (boundaryInfo.get(0) == 3) {
  				// first edge
  				IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
  				feq1.zero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = naturalCoords[0];
  					rst[1] = -1;
  					rst[2] = naturalCoords[1];

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  					// A-transforma coordenadas locais do elemento local em
  					// coordenadas globais

  					// 1-pega o shape original(vai ser util para o calculo da
  					// transferencia de informacoes entre coordenadas globais e
  					// locais)
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

  					// 3-calcula o valor em coordenadas globais as coordenadas
  					// do ponto de gauss
  					IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
  					IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
  					glCoordFromLocalElemOld.mult(femShapeFunction, cN);

  					IVector glCoordFromLocalElem = new IVector(3);
  					for (int a = 0; a < 3; a++) {
  						glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
  					}

  					// B-pega essas coordenadas globais e transforma em
  					// coordenadas locais do elemento global
  					IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
  					GFemElement masterElement = (GFemElement) this.element.getElementValues("GLOBAL_ELEMENT");
  					double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
  					masterElement.setElementValues(masterElement.STEP_GL, 2);
  					Shape masterShape = masterElement.getShape();
  					IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
  					IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
  					IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
  					
  					// pega deslocamentos nodais do elemento mestre
  					IVector nodalDisplacementOnDoubleVec = new IVector(masterElement.getStateVariables());
  					// Function displacement on prescribed naturalCoordinate
  					IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);
  					
//  							IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//  							for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//  								nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//  								nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//  							}
  //
//  							IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

  					// double j =
  					// this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
  					// cN), cN);
  					// double j = this.getTransformationFactor(naturalCoords);
  					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
  					IPoint3d p4 = this.element.getIncidence().get(4).getPoint();
  					IPoint3d p5 = this.element.getIncidence().get(5).getPoint();
  					double a = Math.abs(p4.distance(p5) / 2);
  					double b = Math.abs(p4.distance(p0) / 2); 
  					
  					double j = a*b;
  					
  				/*	IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					n.transpose();
  					IVector feqi = n.mul(displacementOnPoint);
  					
  					feqi.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					feq.add(feqi); // adds the contribution of each Gauss point
  					// for this edge
  					feq1.add(feqi);
  				}
  				// System.out.println("face1");
  				// System.out.println(feq1);
  			}

  			if (boundaryInfo.get(1) == 3) {
  				// second edge
  				IVector feq2 = new IVector(this.element.getNumberOfDegreesOfFreedom());
  				feq2.zero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = 1;
  					rst[1] = naturalCoords[0];
  					rst[2] = naturalCoords[1];

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  					// A-transforma coordenadas locais do elemento local em
  					// coordenadas globais

  					// 1-pega o shape original
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

  					// 3-calcula o valor em coordenadas globais as coordenadas
  					// do ponto de gauss
  					IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
  					glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

  					IVector glCoordFromLocalElem = new IVector(3);
  					for (int a = 0; a < 3; a++) {
  						glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
  					}

  					// B-pega essas coordenadas globais e transforma em
  					// coordenadas locais do elemento global
  					IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
  					GFemElement masterElement = (GFemElement) this.element.getElementValues("GLOBAL_ELEMENT");
  					double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
  					masterElement.setElementValues(masterElement.STEP_GL, 2);
  					Shape masterShape = masterElement.getShape();
  					IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
  					IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
  					IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
  					
  					// pega deslocamentos nodais do elemento mestre
  					IVector nodalDisplacementOnDoubleVec = new IVector(masterElement.getStateVariables());
  					// Function displacement on prescribed naturalCoordinate
  					IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);

//  							// pega deslocamentos nodais do elemento mestre
//  							double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//  							IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//  							for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//  								nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//  								nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//  							}
  //
//  							// multiplica o N do elemento pelo deslocamento nodal,
//  							// utilizando vari�vel no N o ponto encontrado acima
//  							Shape masterShape = masterElement.getShape();
//  							//IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//  							IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//  							IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

  					IPoint3d p6 = this.element.getIncidence().get(6).getPoint();
  					IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
  					IPoint3d p5 = this.element.getIncidence().get(5).getPoint();
  					double a = Math.abs(p5.distance(p1) / 2);
  					double b = Math.abs(p5.distance(p6) / 2); 
  					
  					double j = a*b;
  					
  				/*	IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					n.transpose();
  					IVector feqi = n.mul(displacementOnPoint);
  					
  					feqi.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					feq.add(feqi); // adds the contribution of each Gauss point
  					// for this edge
  					feq2.add(feqi);
  				}
  				// System.out.println("face2");
  				// System.out.println(feq2);
  			}

  			if (boundaryInfo.get(2) == 3) {
  				// third edge
  				IVector feq3 = new IVector(this.element.getNumberOfDegreesOfFreedom());
  				feq3.zero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = naturalCoords[0];
  					rst[1] = 1;
  					rst[2] = naturalCoords[1];

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  					// A-transforma coordenadas locais do elemento local em
  					// coordenadas globais

  					// 1-pega o shape original
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

  					// 3-calcula o valor em coordenadas globais as coordenadas
  					// do ponto de gauss
  					IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
  					glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

  					IVector glCoordFromLocalElem = new IVector(3);
  					for (int a = 0; a < 3; a++) {
  						glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
  					}

  					// B-pega essas coordenadas globais e transforma em
  					// coordenadas locais do elemento global
  					IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
  					GFemElement masterElement = (GFemElement) this.element.getElementValues("GLOBAL_ELEMENT");
  					double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
  					masterElement.setElementValues(masterElement.STEP_GL, 2);
  					Shape masterShape = masterElement.getShape();
  					IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
  					IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
  					IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
  					
  					// pega deslocamentos nodais do elemento mestre
  					IVector nodalDisplacementOnDoubleVec = new IVector(masterElement.getStateVariables());
  					// Function displacement on prescribed naturalCoordinate
  					IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);

//  							// pega deslocamentos nodais do elemento mestre
//  							double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//  							IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//  							for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//  								nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//  								nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//  							}
  //
//  							// multiplica o N do elemento pelo deslocamento nodal,
//  							// utilizando vari�vel no N o ponto encontrado acima
//  							Shape masterShape = masterElement.getShape();
//  							//	IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//  							IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//  							IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

  					IPoint3d p7 = this.element.getIncidence().get(7).getPoint();
  					IPoint3d p6 = this.element.getIncidence().get(6).getPoint();
  					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
  					double a = Math.abs(p7.distance(p6) / 2);
  					double b = Math.abs(p7.distance(p3) / 2); 
  					
  					double j = a*b;
  					
  			/*		IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					n.transpose();
  					IVector feqi = n.mul(displacementOnPoint);
  					
  					feqi.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					feq.add(feqi); // adds the contribution of each Gauss point
  					// for this edge
  					feq3.add(feqi);
  				}
  				// System.out.println("face3");
  				// System.out.println(feq3);
  			}

  			if (boundaryInfo.get(3) == 3) {
  				// forth edge
  				IVector feq4 = new IVector(this.element.getNumberOfDegreesOfFreedom());
  				feq4.zero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = -1;
  					rst[1] = naturalCoords[0];
  					rst[2] = naturalCoords[1];

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  					// A-transforma coordenadas locais do elemento local em
  					// coordenadas globais

  					// 1-pega o shape original
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

  					// 3-calcula o valor em coordenadas globais as coordenadas
  					// do ponto de gauss
  					IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
  					glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

  					IVector glCoordFromLocalElem = new IVector(3);
  					for (int a = 0; a < 3; a++) {
  						glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
  					}


  					// B-pega essas coordenadas globais e transforma em
  					// coordenadas locais do elemento global
  					IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
  					GFemElement masterElement = (GFemElement) this.element.getElementValues("GLOBAL_ELEMENT");
  					double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
  					masterElement.setElementValues(masterElement.STEP_GL, 2);
  					Shape masterShape = masterElement.getShape();
  					IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
  					IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
  					IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
  					
  					// pega deslocamentos nodais do elemento mestre
  					IVector nodalDisplacementOnDoubleVec = new IVector(masterElement.getStateVariables());
  					// Function displacement on prescribed naturalCoordinate
  					IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);

//  							// pega deslocamentos nodais do elemento mestre
//  							double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//  							IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//  							for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//  								nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//  								nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//  							}
  //
//  							// multiplica o N do elemento pelo deslocamento nodal,
//  							// utilizando vari�vel no N o ponto encontrado acima
//  							Shape masterShape = masterElement.getShape();
//  							//					IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//  							IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//  							IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

  					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
  					IPoint3d p4 = this.element.getIncidence().get(4).getPoint();
  					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
  					double a = Math.abs(p0.distance(p4) / 2);
  					double b = Math.abs(p0.distance(p3) / 2); 
  					
  					double j = a*b;
  					
  					/*IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					n.transpose();
  					IVector feqi = n.mul(displacementOnPoint);
  					
  					feqi.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					feq.add(feqi); // adds the contribution of each Gauss point
  					// for this edge
  					feq4.add(feqi);
  				}
  				// System.out.println("face4");
  				// System.out.println(feq4);
  			}
  		
  		if (boundaryInfo.get(4) == 3) {
  			// fifth edge
  			IVector feq4 = new IVector(this.element.getNumberOfDegreesOfFreedom());
  			feq4.zero();
  			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  				double[] rst = new double[3];
  				rst[0] = naturalCoords[0];
  				rst[1] = naturalCoords[1];
  				rst[2] = -1;

  				IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  				// A-transforma coordenadas locais do elemento local em
  				// coordenadas globais

  				// 1-pega o shape original
  				Shape localShape = this.element.getShape().getOriginalShape();

  				// 2-paga coordenadas nodais
  				IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

  				// 3-calcula o valor em coordenadas globais as coordenadas
  				// do ponto de gauss
  				IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
  				glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

  				IVector glCoordFromLocalElem = new IVector(3);
  				for (int a = 0; a < 3; a++) {
  					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
  				}


  				// B-pega essas coordenadas globais e transforma em
  				// coordenadas locais do elemento global
  				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
  				GFemElement masterElement = (GFemElement) this.element.getElementValues("GLOBAL_ELEMENT");
  				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
  				masterElement.setElementValues(masterElement.STEP_GL, 2);
  				Shape masterShape = masterElement.getShape();
  				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
  				IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
  				IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
  				
  				// pega deslocamentos nodais do elemento mestre
  				IVector nodalDisplacementOnDoubleVec = new IVector(masterElement.getStateVariables());
  				// Function displacement on prescribed naturalCoordinate
  				IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);

//  						// pega deslocamentos nodais do elemento mestre
//  						double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//  						IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//  						for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//  							nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//  							nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//  						}
  //
//  						// multiplica o N do elemento pelo deslocamento nodal,
//  						// utilizando vari�vel no N o ponto encontrado acima
//  						Shape masterShape = masterElement.getShape();
//  						//					IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//  						IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//  						IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

  				IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
  				IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
  				IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
  				double a = Math.abs(p0.distance(p1) / 2);
  				double b = Math.abs(p0.distance(p3) / 2); 
  				
  				double j = a*b;
  				
  				/*IMatrix j = new IMatrix(2,2);
  				
  				j.setElement(0, 0, a);
  				j.setElement(0, 1, 0);
  				j.setElement(1, 0, 0);
  				j.setElement(1, 1, b);*/

  				n.transpose();
  				IVector feqi = n.mul(displacementOnPoint);
  				
  				feqi.scale(integrationPointsWeights.getElement(i)*(j));
  				
  				feq.add(feqi); // adds the contribution of each Gauss point
  				// for this edge
  				feq4.add(feqi);
  			}
  			// System.out.println("face4");
  			// System.out.println(feq4);
  		}
  		
  		if (boundaryInfo.get(5) == 3) {
  			// sixth edge
  			IVector feq4 = new IVector(this.element.getNumberOfDegreesOfFreedom());
  			feq4.zero();
  			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  				double[] rst = new double[3];
  				rst[0] = naturalCoords[0];
  				rst[1] = naturalCoords[1];
  				rst[2] = 1;

  				IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  				// A-transforma coordenadas locais do elemento local em
  				// coordenadas globais

  				// 1-pega o shape original
  				Shape localShape = this.element.getShape().getOriginalShape();

  				// 2-paga coordenadas nodais
  				IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

  				// 3-calcula o valor em coordenadas globais as coordenadas
  				// do ponto de gauss
  				IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
  				glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

  				IVector glCoordFromLocalElem = new IVector(3);
  				for (int a = 0; a < 3; a++) {
  					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
  				}


  				// B-pega essas coordenadas globais e transforma em
  				// coordenadas locais do elemento global
  				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
  				GFemElement masterElement = (GFemElement) this.element.getElementValues("GLOBAL_ELEMENT");
  				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
  				masterElement.setElementValues(masterElement.STEP_GL, 2);
  				Shape masterShape = masterElement.getShape();
  				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
  				IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
  				IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
  				
  				// pega deslocamentos nodais do elemento mestre
  				IVector nodalDisplacementOnDoubleVec = new IVector(masterElement.getStateVariables());
  				// Function displacement on prescribed naturalCoordinate
  				IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);

//  						// pega deslocamentos nodais do elemento mestre
//  						double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//  						IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//  						for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//  							nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//  							nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//  						}
  //
//  						// multiplica o N do elemento pelo deslocamento nodal,
//  						// utilizando vari�vel no N o ponto encontrado acima
//  						Shape masterShape = masterElement.getShape();
//  						//					IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//  						IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//  						IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

  				IPoint3d p4 = this.element.getIncidence().get(0).getPoint();
  				IPoint3d p5 = this.element.getIncidence().get(1).getPoint();
  				IPoint3d p7 = this.element.getIncidence().get(3).getPoint();
  				double a = Math.abs(p4.distance(p5) / 2);
  				double b = Math.abs(p4.distance(p7) / 2); 
  				
  				double j = a*b;
  				
  				/*IMatrix j = new IMatrix(2,2);
  				
  				j.setElement(0, 0, a);
  				j.setElement(0, 1, 0);
  				j.setElement(1, 0, 0);
  				j.setElement(1, 1, b);*/

  				n.transpose();
  				IVector feqi = n.mul(displacementOnPoint);
  				
  				feqi.scale(integrationPointsWeights.getElement(i)*(j));
  				
  				feq.add(feqi); // adds the contribution of each Gauss point
  				// for this edge
  				feq4.add(feqi);
  			}
  		}
  	}
  		
  		// end if hexaedral (boundaryInfo with 6 values)
  				
  		// Fim Novo Karla	


    return feq;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IVector getGFemEquivalentNodalValuesFromElement3() {

    GFemElement fatherElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));

    IVector feq = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
    feq.zero();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
          ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
          cont++;
        }
      }
      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
          cont++;
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      IntegrationPoint ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
      }
      ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
            ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
            ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
            cont++;
          }
        }
      }

      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
            cont++;
          }
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      IntegrationPoint ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
        ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
      }

      ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    // ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>)
    // ((GFemElement)this.element).getElementValues("BOUNDARY_INFORMATION"));

    ArrayList<Integer> boundaryInfo3 = new ArrayList<Integer>();
    if (this.element.getLabel().equalsIgnoreCase("E5")) {
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
    } else {
      boundaryInfo3 = ((ArrayList<Integer>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));
    }

    if (boundaryInfo3.get(0) == 3) {
      // first edge
      IVector feq1 = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
      feq1.zero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = naturalCoords[0];
        rst[1] = -1;

        // deslocamentos nodais do elemento filho
        double[] nodalDisplacementOnDouble = this.element.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        // multiplica o N do elemento filho pelo deslocamento nodal, utilizando variável no N o
        // ponto encontrado acima
        // Shape sonShape = this.element.getShape();
        // IMatrix shapeFunction = ((EnrichedShape) sonShape).getShapeFunction(rst, this.element);

        // dissimulation for take shape with localElementPU
        fatherElement.setElementValues(GFemElement.STEP_GL, 2);
        IMatrix shapeFunction = ((EnrichedShape) this.element.getShape()).getShapeFunction(rst, this.element);
        fatherElement.setElementValues(GFemElement.STEP_GL, 3);
        // end dissimulation

        // encontra o deslocamento no ponto de gauss
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
        IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
        double j = p0.distance(p1) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(displacementOnPoint);
        feqi.scale(integrationPointsWeights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for this edge
        feq1.add(feqi);
      }
    }
    if (boundaryInfo3.get(1) == 3) {
      // first edge
      IVector feq1 = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
      feq1.zero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = 1;
        rst[1] = naturalCoords[0];

        // deslocamentos nodais do elemento filho
        double[] nodalDisplacementOnDouble = this.element.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        // multiplica o N do elemento filho pelo deslocamento nodal, utilizando variável no N o
        // ponto encontrado acima
        // Shape sonShape = this.element.getShape();
        // IMatrix shapeFunction = ((EnrichedShape) sonShape).getShapeFunction(rst, this.element);

        // dissimulation for take shape with localElementPU
        fatherElement.setElementValues(GFemElement.STEP_GL, 2);
        IMatrix shapeFunction = ((EnrichedShape) this.element.getShape()).getShapeFunction(rst, this.element);
        fatherElement.setElementValues(GFemElement.STEP_GL, 3);
        // end dissimulation

        // encontra o deslocamento no ponto de gauss
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
        IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
        double j = p1.distance(p2) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(displacementOnPoint);
        feqi.scale(integrationPointsWeights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for this edge
        feq1.add(feqi);
      }
    }
    if (boundaryInfo3.get(2) == 3) {
      // first edge
      IVector feq1 = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
      feq1.zero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = naturalCoords[0];
        rst[1] = 1;

        // deslocamentos nodais do elemento filho
        double[] nodalDisplacementOnDouble = this.element.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        // multiplica o N do elemento filho pelo deslocamento nodal, utilizando variável no N o
        // ponto encontrado acima
        // Shape sonShape = this.element.getShape();
        // IMatrix shapeFunction = ((EnrichedShape) sonShape).getShapeFunction(rst, this.element);

        // dissimulation for take shape with localElementPU
        fatherElement.setElementValues(GFemElement.STEP_GL, 2);
        IMatrix shapeFunction = ((EnrichedShape) this.element.getShape()).getShapeFunction(rst, this.element);
        fatherElement.setElementValues(GFemElement.STEP_GL, 3);
        // end dissimulation

        // encontra o deslocamento no ponto de gauss
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
        IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
        double j = p2.distance(p3) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(displacementOnPoint);
        feqi.scale(integrationPointsWeights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for
        // this edge
        feq1.add(feqi);
      }
    }
    if (boundaryInfo3.get(3) == 3) {
      // first edge
      IVector feq1 = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
      feq1.zero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = -1;
        rst[1] = naturalCoords[0];

        // deslocamentos nodais do elemento filho
        double[] nodalDisplacementOnDouble = this.element.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        // multiplica o N do elemento filho pelo deslocamento nodal, utilizando variável no N o
        // ponto encontrado acima
        // Shape sonShape = this.element.getShape();
        // IMatrix shapeFunction = ((EnrichedShape) sonShape).getShapeFunction(rst, this.element);

        // dissimulation for take shape with localElementPU
        fatherElement.setElementValues(GFemElement.STEP_GL, 2);
        IMatrix shapeFunction = ((EnrichedShape) this.element.getShape()).getShapeFunction(rst, this.element);
        fatherElement.setElementValues(GFemElement.STEP_GL, 3);
        // end dissimulation

        // encontra o deslocamento no ponto de gauss
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
        IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
        double j = p3.distance(p0) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(displacementOnPoint);
        feqi.scale(integrationPointsWeights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for
        // this edge
        feq1.add(feqi);
      }
    }

    return feq;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IVector getCauchyIntegral() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    /*if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }*/
  //Novo Karla incio 
	
  	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStress)) {
  		nrowns = 1;
  		ncol = iO;
  	}
  		
  	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStrain)) {
  		nrowns = 1;
  		ncol = iO;
  	}
  		
  	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemSolid)) {
  		nrowns = 2;
  		ncol = iO * iO;
  	}
  		
  	//Novo Karla fim


    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    /*if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }*/

	//Novo Karla incio 
	
	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStress)) {
		IntegrationPoint ip = new GaussPoint();
		for (int m = 0; m < (iO); m++) {
			ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
		}

		for (int m = 0; m < (iO); m++) {
			weight.setElement(m, ip.getWeight(iO - 1, m));
		}
	}
	
	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStrain)) {
		IntegrationPoint ip = new GaussPoint();
		for (int m = 0; m < (iO); m++) {
			ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
		}

		for (int m = 0; m < (iO); m++) {
			weight.setElement(m, ip.getWeight(iO - 1, m));
		}
	}
	
	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemSolid)) {
		IntegrationPoint ip = new GaussPoint();
		int cont = 0;
		for (int m = 0; m < (iO); m++) {
			for (int q = 0; q < (iO); q++) {
				ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
				ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
				cont++;
			}
		}
		cont = 0;
		for (int m = 0; m < (iO); m++) {
			for (int q = 0; q < (iO); q++) {
				weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
				cont++;
			}
		}
	}
			
	//Novo Karla fim


    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element)
        .getElementValues("BOUNDARY_INFORMATION"));
//0    double kappa = (double) this.element.getElementValues("kappaParameter");
    
    

    // If Quadrilateral
    if (boundaryInfo.size() == 4) {
    	
    	// Inicio Karla Novo
		IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
		IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
		IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
		IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
		
// Fim Karla Novo

      if (boundaryInfo.get(0) == 5) {

        // first edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = -1;

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
     //      displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p1.getX() - p0.getX());
          // directionVector.setElement(1, p1.getY() - p0.getY());
          // //normalizing the vector
          // directionVector.normalize();
          // double ctrlC = directionVector.getElement(0);
          // directionVector.setElement(0, directionVector.getElement(1));
          // directionVector.setElement(1, -ctrlC);

          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 0);
          directionVector.setElement(1, -1);

          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);
          
       //   IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
       //   IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for
          // this edge
        }
      }

      if (boundaryInfo.get(1) == 5) {

        // second edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = 1;
          rst[1] = naturalCoords[0];

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
    //      displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p1.getX() - p2.getX());
          // directionVector.setElement(1, p1.getY() - p2.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

       //   IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
        //  IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
        }
      }

      if (boundaryInfo.get(2) == 5) {

        // first edge
        IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq1.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = 1;

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
        //   displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p2.getX() - p3.getX());
          // directionVector.setElement(1, p2.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 0);
          directionVector.setElement(1, 1);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

      //    IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
       //   IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
        }
      }

      if (boundaryInfo.get(3) == 5) {

        // first edge
        IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq1.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = -1;
          rst[1] = naturalCoords[0];

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
      //     displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p0.getX() - p3.getX());
          // directionVector.setElement(1, p0.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, -1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

    //      IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
    //      IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p3.distance(p0) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
        }
      }

    }
    // If Triangular
    
    
    
    
    
    else if (boundaryInfo.size() == 3) {
      if (boundaryInfo.get(0) == 5) {

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
       //   displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p0.getX() - p3.getX());
          // directionVector.setElement(1, p0.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, -1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
          double j = p0T.distance(p1T) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
        }
      }

      if (boundaryInfo.get(1) == 5) {
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();

          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
      //     displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p0.getX() - p3.getX());
          // directionVector.setElement(1, p0.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, -1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
          double j = p1T.distance(p2T) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
        }
      }

      if (boundaryInfo.get(2) == 5) {
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
    //       displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p0.getX() - p3.getX());
          // directionVector.setElement(1, p0.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, -1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
          IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
          double j = p2T.distance(p0T) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
        }
      }

    }

  //Incio Karla Novo	
	
    if (boundaryInfo.size() == 6) {
    	
    	IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
    	IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
    	IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
    	IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
    	IPoint3d p4 = this.element.getIncidence().get(4).getPoint();
    	IPoint3d p5 = this.element.getIncidence().get(5).getPoint();
    	IPoint3d p6 = this.element.getIncidence().get(6).getPoint();
    	IPoint3d p7 = this.element.getIncidence().get(7).getPoint();
    		
    		if (boundaryInfo.get(0) == 5) {

    			// first edge
    			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
    				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

    				double[] rst = new double[3];
    				rst[0] = naturalCoords[0];
    				rst[1] = -1;
    				rst[2] = naturalCoords[1];

    				IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

    				// A-transforma coordenadas locais do elemento local em
    				// coordenadas globais

    				// 1-pega o shape original(vai ser util para o calculo da
    				// transferencia de informacoes entre coordenadas globais e
    				// locais)
    				Shape localShape = this.element.getShape().getOriginalShape();

    				// 2-paga coordenadas nodais
    				IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

    				// 3-calcula o valor em coordenadas globais as coordenadas do
    				// ponto de gauss
    				IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
    				IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
    				glCoordFromLocalElemOld.mult(femShapeFunction, cN);

    				IVector glCoordFromLocalElem = new IVector(3);
//    				for (int a = 0; a < 2; a++) {
//    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
//    				}
//    				glCoordFromLocalElem.setElement(2, 0);
    //
//    				// B-pega essas coordenadas globais e transforma em coordenadas
//    				// locais do elemento global
//    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
//    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
//    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    //
//    				// pega deslocamentos nodais do elemento mestre
//    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//    				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//    				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//    					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//    					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//    				}
    //
//    				// multiplica o N do elemento pelo deslocamento nodal,
//    				// utilizando vari�vel no N o ponto encontrado acima
//    				Shape masterShape = masterElement.getShape();
//    				//				IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//    				IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
    				for (int a = 0; a < 3; a++) {
    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
    				}

    				// B-pega essas coordenadas globais e transforma em
    				// coordenadas locais do elemento global
    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    				masterElement.setElementValues(masterElement.STEP_GL, 2);
    				Shape masterShape = masterElement.getShape();
    				//IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
    				IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    				IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
    				
    				// pega deslocamentos nodais do elemento mestre
    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
    				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
    				// Function displacement on prescribed naturalCoordinate
    				IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    				//displacementOnPoint.scale(kappa);

    				// C-calculing traction
    				// IVector directionVector = new IVector(2);
    				// directionVector.setElement(0, p1.getX() - p0.getX());
    				// directionVector.setElement(1, p1.getY() - p0.getY());
    				// //normalizing the vector
    				// directionVector.normalize();
    				// double ctrlC = directionVector.getElement(0);
    				// directionVector.setElement(0, directionVector.getElement(1));
    				// directionVector.setElement(1, -ctrlC);

    				IVector directionVector = new IVector(3);
    				directionVector.setElement(0, 0);
    				directionVector.setElement(1, -1);
    				directionVector.setElement(2, 0);

    				IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

    				double a = Math.abs(p4.distance(p5) / 2);
    				double b = Math.abs(p4.distance(p0) / 2); 
    				
    				double j = a*b;
    				
    		/*		IMatrix j = new IMatrix(2,2);
    				
    				j.setElement(0, 0, a);
    				j.setElement(0, 1, 0);
    				j.setElement(1, 0, 0);
    				j.setElement(1, 1, b);*/
    				
    				n.transpose();
    				IVector feqi = n.mul(traction.add2(displacementOnPoint));
    				
    				feqi.scale(integrationPointsWeights.getElement(i)*(j));
    				
    				feq.add(feqi); // adds the contribution of each Gauss point for
    				// this edge
    			}
    		}

    		if (boundaryInfo.get(1) == 5) {

    			// second edge
    			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
    				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

    				double[] rst = new double[3];
    				rst[0] = 1;
    				rst[1] = naturalCoords[0];
    				rst[2] = naturalCoords[1];

    				IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

    				// A-transforma coordenadas locais do elemento local em
    				// coordenadas globais

    				// 1-pega o shape original(vai ser util para o calculo da
    				// transferencia de informacoes entre coordenadas globais e
    				// locais)
    				Shape localShape = this.element.getShape().getOriginalShape();

    				// 2-paga coordenadas nodais
    				IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

    				// 3-calcula o valor em coordenadas globais as coordenadas do
    				// ponto de gauss
    				IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
    				IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
    				glCoordFromLocalElemOld.mult(femShapeFunction, cN);

    				IVector glCoordFromLocalElem = new IVector(3);
//    				for (int a = 0; a < 2; a++) {
//    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
//    				}
//    				glCoordFromLocalElem.setElement(2, 0);
    //
//    				// B-pega essas coordenadas globais e transforma em coordenadas
//    				// locais do elemento global
//    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
//    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
//    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    //
//    				// pega deslocamentos nodais do elemento mestre
//    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//    				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//    				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//    					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//    					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//    				}
    //
//    				// multiplica o N do elemento pelo deslocamento nodal,
//    				// utilizando vari�vel no N o ponto encontrado acima
//    				Shape masterShape = masterElement.getShape();
//    				//				IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//    				IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
    				for (int a = 0; a < 3; a++) {
    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
    				}

    				// B-pega essas coordenadas globais e transforma em
    				// coordenadas locais do elemento global
    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    				masterElement.setElementValues(masterElement.STEP_GL, 2);
    				Shape masterShape = masterElement.getShape();
    				//IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
    				IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    				IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
    				
    				// pega deslocamentos nodais do elemento mestre
    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
    				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
    				// Function displacement on prescribed naturalCoordinate
    				IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    				//displacementOnPoint.scale(kappa);

    				// C-calculing traction
    				// IVector directionVector = new IVector(2);
    				// directionVector.setElement(0, p1.getX() - p2.getX());
    				// directionVector.setElement(1, p1.getY() - p2.getY());
    				IVector directionVector = new IVector(3);
    				directionVector.setElement(0, 1);
    				directionVector.setElement(1, 0);
    				directionVector.setElement(2, 0);
    				
    				IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

    				double a = Math.abs(p5.distance(p1) / 2);
    				double b = Math.abs(p5.distance(p6) / 2); 
    				
    				double j = a*b;
    				
    	/*			IMatrix j = new IMatrix(2,2);
    				
    				j.setElement(0, 0, a);
    				j.setElement(0, 1, 0);
    				j.setElement(1, 0, 0);
    				j.setElement(1, 1, b);*/

    				n.transpose();
    				IVector feqi = n.mul(traction.add2(displacementOnPoint));
    				
    				feqi.scale(integrationPointsWeights.getElement(i)*(j));
    				
    				feq.add(feqi); // adds the contribution of each Gauss point for
    				// this edge
    			}
    		}

    		if (boundaryInfo.get(2) == 5) {

    			// third edge
    			IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
    			feq1.zero();
    			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
    				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

    				double[] rst = new double[3];
    				rst[0] = naturalCoords[0];
    				rst[1] = 1;
    				rst[2] = naturalCoords[1];

    				IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

    				// A-transforma coordenadas locais do elemento local em
    				// coordenadas globais

    				// 1-pega o shape original(vai ser util para o calculo da
    				// transferencia de informacoes entre coordenadas globais e
    				// locais)
    				Shape localShape = this.element.getShape().getOriginalShape();

    				// 2-paga coordenadas nodais
    				IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

    				// 3-calcula o valor em coordenadas globais as coordenadas do
    				// ponto de gauss
    				IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
    				IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
    				glCoordFromLocalElemOld.mult(femShapeFunction, cN);

    				IVector glCoordFromLocalElem = new IVector(3);
//    				for (int a = 0; a < 2; a++) {
//    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
//    				}
//    				glCoordFromLocalElem.setElement(2, 0);
    //
//    				// B-pega essas coordenadas globais e transforma em coordenadas
//    				// locais do elemento global
//    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
//    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
//    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    //
//    				// pega deslocamentos nodais do elemento mestre
//    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//    				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//    				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//    					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//    					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//    				}
    //
//    				// multiplica o N do elemento pelo deslocamento nodal,
//    				// utilizando vari�vel no N o ponto encontrado acima
//    				Shape masterShape = masterElement.getShape();
//    				//				IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//    				IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
    				for (int a = 0; a < 3; a++) {
    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
    				}


    				// B-pega essas coordenadas globais e transforma em
    				// coordenadas locais do elemento global
    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    				masterElement.setElementValues(masterElement.STEP_GL, 2);
    				Shape masterShape = masterElement.getShape();
    				//IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
    				IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    				IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
    				
    				// pega deslocamentos nodais do elemento mestre
    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
    				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
    				// Function displacement on prescribed naturalCoordinate
    				IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    				//displacementOnPoint.scale(kappa);

    				// C-calculing traction
    				// IVector directionVector = new IVector(2);
    				// directionVector.setElement(0, p2.getX() - p3.getX());
    				// directionVector.setElement(1, p2.getY() - p3.getY());
    				IVector directionVector = new IVector(3);
    				directionVector.setElement(0, 0);
    				directionVector.setElement(1, 1);
    				directionVector.setElement(2, 0);
    				
    				IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

    				double a = Math.abs(p7.distance(p6) / 2);
    				double b = Math.abs(p7.distance(p3) / 2); 
    				
    				double j = a*b;
    				
    				/*IMatrix j = new IMatrix(2,2);
    				
    				j.setElement(0, 0, a);
    				j.setElement(0, 1, 0);
    				j.setElement(1, 0, 0);
    				j.setElement(1, 1, b);*/

    				n.transpose();
    				IVector feqi = n.mul(traction.add2(displacementOnPoint));
    				
    				feqi.scale(integrationPointsWeights.getElement(i)*(j));
    				
    				feq.add(feqi); // adds the contribution of each Gauss point for
    				// this edge
    			}
    		}

    		if (boundaryInfo.get(3) == 5) {

    			// fourth edge
    			IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
    			feq1.zero();
    			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
    				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

    				double[] rst = new double[3];
    				rst[0] = -1;
    				rst[1] = naturalCoords[0];
    				rst[2] = naturalCoords[1];

    				IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

    				// A-transforma coordenadas locais do elemento local em
    				// coordenadas globais

    				// 1-pega o shape original(vai ser util para o calculo da
    				// transferencia de informacoes entre coordenadas globais e
    				// locais)
    				Shape localShape = this.element.getShape().getOriginalShape();

    				// 2-paga coordenadas nodais
    				IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

    				// 3-calcula o valor em coordenadas globais as coordenadas do
    				// ponto de gauss
    				IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
    				IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
    				glCoordFromLocalElemOld.mult(femShapeFunction, cN);

    				IVector glCoordFromLocalElem = new IVector(3);
//    				for (int a = 0; a < 2; a++) {
//    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
//    				}
//    				glCoordFromLocalElem.setElement(2, 0);
    //
//    				// B-pega essas coordenadas globais e transforma em coordenadas
//    				// locais do elemento global
//    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
//    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
//    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    //
//    				// pega deslocamentos nodais do elemento mestre
//    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//    				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//    				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//    					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//    					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//    				}
    //
//    				// multiplica o N do elemento pelo deslocamento nodal,
//    				// utilizando vari�vel no N o ponto encontrado acima
//    				Shape masterShape = masterElement.getShape();
//    				//				IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//    				IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
    				for (int a = 0; a < 3; a++) {
    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
    				}

    				// B-pega essas coordenadas globais e transforma em
    				// coordenadas locais do elemento global
    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    				masterElement.setElementValues(masterElement.STEP_GL, 2);
    				Shape masterShape = masterElement.getShape();
    				//IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
    				IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    				IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
    				
    				// pega deslocamentos nodais do elemento mestre
    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
    				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
    				// Function displacement on prescribed naturalCoordinate
    				IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    				//displacementOnPoint.scale(kappa);

    				// C-calculing traction
    				// IVector directionVector = new IVector(2);
    				// directionVector.setElement(0, p0.getX() - p3.getX());
    				// directionVector.setElement(1, p0.getY() - p3.getY());
    				IVector directionVector = new IVector(3);
    				directionVector.setElement(0, -1);
    				directionVector.setElement(1, 0);
    				directionVector.setElement(2, 0);
    				
    				IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

    				double a = Math.abs(p0.distance(p4) / 2);
    				double b = Math.abs(p0.distance(p3) / 2); 
    				
    				double j = a*b;
    				
    			/*	IMatrix j = new IMatrix(2,2);
    				
    				j.setElement(0, 0, a);
    				j.setElement(0, 1, 0);
    				j.setElement(1, 0, 0);
    				j.setElement(1, 1, b);*/

    				n.transpose();
    				IVector feqi = n.mul(traction.add2(displacementOnPoint));
    				
    				feqi.scale(integrationPointsWeights.getElement(i)*(j));
    				
    				feq.add(feqi); // adds the contribution of each Gauss point for
    				// this edge
    			}
    		}
    		
    		if (boundaryInfo.get(4) == 5) {

    			// fifth edge
    			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
    				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

    				double[] rst = new double[3];
    				rst[0] = naturalCoords[0];
    				rst[1] = naturalCoords[1];
    				rst[2] = -1;

    				IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

    				// A-transforma coordenadas locais do elemento local em
    				// coordenadas globais

    				// 1-pega o shape original(vai ser util para o calculo da
    				// transferencia de informacoes entre coordenadas globais e
    				// locais)
    				Shape localShape = this.element.getShape().getOriginalShape();

    				// 2-paga coordenadas nodais
    				IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

    				// 3-calcula o valor em coordenadas globais as coordenadas do
    				// ponto de gauss
    				IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
    				IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
    				glCoordFromLocalElemOld.mult(femShapeFunction, cN);

    				IVector glCoordFromLocalElem = new IVector(3);
//    				for (int a = 0; a < 2; a++) {
//    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
//    				}
//    				glCoordFromLocalElem.setElement(2, 0);
    //
//    				// B-pega essas coordenadas globais e transforma em coordenadas
//    				// locais do elemento global
//    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
//    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
//    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    //
//    				// pega deslocamentos nodais do elemento mestre
//    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//    				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//    				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//    					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//    					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//    				}
    //
//    				// multiplica o N do elemento pelo deslocamento nodal,
//    				// utilizando vari�vel no N o ponto encontrado acima
//    				Shape masterShape = masterElement.getShape();
//    				//				IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//    				IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
    				for (int a = 0; a < 3; a++) {
    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
    				}

    				// B-pega essas coordenadas globais e transforma em
    				// coordenadas locais do elemento global
    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    				masterElement.setElementValues(masterElement.STEP_GL, 2);
    				Shape masterShape = masterElement.getShape();
    				//IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
    				IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    				IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
    				
    				// pega deslocamentos nodais do elemento mestre
    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
    				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
    				// Function displacement on prescribed naturalCoordinate
    				IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    				//displacementOnPoint.scale(kappa);

    				// C-calculing traction
    				// IVector directionVector = new IVector(2);
    				// directionVector.setElement(0, p1.getX() - p0.getX());
    				// directionVector.setElement(1, p1.getY() - p0.getY());
    				// //normalizing the vector
    				// directionVector.normalize();
    				// double ctrlC = directionVector.getElement(0);
    				// directionVector.setElement(0, directionVector.getElement(1));
    				// directionVector.setElement(1, -ctrlC);

    				IVector directionVector = new IVector(3);
    				directionVector.setElement(0, 0);
    				directionVector.setElement(1, 0);
    				directionVector.setElement(2, -1);

    				IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

    				double a = Math.abs(p0.distance(p1) / 2);
    				double b = Math.abs(p0.distance(p3) / 2); 
    				
    				double j = a*b;
    				
    			/*	IMatrix j = new IMatrix(2,2);
    				
    				j.setElement(0, 0, a);
    				j.setElement(0, 1, 0);
    				j.setElement(1, 0, 0);
    				j.setElement(1, 1, b);*/

    				n.transpose();
    				IVector feqi = n.mul(traction.add2(displacementOnPoint));
    				
    				feqi.scale(integrationPointsWeights.getElement(i)*(j));
    				
    				feq.add(feqi); // adds the contribution of each Gauss point for
    				// this edge
    			}
    		}
    		
    		if (boundaryInfo.get(5) == 5) {

    			// sixth edge
    			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
    				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

    				double[] rst = new double[3];
    				rst[0] = naturalCoords[0];
    				rst[1] = naturalCoords[1];
    				rst[2] = 1;

    				IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

    				// A-transforma coordenadas locais do elemento local em
    				// coordenadas globais

    				// 1-pega o shape original(vai ser util para o calculo da
    				// transferencia de informacoes entre coordenadas globais e
    				// locais)
    				Shape localShape = this.element.getShape().getOriginalShape();

    				// 2-paga coordenadas nodais
    				IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

    				// 3-calcula o valor em coordenadas globais as coordenadas do
    				// ponto de gauss
    				IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
    				IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
    				glCoordFromLocalElemOld.mult(femShapeFunction, cN);

    				IVector glCoordFromLocalElem = new IVector(3);
//    				for (int a = 0; a < 2; a++) {
//    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
//    				}
//    				glCoordFromLocalElem.setElement(2, 0);
    //
//    				// B-pega essas coordenadas globais e transforma em coordenadas
//    				// locais do elemento global
//    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
//    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
//    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    //
//    				// pega deslocamentos nodais do elemento mestre
//    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
//    				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
//    				for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
//    					nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
//    					nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
//    				}
    //
//    				// multiplica o N do elemento pelo deslocamento nodal,
//    				// utilizando vari�vel no N o ponto encontrado acima
//    				Shape masterShape = masterElement.getShape();
//    				//				IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
//    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
//    				IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
    				for (int a = 0; a < 3; a++) {
    					glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
    				}

    				// B-pega essas coordenadas globais e transforma em
    				// coordenadas locais do elemento global
    				IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1), glCoordFromLocalElem.getElement(2));
    				GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
    				double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
    				masterElement.setElementValues(masterElement.STEP_GL, 2);
    				Shape masterShape = masterElement.getShape();
    				//IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
    				IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
    				IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    				IMatrix shapeFunc = masterElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, masterElement.getLocalCartesianNodalCoordsMatrix());
    				
    				// pega deslocamentos nodais do elemento mestre
    				double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
    				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
    				// Function displacement on prescribed naturalCoordinate
    				IVector displacementOnPoint = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    				//displacementOnPoint.scale(kappa);

    				// C-calculing traction
    				// IVector directionVector = new IVector(2);
    				// directionVector.setElement(0, p1.getX() - p0.getX());
    				// directionVector.setElement(1, p1.getY() - p0.getY());
    				// //normalizing the vector
    				// directionVector.normalize();
    				// double ctrlC = directionVector.getElement(0);
    				// directionVector.setElement(0, directionVector.getElement(1));
    				// directionVector.setElement(1, -ctrlC);

    				IVector directionVector = new IVector(3);
    				directionVector.setElement(0, 0);
    				directionVector.setElement(1, 0);
    				directionVector.setElement(2, 1);

    				IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

    				double a = Math.abs(p4.distance(p5) / 2);
    				double b = Math.abs(p4.distance(p7) / 2); 
    				
    				double j = a*b;
    				
    			/*	IMatrix j = new IMatrix(2,2);
    				
    				j.setElement(0, 0, a);
    				j.setElement(0, 1, 0);
    				j.setElement(1, 0, 0);
    				j.setElement(1, 1, b);*/

    				n.transpose();
    				IVector feqi = n.mul(traction.add2(displacementOnPoint));
    				
    				feqi.scale(integrationPointsWeights.getElement(i)*(j));
    				
    				feq.add(feqi); // adds the contribution of each Gauss point for
    				// this edge
    			}
    		}
    		
    		}


    // Fim Karla Novo

    return feq;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  public IMatrix getStiffnessMatrixPm() {

    IMatrix finalStiffnessMatrixPm;
    if (((GFemElement) this.element).isStep3()) {
      finalStiffnessMatrixPm = new IMatrix(
          ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom(),
          ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom());
    } else {
      finalStiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
          this.element.getNumberOfDegreesOfFreedom());
    }

    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
          ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
          cont++;
        }
      }
      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
          cont++;
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      IntegrationPoint ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
      }
      ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
            ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
            ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
            cont++;
          }
        }
      }

      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
            cont++;
          }
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      IntegrationPoint ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
        ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
      }

      ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double j = this.getTransformationFactor(naturalCoords); // The transformation factor between
                                                              // global and value natural system

      if (element.getAnalysisModel() instanceof Axisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }

      if (this.element instanceof Tetrahedral) {
        j = j / 6;
      }

      // IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
      // this.element.getNumberOfDegreesOfFreedom());

      IMatrix stiffnessMatrixPm;
      if (((GFemElement) this.element).isStep3()) {
        stiffnessMatrixPm = new IMatrix(
            ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom(),
            ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom());
      } else {
        stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
      }

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural coordinates in the
                                                                   // parent element system
      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

      stiffnessMatrixPm.mulTransposeLeft(n, n);
      stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
      finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss point
    }
    return finalStiffnessMatrixPm;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IMatrix getStiffnessMatrixPmFromElement() {
    IMatrix finalStiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
        this.element.getNumberOfDegreesOfFreedom());
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    /*if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }*/
    
  //Novo Karla incio 
	
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStress)) {
  			nrowns = 1;
  			ncol = iO;
  		}
  		
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStrain)) {
  			nrowns = 1;
  			ncol = iO;
  		}
  		
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemSolid)) {
  			nrowns = 2;
  			ncol = iO * iO;
  		}
  		
  		//Novo Karla fim

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    /*if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }*/
  //Novo Karla incio 
	
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStress)) {
  			IntegrationPoint ip = new GaussPoint();
  			for (int m = 0; m < (iO); m++) {
  				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
  			}

  			for (int m = 0; m < (iO); m++) {
  				weight.setElement(m, ip.getWeight(iO - 1, m));
  			}
  		}
  		
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStrain)) {
  			IntegrationPoint ip = new GaussPoint();
  			for (int m = 0; m < (iO); m++) {
  				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
  			}

  			for (int m = 0; m < (iO); m++) {
  				weight.setElement(m, ip.getWeight(iO - 1, m));
  			}
  		}
  		
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemSolid)) {
  			IntegrationPoint ip = new GaussPoint();
  			int cont = 0;
  			for (int m = 0; m < (iO); m++) {
  				for (int q = 0; q < (iO); q++) {
  					ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
  					ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
  					cont++;
  				}
  			}
  			cont = 0;
  			for (int m = 0; m < (iO); m++) {
  				for (int q = 0; q < (iO); q++) {
  					weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
  					cont++;
  				}
  			}
  		}
  		
  		//Novo Karla fim

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
          ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
          cont++;
        }
      }
      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
          cont++;
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      IntegrationPoint ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
      }
      ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
            ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
            ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
            cont++;
          }
        }
      }

      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
            cont++;
          }
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      IntegrationPoint ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
        ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
      }

      ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element)
        .getElementValues("BOUNDARY_INFORMATION"));

    if (boundaryInfo.size() == 4) {
      if (boundaryInfo.get(0) == 3) {
        // first edge
        IMatrix stf1 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf1.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = -1;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf1.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a primeira face pm");
        // System.out.println(stf1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IMatrix stf2 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf2.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = 1;
          rst[1] = naturalCoords[0];

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf2.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a segudna face pm");
        // System.out.println(stf2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IMatrix stf3 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf3.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = 1;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf3.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a tesrceira face pm");
        // System.out.println(stf3);
      }

      if (boundaryInfo.get(3) == 3) {
        // forth edge
        IMatrix stf4 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf4.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = -1;
          rst[1] = naturalCoords[0];

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          double j = Math.abs(p3.distance(p0) / 2);

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf4.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a quarta face pm");
        // System.out.println(stf4);
      }
    }

    // if triangular
    if (boundaryInfo.size() == 3) {
      if (boundaryInfo.get(0) == 3) {
        // first edge
        IMatrix stf1 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf1.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf1.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a primeira face pm");
        // System.out.println(stf1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IMatrix stf2 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf2.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf2.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a segudna face pm");
        // System.out.println(stf2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IMatrix stf3 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf3.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(0).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf3.add(stiffnessMatrixPm);
        }
      }
    }
    
  //Incio Karla Novo
  		if (boundaryInfo.size() == 6) {
  			if (boundaryInfo.get(0) == 3) {
  				// first edge
  				IMatrix stf1 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  				stf1.setZero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = naturalCoords[0];
  					rst[1] = -1;
  					rst[2] = naturalCoords[1];

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  					/*IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
  					IPoint3d p1 = this.element.getIncidence().get(1).getPoint();*/
  					
  					// 1-pega o shape original
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
  					
  					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
  					IPoint3d p4 = this.element.getIncidence().get(4).getPoint();
  					IPoint3d p5 = this.element.getIncidence().get(5).getPoint();
  					double a = Math.abs(p4.distance(p5) / 2);
  					double b = Math.abs(p4.distance(p0) / 2); 
  					
  					double j = a*b;
  					
  					/*IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  					stiffnessMatrixPM.mulTransposeLeft(n, n);
  					
  					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
  					// contribution
  					// of each
  					// Gauss
  					// point
  					stf1.add(stiffnessMatrixPM);
  				}
  				// System.out.println("Ai vai a primeira face pm");
  				// System.out.println(stf1);
  			}

  			if (boundaryInfo.get(1) == 3) {
  				// second edge
  				IMatrix stf2 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  				stf2.setZero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = 1;
  					rst[1] = naturalCoords[0];
  					rst[2] = naturalCoords[1];

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  				/*	IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
  					IPoint3d p2 = this.element.getIncidence().get(2).getPoint();*/
  					
  					// 1-pega o shape original
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
  					
  					IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
  					IPoint3d p6 = this.element.getIncidence().get(6).getPoint();
  					IPoint3d p5 = this.element.getIncidence().get(5).getPoint();
  					double a = Math.abs(p5.distance(p1) / 2);
  					double b = Math.abs(p5.distance(p6) / 2); 
  					
  					double j = a*b;
  					
  					/*IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  					stiffnessMatrixPM.mulTransposeLeft(n, n);
  					
  					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
  					// contribution
  					// of each
  					// Gauss
  					// point
  					stf2.add(stiffnessMatrixPM);
  				}
  				// System.out.println("Ai vai a segudna face pm");
  				// System.out.println(stf2);
  			}

  			if (boundaryInfo.get(2) == 3) {
  				// third edge
  				IMatrix stf3 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  				stf3.setZero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = naturalCoords[0];
  					rst[1] = 1;
  					rst[2] = naturalCoords[1];

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  				/*	IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
  					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();*/
  					
  					// 1-pega o shape original
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
  					
  					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
  					IPoint3d p6 = this.element.getIncidence().get(6).getPoint();
  					IPoint3d p7 = this.element.getIncidence().get(7).getPoint();
  					double a = Math.abs(p7.distance(p6) / 2);
  					double b = Math.abs(p7.distance(p3) / 2); 
  					
  					double j = a*b;
  					
  					/*IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  					stiffnessMatrixPM.mulTransposeLeft(n, n);
  					
  					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
  					// contribution
  					// of each
  					// Gauss
  					// point
  					stf3.add(stiffnessMatrixPM);
  				}
  				// System.out.println("Ai vai a tesrceira face pm");
  				// System.out.println(stf3);
  			}

  			if (boundaryInfo.get(3) == 3) {
  				// forth edge
  				IMatrix stf4 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  				stf4.setZero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = -1;
  					rst[1] = naturalCoords[0];
  					rst[2] = naturalCoords[1];

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  				/*	IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
  					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();*/
  					
  					// 1-pega o shape original
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
  					
  					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
  					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
  					IPoint3d p4 = this.element.getIncidence().get(4).getPoint();
  					double a = Math.abs(p0.distance(p4) / 2);
  					double b = Math.abs(p0.distance(p3) / 2); 
  					
  					double j = a*b;
  					
  					/*IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  					stiffnessMatrixPM.mulTransposeLeft(n, n);
  					
  					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
  					// contribution
  					// of each
  					// Gauss
  					// point
  					stf4.add(stiffnessMatrixPM);
  				}
  				// System.out.println("Ai vai a quarta face pm");
  				// System.out.println(stf4);
  			}
  			if (boundaryInfo.get(4) == 3) {
  				// fifth edge
  				IMatrix stf4 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  				stf4.setZero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = naturalCoords[0];
  					rst[1] = naturalCoords[1];
  					rst[2] = -1;

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  				/*	IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
  					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();*/
  					
  					// 1-pega o shape original
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
  					
  					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
  					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
  					IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
  					double a = Math.abs(p0.distance(p1) / 2);
  					double b = Math.abs(p0.distance(p3) / 2);
  					
  					double j = a*b;
  					
  					/*IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  					stiffnessMatrixPM.mulTransposeLeft(n, n);
  					
  					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
  					// contribution
  					// of each
  					// Gauss
  					// point
  					stf4.add(stiffnessMatrixPM);
  				}
  				// System.out.println("Ai vai a quarta face pm");
  				// System.out.println(stf4);
  			}
  			if (boundaryInfo.get(5) == 3) {
  				// sixth edge
  				IMatrix stf4 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  				stf4.setZero();
  				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
  					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

  					double[] rst = new double[3];
  					rst[0] = naturalCoords[0];
  					rst[1] = naturalCoords[1];
  					rst[2] = 1;

  					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

  				/*	IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
  					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();*/
  					
  					// 1-pega o shape original
  					Shape localShape = this.element.getShape().getOriginalShape();

  					// 2-paga coordenadas nodais
  					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
  					
  					IPoint3d p4 = this.element.getIncidence().get(4).getPoint();
  					IPoint3d p5 = this.element.getIncidence().get(5).getPoint();
  					IPoint3d p7 = this.element.getIncidence().get(7).getPoint();
  					double a = Math.abs(p4.distance(p5) / 2);
  					double b = Math.abs(p4.distance(p7) / 2); 
  					
  					double j = a*b;
  					
  					/*IMatrix j = new IMatrix(2,2);
  					
  					j.setElement(0, 0, a);
  					j.setElement(0, 1, 0);
  					j.setElement(1, 0, 0);
  					j.setElement(1, 1, b);*/

  					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
  					stiffnessMatrixPM.mulTransposeLeft(n, n);
  					
  					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
  					
  					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
  					// contribution
  					// of each
  					// Gauss
  					// point
  					stf4.add(stiffnessMatrixPM);
  				}
  				// System.out.println("Ai vai a quarta face pm");
  				// System.out.println(stf4);
  			}
  		}
  		//Fim Karla novo

    // System.out.println("Ai vai o do elemento");
    // System.out.println(finalStiffnessMatrixPM);

    return finalStiffnessMatrixPm;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IMatrix getStiffnessMatrixPmFromElementStep3() {

    Element fatherElement = (Element) this.element.getElementValues("GLOBAL_ELEMENT");

    IMatrix finalStiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(),
        fatherElement.getNumberOfDegreesOfFreedom());
    finalStiffnessMatrixPm.setZero();
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
          ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
          cont++;
        }
      }
      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
          cont++;
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      IntegrationPoint ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
      }
      ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
            ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
            ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
            cont++;
          }
        }
      }

      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
            cont++;
          }
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      IntegrationPoint ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
        ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
      }

      ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    // ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>)
    // ((GFemElement)this.element).getElementValues("BOUNDARY_INFORMATION"));

    ArrayList<Integer> boundaryInfo3 = new ArrayList<Integer>();
    if (this.element.getLabel().equalsIgnoreCase("E5")) {
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
    } else {
      boundaryInfo3 = ((ArrayList<Integer>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));
    }

    if (boundaryInfo3.get(0) == 3) {
      // first edge
      IMatrix stf1 = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(),
          fatherElement.getNumberOfDegreesOfFreedom());
      stf1.setZero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = naturalCoords[0];
        rst[1] = -1;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence()); // espero q
                                                                                      // identifique
                                                                                      // q esta na
                                                                                      // fase 3

        IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
        IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
        double j = p0.distance(p1) / 2;

        IMatrix stiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(),
            fatherElement.getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss point
        stf1.add(stiffnessMatrixPm);
      }
      // System.out.println("Ai vai a primeira face pm");
      // System.out.println(stf1);
    }

    if (boundaryInfo3.get(1) == 3) {
      // second edge
      IMatrix stf2 = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(),
          fatherElement.getNumberOfDegreesOfFreedom());
      stf2.setZero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = 1;
        rst[1] = naturalCoords[0];

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
        IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
        double j = p1.distance(p2) / 2;

        IMatrix stiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(),
            fatherElement.getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss point
        stf2.add(stiffnessMatrixPm);
      }
      // System.out.println("Ai vai a segudna face pm");
      // System.out.println(stf2);
    }

    if (boundaryInfo3.get(2) == 3) {
      // third edge
      IMatrix stf3 = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(),
          fatherElement.getNumberOfDegreesOfFreedom());
      stf3.setZero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = naturalCoords[0];
        rst[1] = 1;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
        IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
        double j = p2.distance(p3) / 2;

        IMatrix stiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(),
            fatherElement.getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss point
        stf3.add(stiffnessMatrixPm);
      }
      // System.out.println("Ai vai a tesrceira face pm");
      // System.out.println(stf3);
    }

    if (boundaryInfo3.get(3) == 3) {
      // forth edge
      IMatrix stf4 = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(),
          fatherElement.getNumberOfDegreesOfFreedom());
      stf4.setZero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = -1;
        rst[1] = naturalCoords[0];

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
        IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
        double j = Math.abs(p3.distance(p0) / 2);

        IMatrix stiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(),
            fatherElement.getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss point
        stf4.add(stiffnessMatrixPm);
      }
      // System.out.println("Ai vai a quarta face pm");
      // System.out.println(stf4);
    }

    // System.out.println("Ai vai o do elemento");
    // System.out.println(finalStiffnessMatrixPM);

    return finalStiffnessMatrixPm;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IMatrix getStiffnessMatrixCauchy() {
    IMatrix finalStiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
        this.element.getNumberOfDegreesOfFreedom());
    finalStiffnessMatrixPm.setZero();
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

   /* if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }*/
  //Novo Karla incio 
	
  	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStress)) {
  		nrowns = 1;
  		ncol = iO;
	}
  		
  	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStrain)) {
  		nrowns = 1;
  		ncol = iO;
  	}
  		
  	if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemSolid)) {
  		nrowns = 2;
  		ncol = iO * iO;
  	}	
  	//Novo Karla fim

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

   /* if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }*/
  //Novo Karla incio 
	
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStress)) {
  			IntegrationPoint ip = new GaussPoint();
  			for (int m = 0; m < (iO); m++) {
  				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
  			}

  			for (int m = 0; m < (iO); m++) {
  				weight.setElement(m, ip.getWeight(iO - 1, m));
  			}
  		}
  		
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemPlaneStrain)) {
  			IntegrationPoint ip = new GaussPoint();
  			for (int m = 0; m < (iO); m++) {
  				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
  			}

  			for (int m = 0; m < (iO); m++) {
  				weight.setElement(m, ip.getWeight(iO - 1, m));
  			}
  		}
  		
  		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && (this.element.getAnalysisModel() instanceof GFemSolid)) {
  			IntegrationPoint ip = new GaussPoint();
  			int cont = 0;
  			for (int m = 0; m < (iO); m++) {
  				for (int q = 0; q < (iO); q++) {
  					ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
  					ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
  					cont++;
  				}
  			}
  			cont = 0;
  			for (int m = 0; m < (iO); m++) {
  				for (int q = 0; q < (iO); q++) {
  					weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
  					cont++;
  				}
  			}
  		}
  		
  		//Novo Karla fim

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element)
        .getElementValues("BOUNDARY_INFORMATION"));

    // If Quadrilateral
    if (boundaryInfo.size() == 4) {
      if (boundaryInfo.get(0) == 5) {
        // first edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = -1;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }

      if (boundaryInfo.get(1) == 5) {
        // second edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = 1;
          rst[1] = naturalCoords[0];

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }

      if (boundaryInfo.get(2) == 5) {
        // third edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = 1;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }

      if (boundaryInfo.get(3) == 5) {
        // forth edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = -1;
          rst[1] = naturalCoords[0];

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          double j = Math.abs(p3.distance(p0) / 2);

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }
    }
    // If Triangular
    else if (boundaryInfo.size() == 3) {

      if (boundaryInfo.get(0) == 5) {
        // first edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm);

        }
      } else if (boundaryInfo.get(1) == 5) {
        // second edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm);

        }
      } else if (boundaryInfo.get(2) == 5) {
        // third edge

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(0).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm);

        }
      }
    }
    
 // Inicio Karla Novo		
	
 		if (boundaryInfo.size() == 6) {	
 			
 			if (boundaryInfo.get(0) == 5) {
 				// first edge
 				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
 					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

 					double[] rst = new double[3];
 					rst[0] = naturalCoords[0];
 					rst[1] = -1;
 					rst[0] = naturalCoords[1];

 					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

 				/*	IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
 					IPoint3d p1 = this.element.getIncidence().get(1).getPoint();*/
 					
 					// 1-pega o shape original
 					Shape localShape = this.element.getShape().getOriginalShape();

 					// 2-paga coordenadas nodais
 					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
 					
 					IPoint3d p4 = this.element.getIncidence().get(4).getPoint();
 					IPoint3d p5 = this.element.getIncidence().get(5).getPoint();
 					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
 					double a = Math.abs(p4.distance(p5) / 2);
 					double b = Math.abs(p4.distance(p0) / 2); 
 					
 					double j = a*b;
 					
 					/*IMatrix j = new IMatrix(2,2);
 					
 					j.setElement(0, 0, a);
 					j.setElement(0, 1, 0);
 					j.setElement(1, 0, 0);
 					j.setElement(1, 1, b);*/

 					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
 					stiffnessMatrixPM.mulTransposeLeft(n, n);
 					
 					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
 					
 					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
 					// contribution
 					// of each Gauss
 					// point
 				}
 			}

 			if (boundaryInfo.get(1) == 5) {
 				// second edge
 				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
 					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

 					double[] rst = new double[3];
 					rst[0] = 1;
 					rst[1] = naturalCoords[0];
 					rst[2] = naturalCoords[1];

 					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

 					/*IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
 					IPoint3d p2 = this.element.getIncidence().get(2).getPoint();*/
 					
 					// 1-pega o shape original
 					Shape localShape = this.element.getShape().getOriginalShape();

 					// 2-paga coordenadas nodais
 					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
 					
 					IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
 					IPoint3d p5 = this.element.getIncidence().get(5).getPoint();
 					IPoint3d p6 = this.element.getIncidence().get(6).getPoint();
 					double a = Math.abs(p5.distance(p1) / 2);
 					double b = Math.abs(p5.distance(p6) / 2); 
 					
 					double j = a*b;
 					
 					/*IMatrix j = new IMatrix(2,2);
 					
 					j.setElement(0, 0, a);
 					j.setElement(0, 1, 0);
 					j.setElement(1, 0, 0);
 					j.setElement(1, 1, b);*/

 					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
 					stiffnessMatrixPM.mulTransposeLeft(n, n);
 					
 					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
 					
 					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
 					// contribution
 					// of each Gauss
 					// point
 				}
 			}

 			if (boundaryInfo.get(2) == 5) {
 				// third edge
 				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
 					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

 					double[] rst = new double[3];
 					rst[0] = naturalCoords[0];
 					rst[1] = 1;
 					rst[2] = naturalCoords[1];

 					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

 				/*	IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
 					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();*/
 					
 					// 1-pega o shape original
 					Shape localShape = this.element.getShape().getOriginalShape();

 					// 2-paga coordenadas nodais
 					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
 					
 					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
 					IPoint3d p7 = this.element.getIncidence().get(7).getPoint();
 					IPoint3d p6 = this.element.getIncidence().get(6).getPoint();
 					double a = Math.abs(p7.distance(p6) / 2);
 					double b = Math.abs(p7.distance(p3) / 2);
 					
 					double j = a*b;
 					
 					/*IMatrix j = new IMatrix(2,2);
 					
 					j.setElement(0, 0, a);
 					j.setElement(0, 1, 0);
 					j.setElement(1, 0, 0);
 					j.setElement(1, 1, b);*/

 					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
 					stiffnessMatrixPM.mulTransposeLeft(n, n);
 					
 					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
 					
 					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
 					// contribution
 					// of each Gauss
 					// point
 				}
 			}

 			if (boundaryInfo.get(3) == 5) {
 				// forth edge
 				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
 					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

 					double[] rst = new double[3];
 					rst[0] = -1;
 					rst[1] = naturalCoords[0];
 					rst[2] = naturalCoords[1];

 					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

 					/*IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
 					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();*/
 					
 					// 1-pega o shape original
 					Shape localShape = this.element.getShape().getOriginalShape();

 					// 2-paga coordenadas nodais
 					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
 					
 					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
 					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
 					IPoint3d p4 = this.element.getIncidence().get(4).getPoint();
 					double a = Math.abs(p0.distance(p4) / 2);
 					double b = Math.abs(p0.distance(p3) / 2); 
 					
 					double j = a*b;
 					
 					/*IMatrix j = new IMatrix(2,2);
 					
 					j.setElement(0, 0, a);
 					j.setElement(0, 1, 0);
 					j.setElement(1, 0, 0);
 					j.setElement(1, 1, b);*/

 					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
 					stiffnessMatrixPM.mulTransposeLeft(n, n);
 					
 					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
 					
 					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
 					// contribution
 					// of each Gauss
 					// point
 				}
 			}
 			if (boundaryInfo.get(4) == 5) {
 				// fifth edge
 				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
 					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

 					double[] rst = new double[3];
 					rst[0] = naturalCoords[0];
 					rst[1] = naturalCoords[1];
 					rst[2] = -1;

 					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

 					/*IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
 					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();*/
 					
 					// 1-pega o shape original
 					Shape localShape = this.element.getShape().getOriginalShape();

 					// 2-paga coordenadas nodais
 					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
 					
 					IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
 					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
 					IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
 					double a = Math.abs(p0.distance(p1) / 2);
 					double b = Math.abs(p0.distance(p3) / 2); 
 					
 					double j = a*b;
 					
 					/*IMatrix j = new IMatrix(2,2);
 					
 					j.setElement(0, 0, a);
 					j.setElement(0, 1, 0);
 					j.setElement(1, 0, 0);
 					j.setElement(1, 1, b);*/

 					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
 					stiffnessMatrixPM.mulTransposeLeft(n, n);
 					
 					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
 					
 					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
 					// contribution
 					// of each Gauss
 					// point
 				}
 			}
 			
 			if (boundaryInfo.get(5) == 5) {
 				// sixth edge
 				for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
 					double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

 					double[] rst = new double[3];
 					rst[0] = naturalCoords[0];
 					rst[1] = naturalCoords[1];
 					rst[2] = 1;

 					IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

 					/*IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
 					IPoint3d p0 = this.element.getIncidence().get(0).getPoint();*/
 					
 					// 1-pega o shape original
 					Shape localShape = this.element.getShape().getOriginalShape();

 					// 2-paga coordenadas nodais
 					IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
 					
 					IPoint3d p4 = this.element.getIncidence().get(4).getPoint();
 					IPoint3d p5 = this.element.getIncidence().get(5).getPoint();
 					IPoint3d p7 = this.element.getIncidence().get(7).getPoint();
 					double a = Math.abs(p4.distance(p5) / 2);
 					double b = Math.abs(p4.distance(p7) / 2); 
 					
 					double j = a*b;
 					
 				/*	IMatrix j = new IMatrix(2,2);
 					
 					j.setElement(0, 0, a);
 					j.setElement(0, 1, 0);
 					j.setElement(1, 0, 0);
 					j.setElement(1, 1, b);*/

 					IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
 					stiffnessMatrixPM.mulTransposeLeft(n, n);
 					
 					stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i)*(j));
 					
 					finalStiffnessMatrixPm.add(stiffnessMatrixPM); // adds the
 					// contribution
 					// of each Gauss
 					// point
 				}
 			}
 			
 		}
 	// Fim Karla Novo

    return finalStiffnessMatrixPm;
  }

  /**
   * Returns the transformation factor to the natural system and cartesian system.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the transformation factor to the natural system and cartesian system.
   */
  public double getTransformationFactor(double[] naturalCoords) {
    return 1.0;
  }

  /**
   * Mounts the state variable function matrix.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the state variable function matrix
   */
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords) {
    IMatrix cN = null;
    IMatrix localDerivates = this.element.getShape().getDerivedShapeFunction(naturalCoords, cN);
    IVector shape = this.element.getShape().getShapeFunction(naturalCoords, cN);
    IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

  /**
   * getStateVariableFunctionMatrix.
   * 
   * @param naturalCoords natural coords
   * @param incidence incidence.
   * @return state variables.
   */
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords, ArrayList<ElementNode> incidence) {
    int numberOfNodes = incidence.size();
    int problemDimension = element.getNode(0).getDofLables().getSize();
    // Attention!! Taking problem dimension from number of dof labels in the first node from
    // element!!
    IMatrix cN = new IMatrix(numberOfNodes, problemDimension);
    for (int i = 0; i < numberOfNodes; i++) {
      if (problemDimension == 1) {
        cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
      } else if (problemDimension == 2) {
        cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
        cN.setElement(i, 1, incidence.get(i).getNode().getPoint().getY());
      } else if (problemDimension == 3) {
        cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
        cN.setElement(i, 1, incidence.get(i).getNode().getPoint().getY());
        cN.setElement(i, 2, incidence.get(i).getNode().getPoint().getZ());
      }
    }

    // IVector naturalCoordsInGlobalCoords = this.element.getCartesianPointCoords(naturalCoords);
    IMatrix localDerivates = ((EnrichedShape) this.element.getShape()).getDerivedShapeFunction(naturalCoords,
        this.element);
    IMatrix shape = ((EnrichedShape) this.element.getShape()).getShapeFunction(naturalCoords, this.element);
    IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

  /**
   * Returns axisymetric factor.
   * 
   * @param naturalCoords natural coords
   * @return axisymetric factor
   */
  private double getAxisymmetricFactor(double[] naturalCoords) {
    int nValues = this.elmValue.getPointValuesList().size();
    IVector vectorX = new IVector(nValues);
    PointValue pf;
    ListIterator<PointValue> pointValues = this.elmValue.getPointValuesList().listIterator();
    int a = 0;
    while (pointValues.hasNext()) {
      pf = pointValues.next();
      vectorX.setElement(a, pf.getCoord().getX());
      a++;
    }

    IVector n = this.elmValue.getShape().getShapeFunction(naturalCoords, null);
    double x = n.dot(vectorX);
    return x;
  }

  /**
   * Mounts the dual variable vector using an interpolation function.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the dual variable vector using an interpolation function
   */
  private IVector getValueVector(double[] naturalCoords) {
    IVector valueFunction = (this.elmValue.getShape()).getShapeFunction(naturalCoords, null);
    int nvalues = valueFunction.getSize();

    // if ((Boolean)
    // this.element.getElementValues("VALUES_INTERPOLATION_FROM_ELEMENT")) {
    // IMatrix cartesianNodalCoordsMatrix =
    // this.element.getLocalCartesianNodalCoordsMatrix();
    // IVector natCoordsInGlobCoords =
    // this.element.getCartesianPointCoords(naturalCoords);
    // ArrayList<ElementNode> incidence = new ArrayList<ElementNode>();
    // incidence = this.element.getIncidence();
    // loadFunction = ((GFemElement)
    // this.element).getShape().getShapeFunction(naturalCoords,
    // natCoordsInGlobCoords, cartesianNodalCoordsMatrix, incidence);
    // nloads = loadFunction.getSize();
    // }

    int ngdl = this.element.getIncidence().get(0).getDofLables().getSize();
    IVector t = new IVector(ngdl);
    for (int i = 0; i < ngdl; i++) { // for all degrees of freedom (DOF)
      IVector tnodal = new IVector(nvalues); // for each DOF, stores the
      // values of all point
      // values
      ListIterator<PointValue> pfs = this.elmValue.getPointValuesList().listIterator();
      int k = 0;
      while (pfs.hasNext()) {
        PointValue pf;
        pf = pfs.next();
        tnodal.setElement(k, ((pf.getValues()).getDoublePointValue(i))); // for all point values,
                                                                         // puts in k position of
                                                                         // tNi the values
                                                                         // associated with DOF i
        k++;
      }
      double ti = valueFunction.dot(tnodal);
      t.setElement(i, ti);
    }
    return t;
  }

  /**
   * Obtains the natural coordinates of a point in the parent element system.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the natural coordinates of a point in the parent element system
   */
  public double[] getParentElementNaturalCoords(double[] naturalCoords) {
    PointValue pf;
    IVector n = new IVector(this.elmValue.getPointValuesList().size());
    IVector xp = new IVector(this.elmValue.getPointValuesList().size());
    IVector yp = new IVector(this.elmValue.getPointValuesList().size());
    IVector zp = new IVector(this.elmValue.getPointValuesList().size());

    n.zero();
    n = (this.elmValue.getShape()).getShapeFunction(naturalCoords, null);
    ListIterator<PointValue> pfs = this.elmValue.getPointValuesList().listIterator();
    int i = 0;
    while (pfs.hasNext()) {
      pf = pfs.next();
      xp.setElement(i, ((pf.getCoord()).getX()));
      yp.setElement(i, ((pf.getCoord()).getY()));
      zp.setElement(i, ((pf.getCoord()).getZ()));
      i++;
    }
    double x = n.dot(xp);
    double y = n.dot(yp);
    double z = n.dot(zp);

    return this.element.getNaturalCoords(new IPoint3d(x, y, z)).getCoords();
  }

  /**
   * Returns the element.
   * 
   * @return the element
   */
  public Element getElement() {
    return element;
  }

  /**
   * Sets the element.
   * 
   * @param element the element to set
   */
  public void setElement(Element element) {
    this.element = element;
  }

  /**
   * Returns the elmValue.
   * 
   * @return the elmValue
   */
  public ElementValue getElmValue() {
    return elmValue;
  }

  /**
   * Sets the elmValue.
   * 
   * @param elmValue the elmValue to set
   */
  public void setElmValue(ElementValue elmValue) {
    this.elmValue = elmValue;
  }

}