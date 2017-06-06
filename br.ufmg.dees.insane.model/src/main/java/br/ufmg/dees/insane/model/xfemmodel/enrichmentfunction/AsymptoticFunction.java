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

package br.ufmg.dees.insane.model.xfemmodel.enrichmentfunction;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XfemElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * AsymptoticFunction.
 * @author Kelson Wolff
 */
public class AsymptoticFunction extends EnrichmentFunction {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * Constructor.
   */
  public AsymptoticFunction() {
    super();
    // TODO Auto-generated constructor stub
  }

  @Override
  public double evaluateYourSelfAt(XfemElement e, IPoint3d p) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public double evaluateYourSelfAt(XfemElement e, Degeneration gp) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public double evaluateYourSelfAt(XfemElementNode n) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public double evaluateYourSelfAt(XfemElement e, XfemElementNode n, Degeneration gp) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public IMatrix evaluateYourGradAt(Degeneration gp) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix evaluateYourGradAt(IPoint3d p) {
    // TODO Auto-generated method stub
    return null;
  }

}