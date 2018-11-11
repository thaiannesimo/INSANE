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
 * A class to automatic polar regular nodal distribution.
 * @author Breno Faria & Pitangueira, Roque
 * @since 06/2014
 */
public class RegularPolarNodalDistribution extends AutomaticNodalDistribution {

  @Override
  public void computeDomainLimits() {
    if (this.isDomainLimitsEmpty()) {
      List<IPoint3d> domainVertices = this.getDomainVertices();
      List<Double> domainLimits = new ArrayList<Double>();
      IPoint3d v0 = domainVertices.get(0);
      double r0 = Math.sqrt(v0.getX() * v0.getX() + v0.getY() * v0.getY());
      double teta0 = Math.acos(v0.getX() / r0);
      if (v0.getY() < 0) {
        teta0 = 2 * Math.PI - teta0;
      }

      double rMin = 0.0;
      double rMax = r0;
      double tetaMin = teta0;
      double tetaMax = teta0;

      for (int i = 1; i < domainVertices.size(); ++i) {
        IPoint3d v = domainVertices.get(i);
        double r = Math.sqrt(v.getX() * v.getX() + v.getY() * v.getY());
        double teta = Math.acos(v.getX() / r);
        if (v.getY() < 0) {
          teta = 2 * Math.PI - teta;
        }

        if (r > rMax) {
          rMax = r;
        }
        if (teta < tetaMin) {
          tetaMin = teta;
        }
        if (teta > tetaMax) {
          tetaMax = teta;
        }
      }

      domainLimits.add(rMin);
      domainLimits.add(rMax);
      domainLimits.add(tetaMin);
      domainLimits.add(tetaMax);
      this.setDomainLimits(domainLimits);
    }
  }

  @Override
  protected List<Node> computeOuterNodes() {
    IPoint3d point1 = new IPoint3d();
    IPoint3d point2 = new IPoint3d();
    List<Node> nodes = new ArrayList<Node>();

    for (int i = 0; i < this.getDomainVertices().size(); ++i) {
      point1 = this.getDomainVertices().get(i);
      if (i == this.getDomainVertices().size() - 1) {
        point2 = this.getDomainVertices().get(0);
      } else {
        point2 = this.getDomainVertices().get(i + 1);
      }

      Node node = new Node(point1);
      nodes.add(node);
      int nPoints = this.getBorderNodesNumber().get(i);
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
    double rMin = this.getDomainLimits().get(0);
    double rMax = this.getDomainLimits().get(1);
    double tetaMin = this.getDomainLimits().get(2);
    double tetaMax = this.getDomainLimits().get(3);
    double dR = getR();
    double dTeta = getTeta();
    double radius = rMin + dR;
    double teta = tetaMin + dTeta;
    boolean stop = false;

    while (radius < rMax) {
      while (teta < tetaMax) {
        List<IPoint3d> domainVertices = this.getDomainVertices();
        IPoint3d point = new IPoint3d(radius * Math.cos(teta), radius * Math.sin(teta));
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
        teta += dTeta;
      }
      teta = tetaMin + dTeta;
      radius += dR;
    }

    return nodes;
  }

  /**
   * Returns the radius constant increment, calculated with dx and dy.
   * @return the radius constant increment, calculated with dx and dy
   */
  public double getR() {
    // return Math.sqrt(getDx() * getDx() + getDy() * getDy());
    return getDx();
  }

  /**
   * Returns the angle constant increment, calculated with dx and dy.
   * @return the angle constant increment, calculated with dx and dy
   */
  public double getTeta() {
    // double teta = Math.acos(getDx() / getR());
    // if (getDy() < 0) {
    // teta = 2 * Math.PI - teta;
    // }
    // return teta;
    return getDy() * Math.PI / 180;
  }

}