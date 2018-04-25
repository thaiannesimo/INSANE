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

package br.ufmg.dees.insane.draw;

import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import com.jogamp.opengl.GL2;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;

/**
 * ElementLineLoadDraw class.
 * @author Debora Cordeiro
 * @since March 2010
 */
public abstract class ElementLineLoadDraw extends Draw {

  private ArrayList<IPoint3d> list;
  private ArrayList<Double> listLocal;
  private IMatrix m;
  private double scaleFactor;
  private double valueA;
  private double valueB;
  private double lenght;

  /**
   * Inner class DX.
   */
  public static class Dx extends ElementLineLoadDraw {

    /**
     * The constructor of this class.
     * 
     * @param list list
     * @param vLocal local
     * @param view v
     * @param represents r
     * @param m matrix
     * @param scaleFactor sf
     * @param valueA a
     * @param valueB b
     * @param lenght l.
     */
    public Dx(ArrayList<IPoint3d> list, ArrayList<Double> vLocal, IView view, Object represents, IMatrix m,
        double scaleFactor, double valueA, double valueB, double lenght) {
      this.setList(list);
      this.setView(view);
      this.setRepresents(represents);
      this.setM(m);
      this.setScaleFactor(scaleFactor);
      this.setValueA(valueA);
      this.setValueB(valueB);
      this.setLenght(lenght);
      this.setListLocal(vLocal);
    }

    @Override
    public void draw(GL2 gl) {

      for (int i = 0; i < this.getList().size(); i++) {
        LoadDraw draw = new LoadDraw.Dx(this.getList().get(i), this.getView(), null, this.getM());
        double heigth = this.getHeightInDrawUnits(this.getListLocal().get(i));
        draw.setDelta(Math.abs(heigth));
        if (heigth >= 0.0) {
          draw.setOrientation(1);
        } else {
          draw.setOrientation(-1);
        }

        draw.draw(gl);
      }
    }
  }

  /**
   * Inner class DY.
   */
  public static class Dy extends ElementLineLoadDraw {

    /**
     * The constructor of this class.
     * 
     * @param list list
     * @param vLocal local
     * @param view v
     * @param represents r
     * @param m matrix
     * @param scaleFactor sf
     * @param valueA a
     * @param valueB b
     * @param lenght l.
     */
    public Dy(ArrayList<IPoint3d> list, ArrayList<Double> vLocal, IView view, Object represents, IMatrix m,
        double scaleFactor, double valueA, double valueB, double lenght) {
      this.setList(list);
      this.setView(view);
      this.setRepresents(represents);
      this.setM(m);
      this.setScaleFactor(scaleFactor);
      this.setValueA(valueA);
      this.setValueB(valueB);
      this.setLenght(lenght);
      this.setListLocal(vLocal);
    }

    @Override
    public void draw(GL2 gl) {
      for (int i = 0; i < this.getList().size(); i++) {
        LoadDraw draw = new LoadDraw.Dy(this.getList().get(i), this.getView(), null, this.getM());
        double heigth = this.getHeightInDrawUnits(this.getListLocal().get(i));
        draw.setDelta(Math.abs(heigth));
        if (heigth >= 0.0) {
          draw.setOrientation(1);
        } else {
          draw.setOrientation(-1);
        }

        draw.draw(gl);
      }
    }

  }

  /**
   * Inner class DZ.
   */
  public static class Dz extends ElementLineLoadDraw {

    /**
     * The constructor of this class.
     * 
     * @param list list
     * @param vLocal local
     * @param view v
     * @param represents r
     * @param m matrix
     * @param scaleFactor sf
     * @param valueA a
     * @param valueB b
     * @param lenght l.
     */
    public Dz(ArrayList<IPoint3d> list, ArrayList<Double> vLocal, IView view, Object represents, IMatrix m,
        double scaleFactor, double valueA, double valueB, double lenght) {
      this.setList(list);
      this.setView(view);
      this.setRepresents(represents);
      this.setM(m);
      this.setScaleFactor(scaleFactor);
      this.setValueA(valueA);
      this.setValueB(valueB);
      this.setLenght(lenght);
      this.setListLocal(vLocal);
    }

    @Override
    public void draw(GL2 gl) {
      for (int i = 0; i < this.getList().size(); i++) {
        LoadDraw draw = new LoadDraw.Dz(this.getList().get(i), this.getView(), null, this.getM());
        double heigth = this.getHeightInDrawUnits(this.getListLocal().get(i));
        draw.setDelta(Math.abs(heigth));
        if (heigth >= 0.0) {
          draw.setOrientation(1);
        } else {
          draw.setOrientation(-1);
        }

        draw.draw(gl);
      }

    }

  }

  /**
   * Inner class RX.
   */
  public static class Rx extends ElementLineLoadDraw {

