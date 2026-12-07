package tests;

import graph.HospitalGraph;
import graph.Recommender;

public class GraphTest {
    public static void main(String[] args) {
        HospitalGraph g = new HospitalGraph();
        g.loadDefaultHospital();
        g.displayGraph();
        System.out.println(g.bfsShortestPath("ER", "Discharge"));
        System.out.println(g.dfsTraversal("ER"));
        System.out.println(new Recommender(g).recommend("ER", "Imaging", 2));
    }
}