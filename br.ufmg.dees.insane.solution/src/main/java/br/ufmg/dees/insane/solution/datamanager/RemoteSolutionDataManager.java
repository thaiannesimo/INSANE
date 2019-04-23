package br.ufmg.dees.insane.solution.datamanager;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;

public interface RemoteSolutionDataManager extends Remote {
  
  public ArrayList<byte[]> sendRemoteByte() throws RemoteException;
  
  public void setRemoteByte(ArrayList<byte[]> data) throws RemoteException;
  
  
}
