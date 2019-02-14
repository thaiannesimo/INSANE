package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.FemAssemblerParallel;
import br.ufmg.dees.insane.assembler.datamanager.DataManager;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.IOException;
import java.util.ArrayList;

import mpi.MPI;
import mpi.MPIException;
import mpi.Status;


public class ParallelSolutionApplication {

  /**Main method to start parallel solutions.
   * @param args arguments to the main method
   * @throws Exception Exception
   */
  public static void main(String[] args) throws Exception {
    MPI.Init(args);
    long start, end,startall, endall;
    int rank = MPI.COMM_WORLD.getRank();
    int size = MPI.COMM_WORLD.getSize();
    
//    int rank = MPI.COMM_WORLD.Rank();
//    int size = MPI.COMM_WORLD.Size();
    Model model = null;
    FemAssemblerParallel asb = new FemAssemblerParallel();
    DataManager dataManager = asb.getDataManager();
    dataManager.rank = rank;
    dataManager.size = size;
    
    if (rank == 0) {
//      long start = System.nanoTime();
      ArrayList<byte[]> dataToSend = dataManager.getRemoteDataManager();
//      long end = System.nanoTime();
//      System.out.println("Rank 0 Received data in "+ (end - start)*Math.pow(10, -9));
      
      model = ParallelSolutionApplication.scatterData(dataManager, dataToSend, rank, size);
    } else {
      ArrayList<byte[]> dataToSend = null;
      model = ParallelSolutionApplication.scatterData(dataManager,dataToSend, rank, size);
    }

    startall = System.nanoTime();
    start = System.nanoTime();
    model.init();
    end = System.nanoTime();
    System.out.println("Rank " + rank +" took " + (end - start)*Math.pow(10, -9) + "s to model.init");
    asb.setModel(model);
    
    start = System.nanoTime();
    asb.numberEquationsParallel();
    end = System.nanoTime();
    System.out.println("Rank " + rank +" took " + (end - start)*Math.pow(10, -9) + "s to as.numberEquationsParallel");
    
    start = System.nanoTime();
    asb.setSparseDs(rank);
    end = System.nanoTime();
    System.out.println("Rank " + rank +" took " + (end - start)*Math.pow(10, -9) + "s to as.setSparseDs");
    
    endall = System.nanoTime();
    System.out.println("Rank " + rank +" took " + (endall - startall)*Math.pow(10, -9) + "s to endall");
    
    SteadyStateParallel solution = new SteadyStateParallel();
    SolverType solverType = SolverType.getSolverTypeFromNumber(400);
    solution.setSolverType(solverType);
    solution.setAssemblerParallel(asb); 
    
    ArrayList<byte[]> arrData;
    
    if (rank == 0) {  
      int numLoadCombination = model.getLoadCombinationsList().size();
      arrData = new ArrayList<byte[]>(numLoadCombination * size);
    } else {
      int numLoadCombination = model.getLoadCombinationsList().size();
      arrData = new ArrayList<byte[]>(numLoadCombination);
    }
    
    int count = 0;
    for (LoadCombination loadCombination: model.getLoadCombinationsList()) {
      asb.addLoading(loadCombination);
      solution.executeParallel();
      byte[] data = dataManager.writeResults(model);
      arrData.add(data);
      count++;
    }
    
    long inicio = System.nanoTime();
    ParallelSolutionApplication.gatterData(dataManager, arrData, rank, size, model.getLoadCombinationsList().size());
    long fim = System.nanoTime();
    System.out.println("Rank " + rank + " took " + (fim - inicio)*Math.pow(10, -9) + "s to gatterData");
    
    System.out.println("Finalizing mpi on rank" +rank +"\n");
    MPI.Finalize();

  }
  
  /**MPI method to send data to others MPI processes.
   * @param dataManager Data Manager of the solution
   * @param dataToSend ArrayList of bytes from the serialized problem.
   * @param rank my process rank
   * @param size size of processes
   * @return model
   * @throws IOException Exception of I/O from readData
   * @throws MPIException Exception in MPI
   */
  public static Model scatterData(DataManager dataManager, ArrayList<byte[]> dataToSend, int rank, int size) throws Exception {
    if (rank == 0) {
      long start = System.nanoTime();
      for (int i = 1; i < size; i++) {
        byte[] send = dataToSend.get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, i, 1000);
//        MPI.COMM_WORLD.Send(send, 0, send.length, MPI.BYTE, i, 1000);
      }
      long end = System.nanoTime();
      System.out.println("Rank 0 took " + (end - start)*Math.pow(10, -9) +"s to send all data");
      return dataManager.readData(dataToSend.get(0));
      
    } else {
      Status status = MPI.COMM_WORLD.probe(0, 1000);
      int length = status.getCount(MPI.BYTE);
      byte[] data = new byte[length];
      MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, 0, 1000);
      return dataManager.readData(data);
      
//      Status status = MPI.COMM_WORLD.Probe(0, 1000);
//      int length = status.Get_count(MPI.BYTE);
//      byte[] data = new byte[length];
//      MPI.COMM_WORLD.Recv(data, 0, data.length, MPI.BYTE, 0, 1000);
//      return dataManager.readData(data);
    }
  }
  
  
  public static void gatterData(DataManager dataManager, ArrayList<byte[]> arrData, int rank, int size, int numLoadCombination) throws Exception {
   
    if (rank == 0) {
      for (int i = 1; i < size; i++) {
        for (int j = 0; j < numLoadCombination; j++) {
          Status status = MPI.COMM_WORLD.probe(i, 100);
          int length = status.getCount(MPI.BYTE);
          byte[] data = new byte[length];
          MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, i, 100);
          arrData.add(arrData.size(), data);
        }
      }
      dataManager.sendRemoteResults(arrData);
      
    } else {
      for (int i = 0; i < numLoadCombination; i++) {
        byte[] send = arrData.get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, 0, 100);
      }
    }
  }

}
