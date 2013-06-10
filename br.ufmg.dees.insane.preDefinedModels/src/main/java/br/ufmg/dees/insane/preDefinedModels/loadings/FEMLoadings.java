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

package br.ufmg.dees.insane.preDefinedModels.loadings;


import java.util.HashMap;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.preDefinedModels.geometry.Geometry;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshing.Shapes;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/** */
public class FEMLoadings {

    /**@param dT A double[].
     * @param g A GeometryElement.
     * @param model A BemModel.*/
    public static void dConstantLoad(double[] dT, Geometry g, Model model) {

        double d = ((GeometryEdge) g).getPi().getPoint().distance(((GeometryEdge) g).getPf().getPoint());

        for (int i = 0; i < dT.length; i++) { dT[i] = dT[i] * d; }

        BooleanPointValues bpv = g.displacementPrescribed();

        if (bpv == Mesh.BPV_T | bpv == Mesh.BPV_TT || bpv == Mesh.BPV_TTT) {

            System.out.print("\nCheck model's boundary conditions definitions. \n"
                    + "Currently trying to prescribe displacement values and tractions at the same \n"
                    + "geometric element at the same time. \n\n");

            throw new UnsupportedOperationException();
        }

        // ------------------------------------
        // Extremely particular case. Attention.

        Integer nNodes = g.getNodesList().size() - 1;
        HashMap<Node, PointValues> pointValues = new HashMap<Node, PointValues>();

        for (int i = 0; i < g.getElementsList().size(); i++) {
            for (int k = 0; k < g.getElementsList().get(i).getIncidence().size(); k++) {
                Node n = g.getElementsList().get(i).getIncidence().get(k).getNode();
                if (pointValues.containsKey(n)) {
                    PointValues pv = pointValues.get(n);
                    for (int j = 0; j < pv.getSize(); j++) {
                        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.LINEAR)) { pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + dT[j] * ((1.0 / 2.0) / nNodes.doubleValue())); }
                        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.QUADRATIC)) { pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + dT[j] * 2.0 * ((1.0 / 6.0) / nNodes.doubleValue())); }
                    }
                } else {
                    PointValues pv = new DoublePointValues();
                    for (int j = 0; j < dT.length; j++) {
                        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.LINEAR)) { pv.addPointValue(dT[j] * ((1.0 / 2.0) / nNodes.doubleValue())); }
                        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.QUADRATIC)) {
                            if (k == 0 || k == 1) { pv.addPointValue(dT[j] * 2.0 * ((1.0 / 6.0) / nNodes.doubleValue())); }
                            if (k == 2) { pv.addPointValue(dT[j] * 2.0 * ((2.0 / 3.0) / nNodes.doubleValue())); }
                        }
                    }
                    pointValues.put(n, pv);
                }
            }
        }

        model.getLoadingList().get(0).setNodalValues(pointValues);

        // ------------------------------------

        String s = Thread.currentThread().getStackTrace()[1].getMethodName();
        if (dT.length > 0) { s += "p" + (int) dT[0]; }
        if (dT.length > 1) { s += "p" + (int) dT[1]; }
        if (dT.length > 2) { s += "p" + (int) dT[2]; }
        s += "at" + g.getLabel();
        addToModelLabel(model, s);

    }

    /**@param model A BemModel. */
    public static void setUpLoadingObjects(Model model) {

        ScalarFunction scalarFunction = new ConstantFunction();
        scalarFunction.setLabel("Constant");
        scalarFunction.setAmplitude(1.0);
        model.add(scalarFunction);

        LoadCase loadCase = new LoadCase();
        loadCase.setLabel("L1");
        loadCase.setIsIncremental(true);
        loadCase.setScalarFunction(scalarFunction);

        LoadCombination loadComb = new LoadCombination();
        loadComb.setLabel("LComb1");
        loadComb.add(loadCase);
        model.add(loadComb);

        FEMLoading load = new FEMLoading();
        load.setLabel("L1");
        model.add(load);

    }

    /**@param model A BemModel.
     * @param s A String. */
    private static void addToModelLabel(Model model, String s) {

        if (Solver.FOLDER_WITH_LOAD_PARAMETERS) {
            String l = model.getLabel();
            model.setLabel(l + "_" + s);
        }

    }

}
