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

package br.ufmg.dees.insane.model.xfemmodel.enrichmentdetector;

import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;

import java.util.Iterator;
import java.util.List;

/**
 * @author Kelson Wolff
 *
 */
public class SplitElementDetect extends PolyLineDetector {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public SplitElementDetect() {

  }

  /*
   * (non-Javadoc)
   * 
   * @see
   * br.ufmg.dees.insane.model.xfemmodel.enrichmentdetector.PolyLineDetector#
   * setEnrichedNodes(br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.
   * EnrichmentItem)
   */
  @Override
  public void setEnrichedNodes(EnrichmentItem enrItem, XFemModel model) {
    // TODO Auto-generated method stub
    // enrItem must be CrackInterior!!!
    List<XfemElement> elemList = (List<XfemElement>) enrItem.getInteractedElements();
    Iterator<XfemElement> itElem = elemList.listIterator();
    while (itElem.hasNext()) {
      XfemElement elem = (XfemElement) itElem.next();
      elem.setEnrichmentForMyNodes(enrItem, model);
    }
  }

}
