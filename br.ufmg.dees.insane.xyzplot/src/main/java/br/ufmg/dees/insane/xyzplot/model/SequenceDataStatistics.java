package br.ufmg.dees.insane.xyzplot.model;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

public class SequenceDataStatistics {

  ArrayList<ArrayList<IPoint3d>> sequences = new ArrayList<ArrayList<IPoint3d>>();

  public SequenceDataStatistics(ArrayList<ArrayList<IPoint3d>> sequences) {
    this.sequences = sequences;
  }
  
  public SequenceDataStatistics() {

  }

  public ArrayList<IPoint3d> getMedia() {
    // media é uma sequncia de pontos referentes a curva obtida a partir da média aritméticas das sequencias contidas no Array.
    ArrayList<IPoint3d> media = new ArrayList<IPoint3d>();

    int nPoints = this.getNumMaxPoints();
    for (int j = 0; j < nPoints; j++) {

      double xAcumulado = 0.0;
      double yAcumulado = 0.0;
      double zAcumulado = 0.0;
      double contDenominador = 0;
      for (int i = 0; i < sequences.size(); i++) {
        ArrayList<IPoint3d> current = sequences.get(i);
        if (j<=(current.size() - 1)) {
          IPoint3d p = current.get(j);

          double x = p.getX();
          double y = p.getY();
          double z = p.getZ();

          xAcumulado += x;
          yAcumulado += y;
          zAcumulado += z;

          contDenominador++;
        }
      }

      double xMedio = xAcumulado / contDenominador;
      double yMedio = yAcumulado / contDenominador;
      double zMedio = zAcumulado / contDenominador;
      IPoint3d pontoMedia = new IPoint3d(xMedio, yMedio, zMedio);
      media.add(j, pontoMedia);
    }

    return media;
  }

  public ArrayList<IPoint3d> getEnvoltoriaMinY() {
    // min é uma sequencia de pontos referentes a curva obtida a partir do valores mínimos das sequencias contidas no Array.
    ArrayList<IPoint3d> min = new ArrayList<IPoint3d>();

    int nPoints = this.getNumMaxPoints();
    for (int j = 0; j < nPoints; j++) {
      double xMin = ((IPoint3d)((ArrayList<IPoint3d>)sequences.get(0)).get(j)).getX();
      double yMin = ((IPoint3d)((ArrayList<IPoint3d>)sequences.get(0)).get(j)).getY();
      double zMin = ((IPoint3d)((ArrayList<IPoint3d>)sequences.get(0)).get(j)).getZ();
      for (int i = 0; i < sequences.size(); i++) {
        ArrayList<IPoint3d> current = sequences.get(i);
        if (j <= (current.size() - 1)) {
          IPoint3d p = current.get(j);

          double x = p.getX();
          double y = p.getY();
          double z = p.getZ();

        //  if (x < xMin) {
         //   xMin = x;
         // }
          if (y < yMin) {
            xMin = x;
            yMin = y;
            zMin = z;
          }
        //  if (z < zMin) {
        //    zMin = z;
        //  }

        }
      }

      IPoint3d pontoMin = new IPoint3d(xMin, yMin, zMin);
      min.add(j, pontoMin);
    }

    return min;
  }

  public ArrayList<IPoint3d> getEnvoltoriaMaxY() {
    // max é uma sequncia de pontos referentes a curva obtida a partir do valores máximos das sequencias contidas no Array.
    ArrayList<IPoint3d> max = new ArrayList<IPoint3d>();

    int nPoints = this.getNumMaxPoints();
    for (int j = 0; j < nPoints; j++) {
      double xMax = ((IPoint3d)((ArrayList<IPoint3d>)sequences.get(0)).get(j)).getX();
      double yMax = ((IPoint3d)((ArrayList<IPoint3d>)sequences.get(0)).get(j)).getY();
      double zMax = ((IPoint3d)((ArrayList<IPoint3d>)sequences.get(0)).get(j)).getZ();
      for (int i = 0; i < sequences.size(); i++) {
        ArrayList<IPoint3d> current = sequences.get(i);
        if (j <= (current.size() - 1)) {
          IPoint3d p = current.get(j);

          double x = p.getX();
          double y = p.getY();
          double z = p.getZ();

          // if (x > xMax) {
          // xMax = x;
          // }
          if (y > yMax) {
            xMax = x;
            yMax = y;
            zMax = z;
          }
          // if (z > zMax) {
          //zMax = z;
          // }

        }
      }

      IPoint3d pontoMax = new IPoint3d(xMax, yMax, zMax);
      max.add(j, pontoMax);
    }

    return max;
  }

  public int getNumMaxPoints() {
    int nPoints = 0;
    for (int i = 0; i < sequences.size(); i++) {
      ArrayList<IPoint3d> current = sequences.get(i);
      int size = current.size();
      if (size > nPoints) {
        nPoints = size;
      }
    }
    return nPoints;
  }

  public ArrayList<ArrayList<IPoint3d>> getSequences() {
    return sequences;
  }

  public void setSequences(ArrayList<ArrayList<IPoint3d>> sequences) {
    this.sequences = sequences;
  }

}
