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
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011, modified October 2017
 */

public class NodeTranscription {

  private double x;
  private double y;
  private double z;
  private String id;
  private boolean[] restraint;
  private boolean[] restraintDof;
  private double[] preDisplacements;
  private EnrichedTranscription enr;
  private ElementTranscription[] elem;
  private double scalarFactor;
  private int dof;
  private double loadX;
  private double loadY;
  private double loadZ;
  private boolean hasPointLoad;
  private String pointLoadElementId;

  /**
   * The constructor of this class.
   * @param x coord x
   * @param y coord y
   * @param z coord z
   * @param id id
   * @param rest rest
   * @param enr enr
   * @param scalarFactor scalarFactor
   * @param gL gl
   * @param loadX load x
   * @param loadY load y
   * @param laodZ load z
   */
  public NodeTranscription(double x, double y, double z, String id, boolean[] rest, EnrichedTranscription enr, double scalarFactor, int gL, double loadX, double loadY, double laodZ) {
    super();
    this.x = x;
    this.y = y;
    this.z = z;
    this.id = id;
    this.restraint = rest;
    this.enr = enr;
    this.scalarFactor = scalarFactor;
    this.dof = gL;
    this.loadX = loadX;
    this.loadY = loadY;
    this.loadZ = laodZ;
    this.hasPointLoad = false;
    this.pointLoadElementId = "";
  }

  /**
   * The constructor of this class.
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
    this.restraint = new boolean[gL + enr.getnG() * gL];
    for (int i = 0; i < restraint.length; i++) {
      restraint[i] = false;
    }
    this.enr = enr;
    this.dof = gL;
    this.restraintDof = new boolean[gL];
    this.loadX = 0.0;
    this.loadY = 0.0;
    this.loadZ = 0.0;
    this.hasPointLoad = false;
    this.pointLoadElementId = "";
  }

  /**
   * The constructor of this class.
   * @param x coord x
   * @param y coord y
   * @param z coord z
   * @param id id
   * @param dof dof
   */
  public NodeTranscription(double x, double y, double z, String id, int dof) {
    super();
    this.x = x;
    this.y = y;
    this.z = z;
    this.id = id;
    this.restraint = new boolean[dof];
    for (int i = 0; i < restraint.length; i++) {
      restraint[i] = false;
    }
    this.dof = dof;
    this.restraintDof = new boolean[dof];
    this.loadX = 0.0;
    this.loadY = 0.0;
    this.loadZ = 0.0;
    this.hasPointLoad = false;
    this.pointLoadElementId = "";
  }

