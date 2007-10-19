/*
 *  INSANE - Interactive Structural Analysis Environment
 *
 *  Copyright (C) 2003-2007
 *  Universidade Federal de Minas Gerais
 *  Escola de Engenharia
 *  Departamento de Engenharia de Estruturas
 *
 *  Author's email :    insane@dees.ufmg.br
 *  Author's website :  http://www.dees.ufmg.br/insane
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.parser.parserValues;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

public class ParserValue{

    private ArrayList<Value> valuesList = new ArrayList<Value>();

    public ParserValue(){

    }

    @SuppressWarnings("unchecked")
    public void computeValues(Element element){
//        Shape shape = element.getShape();
//        ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>)element.getElementValues().get(Element.LINE_DUAL_VARIABLE);
//
//        IVector gs;
//
//        int cont = 0;
//        Iterator<ElementLoad> it = dualVariables.iterator();
//        while (it.hasNext()){
//            ArrayList<PointLoad> pointLoads = (dualVariables.get(cont)).getPointLoadsList();
//            
//            for(int i = 0; i<pointLoads.size();i++){
//                PointLoad aux = pointLoads.get(i);
//                DoublePointValues pointValues = aux.getLoads();
//                
//                double delta = 0.2;
//                double qsi1 = -1.0;
//                for(int j = 0; j <11;j++){
//                    
//                    
//                    
//                    
//                } 
//
//
//
//            }
//
//
//
//            cont++;
//        }

    }

    public ArrayList<IPoint3d> computeCoords(Shape shape,ArrayList<PointLoad> pointLoads){

        ArrayList<IPoint3d> coords = new ArrayList<IPoint3d>();
        IVector gs;

        double[] coordsX = new double[pointLoads.size()];
        double[] coordsY = new double[pointLoads.size()];
        double[] coordsZ = new double[pointLoads.size()];
        for(int i=0;i<pointLoads.size();i++){
            IPoint3d aux = pointLoads.get(i).getCoord();
            coordsX[i] = aux.x;
            coordsY[i] = aux.y;
            coordsZ[i] = aux.z;
        }

        IVector x = new IVector(coordsX.length);
        x.set(coordsX);
        IVector y = new IVector(coordsY.length);
        y.set(coordsY);
        IVector z = new IVector(coordsZ.length);
        z.set(coordsZ);

        double nXi;
        double nYi;
        double nZi;
        
        double delta = 0.2;
        double qsi1 = -1.0;
        
        for(int i = 0; i <11;i++){
            double[] nC = {qsi1};
            gs = shape.getShapeFunction(nC,null);
            nXi = gs.dot(x);
            nYi = gs.dot(y);
            nZi = gs.dot(z);
            coords.add(new IPoint3d(nXi,nYi,nZi));
            qsi1+=delta;
        } 
        return coords;
    }



    public ArrayList<Value> getValuesList() {
        return valuesList;
    }

    public void setValuesList(ArrayList<Value> valuesList) {
        this.valuesList = valuesList;
    }

}//end of this class
