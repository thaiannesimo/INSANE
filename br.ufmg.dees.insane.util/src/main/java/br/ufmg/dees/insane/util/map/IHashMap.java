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

package br.ufmg.dees.insane.util.map;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/**
 * This class is similar the {@link HashMap} class, but use an {@link ArrayList} to store 
 * the objects. This way some issues found when use the HashMap with threads are fixed.
 * @author Samir Silva Saliba
 * @since January 2021
 */

public class IHashMap<K,V> {
  private ArrayList<IObject<K,V>> store;
  
  public IHashMap() {
    this.store = new ArrayList<>();
  }
  
  public IHashMap(IHashMap<K, V> IMap) {
    this.store = new ArrayList<>();
    Set<K> keyList = IMap.keySet();
    if (keyList != null) {
      for (K k : keyList) {
        IObject<K,V> ob = new IObject<>(k, IMap.get(k));
        store.add(ob);
      }
    }
  }

  public void put(K key, V value) {
    if((key != null) && (value != null)) {
      IObject<K,V> ob = new IObject<>(key, value);
      store.add(ob);
    }
    else {
      System.err.println("Error one of the values is null.");
    }
  }
  
  public V get(K key) {
    boolean found = false;
    int i = 0, pos = 0;
    while(!found && i < store.size()) {
      if(store.get(i).getKey().equals(key)){
        found = true;
        pos = i;
      }
      i++;
    }
    if(found) {
      return store.get(pos).getValue();
    } else {
      return null;
    }
  }
  
  private IObject<K, V> getIObject(K key) {
    boolean found = false;
    int i = 0, pos = 0;
    while(!found && i < store.size()) {
      if(store.get(i).getKey().equals(key)){
        found = true;
        pos = i;
      }
      i++;
    }
    if(found) {
      return store.get(pos);
    } else {
      return null;
    }
  }
  
  public Set<K> keySet() {
    Set<K> set;
    if(store.size() > 0) {
      set = new HashSet<>();
      for(IObject<K,V> o : store) {
        set.add(o.getKey());
      }
      return set;
    } else {    
      return null;
    }
  }
  
  public int size() {
    return store.size();
  }
  
  public boolean isEmpty() {
    return store.size() == 0;
  }
  
  public void clear() {
    this.store.clear();
  }
  
  public void remove(K key) {
    this.store.remove(getIObject(key));
  }
  
  public Object clone() {
    IHashMap<K, V> aux = new IHashMap<>(this);
    return aux;
  }
  
  public Collection<V> values() {
    ArrayList<V> val = new ArrayList<>();
    
    for(IObject<K,V> o: store) {
      val.add(o.getValue());
    }
    
    return val;
  }
  
  public ArrayList<IObject<K,V>> entrySet() {
      return store;
  }
  
  public boolean containsKey(K key) {
    boolean cK = false;
    for (IObject<K, V> o : store) {
      cK = o.getKey().equals(key);
    }
    return cK;
  }
  
  public HashMap<K,V> convertToHashMap () {
    HashMap<K, V> hm = new HashMap<>();
    for (K key : this.keySet()) {
      hm.put(key, this.get(key));
    }
    return hm;
  }
}