  /**
   * dofGfem method.
   * @return string
   */
  public String dofGfem() {
    String s = "";

    int gL = this.getDof();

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
   * dofFem method.
   * @return string
   */
  public String dofFem() {
    String s = "";

    int gL = this.getDof();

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
   * printRestraint method.
   * @return string
   */
  public String printRestraint() {
    String s = "";

    for (int i = 0; i < this.getRestraint().length - 1; i++) {
      s += this.getRestraint()[i] + " ";
    }
    for (int i = this.getRestraint().length - 1; i < this.getRestraint().length; i++) {
      s += this.getRestraint()[i] + "";
    }

    return s;
  }

  /**
   * printCoord method.
   * @return string
   */
  public String printCoord() {
    String s = "";

    s += "" + this.getX() + " " + this.getY() + " " + this.getZ() + "";

    return s;
  }
  
  /**
   * printPreDisplacements method.
   * @return string
   */
  public String printPreDisplacements() {
    StringBuffer s = new StringBuffer();
    
    for (int i = 0; i < this.getPreDisplacements().length; i++) {
      double preDisp = this.getPreDisplacements()[i];
      s.append(preDisp).append(" ");
    }
    
    s.setLength(s.length() - 1);

    return s.toString();
  }

  /**
   * printElmLoad method.
   * @return string
   */
  public String printElmLoad() {
    String s = "";

    if (this.getDof() == 1) {
      s += "" + this.getLoadX() + "";
    } else if (this.getDof() == 2) {
      s += "" + this.getLoadX() + " " + this.getLoadY() + "";
    } else if (this.getDof() == 3) {
      s += "" + this.getLoadX() + " " + this.getLoadY() + " " + this.getLoadZ() + "";
    }

    return s;
  }

  /**
   * printNodalLoad method.
   * @return string
   */
  public String printNodalLoad() {
    String s = "";

    if (this.getEnr() == null || this.getEnr().getId().equalsIgnoreCase("Tipo 0")) {
      if (this.getDof() == 1) {
        s += "" + this.getLoadX() + "";
      } else if (this.getDof() == 2) {
        s += "" + this.getLoadX() + " " + this.getLoadY() + "";
      } else if (this.getDof() == 3) {
        s += "" + this.getLoadX() + " " + this.getLoadY() + " " + this.getLoadZ() + "";
      }
    } else {
      double[] zero = new double[this.getDof() * this.getEnr().getnG()];
      for (int i = 0; i < zero.length; i++) {
        zero[i] = 0.0;
      }

      if (this.getDof() == 1) {
        s += "" + this.getLoadX() + " ";
        for (int i = 0; i < zero.length - 1; i++) {
          s += zero[i] + " ";
        }
        for (int i = zero.length - 1; i < zero.length; i++) {
          s += zero[i] + "";
        }

      } else if (this.getDof() == 2) {
        s += "" + this.getLoadX() + " " + this.getLoadY() + " ";
        for (int i = 0; i < zero.length - 1; i++) {
          s += zero[i] + " ";
        }
        for (int i = zero.length - 1; i < zero.length; i++) {
          s += zero[i] + "";
        }

      } else if (this.getDof() == 3) {
        s += "" + this.getLoadX() + " " + this.getLoadY() + " " + this.getLoadZ() + " ";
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
   * Scalar Factor.
   */
  public void scalarFactor() {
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
    this.setScalarFactor(dist);
  }

  /**
   * Return the double.
   * @return the x the double.
   */
  public double getX() {
    return x;
  }

  /**
   * Set the double to x.
   * @param x the x to set
   */
  public void setX(double x) {
    this.x = x;
  }

  /**
   * Return the double.
   * @return the y the double.
   */
  public double getY() {
    return y;
  }

  /**
   * Set the double to y.
   * @param y the y to set
   */
  public void setY(double y) {
    this.y = y;
  }

  /**
   * Return the double.
   * @return the z the double.
   */
  public double getZ() {
    return z;
  }

  /**
   * Set the double to z.
   * @param z the z to set
   */
  public void setZ(double z) {
    this.z = z;
  }

  /**
   * Return the String.
   * @return the id the String.
   */
  public String getId() {
    return id;
  }

  /**
   * Set the String to id.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Return the boolean[].
   * @return the restr the boolean[].
   */
  public boolean[] getRestraint() {
    return restraint;
  }

  /**
   * Set the boolean[] to restr.
   * @param restr the restr to set
   */
  public void setRestraint(boolean[] restr) {
    this.restraint = restr;
  }

  /**
   * Return the boolean[].
   * @return the restrGL the boolean[].
   */
  public boolean[] getRestraintDof() {
    return restraintDof;
  }

  /**
   * Set the boolean[] to restrGL.
   * @param restrDof the restrGL to set
   */
  public void setRestraintDof(boolean[] restrDof) {
    this.restraintDof = restrDof;
  }

  /**
   * Return the EnrichedTranscription.
   * @return the enr the EnrichedTranscription.
   */
  public EnrichedTranscription getEnr() {
    return enr;
  }

  /**
   * Set the EnrichedTranscription to enr.
   * @param enr the enr to set
   */
  public void setEnr(EnrichedTranscription enr) {
    this.enr = enr;
  }

  /**
   * Return the ElementTranscription[].
   * @return the elem the ElementTranscription[].
   */
  public ElementTranscription[] getElem() {
    return elem;
  }

  /**
   * Set the ElementTranscription[] to elem.
   * @param elem the elem to set
   */
  public void setElem(ElementTranscription[] elem) {
    this.elem = elem;
  }

  /**
   * Return the double.
   * @return the fEscalar the double.
   */
  public double getScalarFactor() {
    return scalarFactor;
  }

  /**
   * Set the double to fEscalar.
   * @param scalarFactor the fEscalar to set
   */
  public void setScalarFactor(double scalarFactor) {
    this.scalarFactor = scalarFactor;
  }

  /**
   * Return the int.
   * @return the dof the int.
   */
  public int getDof() {
    return dof;
  }

  /**
   * Set the int to gL.
   * @param dof the gL to set
   */
  public void setDof(int dof) {
    this.dof = dof;
  }

  /**
   * Return the double.
   * @return the loadX the double.
   */
  public double getLoadX() {
    return loadX;
  }

  /**
   * Set the double to loadX.
   * @param loadX the loadX to set
   */
  public void setLoadX(double loadX) {
    this.loadX = loadX;
  }

  /**
   * Return the double.
   * @return the loadY the double.
   */
  public double getLoadY() {
    return loadY;
  }

  /**
   * Set the double to loadY.
   * @param loadY the loadY to set
   */
  public void setLoadY(double loadY) {
    this.loadY = loadY;
  }

  /**
   * Return the double.
   * @return the loadZ the double.
   */
  public double getLoadZ() {
    return loadZ;
  }

  /**
   * Set the double to loadZ.
   * @param loadZ the loadZ to set
   */
  public void setLoadZ(double loadZ) {
    this.loadZ = loadZ;
  }

  /**
   * Returns the preDisplacements.
   * @return the preDisplacements
   */
  public double[] getPreDisplacements() {
    return preDisplacements;
  }

  /**
   * Sets the preDisplacements.
   * @param preDisplacements the preDisplacements to set
   */
  public void setPredisplacements(double[] preDisplacements) {
    this.preDisplacements = preDisplacements;
  }

  /**
   * Returns the hasPointLoad boolean value.
   * @return the hasPointLoad
   */
  public boolean hasPointLoad() {
    return hasPointLoad;
  }

  /**
   * Sets the hasPointLoad boolean value.
   * @param hasPointLoad the hasPointLoad to set
   */
  public void setHasPointLoad(boolean hasPointLoad) {
    this.hasPointLoad = hasPointLoad;
  }

  /**
   * Returns the pointLoadElementId.
   * @return the pointLoadElementId
   */
  public String getPointLoadElementId() {
    return pointLoadElementId;
  }

  /**
   * Sets the pointLoadElementId.
   * @param pointLoadElementId the pointLoadElementId to set
   */
  public void setPointLoadElementId(String pointLoadElementId) {
    this.pointLoadElementId = pointLoadElementId;
  }

}