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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;

/**
 * A class representing a flat-top shape function for the Q4 element.
 * 
 * @author Mohammad Malekan
 * @since May 2017
 */
public class Q4FlatTop extends Q4 implements Serializable {

  private static final long serialVersionUID = 1L;
  
  public IVector getGeometricShapeFunction(double[] g, IMatrix cN) {
    return super.getShapeFunction(g, cN);
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];

    IVector n = new IVector(4);
//    double sigma = 0.25;
//    double l = 1;
//    double h = 2;//distance between two nodes
//    double xj = -1;//xi coordinate of node number 1
//    double yj = -1;//eta coordinate of node number 1
    
    //some info for ranges definition:
    // 0.5 ---> h*sigma
    double n0 = 0;
    if ((a >= -1 && a <= -0.5) && (b >= -1 && b <= -0.5)) {
      n0 = 1;
      
    } else if ((a >= -1 && a <= -0.5) && (b > -0.5 && b < 0.5)) {
      n0 = 1.5 - b;
      
    } else if ((a > -0.5 && a < 0.5) && (b >= -1 && b <= -0.5)) {
      n0 = 1.5 - a;
      
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5)) {
      n0 = (1.5 - a) * (1.5 - b);
    
    } else if ((a <= 1 && a >= 0.5) || (b <= 1 && b >= 0.5)) {
      n0 = 0;
    }
    
    double n1 = 0;
    if ((a >= -1 && a <= -0.5) || (b <= 1 && b >= 0.5)) {
      n1 = 0;
    
    } else if ((a > -0.5 && a < 0.5) && (b >= -1 && b <= -0.5)) {
      n1 = -0.5 + a;
    
    } else if ((a <= 1 && a >= 0.5) && (b > -0.5 && b < 0.5)) {
      n1 = 1.5 - b;
    
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5)) {
      n1 = (-0.5 + a) * (1.5 - b);
    
    } else if ((a <= 1 && a >= 0.5) && (b >= -1 && b <= -0.5)) {
      n1 = 1;
    }
    
    double n2 = 0;
    if ((a >= -1 && a <= -0.5) || (b >= -1 && b <= -0.5)) {
      n2 = 0;
    
    } else if ((a > -0.5 && a < 0.5) && (b >= 0.5 && b <= 1)) {
      n2 = a - 0.5;
    
    } else if ((a <= 1 && a >= 0.5) && (b > -0.5 && b < 0.5)) {
      n2 = b - 0.5;
    
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5)) {
      n2 = (a - 0.5) * (b - 0.5);
    
    } else if ((a <= 1 && a >= 0.5) && (b >= 0.5 && b <= 1)) {
      n2 = 1;
    }
    
    double n3 = 0;
    if ((a >= 0.5 && a <= 1) || (b >= -1 && b <= -0.5)) {
      n3 = 0;
    
    } else if ((a >= -1 && a <= -0.5) && (b >= 0.5 && b <= 1)) {
      n3 = 1;
    
    } else if ((a >= -1 && a <= -0.5) && (b > -0.5 && b < 0.5)) {
      n3 = b - 0.5;
    
    } else if ((b >= 0.5 && b <= 1) && (a > -0.5 && a < 0.5)) {
      n3 = 1.5 - a;
    
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5))  {
      n3 = (1.5 - a) * (b - 0.5);
    }
    
    //sigma = 0.1
