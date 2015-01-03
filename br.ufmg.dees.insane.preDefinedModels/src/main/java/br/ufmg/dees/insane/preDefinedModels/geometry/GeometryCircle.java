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

package br.ufmg.dees.insane.preDefinedModels.geometry;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;

/**  */
public class GeometryCircle extends GeometryEdge {

    private double radius = 0.0;
    private IPoint3d center = new IPoint3d();
    private double thetai = 0.0;
    private double thetaf = 0.0;

    /**@param label A String.
     * @param pi A IPoint3d.
     * @param pf A IPoint3d.
     * @param radius A double.
     * @param center A IPoint3d.
     * @param thetai A double.
     * @param thetaf A double. */
    public GeometryCircle(String label, GeometryCorner pi, GeometryCorner pf, double radius, IPoint3d center, double thetai, double thetaf) {
        checkAngles(thetai, thetaf);
        setPi(pi);
        setPf(pf);
        this.radius = radius;
        this.center = center;
        this.thetai = thetai;
        this.thetaf = thetaf;
        setLabel(label);
        setNodesList(new ArrayList<Node>());
    }

    /**@param label A String.
     * @param bpv A BooleanPointValues.
     * @param pi A IPoint3d.
     * @param pf A IPoint3d.
     * @param radius A double.
     * @param center A IPoint3d.
     * @param thetai A double.
     * @param thetaf A double.
     * @param nunFactorlessElements A int.
     * @param elemType A String. */
    public GeometryCircle(String label, BooleanPointValues bpv, GeometryCorner pi, GeometryCorner pf, double radius, IPoint3d center, double thetai, double thetaf, int nunFactorlessElements, String elemType) {
        checkAngles(thetai, thetaf);
        setElementType(elemType);
        setNunOfFactorlessElements(nunFactorlessElements);
        setPi(pi);
        setPf(pf);
        this.radius = radius;
        this.center = center;
        this.thetai = thetai;
        this.thetaf = thetaf;
        setPrescribedDisplacement(bpv);
        setLabel(label);
        setNodesList(new ArrayList<Node>());
        setElementsList(new ArrayList<Element>());
    }
    
    /**@param label A String.
     * @param pi A IPoint3d.
     * @param pf A IPoint3d.
     * @param radius A double.
     * @param center A IPoint3d.
     * @param thetai A double.
     * @param thetaf A double.
     * @param nunFactorlessElements A int.
     * @param elemType A String. */
    public GeometryCircle(String label, GeometryCorner pi, GeometryCorner pf, double radius, IPoint3d center, double thetai, double thetaf, int nunFactorlessElements, String elemType) {
        checkAngles(thetai, thetaf);
        setElementType(elemType);
        setNunOfFactorlessElements(nunFactorlessElements);
        setPi(pi);
        setPf(pf);
        this.radius = radius;
        this.center = center;
        this.thetai = thetai;
        this.thetaf = thetaf;
        setLabel(label);
        setNodesList(new ArrayList<Node>());
        setElementsList(new ArrayList<Element>());
        
        setInternal(true);
        
    }

    @Override
    public double getXCoordAt(double xi) {
        double theta = thetai + xi * (thetaf - thetai);
        return center.getX() + radius * Math.cos(theta);
    }

    @Override
    public double getYCoordAt(double xi) {
        double theta = thetai + xi * (thetaf - thetai);
        return center.getY() + radius * Math.sin(theta);
    }

    @Override
    public double getZCoordAt(double xi) {
        return center.getZ();
    }

    @Override
    public double getPointLocation(IPoint3d p) {
        double xi = p.getX() - center.getX();
        double yi = p.getY() - center.getY();
        double ctheta = Math.acos(xi / radius);

        if (thetai > thetaf) { // clockwise direction

            if (yi > 0) { return Math.abs(thetai - ctheta) * radius; }
            if (yi <= 0) { return Math.abs(thetai + ctheta) * radius; }

        }

        if (thetai < thetaf) { // counterclockwise direction

            if (yi >= 0) { return Math.abs(ctheta - thetai) * radius; }
            if (yi < 0) { return Math.abs(ctheta + thetai) * radius; }

        }

        System.out.print("\nError while locating created nodes. \n\n");
        throw new UnsupportedOperationException();

    }

    @Override
    public double getPerimeterPart() {
        double l = Math.abs(thetaf - thetai) * radius;
        return l;
    }

    /**@param thetai A double.
     * @param thetaf A double. */
    private void checkAngles(double thetai, double thetaf) {

        if (thetai > Math.PI) {
            System.out.print("\nInitial angle > Pi. Use two semicircles if needed. \n\n");
            throw new UnsupportedOperationException();
        }
        if (thetai < -Math.PI) {
            System.out.print("\nInitial angle < -Pi. Use two semicircles if needed. \n\n");
            throw new UnsupportedOperationException();
        }
        if (thetaf > Math.PI) {
            System.out.print("\nFinal angle > Pi. Use two semicircles if needed. \n\n");
            throw new UnsupportedOperationException();
        }
        if (thetaf < -Math.PI) {
            System.out.print("\nFinal angle < -Pi. Use two semicircles if needed. \n\n");
            throw new UnsupportedOperationException();
        }

    }

}
