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

package br.ufmg.dees.insane.model.automaticnodaldistribution;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.List;

/**
 * A class to automatic cartesian (rectangular) regular nodal distribution.
 * 
 * @author Breno Faria & Pitangueira, Roque
 * @since 04/2014
 */
public class RegularCartesianNodalDistribution extends AutomaticNodalDistribution {

  @Override
  public void computeDomainLimits() {
    List<Double> domainLimits = this.getDomainLimits();
    List<IPoint3d> domainVertices = this.getDomainVertices();

    if (domainLimits.isEmpty()) {
      double xMin = domainVertices.get(0).getX();
      double xMax = domainVertices.get(0).getX();
      double yMin = domainVertices.get(0).getY();
      double yMax = domainVertices.get(0).getY();

      for (int i = 1; i < domainVertices.size(); ++i) {
        IPoint3d v = domainVertices.get(i);
        if (v.getX() < xMin) {
          xMin = v.getX();
        }
        if (v.getX() > xMax) {
          xMax = v.getX();
        }
        if (v.getY() < yMin) {
          yMin = v.getY();
        }
        if (v.getY() > yMax) {
          yMax = v.getY();
        }
      }

      domainLimits.add(xMin);
      domainLimits.add(xMax);
      domainLimits.add(yMin);
      domainLimits.add(yMax);
    }
  }

  @Override
  protected List<Node> computeOuterNodes() {
    IPoint3d point1 = new IPoint3d();
    IPoint3d point2 = new IPoint3d();
    List<Node> nodes = new ArrayList<Node>();

    for (int i = 0; i < this.getDomainVertices().size(); ++i) {
      int nPoints = this.getBorderNodesNumber().get(i);
      point1 = this.getDomainVertices().get(i);
      if (i == this.getDomainVertices().size() - 1) {
        point2 = this.getDomainVertices().get(0);
      } else {
        point2 = this.getDomainVertices().get(i + 1);
      }

      Node node = new Node(point1);
      nodes.add(node);
      for (int j = 1; j < nPoints + 1; ++j) {
        double dx = point1.getX() + (point2.getX() - point1.getX()) / (nPoints + 1.0) * j;
        double dy = point1.getY() + (point2.getY() - point1.getY()) / (nPoints + 1.0) * j;
        node = new Node(new IPoint3d(dx, dy));
        nodes.add(node);
      }
    }
    return nodes;
  }

  @Override
  protected List<Node> computeInnerNodes() {
    List<Node> nodes = new ArrayList<Node>();
    double xMin = this.getDomainLimits().get(0);
    double xMax = this.getDomainLimits().get(1);
    double yMin = this.getDomainLimits().get(2);
    double yMax = this.getDomainLimits().get(3);
    double dx = getDx();
    double dy = getDy();
    double coordX = xMin + dx;
    double coordY = yMin + dy;
    boolean stop = false;

    while (coordX < xMax) {
      while (coordY < yMax) {
        List<IPoint3d> domainVertices = this.getDomainVertices();
        IPoint3d point = new IPoint3d(coordX, coordY);
        for (int j = 0; j < domainVertices.size(); ++j) {
          IPoint3d p1 = domainVertices.get(j);
          IPoint3d p2 = new IPoint3d();
          if (j == domainVertices.size() - 1) {
            p2 = domainVertices.get(0);
          } else {
            p2 = domainVertices.get(j + 1);
          }
          Segment s = new Segment(p1, p2);
          if (s.between(point)) {
            stop = true;
            break;
          }
        }
        if (!stop && point.isInside(domainVertices)) {
          Node node = new Node(point);
          nodes.add(node);
        }
        stop = false;
        coordY += dy;
      }
      coordY = yMin + dy;
      coordX += dx;
    }

    return nodes;
  }

}
