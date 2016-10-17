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

package br.ufmg.dees.insane.parser.transcriptor.modeldata;

/**
 * A class that represents the node model in ANSYS.
 * 
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class NodeTranscription {

  private double x;
  private double y;
  private double z;
  private String id;
  private boolean[] restr;
  private boolean[] restrGL;
  private EnrichedTranscription enr;
  private ElementTranscription[] elem;
  private double fEscalar;
  private int gL;
  private double cargaX;
  private double cargaY;
  private double cargaZ;

  /**
   * The constructor of this class.
   * 
   * @param x coord x
   * @param y coord y
   * @param z coord z
   * @param id id
   * @param rest rest
   * @param enr enr
   * @param fEscalar fescalar
   * @param gL gl
   * @param cargaX load x
   * @param cargaY load y
   * @param cargaZ load z
   */
  public NodeTranscription(double x, double y, double z, String id, boolean[] rest, EnrichedTranscription enr,
      double fEscalar, int gL, double cargaX, double cargaY, double cargaZ) {
    super();
    this.x = x;
    this.y = y;
    this.z = z;
    this.id = id;
    this.restr = rest;
    this.enr = enr;
    this.fEscalar = fEscalar;
    this.gL = gL;
    this.cargaX = cargaX;
    this.cargaY = cargaY;
    this.cargaZ = cargaZ;

  }

  /**
   * The constructor of this class.
   * 
   * @param x coord x
   * @param y coord y
   * @param z coord z
   * @param id id
   * @param gL gl
   * @param enr enr
   */
  public NodeTranscription(double x, double y, double z, String id, int gL, EnrichedTranscription enr) {
    super();
    this.x = x;
    this.y = y;
    this.z = z;
    this.id = id;
    this.restr = new boolean[gL + enr.getnG() * gL];
    for (int i = 0; i < restr.length; i++) {
      restr[i] = false;
    }
    this.enr = enr;
    this.gL = gL;
    this.restrGL = new boolean[gL];
    this.cargaX = 0.0;
    this.cargaY = 0.0;
    this.cargaZ = 0.0;

  }

  /**
   * The constructor of this class.
   * 
   * @param x coord x
   * @param y coord y
   * @param z coord z
   * @param id id
   * @param gL gl
   */
  public NodeTranscription(double x, double y, double z, String id, int gL) {
    super();
    this.x = x;
    this.y = y;
    this.z = z;
    this.id = id;
    this.restr = new boolean[gL];
    for (int i = 0; i < restr.length; i++) {
      restr[i] = false;
    }
    this.gL = gL;
    this.restrGL = new boolean[gL];
    this.cargaX = 0.0;
    this.cargaY = 0.0;
    this.cargaZ = 0.0;

  }

  /**
   * @return string
   */
  public String grauLibGFEM() {
    String s = "";

    int gL = this.getgL();

    if (gL == 1) {
      s += "Dx ";
    } else if (gL == 2) {
      s += "Dx Dy ";
    } else if (gL == 3) {
      s += "Dx Dy Dz ";
    }

    String[] e = new String[enr.getnG() * gL];
    for (int i = 0; i < enr.getnG() * gL; i++) {
      int cont = i + 1;
      e[i] = "e" + cont + "";
    }

    for (int i = 0; i < e.length - 1; i++) {
      s += e[i] + " ";
    }
    for (int i = e.length - 1; i < e.length; i++) {
      s += e[i] + "";
    }

    return s;
  }

  /**
   * @return string
   */
  public String grauLibFEM() {
    String s = "";

    int gL = this.getgL();

    if (gL == 1) {
      s += "Dx";
    } else if (gL == 2) {
      s += "Dx Dy";
    } else if (gL == 3) {
      s += "Dx Dy Dz";
    }

    return s;
  }

  /**
   * @return string
   */
  public String printRestricao() {
    String s = "";

    for (int i = 0; i < this.getRestr().length - 1; i++) {
      s += this.getRestr()[i] + " ";
    }
    for (int i = this.getRestr().length - 1; i < this.getRestr().length; i++) {
      s += this.getRestr()[i] + "";
    }

    return s;
  }

  /**
   * @return string
   */
  public String printCoord() {
    String s = "";

    s += "" + this.getX() + " " + this.getY() + " " + this.getZ() + "";

    return s;
  }

  /**
   * @return string
   */
  public String printCarregamentoElemento() {
    String s = "";

    if (this.getgL() == 1) {
      s += "" + this.getCargaX() + "";
    } else if (this.getgL() == 2) {
      s += "" + this.getCargaX() + " " + this.getCargaY() + "";
    } else if (this.getgL() == 3) {
      s += "" + this.getCargaX() + " " + this.getCargaY() + " " + this.getCargaZ() + "";
    }

    return s;
  }

  /**
   * @return string
   */
  public String printCarregamentoNodal() {
    String s = "";

    if (this.getEnr() == null || this.getEnr().getId().equalsIgnoreCase("Tipo 0")) {
      if (this.getgL() == 1) {
        s += "" + this.getCargaX() + "";
      } else if (this.getgL() == 2) {
        s += "" + this.getCargaX() + " " + this.getCargaY() + "";
      } else if (this.getgL() == 3) {
        s += "" + this.getCargaX() + " " + this.getCargaY() + " " + this.getCargaZ() + "";
      }
    } else {
      double[] zero = new double[this.getgL() * this.getEnr().getnG()];
      for (int i = 0; i < zero.length; i++) {
        zero[i] = 0.0;
      }

      if (this.getgL() == 1) {
        s += "" + this.getCargaX() + " ";
        for (int i = 0; i < zero.length - 1; i++) {
          s += zero[i] + " ";
        }
        for (int i = zero.length - 1; i < zero.length; i++) {
          s += zero[i] + "";
        }

      } else if (this.getgL() == 2) {
        s += "" + this.getCargaX() + " " + this.getCargaY() + " ";
        for (int i = 0; i < zero.length - 1; i++) {
          s += zero[i] + " ";
        }
        for (int i = zero.length - 1; i < zero.length; i++) {
          s += zero[i] + "";
        }

      } else if (this.getgL() == 3) {
        s += "" + this.getCargaX() + " " + this.getCargaY() + " " + this.getCargaZ() + " ";
        for (int i = 0; i < zero.length - 1; i++) {
          s += zero[i] + " ";
        }
        for (int i = zero.length - 1; i < zero.length; i++) {
          s += zero[i] + "";
        }
      }
    }

    return s;
  }

  /**
   * Escalar factor.
   */
  public void fatorEscalar() {
    double dist = 0;
    ElementTranscription[] el = this.getElem();
    for (int i = 0; i < el.length; i++) {
      NodeTranscription[] inc = el[i].getInc();
      for (int j = 0; j < inc.length; j++) {
        double xQuad = Math.pow(this.getX() - inc[j].getX(), 2);
        double yQuad = Math.pow(this.getY() - inc[j].getY(), 2);
        double zQuad = Math.pow(this.getZ() - inc[j].getZ(), 2);
        double distTemp = Math.pow(xQuad + yQuad + zQuad, 0.5);

        if (distTemp > dist) {
          dist = distTemp;
        }
      }
    }
    this.setfEscalar(dist);
  }

  /**
   * Return the double.
   * 
   * @return the x the double.
   */
  public double getX() {
    return x;
  }

  /**
   * Set the double to x.
   * 
   * @param x the x to set
   */
  public void setX(double x) {
    this.x = x;
  }

  /**
   * Return the double.
   * 
   * @return the y the double.
   */
  public double getY() {
    return y;
  }

  /**
   * Set the double to y.
   * 
   * @param y the y to set
   */
  public void setY(double y) {
    this.y = y;
  }

  /**
   * Return the double.
   * 
   * @return the z the double.
   */
  public double getZ() {
    return z;
  }

  /**
   * Set the double to z.
   * 
   * @param z the z to set
   */
  public void setZ(double z) {
    this.z = z;
  }

  /**
   * Return the String.
   * 
   * @return the id the String.
   */
  public String getId() {
    return id;
  }

  /**
   * Set the String to id.
   * 
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Return the boolean[].
   * 
   * @return the restr the boolean[].
   */
  public boolean[] getRestr() {
    return restr;
  }

  /**
   * Set the boolean[] to restr.
   * 
   * @param restr the restr to set
   */
  public void setRestr(boolean[] restr) {
    this.restr = restr;
  }

  /**
   * Return the boolean[].
   * 
   * @return the restrGL the boolean[].
   */
  public boolean[] getRestrGL() {
    return restrGL;
  }

  /**
   * Set the boolean[] to restrGL.
   * 
   * @param restrGL the restrGL to set
   */
  public void setRestrGL(boolean[] restrGL) {
    this.restrGL = restrGL;
  }

  /**
   * Return the EnrichedTranscription.
   * 
   * @return the enr the EnrichedTranscription.
   */
  public EnrichedTranscription getEnr() {
    return enr;
  }

  /**
   * Set the EnrichedTranscription to enr.
   * 
   * @param enr the enr to set
   */
  public void setEnr(EnrichedTranscription enr) {
    this.enr = enr;
  }

  /**
   * Return the ElementTranscription[].
   * 
   * @return the elem the ElementTranscription[].
   */
  public ElementTranscription[] getElem() {
    return elem;
  }

  /**
   * Set the ElementTranscription[] to elem.
   * 
   * @param elem the elem to set
   */
  public void setElem(ElementTranscription[] elem) {
    this.elem = elem;
  }

  /**
   * Return the double.
   * 
   * @return the fEscalar the double.
   */
  public double getfEscalar() {
    return fEscalar;
  }

  /**
   * Set the double to fEscalar.
   * 
   * @param fEscalar the fEscalar to set
   */
  public void setfEscalar(double fEscalar) {
    this.fEscalar = fEscalar;
  }

  /**
   * Return the int.
   * 
   * @return the gL the int.
   */
  public int getgL() {
    return gL;
  }

  /**
   * Set the int to gL.
   * 
   * @param gL the gL to set
   */
  public void setgL(int gL) {
    this.gL = gL;
  }

  /**
   * Return the double.
   * 
   * @return the cargaX the double.
   */
  public double getCargaX() {
    return cargaX;
  }

  /**
   * Set the double to cargaX.
   * 
   * @param cargaX the cargaX to set
   */
  public void setCargaX(double cargaX) {
    this.cargaX = cargaX;
  }

  /**
   * Return the double.
   * 
   * @return the cargaY the double.
   */
  public double getCargaY() {
    return cargaY;
  }

  /**
   * Set the double to cargaY.
   * 
   * @param cargaY the cargaY to set
   */
  public void setCargaY(double cargaY) {
    this.cargaY = cargaY;
  }

  /**
   * Return the double.
   * 
   * @return the cargaZ the double.
   */
  public double getCargaZ() {
    return cargaZ;
  }

  /**
   * Set the double to cargaZ.
   * 
   * @param cargaZ the cargaZ to set
   */
  public void setCargaZ(double cargaZ) {
    this.cargaZ = cargaZ;
  }

}
