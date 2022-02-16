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

package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.shape.BH1;
import br.ufmg.dees.insane.model.femmodel.shape.BH20;
import br.ufmg.dees.insane.model.femmodel.shape.BH8;
import br.ufmg.dees.insane.model.femmodel.shape.BHQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BL1;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.model.femmodel.shape.BQQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BT1;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.ElementsGeometry2DSelector;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.ElementsGeometry3DSelector;

/**
 * Shapes class.
 **/
public class Shapes {

  public static final String CONSTANT = "CONSTANT";
  public static final String CONSTANT_Q = "CONSTANT_Q";
  public static final String LINEAR = "LINEAR";
  public static final String QUADRATIC = "QUADRATIC";
  public static final String CELL_WITH_EMBEDDED_DISCONT = "CELL_WITH_EMBEDDED_DISCONT";
  public static final String CELL_WITH_EMBEDDED_DISCONT_Q = "CELL_WITH_EMBEDDED_DISCONT_Q";

  public static final String TRIANGULAR = "TRIANGULAR";
  public static final String QUADRILATERAL = "QUADRILATERAL";
  private static final String HEXAHEDRAL = "HEXAHEDRAL";
  
  public static final String EDGE = "EDGE";
  public static final String SURFACE = "SURFACE";
  public static final String VOLUME = "VOLUME";
  
