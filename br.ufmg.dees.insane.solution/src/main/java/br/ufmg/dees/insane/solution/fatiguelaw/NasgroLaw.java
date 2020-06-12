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
package br.ufmg.dees.insane.solution.fatiguelaw;

/**
 * A class representing the NASGRO Law for fatigue crack growth life cycle estimation.
 * @author Mohammad Malekan
 * @since June 2020
 */
public class NasgroLaw implements FatigueLaw {
  
  private String fatigueLaw; //fatigue life estimation law type
  private double paramC;
  private double paramM;
  private double deltaKthreshold;
  private double loadRatio;
  private double paramF;
  private double paramPn;
  private double paramQn;
  private double paramAk;
  private double paramBk;
  private double paramSigmaY;
  private double paramAlpha;
  private double paramSmaxSigmaZero;

  @Override
  public String getFatigueLawType() {
    return this.fatigueLaw;
  }

  @Override
  public void setFatigueLawType(String lawType) {
    this.fatigueLaw = lawType;
  }

  @Override
  public double getParameterC() {
    return this.paramC;
  }

  @Override
  public void setParameterC(double paramC) {
    this.paramC = paramC;
  }

  @Override
  public double getParameterM() {
    return this.paramM;
  }

  @Override
  public void setParameterM(double paramM) {
    this.paramM = paramM;
  }
  
  @Override
  public double getDeltaKthreshold() {
    return deltaKthreshold;
  }

  @Override
  public void setDeltaKthreshold(double deltaKthreshold) {
    this.deltaKthreshold = deltaKthreshold;
  }

  @Override
  public double getLoadRatio() {
    return loadRatio;
  }

  @Override
  public void setLoadRatio(double loadRatio) {
    this.loadRatio = loadRatio;
  }

  public double getParameterF() {
    return paramF;
  }

  public void setParameterF(double paramF) {
    this.paramF = paramF;
  }

  public double getParameterPn() {
    return paramPn;
  }

  public void setParameterPn(double paramPn) {
    this.paramPn = paramPn;
  }

  public double getParameterQn() {
    return paramQn;
  }

  public void setParameterQn(double paramQn) {
    this.paramQn = paramQn;
  }

  public double getParameterSigmaY() {
    return paramSigmaY;
  }

  public void setParameterSigmaY(double paramSigmaY) {
    this.paramSigmaY = paramSigmaY;
  }

  public double getParameterSmaxSigmaZero() {
    return paramSmaxSigmaZero;
  }

  public void setParameterSmaxSigmaZero(double paramSmaxSigmaZero) {
    this.paramSmaxSigmaZero = paramSmaxSigmaZero;
  }

  public double getParameterAk() {
    return paramAk;
  }

  public void setParameterAk(double paramAk) {
    this.paramAk = paramAk;
  }

  public double getParameterBk() {
    return paramBk;
  }

  public void setParameterBk(double paramBk) {
    this.paramBk = paramBk;
  }

  public double getParameterAlpha() {
    return paramAlpha;
  }

  public void setParameterAlpha(double paramAlpha) {
    this.paramAlpha = paramAlpha;
  }

}
