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
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackInterior;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XFEMElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XFEMElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ListIterator;

/**
 * @author Kelson Wolff
 * 
 */
public class DiscontinuousFunction extends EnrichmentFunction {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public DiscontinuousFunction() {
    super();
    // TODO Auto-generated constructor stub
  }

  @Override
  public double evaluateYourSelfAt(XFEMElement e, IPoint3d p) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public double evaluateYourSelfAt(XFEMElement e, Degeneration gp) {
    // TODO Auto-generated method stub
    // Crack point and cracked surface normal vector
    double[] point = new double[3];
    double[] normal = new double[3];
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    boolean foundNode = false;
    XFEMElementNode node = null;
    while (nodes.hasNext() && !foundNode) {
      node = (XFEMElementNode) nodes.next();
      if (node.getIsEnriched()) {
        foundNode = true;
      }
    }
    ListIterator<EnrichmentItem> enrichItems = node.getEnrichmentItemListOfNode().listIterator();
    while (enrichItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrichItems.next();
      if (enrItem instanceof CrackInterior) {
        IPoint3d oldTip = e.getMyCrackFirstPoint();
        if (oldTip == null) {
          oldTip = ((CrackInterior) enrItem).getMyTips().get(0).getTipSegment().getFirstPoint();
        }
        point[0] = oldTip.getX();
        point[1] = oldTip.getY();
        point[2] = oldTip.getZ();
        IVector cartNormal = e.getMyCrackNormalVector();
        if (cartNormal == null) {
          cartNormal = ((CrackInterior) enrItem).getMyTips().get(0).getNormalCrackVector();
        }
        normal[0] = cartNormal.getElement(0);
        normal[1] = cartNormal.getElement(1);
        normal[2] = 0.0;
      }
    }

    double[] naturalCoords = gp.getRepresentation().getNaturalcoords().toDouble();
    IPoint3d gpPointNatural = new IPoint3d(naturalCoords[0], naturalCoords[1]);
    IPoint3d gpPointCartesian = e.naturalCoordsToCartesianCoords(gpPointNatural);
    int gpPosition = ((PiecewiseLinear) this.getActiveEnrItem().getMyGeometry()).getPositionComparedTo(gpPointCartesian,
        point, normal);
    if (gpPosition == 1) {
      return 1.0;
    } else if (gpPosition == -1) {
      return 0.0;
    } else if (gpPosition == 0) {
      return 1.0;
    } else {
      // System.out.println("GAUSS POINT " + gp.getLabel() +
      // " POSITION = " + gpPosition + " ==> 0.0 WAS USED");
      return 0.0;
    }

  }

  @Override
  public double evaluateYourSelfAt(XFEMElementNode n) {
    // TODO Auto-generated method stub
    double[] point = new double[3];
    double[] normal = new double[3];
    XFEMElementNode node = n;
    ListIterator<EnrichmentItem> enrichItems = node.getEnrichmentItemListOfNode().listIterator();
    while (enrichItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrichItems.next();
      if (enrItem instanceof CrackInterior) {
        IPoint3d oldTip = ((CrackInterior) enrItem).getMyTips().get(0).getTipSegment().getFirstPoint();
        point[0] = oldTip.getX();
        point[1] = oldTip.getY();
        point[2] = oldTip.getZ();
        IVector cartNormal = ((CrackInterior) enrItem).getMyTips().get(0).getNormalCrackVector();
        normal[0] = cartNormal.getElement(0);
        normal[1] = cartNormal.getElement(1);
        normal[2] = 0.0;
      }
    }
    int nodePosition = ((PiecewiseLinear) this.getActiveEnrItem().getMyGeometry())
        .getPositionComparedTo(node.getPoint(), point, normal);
    n.setPosition(nodePosition);
    if (nodePosition == 1) {
      return 1.0;
    } else if (nodePosition == -1) {
      return 0.0;
    } else if (nodePosition == 0) {
      return 1.0;
    } else {
      return 0.0;
    }
  }

  @Override
  public IMatrix evaluateYourGradAt(Degeneration gp) {
    IMatrix answer = new IMatrix(2, 1);
    return answer;
  }

  /** {@inheritDoc} */
  public IMatrix evaluateYourGradAt(IPoint3d p) {
    IMatrix answer = new IMatrix(2, 1);
    return answer;
  }

  @Override
  public double evaluateYourSelfAt(XFEMElement e, XFEMElementNode n, Degeneration gp) {
    // TODO Auto-generated method stub
    int nodePosition = n.getPosition();
    double dgPosition;
    if (nodePosition == -1) {
      dgPosition = 0.0;
    } else if (nodePosition == 1) {
      dgPosition = 1.0;
    } else {
      dgPosition = this.evaluateYourSelfAt(e, gp);
    }
    return dgPosition;
  }

}