  /**
   * getShapeForMeshGeneration.
   * @param loc A String.
   * @param elemType A String.
   * @param model A BemModel.
   * @param elemGeometry elemGeometry.
   * @return A Shape
   */
  public static Shape getShapeForMeshGeneration(String loc, String elemType, String elemGeometry, Model model) {

    Shape shape = null;

    if (loc.equals(Shapes.EDGE)) {

      if (elemType.equals(Shapes.CONSTANT)) {
        shape = model.getShape(BL1.class.getSimpleName());
        if (shape == null) {
          shape = new BL1();
          model.add(shape);
        }
        return shape;
      }

      if (elemType.equals(Shapes.LINEAR)) {
        shape = model.getShape(BL2.class.getSimpleName());
        if (shape == null) {
          shape = new BL2();
          model.add(shape);
        }
        return shape;
      }

      if (elemType.equals(Shapes.QUADRATIC)) {
        shape = model.getShape(BL3.class.getSimpleName());
        if (shape == null) {
          shape = new BL3();
          model.add(shape);
        }
        return shape;
      }

    }

    if (loc.equals(Shapes.SURFACE)) {

      if (elemType.equals(Shapes.CONSTANT) || elemType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT)) {
        if (elemGeometry.equals(Shapes.TRIANGULAR)) {
          shape = model.getShape(BT1.class.getSimpleName());
          if (shape == null) {
            shape = new BT1();
            model.add(shape);
          }
          return shape;
        }
        if (elemGeometry.equals(Shapes.QUADRILATERAL)) {
          shape = model.getShape(BQ1.class.getSimpleName());
          if (shape == null) {
            shape = new BQ1();
            model.add(shape);
          }
          return shape;
        }
      }
      if (elemType.equals(Shapes.CONSTANT_Q) || elemType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_Q)) {   //----------------- fev22
        if (elemGeometry.equals(Shapes.QUADRILATERAL)) {
          shape = model.getShape(BQ1.class.getSimpleName());
          if (shape == null) {
            shape = new BQQ1();
            model.add(shape);
          }
          return shape;
        }
      }
      if (elemType.equals(Shapes.LINEAR)) {
        if (elemGeometry.equals(Shapes.TRIANGULAR)) {
          shape = model.getShape(BT3.class.getSimpleName());
          if (shape == null) {
            shape = new BT3();
            model.add(shape);
          }
          return shape;
        }
        if (elemGeometry.equals(Shapes.QUADRILATERAL)) {
          shape = model.getShape(BQ4.class.getSimpleName());
          if (shape == null) {
            shape = new BQ4();
            model.add(shape);
          }
          return shape;
        }
      }
      if (elemType.equals(Shapes.QUADRATIC)) {
        shape = model.getShape(BQ8.class.getSimpleName());
        if (shape == null) {
          shape = new BQ8();
          model.add(shape);
        }
        return shape;
      }

    }
    
    if (loc.equals(Shapes.VOLUME)) {

      if (elemType.equals(Shapes.CONSTANT) || elemType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT)) {
        shape = model.getShape(BH1.class.getSimpleName());
        if (shape == null) {
          shape = new BH1();
          model.add(shape);
        }
        return shape;
      }
      if (elemType.equals(Shapes.CONSTANT_Q) || elemType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_Q)) {
        shape = model.getShape(BHQ1.class.getSimpleName());
        if (shape == null) {
          shape = new BHQ1();
          model.add(shape);
        }
        return shape;
      }
      
      if (elemType.equals(Shapes.LINEAR)) {
        shape = model.getShape(BH8.class.getSimpleName());
        if (shape == null) {
          shape = new BH8();
          model.add(shape);
        }
        return shape;
      }

      if (elemType.equals(Shapes.QUADRATIC)) {
        shape = model.getShape(BH20.class.getSimpleName());
        if (shape == null) {
          shape = new BH20();
          model.add(shape);
        }
        return shape;
      }

    }

    System.out.print("\nError defining shape function while generating mesh.\n\n");

    throw new UnsupportedOperationException();

  }

  /**
   * get1DElementType.
   * @param elemType A String.
   * @return A String
   */
  public static String get1DElementType(String elemType) {

    if (SolverPreDefinedModel.getShapeType1D().equals(Mesh.CONSTANT)) {
      return CONSTANT;
    }
    if (SolverPreDefinedModel.getShapeType1D().equals(Mesh.LINEAR)) {
      return LINEAR;
    }
    if (SolverPreDefinedModel.getShapeType1D().equals(Mesh.QUADRATIC)) {
      return QUADRATIC;
    }
    if (SolverPreDefinedModel.getShapeType1D().equals(Mesh.AS_DEFINED_BY_MODEL)) {
      return elemType;
    }

    System.out.print("\nError defining shape function order while generating mesh.\n" + "<< " + SolverPreDefinedModel.getShapeType1D() + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();
  }

  /**
   * get2DElementType.
   * @param elemType A String.
   * @return A String
   */
  public static String get2DElementType(String elemType) {

    if (SolverPreDefinedModel.getShapeType2D().equals(Mesh.CONSTANT)) {
      return CONSTANT;
    }
    if (SolverPreDefinedModel.getShapeType2D().equals(Mesh.CONSTANT_Q)) {
      return CONSTANT_Q;
    }
    if (SolverPreDefinedModel.getShapeType2D().equals(Mesh.LINEAR)) {
      return LINEAR;
    }
    if (SolverPreDefinedModel.getShapeType2D().equals(Mesh.QUADRATIC)) {
      return QUADRATIC;
    }
    if (SolverPreDefinedModel.getShapeType2D().equals(Mesh.CELL_WITH_EMBEDDED_DISCONT)) {
      return CELL_WITH_EMBEDDED_DISCONT;
    }
    if (SolverPreDefinedModel.getShapeType2D().equals(Mesh.CELL_WITH_EMBEDDED_DISCONT_Q)) {
      return CELL_WITH_EMBEDDED_DISCONT_Q;
    }
    if (SolverPreDefinedModel.getShapeType2D().equals(Mesh.AS_DEFINED_BY_MODEL)) {
      return elemType;
    }

    System.out.print("\nError defining shape function order while generating mesh.\n" + "<< " + SolverPreDefinedModel.getShapeType2D() + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();
  }

  /**
   * get3DElementType.
   * @param elemType A String.
   * @return A String
   */
  public static String get3DElementType(String elemType) {

    if (SolverPreDefinedModel.getShapeType3D().equals(Mesh.CONSTANT)) {
      return CONSTANT;
    }
    if (SolverPreDefinedModel.getShapeType3D().equals(Mesh.CONSTANT_Q)) {
      return CONSTANT_Q;
    }
    if (SolverPreDefinedModel.getShapeType3D().equals(Mesh.LINEAR)) {
      return LINEAR;
    }
    if (SolverPreDefinedModel.getShapeType3D().equals(Mesh.QUADRATIC)) {
      return QUADRATIC;
    }
    if (SolverPreDefinedModel.getShapeType3D().equals(Mesh.CELL_WITH_EMBEDDED_DISCONT)) {
      return CELL_WITH_EMBEDDED_DISCONT;
    }
    if (SolverPreDefinedModel.getShapeType3D().equals(Mesh.CELL_WITH_EMBEDDED_DISCONT_Q)) {
      return CELL_WITH_EMBEDDED_DISCONT_Q;
    }
    if (SolverPreDefinedModel.getShapeType3D().equals(Mesh.AS_DEFINED_BY_MODEL)) {
      return elemType;
    }

    System.out.print("\nError defining shape function order while generating mesh.\n" + "<< " + SolverPreDefinedModel.getShapeType3D() + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();
  }

  /**
   * get2DElementGeometry.
   * @param elemGeometry A String.
   * @return A String
   */
  public static String get2DElementGeometry(String elemGeometry) {

    if (SolverPreDefinedModel.getElementsGeometry2D().equals(ElementsGeometry2DSelector.TRIANGULAR)) {
      return TRIANGULAR;
    }
    if (SolverPreDefinedModel.getElementsGeometry2D().equals(ElementsGeometry2DSelector.QUADRILATERAL)) {
      return QUADRILATERAL;
    }

    System.out.print("\nError defining 2D Elements geometry while generating mesh.\n" + "<< " + SolverPreDefinedModel.getElementsGeometry2D() + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();
  }

  /**
   * get3DElementGeometry.
   * @param elemGeometry A String
   * @return A Sring
   */
  public static String get3DElementGeometry(String elemGeometry) {

    if (SolverPreDefinedModel.getElementsGeometry3D().equals(ElementsGeometry3DSelector.HEXAHEDRAL)) {
      return HEXAHEDRAL;
    }

    System.out.print("\nError defining 3D Elements geometry while generating mesh.\n" + "<< "
        + SolverPreDefinedModel.getElementsGeometry3D() + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();
  }
  
  
}