//    double n0 = 0;
//    if ((a >= -1 && a <= -0.8) && (b >= -1 && b <= -0.8)) {
//      n0 = 1;
//      
//    } else if ((a >= -1 && a <= -0.8) && (b > -0.8 && b < 0.8)) {
//      n0 = 1 - (b - 0.2) / 1.6;
//      
//    } else if ((a > -0.8 && a < 0.8) && (b >= -1 && b <= -0.8)) {
//      n0 = 1 - (a - 0.2) / 1.6;
//      
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8)) {
//      n0 = (1 - (a - 0.2) / 1.6) * (1 - (b - 0.2) / 1.6);
//    
//    } else if ((a <= 1 && a >= 0.8) || (b <= 1 && b >= 0.8)) {
//      n0 = 0;
//    }
//    
//    double n1 = 0;
//    if ((a >= -1 && a <= -0.8) || (b <= 1 && b >= 0.8)) {
//      n1 = 0;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b >= -1 && b <= -0.8)) {
//      n1 = (a - 0.2) / 1.6;
//    
//    } else if ((a <= 1 && a >= 0.8) && (b > -0.8 && b < 0.8)) {
//      n1 = 1 - (b - 0.2) / 1.6;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8)) {
//      n1 = ((a - 0.2) / 1.6) * (1 - (b - 0.2) / 1.6);
//    
//    } else if ((a <= 1 && a >= 0.8) && (b >= -1 && b <= -0.8)) {
//      n1 = 1;
//    }
//    
//    double n2 = 0;
//    if ((a >= -1 && a <= -0.8) || (b >= -1 && b <= -0.8)) {
//      n2 = 0;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b >= 0.8 && b <= 1)) {
//      n2 = (a - 0.2) / 1.6;
//    
//    } else if ((a <= 1 && a >= 0.8) && (b > -0.8 && b < 0.8)) {
//      n2 = (b - 0.2) / 1.6;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8)) {
//      n2 = ((a - 0.2) / 1.6) * ((b - 0.2) / 1.6);
//    
//    } else if ((a <= 1 && a >= 0.8) && (b >= 0.8 && b <= 1)) {
//      n2 = 1;
//    }
//    
//    double n3 = 0;
//    if ((a >= 0.8 && a <= 1) || (b >= -1 && b <= -0.8)) {
//      n3 = 0;
//    
//    } else if ((a >= -1 && a <= -0.8) && (b >= 0.8 && b <= 1)) {
//      n3 = 1;
//    
//    } else if ((a >= -1 && a <= -0.8) && (b > -0.8 && b < 0.8)) {
//      n3 = (b - 0.2) / 1.6;
//    
//    } else if ((b >= 0.8 && b <= 1) && (a > -0.8 && a < 0.8)) {
//      n3 = 1 - (a - 0.2) / 1.6;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8))  {
//      n3 = (1 - (a - 0.2) / 1.6) * ((b - 0.2) / 1.6);
//    }

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);

    return (n);
  }

  public IMatrix getGeometricDerivedShapeFunction(double[] g, IMatrix cN) {
    return super.getDerivedShapeFunction(g, cN);
  }
  
  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];

    IMatrix dl = new IMatrix(2, 4);
    
//    double sigma = 0.25;
//    double l = 1;
//    double h = 2;//distance between two nodes
//    double xj = -1;//xi coordinate of node number 1
//    double yj = -1;//eta coordinate of node number 1
    
    //derivatives with respect to the xi (i.e. a)
    double dl0 = 0;
    if (((a >= -1 && a <= -0.5) && (b >= -1 && b <= -0.5)) || ((a <= 1 && a >= 0.5) || (b <= 1 && b >= 0.5))) {
      dl0 = 0;
      
    } else if ((a >= -1 && a <= -0.5) && (b > -0.5 && b < 0.5)) {
      dl0 = 0;
      
    } else if ((a > -0.5 && a < 0.5) && (b >= -1 && b <= -0.5)) {
      dl0 = -1;
      
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5)) {
      dl0 = b - 1.5;
    
    }
    
    double dl1 = 0;
    if (((a >= -1 && a <= -0.5) || (b <= 1 && b >= 0.5)) || ((a <= 1 && a >= 0.5) && (b >= -1 && b <= -0.5))) {
      dl1 = 0;
    
    } else if ((a > -0.5 && a < 0.5) && (b >= -1 && b <= -0.5)) {
      dl1 = 1;
    
    } else if ((a <= 1 && a >= 0.5) && (b > -0.5 && b < 0.5)) {
      dl1 = 0;
    
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5)) {
      dl1 = 1.5 - b;
    
    }
    
    double dl2 = 0;
    if (((a >= -1 && a <= -0.5) || (b >= -1 && b <= -0.5)) || (a <= 1 && a >= 0.5) && (b >= 0.5 && b <= 1)) {
      dl2 = 0;
    
    } else if ((a > -0.5 && a < 0.5) && (b >= 0.5 && b <= 1)) {
      dl2 = 1;
    
    } else if ((a <= 1 && a >= 0.5) && (b > -0.5 && b < 0.5)) {
      dl2 = 0;
    
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5)) {
      dl2 = b - 0.5;
    
    }
    
    double dl3 = 0;
    if (((a >= 0.5 && a <= 1) || (b >= -1 && b <= -0.5)) || ((a >= -1 && a <= -0.5) && (b >= 0.5 && b <= 1))) {
      dl3 = 0;
    
    }else if ((a >= -1 && a <= -0.5) && (b > -0.5 && b < 0.5)) {
      dl3 = 0;
    
    } else if ((b >= 0.5 && b <= 1) && (a > -0.5 && a < 0.5)) {
      dl3 = -1;
    
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5))  {
      dl3 = -b + 0.5;
    }
    
    //derivatives with respect to the eta (i.e. b)
    double dl4 = 0;
    if (((a >= -1 && a <= -0.5) && (b >= -1 && b <= -0.5)) || ((a <= 1 && a >= 0.5) || (b <= 1 && b >= 0.5))) {
      dl4 = 0;
      
    } else if ((a >= -1 && a <= -0.5) && (b > -0.5 && b < 0.5)) {
      dl4 = -1;
      
    } else if ((a > -0.5 && a < 0.5) && (b >= -1 && b <= -0.5)) {
      dl4 = 0;
      
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5)) {
      dl4 = a - 1.5;
    
    }
    
    double dl5 = 0;
    if (((a >= -1 && a <= -0.5) || (b <= 1 && b >= 0.5)) || ((a <= 1 && a >= 0.5) && (b >= -1 && b <= -0.5))) {
      dl5 = 0;
    
    } else if ((a > -0.5 && a < 0.5) && (b >= -1 && b <= -0.5)) {
      dl5 = 0;
    
    } else if ((a <= 1 && a >= 0.5) && (b > -0.5 && b < 0.5)) {
      dl5 = -1;
    
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5)) {
      dl5 = 0.5 - a;
    
    }
    
    double dl6 = 0;
    if (((a >= -1 && a <= -0.5) || (b >= -1 && b <= -0.5)) || ((a <= 1 && a >= 0.5) && (b >= 0.5 && b <= 1))) {
      dl6 = 0;
    
    } else if ((a > -0.5 && a < 0.5) && (b >= 0.5 && b <= 1)) {
      dl6 = 0;
    
    } else if ((a <= 1 && a >= 0.5) && (b > -0.5 && b < 0.5)) {
      dl6 = 1;
    
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5)) {
      dl6 = a - 0.5;
    
    }
    
    double dl7 = 0;
    if (((a >= 0.5 && a <= 1) || (b >= -1 && b <= -0.5)) || ((a >= -1 && a <= -0.5) && (b >= 0.5 && b <= 1))) {
      dl7 = 0;
    
    } else if ((a >= -1 && a <= -0.5) && (b > -0.5 && b < 0.5)) {
      dl7 = 1;
    
    } else if ((b >= 0.5 && b <= 1) && (a > -0.5 && a < 0.5)) {
      dl7 = 0;
    
    } else if ((a > -0.5 && a < 0.5) && (b > -0.5 && b < 0.5))  {
      dl7 = 1.5 - a;
    }
    
    
    //sigma = 0.1
