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
 * A class that represents the incidence of model elements of the ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class ElementTranscription {

  private NodeTranscription[] inc;
  private String id;
  private String classe;
  private String constitutiveModel;
  private SectionTranscription sec;
  private TranscriptionModel md;
  private int[] integrationOrder;

  /**
   * The constructor of this class.
   * @param inc inc
   * @param id id
   * @param classe class
   * @param modConst const model
   * @param sec sections
   * @param md model
   * @param integrationOrder integration order
   */
  public ElementTranscription(NodeTranscription[] inc, String id, String classe, String modConst, SectionTranscription sec, TranscriptionModel md, int[] integrationOrder) {
    super();
    this.inc = inc;
    this.id = id;
    this.classe = classe;
    this.constitutiveModel = modConst;
    this.sec = sec;
    this.md = md;
    this.integrationOrder = integrationOrder;
  }

  /**
   * The constructor of this class.
   * @param inc inc
   * @param id id
   * @param classe class
   * @param sec sections
   * @param md model
   */
  public ElementTranscription(NodeTranscription[] inc, String id, String classe, SectionTranscription sec, TranscriptionModel md) {
    super();
    this.inc = inc;
    this.id = id;
    this.classe = classe;
    this.constitutiveModel = "LinearElasticConstModel";
    this.sec = sec;
    this.md = md;
  }

  /**
   * The constructor of this class.
   */
  public ElementTranscription() {
    super();
  }

  /**
   * printInc method.
   * @return string
   */
  public String printInc() {
    String s = "";

    for (int i = 0; i < this.getInc().length - 1; i++) {
      s += this.getInc()[i].getId() + " ";
    }
    for (int ii = this.getInc().length - 1; ii < this.getInc().length; ii++) {
      s += this.getInc()[ii].getId() + "";
    }

    return s;
  }

  /**
   * printOrdInt method.
   * @return string
   */
  public String printOrdInt() {
    String s = "";

    for (int i = 0; i < this.getIntegrationOrder().length - 1; i++) {
      s += this.getIntegrationOrder()[i] + " ";
    }
    for (int i = this.getIntegrationOrder().length - 1; i < this.getIntegrationOrder().length; i++) {
      s += this.getIntegrationOrder()[i] + "";
    }

    return s;
  }

  /**
   * Return the NodeTranscription[].
   * @return the inc the NodeTranscription[].
   */
  public NodeTranscription[] getInc() {
    return inc;
  }

  /**
   * Set the NodeTranscription[] to inc.
   * @param inc the inc to set
   */
  public void setInc(NodeTranscription[] inc) {
    this.inc = inc;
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
   * Return the String.
   * @return the classe the String.
   */
  public String getClasse() {
    return classe;
  }

  /**
   * Set the String to classe.
   * @param classe the classe to set
   */
  public void setClasse(String classe) {
    this.classe = classe;
  }

  /**
   * Return the String.
   * @return the modConst the String.
   */
  public String getConstitutiveModel() {
    return constitutiveModel;
  }

  /**
   * Set the String to modConst.
   * @param constitutiveModel the modConst to set
   */
  public void setConstitutiveModel(String constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }

  /**
   * Return the SectionTranscription.
   * @return the sec the SectionTranscription.
   */
  public SectionTranscription getSec() {
    return sec;
  }

  /**
   * Set the SectionTranscription to sec.
   * @param sec the sec to set
   */
  public void setSec(SectionTranscription sec) {
    this.sec = sec;
  }

  /**
   * Return the TranscriptionModel.
   * @return the md the TranscriptionModel.
   */
  public TranscriptionModel getMd() {
    return md;
  }

  /**
   * Set the TranscriptionModel to md.
   * @param md the md to set
   */
  public void setMd(TranscriptionModel md) {
    this.md = md;
  }

  /**
   * Return the int[].
   * @return the orderIntegration the int[].
   */
  public int[] getIntegrationOrder() {
    return integrationOrder;
  }

  /**
   * Set the int[] to integrationOrder.
   * @param integrationOrder the integrationOrder to set
   */
  public void setIntegrationOrder(int[] integrationOrder) {
    this.integrationOrder = integrationOrder;
  }

}