    /**
     * The constructor of this class.
     * 
     * @param list list
     * @param vLocal local
     * @param view v
     * @param represents r
     * @param m matrix
     * @param scaleFactor sf
     * @param valueA a
     * @param valueB b
     * @param lenght l.
     */
    public Rx(ArrayList<IPoint3d> list, ArrayList<Double> vLocal, IView view, Object represents, IMatrix m,
        double scaleFactor, double valueA, double valueB, double lenght) {
      this.setList(list);
      this.setView(view);
      this.setRepresents(represents);
      this.setM(m);
      this.setScaleFactor(scaleFactor);
      this.setValueA(valueA);
      this.setValueB(valueB);
      this.setLenght(lenght);
      this.setListLocal(vLocal);
    }

    @Override
    public void draw(GL2 gl) {
      for (int i = 0; i < this.getList().size(); i++) {
        LoadDraw draw = new LoadDraw.Rx(this.getList().get(i), this.getView(), null, this.getM());
        double heigth = this.getHeightInDrawUnits(this.getListLocal().get(i));
        draw.setDelta(Math.abs(heigth));
        if (heigth >= 0.0) {
          draw.setOrientation(1);
        } else {
          draw.setOrientation(-1);
        }

        draw.draw(gl);
      }
    }

  }

  /**
   * Inner class RXPlate.
   */
  public static class RxPlate extends ElementLineLoadDraw {

    /**
     * The constructor of this class.
     * 
     * @param list list
     * @param vLocal local
     * @param view v
     * @param represents r
     * @param m matrix
     * @param scaleFactor sf
     * @param valueA a
     * @param valueB b
     * @param lenght l.
     */
    public RxPlate(ArrayList<IPoint3d> list, ArrayList<Double> vLocal, IView view, Object represents, IMatrix m,
        double scaleFactor, double valueA, double valueB, double lenght) {
      this.setList(list);
      this.setView(view);
      this.setRepresents(represents);
      this.setM(m);
      this.setScaleFactor(scaleFactor);
      this.setValueA(valueA);
      this.setValueB(valueB);
      this.setLenght(lenght);
      this.setListLocal(vLocal);
    }

    @Override
    public void draw(GL2 gl) {
      for (int i = 0; i < this.getList().size(); i++) {
        LoadDraw draw = new LoadDraw.RxPlate(this.getList().get(i), this.getView(), null, this.getM());
        double heigth = this.getHeightInDrawUnits(this.getListLocal().get(i));
        draw.setDelta(Math.abs(heigth));
        if (heigth >= 0.0) {
          draw.setOrientation(1);
        } else {
          draw.setOrientation(-1);
        }

        draw.draw(gl);
      }
    }
  }

  /**
   * Inner class RY.
   */
  public static class Ry extends ElementLineLoadDraw {

    /**
     * The constructor of this class.
     * 
     * @param list list
     * @param vLocal local
     * @param view v
     * @param represents r
     * @param m matrix
     * @param scaleFactor sf
     * @param valueA a
     * @param valueB b
     * @param lenght l.
     */
    public Ry(ArrayList<IPoint3d> list, ArrayList<Double> vLocal, IView view, Object represents, IMatrix m,
        double scaleFactor, double valueA, double valueB, double lenght) {
      this.setList(list);
      this.setView(view);
      this.setRepresents(represents);
      this.setM(m);
      this.setScaleFactor(scaleFactor);
      this.setValueA(valueA);
      this.setValueB(valueB);
      this.setLenght(lenght);
      this.setListLocal(vLocal);
    }

    @Override
    public void draw(GL2 gl) {
      for (int i = 0; i < this.getList().size(); i++) {
        LoadDraw draw = new LoadDraw.Ry(this.getList().get(i), this.getView(), null, this.getM());
        double heigth = this.getHeightInDrawUnits(this.getListLocal().get(i));
        draw.setDelta(Math.abs(heigth));
        if (heigth >= 0.0) {
          draw.setOrientation(1);
        } else {
          draw.setOrientation(-1);
        }

        draw.draw(gl);
      }
    }
  }

  /**
   * Inner class RYPlate.
   */
  public static class RyPlate extends ElementLineLoadDraw {

    /**
     * The constructor of this class.
     * 
     * @param list list
     * @param vLocal local
     * @param view v
     * @param represents r
     * @param m matrix
     * @param scaleFactor sf
     * @param valueA a
     * @param valueB b
     * @param lenght l.
     */
    public RyPlate(ArrayList<IPoint3d> list, ArrayList<Double> vLocal, IView view, Object represents, IMatrix m,
        double scaleFactor, double valueA, double valueB, double lenght) {
      this.setList(list);
      this.setView(view);
      this.setRepresents(represents);
      this.setM(m);
      this.setScaleFactor(scaleFactor);
      this.setValueA(valueA);
      this.setValueB(valueB);
      this.setLenght(lenght);
      this.setListLocal(vLocal);
    }

