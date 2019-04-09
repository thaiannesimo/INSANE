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
import br.ufmg.dees.insane.model.femmodel.shape.BL1;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other2;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.model.femmodel.shape.BT1;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.ElementsGeometry2DSelector;

/**  */
public class Shapes {

  public static final String CONSTANT = "CONSTANT";
  public static final String LINEAR = "LINEAR";
  public static final String QUADRATIC = "QUADRATIC";
  public static final String CELL_WITH_EMBEDDED_DISCONT = "CELL_WITH_EMBEDDED_DISCONT";
  
  public static final String CONSTANT2 = "CONSTANT2";
  public static final String CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS = "CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS";
  
  public static final String LINEAR_CELL = "LINEAR_CELL";
  public static final String CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL = "CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL";
  
  public static final String TRIANGULAR = "TRIANGULAR";
  public static final String QUADRILATERAL = "QUADRILATERAL";

  public static final String EDGE = "EDGE";
  public static final String SURFACE = "SURFACE";

  /**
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

      // if (Solver.METHOD.equals(MethodSelector.FEM)) {
      //
      // if (elemType.equals(Shapes.LINEAR)) {
      // shape = model.getShape(Q4.class.getSimpleName());
      // if (shape == null) { shape = new Q4(); model.add(shape); }
      // return shape;
      // }
      //
      // }
      //
      // if (Solver.METHOD.equals(MethodSelector.BEM)) {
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
      
      if (elemType.equals(Shapes.CONSTANT2) || elemType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS)) {
        if (elemGeometry.equals(Shapes.QUADRILATERAL)) {
          shape = model.getShape(BQ1Other.class.getSimpleName());
          if (shape == null) {
            shape = new BQ1Other();
            model.add(shape);
          }
          return shape;
        }
      }
      
      if (elemType.equals(Shapes.LINEAR_CELL) || elemType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL)) {
        if (elemGeometry.equals(Shapes.QUADRILATERAL)) {
          shape = model.getShape(BQ4.class.getSimpleName());
          if (shape == null) {
            shape = new BQ4();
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

    // }

    System.out.print("\nError defining shape function while generating mesh.\n\n");

    throw new UnsupportedOperationException();

  }

  /**
   * @param elemType A String.
   * @return A String
   */
  public static String get1DElementType(String elemType) {

    if (Solver.getShapeType1D().equals(Mesh.CONSTANT)) {
      return CONSTANT;
    }
    if (Solver.getShapeType1D().equals(Mesh.LINEAR)) {
      return LINEAR;
    }
    if (Solver.getShapeType1D().equals(Mesh.QUADRATIC)) {
      return QUADRATIC;
    }
    if (Solver.getShapeType1D().equals(Mesh.AS_DEFINED_BY_MODEL)) {
      return elemType;
    }

    System.out.print("\nError defining shape function order while generating mesh.\n" + "<< " + Solver.getShapeType1D()
        + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();
  }

  /**
   * @param elemType A String.
   * @return A String
   */
  public static String get2DElementType(String elemType) {

    if (Solver.getShapeType2D().equals(Mesh.CONSTANT)) {
      return CONSTANT;
    }
    if (Solver.getShapeType2D().equals(Mesh.LINEAR)) {
      return LINEAR;
    }
    if (Solver.getShapeType2D().equals(Mesh.QUADRATIC)) {
      return QUADRATIC;
    }
    if (Solver.getShapeType2D().equals(Mesh.CELL_WITH_EMBEDDED_DISCONT)) {
      return CELL_WITH_EMBEDDED_DISCONT;
    }
    if (Solver.getShapeType2D().equals(Mesh.CONSTANT2)) {
      return CONSTANT2;
    }
    if (Solver.getShapeType2D().equals(Mesh.CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS)) {
      return CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS;
    }
    if (Solver.getShapeType2D().equals(Mesh.CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL)) {
      return CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL;
    }
    if (Solver.getShapeType2D().equals(Mesh.LINEAR_CELL)) {
      return LINEAR_CELL;
    }
    if (Solver.getShapeType2D().equals(Mesh.AS_DEFINED_BY_MODEL)) {
      return elemType;
    }

    System.out.print("\nError defining shape function order while generating mesh.\n" + "<< " + Solver.getShapeType2D()
        + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();
  }

  /**
   * @param elemType A String.
   * @return A String
   */
  public static String get3DElementType(String elemType) {

    if (Solver.getShapeType3D().equals(Mesh.CONSTANT)) {
      return CONSTANT;
    }
    if (Solver.getShapeType3D().equals(Mesh.LINEAR)) {
      return LINEAR;
    }
    if (Solver.getShapeType3D().equals(Mesh.QUADRATIC)) {
      return QUADRATIC;
    }
    if (Solver.getShapeType3D().equals(Mesh.AS_DEFINED_BY_MODEL)) {
      return elemType;
    }

    System.out.print("\nError defining shape function order while generating mesh.\n" + "<< " + Solver.getShapeType3D()
        + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();
  }

  /**
   * @param elemGeometry A String.
   * @return A String
   */
  public static String get2DElementGeometry(String elemGeometry) {

    if (Solver.getElementsGeometry2D().equals(ElementsGeometry2DSelector.TRIANGULAR)) {
      return TRIANGULAR;
    }
    if (Solver.getElementsGeometry2D().equals(ElementsGeometry2DSelector.QUADRILATERAL)) {
      return QUADRILATERAL;
    }

    System.out.print("\nError defining 2D Elements geometry while generating mesh.\n" + "<< "
        + Solver.getElementsGeometry2D() + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();
  }

}
