package test;

import app.experiment.PathfindingExperiment;
import java.io.IOException;

public class Experiment {
    public static void main(String[] args){
        try{
            PathfindingExperiment.experiment();
        }catch(IOException e){
            System.out.println("Error!");
        }
    }
}//this file is by boody