    @Override
    public void draw(GL2 gl) {
      for (int i = 0; i < this.getList().size(); i++) {
        LoadDraw draw = new LoadDraw.RyPlate(this.getList().get(i), this.getView(), null, this.getM());
        double heigth = this.getHeightInDrawUnits(this.getListLocal().get(i));
        draw.setDelta(Math.abs(heigth));
        if (heigth >= 0.0) {
          draw.setOrientation(1);
        } else {
          draw.setOrientation(-1);
        }

        draw.draw(gl);
      }
    }

  }

  /**
   * Inner class RZ.
   */
  public static class Rz extends ElementLineLoadDraw {

    /**
     * The constructor of this class.
     * 
     * @param list list
     * @param vLocal local
     * @param view v
     * @param represents r
     * @param m matrix
     * @param scaleFactor sf
     * @param valueA a
     * @param valueB b
     * @param lenght l.
     */
    public Rz(ArrayList<IPoint3d> list, ArrayList<Double> vLocal, IView view, Object represents, IMatrix m,
        double scaleFactor, double valueA, double valueB, double lenght) {
      this.setList(list);
      this.setView(view);
      this.setRepresents(represents);
      this.setM(m);
      this.setScaleFactor(scaleFactor);
      this.setValueA(valueA);
      this.setValueB(valueB);
      this.setLenght(lenght);
      this.setListLocal(vLocal);
    }

    @Override
    public void draw(GL2 gl) {
      for (int i = 0; i < this.getList().size(); i++) {
        LoadDraw draw = new LoadDraw.Rz(this.getList().get(i), this.getView(), null, this.getM());
        double heigth = this.getHeightInDrawUnits(this.getListLocal().get(i));
        draw.setDelta(Math.abs(heigth));
        if (heigth >= 0.0) {
          draw.setOrientation(1);
        } else {
          draw.setOrientation(-1);
        }

        draw.draw(gl);
      }
    }

  }

  /**
   * Transforms a point from global to local coordinate system.
   * 
   * @param point A point in global coordinate system
   * @return The point in global coordinate system.
   */
  public IPoint3d rotate(IPoint3d point) {

    IPoint3d p = new IPoint3d(point.getX(), point.getY(), point.getZ());
    IVector pVector = p.toVector();

    IMatrix rot = new IMatrix(this.getM());
    rot.transpose();
    IVector temp = rot.mul(pVector);

    return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
  }

  /**
   * Returns height in draw units.
   * @param x x
   * @return height in draw units
   */
  public double getHeightInDrawUnits(double x) {
    return (valueA + ((valueB - valueA) / lenght) * (x - listLocal.get(0))) * scaleFactor;
  }

  /**
   * Returns the m.
   * @return the m
   */
  public IMatrix getM() {
    return m;
  }

  /**
   * Returns the list.
   * @return the list
   */
  public ArrayList<IPoint3d> getList() {
    return list;
  }

  /**
   * Sets the list.
   * @param list the list to set
   */
  public void setList(ArrayList<IPoint3d> list) {
    this.list = list;
  }

  /**
   * Returns the scaleFactor.
   * @return the scaleFactor
   */
  public double getScaleFactor() {
    return scaleFactor;
  }

  /**
   * Sets the scaleFactor.
   * @param scaleFactor the scaleFactor to set
   */
  public void setScaleFactor(double scaleFactor) {
    this.scaleFactor = scaleFactor;
  }

  /**
   * Returns the valueA.
   * @return the valueA
   */
  public double getValueA() {
    return valueA;
  }

  /**
   * Sets the valueA.
   * @param valueA the valueA to set
   */
  public void setValueA(double valueA) {
    this.valueA = valueA;
  }

  /**
   * Returns the valueB.
   * @return the valueB
   */
  public double getValueB() {
    return valueB;
  }

  /**
   * Sets the valueB.
   * @param valueB the valueB to set
   */
  public void setValueB(double valueB) {
    this.valueB = valueB;
  }

  /**
   * Returns the lenght.
   * @return the lenght
   */
  public double getLenght() {
    return lenght;
  }

  /**
   * Sets the lenght.
   * @param lenght the lenght to set
   */
  public void setLenght(double lenght) {
    this.lenght = lenght;
  }

  /**
   * Returns the listLocal.
   * @return the listLocal
   */
  public ArrayList<Double> getListLocal() {
    return listLocal;
  }

  /**
   * Sets the listLocal.
   * @param listLocal the listLocal to set
   */
  public void setListLocal(ArrayList<Double> listLocal) {
    this.listLocal = listLocal;
  }

  /**
   * Sets m.
   * @param m the m to set
   */
  public void setM(IMatrix m) {
    this.m = m;
  }

  @Override
  public Rectangle getBounds() {
    return null;
  }

  @Override
  public Point getLocation() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Shape getRotatedBounds() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setLocation(Point loc) {
    // TODO Auto-generated method stub
  }
  
}