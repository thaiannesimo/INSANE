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

package br.ufmg.dees.insane.predefinedmodels.geometry;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;

/**  */
public class GeometryLine extends GeometryEdge {

    /**@param label A String.
     * @param pi A IPoint3d.
     * @param pf A IPoint3d. */
    public GeometryLine(String label, IPoint3d pi, IPoint3d pf) {
        setPi(new GeometryCorner(pi));
        setPf(new GeometryCorner(pf));
        setLabel(label);
        setNodesList(new ArrayList<Node>());
    }

    /**@param label A String.
     * @param pi A IPoint3d.
     * @param pf A IPoint3d. */
    public GeometryLine(String label, GeometryCorner pi, GeometryCorner pf) {
        setPi(pi);
        setPf(pf);
        setLabel(label);
        setNodesList(new ArrayList<Node>());
    }

    /**@param label A String.
     * @param bpv A BooleanPointValues.
     * @param pi A IPoint3d.
     * @param pf A IPoint3d.
     * @param nunFactorlessElements A int.
     * @param elemType A String. */
    public GeometryLine(String label, BooleanPointValues bpv, GeometryCorner pi, GeometryCorner pf, int nunFactorlessElements, String elemType) {
        setElementType(elemType);
        setNunOfFactorlessElements(nunFactorlessElements);
        setPi(pi);
        setPf(pf);
        setPrescribedDisplacement(bpv);
        setLabel(label);
        setNodesList(new ArrayList<Node>());
        setElementsList(new ArrayList<Element>());
    }

    /**@param label A String.
     * @param pi A IPoint3d.
     * @param pf A IPoint3d.
     * @param nunFactorlessElements A int.
     * @param elemType A String. */
    public GeometryLine(String label, GeometryCorner pi, GeometryCorner pf, int nunFactorlessElements, String elemType) {
        setElementType(elemType);
        setNunOfFactorlessElements(nunFactorlessElements);
        setPi(pi);
        setPf(pf);
        setLabel(label);
        setNodesList(new ArrayList<Node>());
        setElementsList(new ArrayList<Element>());

        setInternal(true);

    }

    @Override
    public double getXCoordAt(double eta) {
        return getPi().getPoint().getX() + eta * (getPf().getPoint().getX() - getPi().getPoint().getX());
    }

    @Override
    public double getYCoordAt(double eta) {
        return getPi().getPoint().getY() + eta * (getPf().getPoint().getY() - getPi().getPoint().getY());
    }

    @Override
    public double getZCoordAt(double eta) {
        return getPi().getPoint().getZ() + eta * (getPf().getPoint().getZ() - getPi().getPoint().getZ());
    }

    @Override
    public double getPointLocation(IPoint3d p) {
        double dx = p.getX() - getPi().getPoint().getX();
        double dy = p.getY() - getPi().getPoint().getY();
        double l = Math.pow(dx * dx + dy * dy, 0.5);
        return l;
    }

    @Override
    public double getPerimeterPart() {
        double dx = getPf().getPoint().getX() - getPi().getPoint().getX();
        double dy = getPf().getPoint().getY() - getPi().getPoint().getY();
        double l = Math.pow(dx * dx + dy * dy, 0.5);
        return l;
    }

}