//    double dl0 = 0;
//    if (((a >= -1 && a <= -0.8) && (b >= -1 && b <= -0.8)) || ((a <= 1 && a >= 0.8) || (b <= 1 && b >= 0.8))) {
//      dl0 = 0;
//      
//    } else if ((a >= -1 && a <= -0.8) && (b > -0.5 && b < 0.8)) {
//      dl0 = 0;
//      
//    } else if ((a > -0.8 && a < 0.8) && (b >= -1 && b <= -0.8)) {
//      dl0 = -1 / 1.6;
//      
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.5 && b < 0.8)) {
//      dl0 = (-1/1.6) * (1 - (b - 0.2) / 1.6);
//    
//    }
//    
//    double dl1 = 0;
//    if (((a >= -1 && a <= -0.8) || (b <= 1 && b >= 0.8)) || ((a <= 1 && a >= 0.8) && (b >= -1 && b <= -0.8))) {
//      dl1 = 0;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b >= -1 && b <= -0.8)) {
//      dl1 = 1 / 1.6;
//    
//    } else if ((a <= 1 && a >= 0.8) && (b > -0.8 && b < 0.8)) {
//      dl1 = 0;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8)) {
//      dl1 = (1/1.6) * (1 - (b - 0.2) / 1.6);
//    
//    }
//    
//    double dl2 = 0;
//    if (((a >= -1 && a <= -0.8) || (b >= -1 && b <= -0.8)) || ((a <= 1 && a >= 0.8) && (b >= 0.8 && b <= 1))) {
//      dl2 = 0;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b >= 0.8 && b <= 1)) {
//      dl2 = 1 / 1.6;
//    
//    } else if ((a <= 1 && a >= 0.8) && (b > -0.8 && b < 0.8)) {
//      dl2 = 0;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8)) {
//      dl2 = (1/1.6) * ((b - 0.2) / 1.6);
//    
//    }
//    
//    double dl3 = 0;
//    if (((a >= 0.8 && a <= 1) || (b >= -1 && b <= -0.8)) || ((a >= -1 && a <= -0.8) && (b >= 0.8 && b <= 1))) {
//      dl3 = 0;
//    
//    }else if ((a >= -1 && a <= -0.8) && (b > -0.8 && b < 0.8)) {
//      dl3 = 0;
//    
//    } else if ((b >= 0.8 && b <= 1) && (a > -0.8 && a < 0.8)) {
//      dl3 = -1 / 1.6;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8))  {
//      dl3 = (-1/1.6) * ((b - 0.2) / 1.6);
//    }
//    
//    
//    //derivatives with respect to the eta (i.e. b)
//    double dl4 = 0;
//    if (((a >= -1 && a <= -0.8) && (b >= -1 && b <= -0.8)) || ((a <= 1 && a >= 0.8) || (b <= 1 && b >= 0.8))) {
//      dl4 = 0;
//      
//    } else if ((a >= -1 && a <= -0.8) && (b > -0.8 && b < 0.8)) {
//      dl4 = -1 / 1.6;
//      
//    } else if ((a > -0.8 && a < 0.8) && (b >= -1 && b <= -0.8)) {
//      dl4 = 0;
//      
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8)) {
//      dl4 = (-1/1.6) * (1 - (a - 0.2) / 1.6);
//    
//    }
//    
//    double dl5 = 0;
//    if (((a >= -1 && a <= -0.8) || (b <= 1 && b >= 0.8)) || ((a <= 1 && a >= 0.8) && (b >= -1 && b <= -0.8))) {
//      dl5 = 0;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b >= -1 && b <= -0.8)) {
//      dl5 = 0;
//    
//    } else if ((a <= 1 && a >= 0.8) && (b > -0.8 && b < 0.8)) {
//      dl5 = -1 / 1.6;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8)) {
//      dl5 = (-1/1.6) * ((a - 0.2) / 1.6);
//    
//    }
//    
//    double dl6 = 0;
//    if (((a >= -1 && a <= -0.8) || (b >= -1 && b <= -0.8)) || ((a <= 1 && a >= 0.8) && (b >= 0.8 && b <= 1))) {
//      dl6 = 0;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b >= 0.8 && b <= 1)) {
//      dl6 = 0;
//    
//    } else if ((a <= 1 && a >= 0.8) && (b > -0.8 && b < 0.5)) {
//      dl6 = 1 / 1.6;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.5)) {
//      dl6 = (1/1.6) * ((a - 0.2) / 1.6);
//    
//    }
//    
//    double dl7 = 0;
//    if (((a >= 0.8 && a <= 1) || (b >= -1 && b <= -0.8)) || ((a >= -1 && a <= -0.8) && (b >= 0.8 && b <= 1))) {
//      dl7 = 0;
//    
//    } else if ((a >= -1 && a <= -0.8) && (b > -0.8 && b < 0.8)) {
//      dl7 = 1 / 1.6;
//    
//    } else if ((b >= 0.8 && b <= 1) && (a > -0.8 && a < 0.8)) {
//      dl7 = 0;
//    
//    } else if ((a > -0.8 && a < 0.8) && (b > -0.8 && b < 0.8))  {
//      dl7 = (1/1.6) * (1 - (a - 0.2) / 1.6);
//    }

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    dl.setElement(0, 3, dl3);

    // derivadas em relacao a eta na linha 1 da IMatrix
    dl.setElement(1, 0, dl4);
    dl.setElement(1, 1, dl5);
    dl.setElement(1, 2, dl6);
    dl.setElement(1, 3, dl7);

    return (dl);
  }

  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(2, 4);

    // coordenadas naturais de xi
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, 1);
    natCoords.setElement(0, 2, 1);
    natCoords.setElement(0, 3, -1);

    // coordenadas naturais de eta
    natCoords.setElement(1, 0, -1);
    natCoords.setElement(1, 1, -1);
    natCoords.setElement(1, 2, 1);
    natCoords.setElement(1, 3, 1);

    return natCoords;
  }

  @Override
  public String getType() {
    return "Q4FlatTop";
  }

  @Override
  public NaturalCoordsShape getLineShape() {
    return new L2();
  }

  @Override
  public NaturalCoordsShape getAreaShape() {
    return new Q4FlatTop();
  }

  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new Q4FlatTop();
  }

  @Override
  public int getIntegrationOrder() {
    return 2;
  }

  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 2, 2 };
    return a;
  }

  @Override
  public int getNumberOfNodes() {
    return 4;
  }

  @Override
  public int getNumberOfNaturalCoords() {
    return 2;
  }

}