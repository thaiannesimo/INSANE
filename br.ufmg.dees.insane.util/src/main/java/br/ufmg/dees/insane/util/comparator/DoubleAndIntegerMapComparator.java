package br.ufmg.dees.insane.util.comparator;

import java.util.Comparator;
import java.util.Map;

/**
 * A Comparator class used for sorting a list of Maps inside DiscontinuityGeometryHandler3D class.
 * @author Kelson Wolff
 * @since February 2016
 * @see DiscontinuityGeometryHandler3D
 * 
 */
public class DoubleAndIntegerMapComparator implements Comparator<Map<Double, Integer>> {

  /* (non-Javadoc)
   * @see java.util.Comparator#compare(java.lang.Object, java.lang.Object)
   */
  @Override
  public int compare(Map<Double, Integer> l, Map<Double, Integer> r) {
    // TODO Auto-generated method stub
    Map.Entry<Double, Integer> entryL = l.entrySet().iterator().next();
    double doubleL = entryL.getKey();
    
    Map.Entry<Double, Integer> entryR = r.entrySet().iterator().next();
    double doubleR = entryR.getKey();
    return doubleL < doubleR ? -1 : doubleL == doubleR ? 0 : 1;
  }

}
