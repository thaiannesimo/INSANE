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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class defining a non-linear heat transfer problem driver.
 *
 * @author Luciana Camara, Roque Pitangueira
 * @since May 2005
 */
public class NonLinearHeatTransfer extends ProblemDriver {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "NonLinearHeatTransfer";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getDerivedStateVariableLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getDualVariableLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getE(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getF(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpmCauchy(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpmCauchy(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getInternalDualVariableLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getInternalVariableLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getMPInternalDualVariableLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getMPInternalVariableLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getSecondDerivedStateVariableLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getStateVariableLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getUnknownDualVariableLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getCoefficientALabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getCoefficientBLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public String getCoefficientCLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public IMatrix getGlm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getQlm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpn(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNmComplementary(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getIncrementalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getTotalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

}
