/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class represents a vertex of a half-edge data structure.
 * 
 * @author Penna, Samuel & Pitangueira, Roque.
 * @since august 2005
 */
public class Vertex implements Serializable, Cloneable{

    /**   */
    private static final long serialVersionUID = 1L;

    private String id;
    private IPoint3d coords;
    private HashMap<String,Object> values;

    /**
     * Default Constructor
     */
    public Vertex(){
        this.values = new HashMap<String,Object>();
    }

    /**
     * 
     */
    public Vertex(String index, Object coords){
        this.id = index;
        this.values = new HashMap<String,Object>();
        this.coords = (IPoint3d)coords;
    }

    /**
     * @return Returns the coords.
     */
    public Object getValue(String key){
        return this.values.get(key);
    }

    /**
     * @param coords The coords to set.
     */
    public void setValue(String key, Object value){

        this.values.put(key, value);
    }

    /**
     * @return Returns the id.
     */
    public String getId(){
        return id;
    }

    /**
     * @param id The id to set.
     */
    public void setId(String id){
        this.id = id;
    }

    /**
     * Returns true if the node has the point values for the key.
     * 
     * @param key The key of the point values.
     * @return True if the node has the point values for the key.
     */
    public boolean valuesContainsKey(String key){
        return this.values.containsKey(key);
    }

    /**
     * The method return the values.
     * 
     * @return Returns The values.
     */
    public HashMap<String,Object> getValues(){
        return this.values;
    }

    /**
     * The method set the field values from the parameter values.
     * 
     * @param values The values to set.
     */
    public void setValues(HashMap<String,Object> values){
        this.values = values;
    }

    /**
     * The method return the coords.
     * 
     * @return Returns The coords.
     */
    public IPoint3d getCoords(){
        return coords;
    }

    /**
     * The method set the field coords from the parameter coords.
     * 
     * @param coords The coords to set.
     */
    public void setCoords(IPoint3d coords){
        this.coords = coords;
    }

    public ArrayList<String> getKeys(){
        ArrayList<String> keys = new ArrayList<String>();
        Iterator<String> itr = this.values.keySet().iterator();
        while(itr.hasNext()){
            keys.add(itr.next());
        }
        return keys;
    }

    /** Clone method. */
    @Override
    public Object clone(){
        try{
            Vertex newVertex = (Vertex)super.clone();
            newVertex.setId(this.getId());
            newVertex.setCoords((IPoint3d)this.getCoords().clone());

            Iterator<String> itr = this.values.keySet().iterator();
            while(itr.hasNext()){
                String key = itr.next();
                newVertex.values.put(key, this.values.get(key));
            }

            return newVertex;
        }catch(CloneNotSupportedException e){
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }

// ****************************************************************************
}// end of this class
