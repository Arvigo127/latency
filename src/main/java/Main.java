package main.java;

import java.io.FileNotFoundException;
import java.io.IOException;

import javax.swing.text.Style;

public class Main {
	public static void main(String[] args) {
		ReadInput ri = new ReadInput();

		try {
			ri.readGoogle("input/me_at_the_zoo.in");
		} catch (IOException e) {
			System.out.println("Input file not located. Check path");
			e.printStackTrace();
		}

		GreyWolf gw = new GreyWolf(ri);
		//gw.hunt_n_times(100);

		HillClimb hc = new HillClimb(ri);
		hc.generateSolution();		
		
		Genetic g = new Genetic(ri);
		//g.evolve_n_generations(4000);



	}
}
